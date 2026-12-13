package com.syh.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 管理员类：对应管理员表
 */
@Data               // 提供所有属性的 get 和 set 方法
@NoArgsConstructor  // 提供无参构造方法
@AllArgsConstructor // 提供全参构造方法
@ToString           // 重写 toString 输出方法
public class Admin implements Serializable {// 实现序列化

    private static final long serialVersionUID = 1L;

    // 属性：与 admin 表字段一一对应
    private Integer id;        // 管理员ID
    private String username;   // 用户名
    private String password;   // 密码
    private String role;       // 角色
    private Date addtime;      // 添加时间
}