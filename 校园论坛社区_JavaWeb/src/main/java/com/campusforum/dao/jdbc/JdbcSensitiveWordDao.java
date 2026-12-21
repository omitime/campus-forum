package com.campusforum.dao.jdbc;

import com.campusforum.dao.SensitiveWordDao;
import com.campusforum.entity.SensitiveWord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 敏感词表的数据访问实现（JDBC）
 */
public class JdbcSensitiveWordDao implements SensitiveWordDao {

    private static Date toDate(java.sql.Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }

    // 查所有敏感词
    public List<SensitiveWord> findAll() {
        List<SensitiveWord> list = new ArrayList<SensitiveWord>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, word, created_at from t_sensitive_word order by id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                SensitiveWord w = new SensitiveWord();
                w.setId(rs.getLong("id"));
                w.setWord(rs.getString("word"));
                w.setCreatedAt(toDate(rs.getTimestamp("created_at")));
                list.add(w);
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 根据 id 查敏感词
    public SensitiveWord findById(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, word, created_at from t_sensitive_word where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            SensitiveWord w = null;
            if (rs.next()) {
                w = new SensitiveWord();
                w.setId(rs.getLong("id"));
                w.setWord(rs.getString("word"));
                w.setCreatedAt(toDate(rs.getTimestamp("created_at")));
            }
            rs.close();
            ps.close();
            conn.close();
            return w;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 新增敏感词
    public SensitiveWord insert(SensitiveWord word) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "insert into t_sensitive_word(word) values(?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, word.getWord());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                word.setId(keys.getLong(1));
            }
            keys.close();
            ps.close();
            conn.close();
            return word;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // 删除敏感词
    public boolean deleteById(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "delete from t_sensitive_word where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            ps.close();
            conn.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 统计敏感词数量
    public long count() {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select count(*) from t_sensitive_word";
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
