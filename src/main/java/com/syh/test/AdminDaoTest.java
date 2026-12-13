package com.syh.test;

import com.syh.pojo.Admin;
import com.syh.service.AdminService;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;
import java.util.Scanner;

/**
 * 管理员业务功能测试类
 * 通过 Spring 配置文件获取业务对象，测试业务层功能
 */
public class AdminDaoTest {

    // Spring 容器对象：加载业务层配置文件
    private static ClassPathXmlApplicationContext context;
    // 管理员业务对象：由 Spring 容器创建并注入功能接口（DAO）
    private static AdminService adminService;

    // 控制台输入对象
    private Scanner sc = new Scanner(System.in);

    /**
     * 测试前加载 Spring 配置文件（spring-service.xml 已导入 spring-dao.xml），
     * 从容器中获取管理员业务对象
     */
    @BeforeClass
    public static void init() {
        context = new ClassPathXmlApplicationContext("springs/spring-service.xml");
        adminService = context.getBean("adminService", AdminService.class);
    }

    /**
     * 所有测试执行完后关闭容器，释放数据库连接
     */
    @AfterClass
    public static void destroy() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    public void getAllAdmin() {
        // 通过业务对象执行查询
        List<Admin> list = adminService.getAllAdmin();
        System.out.println("查询成功，共 " + list.size() + " 条记录:");
        for (Admin admin : list) {
            System.out.println(admin);
        }
    }

    /**
     * 测试登录
     */
    @Test
    public void login() {
        System.out.println("请输入您的登录账号:");
        String username = sc.next();
        System.out.println("请输入您的登录密码:");
        String password = sc.next();

        // 通过业务对象执行登录，返回业务判断结果
        boolean success = adminService.login(username, password);
        if (success) {
            System.out.println("登录成功....");
        } else {
            System.out.println("账号或密码错误，登录失败....");
        }
    }

    /**
     * 测试注册
     */
    @Test
    public void register() {
        System.out.println("请输入您的注册账号:");
        String username = sc.next();
        System.out.println("请输入您的注册密码:");
        String password = sc.next();
        System.out.println("请输入您的角色类型:");
        String role = sc.next();

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(password);
        admin.setRole(role);

        // 通过业务对象执行注册
        boolean success = adminService.register(admin);
        if (success) {
            System.out.println("注册成功....");
        } else {
            System.out.println("注册失败....");
        }
    }

    /**
     * 测试注销（删除管理员）
     */
    @Test
    public void delAdmin() {
        System.out.println("请输入您要注销的用户id:");
        Integer id = sc.nextInt();

        // 通过业务对象执行注销
        boolean success = adminService.delAdmin(id);
        if (success) {
            System.out.println("注销成功....");
        } else {
            System.out.println("注销失败，该id不存在....");
        }
    }

    /**
     * 测试编辑管理员信息
     */
    @Test
    public void updateAdmin() {
        System.out.println("请输入您要编辑的用户id:");
        Integer id = sc.nextInt();

        // 第一步：通过业务对象查询
        Admin admin = adminService.getAdminById(id);
        if (admin != null) {
            System.out.println("当前用户信息：" + admin);
            System.out.println("请输入您的修改账号:");
            String username = sc.next();
            System.out.println("请输入您的修改密码:");
            String password = sc.next();
            System.out.println("请输入您修改的角色类型:");
            String role = sc.next();

            admin.setUsername(username);
            admin.setPassword(password);
            admin.setRole(role);

            // 第二步：通过业务对象执行更新
            boolean success = adminService.updateAdmin(admin);
            if (success) {
                System.out.println("编辑成功....");
            } else {
                System.out.println("编辑失败....");
            }
        } else {
            System.out.println("查无此人....");
        }
    }

    /**
     * 测试根据Id查询管理员
     */
    @Test
    public void getAdminById() {
        System.out.println("请输入您要查询的用户id:");
        Integer id = sc.nextInt();

        // 通过业务对象执行查询
        Admin admin = adminService.getAdminById(id);
        if (admin != null) {
            System.out.println("查询成功....");
            System.out.println(admin);
        } else {
            System.out.println("查无此人....");
        }
    }

    /**
     * 测试根据任意条件查询
     */
    @Test
    public void getAdminBy() {
        System.out.println("请输入要查询的用户名:");
        String username = sc.next();
        System.out.println("请输入要查询的角色类型:");
        String role = sc.next();

        Admin condition = new Admin();
        if (!"".equals(username)) {
            condition.setUsername(username);
        }
        if (!"".equals(role)) {
            condition.setRole(role);
        }

        // 通过业务对象执行条件查询
        List<Admin> list = adminService.getAdminBy(condition);
        if (list != null && list.size() > 0) {
            System.out.println("查询成功，共 " + list.size() + " 条记录:");
            for (Admin admin : list) {
                System.out.println(admin);
            }
        } else {
            System.out.println("没有符合条件的管理员....");
        }
    }
}
