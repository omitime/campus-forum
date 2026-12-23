package com.campusforum.service;

import com.campusforum.dao.BoardDao;
import com.campusforum.dao.DaoFactory;
import com.campusforum.entity.Board;

import java.util.List;

/**
 * 版块业务：版块列表 + 每个版块的帖子数（由一条聚合查询一次算出）。
 */
public class BoardService {

    private final BoardDao boardDao = DaoFactory.boardDao();

    public List<Board> listWithPostCount() {
        return boardDao.findAll();
    }

    public Board getById(long id) {
        return boardDao.findById(id);
    }
}
