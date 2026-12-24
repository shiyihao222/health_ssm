package com.syh.service;

import com.github.pagehelper.PageInfo;
import com.syh.pojo.EatRecord;

import java.util.List;

/**
 * 饮食记录业务接口
 */
public interface EatRecordService {

    // 新增饮食记录（全字段）
    boolean addEatRecord(EatRecord record);

    // 新增饮食记录（只插入非空字段）
    boolean addEatRecordSelective(EatRecord record);

    // 根据记录id删除
    boolean delEatRecord(Long id);

    // 根据记录id查询
    EatRecord getEatRecordById(Long id);

    // 根据记录id修改（只修改非空字段）
    boolean updateEatRecordSelective(EatRecord record);

    // 根据记录id修改（全字段）
    boolean updateEatRecord(EatRecord record);

    // 根据用户id查询该用户的全部饮食记录
    List<EatRecord> getEatRecordsByUid(Integer uid);

    // 查询全部饮食记录及所属用户（多对一）
    List<EatRecord> getAllEatRecordsWithUser();

    // 根据记录id查询（带所属用户信息），编辑页面需要显示用户姓名
    EatRecord getEatRecordWithUser(Integer id);

    // 分页查询（不带条件）
    PageInfo<EatRecord> getEatRecordPage(int pageNum, int pageSize);

    // 分页条件查询：keyword 为用户姓名（模糊）或用户编号（精确），
    // 传 null 或空串表示查询全部
    PageInfo<EatRecord> getEatRecordPage(int pageNum, int pageSize, String keyword);
}
