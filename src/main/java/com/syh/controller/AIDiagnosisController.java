package com.syh.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.syh.pojo.JkXinxi;
import com.syh.service.AIDiagnosisService;
import com.syh.service.JkXinxiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

/**
 * AI 健康诊断控制器
 * 1. GET  /aiDiagnosis/{id}.do ：打开健康信息详情页，并计算展示 BMI
 * 2. POST /aiDiagnosis/{id}.do ：页面通过 AJAX 调用，返回 AI 诊断结果 JSON
 */
@Controller
public class AIDiagnosisController {

    @Autowired
    private JkXinxiService jkXinxiService;

    @Autowired
    private AIDiagnosisService aiDiagnosisService;

    /**
     * 进入健康信息详情页（AI 诊断页面）
     * 页面上展示用户健康数据与 BMI，并自动通过 AJAX 请求 AI 诊断结果
     */
    @GetMapping("/aiDiagnosis/{id}.do")
    public String toDetail(@PathVariable Integer id, Model model) {
        // 调：根据 id 查询健康信息（包含所属用户）
        JkXinxi jk = jkXinxiService.getJkXinxiById(id);
        if (jk == null) {
            // 记录不存在时回到健康信息列表
            return "redirect:/jkxx/getJKXinXiPage/1.do";
        }
        // 先按本地公式计算 BMI，详情页直接展示，同时也会作为提示词的一部分发给大模型
        model.addAttribute("jk", jk);
        model.addAttribute("bmi", aiDiagnosisService.jiSuanBMI(jk));
        // 转：跳转到详情页面
        return "aJKXinxi_detail";
    }

    /**
     * AI 诊断接口（AJAX 异步调用）
     * 根据健康信息 id 查询数据，调用业务层连接大模型，最后返回 JSON
     */
    @PostMapping(value = "/aiDiagnosis/{id}.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String aiDiagnosis(@PathVariable Integer id) {
        JSONObject result = new JSONObject();
        // 调：根据 id 查询健康信息
        JkXinxi jk = jkXinxiService.getJkXinxiById(id);
        if (jk == null) {
            result.put("success", false);
            result.put("mode", "");
            result.put("content", "");
            result.put("message", "健康信息不存在，无法进行AI诊断。");
            return result.toJSONString();
        }
        // 调：调用 AI 诊断业务，连接大模型生成健康评估与建议
        Map<String, Object> diagnosis = aiDiagnosisService.diagnosis(jk);
        // 转：以 JSON 字符串返回给页面
        return JSON.toJSONString(diagnosis);
    }
}
