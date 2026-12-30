package com.demo.chat.common;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class TokenUtil {
    // token 有效期 7 天；签名密钥从环境变量读，本地开发用默认值
    private static final long EXPIRE_MS = 7L * 24 * 60 * 60 * 1000;
    private static final String SECRET = System.getenv().getOrDefault("TOKEN_SECRET", "messageboard-dev-secret");

    // 生成：把"用户名:时间戳:签名"编码成一串字符
    public static String generate(String name) {
        String payload = name + ":" + System.currentTimeMillis();
        String raw = payload + ":" + sign(payload);
        return Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    // 解析：校验签名、格式与有效期，失败返回 null
    public static String parse(String token) {
        if (token == null || token.isBlank()) return null;
        try {
            String raw = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
            int signSep = raw.lastIndexOf(':');
            if (signSep <= 0) return null;
            String payload = raw.substring(0, signSep);
            String signature = raw.substring(signSep + 1);
            // 常量时间比较，避免时序侧信道
            if (!MessageDigest.isEqual(signature.getBytes(StandardCharsets.UTF_8),
                    sign(payload).getBytes(StandardCharsets.UTF_8))) return null;
            int timeSep = payload.lastIndexOf(':');
            if (timeSep <= 0) return null;
            long time = Long.parseLong(payload.substring(timeSep + 1));
            long age = System.currentTimeMillis() - time;
            if (age < 0 || age > EXPIRE_MS) return null;
            String name = payload.substring(0, timeSep);
            return name.isBlank() ? null : name;
        } catch (Exception e) {
            return null;
        }
    }

    // HMAC-SHA256 签名：payload 被改动后签名对不上，无法伪造
    private static String sign(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("token 签名失败", e);
        }
    }
}
