package com.syh.service;

import com.github.pagehelper.PageInfo;
import com.syh.pojo.User;

import java.util.List;

/**
 * 用户业务接口
 */
public interface UserService {

    // 新增用户（全字段）
    boolean addUser(User user);

    // 新增用户（只插入非空字段）
    boolean addUserSelective(User user);

    // 根据用户id删除
    boolean delUser(Long id);

    // 根据用户id查询
    User getUserById(Long id);

    // 根据用户id修改（只修改非空字段）
    boolean updateUserSelective(User user);

    // 根据用户id修改（全字段）
    boolean updateUser(User user);

    // 根据用户id查询用户及其饮食、运动记录（一对多）
    User getUserWithRecords(Integer uid);

    // 查询全部用户及其关联记录（一对多）
    List<User> getAllUsersWithRecords();

    // 查询全部用户
    List<User> getAllUser();

    // ==================== 用户注册业务 ====================

    /**
     * 用户注册。
     * 返回 null 表示注册成功，返回字符串表示失败原因（直接给页面提示）。
     * 不用 boolean 是为了把“账号已存在”“密码太短”等原因告诉前端。
     */
    String register(User user);

    // 根据账号查询用户（注册时的账号重复验证用），查不到返回 null
    User getUserByAcc(String account);

    // ==================== 用户登录 ====================

    /**
     * 用户登录：按账号和密码校验。
     * 登录成功返回用户信息（首页显示个人信息用），账号或密码错误返回 null。
     */
    User login(String account, String pwd);

    // ==================== 用户管理（分页/条件查询） ====================

    // 分页查询（不带条件）
    PageInfo<User> getUserPage(int pageNum, int pageSize);

    // 分页条件查询：keyword 为用户编号（精确）、账号或姓名（模糊），传 null 或空串查询全部
    PageInfo<User> getUserPage(int pageNum, int pageSize, String keyword);
}
