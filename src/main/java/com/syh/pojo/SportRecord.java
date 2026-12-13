package com.syh.pojo;

import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 用户
 * @TableName sport_record
 */
@Data//提供所有属性的get和set方法
@NoArgsConstructor//提供无参的构造方法
@AllArgsConstructor//提供全参的构造方法
@ToString//重写toString方法
public class SportRecord implements Serializable {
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
     * 锻炼项目
     */
    private String exerciseEvent;

    /**
     * 锻炼时长
     */
    private String exerciseDuration;

    /**
     * 锻炼内容
     */
    private String exerciseContent;

    // 外键改造：多对一
    private User user;

    private static final long serialVersionUID = 1L;
}