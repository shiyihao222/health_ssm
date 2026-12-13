package com.syh.pojo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 用户
 * @TableName user
 */
@Data//提供所有属性的get和set方法
@NoArgsConstructor//提供无参的构造方法
@AllArgsConstructor//提供全参的构造方法
@ToString//重写toString方法
public class User implements Serializable {
    /**
     * 用户id
     */
    private Integer uid;

    /**
     * 创建时间
     */
    private Date addtime;

    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String pwd;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private String gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 手机
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 身份证
     */
    private String idCard;

    /**
     * 照片
     */
    private String photo;

    // 外键改造：一对多，用集合表示"多"
    private List<EatRecord> eatRecordList = new ArrayList<>();
    private List<SportRecord> sportRecordList = new ArrayList<>();
    private List<JkXinxi> jkXinxiList = new ArrayList<>();

    private static final long serialVersionUID = 1L;
}