package com.campusforum.dao.jdbc;

import com.campusforum.dao.PostWatchDao;
import com.campusforum.entity.InteractionNotice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 帖子插眼表的数据访问实现（JDBC）
 */
public class JdbcPostWatchDao implements PostWatchDao {

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    public boolean exists(long postId, long userId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_post_watch where post_id = ? and user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            boolean ok = rs.getLong(1) > 0;
            rs.close();
            ps.close();
            conn.close();
            return ok;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public long countByPost(long postId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_post_watch where post_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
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

    public void insert(long postId, long userId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert into t_post_watch(post_id, user_id) values(?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(long postId, long userId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "delete from t_post_watch where post_id = ? and user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ps.setLong(2, userId);
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<InteractionNotice> findNoticesToPostAuthor(long authorId) {
        List<InteractionNotice> list = new ArrayList<InteractionNotice>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select w.id, w.user_id, u.nickname as actor_name, w.post_id, p.title as post_title, w.created_at " +
                         "from t_post_watch w join t_post p on p.id = w.post_id join t_user u on u.id = w.user_id " +
                         "where p.author_id = ? and p.deleted = 0 and w.user_id <> ? " +
                         "order by w.created_at desc, w.id desc";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, authorId);
            ps.setLong(2, authorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InteractionNotice n = new InteractionNotice();
                n.setId(rs.getLong("id"));
                n.setActorId(rs.getLong("user_id"));
                n.setActorName(rs.getString("actor_name"));
                n.setPostId(rs.getLong("post_id"));
                n.setPostTitle(rs.getString("post_title"));
                n.setCreatedAt(toDate(rs.getTimestamp("created_at")));
                list.add(n);
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
