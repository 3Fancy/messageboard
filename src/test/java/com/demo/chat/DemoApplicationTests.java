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
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j// 启动整个 Spring 容器
class DemoApplicationTests {

    @Autowired
    private UserMapper userMapper;   // 直接注入 Mapper

    @Test
    void testSelectById() {
        log.info("查询结果: {}", userMapper.selectById(1L));
    }
}