package com.syh.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.syh.dao.MessageMapper;
import com.syh.pojo.Message;
import com.syh.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 问答记录业务实现
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 messageService
@Service("messageService")
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public PageInfo<Message> getMessagePage(int pageNum, int pageSize, String keyword) {
        // 页码兜底：小于 1 时查询第 1 页
        int currentPage = pageNum < 1 ? 1 : pageNum;
        // 开启分页（PageHelper 会对紧接着的第一条查询自动加 limit）
        PageHelper.startPage(currentPage, pageSize);
        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();
        List<Message> list = messageMapper.selectPageWithUserAndDoctor(kw);
        return new PageInfo<>(list);
    }

    @Override
    public Message getMessageById(Integer id) {
        if (id == null || id <= 0) {
            return null;
        }
        return messageMapper.selectByPrimaryKeyWithUserAndDoctor(id);
    }

    @Override
    public boolean updateMessage(Message message) {
        // 业务判断：记录id、所属用户、提问时间必须有效，是否回复只能为 0（未回复）/1（已回复）
        if (message == null || message.getId() == null || message.getId() <= 0
                || message.getUid() == null || message.getUid() <= 0
                || message.getAddtime() == null
                || message.getIsreply() == null
                || (message.getIsreply() != 0 && message.getIsreply() != 1)) {
            return false;
        }
        if (message.getIsreply() == 0) {
            // 未回复：医生、回复内容、回复时间统一存空
            message.setD_id(null);
            message.setReply(null);
            message.setUpdatetime(null);
        } else {
            // 已回复：医生、回复内容、回复时间都必须有值且回复内容不超过 100 字
            if (message.getD_id() == null || message.getD_id() <= 0
                    || message.getReply() == null || message.getReply().trim().isEmpty()
                    || message.getReply().trim().length() > 100
                    || message.getUpdatetime() == null) {
                return false;
            }
            message.setReply(message.getReply().trim());
        }
        return messageMapper.updateMessage(message) > 0;
    }

    @Override
    public boolean delMessage(Integer id) {
        if (id == null || id <= 0) {
            return false;
        }
        return messageMapper.deleteByPrimaryKey(id) > 0;
    }

    @Override
    public boolean addMessage(Message message) {
        // 业务判断：所属用户、问题描述、提问时间必须齐全，问题描述不超过数据库 varchar(100)
        if (message == null || message.getUid() == null || message.getUid() <= 0
                || message.getAsk() == null || message.getAsk().trim().isEmpty()
                || message.getAsk().trim().length() > 100
                || message.getAddtime() == null) {
            return false;
        }
        // 是否回复未传时按未回复处理，只允许 0（未回复）/1（已回复）
        Integer isReply = message.getIsreply();
        if (isReply == null) {
            isReply = 0;
        }
        if (isReply != 0 && isReply != 1) {
            return false;
        }
        message.setIsreply(isReply);

        if (isReply == 0) {
            // 未回复：医生、回复内容、回复时间统一存空
            message.setD_id(null);
            message.setReply(null);
            message.setUpdatetime(null);
        } else {
            // 已回复：医生、回复内容、回复时间都必须有值
            if (message.getD_id() == null || message.getD_id() <= 0
                    || message.getReply() == null || message.getReply().trim().isEmpty()
                    || message.getReply().trim().length() > 100
                    || message.getUpdatetime() == null) {
                return false;
            }
            message.setReply(message.getReply().trim());
        }

        message.setAsk(message.getAsk().trim());
        return messageMapper.insertMessage(message) > 0;
    }

    @Override
    public List<Message> getMessageByDoctorId(Integer d_id) {
        // 业务判断：医生编号不合法时返回空集合，避免无意义的查询
        if (d_id == null || d_id <= 0) {
            return java.util.Collections.emptyList();
        }
        return messageMapper.selectByDoctorId(d_id);
    }
}
