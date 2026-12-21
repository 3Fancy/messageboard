package com.demo.chat.common;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class TokenUtil {
    // 生成：把"用户名:时间戳"编码成一串字符
    public static String generate(String name) {
        String raw = name + ":" + System.currentTimeMillis();
        return Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }
    // 解析：解出用户名，失败返回 null
    public static String parse(String token) {
        try {
            String raw = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
            return raw.split(":")[0];
        } catch (Exception e) {
            return null;
        }
    }
}