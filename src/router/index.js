import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/dashboard/overview'
      },
      {
        path: 'overview',
        name: 'Overview',
        component: () => import('@/views/Overview.vue')
      },
      {
        path: 'sports',
        name: 'Sports',
        component: () => import('@/views/Sports.vue'),
        meta: { roles: ['ADMIN', 'TEACHER', 'STUDENT', 'REFEREE'] }
      },
      {
        path: 'my-registrations',
        name: 'MyRegistrations',
        component: () => import('@/views/MyRegistrations.vue'),
        meta: { roles: ['STUDENT'] }
      },
      {
        path: 'registrations',
        name: 'Registrations',
        component: () => import('@/views/Registrations.vue'),
        meta: { roles: ['ADMIN', 'TEACHER', 'REFEREE'] }
      },
      {
        path: 'analytics',
        name: 'Analytics',
        component: () => import('@/views/Analytics.vue'),
        meta: { roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/Notifications.vue')
      },
      {
        path: 'classes',
        name: 'Classes',
        component: () => import('@/views/Classes.vue'),
        meta: { roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'scoreboard',
        name: 'Scoreboard',
        component: () => import('@/views/Scoreboard.vue'),
        meta: { roles: ['ADMIN', 'TEACHER', 'STUDENT', 'REFEREE'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/Users.vue'),
        meta: { roles: ['ADMIN'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  const role = userInfo?.role
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta && Array.isArray(to.meta.roles) && to.meta.roles.length > 0) {
    if (!role || !to.meta.roles.includes(role)) {
      // 无权限则重定向到总览
      next('/dashboard/overview')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
