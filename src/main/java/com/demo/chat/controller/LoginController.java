package com.demo.chat.controller;
import com.demo.chat.common.Result;
import com.demo.chat.common.TokenUtil;
import com.demo.chat.dto.LoginDTO;
import com.demo.chat.dto.RegisterDTO;
import com.demo.chat.entity.User;
import com.demo.chat.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Slf4j
public class LoginController {
    @Autowired
    public UserService userService;
    /*也可以用构造器注入的方法
    private final UserService userService;
    @RequiredArgsConstructor 自动给所有final字段生成构造器，spring会自动注入
    public UserController(UserService userService) {
        this.userService = userService;
    }
    */
    @PostMapping("/register")
    public Result<User> register(@RequestBody RegisterDTO dto) {
        User user = userService.register(dto);
        user.setPassword(null);                    // 密码不回传
        return Result.ok("注册成功", user);
    }
    /*@GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {//object可以装所有东西，因为所有类都继承自object类
        User user = userService.getById(id);//接受getbyid中的user对象给只能接受类型是user的的user变量
        //创建一个空的map对象
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("code", 200);
            result.put("msg", "查询成功");
            result.put("data", user);
        } else {
            result.put("code", 404);
            result.put("msg", "用户不存在");
            result.put("data", null);
        }
        return result;
    }*/
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.ok(user);
    }
    /*@PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {//Jackson 自动把 JSON 转成 Map
        String name = params.get("name");
        String password = params.get("password");

        User user = userService.login(name, password);

        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("code", 200);
            result.put("msg", "登录成功");
            result.put("data", user);
        } else {
            result.put("code", 401);
            result.put("msg", "用户名或密码错误");
            result.put("data", null);
        }
        return result;
    }*/

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO dto) {
        User user = userService.login(dto);
        if (user == null) {
            log.warn("登录失败: name={}", dto.getName());
            return Result.fail(401, "用户名或密码错误");
        }
        String token = TokenUtil.generate(user.getName());

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);      // 密码已在 Service 里清掉
        data.put("token", token);    // 前端存下来，之后每次带上
        log.info("登录成功: name={}", dto.getName());
        return Result.ok("登录成功", data);
    }
}