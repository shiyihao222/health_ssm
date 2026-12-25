package com.syh.dao;

import com.syh.pojo.SportRecord;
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
 * @description 针对表【sport_record(运动记录)】的数据库操作Mapper（全部使用 MyBatis 注解实现）
 * @Entity com.syh.pojo.SportRecord
 */
public interface SportRecordMapper {

    // 根据主键删除
    @Delete("DELETE FROM sport_record WHERE id = #{id}")
    int deleteByPrimaryKey(Long id);

    // 新增（全字段）
    @Insert("INSERT INTO sport_record (id, addtime, uid, exercise_event, exercise_duration, exercise_content) " +
            "VALUES (#{id}, #{addtime}, #{uid}, #{exerciseEvent}, #{exerciseDuration}, #{exerciseContent})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(SportRecord record);

    // 新增（动态SQL：只插入非空字段）
    @Insert({"<script>",
            "INSERT INTO sport_record",
            "<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"id != null\">id,</if>",
            "  <if test=\"addtime != null\">addtime,</if>",
            "  <if test=\"uid != null\">uid,</if>",
            "  <if test=\"exerciseEvent != null\">exercise_event,</if>",
            "  <if test=\"exerciseDuration != null\">exercise_duration,</if>",
            "  <if test=\"exerciseContent != null\">exercise_content,</if>",
            "</trim>",
            "<trim prefix=\"VALUES (\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"id != null\">#{id},</if>",
            "  <if test=\"addtime != null\">#{addtime},</if>",
            "  <if test=\"uid != null\">#{uid},</if>",
            "  <if test=\"exerciseEvent != null\">#{exerciseEvent},</if>",
            "  <if test=\"exerciseDuration != null\">#{exerciseDuration},</if>",
            "  <if test=\"exerciseContent != null\">#{exerciseContent},</if>",
            "</trim>",
            "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insertSelective(SportRecord record);

    // 根据主键查询
    @Select("SELECT id, addtime, uid, exercise_event, exercise_duration, exercise_content " +
            "FROM sport_record WHERE id = #{id}")
    @Results(id = "sportRecordBaseMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "exerciseEvent", column = "exercise_event"),
            @Result(property = "exerciseDuration", column = "exercise_duration"),
            @Result(property = "exerciseContent", column = "exercise_content")
    })
    SportRecord selectByPrimaryKey(Long id);

    // 根据主键修改（动态SQL：只修改非空字段）
    @Update({"<script>",
            "UPDATE sport_record",
            "<set>",
            "  <if test=\"addtime != null\">addtime = #{addtime},</if>",
            "  <if test=\"uid != null\">uid = #{uid},</if>",
            "  <if test=\"exerciseEvent != null\">exercise_event = #{exerciseEvent},</if>",
            "  <if test=\"exerciseDuration != null\">exercise_duration = #{exerciseDuration},</if>",
            "  <if test=\"exerciseContent != null\">exercise_content = #{exerciseContent},</if>",
            "</set>",
            "WHERE id = #{id}",
            "</script>"})
    int updateByPrimaryKeySelective(SportRecord record);

    // 根据主键修改（全字段）
    @Update("UPDATE sport_record SET addtime = #{addtime}, uid = #{uid}, exercise_event = #{exerciseEvent}, " +
            "exercise_duration = #{exerciseDuration}, exercise_content = #{exerciseContent} WHERE id = #{id}")
    int updateByPrimaryKey(SportRecord record);

    // 根据用户id查询该用户的全部运动记录（供 UserMapper 的一对多嵌套查询使用）
    @Select("SELECT id, addtime, uid, exercise_event, exercise_duration, exercise_content " +
            "FROM sport_record WHERE uid = #{uid}")
    @ResultMap("sportRecordBaseMap")
    List<SportRecord> selectByUid(Integer uid);

    // 查询全部运动记录及所属用户（多对一）
    // 使用“属性路径”映射关联对象：user.uid / user.account / user.name
    @Select("SELECT sr.id, sr.addtime, sr.uid AS sr_uid, sr.exercise_event, sr.exercise_duration, " +
            "sr.exercise_content, u.uid AS u_uid, u.account AS u_account, u.name AS u_name " +
            "FROM sport_record sr LEFT JOIN user u ON sr.uid = u.uid")
    @Results(id = "sportWithUserMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "uid", column = "sr_uid"),
            @Result(property = "exerciseEvent", column = "exercise_event"),
            @Result(property = "exerciseDuration", column = "exercise_duration"),
            @Result(property = "exerciseContent", column = "exercise_content"),
            @Result(property = "user.uid", column = "u_uid"),
            @Result(property = "user.account", column = "u_account"),
            @Result(property = "user.name", column = "u_name")
    })
    List<SportRecord> selectAllWithUser();

    // 根据主键查询（带所属用户信息），编辑页面需要显示用户编号/姓名
    @Select("SELECT sr.id, sr.addtime, sr.uid AS sr_uid, sr.exercise_event, sr.exercise_duration, " +
            "sr.exercise_content, u.uid AS u_uid, u.account AS u_account, u.name AS u_name " +
            "FROM sport_record sr LEFT JOIN user u ON sr.uid = u.uid WHERE sr.id = #{id}")
    @ResultMap("sportWithUserMap")
    SportRecord selectByPrimaryKeyWithUser(Integer id);

    // 分页/条件查询（带所属用户信息）
    // keyword 为空表示查询全部；不为空时按“用户编号模糊”或“用户姓名模糊”筛选
    // order by：创建时间倒序，id 倒序用于同一时间的稳定排序
    @Select({"<script>",
            "SELECT sr.id, sr.addtime, sr.uid AS sr_uid, sr.exercise_event, sr.exercise_duration,",
            "sr.exercise_content, u.uid AS u_uid, u.account AS u_account, u.name AS u_name",
            "FROM sport_record sr LEFT JOIN user u ON sr.uid = u.uid",
            "<where>",
            "<if test=\"keyword != null and keyword != ''\">",
            "AND (CAST(sr.uid AS CHAR) LIKE CONCAT('%', #{keyword}, '%')",
            "OR u.name LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "</where>",
            "ORDER BY sr.addtime DESC, sr.id DESC",
            "</script>"})
    @ResultMap("sportWithUserMap")
    List<SportRecord> selectPageWithUser(@Param("keyword") String keyword);
}
