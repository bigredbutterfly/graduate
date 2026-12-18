package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
*  AI聊天的实体类
**/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChat implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键
    private Integer id;
    //用户ID
    private Integer userId;
    //消息内容
    private String message;
    //角色
    private String role;
    //时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime time;

    //关联字段
    //用户ID名
    private String userName;

}