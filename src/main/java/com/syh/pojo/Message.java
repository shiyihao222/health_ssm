package com.syh.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 问答记录
 * @TableName message
 * 属性名与表字段保持一致（如 d_id、isreply、updatetime），页面可用 ${msg.d_id} 读取；
 * 同时组合 user、doctor 两个关联对象，分别对应 uid、d_id 外键。
 */
@Data
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    // 主键id
    private Integer id;

    // 用户id
    private Integer uid;

    // 医生id（未回复时为 null）
    private Integer d_id;

    // 问题描述（提问）
    private String ask;

    // 回复内容
    private String reply;

    // 是否回复（1 已回复，null/0 未回复）
    private Integer isreply;

    // 提问时间（数据库默认 CURRENT_TIMESTAMP 自动生成）
    private Date addtime;

    // 回复时间（提交回复时取当前时间）
    private Date updatetime;

    // 提问用户（多对一）
    private User user;

    // 回复医生（多对一）
    private Doctor doctor;
}
