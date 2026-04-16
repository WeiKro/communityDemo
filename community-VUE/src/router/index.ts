import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: () => {
        const userStore = useUserStore()
        if (userStore.isLoggedIn) {
          return userStore.isAdmin() ? '/admin' : '/home'
        }
        return '/login'
      }
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { requiresAuth: false, title: '业主登录' }
    },
    {
      path: '/admin/login',
      name: 'AdminLogin',
      component: () => import('@/views/AdminLogin.vue'),
      meta: { requiresAuth: false, title: '管理员登录' }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: { requiresAuth: false, title: '注册' }
    },
    {
      path: '/home',
      name: 'Home',
      component: () => import('@/views/Home.vue'),
      meta: { requiresAuth: true, role: 'owner', title: '业主主页' }
    },
    {
      path: '/admin',
      name: 'AdminHome',
      component: () => import('@/views/AdminHome.vue'),
      meta: { requiresAuth: true, role: 'admin', title: '管理员主页' }
    }
  ]
})

// 全局前置守卫：路由权限验证
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 设置页面标题
  document.title = (to.meta.title as string) || '小区物业管理系统'
  
  // 如果路由需要认证
  if (to.meta.requiresAuth) {
    // 检查是否已登录
    if (userStore.isLoggedIn) {
      // 检查角色权限
      const requiredRole = to.meta.role as string
      if (requiredRole) {
        if (requiredRole === 'admin' && !userStore.isAdmin()) {
          // 需要管理员权限但当前是业主，跳转到业主主页
          next('/home')
          return
        } else if (requiredRole === 'owner' && userStore.isAdmin()) {
          // 需要业主权限但当前是管理员，跳转到管理员主页
          next('/admin')
          return
        }
      }
      next()
    } else {
      // 未登录，跳转到登录页
      next({
        path: '/login',
        query: { redirect: to.fullPath } // 保存原来要去的路径
      })
    }
  } else {
    // 不需要认证的路由，直接放行
    // 如果已登录且要去登录/注册页，根据角色跳转到对应主页
    if ((to.path === '/login' || to.path === '/admin/login' || to.path === '/register') && userStore.isLoggedIn) {
      next(userStore.isAdmin() ? '/admin' : '/home')
    } else {
      next()
    }
  }
})

export default router

