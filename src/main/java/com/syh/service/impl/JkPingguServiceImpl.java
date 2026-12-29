package com.syh.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.syh.dao.JkPingguMapper;
import com.syh.pojo.JkPinggu;
import com.syh.service.JkPingguService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 健康评估业务接口的实现类
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 jkPingguService
@Service("jkPingguService")
public class JkPingguServiceImpl implements JkPingguService {

    // 声明功能接口的对象，由 Spring 自动装配
    @Autowired
    private JkPingguMapper jkPingguMapper;

    @Override
    public boolean addJkPinggu(JkPinggu pinggu) {
        // 业务判断：记录不为空，且必须指定所属用户和诊断医生
        if (pinggu == null || pinggu.getUid() == null || pinggu.getUid() <= 0
                || pinggu.getD_id() == null || pinggu.getD_id() <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算新增成功
        return jkPingguMapper.insert(pinggu) > 0;
    }

    @Override
    public boolean delJkPinggu(Integer id) {
        // 业务判断：id 必须是正整数
        if (id == null || id <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算删除成功
        return jkPingguMapper.deleteByPrimaryKey(id) > 0;
    }

    @Override
    public JkPinggu getJkPingguById(Integer id) {
        // 业务判断：id 不合法时直接返回 null
        if (id == null || id <= 0) {
            return null;
        }
        return jkPingguMapper.selectByPrimaryKeyWithUserAndDoctor(id);
    }

    @Override
    public boolean updateJkPinggu(JkPinggu pinggu) {
        // 业务判断：记录不为空，且必须带主键 id、所属用户 uid 和诊断医生 d_id
        if (pinggu == null || pinggu.getId() == null || pinggu.getId() <= 0
                || pinggu.getUid() == null || pinggu.getUid() <= 0
                || pinggu.getD_id() == null || pinggu.getD_id() <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算修改成功
        return jkPingguMapper.updateByPrimaryKeySelective(pinggu) > 0;
    }

    @Override
    public PageInfo<JkPinggu> getJkPingguPage(int pageNum, int pageSize) {
        return getJkPingguPage(pageNum, pageSize, null);
    }

    @Override
    public PageInfo<JkPinggu> getJkPingguPage(int pageNum, int pageSize, String name) {
        // 页码、每页条数做兜底处理，避免非法参数
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1) {
            pageSize = 5;
        }
        // 分页插件：先设置分页参数，再执行查询（查询语句中会拼接筛选条件）
        PageHelper.startPage(pageNum, pageSize);
        String condition = (name == null || name.trim().isEmpty()) ? null : name.trim();
        List<JkPinggu> list = jkPingguMapper.selectPageWithUser(condition);
        return new PageInfo<>(list);
    }

    @Override
    public List<JkPinggu> getJkPingguByDoctorId(Integer d_id) {
        // 业务判断：医生编号不合法时返回空集合，避免无意义的查询
        if (d_id == null || d_id <= 0) {
            return java.util.Collections.emptyList();
        }
        return jkPingguMapper.selectByDoctorId(d_id);
    }
}
