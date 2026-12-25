package com.syh.dao;

import com.syh.pojo.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Many;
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
 * @description 针对表【user(用户)】的数据库操作Mapper（全部使用 MyBatis 注解实现）
 * @Entity com.syh.pojo.User
 */
public interface UserMapper {

    // 根据主键删除
    @Delete("DELETE FROM user WHERE uid = #{uid}")
    int deleteByPrimaryKey(Long id);

    // 新增（全字段）
    @Insert("INSERT INTO user (uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo) " +
            "VALUES (#{uid}, #{addtime}, #{account}, #{pwd}, #{name}, #{gender}, #{age}, #{phone}, #{email}, " +
            "#{idCard}, #{photo})")
    @Options(useGeneratedKeys = true, keyProperty = "uid", keyColumn = "uid")
    int insert(User record);

    // 新增（动态SQL：只插入非空字段）
    @Insert({"<script>",
            "INSERT INTO user",
            "<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"uid != null\">uid,</if>",
            "  <if test=\"addtime != null\">addtime,</if>",
            "  <if test=\"account != null\">account,</if>",
            "  <if test=\"pwd != null\">pwd,</if>",
            "  <if test=\"name != null\">name,</if>",
            "  <if test=\"gender != null\">gender,</if>",
            "  <if test=\"age != null\">age,</if>",
            "  <if test=\"phone != null\">phone,</if>",
            "  <if test=\"email != null\">email,</if>",
            "  <if test=\"idCard != null\">id_card,</if>",
            "  <if test=\"photo != null\">photo,</if>",
            "</trim>",
            "<trim prefix=\"VALUES (\" suffix=\")\" suffixOverrides=\",\">",
            "  <if test=\"uid != null\">#{uid},</if>",
            "  <if test=\"addtime != null\">#{addtime},</if>",
            "  <if test=\"account != null\">#{account},</if>",
            "  <if test=\"pwd != null\">#{pwd},</if>",
            "  <if test=\"name != null\">#{name},</if>",
            "  <if test=\"gender != null\">#{gender},</if>",
            "  <if test=\"age != null\">#{age},</if>",
            "  <if test=\"phone != null\">#{phone},</if>",
            "  <if test=\"email != null\">#{email},</if>",
            "  <if test=\"idCard != null\">#{idCard},</if>",
            "  <if test=\"photo != null\">#{photo},</if>",
            "</trim>",
            "</script>"})
    @Options(useGeneratedKeys = true, keyProperty = "uid", keyColumn = "uid")
    int insertSelective(User record);

    // 根据主键查询
    @Select("SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo " +
            "FROM user WHERE uid = #{uid}")
    @Results(id = "userBaseMap", value = {
            @Result(property = "uid", column = "uid", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "account", column = "account"),
            @Result(property = "pwd", column = "pwd"),
            @Result(property = "name", column = "name"),
            @Result(property = "gender", column = "gender"),
            @Result(property = "age", column = "age"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "email", column = "email"),
            @Result(property = "idCard", column = "id_card"),
            @Result(property = "photo", column = "photo")
    })
    User selectByPrimaryKey(Long id);

    // 根据主键修改（动态SQL：只修改非空字段）
    @Update({"<script>",
            "UPDATE user",
            "<set>",
            "  <if test=\"addtime != null\">addtime = #{addtime},</if>",
            "  <if test=\"account != null\">account = #{account},</if>",
            "  <if test=\"pwd != null\">pwd = #{pwd},</if>",
            "  <if test=\"name != null\">name = #{name},</if>",
            "  <if test=\"gender != null\">gender = #{gender},</if>",
            "  <if test=\"age != null\">age = #{age},</if>",
            "  <if test=\"phone != null\">phone = #{phone},</if>",
            "  <if test=\"email != null\">email = #{email},</if>",
            "  <if test=\"idCard != null\">id_card = #{idCard},</if>",
            "  <if test=\"photo != null\">photo = #{photo},</if>",
            "</set>",
            "WHERE uid = #{uid}",
            "</script>"})
    int updateByPrimaryKeySelective(User record);

