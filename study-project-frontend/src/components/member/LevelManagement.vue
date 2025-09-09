<template>
  <div class="level-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>会员等级管理</span>
          <el-button @click="refreshData" type="primary" size="small">刷新</el-button>
        </div>
      </template>
      
      <!-- 当前等级信息 -->
      <div class="current-level-section">
        <el-card class="current-level-card">
          <template #header>
            <span>当前等级信息</span>
          </template>
          <div class="level-info" v-if="currentLevel">
            <div class="level-badge">
              <el-tag :type="getLevelColor(currentLevel.levelName)" size="large">
                {{ currentLevel.levelName }}
              </el-tag>
            </div>
            <div class="level-details">
              <p><strong>等级描述：</strong>{{ currentLevel.levelDescription }}</p>
              <p><strong>所需积分：</strong>{{ currentLevel.minPoints }}</p>
              <p><strong>折扣比例：</strong>{{ (currentLevel.discountRate * 100).toFixed(1) }}%</p>
              <p><strong>提前预约：</strong>{{ currentLevel.priorityBooking }}天</p>
              <p><strong>免费次数：</strong>{{ currentLevel.freeBookingTimes }}次/月</p>
              <p><strong>特殊权益：</strong>{{ currentLevel.specialPrivileges || '无' }}</p>
            </div>
          </div>
          <div v-else class="no-level">
            <el-empty description="暂无等级信息"></el-empty>
          </div>
        </el-card>
      </div>
      
      <!-- 等级进度 -->
      <div class="level-progress-section">
        <el-card>
          <template #header>
            <span>升级进度</span>
          </template>
          <div v-if="nextLevel && currentPoints < nextLevel.minPoints">
            <div class="progress-info">
              <p>距离下一等级 <el-tag>{{ nextLevel.levelName }}</el-tag> 还需 <strong>{{ nextLevel.minPoints - currentPoints }}</strong> 积分</p>
            </div>
            <el-progress 
              :percentage="getProgressPercentage()" 
              :stroke-width="20"
              :show-text="true"
              :format="() => `${getProgressPercentage().toFixed(1)}%`"
            />
          </div>
          <div v-else>
            <el-result icon="success" title="恭喜！" sub-title="您已达到最高等级">
            </el-result>
          </div>
        </el-card>
      </div>
      
      <!-- 所有等级列表 -->
      <div class="all-levels-section">
        <el-card>
          <template #header>
            <span>所有等级</span>
          </template>
          <el-table :data="allLevels" stripe>
            <el-table-column prop="levelName" label="等级名称" width="120">
              <template #default="scope">
                <el-tag :type="getLevelColor(scope.row.levelName)">
                  {{ scope.row.levelName }}
                  <el-icon v-if="isCurrentLevel(scope.row)" style="margin-left: 5px;"><Star /></el-icon>
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="levelDescription" label="描述" min-width="200"></el-table-column>
            <el-table-column prop="minPoints" label="所需积分" width="120"></el-table-column>
            <el-table-column prop="discountRate" label="折扣比例" width="120">
              <template #default="scope">
                {{ (scope.row.discountRate * 100).toFixed(1) }}%
              </template>
            </el-table-column>
            <el-table-column prop="priorityBooking" label="提前预约" width="120">
              <template #default="scope">
                {{ scope.row.priorityBooking }}天
              </template>
            </el-table-column>
            <el-table-column prop="freeBookingTimes" label="免费次数" width="120">
              <template #default="scope">
                {{ scope.row.freeBookingTimes }}次/月
              </template>
            </el-table-column>
            <el-table-column prop="specialPrivileges" label="特殊权益" min-width="150">
              <template #default="scope">
                {{ scope.row.specialPrivileges || '无' }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
      
      <!-- 升级历史 -->
      <div class="upgrade-history-section">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>升级历史</span>
              <el-button @click="loadUpgradeHistory" type="primary" size="small">刷新历史</el-button>
            </div>
          </template>
          <el-table :data="upgradeHistory" v-loading="historyLoading" stripe>
            <el-table-column prop="fromLevel" label="原等级" width="120">
              <template #default="scope">
                <el-tag type="info">{{ scope.row.fromLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="toLevel" label="升级到" width="120">
              <template #default="scope">
                <el-tag type="success">{{ scope.row.toLevel }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="upgradeTime" label="升级时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.upgradeTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="pointsAtUpgrade" label="升级时积分" width="120"></el-table-column>
            <el-table-column prop="reason" label="升级原因" min-width="200"></el-table-column>
          </el-table>
          <div v-if="upgradeHistory.length === 0 && !historyLoading" class="no-history">
            <el-empty description="暂无升级历史"></el-empty>
          </div>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'
import { Star } from '@element-plus/icons-vue'

const loading = ref(false)
const historyLoading = ref(false)
const currentLevel = ref(null)
const nextLevel = ref(null)
const allLevels = ref([])
const upgradeHistory = ref([])
const currentPoints = ref(0)

// 获取当前会员信息（包含积分和等级）
const loadMemberProfile = () => {
  get('/api/members/profile', {}, (data) => {
    currentPoints.value = data.points || 0
    // 根据等级名称获取等级详细信息
    if (data.level) {
      loadCurrentLevelByName(data.level)
    }
  }, (message) => {
    console.log('获取会员信息失败:', message)
  })
}

// 根据等级名称获取等级详细信息
const loadCurrentLevelByName = (levelName) => {
  get(`/api/member-levels/name/${levelName}`, {}, (data) => {
    currentLevel.value = data
    // 当前等级加载完成后，查找下一个等级
    findNextLevel()
  }, (message) => {
    console.log('获取当前等级详细信息失败:', message)
  })
}

// 获取所有等级
const loadAllLevels = () => {
  get('/api/member-levels/enabled', {}, (data) => {
    allLevels.value = Array.isArray(data) ? data : []
    // 所有等级加载完成后，查找下一个等级
    findNextLevel()
  }, (message) => {
    ElMessage.error('获取等级列表失败: ' + message)
  })
}

// 查找下一个等级
const findNextLevel = () => {
  if (currentLevel.value && allLevels.value.length > 0) {
    // 按照minPoints排序，确保等级顺序正确
    const sortedLevels = [...allLevels.value].sort((a, b) => a.minPoints - b.minPoints)
    const currentIndex = sortedLevels.findIndex(level => level.levelId === currentLevel.value.levelId)
    if (currentIndex >= 0 && currentIndex < sortedLevels.length - 1) {
      nextLevel.value = sortedLevels[currentIndex + 1]
    } else {
      nextLevel.value = null
    }
  }
}

// 获取升级历史
const loadUpgradeHistory = () => {
  historyLoading.value = true
  get('/api/members/profile/level/history', {}, (data) => {
    upgradeHistory.value = Array.isArray(data) ? data : []
    historyLoading.value = false
  }, (message) => {
    ElMessage.error('获取升级历史失败: ' + message)
    historyLoading.value = false
  })
}

// 刷新所有数据
const refreshData = () => {
  loadMemberProfile()
  loadAllLevels()
  loadUpgradeHistory()
}

// 获取等级颜色
const getLevelColor = (levelName) => {
  const colorMap = {
    '青铜': 'warning',
    '白银': 'info',
    '黄金': 'warning',
    '铂金': 'success',
    '钻石': 'primary',
    '王者': 'danger'
  }
  return colorMap[levelName] || 'info'
}

// 判断是否为当前等级
const isCurrentLevel = (level) => {
  return currentLevel.value && currentLevel.value.levelId === level.levelId
}

// 计算升级进度百分比
const getProgressPercentage = () => {
  if (!currentLevel.value || !nextLevel.value) return 0
  
  const currentRequired = currentLevel.value.minPoints
  const nextRequired = nextLevel.value.minPoints
  const progress = currentPoints.value - currentRequired
  const total = nextRequired - currentRequired
  
  return Math.min(Math.max((progress / total) * 100, 0), 100)
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  refreshData()
})
</script>

<style scoped>
.level-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.current-level-section {
  margin-bottom: 20px;
}

.current-level-card {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.current-level-card :deep(.el-card__header) {
  background: rgba(255, 255, 255, 0.1);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
}

.level-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.level-badge {
  flex-shrink: 0;
}

.level-details {
  flex: 1;
}

.level-details p {
  margin: 8px 0;
  font-size: 14px;
}

.level-progress-section {
  margin-bottom: 20px;
}

.progress-info {
  margin-bottom: 15px;
  text-align: center;
}

.all-levels-section {
  margin-bottom: 20px;
}

.upgrade-history-section {
  margin-bottom: 20px;
}

.no-level,
.no-history {
  text-align: center;
  padding: 20px;
}

:deep(.el-progress-bar__outer) {
  background-color: #e4e7ed;
}

:deep(.el-progress-bar__inner) {
  background: linear-gradient(90deg, #409eff 0%, #67c23a 100%);
}
</style>