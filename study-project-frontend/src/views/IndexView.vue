<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <h2>智能体育场馆系统</h2>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar :size="32" :src="getAvatarUrl()" class="user-avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              {{ currentUser.username }}
              <el-icon class="el-icon--right">
                <arrow-down />
              </el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    
    <el-container>
      <!-- 侧边导航栏 -->
      <el-aside width="200px" class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical"
          @select="handleMenuSelect"
        >
          <el-menu-item index="dashboard">
            <el-icon><house /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <el-menu-item index="member-profile">
            <el-icon><user /></el-icon>
            <span>我的会员信息</span>
          </el-menu-item>
          
          <el-menu-item index="points-record">
            <el-icon><coin /></el-icon>
            <span>积分记录</span>
          </el-menu-item>
          
          <el-menu-item index="level-management">
            <el-icon><trophy /></el-icon>
            <span>等级管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="unified-activities">
            <el-icon><calendar /></el-icon>
            <span>活动中心</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="unified-my-activities">
            <el-icon><star /></el-icon>
            <span>我的活动</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="packages">
            <el-icon><shopping-bag /></el-icon>
            <span>套餐商城</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="my-packages">
            <el-icon><tickets /></el-icon>
            <span>我的套餐</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="courts">
            <el-icon><office-building /></el-icon>
            <span>场地预约</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="my-bookings">
            <el-icon><calendar /></el-icon>
            <span>我的预约</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="courses">
            <el-icon><document /></el-icon>
            <span>课程中心</span>
          </el-menu-item>
          
          <el-menu-item v-if="!isAdmin" index="my-course-enrollments">
            <el-icon><tickets /></el-icon>
            <span>我的课程</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="unified-activity-management">
            <el-icon><setting /></el-icon>
            <span>活动管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="package-management">
            <el-icon><setting /></el-icon>
            <span>套餐管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="package-usage-management">
            <el-icon><document /></el-icon>
            <span>套餐使用管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="admin-booking-management">
            <el-icon><calendar /></el-icon>
            <span>预约管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="member-management">
            <el-icon><setting /></el-icon>
            <span>会员管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="admin-level-management">
            <el-icon><medal /></el-icon>
            <span>等级系统管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="admin-benefit-management">
            <el-icon><setting /></el-icon>
            <span>权益管理</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="admin-statistics">
            <el-icon><trophy /></el-icon>
            <span>统计分析</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="course-management">
            <el-icon><document /></el-icon>
            <span>课程管理</span>
          </el-menu-item>
          
          <!-- 调试工具 -->
          <el-menu-item index="network-test">
            <el-icon><Tools /></el-icon>
            <span>网络诊断</span>
          </el-menu-item>
          <el-menu-item index="booking-debug">
            <el-icon><Tools /></el-icon>
            <span>预约诊断</span>
          </el-menu-item>
          <el-menu-item index="login-test">
            <el-icon><Tools /></el-icon>
            <span>登录诊断</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区域 -->
      <el-main class="main-content">
        <div v-if="activeMenu === 'dashboard'" class="dashboard">
          <!-- 欢迎横幅 -->
          <div class="welcome-banner">
            <div class="banner-content">
              <div class="welcome-text">
                <h1 class="welcome-title">
                  <el-icon class="welcome-icon"><Trophy /></el-icon>
                  欢迎回来，{{ currentUser.username }}！
                </h1>
                <p class="welcome-subtitle">智能体育场馆系统为您提供全方位的运动体验</p>
              </div>
              <div class="welcome-illustration">
                <el-icon class="illustration-icon"><OfficeBuilding /></el-icon>
              </div>
            </div>
          </div>

          <!-- 会员统计信息 -->
          <div class="stats-section">
            <h3 class="section-title">
              <el-icon><DataAnalysis /></el-icon>
              我的数据概览
            </h3>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-card class="stat-card points-card" shadow="hover">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><Coin /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-number">{{ memberInfo?.points || 0 }}</div>
                      <div class="stat-label">我的积分</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="stat-card level-card" shadow="hover">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><Medal /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-number">{{ memberInfo?.level || '普通会员' }}</div>
                      <div class="stat-label">会员等级</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card class="stat-card email-card" shadow="hover">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><Message /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-number">{{ memberInfo?.email || '未设置' }}</div>
                      <div class="stat-label">联系邮箱</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 快捷操作 -->
          <div class="quick-actions">
            <h3 class="section-title">
              <el-icon><Lightning /></el-icon>
              快捷操作
            </h3>
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('courts')">
                  <div class="action-content">
                    <el-icon class="action-icon"><OfficeBuilding /></el-icon>
                    <div class="action-title">场地预约</div>
                    <div class="action-desc">预约您喜欢的运动场地</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('packages')">
                  <div class="action-content">
                    <el-icon class="action-icon"><ShoppingBag /></el-icon>
                    <div class="action-title">套餐商城</div>
                    <div class="action-desc">购买优惠的运动套餐</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('my-bookings')">
                  <div class="action-content">
                    <el-icon class="action-icon"><Calendar /></el-icon>
                    <div class="action-title">我的预约</div>
                    <div class="action-desc">查看和管理预约记录</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('unified-activities')">
                  <div class="action-content">
                    <el-icon class="action-icon"><Star /></el-icon>
                    <div class="action-title">活动中心</div>
                    <div class="action-desc">参与精彩的体育活动</div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-row :gutter="20" style="margin-top: 20px;">
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('unified-my-activities')">
                  <div class="action-content">
                    <el-icon class="action-icon"><Bell /></el-icon>
                    <div class="action-title">我的活动</div>
                    <div class="action-desc">查看我参与的活动记录</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('courses')">
                  <div class="action-content">
                    <el-icon class="action-icon"><Document /></el-icon>
                    <div class="action-title">课程中心</div>
                    <div class="action-desc">报名参加专业课程培训</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('my-course-enrollments')">
                  <div class="action-content">
                    <el-icon class="action-icon"><Tickets /></el-icon>
                    <div class="action-title">我的课程</div>
                    <div class="action-desc">查看已报名的课程安排</div>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card" shadow="hover" @click="handleMenuSelect('court-visualization')">
                  <div class="action-content">
                    <el-icon class="action-icon"><Monitor /></el-icon>
                    <div class="action-title">场地大屏</div>
                    <div class="action-desc">实时监控场地使用状况</div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>

          <!-- 系统公告 -->
          <div class="announcements">
            <h3 class="section-title">
              <el-icon><Bell /></el-icon>
              系统公告
            </h3>
            <el-card class="announcement-card" shadow="hover">
              <div class="announcement-item">
                <div class="announcement-badge">新功能</div>
                <div class="announcement-content">
                  <div class="announcement-title">套餐系统全新上线</div>
                  <div class="announcement-desc">现在您可以购买各种优惠套餐，享受更多运动乐趣！</div>
                  <div class="announcement-time">2025-07-29</div>
                </div>
              </div>
              <div class="announcement-item">
                <div class="announcement-badge update">更新</div>
                <div class="announcement-content">
                  <div class="announcement-title">会员等级系统优化</div>
                  <div class="announcement-desc">会员等级权益全面升级，更多专属福利等您体验！</div>
                  <div class="announcement-time">2025-07-28</div>
                </div>
              </div>
            </el-card>
          </div>
        </div>
        
        <member-profile v-else-if="activeMenu === 'member-profile'" @avatar-updated="handleAvatarUpdated" />
        <points-record v-else-if="activeMenu === 'points-record'" />
        <level-management v-else-if="activeMenu === 'level-management'" />
        <member-management v-else-if="activeMenu === 'member-management' && isAdmin" />
        <admin-level-management v-else-if="activeMenu === 'admin-level-management' && isAdmin" />
        <admin-benefit-management v-else-if="activeMenu === 'admin-benefit-management' && isAdmin" />
        <admin-statistics v-else-if="activeMenu === 'admin-statistics' && isAdmin" />
        <unified-activity-participation v-else-if="activeMenu === 'unified-activities' && !isAdmin" />
        <unified-my-activities v-else-if="activeMenu === 'unified-my-activities' && !isAdmin" />
        <unified-activity-management v-else-if="activeMenu === 'unified-activity-management' && isAdmin" />
        <package-list v-else-if="activeMenu === 'packages'" />
        <my-packages v-else-if="activeMenu === 'my-packages' && !isAdmin" />
        <package-management v-else-if="activeMenu === 'package-management' && isAdmin" />
        <package-usage-management v-else-if="activeMenu === 'package-usage-management' && isAdmin" />
        <court-list v-else-if="activeMenu === 'courts' && !isAdmin" />
        <booking-management v-else-if="activeMenu === 'my-bookings' && !isAdmin" />
        <course-list v-else-if="activeMenu === 'courses' && !isAdmin" />
        <my-course-enrollments v-else-if="activeMenu === 'my-course-enrollments' && !isAdmin" />
        <admin-booking-management v-else-if="activeMenu === 'admin-booking-management' && isAdmin" />
        <course-management v-else-if="activeMenu === 'course-management' && isAdmin" />
        <network-test v-else-if="activeMenu === 'network-test'" />
        <booking-debug v-else-if="activeMenu === 'booking-debug'" />
        <login-test v-else-if="activeMenu === 'login-test'" />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'