    // 根据主键修改（全字段）
    @Update("UPDATE user SET addtime = #{addtime}, account = #{account}, pwd = #{pwd}, name = #{name}, " +
            "gender = #{gender}, age = #{age}, phone = #{phone}, email = #{email}, id_card = #{idCard}, " +
            "photo = #{photo} WHERE uid = #{uid}")
    int updateByPrimaryKey(User record);

    // 根据ID查询用户及其关联记录（一对多）
    // @Many:嵌套查询，一条用户记录关联多条饮食/运动记录
    @Select("SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo " +
            "FROM user WHERE uid = #{uid}")
    @Results(id = "userWithRecordsMap", value = {
            @Result(property = "uid", column = "uid", id = true),
            @Result(property = "addtime", column = "addtime"),
            @Result(property = "account", column = "account"),
            @Result(property = "pwd", column = "pwd"),
            @Result(property = "name", column = "name"),
            @Result(property = "gender", column = "gender"),
            @Result(property = "age", column = "age"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "email", column = "email"),
            @Result(property = "idCard", column = "id_card"),
            @Result(property = "photo", column = "photo"),
            @Result(property = "eatRecordList", column = "uid", javaType = List.class,
                    many = @Many(select = "com.syh.dao.EatRecordMapper.selectByUid")),
            @Result(property = "sportRecordList", column = "uid", javaType = List.class,
                    many = @Many(select = "com.syh.dao.SportRecordMapper.selectByUid"))
    })
    User selectByIdWithRecords(Integer uid);

    // 查询全部用户及其关联记录（一对多）
    @Select("SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo FROM user")
    @ResultMap("userWithRecordsMap")
    List<User> selectAllWithRecords();


    // 查询全部用户
    @Select("SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo FROM user")
    @ResultMap("userBaseMap")
    List<User> getAllUser();

    // ==================== 用户注册功能 ====================

    /**
     * 用户注册（新增一条用户记录）。
     * @Insert：在方法上方用注解直接写新增的 SQL，省去 UserMapper.xml。
     * now() 由数据库生成注册时间，页面上的“注册时间”输入框已删除。
     * 返回影响的行数，大于 0 表示注册成功。
     */
    @Insert("INSERT INTO user (addtime, account, pwd, name, gender, age, phone, email, id_card, photo) " +
            "VALUES (now(), #{account}, #{pwd}, #{name}, #{gender}, #{age}, #{phone}, #{email}, " +
            "#{idCard}, #{photo})")
    int register(User user);

    /**
     * 根据账号查询用户，用于注册时的账号重复验证。
     * 查不到返回 null，说明该账号还没被注册过。
     */
    @Select("SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo " +
            "FROM user WHERE account = #{account}")
    @ResultMap("userBaseMap")
    User getUserByAcc(String account);

    /**
     * 用户登录：按账号和密码校验，匹配则返回用户信息（首页显示用），匹配不到返回 null。
     */
    @Select("SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo " +
            "FROM user WHERE account = #{account} AND pwd = #{pwd}")
    @ResultMap("userBaseMap")
    User login(@Param("account") String account, @Param("pwd") String pwd);

    // ==================== 用户管理（分页/条件查询） ====================

    /**
     * 分页/条件查询用户。
     * keyword 为空表示查询全部；不为空时按用户编号精确匹配，或账号/姓名模糊匹配。
     * order by：创建时间倒序，uid 倒序用于同一时间的稳定排序。
     */
    @Select({"<script>",
            "SELECT uid, addtime, account, pwd, name, gender, age, phone, email, id_card, photo FROM user",
            "<where>",
            "<if test=\"keyword != null and keyword != ''\">",
            "AND (CAST(uid AS CHAR) = #{keyword}",
            "OR account LIKE CONCAT('%', #{keyword}, '%')",
            "OR name LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "</where>",
            "ORDER BY addtime DESC, uid DESC",
            "</script>"})
    @ResultMap("userBaseMap")
    List<User> selectPage(@Param("keyword") String keyword);
}
