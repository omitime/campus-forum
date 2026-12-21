package com.campusforum.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 敏感词实体（管理员维护）。
 */
public class SensitiveWord implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String word;
    private Date createdAt;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
