package com.syh.service;

import com.syh.pojo.Admin;

import java.util.List;

/**
 * 管理员业务接口
 */
public interface AdminService {

    // 登录（查询）
    boolean login(String username, String password);

    // 注册（增）
    boolean register(Admin admin);

    // 注销（删除）
    boolean delAdmin(Integer id);

    // 编辑功能，第一步：查询
    Admin getAdminById(Integer id);

    // 编辑功能，第二步：修改
    boolean updateAdmin(Admin admin);

    // 查询全部管理员
    List<Admin> getAllAdmin();

    // 按条件搜索管理员
    List<Admin> getAdminBy(Admin admin);
}
