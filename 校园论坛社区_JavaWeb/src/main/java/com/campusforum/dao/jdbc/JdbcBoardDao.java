package com.campusforum.dao.jdbc;

import com.campusforum.dao.BoardDao;
import com.campusforum.dao.DataAccessException;
import com.campusforum.entity.Board;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 版块表的数据访问实现（JDBC）。
 * 版块帖子数不再存冗余列，而是一条聚合查询算出来。
 */
public class JdbcBoardDao implements BoardDao {

    // 查所有版块（按排序字段），同时聚合未删除帖子数
    public List<Board> findAll() {
        List<Board> list = new ArrayList<Board>();
        String sql = "select b.id, b.name, b.description, b.sort_order, count(p.id) as post_count " +
                     "from t_board b left join t_post p on p.board_id = b.id and p.deleted = 0 " +
                     "group by b.id, b.name, b.description, b.sort_order " +
                     "order by b.sort_order, b.id";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rowToBoard(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询版块列表失败", e);
        }
        return list;
    }

    // 根据 id 查版块
    public Board findById(long id) {
        String sql = "select b.id, b.name, b.description, b.sort_order, " +
                     "(select count(*) from t_post p where p.board_id = b.id and p.deleted = 0) as post_count " +
                     "from t_board b where b.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rowToBoard(rs);
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("查询版块失败", e);
        }
        return null;
    }

    private Board rowToBoard(ResultSet rs) throws SQLException {
        Board board = new Board();
        board.setId(rs.getLong("id"));
        board.setName(rs.getString("name"));
        board.setDescription(rs.getString("description"));
        board.setSortOrder(rs.getInt("sort_order"));
        board.setPostCount(rs.getInt("post_count"));
        return board;
    }
}
