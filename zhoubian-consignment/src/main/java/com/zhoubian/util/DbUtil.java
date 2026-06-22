package com.zhoubian.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具：基于 HikariCP 连接池复用连接。
 * 对外仍只暴露 {@link #getConnection()}，DAO 用法（try-with-resources 关闭即归还连接池）保持不变。
 */
public final class DbUtil {
    private static final String CONFIG_FILE = "db.properties";
    private static final HikariDataSource DATA_SOURCE;

    static {
        Properties props = new Properties();
        try (InputStream in = DbUtil.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Cannot find " + CONFIG_FILE + " in classpath.");
            }
            props.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("jdbc.url"));
        config.setUsername(props.getProperty("jdbc.username"));
        config.setPassword(props.getProperty("jdbc.password"));
        String driver = props.getProperty("jdbc.driver");
        if (driver != null && !driver.trim().isEmpty()) {
            config.setDriverClassName(driver.trim());
        }
        config.setPoolName("zhoubian-pool");
        config.setMaximumPoolSize(intProp(props, "jdbc.pool.maxSize", 10));
        config.setMinimumIdle(intProp(props, "jdbc.pool.minIdle", 2));
        config.setConnectionTimeout(30_000);
        // 不在启动时强制连库：DB 暂不可用也能部署，连接错误延迟到实际请求时以 SQLException 抛出（与原行为一致）
        config.setInitializationFailTimeout(-1);
        DATA_SOURCE = new HikariDataSource(config);
    }

    private DbUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    /** 应用关闭时释放连接池，由 {@code AppLifecycleListener} 调用，避免 Tomcat 卸载时泄漏连接与线程。 */
    public static void shutdown() {
        if (!DATA_SOURCE.isClosed()) {
            DATA_SOURCE.close();
        }
    }

    private static int intProp(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
