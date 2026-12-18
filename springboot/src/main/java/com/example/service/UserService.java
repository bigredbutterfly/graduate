package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Course;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.CourseMapper;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户业务处理
 **/
@Service
@RequiredArgsConstructor
public class UserService {

    @Resource
    private final UserMapper userMapper;

    @Resource
    private final CourseMapper courseMapper;
    /**
     * 新增
     */
    public void add(User user) {
        User dbUser = userMapper.selectByUsername(user.getUsername());
        if (ObjectUtil.isNotNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        if (ObjectUtil.isEmpty(user.getPassword())) {
            user.setPassword(Constants.USER_DEFAULT_PASSWORD);
        }
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(user.getUsername());
        }
        user.setRole(RoleEnum.USER.name());
        userMapper.insert(user);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        userMapper.deleteById(id);
    }

    /**
     * 批量删除
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            userMapper.deleteById(id);
        }
    }

    /**
     * 修改
     */
    public void updateById(User user) {
        userMapper.updateById(user);
    }


    /**
     * 根据 ID 查询用户，并动态计算挂载：总学分、已修学分、已修/未修课程
     */
    public User selectById(Integer id) {
        // 1. 执行你写的带 left join 的 SQL，查出带有基础信息和总学分(credit)的 user
        User user = userMapper.selectById(id);

        if (user != null) {
            // 如果用户绑定了培养方案，才去计算修课进度
            if (user.getPlanId() != null) {
                // 2. 查询已修课程 (依赖刚才提供给你的 selectFinishedCourses)
                List<Course> finishedCourses = courseMapper.selectFinishedCourses(id);
                user.setFinishedCourses(finishedCourses);

                // 3. 动态计算已修学分
                int earned = 0;
                for (Course c : finishedCourses) {
                    if (c.getCredit() != null) {
                        earned += c.getCredit();
                    }
                }
                user.setEarnedCredit(earned);

                // 4. 查询未修课程 (依赖刚才提供给你的 selectUnfinishedCourses)
                List<Course> unfinishedCourses = courseMapper.selectUnfinishedCourses(id, user.getPlanId());
                user.setUnfinishedCourses(unfinishedCourses);

            } else {
                // 如果还没绑定培养方案，给个默认空值防止前端报错
                user.setEarnedCredit(0);
                user.setFinishedCourses(new ArrayList<>());
                user.setUnfinishedCourses(new ArrayList<>());
            }
        }

        // 5. 返回这个被塞得满满当当的 User 对象！
        return user;
    }

    /**
     * 查询所有
     */
    public List<User> selectAll(User user) {
        // 1. 查出所有符合条件的基础用户数据
        List<User> userList = userMapper.selectAll(user);

        // 2. 遍历用户，挨个塞入学分和课程信息
        for (User u : userList) {
            if (u.getPlanId() != null) {
                // 已修课程
                List<Course> finishedCourses = courseMapper.selectFinishedCourses(u.getId());
                u.setFinishedCourses(finishedCourses);

                // 动态计算已修学分
                int earned = 0;
                for (Course c : finishedCourses) {
                    if (c.getCredit() != null) {
                        earned += c.getCredit();
                    }
                }
                u.setEarnedCredit(earned);

                // 未修课程
                List<Course> unfinishedCourses = courseMapper.selectUnfinishedCourses(u.getId(), u.getPlanId());
                u.setUnfinishedCourses(unfinishedCourses);
            } else {
                // 没绑定方案的给默认值
                u.setEarnedCredit(0);
                u.setFinishedCourses(new ArrayList<>());
                u.setUnfinishedCourses(new ArrayList<>());
            }
        }
        return userList;
    }

    /**
     * 分页查询
     */
    public PageInfo<User> selectPage(User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = this.selectAll(user);
        return PageInfo.of(list);
    }

    /**
     * 登录
     */
    public Account login(Account account) {
        Account dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!account.getPassword().equals(dbUser.getPassword())) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        // 生成token
        String tokenData = dbUser.getId() + "-" + RoleEnum.USER.name();
        String token = TokenUtils.createToken(tokenData, dbUser.getPassword());
        dbUser.setToken(token);
        return dbUser;
    }

    /**
     * 注册
     */
    public void register(Account account) {
        User user = new User();
        BeanUtils.copyProperties(account, user);
        add(user);
    }

    /**
     * 修改密码
     */
    public void updatePassword(Account account) {
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!account.getPassword().equals(dbUser.getPassword())) {
            throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
        }
        dbUser.setPassword(account.getNewPassword());
        userMapper.updateById(dbUser);
    }

}