package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
/**
*  排课信息的实体类
**/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Schedule implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键
    private Integer id;
    //课程主键
    private Integer courseId;
    //开课学期
    private String term;
    //时间序号
    private Integer slot;
    //状态
    private String status;
    //老师ID
    private Integer teaId;
    //用户ID
    private Integer userId;
    //分数
    private String score;
    //星期
    private Integer week;

    //关联字段
    //课程主键名
    private String courseName;
    //老师ID名
    private String teaName;
    //用户ID名
    private String userName;

}