import { 
  ArrowDown, 
  House, 
  User, 
  Setting, 
  Coin, 
  Trophy, 
  Medal, 
  Calendar, 
  ShoppingBag, 
  Tickets, 
  Document, 
  OfficeBuilding, 
  Tools,
  DataAnalysis,
  Message,
  Lightning,
  Star,
  Bell,
  Monitor
} from '@element-plus/icons-vue'
import router from '@/router/index.js'
import MemberProfile from '@/components/member/MemberProfile.vue'
import MemberManagement from '@/components/member/MemberManagement.vue'
import PointsRecord from '@/components/member/PointsRecord.vue'
import LevelManagement from '@/components/member/LevelManagement.vue'
import AdminLevelManagement from '@/components/member/AdminLevelManagement.vue'
import AdminBenefitManagement from '@/components/member/AdminBenefitManagement.vue'
import AdminStatistics from '@/components/member/AdminStatistics.vue'
import UnifiedActivityParticipation from '@/components/unified/UnifiedActivityParticipation.vue'
import UnifiedMyActivities from '@/components/unified/UnifiedMyActivities.vue'
import UnifiedActivityManagement from '@/components/unified/UnifiedActivityManagement.vue'
import PackageList from '@/components/package/PackageList.vue'
import MyPackages from '@/components/package/MyPackages.vue'
import PackageManagement from '@/components/package/PackageManagement.vue'
import PackageUsageManagement from '@/components/package/PackageUsageManagement.vue'
import CourtList from '@/components/court/CourtList.vue'
import BookingManagement from '@/components/court/BookingManagement.vue'
import AdminBookingManagement from '@/components/court/AdminBookingManagement.vue'
import CourseList from '@/components/course/CourseList.vue'
import MyCourseEnrollments from '@/components/course/MyCourseEnrollments.vue'
import CourseManagement from '@/components/course/CourseManagement.vue'
import NetworkTest from '@/components/debug/NetworkTest.vue'
import BookingDebug from '@/components/debug/BookingDebug.vue'
import LoginTest from '@/components/debug/LoginTest.vue'

