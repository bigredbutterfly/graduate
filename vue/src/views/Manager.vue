<template>
  <div class="manager-container">
    <div class="manager-header">
      <div class="manager-header-left">
        <img src="@/assets/imgs/logo.png" style="border-radius: 50%"/>
        <div class="title">教务RAG智能咨询服务系统后台</div>
      </div>

      <div class="manager-header-center">
        <el-breadcrumb separator-class="el-icon-arrow-right">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: $route.path }">{{ $route.meta.name }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>

      <div class="manager-header-right">
        <el-dropdown placement="bottom">
          <div class="avatar">
            <img :src="baseUrl + user.avatar"/>
            <div>{{ user.name || '管理员' }}</div>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="goToPerson">个人信息</el-dropdown-item>
            <el-dropdown-item @click.native="$router.push('/password')">修改密码</el-dropdown-item>
            <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>

    <div class="manager-main">
      <div class="manager-main-left">
        <el-menu :default-openeds="['1','2','3','4']" router style="border: none"
                 :default-active="$route.path">
          <el-menu-item index="/home">
            <i class="el-icon-house"></i>
            <span slot="title">工单反馈</span>
          </el-menu-item>

          <el-submenu index="4">
            <template slot="title">
              <i class="el-icon-box"></i><span>综合服务</span>
            </template>
            <el-menu-item index="/aiChat">
              <i class="el-icon-cpu"></i>AI 智能聊天
            </el-menu-item>
            <el-menu-item index="/allFile">
              <i class="el-icon-document"></i>文件管理
            </el-menu-item>
          </el-submenu>

          <el-submenu index="3">
            <template slot="title">
              <i class="el-icon-reading"></i><span>教务管理</span>
            </template>
            <el-menu-item index="/course">课程信息</el-menu-item>
            <el-menu-item index="/plan">培养方案</el-menu-item>
            <el-menu-item index="/planCourse">方案课程</el-menu-item>
            <el-menu-item index="/schedule">排课信息</el-menu-item>
          </el-submenu>

          <el-submenu index="1">
            <template slot="title">
              <i class="el-icon-setting"></i><span>信息管理</span>
            </template>
            <el-menu-item index="/notice">系统公告</el-menu-item>
            <el-menu-item index="/chatGroup">聊天组</el-menu-item>
            <el-menu-item index="/chatInfo">聊天信息</el-menu-item>
          </el-submenu>

          <el-submenu index="2">
            <template slot="title">
              <i class="el-icon-user"></i><span>人员管理</span>
            </template>
            <el-menu-item index='/user'>学生信息</el-menu-item>
            <el-menu-item index='/user1'>老师信息</el-menu-item>
            <el-menu-item index='/admin'>管理员信息</el-menu-item>
          </el-submenu>

        </el-menu>
      </div>

      <div class="manager-main-right">
        <router-view @update:user="updateUser"/>
      </div>
    </div>

  </div>
</template>

<script>
export default {
  name: "Manager",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      baseUrl: process.env.VUE_APP_BASEURL,
    }
  },
  created() {
    if (!this.user.id) {
      this.$router.push('/login')
    }
  },
  methods: {
    updateUser() {
      this.user = JSON.parse(localStorage.getItem('xm-user') || '{}')
    },
    goToPerson() {
      if (this.user.role === 'ADMIN') {
        this.$router.push('/adminPerson')
      }
    },
    logout() {
      localStorage.removeItem('xm-user')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
@import "@/assets/css/manager.css";
</style>