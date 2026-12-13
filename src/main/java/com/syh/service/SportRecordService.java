package com.syh.service;

import com.syh.pojo.SportRecord;

import java.util.List;

/**
 * 运动记录业务接口
 */
public interface SportRecordService {

    // 新增运动记录（全字段）
    boolean addSportRecord(SportRecord record);

    // 新增运动记录（只插入非空字段）
    boolean addSportRecordSelective(SportRecord record);

    // 根据记录id删除
    boolean delSportRecord(Long id);

    // 根据记录id查询
    SportRecord getSportRecordById(Long id);

    // 根据记录id修改（只修改非空字段）
    boolean updateSportRecordSelective(SportRecord record);

    // 根据记录id修改（全字段）
    boolean updateSportRecord(SportRecord record);

    // 根据用户id查询该用户的全部运动记录
    List<SportRecord> getSportRecordsByUid(Integer uid);

    // 查询全部运动记录及所属用户（多对一）
    List<SportRecord> getAllSportRecordsWithUser();
}
