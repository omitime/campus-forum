package com.campusforum.service;

import com.campusforum.dao.BoardDao;
import com.campusforum.dao.DaoFactory;
import com.campusforum.dao.PostDao;
import com.campusforum.entity.Board;

import java.util.List;

/**
 * 版块业务：版块列表 + 每个版块的帖子数。
 */
public class BoardService {

    private final BoardDao boardDao = DaoFactory.boardDao();
    private final PostDao postDao = DaoFactory.postDao();

    public List<Board> listWithPostCount() {
        List<Board> boards = boardDao.findAll();
        for (Board board : boards) {
            board.setPostCount((int) postDao.countByBoard(board.getId()));
        }
        return boards;
    }

    public Board getById(long id) {
        return boardDao.findById(id);
    }
}
