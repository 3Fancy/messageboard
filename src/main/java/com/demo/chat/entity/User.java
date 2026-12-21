package com.demo.chat.entity;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class User {
    private Long id;
    private String name;
    private Long password;
    private LocalDateTime createTime;
}
