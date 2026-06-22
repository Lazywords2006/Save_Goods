package com.zhoubian.util;

import org.mindrot.jbcrypt.BCrypt;

/** 密码加密工具：基于 BCrypt 做加盐哈希与校验。 */
public final class PasswordUtil {
    private static final int COST = 10; // BCrypt 工作因子，2^10 轮

    private PasswordUtil() {
    }

    /** 生成 BCrypt 哈希（每次结果不同，自带随机盐）。 */
    public static String hash(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("密码不能为空。");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(COST));
    }

    /**
     * 校验明文密码是否匹配存储的哈希。
     * 存储值为空或非合法 BCrypt（例如历史明文数据）时一律视为不匹配，不抛异常。
     */
    public static boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(rawPassword, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
