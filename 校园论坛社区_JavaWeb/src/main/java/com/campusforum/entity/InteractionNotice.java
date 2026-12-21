package com.campusforum.entity;

import java.util.Date;

/**
 * 互动通知（点赞 / 插眼）的展示对象：谁对我的哪个帖子做了什么。
 */
public class InteractionNotice {

    private long id;
    private long actorId;
    private String actorName;
    private long postId;
    private String postTitle;
    private Date createdAt;
    private boolean noticeUnread;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isNoticeUnread() {
        return noticeUnread;
    }

    public void setNoticeUnread(boolean noticeUnread) {
        this.noticeUnread = noticeUnread;
    }
}
