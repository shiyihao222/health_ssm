package com.syh.service.impl;

import com.syh.dao.AdminDao;
import com.syh.pojo.Admin;
import com.syh.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 管理员业务接口的实现类
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 adminService
@Service("adminService")
public class AdminServiceImpl implements AdminService {

    // 声明功能接口的对象
    // @Autowired:按类型自动装配，由 Spring 注入 AdminDao 的代理对象
    @Autowired
    private AdminDao adminDao;

    @Override
    public boolean login(String username, String password) {
        // 业务判断：账号、密码不能为空
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return false;
        }
        // 封装查询条件，执行登录查询
        Admin condition = new Admin();
        condition.setUsername(username);
        condition.setPassword(password);
        // 业务判断：查到管理员才算登录成功
        return adminDao.login(condition) != null;
    }

    @Override
    public boolean register(Admin admin) {
        // 业务判断：注册信息不能为空，账号、密码必填
        if (admin == null
                || admin.getUsername() == null || admin.getUsername().trim().isEmpty()
                || admin.getPassword() == null || admin.getPassword().trim().isEmpty()) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算注册成功
        return adminDao.register(admin) > 0;
    }

    @Override
    public boolean delAdmin(Integer id) {
        // 业务判断：id 必须是正整数
        if (id == null || id <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算注销成功
        return adminDao.delAdmin(id) > 0;
    }

    @Override
    public Admin getAdminById(Integer id) {
        // 业务判断：id 不合法时直接返回 null
        if (id == null || id <= 0) {
            return null;
        }
        return adminDao.getAdminById(id);
    }

    @Override
    public boolean updateAdmin(Admin admin) {
        // 业务判断：必须能确定要修改哪个管理员
        if (admin == null || admin.getId() == null || admin.getId() <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算修改成功
        return adminDao.updateAdmin(admin) > 0;
    }

    @Override
    public List<Admin> getAllAdmin() {
        return adminDao.getAllAdmin();
    }

    @Override
    public List<Admin> getAdminBy(Admin admin) {
        // 业务判断：没有查询条件时按查询全部处理
        if (admin == null) {
            admin = new Admin();
        }
        return adminDao.getAdminBy(admin);
    }
}