const activeMenu = ref('dashboard')
const isAdmin = ref(false)
const memberInfo = ref(null)

const currentUser = reactive({
  username: '用户',
  memberId: null
})

const loadUserInfo = () => {
  // 首先获取用户认证信息和角色
  get('/api/auth/user-info', {}, (data) => {
    currentUser.username = data.username
    currentUser.memberId = data.memberId
    
    // 使用后端返回的角色信息判断是否为管理员
    isAdmin.value = data.role === 'ADMIN'
    
    // 如果是会员，再加载详细的会员信息
    if (data.isMember) {
      get('/api/members/profile', {}, (memberData) => {
        memberInfo.value = memberData
      }, (message) => {
        console.log('获取会员详细信息失败:', message)
      })
    }
  }, (message) => {
    // 如果获取会员信息失败，可能是认证问题或会话未完全建立
    console.log('获取会员信息失败:', message)
    
    // 添加重试机制，避免因会话建立时序问题导致的失败
    setTimeout(() => {
      get('/api/auth/user-info', {}, (data) => {
        currentUser.username = data.username
        currentUser.memberId = data.memberId
        isAdmin.value = data.role === 'ADMIN'
        
        if (data.isMember) {
          get('/api/members/profile', {}, (memberData) => {
            memberInfo.value = memberData
          }, (message) => {
            console.log('获取会员详细信息失败:', message)
          })
        }
      }, (retryMessage) => {
        // 重试后仍然失败，可能确实是认证问题
        console.log('重试后仍获取用户信息失败:', retryMessage)
        ElMessage.error('获取用户信息失败，请重新登录')
        router.push('/')
      })
    }, 500)
  })
}

