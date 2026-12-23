package com.campusforum.dao.jdbc;

import com.campusforum.dao.DataAccessException;
import com.campusforum.dao.SensitiveWordDao;
import com.campusforum.entity.SensitiveWord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
        String sql = "select id, word, created_at from t_sensitive_word order by id";
        List<SensitiveWord> list = new ArrayList<SensitiveWord>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rowToWord(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询敏感词列表失败", e);
        }
        return list;
    }

    // 根据 id 查敏感词
    public SensitiveWord findById(long id) {
        String sql = "select id, word, created_at from t_sensitive_word where id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rowToWord(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询敏感词失败", e);
        }
    }

    // 新增敏感词
    public SensitiveWord insert(SensitiveWord word) {
        String sql = "insert into t_sensitive_word(word) values(?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, word.getWord());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("未获取到新敏感词 id");
                }
                word.setId(keys.getLong(1));
            }
            return word;
        } catch (SQLException e) {
            throw new DataAccessException("新增敏感词失败", e);
        }
    }

    // 删除敏感词
    public boolean deleteById(long id) {
        String sql = "delete from t_sensitive_word where id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("删除敏感词失败", e);
        }
    }

    // 统计敏感词数量
    public long count() {
        String sql = "select count(*) from t_sensitive_word";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new DataAccessException("统计敏感词数量失败", e);
        }
    }

    private SensitiveWord rowToWord(ResultSet rs) throws SQLException {
        SensitiveWord w = new SensitiveWord();
        w.setId(rs.getLong("id"));
        w.setWord(rs.getString("word"));
        w.setCreatedAt(toDate(rs.getTimestamp("created_at")));
        return w;
    }
}
