package com.demo.chat.service.impl;

import com.demo.chat.dto.LoginDTO;
import com.demo.chat.dto.RegisterDTO;
import com.demo.chat.entity.User;
import com.demo.chat.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Service
public class UserServiceImpl implements com.demo.chat.service.UserService {
    //强度因子10
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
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
        String hash=encoder.encode(dto.getPassword());
        userMapper.register(dto.getName(),hash);//传入
        User user=userMapper.findByUsername(dto.getName());
        user.setPassword(null);
        return user;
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
        User user = userMapper.login(dto.getName());
        if (user == null) {
            return null;                 // Controller 会转成 401
        }
        if(!encoder.matches(dto.getPassword(),user.getPassword())){
            return null;
        }
        user.setPassword(null);          // 密码不外传
        return user;
    }
}