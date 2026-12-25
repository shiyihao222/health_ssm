package com.syh.service;

import com.github.pagehelper.PageInfo;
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

    // 根据记录id查询（带所属用户信息），编辑页面需要显示用户编号/姓名
    SportRecord getSportRecordWithUser(Integer id);

    // 分页查询（不带条件）
    PageInfo<SportRecord> getSportRecordPage(int pageNum, int pageSize);

    // 分页条件查询：keyword 匹配用户编号或用户姓名（均为模糊匹配），
    // 传 null 或空串表示查询全部
    PageInfo<SportRecord> getSportRecordPage(int pageNum, int pageSize, String keyword);
}