const handleMenuSelect = (index) => {
  // 对于管理员功能，通过路由跳转触发权限检查
  if (index === 'course-management') {
    router.push('/admin/course-management')
    return
  }
  if (index === 'admin-level-management') {
    router.push('/admin/level-management')
    return
  }
  if (index === 'package-management') {
    router.push('/admin/package-management')
    return
  }
  if (index === 'package-usage-management') {
    router.push('/admin/package-usage-management')
    return
  }
  
  // 场地大屏跳转到独立页面
  if (index === 'court-visualization') {
    router.push('/court-visualization')
    return
  }
  
  activeMenu.value = index
}

const handleCommand = (command) => {
  if (command === 'logout') {
    logout()
  } else if (command === 'profile') {
    activeMenu.value = 'member-profile'
  }
}

const logout = () => {
  get('/api/auth/logout', {}, (message) => {
    ElMessage.success(message)
    router.push('/')
  })
}

const getAvatarUrl = () => {
  if (memberInfo.value && memberInfo.value.avatar) {
    // 如果avatar已经是完整URL，直接返回；否则拼接服务器地址
    if (memberInfo.value.avatar.startsWith('http')) {
      return memberInfo.value.avatar
    }
    return `http://localhost:8080${memberInfo.value.avatar}`
  }
  return ''
}

const handleAvatarUpdated = (newAvatarUrl) => {
  // 更新memberInfo中的头像信息
  if (memberInfo.value) {
    memberInfo.value.avatar = newAvatarUrl
    // 强制触发响应式更新
    memberInfo.value = { ...memberInfo.value }
  }
  // 重新加载用户信息确保数据同步
  setTimeout(() => {
    loadUserInfo()
  }, 100)
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadUserInfo()
  
  // 根据当前路由设置activeMenu
  const currentPath = router.currentRoute.value.path
  if (currentPath === '/admin/course-management') {
    activeMenu.value = 'course-management'
  } else if (currentPath === '/admin/level-management') {
    activeMenu.value = 'admin-level-management'
  } else if (currentPath === '/admin/package-management') {
    activeMenu.value = 'package-management'
  } else if (currentPath === '/admin/package-usage-management') {
    activeMenu.value = 'package-usage-management'
  }
})

