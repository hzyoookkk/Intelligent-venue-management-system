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
      component: IndexView,
      meta: { requiresAuth: true, requiresAdmin: true }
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
    }, {
      path: '/packages',
      name: 'package-list',
      component: () => import('@/components/package/PackageList.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/my-packages',
      name: 'my-packages',
      component: () => import('@/components/package/MyPackages.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/admin/package-management',
      name: 'package-management',
      component: IndexView,
      meta: { requiresAuth: true, requiresAdmin: true }
    }, {
      path: '/admin/package-usage-management',
      name: 'package-usage-management',
      component: IndexView,
      meta: { requiresAuth: true, requiresAdmin: true }
    }, {
      path: '/courts',
      name: 'court-list',
      component: () => import('@/components/court/CourtList.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/my-bookings',
      name: 'booking-management',
      component: () => import('@/components/court/BookingManagement.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/admin/booking-management',
      name: 'admin-booking-management',
      component: () => import('@/components/court/AdminBookingManagement.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    }, {
      path: '/courses',
      name: 'course-list',
      component: () => import('@/components/course/CourseList.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/courses/:courseId/schedules',
      name: 'course-schedule-list',
      component: () => import('@/components/course/CourseScheduleList.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/my-course-enrollments',
      name: 'my-course-enrollments',
      component: () => import('@/components/course/MyCourseEnrollments.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/admin/course-management',
      name: 'course-management',
      component: IndexView,
      meta: { requiresAuth: true, requiresAdmin: true },
      beforeEnter: (to, from, next) => {
        // 设置activeMenu为course-management
        next()
      }
    }, {
      path: '/admin/courses/:courseId/schedule-management',
      name: 'course-schedule-management',
      component: () => import('@/components/course/CourseScheduleManagement.vue'),
      meta: { requiresAuth: true, requiresAdmin: true }
    }, {
      path: '/debug/network-test',
      name: 'NetworkTest',
      component: () => import('@/components/debug/NetworkTest.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/debug/booking-debug',
      name: 'BookingDebug',
      component: () => import('@/components/debug/BookingDebug.vue'),
      meta: { requiresAuth: true }
    }, {
      path: '/court-visualization',
      name: 'court-visualization',
      component: () => import('@/components/court/CourtVisualization.vue'),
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
        // 检查是否需要管理员权限
        if (to.matched.some(record => record.meta.requiresAdmin)) {
          if (data.role === 'ADMIN') {
            // 用户是管理员，允许访问
            next()
          } else {
            // 用户不是管理员，拒绝访问
            ElMessage.error('权限不足，需要管理员权限')
            next('/index')
          }
        } else {
          // 普通认证页面，用户已登录，允许访问
          next()
        }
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
