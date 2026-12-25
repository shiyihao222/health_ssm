package com.syh.dao;

import com.syh.pojo.Doctor;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

/**
 * 医生接口
 * 全部功能使用 MyBatis 注解实现（与 UserMapper 保持一致）
 */
public interface DoctorMapper {

    /**
     * 医生注册（新增一条医生记录）。
     * addtime 由数据库 now() 自动生成，数据库只存照片访问路径。
     * 返回影响的行数，大于 0 表示注册成功。
     */
    @Insert("INSERT INTO doctor (addtime, d_account, d_pwd, d_name, pro_title, gender, age, phone, email, id_card, photo) " +
            "VALUES (now(), #{d_account}, #{d_pwd}, #{d_name}, #{pro_title}, #{gender}, #{age}, #{phone}, #{email}, " +
            "#{id_card}, #{photo})")
    int register(Doctor doctor);

    /**
     * 根据医生账号查询，用于注册时的账号重复验证。
     * 查不到返回 null，说明该账号还没被注册过。
     */
    @Select("SELECT d_id, addtime, d_account, d_pwd, d_name, pro_title, gender, age, phone, email, id_card, photo " +
            "FROM doctor WHERE d_account = #{account}")
    @Results(id = "doctorBaseMap", value = {
            @Result(property = "d_id", column = "d_id", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "d_account", column = "d_account"),
            @Result(property = "d_pwd", column = "d_pwd"),
            @Result(property = "d_name", column = "d_name"),
            @Result(property = "pro_title", column = "pro_title"),
            @Result(property = "gender", column = "gender"),
            @Result(property = "age", column = "age"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "email", column = "email"),
            @Result(property = "id_card", column = "id_card"),
            @Result(property = "photo", column = "photo")
    })
    Doctor getDoctorByAcc(String account);
}
