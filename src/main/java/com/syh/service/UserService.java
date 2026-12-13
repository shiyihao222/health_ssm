package com.syh.service;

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
}
