package com.syh.test;

import com.syh.pojo.JkXinxi;
import com.syh.pojo.User;
import com.syh.service.JkXinxiService;
import com.syh.service.UserService;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * 健康信息业务功能测试类
 * 通过 Spring 配置文件获取业务对象，测试业务层功能
 */
public class JkXinxiMapperTest {

    // Spring 容器对象
    private static ClassPathXmlApplicationContext context;
    // 健康信息业务对象
    private static JkXinxiService jkXinxiService;
    // 用户业务对象（录入、修改健康信息时需要先查询用户列表）
    private static UserService userService;

    Scanner sc = new Scanner(System.in);

    /**
     * 测试前加载 Spring 配置文件，获取业务对象
     */
    @BeforeClass
    public static void init() {
        context = new ClassPathXmlApplicationContext("springs/spring-service.xml");
        jkXinxiService = context.getBean("jkXinxiService", JkXinxiService.class);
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

    // ============ 1.录入健康信息 ============
    @Test
    public void addJKXinXi() {
        // 1.先通过业务对象查询全部用户,供选择
        List<User> list = userService.getAllUser();
        list.forEach(user ->
                System.out.println(user.getUid() + "\t\t" + user.getName() + "\t\t" + user.getIdCard()));
        System.out.println("请选择要录入体检信息的用户:");
        Integer uid = sc.nextInt();

        // 校验用户是否存在
        boolean flag = false;
        for (User user : list) {
            if (uid.equals(user.getUid())) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            System.out.println("您选择的用户不存在,请查证后重新选择....");
            return;
        }

        // 2.录入体检信息
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        System.out.println("请输入您体检的身高:(单位cm)");
        Integer height = sc.nextInt();
        map.put("height", height);
        System.out.println("请输入您体检的体重:(单位kg)");
        Integer weight = sc.nextInt();
        map.put("weight", weight);
        System.out.println("请输入您体检的血压:(高压/低压)");
        String blood_pressure = sc.next();
        map.put("blood_pressure", blood_pressure);
        System.out.println("请输入您体检的心率:(次/分钟)");
        Integer heart_rate = sc.nextInt();
        map.put("heart_rate", heart_rate);

        // 3.通过业务对象调用录入功能
        boolean success = jkXinxiService.addJkXinxi(map);
        if (success) {
            System.out.println("录入成功....");
        } else {
            System.out.println("录入失败....");
        }
    }

    // ============ 2.删除健康信息 ============
    @Test
    public void delJKXinXi() {
        // 1.先通过业务对象展示全部健康信息(带关联用户名)
        List<JkXinxi> list = jkXinxiService.getAllJkXinxi();
        System.out.println("编号\t\t姓名\t\t身高\t\t体重\t\t血压\t\t心率");
        list.forEach(jk -> System.out.println(jk.getId() + "\t\t" + jk.getUser().getName()
                + "\t\t" + jk.getHeight() + "\t\t" + jk.getWeight()
                + "\t\t" + jk.getBloodPressure() + "\t\t" + jk.getHeartRate()));

        // 2.通过业务对象调用删除功能
        System.out.println("请输入要删除的健康信息编号:");
        Integer id = sc.nextInt();
        boolean success = jkXinxiService.delJkXinxi(id);
        if (success) {
            System.out.println("删除成功....");
        } else {
            System.out.println("删除失败....");
        }
    }

    // ============ 3.按id查询健康信息(打印关联用户信息) ============
    @Test
    public void getJkXinXiById() {
        System.out.println("请输入要查询的健康信息编号:");
        Integer id = sc.nextInt();

        // 通过业务对象执行查询
        JkXinxi jk = jkXinxiService.getJkXinxiById(id);
        if (jk != null) {
            System.out.println("===== 健康信息 =====");
            System.out.println("编号:" + jk.getId());
            System.out.println("身高:" + jk.getHeight());
            System.out.println("体重:" + jk.getWeight());
            System.out.println("血压:" + jk.getBloodPressure());
            System.out.println("心率:" + jk.getHeartRate());
            System.out.println("===== 关联用户信息 =====");
            System.out.println("用户id:" + jk.getUser().getUid());
            System.out.println("姓名:" + jk.getUser().getName());
            System.out.println("身份证:" + jk.getUser().getIdCard());
        } else {
            System.out.println("未找到该健康信息....");
        }
    }

    // ============ 4.修改健康信息(先改所属用户,再改其他信息) ============
    @Test
    public void updateJkXinXi() {
        System.out.println("请输入要修改的健康信息编号:");
        Integer id = sc.nextInt();

        // 1.先通过业务对象查出来回显
        JkXinxi jk = jkXinxiService.getJkXinxiById(id);
        if (jk == null) {
            System.out.println("未找到该健康信息....");
            return;
        }
        System.out.println("===== 原信息 =====");
        System.out.println("身高:" + jk.getHeight() + ",体重:" + jk.getWeight()
                + ",血压:" + jk.getBloodPressure() + ",心率:" + jk.getHeartRate()
                + ",所属用户id:" + jk.getUser().getUid()
                + ",所属用户:" + jk.getUser().getName());

        // 2.先修改所属用户:通过业务对象展示全部用户,校验输入的uid是否存在
        List<User> userList = userService.getAllUser();
        System.out.println("===== 可选用户列表 =====");
        userList.forEach(user ->
                System.out.println(user.getUid() + "\t\t" + user.getName() + "\t\t" + user.getIdCard()));
        System.out.println("请输入新的用户id:");
        Integer uid = sc.nextInt();

        boolean flag = false;
        for (User user : userList) {
            if (uid.equals(user.getUid())) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            System.out.println("目标用户不存在,修改失败....");
            return;
        }
        // 校验通过,把新uid设置到user对象中(业务层修改时使用user.uid)
        jk.getUser().setUid(uid);
        System.out.println("所属用户修改成功,当前用户id为:" + uid);

        // 3.再修改体检信息
        System.out.println("请输入新的身高:");
        String height = sc.next();
        jk.setHeight(height);
        System.out.println("请输入新的体重:");
        String weight = sc.next();
        jk.setWeight(weight);
        System.out.println("请输入新的血压:(高压/低压)");
        String bloodPressure = sc.next();
        jk.setBloodPressure(bloodPressure);
        System.out.println("请输入新的心率:");
        String heartRate = sc.next();
        jk.setHeartRate(heartRate);

        // 4.通过业务对象调用修改功能
        boolean success = jkXinxiService.updateJkXinxi(jk);
        if (success) {
            System.out.println("修改成功....");
        } else {
            System.out.println("修改失败....");
        }
    }

    // ============ 5.查询全部健康信息(打印关联用户信息) ============
    @Test
    public void getAllJKXinXi() {
        // 通过业务对象查询全部健康信息
        List<JkXinxi> list = jkXinxiService.getAllJkXinxi();

        System.out.println("健康信息总数:" + list.size());
        for (JkXinxi jk : list) {
            System.out.println("===== 健康信息 =====");
            System.out.println("编号:" + jk.getId()
                    + ",身高:" + jk.getHeight()
                    + ",体重:" + jk.getWeight()
                    + ",血压:" + jk.getBloodPressure()
                    + ",心率:" + jk.getHeartRate());
            System.out.println("----- 关联用户 -----");
            System.out.println("用户id:" + jk.getUser().getUid()
                    + ",姓名:" + jk.getUser().getName()
                    + ",身份证:" + jk.getUser().getIdCard());
        }
    }
}
