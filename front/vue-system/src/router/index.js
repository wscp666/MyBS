import { createRouter, createWebHistory } from 'vue-router'   //两种路由模式 createWebHashHistory, createWeHistory 

// 1. 引入你的页面组件
import Login from '../views/Login.vue'
import Home from '../views/Home.vue'
// 你可以继续引入其他页面，比如 About 等
// import About from '@/views/About.vue'

// 2. 定义路由规则   '/':为默认路由
const routes = [
  { path: '/',redirect:'/Login' },
  { path: '/Login',name: 'Login',component: Login },
  { 
    path: '/home', 
    name: 'Home',
    component: Home,
    redirect: '/home/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue')
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('../views/Reservation.vue')
      },
      {
        path: 'time-config',
        name: 'TimeConfig',
        component: () => import('../views/TimeConfig.vue')
      },
      {
        path: 'visitor',
        name: 'Visitor',
        component: () => import('../views/Visitor.vue')
      },
      {
        path: 'interviewee',
        name: 'Interviewee',
        component: () => import('../views/Interviewee.vue')
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('../views/Admin.vue')
      },
      {
        path: 'car',
        name: 'Car',
        component: () => import('../views/Car.vue')
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('../views/Notice.vue')
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/Statistics.vue')
      },
      {
        path: 'personal',
        name: 'Personal',
        component: () => import('../views/Personal.vue')
      },
      {
        path: 'adminTwo',
        name: 'adminTwo',
        component: () => import('../views/AdminTwo.vue')
      },
      {
        path: 'college',
        name: 'college',
        component: () => import('../views/College.vue')
      },
      {
        path: 'carType',
        name: 'carType',
        component: () => import('../views/CarType.vue')
      }
    ]
  }
  // 可以在这里继续添加更多路由
  // {
  //   path: '/about',
  //   name: 'About',
  //   component: About
  // }
]

// 3. 创建路由实例
const router = createRouter({
  // 使用 history 模式（去掉地址栏的 #）////
  history: createWebHistory(),
  routes
})

// 添加全局前置守卫 
router.beforeEach((to, from, next) => { 
  const userId = sessionStorage.getItem('user_id') 
  
  // 如果用户已登录且访问登录页，重定向到首页 
  if (userId && to.path === '/Login') { 
    next('/home') 
  } 
  // 如果用户未登录且访问需要登录的页面，重定向到登录页 
  else if (!userId && to.path.startsWith('/home')) { 
    next('/Login') 
  } 
  // 其他情况正常放行 
  else { 
    next() 
  } 
})

// 4. 导出路由
export default router