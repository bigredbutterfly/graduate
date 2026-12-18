<template>
  <div class="container">
    <div class="flip-wrapper" :class="{ flipped: isRegister }">

      <div class="card front">
        <div class="title-header">
          <h2 class="title">欢迎使用</h2>
          <p class="subtitle">Welcome to login</p>
        </div>
        <el-form :model="loginForm" :rules="loginRules" ref="loginRef" size="medium">
          <el-form-item prop="username">
            <el-input prefix-icon="el-icon-user" v-model="loginForm.username" placeholder="请输入账号"/>
          </el-form-item>
          <el-form-item prop="password">
            <el-input prefix-icon="el-icon-lock" show-password v-model="loginForm.password" placeholder="请输入密码"
                      @keyup.enter.native="login"/>
          </el-form-item>
          <el-form-item>
            <el-select v-model="loginForm.role" placeholder="请选择角色" style="width:100%">
              <el-option label="管理员" value="ADMIN"/>
              <el-option label="用户" value="USER"/>
            </el-select>
          </el-form-item>
          <el-button class="btn primary-btn" @click="login">登 录</el-button>
          <div class="switch">
            <span class="switch-text">还没有账号？</span>
            <a @click="isRegister = true">立即注册</a>
          </div>
        </el-form>
      </div>

      <div class="card back">
        <div class="title-header">
          <h2 class="title">欢迎注册</h2>
          <p class="subtitle">Create an account</p>
        </div>
        <el-form :model="registerForm" :rules="registerRules" ref="registerRef" size="medium">
          <el-form-item prop="username">
            <el-input prefix-icon="el-icon-user" v-model="registerForm.username" placeholder="请输入账号"/>
          </el-form-item>
          <el-form-item prop="password">
            <el-input prefix-icon="el-icon-lock" show-password v-model="registerForm.password"
                      placeholder="请输入密码"/>
          </el-form-item>
          <el-form-item prop="confirmPass">
            <el-input prefix-icon="el-icon-lock" show-password v-model="registerForm.confirmPass"
                      placeholder="请确认密码" @keyup.enter.native="register"/>
          </el-form-item>
          <el-button class="btn primary-btn" @click="register">注 册</el-button>
          <div class="switch">
            <span class="switch-text">已有账号？</span>
            <a @click="isRegister = false">返回登录</a>
          </div>
        </el-form>
      </div>

    </div>
  </div>
</template>

<script>
export default {
  name: "LoginRegister",
  data() {
    const validatePassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error("两次输入的密码不一致"))
      } else {
        callback()
      }
    }
    return {
      isRegister: false,
      loginForm: {role: "USER"},
      registerForm: {role: "USER"},
      loginRules: {
        username: [{required: true, message: "请输入账号", trigger: "blur"}],
        password: [{required: true, message: "请输入密码", trigger: "blur"}]
      },
      registerRules: {
        username: [{required: true, message: "请输入账号", trigger: "blur"}],
        password: [{required: true, message: "请输入密码", trigger: "blur"}],
        confirmPass: [{required: true, message: "请确认密码", trigger: "blur"}, {
          validator: validatePassword,
          trigger: "blur"
        }]
      }
    }
  },
  methods: {
    login() {
      this.$refs.loginRef.validate(valid => {
        if (!valid) return
        this.$request.post("/login", this.loginForm).then(res => {
          if (res.code === "200") {
            localStorage.setItem("xm-user", JSON.stringify(res.data))

            // 跳转逻辑更新：先判断ADMIN，再判断是否为TEA，最后兜底/front/home
            let targetPath = "/front/home";
            if (res.data.role === "ADMIN") {
              targetPath = "/";
            } else if (res.data.level === "TEA") {
              targetPath = "/front1/home";
            }
            this.$router.push(targetPath);

            this.$message.success("登录成功")
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    },
    register() {
      this.$refs.registerRef.validate(valid => {
        if (!valid) return
        this.$request.post("/register", this.registerForm).then(res => {
          if (res.code === "200") {
            this.isRegister = false
            this.$message.success("注册成功，请登录")
            // 注册成功后可顺便清空表单
            this.$refs.registerRef.resetFields()
          } else {
            this.$message.error(res.msg)
          }
        })
      })
    }
  }
}
</script>

<style scoped>
/* 容器背景，支持居中和3D透视 */
.container {
  height: 100vh;
  background: url("@/assets/imgs/bg.jpg") center/cover no-repeat;
  /* 如果没有背景图，可以使用这个渐变作为替补 */
  background-color: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  perspective: 1200px;
}

/* 翻转卡片包装器 */
.flip-wrapper {
  width: 420px; /* 稍微加宽，让内容不拥挤 */
  height: 440px; /* 增加高度，避免注册页内容溢出 */
  position: relative;
  transform-style: preserve-3d;
  transition: transform 0.8s cubic-bezier(0.4, 0.2, 0.2, 1); /* 让翻转动画更丝滑 */
}

.flip-wrapper.flipped {
  transform: rotateY(180deg);
}

/* 正反面基础卡片样式 */
.card {
  position: absolute;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.95); /* 轻微透明感 */
  padding: 40px 35px;
  border-radius: 16px; /* 更大的圆角 */
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1); /* 增加柔和的高级阴影 */
  backface-visibility: hidden;
  box-sizing: border-box;
}

.back {
  transform: rotateY(180deg);
}

/* 标题区域 */
.title-header {
  text-align: center;
  margin-bottom: 30px;
}

.title {
  font-size: 24px;
  color: #303133;
  margin: 0 0 5px 0;
  font-weight: bold;
  letter-spacing: 1px;
}

.subtitle {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

/* 按钮样式美化 */
.btn.primary-btn {
  width: 100%;
  margin-top: 10px;
  background: linear-gradient(135deg, #409EFF 0%, #2a60c9 100%);
  color: #fff;
  border: none;
  font-size: 16px;
  border-radius: 8px;
  height: 42px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
}

.btn.primary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(64, 158, 255, 0.4);
  background: linear-gradient(135deg, #66b1ff 0%, #3a75df 100%);
}

.btn.primary-btn:active {
  transform: translateY(0);
}

/* 切换文字区域 */
.switch {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
}

.switch-text {
  color: #606266;
}

.switch a {
  color: #409EFF;
  font-weight: bold;
  cursor: pointer;
  text-decoration: none;
  transition: color 0.3s;
}

.switch a:hover {
  color: #2a60c9;
  text-decoration: underline;
}

/* Element UI 输入框深度覆盖（让输入框圆润一点） */
::v-deep .el-input__inner {
  border-radius: 8px;
  height: 42px;
  line-height: 42px;
}
</style>