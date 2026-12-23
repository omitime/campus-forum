package com.campusforum.entity;

import java.util.Date;

/**
 * 系统通知：管理员对用户帖子执行置顶、加精、删除后写给作者的消息。
 * noticeType 取值：pin / feature / delete
 */
public class SystemNotice {

    public static final String TYPE_PIN = "pin";
    public static final String TYPE_FEATURE = "feature";
    public static final String TYPE_DELETE = "delete";

    private long id;
    private long userId;
    private long actorId;
    private String actorName;
    private long postId;
    private String postTitle;
    private String noticeType;
    private String content;
    private boolean read;
    private Date createdAt;

    /** 页面展示用标题。 */
    public String getTypeLabel() {
        if (TYPE_PIN.equals(noticeType)) {
            return "帖子被置顶";
        }
        if (TYPE_FEATURE.equals(noticeType)) {
            return "帖子被加精";
        }
        if (TYPE_DELETE.equals(noticeType)) {
            return "帖子被删除";
        }
        return "系统通知";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getActorId() {
        return actorId;
    }

    public void setActorId(long actorId) {
        this.actorId = actorId;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public long getPostId() {
        return postId;
    }

    public void setPostId(long postId) {
        this.postId = postId;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }

    public String getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(String noticeType) {
        this.noticeType = noticeType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
