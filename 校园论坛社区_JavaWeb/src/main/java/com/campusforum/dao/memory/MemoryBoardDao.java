package com.campusforum.dao.memory;

import com.campusforum.dao.BoardDao;
import com.campusforum.entity.Board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 版块 DAO 的内存实现。
 */
public class MemoryBoardDao implements BoardDao {

    private final MemoryDatabase db = MemoryDatabase.getInstance();

    @Override
    public List<Board> findAll() {
        List<Board> list = new ArrayList<>(db.boards());
        Collections.sort(list, new Comparator<Board>() {
            @Override
            public int compare(Board a, Board b) {
                return Integer.compare(a.getSortOrder(), b.getSortOrder());
            }
        });
        return list;
    }

    @Override
    public Board findById(long id) {
        for (Board board : db.boards()) {
            if (board.getId() == id) {
                return board;
            }
        }
        return null;
    }
}
