<template>
  <div class="front-container">
    <div class="front-header">
      <div class="header-content">
        <div class="header-left" @click="$router.push('/front/home')">
          <img src="@/assets/imgs/logo.png" alt="logo" />
          <div class="title">教务RAG智能咨询服务系统-学生端</div>
        </div>

        <div class="header-center">
          <el-tabs v-model="activeName" @tab-click="handleTabClick">
            <el-tab-pane label="仪表盘" name="/front/home"></el-tab-pane>
            <el-tab-pane label="培养方案" name="/front/plan"></el-tab-pane>
            <el-tab-pane label="教务知识库" name="/front/notice"></el-tab-pane>
            <el-tab-pane label="智能咨询" name="/front/ai"></el-tab-pane>
            <el-tab-pane label="工单中心" name="/front/myComplain"></el-tab-pane>
            <el-tab-pane label="工单回应" name="/front/chat"></el-tab-pane>
          </el-tabs>
        </div>

        <div class="header-right">
          <el-dropdown trigger="hover">
            <div class="user-profile">
              <img :src="baseUrl + user.avatar" class="avatar" />
              <span class="username">{{ user.name }}</span>
              <i class="el-icon-arrow-down"></i>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item @click.native="$router.push('/front/person')">
                <i class="el-icon-user"></i> 个人信息
              </el-dropdown-item>
              <el-dropdown-item divided @click.native="logout">
                <i class="el-icon-switch-button"></i> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </div>

    <div class="main-body">
      <div class="main-content">
        <transition name="fade-transform" mode="out-in">
          <router-view ref="child" @update:user="updateUser" />
        </transition>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "FrontLayout",
  data() {
    return {
      user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
      activeName: this.$route.path,
      baseUrl: process.env.VUE_APP_BASEURL,
    };
  },
  watch: {
    "$route.path"(newPath) {
      this.activeName = newPath;
    },
  },
  methods: {
    handleTabClick(tab) {
      if (tab.name !== this.$route.path) {
        this.$router.push(tab.name);
      }
    },
    updateUser() {
      this.user = JSON.parse(localStorage.getItem("xm-user") || "{}");
    },
    logout() {
      localStorage.removeItem("xm-user");
      this.$router.push("/login");
    },
  },
};
</script>

<style scoped>
/* 整体背景 */
.front-container {
  background-color: #f5f7f9;
  min-height: 100vh;
}

/* 头部样式 */
.front-header {
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 1000;
}

/* 限制内容的宽度并居中 */
.header-content, .main-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

/* 头部左边 */
.header-left {
  display: flex;
  align-items: center;
  cursor: pointer;
  min-width: 300px;
}
.header-left img {
  width: 40px;
  height: 40px;
  border-radius: 8px;
}
.header-left .title {
  margin-left: 12px;
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

/* 头部中间 - 菜单居中 */
.header-center {
  flex: 1;
  display: flex;
  justify-content: center;
}

/* 去掉 el-tabs 默认底边线，美化样式 */
::v-deep .el-tabs__nav-wrap::after {
  height: 0;
}
::v-deep .el-tabs__header {
  margin: 0;
}
::v-deep .el-tabs__item {
  height: 64px;
  line-height: 64px;
  font-size: 15px;
}

/* 头部右边 - 用户信息 */
.header-right {
  min-width: 200px;
  display: flex;
  justify-content: flex-end;
}
.user-profile {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 20px;
  transition: background 0.3s;
}
.user-profile:hover {
  background: #f0f2f5;
}
.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 1px solid #eee;
}
.username {
  margin: 0 8px;
  color: #606266;
  font-weight: 500;
}

/* 主体内容区 */
.main-body {
  padding: 20px 0;
}
.main-content {
  display: block; /* 覆盖 header-content 的 flex */
  min-height: calc(100vh - 104px);
}

/* 简单过渡动画 */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}
.fade-transform-enter {
  opacity: 0;
  transform: translateY(10px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>