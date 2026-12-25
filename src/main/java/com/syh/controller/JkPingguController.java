package com.syh.controller;

import com.alibaba.fastjson2.JSONObject;
import com.github.pagehelper.PageInfo;
import com.syh.pojo.JkPinggu;
import com.syh.service.DoctorService;
import com.syh.service.JkPingguService;
import com.syh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 健康评估管理控制器（管理员端）。
 * 参照健康信息管理、运动记录管理的实现方式：
 * 查询用 GET + 路径参数，修改用 PUT，删除用 DELETE，添加用 POST 返回 JSON。
 */
@Controller
@RequestMapping("/pinggu")
public class JkPingguController {

    // 每页显示 5 条
    private static final int PAGE_SIZE = 5;

    // 与数据库 jk_pinggu 表 diagnostic_report/analyse 等字段的 varchar(200) 对应
    private static final int MAX_TEXT_LENGTH = 200;

    // 页面下拉框允许选择的健康状态
    private static final List<String> PHYSICAL_STATES = Arrays.asList("稳定", "恢复中", "危急");

    @Autowired
    private JkPingguService jkPingguService;

    @Autowired
    private UserService userService;

    @Autowired
    private DoctorService doctorService;

    /**
     * 分页查询健康评估（不带筛选条件）。
     */
    @GetMapping("/getJkPingguPage/{pageNum}.do")
    public String getJkPingguPage(@PathVariable Integer pageNum, Model model) {
        return loadList(pageNum, null, model);
    }

    /**
     * 分页查询健康评估（带筛选条件）。
     * name 对用户姓名做模糊匹配。
     */
    @GetMapping("/getJkPingguPage/{pageNum}/{name}.do")
    public String getJkPingguPageByName(@PathVariable Integer pageNum,
                                        @PathVariable String name,
                                        Model model) {
        return loadList(pageNum, name, model);
    }

    // 分页查询公共处理：查询数据、回显筛选条件、准备添加模态框的用户/医生下拉
    private String loadList(Integer pageNum, String name, Model model) {
        // 调：调用分页业务，把筛选条件传给业务层
        PageInfo<JkPinggu> page = jkPingguService.getJkPingguPage(pageNum, PAGE_SIZE, name);
        // 存：把客户端要展示的数据保存到模型当中
        model.addAttribute("page", page);
        // 回显筛选条件
        model.addAttribute("name", name == null ? "" : name);
        // 添加模态框的用户、医生下拉先由服务端渲染，避免第一次打开时 AJAX 还没返回
        model.addAttribute("userList", userService.getAllUser());
        model.addAttribute("doctorList", doctorService.getAllDoctor());
        // 转：跳转页面
        return "aJKPinggu_list";
    }

    /**
     * 根据id查询健康评估，跳转到编辑页面。
     * pageNum 是列表当前页码，编辑完成后用它回到原页。
     */
    @GetMapping("/getJkPingguById/{id}/{pageNum}.do")
    public String getJkPingguById(@PathVariable Integer id,
                                  @PathVariable Integer pageNum,
                                  Model model) {
        return loadEdit(id, pageNum, null, model);
    }

    // 带筛选条件跳编辑页，编辑完成后回到带条件的列表
    @GetMapping("/getJkPingguById/{id}/{pageNum}/{name}.do")
    public String getJkPingguByIdWithName(@PathVariable Integer id,
                                          @PathVariable Integer pageNum,
                                          @PathVariable String name,
                                          Model model) {
        return loadEdit(id, pageNum, name, model);
    }

    private String loadEdit(Integer id, Integer pageNum, String name, Model model) {
        JkPinggu pinggu = jkPingguService.getJkPingguById(id);
        if (pinggu == null) {
            return "redirect:" + listUrl(pageNum, name);
        }
        model.addAttribute("pinggu", pinggu);
        model.addAttribute("pageNum", pageNum);
        // 回显筛选条件，编辑页的“返回”和提交后的跳转都要带上
        model.addAttribute("name", name == null ? "" : name);
        // 用户、医生下拉列表
        model.addAttribute("userList", userService.getAllUser());
        model.addAttribute("doctorList", doctorService.getAllDoctor());
        return "aJKPinggu_edit";
    }

