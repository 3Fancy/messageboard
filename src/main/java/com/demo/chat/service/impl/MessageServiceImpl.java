package com.demo.chat.service.impl;

import com.demo.chat.entity.Message;
import com.demo.chat.mapper.MessageMapper;
import com.demo.chat.service.MessageService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;

    // 构造器注入，Spring 会自动把 MessageMapper 传进来
    public MessageServiceImpl(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    @Override
    public List<Message> listAll() {
        return messageMapper.selectAll();
    }

    @Override
    public Message getById(Long id) {
        return messageMapper.selectById(id);
    }

    @Override
    public Message create(Message message) {
        // 内容不能为空（表上 content 是 NOT NULL）
        if (message.getContent() == null || message.getContent().isBlank()) {
            throw new RuntimeException("留言内容不能为空");
        }
        // 留言人不能为空（正常流程里由 Controller 从 token 解析后塞进来）
        if (message.getName() == null || message.getName().isBlank()) {
            throw new RuntimeException("请先登录再留言");
        }
        if (messageMapper.insert(message) <= 0) {
            throw new RuntimeException("发布失败");
        }
        return message;   // insert 后 message.getId() 已被 @Options 回填
    }

    @Override
    public boolean modify(Long id, Message message, String name) {
        Message old = messageMapper.selectById(id);
        if (old == null) {
            return false;   // 留言不存在
        }
        if (!old.getName().equals(name)) {
            return false;   // 不是本人的留言，无权修改
        }
        message.setId(id);
        message.setName(old.getName());   // 留言人不许被改，强制用原值
        return messageMapper.update(message) > 0;
    }

    @Override
    public boolean remove(Long id, String name) {
        Message old = messageMapper.selectById(id);
        if (old == null) {
            return false;
        }
        if (!old.getName().equals(name)) {
            return false;   // 不是本人的留言，无权删除
        }
        return messageMapper.deleteById(id) > 0;
    }
}