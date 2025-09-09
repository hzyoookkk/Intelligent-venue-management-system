import { createRouter, createWebHistory } from 'vue-router'

// 统一活动模块路由配置
const unifiedRoutes = [
  {
    path: '/unified',
    name: 'Unified',
    redirect: '/unified/activities',
    meta: {
      title: '统一活动系统',
      requiresAuth: true
    }
  },
  {
    path: '/unified/activities',
    name: 'UnifiedActivities',
    component: () => import('@/components/unified/UnifiedActivityParticipation.vue'),
    meta: {
      title: '活动参与',
      requiresAuth: true,
      breadcrumb: [
        { text: '首页', to: '/' },
        { text: '统一活动系统', to: '/unified' },
        { text: '活动参与', to: '/unified/activities' }
      ]
    }
  },
  {
    path: '/unified/management',
    name: 'UnifiedManagement',
    component: () => import('@/components/unified/UnifiedActivityManagement.vue'),
    meta: {
      title: '活动管理',
      requiresAuth: true,
      roles: ['admin', 'organizer'], // 需要管理员或组织者权限
      breadcrumb: [
        { text: '首页', to: '/' },
        { text: '统一活动系统', to: '/unified' },
        { text: '活动管理', to: '/unified/management' }
      ]
    }
  },
  {
    path: '/unified/my-activities',
    name: 'UnifiedMyActivities',
    component: () => import('@/components/unified/UnifiedMyActivities.vue'),
    meta: {
      title: '我的活动',
      requiresAuth: true,
      breadcrumb: [
        { text: '首页', to: '/' },
        { text: '统一活动系统', to: '/unified' },
        { text: '我的活动', to: '/unified/my-activities' }
      ]
    }
  }
]

export default unifiedRoutes

// 导出用于菜单配置的路由信息
export const unifiedMenuConfig = {
  title: '统一活动系统',
  icon: 'Calendar',
  path: '/unified',
  children: [
    {
      title: '活动参与',
      icon: 'UserFilled',
      path: '/unified/activities',
      component: 'UnifiedActivityParticipation'
    },
    {
      title: '活动管理',
      icon: 'Setting',
      path: '/unified/management',
      component: 'UnifiedActivityManagement',
      roles: ['admin', 'organizer']
    },
    {
      title: '我的活动',
      icon: 'User',
      path: '/unified/my-activities',
      component: 'UnifiedMyActivities'
    }
  ]
}

// 兼容性路由映射 - 将原有的Activity和Event路由重定向到统一系统
export const compatibilityRoutes = [
  // Activity模块兼容性路由
  {
    path: '/activities',
    redirect: '/unified/activities'
  },
  {
    path: '/activities/participation',
    redirect: '/unified/activities'
  },
  {
    path: '/activities/management',
    redirect: '/unified/management'
  },
  {
    path: '/activities/my',
    redirect: '/unified/my-activities'
  },
  
  // Event模块兼容性路由
  {
    path: '/events',
    redirect: '/unified/activities'
  },
  {
    path: '/events/participation',
    redirect: '/unified/activities'
  },
  {
    path: '/events/management',
    redirect: '/unified/management'
  },
  {
    path: '/events/my',
    redirect: '/unified/my-activities'
  }
]

// 权限检查函数
export const checkRoutePermission = (route, userRoles) => {
  if (!route.meta?.roles) {
    return true // 没有角色限制的路由
  }
  
  if (!userRoles || userRoles.length === 0) {
    return false // 用户没有任何角色
  }
  
  // 检查用户是否具有所需的角色
  return route.meta.roles.some(role => userRoles.includes(role))
}

// 面包屑导航生成函数
export const generateBreadcrumb = (route) => {
  return route.meta?.breadcrumb || [
    { text: '首页', to: '/' },
    { text: route.meta?.title || '页面', to: route.path }
  ]
}