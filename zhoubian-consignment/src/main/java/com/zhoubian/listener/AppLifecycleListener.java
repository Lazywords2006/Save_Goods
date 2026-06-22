package com.zhoubian.listener;

import com.zhoubian.util.DbUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/** 应用生命周期监听：Web 应用卸载/停止时关闭数据库连接池。 */
@WebListener
public class AppLifecycleListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // 连接池在 DbUtil 静态初始化时按需创建，这里无需额外动作。
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DbUtil.shutdown();
    }
}
