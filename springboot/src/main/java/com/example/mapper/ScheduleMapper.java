package com.example.mapper;

import com.example.entity.Schedule;

import java.util.List;
/**
 * 排课信息的持久层
 **/
public interface ScheduleMapper {
   
    /**
     * 增
     **/
    int insert(Schedule schedule);

    /**
     * 删
     **/
    int deleteById(Integer id);

    /**
     * 改
     **/
    int updateById(Schedule schedule);

    /**
     * 根据ID查询
     **/
    Schedule selectById(Integer id);

    /**
     * 查询所有
     **/
    List<Schedule> selectAll(Schedule schedule);

    int checkStudentConflict(Integer userId, String term, Integer week, Integer slot, Integer id);

    int checkTeacherConflict(Integer teaId, String term, Integer week, Integer slot, Integer id);
}