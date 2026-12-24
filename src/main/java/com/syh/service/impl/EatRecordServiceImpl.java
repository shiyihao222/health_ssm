package com.syh.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.syh.dao.EatRecordMapper;
import com.syh.pojo.EatRecord;
import com.syh.service.EatRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 饮食记录业务接口的实现类
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 eatRecordService
@Service("eatRecordService")
public class EatRecordServiceImpl implements EatRecordService {

    // 声明功能接口的对象，由 Spring 自动装配
    @Autowired
    private EatRecordMapper eatRecordMapper;

    @Override
    public boolean addEatRecord(EatRecord record) {
        // 业务判断：记录不为空，且必须指定所属用户
        if (!isValidNewRecord(record)) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算新增成功
        return eatRecordMapper.insert(record) > 0;
    }

    @Override
    public boolean addEatRecordSelective(EatRecord record) {
        if (!isValidNewRecord(record)) {
            return false;
        }
        return eatRecordMapper.insertSelective(record) > 0;
    }

    @Override
    public boolean delEatRecord(Long id) {
        // 业务判断：id 必须是正整数
        if (id == null || id <= 0) {
            return false;
        }
        // 业务判断：影响行数大于 0 才算删除成功
        return eatRecordMapper.deleteByPrimaryKey(id) > 0;
    }

    @Override
    public EatRecord getEatRecordById(Long id) {
        // 业务判断：id 不合法时直接返回 null
        if (id == null || id <= 0) {
            return null;
        }
        return eatRecordMapper.selectByPrimaryKey(id);
    }

    @Override
    public boolean updateEatRecordSelective(EatRecord record) {
        // 业务判断：必须能确定要修改哪条记录
        if (!isValidUpdateRecord(record)) {
            return false;
        }
        return eatRecordMapper.updateByPrimaryKeySelective(record) > 0;
    }

    @Override
    public boolean updateEatRecord(EatRecord record) {
        if (!isValidUpdateRecord(record)) {
            return false;
        }
        return eatRecordMapper.updateByPrimaryKey(record) > 0;
    }

    @Override
    public List<EatRecord> getEatRecordsByUid(Integer uid) {
        // 业务判断：uid 不合法时返回空集合，避免无意义的查询
        if (uid == null || uid <= 0) {
            return Collections.emptyList();
        }
        return eatRecordMapper.selectByUid(uid);
    }

    @Override
    public List<EatRecord> getAllEatRecordsWithUser() {
        return eatRecordMapper.selectAllWithUser();
    }

    @Override
    public EatRecord getEatRecordWithUser(Integer id) {
        // 业务判断：id 不合法时直接返回 null
        if (id == null || id <= 0) {
            return null;
        }
        return eatRecordMapper.selectByPrimaryKeyWithUser(id);
    }

    @Override
    public PageInfo<EatRecord> getEatRecordPage(int pageNum, int pageSize) {
        return getEatRecordPage(pageNum, pageSize, null);
    }

    @Override
    public PageInfo<EatRecord> getEatRecordPage(int pageNum, int pageSize, String keyword) {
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
        List<EatRecord> list = eatRecordMapper.selectPageWithUser(condition);
        return new PageInfo<>(list);
    }

    // 新增记录的业务判断：记录不为空，且所属用户 uid 必填
    private boolean isValidNewRecord(EatRecord record) {
        return record != null && record.getUid() != null && record.getUid() > 0;
    }

    // 修改记录的业务判断：记录不为空，且必须带主键 id
    private boolean isValidUpdateRecord(EatRecord record) {
        return record != null && record.getId() != null && record.getId() > 0;
    }
}
