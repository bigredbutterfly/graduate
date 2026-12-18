package com.example.service;

import com.example.entity.Course;
import com.example.entity.Plan;
import com.example.mapper.CourseMapper;
import com.example.mapper.PlanMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;

/**
 * 培养方案的逻辑层
 **/

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanMapper planMapper;
    private final CourseMapper courseMapper;
    /**
     * 增
     **/
    public void add(Plan plan) {
        planMapper.insert(plan);
    }

    /**
     * 删
     **/
    public void deleteById(Integer id) {
        planMapper.deleteById(id);
    }

    /**
     * 批量删除
     **/
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            planMapper.deleteById(id);
        }
    }

    /**
     * 改
     **/
    public void updateById(Plan plan) {
        planMapper.updateById(plan);
    }

    /**
     * 根据ID查询
     **/
    public Plan selectById(Integer id) {
        return planMapper.selectById(id);
    }

    /**
     * 查询所有
     **/
    public List<Plan> selectAll(Plan plan) {
        // 1. 原封不动，用你原本最简单的 SQL 查出所有方案
        List<Plan> planList = planMapper.selectAll(plan);

        // 2. 遍历这些方案，去查它们对应的课程
        for (Plan p : planList) {
            // 根据 planId 去查出关联的课程列表
            List<Course> courses = courseMapper.selectByPlanId(p.getId());
            // 3. 把课程列表塞进方案对象里
            p.setCourseList(courses);
        }

        return planList;
    }

    /**
     * 分页查询
     **/
    public PageInfo<Plan> selectPage(Plan plan, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Plan> list = planMapper.selectAll(plan);
        return PageInfo.of(list);
    }
}