    /**
     * 接收编辑请求。
     * 表单本身是 POST，通过 hidden 的 _method=put 由 HiddenHttpMethodFilter 转成 PUT，
     * 所以这里用 @PutMapping 接收。
     */
    @PutMapping("/updateJkPinggu/{pageNum}.do")
    public String updateJkPinggu(JkPinggu pinggu,
                                 @PathVariable Integer pageNum,
                                 RedirectAttributes redirectAttributes) {
        return doUpdate(pinggu, pageNum, null, redirectAttributes);
    }

    // 带筛选条件的编辑提交
    @PutMapping("/updateJkPinggu/{pageNum}/{name}.do")
    public String updateJkPingguWithName(JkPinggu pinggu,
                                         @PathVariable Integer pageNum,
                                         @PathVariable String name,
                                         RedirectAttributes redirectAttributes) {
        return doUpdate(pinggu, pageNum, name, redirectAttributes);
    }

    private String doUpdate(JkPinggu pinggu, Integer pageNum, String name,
                            RedirectAttributes redirectAttributes) {
        // 业务判断：必须能确定要修改哪条记录
        if (pinggu == null || pinggu.getId() == null || pinggu.getId() <= 0) {
            redirectAttributes.addFlashAttribute("msg", "健康评估id不能为空");
            return "redirect:" + listUrl(pageNum, name);
        }
        JkPinggu old = jkPingguService.getJkPingguById(pinggu.getId());
        if (old == null) {
            redirectAttributes.addFlashAttribute("msg", "健康评估记录不存在");
            return "redirect:" + listUrl(pageNum, name);
        }

        // 编辑页可以选择所属用户和诊断医生
        Integer uid = pinggu.getUser() == null ? null : pinggu.getUser().getUid();
        Integer dId = pinggu.getDoctor() == null ? null : pinggu.getDoctor().getD_id();
        String error = validate(uid == null ? null : String.valueOf(uid),
                dId == null ? null : String.valueOf(dId),
                pinggu.getPhysical_state(), pinggu.getDiagnostic_report(), pinggu.getAnalyse());

        // 校验失败不能直接 forward JSP：当前请求是 PUT，JSP 只接受 GET/POST，
        // 所以用重定向回编辑页（GET），通过 flash 属性带提示消息。
        if (error != null) {
            redirectAttributes.addFlashAttribute("msg", error);
            return "redirect:" + editUrl(pinggu.getId(), pageNum, name);
        }

        pinggu.setUid(uid);
        pinggu.setD_id(dId);
        // 去掉首尾空格再保存
        pinggu.setPhysical_state(pinggu.getPhysical_state().trim());
        pinggu.setDiagnostic_report(pinggu.getDiagnostic_report().trim());
        pinggu.setAnalyse(pinggu.getAnalyse().trim());

        boolean flag = jkPingguService.updateJkPinggu(pinggu);
        if (!flag) {
            redirectAttributes.addFlashAttribute("msg", "修改失败，请检查数据后重试");
            return "redirect:" + editUrl(pinggu.getId(), pageNum, name);
        }
        // 转：回到原来的那一页，并保留筛选条件
        return "redirect:" + listUrl(pageNum, name);
    }

    /**
     * 删除健康评估（AJAX 异步请求），返回 JSON 给页面判断。
     * 浏览器 AJAX 默认发 POST，这里通过 _method=DELETE 由 HiddenHttpMethodFilter
     * 转成 DELETE，所以用 @DeleteMapping 接收。
     */
    @DeleteMapping(value = "/delJkPinggu.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String delJkPinggu(@RequestParam("id") Integer id) {
        JSONObject result = new JSONObject();
        boolean success;
        String msg;
        try {
            success = id != null && jkPingguService.delJkPinggu(id);
            msg = success ? "删除成功" : "删除失败，该记录不存在";
        } catch (DataIntegrityViolationException e) {
            // 如果其他表通过外键引用了该评估记录，数据库会拒绝删除
            success = false;
            msg = "删除失败，该健康评估存在关联数据";
        }
        result.put("success", success);
        result.put("msg", msg);
        return result.toJSONString();
    }

