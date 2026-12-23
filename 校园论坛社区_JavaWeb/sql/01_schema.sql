-- =====================================================================
-- 校园论坛社区 · 数据库建表脚本
-- 数据库：MySQL 5.7+ / 8.0
-- 字符集：utf8mb4（支持中文、emoji）
-- 用法：mysql -u root -p < 01_schema.sql
--       或先在 MySQL 里执行：CREATE DATABASE campus_forum ... 再导入
-- =====================================================================

CREATE DATABASE IF NOT EXISTS campus_forum
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE campus_forum;

-- ---------------------------------------------------------------------
-- 用户表
-- role 取值：'USER'（学生） / 'ADMIN'（管理员）
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 版块表
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS t_board;
CREATE TABLE t_board (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  name        VARCHAR(50)  NOT NULL COMMENT '版块名',
  description VARCHAR(200) NOT NULL DEFAULT '' COMMENT '版块描述',
  sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='版块表';

-- ---------------------------------------------------------------------
-- 帖子表
-- pinned   ：置顶；featured：加精；deleted：软删除标记
-- reply_count / view_count：冗余统计字段，由 DAO 维护
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 回复表
-- floor：楼层号（同一帖子内从 1 递增）
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 敏感词表
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS t_sensitive_word;
CREATE TABLE t_sensitive_word (
  id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  word       VARCHAR(50) NOT NULL COMMENT '敏感词',
  created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_word (word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- ---------------------------------------------------------------------
-- 私信表（同学之间的私聊消息）
-- is_read：接收人是否已读（0 未读 / 1 已读）
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 帖子点赞表（一人对一帖只能点赞一次，取消即删行）
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 帖子插眼表（插眼 = 关注这个帖子；一人对一帖只能插眼一次）
-- ---------------------------------------------------------------------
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

-- ---------------------------------------------------------------------
-- 通知已读记录表：记录某用户读过哪条通知（评论 / 点赞 / 插眼）
-- notice_type 取值：comment / like / watch
-- notice_id 对应 t_reply.id / t_post_like.id / t_post_watch.id
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS t_notice_read;
CREATE TABLE t_notice_read (
  user_id     BIGINT      NOT NULL COMMENT '用户 id',
  notice_type VARCHAR(20) NOT NULL COMMENT '通知类型 comment/like/watch',
  notice_id   BIGINT      NOT NULL COMMENT '通知对应记录 id',
  read_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '已读时间',
  PRIMARY KEY (user_id, notice_type, notice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知已读记录表';

-- ---------------------------------------------------------------------
-- 系统通知表：管理员对帖子置顶 / 加精 / 删除后写给作者
-- notice_type 取值：pin / feature / delete
-- ---------------------------------------------------------------------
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
