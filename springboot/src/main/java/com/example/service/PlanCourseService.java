package com.example.service;

import com.example.entity.Course;
import com.example.entity.Plan;
import com.example.entity.PlanCourse;
import com.example.exception.CustomException;
import com.example.mapper.CourseMapper;
import com.example.mapper.PlanMapper;
import com.example.mapper.PlanCourseMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 方案课程的逻辑层
 **/
@Service
@RequiredArgsConstructor
public class PlanCourseService {

    private final PlanCourseMapper planCourseMapper;
    // 注入课程和方案的Mapper，用于重新计算和更新
    private final CourseMapper courseMapper;
    private final PlanMapper planMapper;

    /**
     * 增
     **/
    /**
     * 增
     **/
    @Transactional(rollbackFor = Exception.class)
    public void add(PlanCourse planCourse) {
        PlanCourse query = new PlanCourse();
        query.setPlanId(planCourse.getPlanId());
        query.setCourseId(planCourse.getCourseId());
        List<PlanCourse> existList = planCourseMapper.selectAll(query);

        if (existList != null && !existList.isEmpty()) {
            throw new CustomException("400","该课程已存在于当前培养方案中，请勿重复添加！");
        }

        planCourseMapper.insert(planCourse);

        syncPlanData(planCourse.getPlanId());
    }

    /**
     * 删
     **/
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Integer id) {
        // 先查出这条关联记录，为了获取到它属于哪个 planId
        PlanCourse planCourse = planCourseMapper.selectById(id);
        if (planCourse != null) {
            planCourseMapper.deleteById(id);
            // 删除后，重新计算该方案的数据
            syncPlanData(planCourse.getPlanId());
        }
    }

    /**
     * 批量删除
     **/
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Integer> ids) {
        // 使用 Set 收集受影响的 planId，去重（防止同一个方案被删除多门课时重复计算）
        Set<Integer> affectedPlanIds = new HashSet<>();

        for (Integer id : ids) {
            PlanCourse planCourse = planCourseMapper.selectById(id);
            if (planCourse != null) {
                affectedPlanIds.add(planCourse.getPlanId());
                planCourseMapper.deleteById(id);
            }
        }

        // 统一为受影响的方案重新计算数据
        for (Integer planId : affectedPlanIds) {
            syncPlanData(planId);
        }
    }

    /**
     * 改
     **/
    @Transactional(rollbackFor = Exception.class)
    public void updateById(PlanCourse planCourse) {
        planCourseMapper.updateById(planCourse);
        // 修改（比如改了必修/选修类型）后，重新计算该方案的数据
        syncPlanData(planCourse.getPlanId());
    }

    /**
     * 根据ID查询
     **/
    public PlanCourse selectById(Integer id) {
        return planCourseMapper.selectById(id);
    }

    /**
     * 查询所有
     **/
    public List<PlanCourse> selectAll(PlanCourse planCourse) {
        return planCourseMapper.selectAll(planCourse);
    }

    /**
     * 分页查询
     **/
    public PageInfo<PlanCourse> selectPage(PlanCourse planCourse, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PlanCourse> list = planCourseMapper.selectAll(planCourse);
        return PageInfo.of(list);
    }

    /**
     * 核心私有方法：重新获取并统计方案的课程数量与总学分
     **/
    private void syncPlanData(Integer planId) {
        if (planId == null) {
            return;
        }

        // 1. 查询该方案下最新的所有课程关联记录
        PlanCourse query = new PlanCourse();
        query.setPlanId(planId);
        List<PlanCourse> currentCourses = planCourseMapper.selectAll(query);

        int totalCredit = 0;
        int num1 = 0; // 必修数量
        int num2 = 0; // 选修数量

        // 2. 遍历计算最新数据
        for (PlanCourse pc : currentCourses) {
            // 统计必修/选修门数
            if ("必修".equals(pc.getType())) {
                num1++;
            } else if ("选修".equals(pc.getType())) {
                num2++;
            }

            // 获取具体的课程信息，累加学分
            if (pc.getCourseId() != null) {
                Course course = courseMapper.selectById(pc.getCourseId());
                if (course != null && course.getCredit() != null) {
                    totalCredit += course.getCredit();
                }
            }
        }

        // 3. 更新到培养方案表中
        Plan plan = new Plan();
        plan.setId(planId);
        plan.setCredit(totalCredit);
        plan.setNum1(num1);
        plan.setNum2(num2);
        planMapper.updateById(plan);
    }

}