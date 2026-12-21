/*package com.demo.chat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DemoApplicationTests {

    @Test
    void contextLoads() {
    }

}
*/
package com.demo.chat;

import com.demo.chat.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest   // 启动整个 Spring 容器
class DemoApplicationTests {

    @Autowired
    private UserMapper userMapper;   // 直接注入 Mapper

    @Test
    void testSelectById() {
        System.out.println(userMapper.selectById(1L));
    }
}