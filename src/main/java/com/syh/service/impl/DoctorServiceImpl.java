package com.syh.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.syh.dao.DoctorMapper;
import com.syh.pojo.Doctor;
import com.syh.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医生业务接口的实现类
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 doctorService
@Service("doctorService")
public class DoctorServiceImpl implements DoctorService {

    // 声明功能接口的对象，由 Spring 自动装配
    @Autowired
    private DoctorMapper doctorMapper;

    /**
     * 医生注册：先做业务校验，校验通过才调用 dao 写库。
     * 返回 null 表示成功；返回字符串表示失败原因，控制器直接放进 JSON 给页面。
     */
    @Override
    public String register(Doctor doctor) {
        // 业务判断：账号/密码/姓名等信息必须合规，且账号不能重复
        String error = validateRegister(doctor);
        if (error != null) {
            return error;
        }

        // 去掉首尾空格再入库，避免" 123456"和"123456"被当成两个账号
        doctor.setD_account(doctor.getD_account().trim());
        doctor.setD_pwd(doctor.getD_pwd().trim());
        doctor.setD_name(doctor.getD_name().trim());
        doctor.setPro_title(doctor.getPro_title().trim());
        doctor.setPhone(doctor.getPhone().trim());
        doctor.setEmail(doctor.getEmail().trim());
        doctor.setId_card(doctor.getId_card().trim().toUpperCase());

        // 业务判断：影响行数大于 0 才算注册成功
        return doctorMapper.register(doctor) > 0 ? null : "注册失败，请稍后重试";
    }

    @Override
    public Doctor getDoctorByAcc(String account) {
        // 业务判断：账号为空时不用查库，直接返回 null
        if (account == null || account.trim().isEmpty()) {
            return null;
        }
        return doctorMapper.getDoctorByAcc(account.trim());
    }

    // ==================== 医生登录业务实现 ====================

    @Override
    public Doctor login(String account, String pwd) {
        // 业务判断：账号、密码不能为空
        if (account == null || account.trim().isEmpty()
                || pwd == null || pwd.trim().isEmpty()) {
            return null;
        }
        // 业务判断：账号和密码同时匹配才算登录成功
        return doctorMapper.login(account, pwd);
    }

    // ==================== 医生管理（管理员端） ====================

    @Override
    public boolean addDoctorSelective(Doctor doctor) {
        // 业务判断：账号、密码必填
        if (!isValidNewDoctor(doctor)) {
            return false;
        }
        return doctorMapper.insertSelective(doctor) > 0;
    }

    @Override
    public boolean delDoctor(Integer d_id) {
        // 业务判断：id 必须是正整数
        if (d_id == null || d_id <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算删除成功
        return doctorMapper.deleteByPrimaryKey(d_id) > 0;
    }

    @Override
    public Doctor getDoctorById(Integer d_id) {
        // 业务判断：id 不合法时直接返回 null
        if (d_id == null || d_id <= 0) {
            return null;
        }
        return doctorMapper.selectByPrimaryKey(d_id);
    }

    @Override
    public boolean updateDoctorSelective(Doctor doctor) {
        // 业务判断：必须能确定要修改哪个医生
        if (doctor == null || doctor.getD_id() == null || doctor.getD_id() <= 0) {
            return false;
        }
        return doctorMapper.updateByPrimaryKeySelective(doctor) > 0;
    }

    @Override
    public PageInfo<Doctor> getDoctorPage(int pageNum, int pageSize) {
        return getDoctorPage(pageNum, pageSize, null);
    }

    @Override
    public PageInfo<Doctor> getDoctorPage(int pageNum, int pageSize, String keyword) {
        // 页码、每页条数做兜底处理，避免非法参数
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1) {
            pageSize = 5;
        }
        // 分页插件：先设置分页参数，再执行查询（查询语句中会拼接筛选条件）
        PageHelper.startPage(pageNum, pageSize);
        String condition = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();
        List<Doctor> list = doctorMapper.selectPage(condition);
        return new PageInfo<>(list);
    }

    @Override
    public List<Doctor> getAllDoctor() {
        return doctorMapper.selectAll();
    }

    // 新增医生的业务判断：医生对象不为空，账号和密码必填
    private boolean isValidNewDoctor(Doctor doctor) {
        return doctor != null
                && doctor.getD_account() != null && !doctor.getD_account().trim().isEmpty()
                && doctor.getD_pwd() != null && !doctor.getD_pwd().trim().isEmpty();
    }

    /**
     * 注册信息的业务校验：非空 + 长度 + 格式 + 账号唯一。
     * 与页面 JS 的校验保持一致，防止绕过前端直接调接口。
     */
    private String validateRegister(Doctor doctor) {
        if (doctor == null) {
            return "注册信息不能为空";
        }
        if (isBlank(doctor.getD_account())) {
            return "注册账号不能为空";
        }
        if (doctor.getD_account().trim().length() < 6) {
            return "注册账号不得低于 6 位";
        }
        // 账号重复验证：能查到记录说明已被注册
        if (getDoctorByAcc(doctor.getD_account()) != null) {
            return "该账号已注册，请更换账号";
        }
        if (isBlank(doctor.getD_pwd())) {
            return "注册密码不能为空";
        }
        if (doctor.getD_pwd().trim().length() < 6) {
            return "注册密码不得低于 6 位";
        }
        // 姓名至少 2 个汉字
        if (isBlank(doctor.getD_name()) || !doctor.getD_name().trim().matches("^[\\u4e00-\\u9fa5]{2,}$")) {
            return "姓名至少 2 个汉字";
        }
        // 职称必须从给定选项中选择
        if (isBlank(doctor.getPro_title()) || !doctor.getPro_title().trim().matches("^(助理医师|住院医师|主治医师|副主任医师|主任医师)$")) {
            return "请选择医生职称";
        }
        if (isBlank(doctor.getGender())) {
            return "请选择性别";
        }
        if (doctor.getAge() == null || doctor.getAge() < 0 || doctor.getAge() > 150) {
            return "年龄不得低于 0 岁且不得超过 150 岁";
        }
        // 电话：11 位手机号
        if (isBlank(doctor.getPhone()) || !doctor.getPhone().trim().matches("^1[3-9]\\d{9}$")) {
            return "请输入正确的 11 位手机号码";
        }
        // 邮箱：xx@xx.xx
        if (isBlank(doctor.getEmail())
                || !doctor.getEmail().trim().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "请输入正确的邮箱地址";
        }
        // 身份证：18 位，末位可为 X，且校验码必须正确
        if (isBlank(doctor.getId_card()) || !isValidIdCard(doctor.getId_card().trim())) {
            return "身份证号不合规，请检查后重新输入";
        }
        return null;
    }

    // 18 位身份证校验：格式 + 出生日期 + 最后一位校验码（GB 11643-1999）
    private boolean isValidIdCard(String idCard) {
        if (!idCard.matches("^\\d{17}[\\dXx]$")) {
            return false;
        }
        // 出生日期段 7-14 位必须是真实存在的日期
        String birthday = idCard.substring(6, 14);
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
            sdf.setLenient(false);
            sdf.parse(birthday);
        } catch (java.text.ParseException e) {
            return false;
        }
        // 校验码：前 17 位加权求和后取模，对照校验码表
        int[] weight = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        char[] checkCode = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (idCard.charAt(i) - '0') * weight[i];
        }
        return checkCode[sum % 11] == Character.toUpperCase(idCard.charAt(17));
    }

    // 判断字符串是否为空（null 或只有空白字符）
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
