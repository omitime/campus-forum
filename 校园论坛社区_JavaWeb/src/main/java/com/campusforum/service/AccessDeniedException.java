package com.campusforum.service;

/**
 * 越权操作异常 —— 作者 / 管理员权限校验失败时抛出。
 */
public class AccessDeniedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) {
        super(message);
    }
}
