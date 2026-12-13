package com.syh.test;

import com.syh.pojo.SportRecord;
import com.syh.service.SportRecordService;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;

/**
 * 运动记录业务功能测试类
 * 通过 Spring 配置文件获取业务对象，测试业务层功能
 */
public class SportRecordMapperTest {

    // Spring 容器对象
    private static ClassPathXmlApplicationContext context;
    // 运动记录业务对象
    private static SportRecordService sportRecordService;

    /**
     * 测试前加载 Spring 配置文件，获取运动记录业务对象
     */
    @BeforeClass
    public static void init() {
        context = new ClassPathXmlApplicationContext("springs/spring-service.xml");
        sportRecordService = context.getBean("sportRecordService", SportRecordService.class);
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
    public void testGetAllSportRecord() {
        // 通过业务对象执行全查（多对一，带出用户信息）
        List<SportRecord> list = sportRecordService.getAllSportRecordsWithUser();
        list.forEach(sportRecord -> System.out.println(sportRecord));
    }
}
