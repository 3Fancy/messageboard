package com.demo.chat.service.impl;

import com.demo.chat.dto.LoginDTO;
import com.demo.chat.dto.RegisterDTO;
import com.demo.chat.entity.User;
import com.demo.chat.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements com.demo.chat.service.UserService {

    // ===== 注入 Mapper 只出现在这里 =====
    @Autowired
    private UserMapper userMapper;
    @Override//标记方法重写
    public User getById(Long id) {
        return userMapper.selectById(id);
    }
    @Override
    public User register(RegisterDTO dto) {
        if (userMapper.findByUsername(dto.getName()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        userMapper.register(dto.getName(), dto.getPassword());
        return userMapper.findByUsername(dto.getName());
    }
    /*@Override
    public User login(LoginDTO dto) {
        User user = userMapper.login(name, password);
        // 业务逻辑写在这里，不写在 Controller
        if (user == null) {
            return null;          // 账号或密码错误
        }
        user.setPassword(null);   // 密码不外传
        return user;
    }*/
    @Override
    public User login(LoginDTO dto) {
        User user = userMapper.login(dto.getName(), dto.getPassword());
        if (user == null) {
            return null;                 // Controller 会转成 401
        }
        user.setPassword(null);          // 密码不外传
        return user;
    }
}