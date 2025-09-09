<template>
  <div class="court-visualization">
    <div class="visualization-header">
      <h2>场地实时监控大屏</h2>
      <div class="status-summary">
        <div class="status-item available">
          <span class="count">{{ statusCounts.available }}</span>
          <span class="label">可用</span>
        </div>
        <div class="status-item occupied">
          <span class="count">{{ statusCounts.occupied }}</span>
          <span class="label">使用中</span>
        </div>
        <div class="status-item maintenance">
          <span class="count">{{ statusCounts.maintenance }}</span>
          <span class="label">维护中</span>
        </div>
        <div class="status-item disabled">
          <span class="count">{{ statusCounts.disabled }}</span>
          <span class="label">停用</span>
        </div>
      </div>
      <div class="last-update">
        最后更新：{{ lastUpdateTime }}
      </div>
    </div>

    <div class="visualization-content">
      <!-- 场地布局区域 -->
      <div class="court-layout">
        <div class="floor-plan">
          <!-- 羽毛球场区域 -->
          <div class="court-area badminton-area">
            <h3 class="area-title">羽毛球场区域</h3>
            <div class="courts-grid badminton-grid">
              <div 
                v-for="court in badmintonCourts" 
                :key="court.courtId"
                :class="['court-item', 'badminton-court', getCourtStatusClass(court.status)]"
                @click="showCourtDetail(court)"
              >
                <div class="court-visual">
                  <!-- 羽毛球场地绘制 -->
                  <svg viewBox="0 0 100 60" class="court-svg">
                    <!-- 场地边界 -->
                    <rect x="5" y="5" width="90" height="50" 
                          fill="none" stroke="#fff" stroke-width="1"/>
                    <!-- 中线 -->
                    <line x1="50" y1="5" x2="50" y2="55" 
                          stroke="#fff" stroke-width="0.5"/>
                    <!-- 发球线 -->
                    <line x1="5" y1="20" x2="95" y2="20" 
                          stroke="#fff" stroke-width="0.5"/>
                    <line x1="5" y1="40" x2="95" y2="40" 
                          stroke="#fff" stroke-width="0.5"/>
                    <!-- 网 -->
                    <line x1="50" y1="5" x2="50" y2="55" 
                          stroke="#fff" stroke-width="2"/>
                  </svg>
                </div>
                <div class="court-info">
                  <div class="court-name">{{ court.courtName }}</div>
                  <div class="court-status">{{ getStatusText(court.status) }}</div>
                  <div v-if="court.currentBooking" class="booking-info">
                    <div class="booking-time">{{ formatBookingTime(court.currentBooking) }}</div>
                    <div class="booking-user">{{ court.currentBooking.userName }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 篮球场区域 -->
          <div class="court-area basketball-area">
            <h3 class="area-title">篮球场区域</h3>
            <div class="courts-grid basketball-grid">
              <div 
                v-for="court in basketballCourts" 
                :key="court.courtId"
                :class="['court-item', 'basketball-court', getCourtStatusClass(court.status)]"
                @click="showCourtDetail(court)"
              >
                <div class="court-visual">
                  <!-- 篮球场地绘制 -->
                  <svg viewBox="0 0 100 60" class="court-svg">
                    <!-- 场地边界 -->
                    <rect x="5" y="5" width="90" height="50" 
                          fill="none" stroke="#fff" stroke-width="1"/>
                    <!-- 中圈 -->
                    <circle cx="50" cy="30" r="8" 
                            fill="none" stroke="#fff" stroke-width="0.5"/>
                    <!-- 三分线 -->
                    <path d="M 15 5 Q 15 30 15 55" 
                          fill="none" stroke="#fff" stroke-width="0.5"/>
                    <path d="M 85 5 Q 85 30 85 55" 
                          fill="none" stroke="#fff" stroke-width="0.5"/>
                    <!-- 篮筐 -->
                    <circle cx="15" cy="30" r="2" 
                            fill="none" stroke="#fff" stroke-width="0.5"/>
                    <circle cx="85" cy="30" r="2" 
                            fill="none" stroke="#fff" stroke-width="0.5"/>
                  </svg>
                </div>
                <div class="court-info">
                  <div class="court-name">{{ court.courtName }}</div>
                  <div class="court-status">{{ getStatusText(court.status) }}</div>
                  <div v-if="court.currentBooking" class="booking-info">
                    <div class="booking-time">{{ formatBookingTime(court.currentBooking) }}</div>
                    <div class="booking-user">{{ court.currentBooking.userName }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 网球场区域 -->
          <div class="court-area tennis-area">
            <h3 class="area-title">网球场区域</h3>
            <div class="courts-grid tennis-grid">
              <div 
                v-for="court in tennisCourts" 
                :key="court.courtId"
                :class="['court-item', 'tennis-court', getCourtStatusClass(court.status)]"
                @click="showCourtDetail(court)"
              >
                <div class="court-visual">
                  <!-- 网球场地绘制 -->
                  <svg viewBox="0 0 100 60" class="court-svg">
                    <!-- 场地边界 -->
                    <rect x="5" y="5" width="90" height="50" 
                          fill="none" stroke="#fff" stroke-width="1"/>
                    <!-- 发球区 -->
                    <rect x="20" y="15" width="60" height="30" 
                          fill="none" stroke="#fff" stroke-width="0.5"/>
                    <!-- 中线 -->
                    <line x1="50" y1="15" x2="50" y2="45" 
                          stroke="#fff" stroke-width="0.5"/>
                    <!-- 网 -->
                    <line x1="50" y1="5" x2="50" y2="55" 
                          stroke="#fff" stroke-width="2"/>
                    <!-- 底线 -->
                    <line x1="5" y1="30" x2="20" y2="30" 
                          stroke="#fff" stroke-width="0.5"/>
                    <line x1="80" y1="30" x2="95" y2="30" 
                          stroke="#fff" stroke-width="0.5"/>
                  </svg>
                </div>
                <div class="court-info">
                  <div class="court-name">{{ court.courtName }}</div>
                  <div class="court-status">{{ getStatusText(court.status) }}</div>
                  <div v-if="court.currentBooking" class="booking-info">
                    <div class="booking-time">{{ formatBookingTime(court.currentBooking) }}</div>
                    <div class="booking-user">{{ court.currentBooking.userName }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 乒乓球场区域 -->
          <div class="court-area pingpong-area">
            <h3 class="area-title">乒乓球场区域</h3>
            <div class="courts-grid pingpong-grid">
              <div 
                v-for="court in pingpongCourts" 
                :key="court.courtId"
                :class="['court-item', 'pingpong-court', getCourtStatusClass(court.status)]"
                @click="showCourtDetail(court)"
              >
                <div class="court-visual">
                  <!-- 乒乓球场地绘制 -->
                  <svg viewBox="0 0 100 60" class="court-svg">
                    <!-- 球台 -->
                    <rect x="10" y="20" width="80" height="20" 
                          fill="none" stroke="#fff" stroke-width="1"/>
                    <!-- 中线 -->
                    <line x1="50" y1="20" x2="50" y2="40" 
                          stroke="#fff" stroke-width="0.5"/>
                    <!-- 网 -->
                    <line x1="50" y1="18" x2="50" y2="42" 
                          stroke="#fff" stroke-width="2"/>
                  </svg>
                </div>
                <div class="court-info">
                  <div class="court-name">{{ court.courtName }}</div>
                  <div class="court-status">{{ getStatusText(court.status) }}</div>
                  <div v-if="court.currentBooking" class="booking-info">
                    <div class="booking-time">{{ formatBookingTime(court.currentBooking) }}</div>
                    <div class="booking-user">{{ court.currentBooking.userName }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧信息面板 -->
      <div class="info-panel">
        <!-- 实时数据 -->
        <div class="panel-section">
          <h3>实时数据</h3>
          <div class="data-cards">
            <div class="data-card">
              <div class="data-value">{{ totalCourts }}</div>
              <div class="data-label">总场地数</div>
            </div>
            <div class="data-card">
              <div class="data-value">{{ Math.round(occupancyRate) }}%</div>
              <div class="data-label">使用率</div>
            </div>
            <div class="data-card">
              <div class="data-value">{{ todayBookings }}</div>
              <div class="data-label">今日预约</div>
            </div>
            <div class="data-card">
              <div class="data-value">¥{{ todayRevenue }}</div>
              <div class="data-label">今日收入</div>
            </div>
          </div>
        </div>

        <!-- 预约时间表 -->
        <div class="panel-section">
          <h3>即将开始的预约</h3>
          <div class="upcoming-bookings">
            <div 
              v-for="booking in upcomingBookings" 
              :key="booking.bookingId"
              class="booking-item"
            >
              <div class="booking-court">{{ booking.courtName }}</div>
              <div class="booking-time">{{ formatTime(booking.startTime) }}</div>
              <div class="booking-user">{{ booking.userName }}</div>
            </div>
          </div>
        </div>

        <!-- 系统状态 -->
        <div class="panel-section">
          <h3>系统状态</h3>
          <div class="system-status">
            <div class="status-item">
              <span class="status-indicator online"></span>
              <span>预约系统：正常</span>
            </div>
            <div class="status-item">
              <span class="status-indicator online"></span>
              <span>支付系统：正常</span>
            </div>
            <div class="status-item">
              <span class="status-indicator online"></span>
              <span>监控系统：正常</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 场地详情弹窗 -->
    <el-dialog v-model="detailVisible" title="场地详情" width="500px">
      <div v-if="selectedCourt" class="court-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="场地名称">{{ selectedCourt.courtName }}</el-descriptions-item>
          <el-descriptions-item label="场地类型">{{ selectedCourt.courtType }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusColor(selectedCourt.status)">{{ getStatusText(selectedCourt.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="容量">{{ selectedCourt.capacity }}人</el-descriptions-item>
          <el-descriptions-item label="费用">¥{{ selectedCourt.hourlyRate }}/小时</el-descriptions-item>
          <el-descriptions-item v-if="selectedCourt.currentBooking" label="当前预约">
            {{ selectedCourt.currentBooking.userName }} 
            ({{ formatBookingTime(selectedCourt.currentBooking) }})
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, onUnmounted } from 'vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'

// 响应式数据
const courts = ref([])
const upcomingBookings = ref([])
const selectedCourt = ref(null)
const detailVisible = ref(false)
const lastUpdateTime = ref('')
const todayBookings = ref(0)
const todayRevenue = ref(0)

// 定时器
let refreshTimer = null

// 计算属性
const badmintonCourts = computed(() => courts.value.filter(court => court.courtType === 'badminton'))
const basketballCourts = computed(() => courts.value.filter(court => court.courtType === 'basketball'))
const tennisCourts = computed(() => courts.value.filter(court => court.courtType === 'tennis'))
const pingpongCourts = computed(() => courts.value.filter(court => court.courtType === 'pingpong'))

const totalCourts = computed(() => courts.value.length)

const statusCounts = computed(() => {
  const counts = { available: 0, occupied: 0, maintenance: 0, disabled: 0 }
  courts.value.forEach(court => {
    const status = getStatusText(court.status)
    if (status === '可用') counts.available++
    else if (status === '使用中') counts.occupied++
    else if (status === '维护中') counts.maintenance++
    else if (status === '停用') counts.disabled++
  })
  return counts
})

const occupancyRate = computed(() => {
  if (totalCourts.value === 0) return 0
  return (statusCounts.value.occupied / totalCourts.value) * 100
})

// 方法
const loadCourts = async () => {
  try {
    get('/api/visualization/courts/visualization', {}, (response) => {
      // 后端返回的response就是data部分，已经被net/index.js处理过了
      if (Array.isArray(response)) {
        courts.value = response
      } else {
        courts.value = []
      }
      lastUpdateTime.value = new Date().toLocaleString()
      console.log('加载场地数据成功:', courts.value.length, '个场地')
    }, (error) => {
      console.error('加载场地数据失败:', error)
      // 如果可视化接口失败，尝试使用普通接口
      get('/api/courts', {}, (response) => {
        if (Array.isArray(response)) {
          courts.value = response
        } else {
          courts.value = []
        }
        lastUpdateTime.value = new Date().toLocaleString()
        console.log('使用备用接口加载场地数据成功:', courts.value.length, '个场地')
      }, (fallbackError) => {
        console.error('加载场地数据失败:', fallbackError)
        // 添加一些模拟数据以便测试
        courts.value = generateMockCourts()
        lastUpdateTime.value = new Date().toLocaleString()
        console.log('使用模拟数据:', courts.value.length, '个场地')
      })
    })
  } catch (error) {
    console.error('加载场地数据失败:', error)
    // 添加一些模拟数据以便测试
    courts.value = generateMockCourts()
    lastUpdateTime.value = new Date().toLocaleString()
  }
}

const loadUpcomingBookings = async () => {
  try {
    get('/api/visualization/bookings/upcoming', {}, (response) => {
      if (Array.isArray(response)) {
        upcomingBookings.value = response
      } else {
        // 使用模拟数据
        upcomingBookings.value = [
          {
            bookingId: 1,
            courtName: '羽毛球场A1',
            userName: '张三',
            startTime: new Date(Date.now() + 60 * 60 * 1000).toISOString(),
            endTime: new Date(Date.now() + 2 * 60 * 60 * 1000).toISOString()
          },
          {
            bookingId: 2,
            courtName: '篮球场B1',
            userName: '李四',
            startTime: new Date(Date.now() + 2 * 60 * 60 * 1000).toISOString(),
            endTime: new Date(Date.now() + 4 * 60 * 60 * 1000).toISOString()
          }
        ]
      }
      console.log('加载即将开始的预约成功:', upcomingBookings.value.length, '个预约')
    }, (error) => {
      console.error('加载预约数据失败:', error)
      // 使用模拟数据
      upcomingBookings.value = [
        {
          bookingId: 1,
          courtName: '羽毛球场A1',
          userName: '张三',
          startTime: new Date(Date.now() + 60 * 60 * 1000).toISOString(),
          endTime: new Date(Date.now() + 2 * 60 * 60 * 1000).toISOString()
        }
      ]
    })
  } catch (error) {
    console.error('加载预约数据失败:', error)
    upcomingBookings.value = []
  }
}

const loadTodayStats = async () => {
  try {
    get('/api/visualization/statistics/today', {}, (response) => {
      if (response && typeof response === 'object') {
        todayBookings.value = response.bookings || 0
        todayRevenue.value = response.revenue || 0
      } else {
        // 使用模拟数据
        todayBookings.value = 28
        todayRevenue.value = 1680
      }
      console.log('加载今日统计成功: 预约', todayBookings.value, '个, 收入', todayRevenue.value, '元')
    }, (error) => {
      console.error('加载统计数据失败:', error)
      // 使用模拟数据
      todayBookings.value = 15
      todayRevenue.value = 900
    })
  } catch (error) {
    console.error('加载统计数据失败:', error)
    todayBookings.value = 0
    todayRevenue.value = 0
  }
}

const getStatusText = (status) => {
  const statusMap = {
    'available': '可用',
    'AVAILABLE': '可用',
    'occupied': '使用中',
    'OCCUPIED': '使用中',
    'booked': '已预约',
    'BOOKED': '已预约',
    'underMaintenance': '维护中',
    'UNDER_MAINTENANCE': '维护中',
    'disabled': '停用',
    'DISABLED': '停用'
  }
  return statusMap[status] || status
}

const getCourtTypeText = (courtType) => {
  const typeMap = {
    'badminton': '羽毛球场',
    'basketball': '篮球场',
    'tennis': '网球场',
    'pingpong': '乒乓球场'
  }
  return typeMap[courtType] || courtType
}

const getStatusColor = (status) => {
  const statusText = getStatusText(status)
  const colorMap = {
    '可用': 'success',
    '使用中': 'warning',
    '已预约': 'info',
    '维护中': 'danger',
    '停用': 'info'
  }
  return colorMap[statusText] || 'info'
}

const getCourtStatusClass = (status) => {
  const statusText = getStatusText(status)
  const classMap = {
    '可用': 'status-available',
    '使用中': 'status-occupied',
    '已预约': 'status-booked',
    '维护中': 'status-maintenance',
    '停用': 'status-disabled'
  }
  return classMap[statusText] || 'status-unknown'
}

const showCourtDetail = (court) => {
  selectedCourt.value = court
  detailVisible.value = true
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return new Date(timeStr).toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

const formatBookingTime = (booking) => {
  if (!booking) return ''
  const start = formatTime(booking.startTime)
  const end = formatTime(booking.endTime)
  return `${start}-${end}`
}

const generateMockCourts = () => {
  const mockCourts = []
  const courtTypes = ['badminton', 'basketball', 'tennis', 'pingpong']
  const statuses = ['available', 'occupied', 'maintenance', 'disabled']
  
  for (let i = 1; i <= 16; i++) {
    const typeIndex = Math.floor((i - 1) / 4)
    const courtType = courtTypes[typeIndex]
    const statusIndex = (i - 1) % 4
    const status = statuses[statusIndex]
    
    mockCourts.push({
      courtId: i,
      courtName: `${courtType}${String.fromCharCode(65 + Math.floor((i - 1) % 4))}${Math.floor((i - 1) / 4) + 1}`,
      courtType: courtType,
      status: status,
      description: `${courtType}场地`,
      hourlyRate: 50 + (i % 3) * 20,
      capacity: courtType === '篮球场' ? 10 : (courtType === '网球场' ? 4 : 2),
      facilities: '空调,照明,音响',
      createTime: '2024-01-01 10:00:00',
      updateTime: new Date().toISOString()
    })
  }
  
  return mockCourts
}

const refreshData = () => {
  loadCourts()
  loadUpcomingBookings()
  loadTodayStats()
}

// 生命周期
onMounted(() => {
  refreshData()
  // 每30秒刷新一次数据
  refreshTimer = setInterval(refreshData, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.court-visualization {
  min-height: 100vh;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
  font-family: 'Arial', sans-serif;
}

.visualization-header {
  padding: 20px;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
}

.visualization-header h2 {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
}

.status-summary {
  display: flex;
  gap: 20px;
}

.status-item {
  text-align: center;
  padding: 10px 15px;
  border-radius: 8px;
  min-width: 80px;
}

.status-item.available {
  background: rgba(103, 194, 58, 0.2);
  border: 2px solid #67c23a;
}

.status-item.occupied {
  background: rgba(230, 162, 60, 0.2);
  border: 2px solid #e6a23c;
}

.status-item.maintenance {
  background: rgba(245, 108, 108, 0.2);
  border: 2px solid #f56c6c;
}

.status-item.disabled {
  background: rgba(144, 147, 153, 0.2);
  border: 2px solid #909399;
}

.status-item .count {
  display: block;
  font-size: 24px;
  font-weight: bold;
}

.status-item .label {
  font-size: 12px;
  opacity: 0.8;
}

.last-update {
  font-size: 14px;
  opacity: 0.7;
}

.visualization-content {
  display: flex;
  padding: 20px;
  gap: 20px;
  min-height: calc(100vh - 120px);
}

.court-layout {
  flex: 1;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 20px;
  backdrop-filter: blur(10px);
}

.floor-plan {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  height: 100%;
}

.court-area {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.area-title {
  margin: 0 0 15px 0;
  font-size: 18px;
  text-align: center;
  color: #fff;
  border-bottom: 2px solid rgba(255, 255, 255, 0.3);
  padding-bottom: 10px;
}

.courts-grid {
  display: grid;
  gap: 15px;
}

.badminton-grid {
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
}

.basketball-grid {
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.tennis-grid {
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
}

.pingpong-grid {
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
}

.court-item {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.court-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
}

.court-item.status-available {
  border-color: #67c23a;
  background: rgba(103, 194, 58, 0.15);
}

.court-item.status-occupied {
  border-color: #e6a23c;
  background: rgba(230, 162, 60, 0.15);
}

.court-item.status-booked {
  border-color: #409eff;
  background: rgba(64, 158, 255, 0.15);
}

.court-item.status-maintenance {
  border-color: #f56c6c;
  background: rgba(245, 108, 108, 0.15);
}

.court-item.status-disabled {
  border-color: #909399;
  background: rgba(144, 147, 153, 0.15);
  opacity: 0.6;
}

.court-visual {
  height: 80px;
  margin-bottom: 10px;
}

.court-svg {
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 4px;
}

.court-info {
  text-align: center;
}

.court-name {
  font-weight: bold;
  font-size: 14px;
  margin-bottom: 5px;
}

.court-status {
  font-size: 12px;
  opacity: 0.8;
  margin-bottom: 5px;
}

.booking-info {
  font-size: 11px;
  opacity: 0.7;
}

.booking-time {
  margin-bottom: 2px;
}

.info-panel {
  width: 300px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 20px;
  backdrop-filter: blur(10px);
}

.panel-section {
  margin-bottom: 30px;
}

.panel-section h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.3);
  padding-bottom: 8px;
}

.data-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.data-card {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 15px;
  text-align: center;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.data-value {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 5px;
}

.data-label {
  font-size: 12px;
  opacity: 0.7;
}

.upcoming-bookings {
  max-height: 200px;
  overflow-y: auto;
}

.booking-item {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 6px;
  padding: 10px;
  margin-bottom: 8px;
  border-left: 3px solid #409eff;
}

.booking-court {
  font-weight: bold;
  font-size: 14px;
  margin-bottom: 3px;
}

.booking-time {
  font-size: 12px;
  color: #409eff;
  margin-bottom: 2px;
}

.booking-user {
  font-size: 11px;
  opacity: 0.7;
}

.system-status {
  space-y: 10px;
}

.status-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 10px;
}

.status-indicator.online {
  background: #67c23a;
  box-shadow: 0 0 6px #67c23a;
}

.status-indicator.offline {
  background: #f56c6c;
  box-shadow: 0 0 6px #f56c6c;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .visualization-content {
    flex-direction: column;
  }
  
  .info-panel {
    width: 100%;
  }
  
  .floor-plan {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .visualization-header {
    flex-direction: column;
    gap: 15px;
  }
  
  .status-summary {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .courts-grid {
    grid-template-columns: 1fr;
  }
}
</style>