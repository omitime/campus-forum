CREATE DATABASE IF NOT EXISTS campus_forum
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE campus_forum;

DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username      VARCHAR(50)  NOT NULL COMMENT '登录名，唯一',
  password_hash VARCHAR(128) NOT NULL COMMENT '密码哈希（SHA-256）',
  nickname      VARCHAR(50)  NOT NULL COMMENT '昵称',
  role          VARCHAR(10)  NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN',
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS t_board;
CREATE TABLE t_board (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  name        VARCHAR(50)  NOT NULL COMMENT '版块名',
  description VARCHAR(200) NOT NULL DEFAULT '' COMMENT '版块描述',
  sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='版块表';

DROP TABLE IF EXISTS t_post;
CREATE TABLE t_post (
  id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  board_id        BIGINT        NOT NULL COMMENT '所属版块',
  title           VARCHAR(200)  NOT NULL COMMENT '标题',
  content         TEXT          NOT NULL COMMENT '正文',
  author_id       BIGINT        NOT NULL COMMENT '作者（用户 id）',
  pinned          TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否置顶',
  featured        TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否加精',
  deleted         TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '是否软删除',
  reply_count     INT           NOT NULL DEFAULT 0 COMMENT '回复数',
  view_count      INT           NOT NULL DEFAULT 0 COMMENT '浏览数',
  delete_reason   VARCHAR(200)  NULL COMMENT '删除原因',
  deleted_by_name VARCHAR(50)   NULL COMMENT '删除人昵称',
  created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发帖时间',
  updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_board (board_id, deleted, pinned, created_at),
  KEY idx_author (author_id),
  KEY idx_search (title, content(191))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子表';

DROP TABLE IF EXISTS t_reply;
CREATE TABLE t_reply (
  id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  post_id    BIGINT       NOT NULL COMMENT '所属帖子',
  author_id  BIGINT       NOT NULL COMMENT '回复人（用户 id）',
  content    VARCHAR(2000) NOT NULL COMMENT '回复内容',
  floor      INT          NOT NULL DEFAULT 1 COMMENT '楼层号',
  deleted    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否软删除',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
  PRIMARY KEY (id),
  KEY idx_post (post_id, deleted, created_at),
  KEY idx_author (author_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='回复表';

DROP TABLE IF EXISTS t_sensitive_word;
CREATE TABLE t_sensitive_word (
  id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  word       VARCHAR(50) NOT NULL COMMENT '敏感词',
  created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_word (word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

DROP TABLE IF EXISTS t_private_message;
CREATE TABLE t_private_message (
  id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  from_user_id BIGINT        NOT NULL COMMENT '发送人（用户 id）',
  to_user_id   BIGINT        NOT NULL COMMENT '接收人（用户 id）',
  content      VARCHAR(1000) NOT NULL COMMENT '私信内容',
  is_read      TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '接收人是否已读',
  created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (id),
  KEY idx_private_dialog (from_user_id, to_user_id, created_at),
  KEY idx_private_to (to_user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信表';

DROP TABLE IF EXISTS t_post_like;
CREATE TABLE t_post_like (
  id         BIGINT     NOT NULL AUTO_INCREMENT COMMENT '主键',
  post_id    BIGINT     NOT NULL COMMENT '帖子 id',
  user_id    BIGINT     NOT NULL COMMENT '点赞人（用户 id）',
  created_at DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_post_like (post_id, user_id),
  KEY idx_like_user (user_id),
  KEY idx_like_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子点赞表';

DROP TABLE IF EXISTS t_post_watch;
CREATE TABLE t_post_watch (
  id         BIGINT     NOT NULL AUTO_INCREMENT COMMENT '主键',
  post_id    BIGINT     NOT NULL COMMENT '帖子 id',
  user_id    BIGINT     NOT NULL COMMENT '插眼人（用户 id）',
  created_at DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '插眼时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_post_watch (post_id, user_id),
  KEY idx_watch_user (user_id),
  KEY idx_watch_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帖子插眼表';

DROP TABLE IF EXISTS t_notice_read;
CREATE TABLE t_notice_read (
  user_id     BIGINT      NOT NULL COMMENT '用户 id',
  notice_type VARCHAR(20) NOT NULL COMMENT '通知类型 comment/like/watch',
  notice_id   BIGINT      NOT NULL COMMENT '通知对应记录 id',
  read_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '已读时间',
  PRIMARY KEY (user_id, notice_type, notice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读记录表';

DROP TABLE IF EXISTS t_system_notice;
CREATE TABLE t_system_notice (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT       NOT NULL COMMENT '接收人（帖子作者）',
  actor_id    BIGINT       NOT NULL COMMENT '操作人（管理员）',
  actor_name  VARCHAR(50)  NOT NULL COMMENT '操作人昵称快照',
  post_id     BIGINT       NOT NULL COMMENT '相关帖子 id',
  post_title  VARCHAR(200) NOT NULL COMMENT '帖子标题快照',
  notice_type VARCHAR(20)  NOT NULL COMMENT '类型 pin/feature/delete',
  content     VARCHAR(300) NOT NULL COMMENT '通知正文',
  is_read     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '接收人是否已读',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '产生时间',
  PRIMARY KEY (id),
  KEY idx_system_user (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统通知表';
