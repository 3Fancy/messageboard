package com.demo.chat.service;

import com.demo.chat.entity.Message;

import java.util.List;
import java.util.Map;

public interface MessageService {

    /** 查全部留言 */
    List<Message> listAll();

    /** 按 id 查单条 */
    Message getById(Long id);

    /** 发布留言（message 里已带 content 和 name）*/
    Message create(Message message);

    /** 修改留言（username 用于校验是不是本人） */
    boolean modify(Long id, Message message, String name);

    /** 删除留言（username 用于校验是不是本人） */
    boolean remove(Long id, String name);

    /**分页*/
    Map<String, Object> listByPage(Integer pageNum, Integer pageSize);
}