package com.syh.service;

import com.github.pagehelper.PageInfo;
import com.syh.pojo.Message;

/**
 * 问答记录业务接口
 */
public interface MessageService {

    // 分页条件查询：keyword 按用户姓名或医生姓名模糊匹配，传 null 或空串查询全部
    PageInfo<Message> getMessagePage(int pageNum, int pageSize, String keyword);

    // 根据id查询问答记录（带提问用户和回复医生信息），查不到返回 null
    Message getMessageById(Integer id);

    // 编辑问答记录：用户、提问时间必填；是否回复为 0（未回复）时医生、回复内容、回复时间存空，
    // 为 1（已回复）时这三项必填且回复内容不超过 100 字
    boolean updateMessage(Message message);

    // 根据id删除问答记录
    boolean delMessage(Integer id);

    // 新增问答记录：用户必须存在，问题描述必填且不超过 100 字，提问时间必填；
    // 已回复时医生、回复内容、回复时间必填，未回复时这三项忽略并存空
    boolean addMessage(Message message);

    // 查询某位医生回复过的全部问答记录（按回复时间倒序），用于医生AI分析
    java.util.List<Message> getMessageByDoctorId(Integer d_id);
}
