package com.campusforum.dao;

/**
 * 数据访问异常：数据库连不上、SQL 执行失败时统一抛出。
 * 不再由 DAO 吞掉异常返回 null / 空集合，避免把故障伪装成“没有数据”。
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
