package com.example.mapper;

import com.example.entity.AllFile;

import java.util.List;
/**
 * 文件信息的持久层
 **/
public interface AllFileMapper {
   
    /**
     * 增
     **/
    int insert(AllFile allFile);

    /**
     * 删
     **/
    int deleteById(Integer id);

    /**
     * 改
     **/
    int updateById(AllFile allFile);

    /**
     * 根据ID查询
     **/
    AllFile selectById(Integer id);

    /**
     * 查询所有
     **/
    List<AllFile> selectAll(AllFile allFile);

}