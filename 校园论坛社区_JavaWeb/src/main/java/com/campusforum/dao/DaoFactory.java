package com.campusforum.dao;

import com.campusforum.dao.jdbc.JdbcBoardDao;
import com.campusforum.dao.jdbc.JdbcPostLikeDao;
import com.campusforum.dao.jdbc.JdbcPostDao;
import com.campusforum.dao.jdbc.JdbcPrivateMessageDao;
import com.campusforum.dao.jdbc.JdbcPostWatchDao;
import com.campusforum.dao.jdbc.JdbcReplyDao;
import com.campusforum.dao.jdbc.JdbcSensitiveWordDao;
import com.campusforum.dao.jdbc.JdbcUserDao;

/**
 * 数据访问工厂，统一管理各个 DAO 对象
 * 现在用 JDBC 实现，如果需要换回内存实现，把下面的 new JdbcXxxDao() 改成 new MemoryXxxDao() 即可
 */
public final class DaoFactory {

    private static final UserDao userDao = new JdbcUserDao();
    private static final BoardDao boardDao = new JdbcBoardDao();
    private static final PostDao postDao = new JdbcPostDao();
    private static final ReplyDao replyDao = new JdbcReplyDao();
    private static final SensitiveWordDao sensitiveWordDao = new JdbcSensitiveWordDao();
    private static final PrivateMessageDao privateMessageDao = new JdbcPrivateMessageDao();
    private static final PostLikeDao postLikeDao = new JdbcPostLikeDao();
    private static final PostWatchDao postWatchDao = new JdbcPostWatchDao();

    public static UserDao userDao() {
        return userDao;
    }

    public static BoardDao boardDao() {
        return boardDao;
    }

    public static PostDao postDao() {
        return postDao;
    }

    public static ReplyDao replyDao() {
        return replyDao;
    }

    public static SensitiveWordDao sensitiveWordDao() {
        return sensitiveWordDao;
    }

    public static PrivateMessageDao privateMessageDao() {
        return privateMessageDao;
    }

    public static PostLikeDao postLikeDao() {
        return postLikeDao;
    }

    public static PostWatchDao postWatchDao() {
        return postWatchDao;
    }
}
