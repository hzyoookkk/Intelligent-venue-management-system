<template>
  <div class="admin-statistics">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>统计分析</span>
          <el-button @click="refreshStatistics" type="primary">刷新数据</el-button>
        </div>
      </template>
      
      <!-- 总体统计 -->
      <div class="overview-stats">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.totalMembers || 0 }}</div>
                <div class="stat-label">总会员数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.totalPoints || 0 }}</div>
                <div class="stat-label">总积分</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.avgPoints || 0 }}</div>
                <div class="stat-label">平均积分</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ overviewStats.activeMembers || 0 }}</div>
                <div class="stat-label">活跃会员</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 等级分布统计 -->
      <div class="level-stats-section">
        <h3>会员等级分布</h3>
        <el-table :data="levelStats" v-loading="levelLoading" stripe>
          <el-table-column prop="levelName" label="等级名称" width="150"></el-table-column>
          <el-table-column prop="memberCount" label="会员数量" width="120">
            <template #default="scope">
              <el-tag type="primary">{{ scope.row.memberCount }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="percentage" label="占比" width="120">
            <template #default="scope">
              <el-progress 
                :percentage="parseFloat(scope.row.percentage)" 
                :show-text="false" 
                :stroke-width="8"
              ></el-progress>
              <span style="margin-left: 10px;">{{ scope.row.percentage }}%</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalPoints" label="总积分" width="120"></el-table-column>
          <el-table-column prop="avgPoints" label="平均积分" width="120">
            <template #default="scope">
              {{ Math.round(scope.row.avgPoints) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 积分统计 -->
      <div class="points-stats-section">
        <h3>积分统计分析</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>积分分布区间</span>
              </template>
              <el-table :data="pointsDistribution" size="small">
                <el-table-column prop="range" label="积分区间" width="120"></el-table-column>
                <el-table-column prop="count" label="会员数量" width="100">
                  <template #default="scope">
                    <el-tag>{{ scope.row.count }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="percentage" label="占比" width="120">
                  <template #default="scope">
                    {{ scope.row.percentage }}%
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>最近注册统计</span>
              </template>
              <el-table :data="recentRegistrations" size="small">
                <el-table-column prop="date" label="日期" width="120"></el-table-column>
                <el-table-column prop="count" label="注册数量" width="100">
                  <template #default="scope">
                    <el-tag type="success">{{ scope.row.count }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="level" label="主要等级" width="100"></el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 升级历史统计 -->
      <div class="upgrade-stats-section">
        <h3>等级升级历史</h3>
        <el-table :data="upgradeHistory" v-loading="upgradeLoading" stripe>
          <el-table-column prop="memberUsername" label="会员用户名" width="150"></el-table-column>
          <el-table-column prop="fromLevel" label="原等级" width="120">
            <template #default="scope">
              <el-tag type="info">{{ scope.row.fromLevel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="toLevel" label="新等级" width="120">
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
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'

const levelLoading = ref(false)
const upgradeLoading = ref(false)
const levelStats = ref([])
const upgradeHistory = ref([])
const pointsDistribution = ref([])
const recentRegistrations = ref([])

const overviewStats = reactive({
  totalMembers: 0,
  totalPoints: 0,
  avgPoints: 0,
  activeMembers: 0
})

const loadLevelStatistics = () => {
  levelLoading.value = true
  get('/api/member-levels/statistics', {}, (data) => {
    console.log('获取到的统计数据:', data) // 调试信息
    levelStats.value = data
    levelLoading.value = false
    
    // 计算总体统计
    const total = data.reduce((sum, item) => {
      const count = parseInt(item.memberCount) || 0
      console.log(`等级 ${item.levelName}: memberCount=${item.memberCount} (解析为${count})`) // 调试信息
      return sum + count
    }, 0)
    
    const totalPoints = data.reduce((sum, item) => {
      const points = parseInt(item.totalPoints) || 0
      console.log(`等级 ${item.levelName}: totalPoints=${item.totalPoints} (解析为${points})`) // 调试信息
      return sum + points
    }, 0)
    
    console.log(`总会员数: ${total}, 总积分: ${totalPoints}`) // 调试信息
    console.log(`数据类型检查 - total类型: ${typeof total}, totalPoints类型: ${typeof totalPoints}`) // 调试信息
    
    overviewStats.totalMembers = total
    overviewStats.totalPoints = totalPoints
    overviewStats.avgPoints = total > 0 ? Math.round(totalPoints / total) : 0
    overviewStats.activeMembers = Math.round(total * 0.7) // 假设70%为活跃用户
    
    console.log(`平均积分计算: ${totalPoints} / ${total} = ${overviewStats.avgPoints}`) // 调试信息
    console.log(`最终结果 - avgPoints类型: ${typeof overviewStats.avgPoints}, 值: ${overviewStats.avgPoints}`) // 调试信息
    
    // 计算百分比
    levelStats.value.forEach(item => {
      item.percentage = total > 0 ? ((parseInt(item.memberCount || 0) / total) * 100).toFixed(1) : '0.0'
    })
  }, (message) => {
    ElMessage.error('获取等级统计失败：' + message)
    levelLoading.value = false
  })
}

const loadUpgradeHistory = () => {
  upgradeLoading.value = true
  get('/api/member-levels/upgrade-history', {}, (data) => {
    upgradeHistory.value = data.slice(0, 10) // 只显示最近10条
    upgradeLoading.value = false
  }, (message) => {
    ElMessage.error('获取升级历史失败：' + message)
    upgradeLoading.value = false
  })
}

const loadPointsDistribution = () => {
  // 模拟积分分布数据
  pointsDistribution.value = [
    { range: '0-500', count: 45, percentage: '30.0' },
    { range: '501-1000', count: 38, percentage: '25.3' },
    { range: '1001-2000', count: 32, percentage: '21.3' },
    { range: '2001-5000', count: 25, percentage: '16.7' },
    { range: '5000+', count: 10, percentage: '6.7' }
  ]
}

const loadRecentRegistrations = () => {
  // 模拟最近注册数据
  const today = new Date()
  recentRegistrations.value = []
  
  for (let i = 6; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    recentRegistrations.value.push({
      date: date.toLocaleDateString('zh-CN'),
      count: Math.floor(Math.random() * 10) + 1,
      level: '普通会员'
    })
  }
}

const refreshStatistics = () => {
  loadLevelStatistics()
  loadUpgradeHistory()
  loadPointsDistribution()
  loadRecentRegistrations()
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  refreshStatistics()
})
</script>

<style scoped>
.admin-statistics {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.overview-stats {
  margin-bottom: 30px;
}

.stat-card {
  text-align: center;
  border: 1px solid #e4e7ed;
}

.stat-content {
  padding: 20px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.level-stats-section,
.points-stats-section,
.upgrade-stats-section {
  margin-top: 30px;
}

.level-stats-section h3,
.points-stats-section h3,
.upgrade-stats-section h3 {
  margin-bottom: 20px;
  color: #303133;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.el-progress {
  width: 80px;
  display: inline-block;
}
</style>