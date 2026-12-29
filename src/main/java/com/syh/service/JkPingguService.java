package com.syh.service;

import com.github.pagehelper.PageInfo;
import com.syh.pojo.JkPinggu;

/**
 * 健康评估业务接口
 */
public interface JkPingguService {

    // 新增健康评估（record_time 由数据库取当前时间）
    boolean addJkPinggu(JkPinggu pinggu);

    // 根据id删除健康评估
    boolean delJkPinggu(Integer id);

    // 根据id查询健康评估（带所属用户和诊断医生），查不到返回 null
    JkPinggu getJkPingguById(Integer id);

    // 修改健康评估（只修改用户、医生、健康状态、诊断报告、分析）
    boolean updateJkPinggu(JkPinggu pinggu);

    // 分页查询（不带条件）
    PageInfo<JkPinggu> getJkPingguPage(int pageNum, int pageSize);

    // 分页条件查询：name 为用户姓名（模糊），传 null 或空串查询全部
    PageInfo<JkPinggu> getJkPingguPage(int pageNum, int pageSize, String name);

    // 查询某位医生做出的全部健康评估（按记录时间倒序），用于医生AI分析
    java.util.List<JkPinggu> getJkPingguByDoctorId(Integer d_id);
}
