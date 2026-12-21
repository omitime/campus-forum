package com.campusforum.dao.jdbc;

import com.campusforum.dao.PrivateMessageDao;
import com.campusforum.entity.PrivateMessage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 私信表的数据访问实现（JDBC）
 */
public class JdbcPrivateMessageDao implements PrivateMessageDao {

    private PrivateMessage rowToMessage(ResultSet rs) throws Exception {
        PrivateMessage m = new PrivateMessage();
        m.setId(rs.getLong("id"));
        m.setFromUserId(rs.getLong("from_user_id"));
        m.setToUserId(rs.getLong("to_user_id"));
        m.setContent(rs.getString("content"));
        m.setRead(rs.getBoolean("is_read"));
        m.setCreatedAt(toDate(rs.getTimestamp("created_at")));
        return m;
    }

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    // 和我有关的全部私信（收发的都算），按时间倒序
    public List<PrivateMessage> findRelated(long userId) {
        List<PrivateMessage> list = new ArrayList<PrivateMessage>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_private_message where from_user_id = ? or to_user_id = ? " +
                         "order by created_at desc, id desc";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToMessage(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 我和某个人的私信对话，按时间正序
    public List<PrivateMessage> findConversation(long userId, long peerId) {
        List<PrivateMessage> list = new ArrayList<PrivateMessage>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_private_message where (from_user_id = ? and to_user_id = ?) " +
                         "or (from_user_id = ? and to_user_id = ?) order by created_at asc, id asc";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setLong(2, peerId);
            ps.setLong(3, peerId);
            ps.setLong(4, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToMessage(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 我收到的未读私信总数
    public long countUnread(long userId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_private_message where to_user_id = ? and is_read = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            long n = rs.getLong(1);
            rs.close();
            ps.close();
            conn.close();
            return n;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // 把某个人发给我的私信全部标为已读
    public void markRead(long userId, long peerId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "update t_private_message set is_read = 1 where to_user_id = ? and from_user_id = ? and is_read = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.setLong(2, peerId);
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 把我的全部未读私信标为已读
    public void markAllRead(long userId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "update t_private_message set is_read = 1 where to_user_id = ? and is_read = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 新增私信
    public PrivateMessage insert(PrivateMessage message) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert into t_private_message(from_user_id, to_user_id, content, is_read) values(?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, message.getFromUserId());
            ps.setLong(2, message.getToUserId());
            ps.setString(3, message.getContent());
            ps.setBoolean(4, message.isRead());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                message.setId(keys.getLong(1));
            }
            keys.close();
            ps.close();
            conn.close();
            return message;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
