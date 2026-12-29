package com.syh.dao;

import com.syh.pojo.EatRecord;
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
 * @description 针对表【eat_record(饮食记录)】的数据库操作Mapper（全部使用 MyBatis 注解实现）
 * @Entity com.syh.pojo.EatRecord
 */
public interface EatRecordMapper {

    // 根据主键删除
    @Delete("DELETE FROM eat_record WHERE id = #{id}")
    int deleteByPrimaryKey(Long id);

    // 新增（全字段）
    @Insert("INSERT INTO eat_record (id, addtime, uid, dinner, breakfast, lunch) " +
            "VALUES (#{id}, #{addtime}, #{uid}, #{dinner}, #{breakfast}, #{lunch})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(EatRecord record);

    // 新增（动态SQL：只插入非空字段）
    @Insert({"<script>",
            "INSERT INTO eat_record",
            "<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"id != null\">id,</if>",
            "  <if test=\"addtime != null\">addtime,</if>",
            "  <if test=\"uid != null\">uid,</if>",
            "  <if test=\"dinner != null\">dinner,</if>",
            "  <if test=\"breakfast != null\">breakfast,</if>",
            "  <if test=\"lunch != null\">lunch,</if>",
            "</trim>",
            "<trim prefix=\"VALUES (\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"id != null\">#{id},</if>",
            "  <if test=\"addtime != null\">#{addtime},</if>",
            "  <if test=\"uid != null\">#{uid},</if>",
            "  <if test=\"dinner != null\">#{dinner},</if>",
            "  <if test=\"breakfast != null\">#{breakfast},</if>",
            "  <if test=\"lunch != null\">#{lunch},</if>",
            "</trim>",
            "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insertSelective(EatRecord record);

    // 根据主键查询
    @Select("SELECT id, addtime, uid, dinner, breakfast, lunch FROM eat_record WHERE id = #{id}")
    @Results(id = "eatRecordBaseMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "dinner", column = "dinner"),
            @Result(property = "breakfast", column = "breakfast"),
            @Result(property = "lunch", column = "lunch")
    })
    EatRecord selectByPrimaryKey(Long id);

    // 根据主键修改（动态SQL：只修改非空字段）
    @Update({"<script>",
            "UPDATE eat_record",
            "<set>",
            "  <if test=\"addtime != null\">addtime = #{addtime},</if>",
            "  <if test=\"uid != null\">uid = #{uid},</if>",
            "  <if test=\"dinner != null\">dinner = #{dinner},</if>",
            "  <if test=\"breakfast != null\">breakfast = #{breakfast},</if>",
            "  <if test=\"lunch != null\">lunch = #{lunch},</if>",
            "</set>",
            "WHERE id = #{id}",
            "</script>"})
    int updateByPrimaryKeySelective(EatRecord record);

    // 根据主键修改（全字段）
    @Update("UPDATE eat_record SET addtime = #{addtime}, uid = #{uid}, dinner = #{dinner}, " +
            "breakfast = #{breakfast}, lunch = #{lunch} WHERE id = #{id}")
    int updateByPrimaryKey(EatRecord record);

    // 根据用户id查询该用户的全部饮食记录（供 UserMapper 的一对多嵌套查询使用）
    @Select("SELECT id, addtime, uid, dinner, breakfast, lunch FROM eat_record WHERE uid = #{uid} " +
            "ORDER BY addtime DESC, id DESC")
    @ResultMap("eatRecordBaseMap")
    List<EatRecord> selectByUid(Integer uid);

    // 查询全部饮食记录及所属用户（多对一）
    // 使用“属性路径”映射关联对象：user.uid / user.account / user.name
    @Select("SELECT er.id, er.addtime, er.uid AS er_uid, er.breakfast, er.lunch, er.dinner, " +
            "u.uid AS u_uid, u.account AS u_account, u.name AS u_name " +
            "FROM eat_record er LEFT JOIN user u ON er.uid = u.uid")
    @Results(id = "eatWithUserMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "uid", column = "er_uid"),
            @Result(property = "breakfast", column = "breakfast"),
            @Result(property = "lunch", column = "lunch"),
            @Result(property = "dinner", column = "dinner"),
            @Result(property = "user.uid", column = "u_uid"),
            @Result(property = "user.account", column = "u_account"),
            @Result(property = "user.name", column = "u_name")
    })
    List<EatRecord> selectAllWithUser();

    // 根据主键查询（带所属用户信息），编辑页面需要显示用户姓名
    @Select("SELECT er.id, er.addtime, er.uid AS er_uid, er.breakfast, er.lunch, er.dinner, " +
            "u.uid AS u_uid, u.account AS u_account, u.name AS u_name " +
            "FROM eat_record er LEFT JOIN user u ON er.uid = u.uid WHERE er.id = #{id}")
    @ResultMap("eatWithUserMap")
    EatRecord selectByPrimaryKeyWithUser(Integer id);

    // 分页/条件查询（带所属用户信息）
    // keyword 为空表示查询全部；不为空时按“用户姓名模糊”或“用户编号精确”筛选
    // order by：创建时间倒序，id 倒序用于同一时间的稳定排序
    @Select({"<script>",
            "SELECT er.id, er.addtime, er.uid AS er_uid, er.breakfast, er.lunch, er.dinner,",
            "u.uid AS u_uid, u.account AS u_account, u.name AS u_name",
            "FROM eat_record er LEFT JOIN user u ON er.uid = u.uid",
            "<where>",
            "<if test=\"keyword != null and keyword != ''\">",
            "AND (u.name LIKE CONCAT('%', #{keyword}, '%')",
            "OR CAST(er.uid AS CHAR) = #{keyword})",
            "</if>",
            "</where>",
            "ORDER BY er.addtime DESC, er.id DESC",
            "</script>"})
    @ResultMap("eatWithUserMap")
    List<EatRecord> selectPageWithUser(@Param("keyword") String keyword);
}
