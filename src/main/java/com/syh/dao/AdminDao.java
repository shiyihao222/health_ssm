package com.syh.dao;

import com.syh.pojo.Admin;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 管理员接口
 * 全部功能使用 MyBatis 注解实现（不再依赖 XML 映射文件）
 */
public interface AdminDao {

    // 查询全部管理员
    // @Select:执行查询sql语句
    // @Results:结果映射，id 供其它方法通过 @ResultMap 复用
    @Select("SELECT id, username, password, role, addtime FROM admin")
    @Results(id = "adminMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "username", column = "username"),
            @Result(property = "password", column = "password"),
            @Result(property = "role", column = "role"),
            @Result(property = "addtime", column = "addtime")
    })
    List<Admin> getAllAdmin();

    // 管理员登录：按用户名和密码校验
    @Select("SELECT id, username, password, role, addtime FROM admin " +
            "WHERE username = #{username} AND password = #{password}")
    @ResultMap("adminMap")
    Admin login(Admin admin);

    // 管理员注册：添加时间由数据库自动填充
    @Insert("INSERT INTO admin (username, password, role, addtime) " +
            "VALUES (#{username}, #{password}, #{role}, NOW())")
    int register(Admin admin);

    // 管理员注销：根据ID删除
    @Delete("DELETE FROM admin WHERE id = #{id}")
    int delAdmin(Integer id);

    // 根据管理员Id查询管理员
    @Select("SELECT id, username, password, role, addtime FROM admin WHERE id = #{id}")
    @ResultMap("adminMap")
    Admin getAdminById(Integer id);

    // 编辑管理员信息：动态SQL，非空字段才修改
    // <script>:让注解中的字符串按 XML 动态SQL 解析
    @Update({"<script>",
            "UPDATE admin",
            "<set>",
            "  <if test=\"username != null and username != ''\">username = #{username},</if>",
            "  <if test=\"password != null and password != ''\">password = #{password},</if>",
            "  <if test=\"role != null and role != ''\">role = #{role},</if>",
            "  <if test=\"addtime != null\">addtime = #{addtime},</if>",
            "</set>",
            "WHERE id = #{id}",
            "</script>"})
    int updateAdmin(Admin admin);

    // 根据任意条件查询：动态SQL，非空字段作为查询条件
    @Select({"<script>",
            "SELECT id, username, password, role, addtime FROM admin",
            "<where>",
            "  <if test=\"id != null\">AND id = #{id}</if>",
            "  <if test=\"username != null and username != ''\">" +
                    "AND username LIKE CONCAT('%', #{username}, '%')</if>",
            "  <if test=\"password != null and password != ''\">AND password = #{password}</if>",
            "  <if test=\"role != null and role != ''\">AND role = #{role}</if>",
            "  <if test=\"addtime != null\">AND DATE(addtime) = DATE(#{addtime})</if>",
            "</where>",
            "</script>"})
    @ResultMap("adminMap")
    List<Admin> getAdminBy(Admin admin);
}
