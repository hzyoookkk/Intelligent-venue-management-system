import { createRouter, createWebHistory } from 'vue-router'
import WelcomeView from '@/views/WelcomeView.vue'
import LoginPage from '@/components/welcome/LoginPage.vue'
import RegisterPage from '@/components/welcome/RegisterPage.vue'
import ForgetPage from '@/components/welcome/ForgetPage.vue'
import IndexView from '@/views/IndexView.vue'
import PointsRecord from '@/components/member/PointsRecord.vue'
import LevelManagement from '@/components/member/LevelManagement.vue'
import AdminLevelManagement from '@/components/member/AdminLevelManagement.vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'welcome',
      component: WelcomeView,
      children: [
        {
          path: '',
          name: 'welcome-login',
          component: LoginPage
        }, {
          path: 'register',
          name: 'welcome-register',
          component: RegisterPage
        }, {
          path: 'forget',
          name: 'welcome-forget',
          component: ForgetPage
        }
      ]
    }, {
      path: '/index',
      name: 'index',
      component: IndexView,
      meta: { requiresAuth: true }
    }, {
      path: '/points-record',
      name: 'points-record',
      component: PointsRecord,
      meta: { requiresAuth: true }
    }, {
      path: '/level-management',
      name: 'level-management',
      component: LevelManagement,
      meta: { requiresAuth: true }
    }, {
      path: '/admin/level-management',
      name: 'admin-level-management',
      component: AdminLevelManagement,
      meta: { requiresAuth: true }
    }, {
      path: '/unified-activities',
      name: 'unified-activity-management',
      component: () => import('@/components/unified/UnifiedActivityManagement.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/unified-activities/participation',
      name: 'unified-activity-participation',
      component: () => import('@/components/unified/UnifiedActivityParticipation.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/unified-activities/my-activities',
      name: 'unified-my-activities',
      component: () => import('@/components/unified/UnifiedMyActivities.vue'),
      meta: { requiresAuth: true }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 检查用户是否已登录
    get('/api/auth/user-info', {}, 
      (data) => {
        // 用户已登录，允许访问
        next()
      },
      (error) => {
        // 用户未登录，重定向到登录页
        ElMessage.warning('请先登录')
        next('/')
      }
    )
  } else {
    next()
  }
})

export default router
