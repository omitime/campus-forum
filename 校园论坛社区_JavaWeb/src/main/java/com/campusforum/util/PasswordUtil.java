package com.campusforum.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码工具：只保存密码的 SHA-256 摘要，不保存明文。
 * （课程设计演示用；正式环境应使用加盐、多次迭代的哈希算法。）
 */
public final class PasswordUtil {

    private static final String SALT = "campus-forum:";

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        if (raw == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((SALT + raw).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }

    public static boolean matches(String raw, String hash) {
        return hash != null && hash.equals(hash(raw));
    }
}
