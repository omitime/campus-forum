package com.campusforum.dao.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * 数据库连接工具类
 * 使用前先把 URL、用户名、密码改成你自己的 MySQL 配置
 */
public class DBUtil {

    // 数据库连接信息（改成你自己的）
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/campus_forum?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    // 加载 MySQL 驱动（只加载一次）
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    // 获取一个数据库连接
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
