package com.demo.chat.entity;
import lombok.Data;
import org.w3c.dom.Text;

import java.time.LocalDateTime;
@Data
public class Message {
    private Long id;
    private String name;
    private String content;
    private LocalDateTime updateTime;
}
