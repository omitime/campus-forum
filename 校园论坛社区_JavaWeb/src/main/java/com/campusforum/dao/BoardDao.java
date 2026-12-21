package com.campusforum.dao;

import com.campusforum.entity.Board;

import java.util.List;

/**
 * 版块数据访问接口。
 */
public interface BoardDao {

    List<Board> findAll();

    Board findById(long id);
}
