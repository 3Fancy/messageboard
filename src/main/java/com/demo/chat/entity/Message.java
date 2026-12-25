package com.demo.chat.entity;
import lombok.Data;
import org.w3c.dom.Text;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Message {
    private Long id;
    private String name;
    private String content;
    private LocalDateTime updateTime;
    private Long parentId;
    private List<Message> children = new ArrayList<>();
}
