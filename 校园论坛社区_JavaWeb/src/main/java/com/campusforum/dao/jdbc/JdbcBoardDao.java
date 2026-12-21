package com.campusforum.dao.jdbc;

import com.campusforum.dao.BoardDao;
import com.campusforum.entity.Board;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 版块表的数据访问实现（JDBC）
 */
public class JdbcBoardDao implements BoardDao {

    // 查所有版块（按排序字段）
    public List<Board> findAll() {
        List<Board> list = new ArrayList<Board>();
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, name, description, sort_order, post_count from t_board order by sort_order, id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Board board = new Board();
                board.setId(rs.getLong("id"));
                board.setName(rs.getString("name"));
                board.setDescription(rs.getString("description"));
                board.setSortOrder(rs.getInt("sort_order"));
                board.setPostCount(rs.getInt("post_count"));
                list.add(board);
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // 根据 id 查版块
    public Board findById(long id) {
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "select id, name, description, sort_order, post_count from t_board where id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            Board board = null;
            if (rs.next()) {
                board = new Board();
                board.setId(rs.getLong("id"));
                board.setName(rs.getString("name"));
                board.setDescription(rs.getString("description"));
                board.setSortOrder(rs.getInt("sort_order"));
                board.setPostCount(rs.getInt("post_count"));
            }
            rs.close();
            ps.close();
            conn.close();
            return board;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
