package com.example.service;

import com.example.entity.Schedule;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.ScheduleMapper;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;

/**
 * 排课信息的逻辑层
 **/

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;
    private final UserMapper userMapper;

    /**
     * 增
     **/
    public void add(Schedule schedule) {
        // 校验时间冲突
        checkTimeConflict(schedule);
        scheduleMapper.insert(schedule);
    }

    /**
     * 改
     **/
    public void updateById(Schedule schedule) {
        // 校验时间冲突
        checkTimeConflict(schedule);
        scheduleMapper.updateById(schedule);
    }

    /**
     * 核心校验逻辑：防止学生和老师的时间冲突
     */


    private void checkTimeConflict(Schedule schedule) {
        // 1. 获取当前登录用户的最新信息
        User user = userMapper.selectById(TokenUtils.getCurrentUser().getId());

        // 2. 判断当前角色 (使用 "TEA".equals 防止 getLevel() 为 null 导致空指针异常)
        boolean isTeacher = "TEA".equals(user.getLevel());

        if (isTeacher) {
            // ==========================================
            // 【老师操作】：校验老师是否在同一时间上了“不同”的课
            // ==========================================
            if (!ObjectUtils.isEmpty(schedule.getTeaId())) {
                int teacherConflictCount = scheduleMapper.checkTeacherConflict(
                        schedule.getTeaId(),
                        schedule.getTerm(),
                        schedule.getWeek(),
                        schedule.getSlot(),
                        schedule.getId()
                );
                if (teacherConflictCount > 0) {
                    throw new CustomException("400", "排课冲突：您在【" + schedule.getTerm() + "】星期" + schedule.getWeek() + "第" + schedule.getSlot() + "节已经安排了其他课程！");
                }
            }
        } else {
            // ==========================================
            // 【学生/其他操作】：校验学生自己是否在同一时间选了多门课
            // ==========================================
            if (!ObjectUtils.isEmpty(schedule.getUserId())) {
                int studentConflictCount = scheduleMapper.checkStudentConflict(
                        schedule.getUserId(),
                        schedule.getTerm(),
                        schedule.getWeek(),
                        schedule.getSlot(),
                        schedule.getId()
                );
                if (studentConflictCount > 0) {
                    throw new CustomException("400", "选课冲突：该学生在【" + schedule.getTerm() + "】星期" + schedule.getWeek() + "第" + schedule.getSlot() + "节已有课程！");
                }
            }
        }
    }
    /**
     * 删
     **/
    public void deleteById(Integer id) {
        scheduleMapper.deleteById(id);
    }

    /**
     * 批量删除
     **/
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            scheduleMapper.deleteById(id);
        }
    }

    /**
     * 根据ID查询
     **/
    public Schedule selectById(Integer id) {
        return scheduleMapper.selectById(id);
    }

    /**
     * 查询所有
     **/
    public List<Schedule> selectAll(Schedule schedule) {
        return scheduleMapper.selectAll(schedule);
    }

    /**
     * 分页查询
     **/
    public PageInfo<Schedule> selectPage(Schedule schedule, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Schedule> list = scheduleMapper.selectAll(schedule);
        return PageInfo.of(list);
    }

}