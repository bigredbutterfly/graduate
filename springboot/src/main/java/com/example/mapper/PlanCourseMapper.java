package com.example.mapper;

import com.example.entity.PlanCourse;

import java.util.List;
/**
 * 方案课程的持久层
 **/
public interface PlanCourseMapper {
   
    /**
     * 增
     **/
    int insert(PlanCourse planCourse);

    /**
     * 删
     **/
    int deleteById(Integer id);

    /**
     * 改
     **/
    int updateById(PlanCourse planCourse);

    /**
     * 根据ID查询
     **/
    PlanCourse selectById(Integer id);

    /**
     * 查询所有
     **/
    List<PlanCourse> selectAll(PlanCourse planCourse);

}