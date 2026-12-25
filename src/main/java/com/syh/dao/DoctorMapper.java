package com.syh.dao;

import com.syh.pojo.Doctor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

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

    /**
     * 医生登录：按账号和密码校验，匹配则返回医生信息（首页显示用），匹配不到返回 null。
     */
    @Select("SELECT d_id, addtime, d_account, d_pwd, d_name, pro_title, gender, age, phone, email, id_card, photo " +
            "FROM doctor WHERE d_account = #{account} AND d_pwd = #{pwd}")
    @ResultMap("doctorBaseMap")
    Doctor login(@Param("account") String account, @Param("pwd") String pwd);

    // ==================== 医生管理（管理员端） ====================

    // 根据主键删除
    @Delete("DELETE FROM doctor WHERE d_id = #{d_id}")
    int deleteByPrimaryKey(Integer d_id);

    // 新增（动态SQL：只插入非空字段，addtime 由数据库 now() 生成）
    @Insert({"<script>",
            "INSERT INTO doctor",
            "<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"d_account != null\">d_account,</if>",
            "  <if test=\"d_pwd != null\">d_pwd,</if>",
            "  <if test=\"d_name != null\">d_name,</if>",
            "  <if test=\"pro_title != null\">pro_title,</if>",
            "  <if test=\"gender != null\">gender,</if>",
            "  <if test=\"age != null\">age,</if>",
            "  <if test=\"phone != null\">phone,</if>",
            "  <if test=\"email != null\">email,</if>",
            "  <if test=\"id_card != null\">id_card,</if>",
            "  <if test=\"photo != null\">photo,</if>",
            "  addtime,",
            "</trim>",
            "<trim prefix=\"VALUES (\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"d_account != null\">#{d_account},</if>",
            "  <if test=\"d_pwd != null\">#{d_pwd},</if>",
            "  <if test=\"d_name != null\">#{d_name},</if>",
            "  <if test=\"pro_title != null\">#{pro_title},</if>",
            "  <if test=\"gender != null\">#{gender},</if>",
            "  <if test=\"age != null\">#{age},</if>",
            "  <if test=\"phone != null\">#{phone},</if>",
            "  <if test=\"email != null\">#{email},</if>",
            "  <if test=\"id_card != null\">#{id_card},</if>",
            "  <if test=\"photo != null\">#{photo},</if>",
            "  now(),",
            "</trim>",
            "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "d_id", keyColumn = "d_id")
    int insertSelective(Doctor record);

    // 根据主键查询
    @Select("SELECT d_id, addtime, d_account, d_pwd, d_name, pro_title, gender, age, phone, email, id_card, photo " +
            "FROM doctor WHERE d_id = #{d_id}")
    @ResultMap("doctorBaseMap")
    Doctor selectByPrimaryKey(Integer d_id);

    // 根据主键修改（动态SQL：只修改非空字段）
    @Update({"<script>",
            "UPDATE doctor",
            "<set>",
            "  <if test=\"d_account != null\">d_account = #{d_account},</if>",
            "  <if test=\"d_pwd != null\">d_pwd = #{d_pwd},</if>",
            "  <if test=\"d_name != null\">d_name = #{d_name},</if>",
            "  <if test=\"pro_title != null\">pro_title = #{pro_title},</if>",
            "  <if test=\"gender != null\">gender = #{gender},</if>",
            "  <if test=\"age != null\">age = #{age},</if>",
            "  <if test=\"phone != null\">phone = #{phone},</if>",
            "  <if test=\"email != null\">email = #{email},</if>",
            "  <if test=\"id_card != null\">id_card = #{id_card},</if>",
            "  <if test=\"photo != null\">photo = #{photo},</if>",
            "</set>",
            "WHERE d_id = #{d_id}",
            "</script>"})
    int updateByPrimaryKeySelective(Doctor record);

    /**
     * 分页/条件查询医生。
     * keyword 为空表示查询全部；不为空时按医生编号精确匹配，或账号/姓名模糊匹配。
     * order by：创建时间倒序，d_id 倒序用于同一时间的稳定排序。
     */
    @Select({"<script>",
            "SELECT d_id, addtime, d_account, d_pwd, d_name, pro_title, gender, age, phone, email, id_card, photo FROM doctor",
            "<where>",
            "<if test=\"keyword != null and keyword != ''\">",
            "AND (CAST(d_id AS CHAR) = #{keyword}",
            "OR d_account LIKE CONCAT('%', #{keyword}, '%')",
            "OR d_name LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "</where>",
            "ORDER BY addtime DESC, d_id DESC",
            "</script>"})
    @ResultMap("doctorBaseMap")
    List<Doctor> selectPage(@Param("keyword") String keyword);

    // 查询全部医生（按医生编号升序），供健康评估等功能的下拉列表使用
    @Select("SELECT d_id, addtime, d_account, d_pwd, d_name, pro_title, gender, age, phone, email, id_card, photo " +
            "FROM doctor ORDER BY d_id ASC")
    @ResultMap("doctorBaseMap")
    List<Doctor> selectAll();
}
