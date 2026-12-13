package com.syh.pojo;

import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 健康信息
 * @TableName eat_record
 */
@Data//提供所有属性的get和set方法
@NoArgsConstructor//提供无参的构造方法
@AllArgsConstructor//提供全参的构造方法
@ToString//重写toString方法
public class EatRecord implements Serializable {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 创建时间
     */
    private Date addtime;

    /**
     * 账号
     */
    private Integer uid;

    /**
     * 晚餐
     */
    private String dinner;

    /**
     * 早餐
     */
    private String breakfast;

    /**
     * 午餐
     */
    private String lunch;

    // 外键改造：多对一，用对象表示"一"
    private User user;

    private static final long serialVersionUID = 1L;
}