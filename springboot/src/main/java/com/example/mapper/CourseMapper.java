package com.example.mapper;

import com.example.entity.Course;

import java.util.List;
/**
 * 课程信息的持久层
 **/
public interface CourseMapper {
   
    /**
     * 增
     **/
    int insert(Course course);

    /**
     * 删
     **/
    int deleteById(Integer id);

    /**
     * 改
     **/
    int updateById(Course course);

    /**
     * 根据ID查询
     **/
    Course selectById(Integer id);

    /**
     * 查询所有
     **/
    List<Course> selectAll(Course course);

    List<Course> selectByPlanId(Integer id);

    List<Course> selectFinishedCourses(Integer id);

    List<Course> selectUnfinishedCourses(Integer id, String planId);
}