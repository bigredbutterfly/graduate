package com.example.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
public class Admin extends Account implements Serializable {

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
}
