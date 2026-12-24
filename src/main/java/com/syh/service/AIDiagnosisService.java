package com.syh.service;

import com.syh.pojo.JkXinxi;

import java.util.Map;

/**
 * AI 健康诊断业务接口
 * 负责调用大模型接口，根据用户的健康信息生成健康评估与建议
 */
public interface AIDiagnosisService {

    /**
     * 调用大模型对一条健康信息进行诊断
     *
     * @param jk 健康信息（包含所属用户、身高、体重、血压、心率等）
     * @return 诊断结果，包含 success（是否成功）、mode（诊断模式）、
     *         content（AI 诊断内容）、message（提示或错误信息）
     */
    Map<String, Object> diagnosis(JkXinxi jk);

    /**
     * 计算 BMI 健康指数，并附带健康范围说明
     *
     * @param jk 健康信息
     * @return 例如 "22.86(正常)"，数据不合法时返回空字符串
     */
    String jiSuanBMI(JkXinxi jk);
}
