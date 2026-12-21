package com.demo.chat;

/*import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

}
application固定前缀
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.demo.chat.mapper.UserMapper;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@SpringBootApplication
@MapperScan("com.demo.chat.mapper")
public class DemoApplication {

    @RequestMapping("/hello")//把方法请求投射到根路径也就是8081/
    String home() {
        return "Hello World!";
    }

    private final UserMapper userMapper;
    public DemoApplication(UserMapper userMapper) {   // ← 注入写在这里
        this.userMapper = userMapper;
    }
    @GetMapping("/user/{id}")
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class,args);//args是命令行参数，终端运行可用
    }
}
*/
import com.demo.chat.entity.User;
import com.demo.chat.mapper.UserMapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

//@RestController
@SpringBootApplication
//@MapperScan("com.demo.chat.mapper")
public class DemoApplication {
    //@Autowired
    //private UserMapper userMapper;//Autowired注入
    // 构造器注入：把 Mapper 拿进来
    //private  UserMapper userMApper;
    /*public DemoApplication(UserMapper userMapper) {
        this.userMapper = userMapper;
        }*/

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        }

    // 这个方法就是用来触发 SQL 的
    /*@GetMapping("/user/{id}")
    public User getUser(@PathVariable Long id) {//pathvariable，从url取值把地址当参数用
        return userMapper.selectById(id);   // ← 这里真正执行 SQL
        }*/
    }