package com.demo.chat.dto;
import lombok.Data;

@Data
public class MessagePageDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}