// 监听路由变化
watch(() => router.currentRoute.value.path, (newPath) => {
  if (newPath === '/admin/course-management') {
    activeMenu.value = 'course-management'
  } else if (newPath === '/admin/level-management') {
    activeMenu.value = 'admin-level-management'
  } else if (newPath === '/admin/package-management') {
    activeMenu.value = 'package-management'
  } else if (newPath === '/admin/package-usage-management') {
    activeMenu.value = 'package-usage-management'
  }
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  display: flex;
  align-items: center;
  padding: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 100;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-content h2 {
  margin: 0;
  font-size: 20px;
}

.user-info {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  cursor: pointer;
  color: white;
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  border: 2px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.user-avatar:hover {
  border-color: rgba(255, 255, 255, 0.8);
  transform: scale(1.05);
}

.sidebar {
  background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
  border-right: 1px solid #e1e8ed;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
}

.main-content {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  padding: 24px;
  position: relative;
  overflow-y: auto;
}

.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.dashboard h3 {
  margin-top: 0;
  color: #303133;
}

/* 欢迎横幅样式 */
.welcome-banner {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border-radius: 16px;
  padding: 40px;
  margin-bottom: 30px;
  color: white;
  position: relative;
  overflow: hidden;
}

.welcome-banner::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

.banner-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
}

.welcome-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.welcome-icon {
  font-size: 36px;
  color: #ffd700;
}

.welcome-subtitle {
  font-size: 16px;
  opacity: 0.9;
  margin: 0;
}

.illustration-icon {
  font-size: 80px;
  opacity: 0.3;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

/* 区块标题样式 */
.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title .el-icon {
  color: #4facfe;
}

/* 统计卡片样式 */
.stats-section {
  margin-bottom: 30px;
}

.stat-card {
  border-radius: 12px;
  border: none;
  transition: all 0.3s ease;
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.15);
}

.points-card {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.level-card {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.email-card {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 20px;
  color: white;
}

.stat-icon {
  font-size: 40px;
  margin-right: 20px;
  opacity: 0.9;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

/* 快捷操作样式 */
.quick-actions {
  margin-bottom: 30px;
}

.action-card {
  border-radius: 12px;
  border: none;
  transition: all 0.3s ease;
  cursor: pointer;
  height: 140px;
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
  border: 2px solid #4facfe;
}

.action-content {
  text-align: center;
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.action-icon {
  font-size: 36px;
  color: #4facfe;
  margin-bottom: 12px;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.action-desc {
  font-size: 12px;
  color: #7f8c8d;
  line-height: 1.4;
}

/* 公告样式 */
.announcements {
  margin-bottom: 30px;
}

.announcement-card {
  border-radius: 12px;
  border: none;
}

.announcement-item {
  display: flex;
  align-items: flex-start;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}

.announcement-item:last-child {
  border-bottom: none;
}

.announcement-badge {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  margin-right: 16px;
  white-space: nowrap;
}

.announcement-badge.update {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.announcement-content {
  flex: 1;
}

.announcement-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.announcement-desc {
  font-size: 14px;
  color: #7f8c8d;
  line-height: 1.5;
  margin-bottom: 8px;
}

.announcement-time {
  font-size: 12px;
  color: #bdc3c7;
}

.stats {
  margin-top: 30px;
}

.stat-item {
  padding: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.el-menu-vertical {
  border-right: none;
  background: transparent;
}

.el-menu-vertical :deep(.el-menu-item) {
  margin: 4px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
  border: none;
  background: transparent;
  color: #64748b;
  font-weight: 500;
}

.el-menu-vertical :deep(.el-menu-item:hover) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(79, 172, 254, 0.3);
}

.el-menu-vertical :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.el-menu-vertical :deep(.el-menu-item .el-icon) {
  margin-right: 12px;
  font-size: 18px;
  transition: all 0.3s ease;
}

.el-menu-vertical :deep(.el-menu-item:hover .el-icon),
.el-menu-vertical :deep(.el-menu-item.is-active .el-icon) {
  transform: scale(1.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .welcome-banner {
    padding: 20px;
  }
  
  .banner-content {
    flex-direction: column;
    text-align: center;
  }
  
  .welcome-title {
    font-size: 24px;
  }
  
  .illustration-icon {
    font-size: 60px;
    margin-top: 20px;
  }
  
  .action-card {
    height: 120px;
  }
  
  .action-icon {
    font-size: 28px;
  }
}
</style>