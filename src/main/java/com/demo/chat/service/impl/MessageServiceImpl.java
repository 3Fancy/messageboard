package com.demo.chat.service.impl;
import com.demo.chat.entity.Message;
import com.demo.chat.mapper.MessageMapper;
import com.demo.chat.service.MessageService;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
        // 全查一次，分出主留言和回复，再按 parent_id 组装整棵树
        List<Message> roots = new ArrayList<>();
        List<Message> replies = new ArrayList<>();
        for (Message m : messageMapper.selectAll()) {
            if (m.getParentId() == null) roots.add(m);
            else replies.add(m);
        }
        attachChildren(roots, replies);
        return roots;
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
        // 回复必须挂在真实存在的留言上
        if (message.getParentId() != null
                && messageMapper.selectById(message.getParentId()) == null) {
            throw new IllegalArgumentException("父留言不存在");
        }
        if (messageMapper.insert(message) <= 0) {
            throw new RuntimeException("发布失败");
        }
        return message;   // insert 后 message.getId() 已被 @Options 回填
    }

    @Override
    public boolean modify(Long id, Message message, String name) {
        if (message.getContent() == null || message.getContent().isBlank()) {
            throw new IllegalArgumentException("留言内容不能为空");
        }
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
    @Transactional
    public boolean remove(Long id, String name) {
        Message old = messageMapper.selectById(id);
        if (old == null) {
            return false;
        }
        if (!old.getName().equals(name)) {
            return false;   // 不是本人的留言，无权删除
        }
        deleteTree(id);   // 连同下面的回复一起删
        return true;
    }

    // 先删子回复再删自己，避免留下孤儿数据
    private void deleteTree(Long id) {
        for (Message child : messageMapper.selectByParentId(id)) {
            deleteTree(child.getId());
        }
        messageMapper.deleteById(id);
    }
    //重写
    @Override
    public Map<String, Object> listByPage(Integer pageNum, Integer pageSize) {

        int pn = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int ps = (pageSize == null || pageSize < 1) ? 10 : Math.min(pageSize, 50);
        int offset = (pn - 1) * ps;

        // ① 查这一页的主留言
        List<Message> roots = messageMapper.selectRootPage(offset, ps);

        // ② 一次查出所有回复，在内存里按 parent_id 挂成整棵树
        attachChildren(roots, messageMapper.selectReplies());

        // ③ 打包返回
        Map<String, Object> result = new HashMap<>();
        result.put("list", roots);
        result.put("pageNum", pn);
        result.put("pageSize", ps);
        result.put("total", messageMapper.countRoot());
        result.put("pages", (int) Math.ceil((double) messageMapper.countRoot() / ps));
        return result;
    }

    // 按 parent_id 把回复挂到各自的父节点上，支持任意层级
    private void attachChildren(List<Message> roots, List<Message> replies) {
        Map<Long, Message> byId = new HashMap<>();
        for (Message root : roots) byId.put(root.getId(), root);
        for (Message reply : replies) byId.put(reply.getId(), reply);
        for (Message reply : replies) {
            Message parent = byId.get(reply.getParentId());
            if (parent != null && parent != reply) {
                parent.getChildren().add(reply);
            }
        }
    }
}