<template>
  <div class="booking-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的预约</span>
          <el-button type="primary" @click="refreshData">
            <el-icon><refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>
      
      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总预约数" :value="statistics.totalBookings">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <calendar />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="待确认" :value="statistics.pendingBookings">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <clock />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="已确认" :value="statistics.confirmedBookings">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <check />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="总费用" :value="statistics.totalAmount" prefix="¥">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <money />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
      </div>
      
      <!-- 筛选区域 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="预约状态">
            <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="待确认" value="待确认"></el-option>
              <el-option label="已确认" value="已确认"></el-option>
              <el-option label="进行中" value="进行中"></el-option>
              <el-option label="已完成" value="已完成"></el-option>
              <el-option label="已取消" value="已取消"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="支付状态">
            <el-select v-model="filterForm.paymentStatus" placeholder="选择支付状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="未支付" value="未支付"></el-option>
              <el-option label="已支付" value="已支付"></el-option>
              <el-option label="已退款" value="已退款"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="日期范围">
            <el-date-picker
              v-model="filterForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="filterBookings">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 预约列表 -->
      <el-table :data="bookings" v-loading="loading" stripe>
        <el-table-column prop="bookingId" label="预约编号" width="100"></el-table-column>
        <el-table-column prop="courtName" label="场地名称" width="120"></el-table-column>
        <el-table-column prop="courtType" label="场地类型" width="100"></el-table-column>
        <el-table-column label="预约时间" width="300">
          <template #default="scope">
            <div>
              <div>开始：{{ formatDateTime(scope.row.startTime) }}</div>
              <div>结束：{{ formatDateTime(scope.row.endTime) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="estimatedPeople" label="预计人数" width="80"></el-table-column>
        <el-table-column prop="totalAmount" label="费用" width="80">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="预约状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusColor(scope.row.status)">{{ translateStatus(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatus" label="支付状态" width="100">
          <template #default="scope">
            <el-tag :type="getPaymentStatusColor(scope.row.paymentStatus)">{{ translatePaymentStatus(scope.row.paymentStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="bookingTime" label="预约时间" width="150">
          <template #default="scope">
            {{ formatDateTime(scope.row.bookingTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button @click="viewDetails(scope.row)" type="primary" size="small">详情</el-button>
            <el-button 
              v-if="scope.row.status === '待确认' || scope.row.status === '已确认' || scope.row.status === 'upcoming'"
              @click="cancelBooking(scope.row)" 
              type="danger" 
              size="small"
            >
              取消
            </el-button>
            <el-button 
              v-if="(scope.row.paymentStatus === '未支付' || scope.row.paymentStatus === 'unpaid') && scope.row.status !== '已取消' && scope.row.status !== 'cancelled'"
              @click="payBooking(scope.row)" 
              type="success" 
              size="small"
            >
              支付
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 预约详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="60%">
      <div v-if="selectedBooking" class="booking-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预约编号">{{ selectedBooking.bookingId }}</el-descriptions-item>
          <el-descriptions-item label="会员编号">{{ selectedBooking.memberId }}</el-descriptions-item>
          <el-descriptions-item label="场地名称">{{ selectedBooking.courtName }}</el-descriptions-item>
          <el-descriptions-item label="场地类型">{{ selectedBooking.courtType }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDateTime(selectedBooking.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDateTime(selectedBooking.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="预计人数">{{ selectedBooking.estimatedPeople }}人</el-descriptions-item>
          <el-descriptions-item label="总费用">¥{{ selectedBooking.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="预约状态">
            <el-tag :type="getStatusColor(selectedBooking.status)">{{ translateStatus(selectedBooking.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="getPaymentStatusColor(selectedBooking.paymentStatus)">{{ translatePaymentStatus(selectedBooking.paymentStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预约时间">{{ formatDateTime(selectedBooking.bookingTime) }}</el-descriptions-item>
          <el-descriptions-item label="取消时间" v-if="selectedBooking.cancelTime">
            {{ formatDateTime(selectedBooking.cancelTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ selectedBooking.remarks || '无' }}</el-descriptions-item>
          <el-descriptions-item label="取消原因" :span="2" v-if="selectedBooking.cancelReason">
            {{ selectedBooking.cancelReason }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
    
    <!-- 取消预约对话框 -->
    <el-dialog v-model="cancelDialogVisible" title="取消预约" width="40%">
      <div v-if="selectedBooking">
        <p>确定要取消以下预约吗？</p>
        <div class="cancel-booking-info">
          <p><strong>场地：</strong>{{ selectedBooking.courtName }}</p>
          <p><strong>时间：</strong>{{ formatDateTime(selectedBooking.startTime) }} 至 {{ formatDateTime(selectedBooking.endTime) }}</p>
          <p><strong>费用：</strong>¥{{ selectedBooking.totalAmount }}</p>
        </div>
        
        <el-form :model="cancelForm" label-width="100px">
          <el-form-item label="取消原因" required>
            <el-input 
              v-model="cancelForm.reason" 
              type="textarea" 
              placeholder="请输入取消原因"
              :rows="3"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmCancel" :loading="canceling">确认取消</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put } from '@/net'
import { Refresh, Calendar, Clock, Check, Money } from '@element-plus/icons-vue'

// 响应式数据
const bookings = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const selectedBooking = ref(null)
const canceling = ref(false)
const currentUser = ref({})

// 统计信息
const statistics = ref({
  totalBookings: 0,
  pendingBookings: 0,
  confirmedBookings: 0,
  totalAmount: 0
})

// 筛选表单
const filterForm = reactive({
  status: '',
  paymentStatus: '',
  dateRange: []
})

// 取消表单
const cancelForm = reactive({
  reason: ''
})

// 获取当前用户信息
const getCurrentUser = () => {
  get('/api/auth/user-info', {},
    (data) => {
      currentUser.value = data
      loadBookings()
      loadStatistics()
    },
    (error) => {
      ElMessage.error('获取用户信息失败：' + error)
    }
  )
}

// 加载预约列表
const loadBookings = () => {
  if (!currentUser.value.memberId) return
  
  loading.value = true
  
  let url = `/api/bookings/user/${currentUser.value.memberId}`
  const params = new URLSearchParams()
  
  // 添加分页参数
  params.append('page', currentPage.value.toString())
  params.append('pageSize', pageSize.value.toString())
  
  if (filterForm.status) {
    params.append('status', filterForm.status)
  }
  
  if (filterForm.paymentStatus) {
    params.append('paymentStatus', filterForm.paymentStatus)
  }
  
  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    params.append('startDate', filterForm.dateRange[0])
    params.append('endDate', filterForm.dateRange[1])
  }
  
  const queryString = params.toString()
  if (queryString) {
    url += '?' + queryString
  }
  
  get(url, {},
    (data) => {
      if (data && data.bookings) {
        bookings.value = data.bookings || []
        total.value = data.total || 0
      } else {
        bookings.value = []
        total.value = 0
      }
      loading.value = false
    },
    (error) => {
      ElMessage.error('加载预约列表失败：' + error)
      loading.value = false
    }
  )
}

// 加载统计信息
const loadStatistics = () => {
  if (!currentUser.value.memberId) return
  
  get(`/api/bookings/statistics/member/${currentUser.value.memberId}`, {},
    (data) => {
      statistics.value = {
        totalBookings: data?.totalBookings || 0,
        pendingBookings: data?.upcomingBookings || 0,
        confirmedBookings: data?.completedBookings || 0,
        totalAmount: data?.totalAmount || 0
      }
    },
    (error) => {
      console.error('加载统计信息失败：', error)
    }
  )
}

// 刷新数据
const refreshData = () => {
  loadBookings()
  loadStatistics()
}

// 筛选预约
const filterBookings = () => {
  currentPage.value = 1
  loadBookings()
}

// 重置筛选
const resetFilter = () => {
  filterForm.status = ''
  filterForm.paymentStatus = ''
  filterForm.dateRange = []
  currentPage.value = 1
  loadBookings()
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadBookings()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadBookings()
}

// 查看详情
const viewDetails = (booking) => {
  selectedBooking.value = booking
  detailDialogVisible.value = true
}

// 取消预约
const cancelBooking = (booking) => {
  selectedBooking.value = booking
  cancelForm.reason = ''
  cancelDialogVisible.value = true
}

// 确认取消
const confirmCancel = () => {
  if (!cancelForm.reason.trim()) {
    ElMessage.warning('请输入取消原因')
    return
  }
  
  canceling.value = true
  
  const params = new URLSearchParams()
  params.append('cancelReason', cancelForm.reason)
  
  const url = `/api/bookings/${selectedBooking.value.bookingId}?${params.toString()}`
  
  // 使用DELETE方法取消预约
  fetch(url, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json'
    }
  })
  .then(response => response.json())
  .then(data => {
    if (data.success) {
      ElMessage.success('预约已取消')
      cancelDialogVisible.value = false
      canceling.value = false
      refreshData()
    } else {
      ElMessage.error('取消失败：' + data.message)
      canceling.value = false
    }
  })
  .catch(error => {
    ElMessage.error('取消失败：' + error)
    canceling.value = false
  })
}

// 支付预约
const payBooking = (booking) => {
  ElMessageBox.confirm(
    `确定要支付 ¥${booking.totalAmount} 吗？`,
    '确认支付',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    const params = new URLSearchParams()
    params.append('paymentStatus', 'paid')
    
    const url = `/api/bookings/${booking.bookingId}/payment?${params.toString()}`
    
    fetch(url, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    .then(response => response.json())
    .then(data => {
      if (data.success) {
        ElMessage.success('支付成功')
        refreshData()
      } else {
        ElMessage.error('支付失败：' + data.message)
      }
    })
    .catch(error => {
      ElMessage.error('支付失败：' + error)
    })
  }).catch(() => {
    // 用户取消支付
  })
}

// 状态翻译
const translateStatus = (status) => {
  switch (status) {
    case 'upcoming': return '即将开始'
    case 'ongoing': return '进行中'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    case '待确认': return '待确认'
    case '已确认': return '已确认'
    case '进行中': return '进行中'
    case '已完成': return '已完成'
    case '已取消': return '已取消'
    default: return status
  }
}

// 翻译支付状态
const translatePaymentStatus = (paymentStatus) => {
  const paymentStatusMap = {
    'unpaid': '未支付',
    'paid': '已支付',
    'refunded': '已退款'
  }
  return paymentStatusMap[paymentStatus] || paymentStatus
}

// 获取状态颜色
const getStatusColor = (status) => {
  switch (status) {
    case 'upcoming':
    case '待确认': return 'warning'
    case 'ongoing':
    case '已确认': return 'success'
    case '进行中': return 'primary'
    case 'completed':
    case '已完成': return 'success'
    case 'cancelled':
    case '已取消': return 'danger'
    default: return 'info'
  }
}

// 获取支付状态颜色
const getPaymentStatusColor = (status) => {
  switch (status) {
    case 'unpaid':
    case '未支付': return 'warning'
    case 'paid':
    case '已支付': return 'success'
    case 'refunded':
    case '已退款': return 'info'
    default: return 'info'
  }
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 组件挂载时加载数据
onMounted(() => {
  getCurrentUser()
})
</script>

<style scoped>
.booking-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.statistics-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.booking-detail {
  padding: 20px;
}

.cancel-booking-info {
  padding: 15px;
  background-color: #fef0f0;
  border-radius: 8px;
  border: 1px solid #fde2e2;
  margin-bottom: 20px;
}

.cancel-booking-info p {
  margin: 5px 0;
  color: #f56c6c;
}
</style>