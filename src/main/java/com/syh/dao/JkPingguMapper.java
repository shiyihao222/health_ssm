package com.syh.dao;

import com.syh.pojo.JkPinggu;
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
 * 健康评估（jk_pinggu）数据库操作 Mapper，全部使用 MyBatis 注解实现。
 */
public interface JkPingguMapper {

    /**
     * 新增健康评估。
     * addtime 由数据库默认值 CURRENT_TIMESTAMP 自动生成；
     * record_time 取当前时间 now()；
     * 新增后把自增主键回填到 id 属性。
     */
    @Insert("INSERT INTO jk_pinggu (uid, d_id, physical_state, diagnostic_report, analyse, record_time) " +
            "VALUES (#{uid}, #{d_id}, #{physical_state}, #{diagnostic_report}, #{analyse}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(JkPinggu record);

    // 根据主键删除
    @Delete("DELETE FROM jk_pinggu WHERE id = #{id}")
    int deleteByPrimaryKey(Integer id);

    /**
     * 根据主键查询健康评估（带所属用户和诊断医生），编辑页面使用。
     * 用别名区分主表与关联表的同名列（如 p_uid / u_uid），避免映射冲突。
     */
    @Select("SELECT p.id, p.addtime, p.uid AS p_uid, p.d_id AS p_d_id, p.physical_state, " +
            "p.diagnostic_report, p.analyse, p.record_time, " +
            "u.uid AS u_uid, u.name AS u_name, " +
            "d.d_id AS d_d_id, d.d_name AS d_name " +
            "FROM jk_pinggu p " +
            "LEFT JOIN user u ON p.uid = u.uid " +
            "LEFT JOIN doctor d ON p.d_id = d.d_id " +
            "WHERE p.id = #{id}")
    @Results(id = "pingguWithUserAndDoctorMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "uid", column = "p_uid"),
            @Result(property = "d_id", column = "p_d_id"),
            @Result(property = "physical_state", column = "physical_state"),
            @Result(property = "diagnostic_report", column = "diagnostic_report"),
            @Result(property = "analyse", column = "analyse"),
            @Result(property = "record_time", column = "record_time"),
            @Result(property = "user.uid", column = "u_uid"),
            @Result(property = "user.name", column = "u_name"),
            @Result(property = "doctor.d_id", column = "d_d_id"),
            @Result(property = "doctor.d_name", column = "d_name")
    })
    JkPinggu selectByPrimaryKeyWithUserAndDoctor(Integer id);

    /**
     * 根据主键修改（只修改编辑页允许改的字段）。
     * 创建时间 addtime、记录时间 record_time 不在这里修改：
     * addtime 记录录入时间，record_time 自动生成后只读展示。
     */
    @Update({"<script>",
            "UPDATE jk_pinggu",
            "<set>",
            "  <if test=\"uid != null\">uid = #{uid},</if>",
            "  <if test=\"d_id != null\">d_id = #{d_id},</if>",
            "  <if test=\"physical_state != null\">physical_state = #{physical_state},</if>",
            "  <if test=\"diagnostic_report != null\">diagnostic_report = #{diagnostic_report},</if>",
            "  <if test=\"analyse != null\">analyse = #{analyse},</if>",
            "</set>",
            "WHERE id = #{id}",
            "</script>"})
    int updateByPrimaryKeySelective(JkPinggu record);

    /**
     * 分页/条件查询健康评估（带用户姓名和诊断医生信息）。
     * name 为空表示查询全部；不为空时按用户姓名模糊筛选。
     * order by：创建时间倒序，id 倒序用于同一时间的稳定排序。
     */
    @Select({"<script>",
            "SELECT p.id, p.addtime, p.uid AS p_uid, p.d_id AS p_d_id, p.physical_state,",
            "p.diagnostic_report, p.analyse, p.record_time,",
            "u.uid AS u_uid, u.name AS u_name, d.d_id AS d_d_id, d.d_name AS d_name",
            "FROM jk_pinggu p",
            "LEFT JOIN user u ON p.uid = u.uid",
            "LEFT JOIN doctor d ON p.d_id = d.d_id",
            "<where>",
            "<if test=\"name != null and name != ''\">",
            "AND u.name LIKE CONCAT('%', #{name}, '%')",
            "</if>",
            "</where>",
            "ORDER BY p.addtime DESC, p.id DESC",
            "</script>"})
    @ResultMap("pingguWithUserAndDoctorMap")
    List<JkPinggu> selectPageWithUser(@Param("name") String name);

    /**
     * 查询某位医生做出的全部健康评估（带所属用户和诊断医生信息），
     * 按记录时间倒序，用于医生AI分析。
     */
    @Select("SELECT p.id, p.addtime, p.uid AS p_uid, p.d_id AS p_d_id, p.physical_state, " +
            "p.diagnostic_report, p.analyse, p.record_time, " +
            "u.uid AS u_uid, u.name AS u_name, " +
            "d.d_id AS d_d_id, d.d_name " +
            "FROM jk_pinggu p " +
            "LEFT JOIN user u ON p.uid = u.uid " +
            "LEFT JOIN doctor d ON p.d_id = d.d_id " +
            "WHERE p.d_id = #{d_id} " +
            "ORDER BY p.record_time DESC, p.id DESC")
    @ResultMap("pingguWithUserAndDoctorMap")
    List<JkPinggu> selectByDoctorId(@Param("d_id") Integer d_id);
}
