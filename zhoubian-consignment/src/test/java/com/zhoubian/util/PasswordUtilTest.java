package com.zhoubian.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    @DisplayName("哈希后用原密码可校验通过")
    void hashThenMatches() {
        String hash = PasswordUtil.hash("secret123");
        assertTrue(PasswordUtil.matches("secret123", hash));
    }

    @Test
    @DisplayName("错误密码不匹配")
    void wrongPasswordDoesNotMatch() {
        String hash = PasswordUtil.hash("secret123");
        assertFalse(PasswordUtil.matches("wrong-password", hash));
    }

    @Test
    @DisplayName("同一密码两次哈希结果不同（自带随机盐）")
    void hashIsSalted() {
        assertNotEquals(PasswordUtil.hash("same"), PasswordUtil.hash("same"));
    }

    @Test
    @DisplayName("历史明文/非法哈希一律视为不匹配，不抛异常")
    void legacyPlaintextTreatedAsNoMatch() {
        assertFalse(PasswordUtil.matches("admin123", "admin123"));
    }

    @Test
    @DisplayName("存储哈希为空时不匹配")
    void nullStoredHashIsNoMatch() {
        assertFalse(PasswordUtil.matches("anything", null));
    }

    @Test
    @DisplayName("对 null 明文哈希抛出参数异常")
    void hashRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hash(null));
    }
}
