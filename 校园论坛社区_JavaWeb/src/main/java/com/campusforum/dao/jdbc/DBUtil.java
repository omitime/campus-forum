package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 数据库连接工具类
 * 默认连接本机 MySQL（root / root），可通过系统属性或环境变量覆盖：
 *   -Dcampusforum.db.url=...      或 CAMPUS_FORUM_DB_URL
 *   -Dcampusforum.db.user=...     或 CAMPUS_FORUM_DB_USER
 *   -Dcampusforum.db.password=... 或 CAMPUS_FORUM_DB_PASSWORD
 */
public class DBUtil {

    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/campus_forum?useUnicode=true&characterEncoding=utf8"
                    + "&useSSL=false&serverTimezone=Asia/Shanghai&useConfigs=maxPerformance";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static final String URL =
            config("campusforum.db.url", "CAMPUS_FORUM_DB_URL", DEFAULT_URL);
    private static final String USER =
            config("campusforum.db.user", "CAMPUS_FORUM_DB_USER", DEFAULT_USER);
    private static final String PASSWORD =
            config("campusforum.db.password", "CAMPUS_FORUM_DB_PASSWORD", DEFAULT_PASSWORD);

    // 加载 MySQL 驱动（只加载一次）
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DataAccessException("MySQL 驱动加载失败，请检查 mysql-connector-j 依赖", e);
        }
    }

    private DBUtil() {
    }

    // 获取一个数据库连接
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * 在一个数据库事务里执行 work：正常结束提交，抛异常回滚。
     * 事务内的所有 SQL 必须使用回调传入的同一个 Connection。
     */
    public static <T> T inTransaction(TransactionWork<T> work) {
        try (Connection conn = getConnection()) {
            boolean oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                T result = work.execute(conn);
                conn.commit();
                return result;
            } catch (SQLException e) {
                rollbackQuietly(conn, e);
                throw new DataAccessException("数据库事务执行失败", e);
            } catch (RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(oldAutoCommit);
                } catch (SQLException ignored) {
                    // 连接即将关闭，恢复失败不影响事务结果
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("数据库事务执行失败", e);
        }
    }

    /** 事务回调：使用传入的 Connection 执行 SQL，可抛 SQLException 触发回滚。 */
    public interface TransactionWork<T> {
        T execute(Connection conn) throws SQLException;
    }

    private static void rollbackQuietly(Connection conn, Exception original) {
        try {
            conn.rollback();
        } catch (SQLException e) {
            original.addSuppressed(e);
        }
    }

    private static String config(String propertyName, String envName, String defaultValue) {
        String value = System.getProperty(propertyName);
        if (value != null) {
            return value;
        }
        value = System.getenv(envName);
        if (value != null) {
            return value;
        }
        return defaultValue;
    }

    /** 生成 count 个以逗号分隔的 SQL 占位符，供 IN (?, ?, ...) 使用。 */
    static String placeholders(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append('?');
        }
        return sb.toString();
    }
}
