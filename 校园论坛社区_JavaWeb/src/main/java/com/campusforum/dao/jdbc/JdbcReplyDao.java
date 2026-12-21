package com.campusforum.dao.jdbc;

import com.campusforum.dao.ReplyDao;
import com.campusforum.entity.Reply;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 回复表的数据访问实现（JDBC）
 */
public class JdbcReplyDao implements ReplyDao {

    // 把一行结果集转成 Reply 对象
    private Reply rowToReply(ResultSet rs) throws Exception {
        Reply reply = new Reply();
        reply.setId(rs.getLong("id"));
        reply.setPostId(rs.getLong("post_id"));
        reply.setAuthorId(rs.getLong("author_id"));
        reply.setContent(rs.getString("content"));
        reply.setFloor(rs.getInt("floor"));
        reply.setDeleted(rs.getBoolean("deleted"));
        reply.setCreatedAt(rs.getTimestamp("created_at"));
        return reply;
    }

    // 查某个帖子下的所有回复（按楼层）
    public List<Reply> findByPostId(long postId) {
        List<Reply> list = new ArrayList<Reply>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_reply where post_id = ? and deleted = 0 order by floor, id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rowToReply(rs));
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 根据 id 查回复
    public Reply findById(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select * from t_reply where id = ? and deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            Reply reply = null;
            if (rs.next()) {
                reply = rowToReply(rs);
            }
            rs.close();
            ps.close();
            conn.close();
            return reply;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 新增回复
    public Reply insert(Reply reply) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert into t_reply(post_id, author_id, content, floor, deleted) values(?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, reply.getPostId());
            ps.setLong(2, reply.getAuthorId());
            ps.setString(3, reply.getContent());
            ps.setInt(4, reply.getFloor());
            ps.setBoolean(5, reply.isDeleted());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                reply.setId(keys.getLong(1));
            }
            keys.close();
            ps.close();
            conn.close();
            return reply;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 更新回复
    public void update(Reply reply) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "update t_reply set content = ?, floor = ?, deleted = ? where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, reply.getContent());
            ps.setInt(2, reply.getFloor());
            ps.setBoolean(3, reply.isDeleted());
            ps.setLong(4, reply.getId());
            ps.executeUpdate();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 统计某个帖子的回复数
    public long countByPostId(long postId) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_reply where post_id = ? and deleted = 0";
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

    // 统计回复总数
    public long countAll() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_reply where deleted = 0";
            PreparedStatement ps = conn.prepareStatement(sql);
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
}
