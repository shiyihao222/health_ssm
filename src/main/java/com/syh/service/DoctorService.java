package com.syh.service;

import com.syh.pojo.Doctor;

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
}
