package com.syh.dao;

import com.syh.pojo.Message;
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
 * @author 33669
 * @description 针对表【message(问答记录)】的数据库操作Mapper（全部使用 MyBatis 注解实现）
 * @Entity com.syh.pojo.Message
 */
public interface MessageMapper {

    // 根据主键删除
    @Delete("DELETE FROM message WHERE id = #{id}")
    int deleteByPrimaryKey(Integer id);

    // 根据主键查询（带提问用户和回复医生信息）
    @Select("SELECT m.id, m.uid AS m_uid, m.d_id AS m_d_id, m.ask, m.reply, m.isreply, " +
            "m.addtime, m.updatetime, u.uid AS u_uid, u.account AS u_account, u.name AS u_name, " +
            "d.d_id AS d_d_id, d.d_name " +
            "FROM message m " +
            "LEFT JOIN user u ON m.uid = u.uid " +
            "LEFT JOIN doctor d ON m.d_id = d.d_id " +
            "WHERE m.id = #{id}")
    @Results(id = "messageWithUserAndDoctorMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "uid", column = "m_uid"),
            @Result(property = "d_id", column = "m_d_id"),
            @Result(property = "ask", column = "ask"),
            @Result(property = "reply", column = "reply"),
            @Result(property = "isreply", column = "isreply"),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "updatetime", column = "updatetime"),
            @Result(property = "user.uid", column = "u_uid"),
            @Result(property = "user.account", column = "u_account"),
            @Result(property = "user.name", column = "u_name"),
            @Result(property = "doctor.d_id", column = "d_d_id"),
            @Result(property = "doctor.d_name", column = "d_name")
    })
    Message selectByPrimaryKeyWithUserAndDoctor(Integer id);

    // 分页/条件查询（带提问用户和回复医生信息）
    // keyword 为空表示查询全部；不为空时按“用户姓名或医生姓名模糊”筛选
    // order by：提问时间倒序，id 倒序用于同一时间的稳定排序
    @Select({"<script>",
            "SELECT m.id, m.uid AS m_uid, m.d_id AS m_d_id, m.ask, m.reply, m.isreply,",
            "m.addtime, m.updatetime, u.uid AS u_uid, u.account AS u_account, u.name AS u_name,",
            "d.d_id AS d_d_id, d.d_name",
            "FROM message m",
            "LEFT JOIN user u ON m.uid = u.uid",
            "LEFT JOIN doctor d ON m.d_id = d.d_id",
            "<where>",
            "<if test=\"keyword != null and keyword != ''\">",
            "AND (u.name LIKE CONCAT('%', #{keyword}, '%') OR d.d_name LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "</where>",
            "ORDER BY m.addtime DESC, m.id DESC",
            "</script>"})
    @ResultMap("messageWithUserAndDoctorMap")
    List<Message> selectPageWithUserAndDoctor(@Param("keyword") String keyword);

    // 编辑问答记录：更新所属用户、提问时间、是否回复及回复医生、回复内容、回复时间
    // 提问时间 addtime 为页面所选值；已回复时 d_id/reply/updatetime 为页面所选值；未回复时这三项为 NULL
    // 问题描述 ask 保持不变
    @Update("UPDATE message SET uid = #{uid}, addtime = #{addtime}, d_id = #{d_id}, reply = #{reply}, isreply = #{isreply}, updatetime = #{updatetime} WHERE id = #{id}")
    int updateMessage(Message message);

    // 新增问答记录：提问时间 addtime、是否回复 isreply 及回复相关字段都由页面选择后传入；
    // 未回复时 d_id、reply、updatetime 存 NULL
    @Insert("INSERT INTO message (uid, d_id, ask, reply, isreply, addtime, updatetime) " +
            "VALUES (#{uid}, #{d_id}, #{ask}, #{reply}, #{isreply}, #{addtime}, #{updatetime})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insertMessage(Message message);

    /**
     * 查询某位医生回复过的全部问答记录（带提问用户和回复医生信息），
     * 按回复时间倒序，用于医生AI分析。
     */
    @Select("SELECT m.id, m.uid AS m_uid, m.d_id AS m_d_id, m.ask, m.reply, m.isreply, " +
            "m.addtime, m.updatetime, u.uid AS u_uid, u.account AS u_account, u.name AS u_name, " +
            "d.d_id AS d_d_id, d.d_name " +
            "FROM message m " +
            "LEFT JOIN user u ON m.uid = u.uid " +
            "LEFT JOIN doctor d ON m.d_id = d.d_id " +
            "WHERE m.d_id = #{d_id} " +
            "ORDER BY m.updatetime DESC, m.id DESC")
    @ResultMap("messageWithUserAndDoctorMap")
    List<Message> selectByDoctorId(@Param("d_id") Integer d_id);
}
