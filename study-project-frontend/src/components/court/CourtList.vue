<template>
  <div class="court-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>场地列表</span>
          <el-button type="primary" @click="refreshData">
            <el-icon><refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>
      
      <!-- 筛选区域 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="场地类型">
            <el-select v-model="filterForm.courtType" placeholder="选择场地类型" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="羽毛球场" value="羽毛球场"></el-option>
              <el-option label="篮球场" value="篮球场"></el-option>
              <el-option label="网球场" value="网球场"></el-option>
              <el-option label="乒乓球场" value="乒乓球场"></el-option>
              <el-option label="足球场" value="足球场"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="场地状态">
            <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="可用" value="可用"></el-option>
              <el-option label="维护中" value="维护中"></el-option>
              <el-option label="停用" value="停用"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="filterCourts">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 场地卡片列表 -->
      <div class="court-grid">
        <el-card 
          v-for="court in courts" 
          :key="court.courtId" 
          class="court-card"
          shadow="hover"
        >
          <div class="court-info">
            <div class="court-header">
              <h3>{{ court.courtName }}</h3>
              <el-tag :type="getStatusColor(court.status)">{{ getStatusText(court.status) }}</el-tag>
            </div>
            
            <div class="court-details">
              <p><strong>类型：</strong>{{ court.courtType }}</p>
              <p><strong>容量：</strong>{{ court.capacity }}人</p>
              <p><strong>费用：</strong>¥{{ court.hourlyRate }}/小时</p>
              <p><strong>设施：</strong>{{ court.facilities || '无' }}</p>
              <p class="description">{{ court.description || '暂无描述' }}</p>
            </div>
            
            <div class="court-actions">
              <el-button 
                type="primary" 
                @click="bookCourt(court)"
                :disabled="!isCourtBookable(court)"
              >
                预约场地
              </el-button>
              <el-button type="info" @click="viewDetails(court)">查看详情</el-button>
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 预约对话框 -->
    <el-dialog v-model="bookingDialogVisible" title="预约场地" width="50%">
      <el-form :model="bookingForm" :rules="bookingRules" ref="bookingFormRef" label-width="100px">
        <el-form-item label="场地信息">
          <div class="selected-court-info">
            <p><strong>{{ selectedCourt?.courtName }}</strong> - {{ selectedCourt?.courtType }}</p>
            <p>费用：¥{{ selectedCourt?.hourlyRate }}/小时</p>
          </div>
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="bookingForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            :disabled-date="disabledDate"
            :disabled-hours="disabledHours"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="bookingForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            :disabled-date="disabledDate"
            :disabled-hours="disabledHours"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="预计人数" prop="estimatedPeople">
          <el-input-number 
            v-model="bookingForm.estimatedPeople" 
            :min="1" 
            :max="selectedCourt?.capacity"
            placeholder="请输入预计人数"
          />
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input 
            v-model="bookingForm.remarks" 
            type="textarea" 
            placeholder="请输入备注信息"
            :rows="3"
          />
        </el-form-item>
        
        <!-- 会员信息显示 -->
        <el-form-item label="会员信息">
          <div class="member-info">
            <el-tag :type="getMemberLevelColor(currentUser.level)">{{ currentUser.level || '普通会员' }}</el-tag>
            <span class="member-benefits">{{ getMemberBenefits() }}</span>
          </div>
        </el-form-item>
        
        <!-- 套餐选择 -->
        <el-form-item label="使用套餐">
          <el-select v-model="bookingForm.packageId" placeholder="选择套餐（可选）" clearable @change="onPackageChange">
            <el-option label="不使用套餐" value=""></el-option>
            <el-option 
              v-for="pkg in availablePackages" 
              :key="pkg.packageId" 
              :label="`${pkg.name} - ¥${pkg.price} (${pkg.duration}小时)`" 
              :value="pkg.packageId"
            ></el-option>
          </el-select>
          <div v-if="selectedPackage" class="package-info">
            <p>套餐剩余时长：{{ selectedPackage.remainingHours }}小时</p>
            <p v-if="packageDiscount">会员折扣：{{ packageDiscount.discountInfo }}</p>
          </div>
        </el-form-item>
        
        <el-form-item label="费用明细">
          <div class="cost-breakdown">
            <div class="cost-item">
              <span>基础费用：</span>
              <span>¥{{ getBaseCost() }}</span>
            </div>
            <div v-if="memberDiscount > 0" class="cost-item discount">
              <span>会员折扣（{{ getMemberDiscountRate() }}折）：</span>
              <span>-¥{{ memberDiscount.toFixed(2) }}</span>
            </div>
            <div v-if="bookingForm.packageId" class="cost-item package">
              <span>套餐抵扣：</span>
              <span>-¥{{ packageDeduction.toFixed(2) }}</span>
            </div>
            <div class="cost-item total">
              <span><strong>实付金额：</strong></span>
              <span class="cost-amount"><strong>¥{{ getFinalCost() }}</strong></span>
            </div>
            <div class="cost-detail">{{ getDuration() }}小时 × ¥{{ selectedCourt?.hourlyRate }}/小时</div>
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="bookingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmBooking" :loading="booking">确认预约</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 场地详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="场地详情" width="60%">
      <div v-if="selectedCourt" class="court-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="场地编号">{{ selectedCourt.courtId }}</el-descriptions-item>
          <el-descriptions-item label="场地名称">{{ selectedCourt.courtName }}</el-descriptions-item>
          <el-descriptions-item label="场地类型">{{ selectedCourt.courtType }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusColor(selectedCourt.status)">{{ getStatusText(selectedCourt.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="容量">{{ selectedCourt.capacity }}人</el-descriptions-item>
          <el-descriptions-item label="每小时费用">¥{{ selectedCourt.hourlyRate }}</el-descriptions-item>
          <el-descriptions-item label="设施" :span="2">{{ selectedCourt.facilities || '无' }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ selectedCourt.description || '暂无描述' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(selectedCourt.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ formatDateTime(selectedCourt.updateTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '@/net'
import { Refresh } from '@element-plus/icons-vue'

// 响应式数据
const courts = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const bookingDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const selectedCourt = ref(null)
const booking = ref(false)
const currentUser = ref({})

// 筛选表单
const filterForm = reactive({
  courtType: '',
  status: ''
})

// 预约表单
const bookingForm = reactive({
  startTime: '',
  endTime: '',
  estimatedPeople: 1,
  remarks: '',
  packageId: null
})

// 套餐相关数据
const availablePackages = ref([])
const selectedPackage = ref(null)
const packageDiscount = ref(null)
const memberDiscount = ref(0)
const packageDeduction = ref(0)

// 表单验证规则
const bookingRules = {
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  estimatedPeople: [{ required: true, message: '请输入预计人数', trigger: 'blur' }]
}

const bookingFormRef = ref()

// 获取当前用户信息
const getCurrentUser = () => {
  get('/api/auth/user-info', {},
    (data) => {
      currentUser.value = data
    },
    (error) => {
      ElMessage.error('获取用户信息失败：' + error)
    }
  )
}

// 加载场地列表
const loadCourts = () => {
  loading.value = true
  
  let url = '/api/courts'
  const params = new URLSearchParams()
  
  if (filterForm.courtType) {
    params.append('courtType', filterForm.courtType)
  }
  
  if (filterForm.status) {
    params.append('status', filterForm.status)
  }
  
  const queryString = params.toString()
  if (queryString) {
    url += '?' + queryString
  }
  
  get(url, {},
    (data) => {
      courts.value = data || []
      total.value = courts.value.length
      loading.value = false
    },
    (error) => {
      ElMessage.error('加载场地列表失败：' + error)
      loading.value = false
    }
  )
}

// 刷新数据
const refreshData = () => {
  loadCourts()
}

// 筛选场地
const filterCourts = () => {
  currentPage.value = 1
  loadCourts()
}

// 重置筛选
const resetFilter = () => {
  filterForm.courtType = ''
  filterForm.status = ''
  currentPage.value = 1
  loadCourts()
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadCourts()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadCourts()
}

// 预约场地
const bookCourt = (court) => {
  selectedCourt.value = court
  resetBookingForm()
  loadAvailablePackages()
  bookingDialogVisible.value = true
}

// 加载可用套餐
const loadAvailablePackages = () => {
  if (!currentUser.value.memberId) return
  
  get(`/api/packages/member/${currentUser.value.memberId}/available`, {},
    (data) => {
      availablePackages.value = data || []
    },
    (error) => {
      console.error('加载套餐失败：', error)
      availablePackages.value = []
    }
  )
}

// 套餐选择变化
const onPackageChange = (packageId) => {
  if (packageId && packageId !== '') {
    selectedPackage.value = availablePackages.value.find(pkg => pkg.packageId === packageId)
    // 获取套餐折扣信息
    if (currentUser.value.memberId) {
      get(`/api/packages/${packageId}/calculate-price/${currentUser.value.memberId}`, {},
        (data) => {
          packageDiscount.value = data
        },
        (message) => {
          console.error('获取套餐折扣失败：', message)
        },
        (error) => {
          console.error('获取套餐折扣网络错误：', error)
        }
      )
    }
  } else {
    selectedPackage.value = null
    packageDiscount.value = null
  }
}

// 获取会员等级颜色
const getMemberLevelColor = (level) => {
  const colors = {
    '普通会员': '',
    '银卡会员': 'info',
    '金卡会员': 'warning',
    '钻石会员': 'success',
    '至尊会员': 'danger'
  }
  return colors[level] || ''
}

// 获取会员权益描述
const getMemberBenefits = () => {
  const level = currentUser.value.level
  const benefits = {
    '普通会员': '无特殊权益',
    '银卡会员': '9.5折优惠，提前7天预约，每月2次免费',
    '金卡会员': '9折优惠，提前14天预约，每月5次免费',
    '钻石会员': '8.5折优惠，提前30天预约，每月10次免费',
    '至尊会员': '8折优惠，提前60天预约，每月20次免费'
  }
  return benefits[level] || '无特殊权益'
}

// 查看详情
const viewDetails = (court) => {
  selectedCourt.value = court
  detailDialogVisible.value = true
}

// 重置预约表单
const resetBookingForm = () => {
  bookingForm.startTime = ''
  bookingForm.endTime = ''
  bookingForm.estimatedPeople = 1
  bookingForm.remarks = ''
  bookingForm.packageId = ''
  selectedPackage.value = null
  packageDiscount.value = null
  memberDiscount.value = 0
  packageDeduction.value = 0
}

// 确认预约
const confirmBooking = () => {
  bookingFormRef.value.validate((valid) => {
    if (valid) {
      if (!bookingForm.startTime || !bookingForm.endTime) {
        ElMessage.warning('请选择预约时间')
        return
      }
      
      if (new Date(bookingForm.startTime) >= new Date(bookingForm.endTime)) {
        ElMessage.warning('结束时间必须晚于开始时间')
        return
      }
      
      booking.value = true
      
      const bookingData = {
        courtId: selectedCourt.value.courtId,
        memberId: currentUser.value.memberId,
        startTime: bookingForm.startTime,
        endTime: bookingForm.endTime,
        estimatedPeople: bookingForm.estimatedPeople,
        remarks: bookingForm.remarks,
        packageId: bookingForm.packageId && bookingForm.packageId !== '' ? bookingForm.packageId : null,
        finalAmount: parseFloat(getFinalCost()),
        memberDiscount: memberDiscount.value,
        packageDeduction: packageDeduction.value
      }
      
      post('/api/bookings', bookingData,
        (data) => {
          ElMessage.success('预约成功')
          bookingDialogVisible.value = false
          booking.value = false
          loadCourts()
        },
        (error) => {
          ElMessage.error('预约失败：' + error)
          booking.value = false
        }
      )
    }
  })
}

// 获取基础费用
const getBaseCost = () => {
  if (!bookingForm.startTime || !bookingForm.endTime || !selectedCourt.value) {
    return 0
  }
  
  const start = new Date(bookingForm.startTime)
  const end = new Date(bookingForm.endTime)
  const hours = Math.ceil((end - start) / (1000 * 60 * 60))
  
  return (hours * selectedCourt.value.hourlyRate).toFixed(2)
}

// 获取会员折扣率
const getMemberDiscountRate = () => {
  const level = currentUser.value.level
  const discountRates = {
    '银卡会员': 9.5,
    '金卡会员': 9.0,
    '钻石会员': 8.5,
    '至尊会员': 8.0
  }
  return discountRates[level] || 10
}

// 计算会员折扣金额
const calculateMemberDiscount = () => {
  const baseCost = parseFloat(getBaseCost())
  const discountRate = getMemberDiscountRate()
  if (discountRate < 10) {
    const discount = baseCost * (1 - discountRate / 10)
    memberDiscount.value = discount
    return discount
  }
  memberDiscount.value = 0
  return 0
}

// 计算套餐抵扣
const calculatePackageDeduction = () => {
  if (!bookingForm.packageId || bookingForm.packageId === '' || !selectedPackage.value) {
    packageDeduction.value = 0
    return 0
  }
  
  const hours = getDuration()
  const hourlyRate = selectedCourt.value.hourlyRate
  const maxDeduction = Math.min(hours, selectedPackage.value.remainingHours) * hourlyRate
  packageDeduction.value = maxDeduction
  return maxDeduction
}

// 获取最终费用
const getFinalCost = () => {
  const baseCost = parseFloat(getBaseCost())
  const memberDiscountAmount = calculateMemberDiscount()
  const packageDeductionAmount = calculatePackageDeduction()
  
  const finalCost = Math.max(0, baseCost - memberDiscountAmount - packageDeductionAmount)
  return finalCost.toFixed(2)
}

// 兼容原有的calculateCost方法
const calculateCost = () => {
  return getFinalCost()
}

// 计算时长
const getDuration = () => {
  if (!bookingForm.startTime || !bookingForm.endTime) {
    return 0
  }
  
  const start = new Date(bookingForm.startTime)
  const end = new Date(bookingForm.endTime)
  const hours = Math.ceil((end - start) / (1000 * 60 * 60))
  
  return hours
}

// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 // 禁用昨天之前的日期
}

// 禁用过去的小时
const disabledHours = () => {
  const hours = []
  const now = new Date()
  const currentHour = now.getHours()
  
  // 如果是今天，禁用当前小时之前的时间
  for (let i = 0; i < currentHour; i++) {
    hours.push(i)
  }
  
  return hours
}

// 状态映射：将英文状态转换为中文显示
const getStatusText = (status) => {
  const statusMap = {
    'available': '可用',
    'AVAILABLE': '可用',
    'booked': '已预约',
    'BOOKED': '已预约',
    'underMaintenance': '维护中',
    'UNDER_MAINTENANCE': '维护中',
    'disabled': '停用',
    'DISABLED': '停用'
  }
  return statusMap[status] || status
}

// 获取状态颜色
const getStatusColor = (status) => {
  const displayStatus = getStatusText(status)
  switch (displayStatus) {
    case '可用': return 'success'
    case '维护中': return 'warning'
    case '停用': return 'danger'
    case '已预约': return 'info'
    default: return 'info'
  }
}

// 检查场地是否可预约
const isCourtBookable = (court) => {
  const displayStatus = getStatusText(court.status)
  return displayStatus === '可用'
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 组件挂载时加载数据
onMounted(() => {
  getCurrentUser()
  loadCourts()
})
</script>

<style scoped>
.court-list {
  padding: 24px;
  background: transparent;
}

.court-list :deep(.el-card) {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.court-list :deep(.el-card:hover) {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.card-header .el-button {
  border-radius: 12px;
  font-weight: 500;
}

.filter-section {
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.filter-section :deep(.el-form-item__label) {
  font-weight: 500;
  color: #475569;
}

.filter-section :deep(.el-input__wrapper),
.filter-section :deep(.el-select .el-input__wrapper) {
  border-radius: 10px;
  border: 1px solid #d1d5db;
  transition: all 0.3s ease;
}

.filter-section :deep(.el-input__wrapper:hover),
.filter-section :deep(.el-select .el-input__wrapper:hover) {
  border-color: #4facfe;
}

.filter-section :deep(.el-button) {
  border-radius: 10px;
  font-weight: 500;
}

.court-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.court-card {
  min-height: 380px;
  border-radius: 16px;
  overflow: visible;
  transition: all 0.3s ease;
  border: none;
  background: white;
}

.court-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
}

.court-info {
  min-height: 100%;
  display: flex;
  flex-direction: column;
  padding: 24px;
  justify-content: space-between;
}

.court-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.court-header h3 {
  margin: 0;
  color: #1e293b;
  font-size: 20px;
  font-weight: 700;
}

.court-header :deep(.el-tag) {
  border-radius: 20px;
  font-weight: 500;
  padding: 6px 12px;
  border: none;
}

.court-details {
  flex: 0 1 auto;
  margin-bottom: 20px;
}

.court-details p {
  margin: 12px 0;
  color: #64748b;
  font-size: 14px;
  line-height: 1.5;
  display: flex;
  align-items: center;
}

.court-details p strong {
  color: #374151;
  font-weight: 600;
  min-width: 60px;
  margin-right: 8px;
}

.description {
  color: #94a3b8;
  font-style: italic;
  background: #f8fafc;
  padding: 12px;
  border-radius: 8px;
  border-left: 3px solid #4facfe;
  margin-top: 16px;
}

.court-actions {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
  margin-top: auto;
}

.court-actions .el-button {
  flex: 1;
  border-radius: 12px;
  font-weight: 600;
  padding: 12px 16px;
  transition: all 0.3s ease;
}

.court-actions .el-button--primary {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.court-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.court-actions .el-button--info {
  background: linear-gradient(135deg, #64748b 0%, #475569 100%);
  border: none;
  color: white;
}

.court-actions .el-button--info:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(100, 116, 139, 0.3);
}

.court-actions .el-button:disabled {
  background: #f1f5f9;
  color: #94a3b8;
  transform: none;
  box-shadow: none;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.pagination :deep(.el-pagination) {
  background: white;
  padding: 16px 24px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.pagination :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  transition: all 0.3s ease;
}

.pagination :deep(.el-pager li:hover),
.pagination :deep(.el-pager li.is-active) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

.selected-court-info {
  padding: 15px;
  background-color: #f0f9ff;
  border-radius: 8px;
  border: 1px solid #e1f5fe;
}

.selected-court-info p {
  margin: 5px 0;
  color: #0277bd;
}

/* 会员信息样式 */
.member-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.member-benefits {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
}

/* 套餐信息样式 */
.package-info {
  margin-top: 10px;
  padding: 10px;
  background: #f0f9ff;
  border-radius: 6px;
  font-size: 12px;
}

.package-info p {
  margin: 4px 0;
  color: #666;
}

/* 费用明细样式 */
.cost-breakdown {
  background: #fafafa;
  border-radius: 6px;
  padding: 12px;
}

.cost-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.cost-item.discount {
  color: #52c41a;
}

.cost-item.package {
  color: #1890ff;
}

.cost-item.total {
  border-top: 1px solid #d9d9d9;
  padding-top: 8px;
  margin-top: 8px;
  font-size: 16px;
}

.cost-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.cost-amount {
  font-size: 18px;
  font-weight: bold;
  color: #e6a23c;
}

.cost-detail {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
  text-align: center;
}

.court-detail {
  padding: 20px;
}
</style>