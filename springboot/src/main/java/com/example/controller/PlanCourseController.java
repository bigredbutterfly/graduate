package com.example.controller;

import com.example.common.Result;
import com.example.entity.PlanCourse;
import com.example.service.PlanCourseService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.HashMap;

/**
 * 方案课程的控制层
 **/
@RestController
@RequiredArgsConstructor
@RequestMapping("/planCourse")
public class PlanCourseController {

    private final PlanCourseService planCourseService;

    /**
     * 增
     **/
    @PostMapping("/add")
    public Result add(@RequestBody PlanCourse planCourse) {
        planCourseService.add(planCourse);
        return Result.success();
    }

    /**
     * 删
     **/
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        planCourseService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     **/
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        planCourseService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 改
     **/
    @PutMapping("/update")
    public Result updateById(@RequestBody PlanCourse planCourse) {
        planCourseService.updateById(planCourse);
        return Result.success();
    }

    /**
     * 根据ID查询
     **/
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        PlanCourse planCourse = planCourseService.selectById(id);
        return Result.success(planCourse);
    }

    /**
     * 查询所有
     **/
    @GetMapping("/selectAll")
    public Result selectAll(PlanCourse planCourse) {
        List<PlanCourse> list = planCourseService.selectAll(planCourse);
        return Result.success(list);
    }

    /**
     * 分页查询
     **/
    @GetMapping("/selectPage")
    public Result selectPage(PlanCourse planCourse,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<PlanCourse> page = planCourseService.selectPage(planCourse, pageNum, pageSize);
        return Result.success(page);
    }
}