    /**
     * 接收“添加健康评估”模态框的 AJAX 录入请求。
     * 表单参数通过 @RequestParam Map 接收，返回 JSON 给页面判断成功/失败。
     */
    @PostMapping(value = "/addJkPinggu.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String addJkPinggu(@RequestParam Map<String, String> params) {
        JSONObject result = new JSONObject();

        String uid = params.get("uid");
        String dId = params.get("d_id");
        String physicalState = params.get("physical_state");
        String diagnosticReport = params.get("diagnostic_report");
        String analyse = params.get("analyse");

        // 业务判断：非空 + 用户/医生存在 + 健康状态合法 + 文字长度
        String error = validate(uid, dId, physicalState, diagnosticReport, analyse);
        if (error != null) {
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        JkPinggu pinggu = new JkPinggu();
        pinggu.setUid(Integer.valueOf(uid.trim()));
        pinggu.setD_id(Integer.valueOf(dId.trim()));
        pinggu.setPhysical_state(physicalState.trim());
        pinggu.setDiagnostic_report(diagnosticReport.trim());
        pinggu.setAnalyse(analyse.trim());
        // addtime 由数据库默认值 CURRENT_TIMESTAMP 自动生成，record_time 在 SQL 中取 now()

        boolean success = jkPingguService.addJkPinggu(pinggu);
        result.put("success", success);
        result.put("msg", success ? "添加成功" : "添加失败，请稍后重试");
        return result.toJSONString();
    }

    /**
     * 校验录入数据：非空 + 用户存在 + 医生存在 + 健康状态合法 + 文字长度。
     * 返回 null 表示校验通过，否则返回要提示给用户的文字。
     */
    private String validate(String uid, String dId, String physicalState,
                            String diagnosticReport, String analyse) {
        if (isBlank(uid) || isBlank(dId) || isBlank(physicalState)
                || isBlank(diagnosticReport) || isBlank(analyse)) {
            return "所有数据不能为空，请填写完整！";
        }

        int uidValue;
        try {
            uidValue = Integer.parseInt(uid.trim());
        } catch (NumberFormatException e) {
            return "用户编号必须是正整数";
        }
        if (uidValue <= 0) {
            return "用户编号必须是正整数";
        }
        // 用户编号必须真实存在
        if (userService.getUserById((long) uidValue) == null) {
            return "用户不存在，请重新选择用户";
        }

        int dIdValue;
        try {
            dIdValue = Integer.parseInt(dId.trim());
        } catch (NumberFormatException e) {
            return "医生编号必须是正整数";
        }
        if (dIdValue <= 0) {
            return "医生编号必须是正整数";
        }
        // 医生编号必须真实存在
        if (doctorService.getDoctorById(dIdValue) == null) {
            return "医生不存在，请重新选择医生";
        }

        if (!PHYSICAL_STATES.contains(physicalState.trim())) {
            return "健康状态不正确，请重新选择";
        }

        if (diagnosticReport.trim().length() > MAX_TEXT_LENGTH) {
            return "诊断报告不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        if (analyse.trim().length() > MAX_TEXT_LENGTH) {
            return "分析不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        return null;
    }

    // 列表地址：无筛选条件时不拼接 name 路径
    private String listUrl(Integer pageNum, String name) {
        return "/pinggu/getJkPingguPage/" + pageNum + pathName(name) + ".do";
    }

    // 编辑页地址：同样保留筛选条件
    private String editUrl(Integer id, Integer pageNum, String name) {
        return "/pinggu/getJkPingguById/" + id + "/" + pageNum + pathName(name) + ".do";
    }

    // 把筛选条件编码成路径片段（中文需要 URL 编码，空格用 %20 而不是 +）
    private String pathName(String name) {
        if (isBlank(name)) {
            return "";
        }
        try {
            return "/" + URLEncoder.encode(name.trim(), "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    // 判断字符串是否为空（null 或只有空白字符）
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
