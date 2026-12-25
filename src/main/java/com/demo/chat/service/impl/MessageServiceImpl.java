package com.demo.chat.service.impl;
import com.demo.chat.entity.Message;
import com.demo.chat.mapper.MessageMapper;
import com.demo.chat.service.MessageService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    //重写
    @Override
    public Map<String, Object> listByPage(Integer pageNum, Integer pageSize) {

        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 50);
        int offset = (pn - 1) * ps;

        // ① 查这一页的主留言
        List<Message> roots = messageMapper.selectRootPage(offset, ps);

        // ② 给每条主留言挂上它的直接回复 —— 就这一个 for 循环
        for (Message root : roots) {
            root.setChildren(messageMapper.selectByParentId(root.getId()));
        }

        // ③ 打包返回
        Map<String, Object> result = new HashMap<>();
        result.put("list", roots);
        result.put("pageNum", pn);
        result.put("pageSize", ps);
        result.put("total", messageMapper.countRoot());
        result.put("pages", (int) Math.ceil((double) messageMapper.countRoot() / ps));
        return result;
    }
}