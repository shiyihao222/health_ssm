package com.syh.service;

import com.github.pagehelper.PageInfo;
import com.syh.pojo.Doctor;

import java.util.List;

/**
 * 医生业务接口
 */
public interface DoctorService {

    /**
     * 医生注册。
     * 返回 null 表示注册成功，返回字符串表示失败原因（直接给页面提示）。
     */
    String register(Doctor doctor);

    // 根据账号查询医生（注册时的账号重复验证用），查不到返回 null
    Doctor getDoctorByAcc(String account);

    // ==================== 医生登录 ====================

    /**
     * 医生登录：按账号和密码校验。
     * 登录成功返回医生信息（首页显示个人信息用），账号或密码错误返回 null。
     */
    Doctor login(String account, String pwd);

    // ==================== 医生管理（管理员端） ====================

    // 新增医生（只插入非空字段）
    boolean addDoctorSelective(Doctor doctor);

    // 根据医生id删除
    boolean delDoctor(Integer d_id);

    // 根据医生id查询
    Doctor getDoctorById(Integer d_id);

    // 根据医生id修改（只修改非空字段）
    boolean updateDoctorSelective(Doctor doctor);

    // 分页查询（不带条件）
    PageInfo<Doctor> getDoctorPage(int pageNum, int pageSize);

    // 分页条件查询：keyword 为医生编号（精确）、账号或姓名（模糊），传 null 或空串查询全部
    PageInfo<Doctor> getDoctorPage(int pageNum, int pageSize, String keyword);

    // 查询全部医生（供健康评估等功能的下拉列表使用）
    List<Doctor> getAllDoctor();
}
