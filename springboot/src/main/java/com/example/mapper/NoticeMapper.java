package com.example.mapper;

import com.example.entity.Notice;

import java.util.List;
/**
 * 系统公告的持久层
 **/
public interface NoticeMapper {
   
    /**
     * 增
     **/
    int insert(Notice notice);

    /**
     * 删
     **/
    int deleteById(Integer id);

    /**
     * 改
     **/
    int updateById(Notice notice);

    /**
     * 根据ID查询
     **/
    Notice selectById(Integer id);

    /**
     * 查询所有
     **/
    List<Notice> selectAll(Notice notice);

}