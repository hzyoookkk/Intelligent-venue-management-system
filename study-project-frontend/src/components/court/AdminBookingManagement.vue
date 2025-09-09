<template>
  <div class="admin-booking-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理（管理员）</span>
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
            <el-statistic title="总收入" :value="statistics.totalAmount" :precision="2">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <money />
                </el-icon>
              </template>
              <template #suffix>
                <span style="font-size: 12px">元</span>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
      </div>
      
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="预约状态">
            <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
              <el-option label="待确认" value="待确认"></el-option>
              <el-option label="已确认" value="已确认"></el-option>
              <el-option label="已完成" value="已完成"></el-option>
              <el-option label="已取消" value="已取消"></el-option>
              <el-option label="进行中" value="进行中"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="支付状态">
            <el-select v-model="filterForm.paymentStatus" placeholder="选择支付状态" clearable>
              <el-option label="未支付" value="未支付"></el-option>
              <el-option label="已支付" value="已支付"></el-option>
              <el-option label="已退款" value="已退款"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="场地类型">
            <el-select v-model="filterForm.courtType" placeholder="选择场地类型" clearable>
              <el-option label="篮球场" value="篮球场"></el-option>
              <el-option label="羽毛球场" value="羽毛球场"></el-option>
              <el-option label="网球场" value="网球场"></el-option>
              <el-option label="乒乓球场" value="乒乓球场"></el-option>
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
          <el-form-item label="会员搜索">
            <el-input v-model="filterForm.memberKeyword" placeholder="输入会员用户名或ID" clearable></el-input>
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
        <el-table-column prop="memberUsername" label="会员" width="120"></el-table-column>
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
        <el-table-column label="操作" width="300">
          <template #default="scope">
            <el-button @click="viewDetails(scope.row)" type="primary" size="small">详情</el-button>
            <el-button 
              v-if="scope.row.status !== '已取消' && scope.row.status !== '已完成'"
              @click="editBooking(scope.row)" 
              type="info" 
              size="small"
            >
              编辑
            </el-button>
            <el-button 
              v-if="scope.row.status === '待确认'"
              @click="updateStatus(scope.row, '已确认')" 
              type="success" 
              size="small"
            >
              确认
            </el-button>
            <el-button 
              v-if="scope.row.status !== '已取消' && scope.row.status !== '已完成'"
              @click="cancelBooking(scope.row)" 
              type="danger" 
              size="small"
            >
              取消
            </el-button>
            <el-button 
              v-if="scope.row.paymentStatus === '未支付' || scope.row.paymentStatus === 'unpaid'"
              @click="updatePaymentStatus(scope.row, '已支付')" 
              type="warning" 
              size="small"
            >
              标记已付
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
          <el-descriptions-item label="会员用户名">{{ selectedBooking.memberUsername }}</el-descriptions-item>
          <el-descriptions-item label="会员编号">{{ selectedBooking.memberId }}</el-descriptions-item>
          <el-descriptions-item label="场地名称">{{ selectedBooking.courtName }}</el-descriptions-item>
          <el-descriptions-item label="场地类型">{{ selectedBooking.courtType }}</el-descriptions-item>
          <el-descriptions-item label="场地编号">{{ selectedBooking.courtId }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDateTime(selectedBooking.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDateTime(selectedBooking.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="预计人数">{{ selectedBooking.estimatedPeople }}</el-descriptions-item>
          <el-descriptions-item label="费用">¥{{ selectedBooking.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="预约状态">
            <el-tag :type="getStatusColor(selectedBooking.status)">{{ translateStatus(selectedBooking.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="getPaymentStatusColor(selectedBooking.paymentStatus)">{{ translatePaymentStatus(selectedBooking.paymentStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="预约时间">{{ formatDateTime(selectedBooking.bookingTime) }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ selectedBooking.remarks || '无' }}</el-descriptions-item>
          <el-descriptions-item v-if="selectedBooking.cancelReason" label="取消原因" :span="2">
            {{ selectedBooking.cancelReason }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 取消预约对话框 -->
    <el-dialog v-model="cancelDialogVisible" title="取消预约" width="400px">
      <div class="cancel-booking-info">
        <p><strong>预约编号：</strong>{{ selectedBooking?.bookingId }}</p>
        <p><strong>会员：</strong>{{ selectedBooking?.memberUsername }}</p>
        <p><strong>场地：</strong>{{ selectedBooking?.courtName }}</p>
        <p><strong>时间：</strong>{{ formatDateTime(selectedBooking?.startTime) }} - {{ formatDateTime(selectedBooking?.endTime) }}</p>
      </div>
      <el-form :model="cancelForm" label-width="80px">
        <el-form-item label="取消原因" required>
          <el-input
            v-model="cancelForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入取消原因"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancelDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmCancel" :loading="canceling">确认取消</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 编辑预约对话框 -->
    <el-dialog v-model="editDialogVisible" title="编辑预约" width="600px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预约编号">
              <el-input v-model="editForm.bookingId" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="会员用户名">
              <el-input v-model="editForm.memberUsername" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="场地名称">
              <el-input v-model="editForm.courtName" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="场地类型">
              <el-input v-model="editForm.courtType" disabled></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="editForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="editForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预计人数" prop="estimatedPeople">
              <el-input-number
                v-model="editForm.estimatedPeople"
                :min="1"
                :max="50"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="费用" prop="totalAmount">
              <el-input-number
                v-model="editForm.totalAmount"
                :min="0"
                :precision="2"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="备注">
          <el-input
            v-model="editForm.remarks"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          ></el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmEdit" :loading="editing">确认修改</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, put } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Calendar, Clock, Check, Money } from '@element-plus/icons-vue'

// 响应式数据
const bookings = ref([])
const allBookings = ref([]) // 存储所有预约数据用于筛选
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const editDialogVisible = ref(false)
const selectedBooking = ref(null)
const canceling = ref(false)
const editing = ref(false)
const editFormRef = ref(null)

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
  courtType: '',
  dateRange: [],
  memberKeyword: ''
})

// 取消表单
const cancelForm = reactive({
  reason: ''
})

// 编辑表单
const editForm = reactive({
  bookingId: '',
  memberUsername: '',
  courtName: '',
  courtType: '',
  startTime: '',
  endTime: '',
  estimatedPeople: 1,
  totalAmount: 0,
  remarks: ''
})

// 编辑表单验证规则
const editRules = {
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  estimatedPeople: [
    { required: true, message: '请输入预计人数', trigger: 'blur' },
    { type: 'number', min: 1, max: 50, message: '人数必须在1-50之间', trigger: 'blur' }
  ],
  totalAmount: [
    { required: true, message: '请输入费用', trigger: 'blur' },
    { type: 'number', min: 0, message: '费用不能为负数', trigger: 'blur' }
  ]
}

// 加载所有预约列表
const loadAllBookings = () => {
  loading.value = true
  
  get('/api/bookings/admin/all', {},
    (data) => {
      allBookings.value = data || []
      applyFilters()
      calculateStatistics()
      loading.value = false
    },
    (error) => {
      ElMessage.error('获取预约列表失败：' + error)
      loading.value = false
    }
  )
}

// 应用筛选条件
const applyFilters = () => {
  let filteredData = [...allBookings.value]
  
  // 状态筛选
  if (filterForm.status) {
    filteredData = filteredData.filter(booking => booking.status === filterForm.status)
  }
  
  // 支付状态筛选
  if (filterForm.paymentStatus) {
    filteredData = filteredData.filter(booking => booking.paymentStatus === filterForm.paymentStatus)
  }
  
  // 场地类型筛选
  if (filterForm.courtType) {
    filteredData = filteredData.filter(booking => booking.courtType === filterForm.courtType)
  }
  
  // 日期范围筛选
  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    const startDate = new Date(filterForm.dateRange[0])
    const endDate = new Date(filterForm.dateRange[1])
    endDate.setHours(23, 59, 59, 999) // 设置为当天结束时间
    
    filteredData = filteredData.filter(booking => {
      const bookingDate = new Date(booking.startTime)
      return bookingDate >= startDate && bookingDate <= endDate
    })
  }
  
  // 会员搜索
  if (filterForm.memberKeyword) {
    const keyword = filterForm.memberKeyword.toLowerCase()
    filteredData = filteredData.filter(booking => 
      (booking.memberUsername && booking.memberUsername.toLowerCase().includes(keyword)) ||
      (booking.memberId && booking.memberId.toString().includes(keyword))
    )
  }
  
  total.value = filteredData.length
  
  // 分页
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  bookings.value = filteredData.slice(start, end)
}

// 计算统计信息
const calculateStatistics = () => {
  const stats = {
    totalBookings: allBookings.value.length,
    pendingBookings: 0,
    confirmedBookings: 0,
    totalAmount: 0
  }
  
  allBookings.value.forEach(booking => {
    if (booking.status === '待确认') {
      stats.pendingBookings++
    } else if (booking.status === '已确认' || booking.status === '已完成') {
      stats.confirmedBookings++
    }
    
    if (booking.paymentStatus === '已支付' && booking.totalAmount) {
      stats.totalAmount += parseFloat(booking.totalAmount) || 0
    }
  })
  
  statistics.value = stats
}

// 筛选预约
const filterBookings = () => {
  currentPage.value = 1
  applyFilters()
}

// 重置筛选
const resetFilter = () => {
  filterForm.status = ''
  filterForm.paymentStatus = ''
  filterForm.courtType = ''
  filterForm.dateRange = []
  filterForm.memberKeyword = ''
  currentPage.value = 1
  applyFilters()
}

// 刷新数据
const refreshData = () => {
  loadAllBookings()
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  applyFilters()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  applyFilters()
}

// 查看详情
const viewDetails = (booking) => {
  selectedBooking.value = booking
  detailDialogVisible.value = true
}

// 更新预约状态
const updateStatus = (booking, newStatus) => {
  ElMessageBox.confirm(
    `确定要将预约状态更改为"${newStatus}"吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 发送更新请求
    fetch(`/api/bookings/${booking.bookingId}/status?status=${encodeURIComponent(newStatus)}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    .then(response => response.json())
    .then(data => {
      if (data.success) {
        ElMessage.success('状态更新成功')
        refreshData()
      } else {
        ElMessage.error('状态更新失败：' + data.message)
      }
    })
    .catch(error => {
      ElMessage.error('状态更新失败：' + error)
    })
  })
}

// 更新支付状态
const updatePaymentStatus = (booking, newPaymentStatus) => {
  ElMessageBox.confirm(
    `确定要将支付状态更改为"${newPaymentStatus}"吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 发送更新请求
    fetch(`/api/bookings/${booking.bookingId}/payment?paymentStatus=${encodeURIComponent(newPaymentStatus)}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    .then(response => response.json())
    .then(data => {
      if (data.success) {
        ElMessage.success('支付状态更新成功')
        refreshData()
      } else {
        ElMessage.error('支付状态更新失败：' + data.message)
      }
    })
    .catch(error => {
      ElMessage.error('支付状态更新失败：' + error)
    })
  })
}

// 取消预约
const cancelBooking = (booking) => {
  selectedBooking.value = booking
  cancelForm.reason = ''
  cancelDialogVisible.value = true
}

// 编辑预约
const editBooking = (booking) => {
  selectedBooking.value = booking
  
  // 填充编辑表单
  editForm.bookingId = booking.bookingId
  editForm.memberUsername = booking.memberUsername
  editForm.courtName = booking.courtName
  editForm.courtType = booking.courtType
  editForm.startTime = booking.startTime
  editForm.endTime = booking.endTime
  editForm.estimatedPeople = booking.estimatedPeople
  editForm.totalAmount = booking.totalAmount
  editForm.remarks = booking.remarks || ''
  
  editDialogVisible.value = true
}

// 确认编辑
const confirmEdit = () => {
  editFormRef.value.validate((valid) => {
    if (valid) {
      // 验证时间逻辑
      const startTime = new Date(editForm.startTime)
      const endTime = new Date(editForm.endTime)
      
      if (startTime >= endTime) {
        ElMessage.error('结束时间必须晚于开始时间')
        return
      }
      
      if (startTime < new Date()) {
        ElMessage.error('开始时间不能早于当前时间')
        return
      }
      
      editing.value = true
      
      // 构建更新数据
      const updateData = {
        bookingId: editForm.bookingId,
        memberId: selectedBooking.value.memberId,
        courtId: selectedBooking.value.courtId,
        startTime: editForm.startTime,
        endTime: editForm.endTime,
        estimatedPeople: editForm.estimatedPeople,
        totalAmount: editForm.totalAmount,
        remarks: editForm.remarks,
        status: selectedBooking.value.status,
        paymentStatus: selectedBooking.value.paymentStatus
      }
      
      // 发送更新请求
      put(`/api/bookings/${editForm.bookingId}`, updateData,
        (data) => {
          ElMessage.success('预约更新成功')
          editDialogVisible.value = false
          editing.value = false
          refreshData()
        },
        (error) => {
          ElMessage.error('预约更新失败：' + error)
          editing.value = false
        }
      )
    }
  })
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

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 翻译状态
const translateStatus = (status) => {
  const statusMap = {
    'upcoming': '即将开始',
    'ongoing': '进行中',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return statusMap[status] || status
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
    case '待确认':
    case 'upcoming': return 'warning'
    case '已确认':
    case 'ongoing': return 'primary'
    case '已完成':
    case 'completed': return 'info'
    case '已取消':
    case 'cancelled': return 'danger'
    case '进行中': return 'primary'
    default: return 'info'
  }
}

// 获取支付状态颜色
const getPaymentStatusColor = (paymentStatus) => {
  switch (paymentStatus) {
    case 'unpaid':
    case '未支付': return 'warning'
    case 'paid':
    case '已支付': return 'success'
    case 'refunded':
    case '已退款': return 'info'
    default: return 'info'
  }
}

onMounted(() => {
  loadAllBookings()
})
</script>

<style scoped>
.admin-booking-management {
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