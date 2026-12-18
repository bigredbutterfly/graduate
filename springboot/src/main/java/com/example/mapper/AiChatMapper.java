package com.example.mapper;

import com.example.entity.AiChat;

import java.util.List;

/**
*  AI聊天的持久层
**/
public interface AiChatMapper {
   
   /**
   * 增
   **/
   int insert(AiChat aiChat);
   
   /**
   * 删
   **/
   int deleteById(Integer id);
   
   /**
   * 改
   **/
   int updateById(AiChat aiChat);
   
   /**
   * 根据ID查询
   **/
   AiChat selectById(Integer id);
   
   /**
   * 查询所有
   **/
   List<AiChat> selectAll(AiChat aiChat); 
    
}