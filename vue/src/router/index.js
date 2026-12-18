import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const originalPush = VueRouter.prototype.push
VueRouter.prototype.push = function push (location) {
  return originalPush.call(this, location).catch(err => err)
}

const routes = [
  {
    path: '/',
    name: 'Manager',
    component: () => import('../views/Manager.vue'),
    redirect: '/home',  // 重定向到主页
    children: [
      { path: '403', name: 'NoAuth', meta: { name: '无权限' }, component: () => import('../views/manager/403') },
      { path: 'home', name: 'Home', meta: { name: '系统首页' }, component: () => import('../views/manager/Home') },
      { path: 'adminPerson', name: 'AdminPerson', meta: { name: '个人信息' }, component: () => import('../views/manager/AdminPerson') },
      { path: 'password', name: 'Password', meta: { name: '修改密码' }, component: () => import('../views/manager/Password') },
      { path: 'user', name: 'User', meta: { name: '用户管理' }, component: () => import('../views/manager/User') },
      { path: 'user1', name: 'User1', meta: { name: '老师管理' }, component: () => import('../views/manager/User1') },
      { path: 'admin', name: 'Admin', meta: { name: '管理员管理' }, component: () => import('../views/manager/Admin') },
      { path: 'notice', name: 'Notice', meta: { name: '系统公告' }, component: () => import('../views/manager/Notice') },

      { path: 'aiChat', name: 'AiChat', meta: { name: 'AI聊天' }, component: () => import('../views/manager/AiChat') },
      { path: 'course', name: 'Course', meta: { name: '课程信息' }, component: () => import('../views/manager/Course') },
      { path: 'allFile', name: 'AllFile', meta: { name: '文件信息' }, component: () => import('../views/manager/AllFile') },
      { path: 'plan', name: 'Plan', meta: { name: '培养方案' }, component: () => import('../views/manager/Plan') },
      { path: 'planCourse', name: 'PlanCourse', meta: { name: '方案课程' }, component: () => import('../views/manager/PlanCourse') },
      { path: 'schedule', name: 'Schedule', meta: { name: '排课信息' }, component: () => import('../views/manager/Schedule') },

      { path: 'chatGroup', name: 'ChatGroup', meta: { name: '聊天组' }, component: () => import('../views/manager/ChatGroup') },
      { path: 'chatInfo', name: 'ChatInfo', meta: { name: '聊天信息' }, component: () => import('../views/manager/ChatInfo') },
    ]
  },
  {
    path: '/front',
    name: 'Front',
    component: () => import('../views/Front.vue'),
    children: [
      { path: 'home', name: 'Home', meta: { name: '系统首页' }, component: () => import('../views/front/Home') },
      { path: 'person', name: 'Person', meta: { name: '个人信息' }, component: () => import('../views/front/Person') },
      { path: 'myComplain', name: 'MyComplain', meta: { name: '我的投诉' }, component: () => import('../views/front/MyComplain') },
      { path: 'ai', name: 'Ai', meta: { name: 'Ai对话' }, component: () => import('../views/front/AI') },
      { path: 'chat', name: 'chat', meta: { name: '实时对话' }, component: () => import('../views/front/Chat') },
      { path: 'plan', name: 'Plan', meta: { name: '培养方案' }, component: () => import('../views/front/Plan') },
      { path: 'notice', name: 'Notice', meta: { name: '系统公告' }, component: () => import('../views/front/Notice') },
    ]
  },
  {
    path: '/front1',
    name: 'Front1',
    component: () => import('../views/Front1.vue'),
    children: [
      { path: 'home', name: 'Home', meta: { name: '系统首页' }, component: () => import('../views/front1/Home') },
      { path: 'allFile', name: 'AllFile', meta: { name: '文件信息' }, component: () => import('../views/front1/AllFile') },
      { path: 'person', name: 'Person', meta: { name: '个人信息' }, component: () => import('../views/front1/Person') },
      { path: 'chat', name: 'Chat', meta: { name: '实时对话' }, component: () => import('../views/front1/Chat') },
    ]
  },
  { path: '/login', name: 'Login', meta: { name: '登录' }, component: () => import('../views/Login.vue') },
  { path: '/register', name: 'Register', meta: { name: '注册' }, component: () => import('../views/Register.vue') },
  { path: '*', name: 'NotFound', meta: { name: '无法访问' }, component: () => import('../views/404.vue') },
]

const router = new VueRouter({
  // mode: 'history',
  mode: 'hash',
  base: process.env.BASE_URL,
  routes
})

// 路由守卫
router.beforeEach((to ,from, next) => {
  let user = JSON.parse(localStorage.getItem("xm-user") || '{}');
  if (to.path === '/') {
    if (user.role) {
      if (user.role === 'USER') {
        next('/front/home')
      } else {
        next('/home')
      }
    } else {
      next('/login')
    }
  } else {
    next()
  }
})

export default router
