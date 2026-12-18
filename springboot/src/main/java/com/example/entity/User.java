package com.example.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class User extends Account implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    //用户名
    private String username;
    //密码
    private String password;
    //名字
    private String name;
    //头像
    private String avatar;
    //角色
    private String role;
    //电话
    private String phone;
    //邮件
    private String email;
    //二级角色
    private String level;
    //培养计划
    private String planId;
    //培养计划分数
    private Integer credit;

    private Integer earnedCredit;

    private List<Course> finishedCourses;

    private List<Course> unfinishedCourses;
}
