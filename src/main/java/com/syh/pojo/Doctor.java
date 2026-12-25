package com.syh.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 医生
 * @TableName doctor
 */
@Data               // 提供所有属性的 get 和 set 方法
@NoArgsConstructor  // 提供无参构造方法
@AllArgsConstructor // 提供全参构造方法
@ToString           // 重写 toString 输出方法
public class Doctor implements Serializable {

    private static final long serialVersionUID = 1L;

    // 属性：与 doctor 表字段一一对应（属性名保持与表字段一致，页面可用 doctor.d_id 等形式读取）
    private Integer d_id;      // 医生ID
    private Date addtime;      // 创建时间
    private String d_account;  // 医生账号
    private String d_pwd;      // 医生密码
    private String d_name;     // 医生姓名
    private String pro_title;  // 医生职称
    private String gender;     // 性别
    private Integer age;       // 年龄
    private String phone;      // 联系方式
    private String email;      // 电子邮箱
    private String id_card;    // 身份证号
    private String photo;      // 个人照片
}
