package com.syh.test;

import com.syh.pojo.EatRecord;
import com.syh.pojo.SportRecord;
import com.syh.pojo.User;
import com.syh.service.UserService;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;
import java.util.Scanner;

/**
 * 用户业务功能测试类
 * 通过 Spring 配置文件获取业务对象，测试业务层功能
 */
public class UserMapperTest {

    // Spring 容器对象
    private static ClassPathXmlApplicationContext context;
    // 用户业务对象
    private static UserService userService;

    // 控制台输入对象
    private Scanner sc = new Scanner(System.in);

    /**
     * 测试前加载 Spring 配置文件，获取用户业务对象
     */
    @BeforeClass
    public static void init() {
        context = new ClassPathXmlApplicationContext("springs/spring-service.xml");
        userService = context.getBean("userService", UserService.class);
    }

    /**
     * 测试后关闭容器
     */
    @AfterClass
    public static void destroy() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    public void testGetUserByIdWithRecords() {
        // 键盘输入要查询的用户uid
        System.out.println("请输入要查询的用户uid:");
        int uid = sc.nextInt();

        // 通过业务对象执行一对多查询（用户及其饮食、运动记录）
        User user = userService.getUserWithRecords(uid);
        if (user != null) {
            //打印用户本身信息
            System.out.println("用户信息:" + user.getUid() + " "
                    + user.getAccount() + " " + user.getName());
            //打印关联的饮食记录
            System.out.println("── 饮食记录 ──");
            for (EatRecord er : user.getEatRecordList()) {
                System.out.println(er);
            }
            //打印关联的运动记录
            System.out.println("── 运动记录 ──");
            for (SportRecord sr : user.getSportRecordList()) {
                System.out.println(sr);
            }
        } else {
            System.out.println("用户不存在....");
        }
    }

    @Test
    public void testGetAllUserWithRecords() {
        // 通过业务对象查询全部用户及其关联记录
        List<User> users = userService.getAllUsersWithRecords();

        //遍历每个用户，打印其关联的表
        for (User user : users) {
            System.out.println("======== 用户信息 ========");
            System.out.println("uid:" + user.getUid()
                    + " | 账号:" + user.getAccount()
                    + " | 姓名:" + user.getName());

            //打印关联表1：饮食记录
            System.out.println("── 饮食记录（" + user.getEatRecordList().size() + "条）──");
            if (user.getEatRecordList().isEmpty()) {
                System.out.println("  （无）");
            }
            for (EatRecord er : user.getEatRecordList()) {
                System.out.println("  早餐:" + er.getBreakfast()
                        + " | 午餐:" + er.getLunch()
                        + " | 晚餐:" + er.getDinner());
            }

            //打印关联表2：运动记录
            System.out.println("── 运动记录（" + user.getSportRecordList().size() + "条）──");
            if (user.getSportRecordList().isEmpty()) {
                System.out.println("  （无）");
            }
            for (SportRecord sr : user.getSportRecordList()) {
                System.out.println("  项目:" + sr.getExerciseEvent()
                        + " | 时长:" + sr.getExerciseDuration()
                        + " | 内容:" + sr.getExerciseContent());
            }
            System.out.println();
        }
    }
}
