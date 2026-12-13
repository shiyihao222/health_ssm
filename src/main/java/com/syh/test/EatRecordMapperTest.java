package com.syh.test;

import com.syh.pojo.EatRecord;
import com.syh.service.EatRecordService;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.List;

/**
 * 饮食记录业务功能测试类
 * 通过 Spring 配置文件获取业务对象，测试业务层功能
 */
public class EatRecordMapperTest {

    // Spring 容器对象
    private static ClassPathXmlApplicationContext context;
    // 饮食记录业务对象
    private static EatRecordService eatRecordService;

    /**
     * 测试前加载 Spring 配置文件，获取饮食记录业务对象
     */
    @BeforeClass
    public static void init() {
        context = new ClassPathXmlApplicationContext("springs/spring-service.xml");
        eatRecordService = context.getBean("eatRecordService", EatRecordService.class);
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
    public void testGetAllEatRecord() {
        // 通过业务对象执行全查（多对一，带出用户信息）
        List<EatRecord> list = eatRecordService.getAllEatRecordsWithUser();
        list.forEach(eatRecord -> System.out.println(eatRecord));
    }
}
