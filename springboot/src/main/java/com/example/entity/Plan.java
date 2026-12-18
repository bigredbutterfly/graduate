package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
*  培养方案的实体类
**/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Plan implements Serializable {

    private static final long serialVersionUID = 1L;

    //主键
    private Integer id;
    //方案名称
    private String name;
    //所属专业
    private String major;
    //总计学分
    private Integer credit;
    //必修数量
    private Integer num1;
    //选修数量
    private Integer num2;
    //方案详情
    private String content;

    //关联字段
    private List<Course> courseList;
}