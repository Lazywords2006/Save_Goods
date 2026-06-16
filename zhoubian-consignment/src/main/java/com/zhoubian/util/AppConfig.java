package com.zhoubian.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 读取 db.properties 中的应用级配置（上传目录、OCR 密钥等）。
 * 与 {@link DbUtil} 共用同一份配置文件，但只负责非数据库的配置项。
 */
public final class AppConfig {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                PROPERTIES.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private AppConfig() {
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        String value = PROPERTIES.getProperty(key);
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }
}
