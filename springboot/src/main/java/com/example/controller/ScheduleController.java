package com.example.controller;

import com.example.common.Result;
import com.example.entity.Schedule;
import com.example.service.ScheduleService;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.HashMap;

/**
 * 排课信息的控制层
 **/
@RestController
@RequiredArgsConstructor
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    /**
     * 增
     **/
    @PostMapping("/add")
    public Result add(@RequestBody Schedule schedule) {
        scheduleService.add(schedule);
        return Result.success();
    }

    /**
     * 删
     **/
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        scheduleService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除
     **/
    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        scheduleService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 改
     **/
    @PutMapping("/update")
    public Result updateById(@RequestBody Schedule schedule) {
        scheduleService.updateById(schedule);
        return Result.success();
    }

    /**
     * 根据ID查询
     **/
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Schedule schedule = scheduleService.selectById(id);
        return Result.success(schedule);
    }

    /**
     * 查询所有
     **/
    @GetMapping("/selectAll")
    public Result selectAll(Schedule schedule) {
        List<Schedule> list = scheduleService.selectAll(schedule);
        return Result.success(list);
    }

    /**
     * 分页查询
     **/
    @GetMapping("/selectPage")
    public Result selectPage(Schedule schedule,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Schedule> page = scheduleService.selectPage(schedule, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 状态统计
     **/
    @GetMapping("/echartStatus")
    public Result echartStatus() {
        List<Schedule> list = scheduleService.selectAll(null);
        HashMap<String, Integer> map = new HashMap<>();
        for (Schedule schedule : list) {
            String status = schedule.getStatus();
            map.put(schedule.getStatus(), map.getOrDefault(status, 0) + 1);
        }
        return Result.success(map);
    }
}