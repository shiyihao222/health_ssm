package com.syh.dao;

import com.syh.pojo.JkXinxi;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
* @author 33669
* @description 针对表【jk_xinxi(健康信息)】的数据库操作Mapper
* @createDate 2026-10-16 13:22:25
* @Entity com.syh.pojo.JkXinxi
*/
public interface JkXinxiMapper {
    //录入用户的健康信息:
    //@Insert:执行添加sql语句.
    //addtime 由数据库默认值 CURRENT_TIMESTAMP 自动生成，update_time 录入时取系统时间
    @Insert("insert into jk_xinxi(uid, height, weight, blood_pressure, heart_rate, update_time)" +
            " values (#{uid},#{height},#{weight},#{blood_pressure},#{heart_rate}, now())")
    int addJKXinXi(Map<String, Object> map);

    //删除健康信息:
    //@Delete:执行删除的sql语句.
    @Delete("delete from jk_xinxi where id = #{id}")
    int delJKXinXi(Integer id);

    //编辑功能:
    //@Results:结果映射的注解.
    //  @Result:单个字段的映射.
    //查询:
    @Results(id = "jkMap",value = {
            @Result(property = "id",column = "id"),
            @Result(property = "addtime",column = "addtime"),
            @Result(property = "height",column = "height"),
            @Result(property = "weight",column = "weight"),
            @Result(property = "bloodPressure",column = "blood_pressure"),
            @Result(property = "heartRate",column = "heart_rate"),
            @Result(property = "updateTime",column = "update_time"),
            @Result(property = "user.uid",column = "uid"),
            @Result(property = "user.name",column = "name"),
            @Result(property = "user.gender",column = "gender"),
            @Result(property = "user.age",column = "age"),
            @Result(property = "user.idCard",column = "id_card")
    })
    @Select("select j.*,u.uid,u.name,u.gender,u.age,u.id_card from jk_xinxi j," +
            "user u where j.uid = u.uid and j.id = #{id}")
    JkXinxi getJkXinXiById(Integer id);
    //修改:
    //@Update:执行修改sql语句:
    //修改时把 update_time 更新为系统当前时间
    @Update("update jk_xinxi set uid = #{user.uid}," +
            "height = #{height},weight = #{weight},blood_pressure=#{bloodPressure}," +
            "heart_rate = #{heartRate}, update_time = now() where id = #{id}")
    int updateJkXinXi(JkXinxi jkXinxi);

    //查询全部/条件查询:
    //@ResultMap:引入结果映射.
    //@Select:执行查询的sql语句,<script>让注解按动态SQL解析.
    //<if>:传入了用户姓名才拼接姓名模糊查询条件,实现按姓名条件查询.
    //order by:按创建时间倒序,时间最近的排在最前面;id 倒序用于同一时间的稳定排序.
    //注意:编辑不会修改 addtime,所以编辑后记录仍保持在原位置.
    @ResultMap("jkMap")
    @Select({"<script>",
            "select j.*,u.uid,u.name,u.id_card from jk_xinxi j, user u",
            "where j.uid = u.uid",
            "<if test=\"name != null and name != ''\">",
            "  and u.name like concat('%', #{name}, '%')",
            "</if>",
            "order by j.addtime desc, j.id desc",
            "</script>"})
    List<JkXinxi> getAllJKXinXi(@Param("name") String name);

    // 根据用户id查询该用户的全部健康信息（最近的在最前面），用于用户AI患者状态分析
    @ResultMap("jkMap")
    @Select("select j.*,u.uid,u.name,u.gender,u.age,u.id_card from jk_xinxi j, user u " +
            "where j.uid = u.uid and j.uid = #{uid} " +
            "order by j.addtime desc, j.id desc")
    List<JkXinxi> getJkXinXiByUid(@Param("uid") Integer uid);

}




