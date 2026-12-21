package com.campusforum.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体。
 *
 * 角色只有两种：
 *   USER  —— 普通学生
 *   ADMIN —— 管理员（可置顶、加精、删帖、维护敏感词）
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private long id;
    private String username;
    private String passwordHash;
    private String nickname;
    private String role;
    private Date createdAt;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
