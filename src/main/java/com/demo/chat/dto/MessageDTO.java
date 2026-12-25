package com.demo.chat.dto;

import lombok.Data;

@Data
public class MessageDTO {
    private String token;
    private String content;
    private Long parentId;
}
