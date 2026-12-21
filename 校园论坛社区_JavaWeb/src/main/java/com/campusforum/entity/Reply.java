package com.campusforum.entity;

import java.io.Serializable;
import java.util.Date;

/**
 * 回复实体。floor 为楼层号（该帖下第几条回复）。
 */
public class Reply implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private long postId;
    private long authorId;
    private String authorName;
    private String authorUsername;
    private String content;
    private int floor;
    private boolean deleted;
    private Date createdAt;
    /** 仅用于“我的页面”展示：回复所属帖子的标题（非数据库字段）。 */
    private String postTitle;
    /** 仅用于“评论”通知页展示：这条回复是否未读（非数据库字段）。 */
    private boolean noticeUnread;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getPostId() {
        return postId;
    }

    public void setPostId(long postId) {
        this.postId = postId;
    }

    public long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }

    public boolean isNoticeUnread() {
        return noticeUnread;
    }

    public void setNoticeUnread(boolean noticeUnread) {
        this.noticeUnread = noticeUnread;
    }
}
