package com.demo.chat.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MessageDTO {
    private String token;
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 500, message = "留言内容最多 500 字")
    private String content;
    private Long parentId;
}
