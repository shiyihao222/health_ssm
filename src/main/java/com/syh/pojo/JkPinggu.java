package com.syh.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 健康评估
 * @TableName jk_pinggu
 * 属性名与表字段保持一致（如 physical_state、record_time），页面可用 ${pinggu.physical_state} 读取；
 * 同时组合 user、doctor 两个关联对象，分别对应 uid、d_id 外键。
 */
@Data
public class JkPinggu implements Serializable {

    private static final long serialVersionUID = 1L;

    // 主键id
    private Integer id;

    // 创建时间（数据库默认 CURRENT_TIMESTAMP 自动生成）
    private Date addtime;

    // 用户id
    private Integer uid;

    // 医生id
    private Integer d_id;

    // 健康状态（稳定/恢复中/危急）
    private String physical_state;

    // 诊断报告
    private String diagnostic_report;

    // 分析
    private String analyse;

    // 记录时间（新增时取当前时间）
    private Date record_time;

    // 所属用户（多对一）
    private User user;

    // 诊断医生（多对一）
    private Doctor doctor;
}
