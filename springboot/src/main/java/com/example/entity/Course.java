package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
/**
*  课程信息的实体类
**/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键
    private Integer id;
    //课程代码
    private String code;
    //课程名称
    private String name;
    //课程封面
    private String photo;
    //课程学分
    private Integer credit;
    //课程简介
    private String content;
    //教课老师ID
    private Integer teaId;

    //关联字段
    //教课老师ID名
    private String teaName;
    //类型
    private String type;

}