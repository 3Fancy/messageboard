package com.demo.chat.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message="用户名不能为空")
    private String name;
    @NotBlank
    @Size(min = 6, max = 20, message = "密码长度需 6-20 位")
    private String password;
}
