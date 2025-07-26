<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <h2>智能体育场馆系统</h2>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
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
          
          <el-menu-item index="unified-activities">
            <el-icon><calendar /></el-icon>
            <span>活动中心</span>
          </el-menu-item>
          
          <el-menu-item v-if="isAdmin" index="unified-activity-management">
            <el-icon><setting /></el-icon>
            <span>活动管理</span>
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
        </el-menu>
      </el-aside>
      
      <!-- 主内容区域 -->
      <el-main class="main-content">
        <div v-if="activeMenu === 'dashboard'" class="dashboard">
          <el-card>
            <h3>欢迎进入智能体育场馆系统</h3>
            <p>您可以通过左侧菜单访问各项功能</p>
            
            <!-- 会员统计信息 -->
            <div class="member-stats">
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-number">{{ memberInfo?.points || 0 }}</div>
                      <div class="stat-label">积分</div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-number">{{ memberInfo?.level || '普通会员' }}</div>
                      <div class="stat-label">会员等级</div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="8">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-number">{{ memberInfo?.email || '未设置' }}</div>
                      <div class="stat-label">邮箱</div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </el-card>
        </div>
        
        <member-profile v-else-if="activeMenu === 'member-profile'" />
        <points-record v-else-if="activeMenu === 'points-record'" />
        <level-management v-else-if="activeMenu === 'level-management'" />
        <member-management v-else-if="activeMenu === 'member-management' && isAdmin" />
        <admin-level-management v-else-if="activeMenu === 'admin-level-management' && isAdmin" />
        <admin-benefit-management v-else-if="activeMenu === 'admin-benefit-management' && isAdmin" />
        <admin-statistics v-else-if="activeMenu === 'admin-statistics' && isAdmin" />
        <unified-activity-participation v-else-if="activeMenu === 'unified-activities'" />
        <unified-activity-management v-else-if="activeMenu === 'unified-activity-management' && isAdmin" />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'
import { ArrowDown, House, User, Setting, Coin, Trophy, Medal, Calendar } from '@element-plus/icons-vue'
import router from '@/router/index.js'
import MemberProfile from '@/components/member/MemberProfile.vue'
import MemberManagement from '@/components/member/MemberManagement.vue'
import PointsRecord from '@/components/member/PointsRecord.vue'
import LevelManagement from '@/components/member/LevelManagement.vue'
import AdminLevelManagement from '@/components/member/AdminLevelManagement.vue'
import AdminBenefitManagement from '@/components/member/AdminBenefitManagement.vue'
import AdminStatistics from '@/components/member/AdminStatistics.vue'
import UnifiedActivityParticipation from '@/components/unified/UnifiedActivityParticipation.vue'
import UnifiedActivityManagement from '@/components/unified/UnifiedActivityManagement.vue'

const activeMenu = ref('dashboard')
const isAdmin = ref(false)
const memberInfo = ref(null)

const currentUser = reactive({
  username: '用户'
})

const loadUserInfo = () => {
  // 加载会员信息
  get('/api/members/profile', {}, (data) => {
    memberInfo.value = data
    currentUser.username = data.username
    
    // 检查是否为管理员（这里简单判断，实际应该从后端获取角色信息）
    if (data.username === 'admin' || data.level === '钻石会员') {
      isAdmin.value = true
    }
  }, (message) => {
    // 如果获取会员信息失败，可能是认证问题
    console.log('获取会员信息失败:', message)
    ElMessage.error('获取会员信息失败，请重新登录')
    router.push('/')
  })
}

const handleMenuSelect = (index) => {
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

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  padding: 0;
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
}

.sidebar {
  background-color: #f5f7fa;
  border-right: 1px solid #e4e7ed;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
}

.dashboard h3 {
  margin-top: 0;
  color: #303133;
}

.stats {
  margin-top: 30px;
}

.stat-card {
  text-align: center;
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

.stat-label {
  font-size: 14px;
  color: #909399;
}

.el-menu-vertical {
  border-right: none;
}
</style>