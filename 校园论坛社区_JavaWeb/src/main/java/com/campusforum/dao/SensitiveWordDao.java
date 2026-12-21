package com.campusforum.dao;

import com.campusforum.entity.SensitiveWord;

import java.util.List;

/**
 * 敏感词数据访问接口。
 */
public interface SensitiveWordDao {

    List<SensitiveWord> findAll();

    SensitiveWord findById(long id);

    SensitiveWord insert(SensitiveWord word);

    boolean deleteById(long id);

    long count();
}
