package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
/**
*  方案课程的实体类
**/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanCourse implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键
    private Integer id;
    //方案主键
    private Integer planId;
    //课程主键
    private Integer courseId;
    //课程类型
    private String type;

    //关联字段
    //方案主键名
    private String planName;
    //课程主键名
    private String courseName;
    //课程代码
    private String courseCode;
}