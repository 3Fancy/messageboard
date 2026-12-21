package com.demo.chat.service;
import com.demo.chat.entity.User;
import com.demo.chat.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/*public interface UserService {
     根据 id 查用户
    User getById(Long id);
    登录校验，失败返回 null
    User login(String username, String password);
    }
*/

import com.demo.chat.dto.LoginDTO;
import com.demo.chat.dto.RegisterDTO;
import com.demo.chat.entity.User;

public interface UserService {

    User getById(Long id);

    /** 登录：直接收 DTO */
    User login(LoginDTO dto);

    /** 注册：直接收 DTO */
    User register(RegisterDTO dto);
}
