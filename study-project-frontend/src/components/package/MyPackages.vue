<template>
  <div class="my-packages">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的套餐</span>
          <el-button @click="refreshData" type="primary" size="small">刷新</el-button>
        </div>
      </template>
      
      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总购买套餐" :value="statistics.totalPurchased" suffix="个">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <ShoppingBag />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="有效套餐" :value="statistics.activePurchased" suffix="个">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Check />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="剩余时长" :value="statistics.remainingHours" suffix="小时">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Clock />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="总消费" :value="statistics.totalSpent" prefix="¥">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Coin />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
      </div>
      
      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 有效套餐 -->
        <el-tab-pane label="有效套餐" name="active">
          <div class="package-grid" v-loading="loading">
            <div v-for="record in activePackages" :key="record.purchaseRecordId" class="package-card">
              <el-card class="package-item" shadow="hover">
                <div class="package-header">
                  <h4>{{ record.packageName }}</h4>
                  <el-tag type="success">有效</el-tag>
                </div>
                <div class="package-content">
                  <div class="package-info">
                    <p><strong>购买时间：</strong>{{ formatDate(record.purchaseTime) }}</p>
                    <p><strong>到期时间：</strong>{{ formatDate(record.expiryTime) }}</p>
                    <p><strong>总时长：</strong>{{ record.totalDuration }}小时</p>
                    <p><strong>剩余时长：</strong>{{ record.remainingDuration }}小时</p>
                    <p><strong>使用进度：</strong></p>
                    <el-progress 
                      :percentage="getUsagePercentage(record)" 
                      :color="getProgressColor(record)"
                      :show-text="true"
                    ></el-progress>
                  </div>
                </div>
                <div class="package-actions">
                  <el-button @click="viewUsageRecords(record)" type="primary" size="small">使用记录</el-button>
                  <el-button @click="usePackage(record)" type="success" size="small" :disabled="record.remainingDuration <= 0">使用套餐</el-button>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>
        
        <!-- 全部套餐 -->
        <el-tab-pane label="全部套餐" name="all">
          <div class="filter-section">
            <el-form :model="filterForm" inline>
              <el-form-item label="状态">
                <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
                  <el-option label="全部" value=""></el-option>
                  <el-option label="有效" value="有效"></el-option>
                  <el-option label="已过期" value="已过期"></el-option>
                  <el-option label="已用完" value="已用完"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button @click="filterPackages" type="primary">筛选</el-button>
                <el-button @click="resetFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <el-table :data="allPackages" v-loading="loading" stripe>
            <el-table-column prop="packageName" label="套餐名称" width="150"></el-table-column>
            <el-table-column prop="purchaseTime" label="购买时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.purchaseTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="expiryTime" label="到期时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.expiryTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalDuration" label="总时长" width="100">
              <template #default="scope">
                {{ scope.row.totalDuration }}小时
              </template>
            </el-table-column>
            <el-table-column prop="remainingDuration" label="剩余时长" width="100">
              <template #default="scope">
                {{ scope.row.remainingDuration }}小时
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusColor(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="支付方式" width="120"></el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button @click="viewUsageRecords(scope.row)" type="primary" size="small">使用记录</el-button>
                <el-button 
                  v-if="scope.row.status === '有效'"
                  @click="usePackage(scope.row)" 
                  type="success" 
                  size="small"
                  :disabled="scope.row.remainingDuration <= 0"
                >
                  使用套餐
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <!-- 分页 -->
          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 使用套餐对话框 -->
    <el-dialog v-model="useDialogVisible" title="使用套餐" width="50%">
      <div v-if="selectedPackage">
        <div class="use-package-info">
          <h4>套餐信息</h4>
          <p><strong>套餐名称：</strong>{{ selectedPackage.packageName }}</p>
          <p><strong>剩余时长：</strong>{{ selectedPackage.remainingDuration }}小时</p>
        </div>
        
        <el-form :model="useForm" :rules="useRules" ref="useFormRef" label-width="100px">
          <el-form-item label="使用时长" prop="usedTime">
            <el-input-number 
              v-model="useForm.usedTime" 
              :min="1" 
              :max="selectedPackage.remainingDuration"
              placeholder="请输入使用时长"
            ></el-input-number>
            <span style="margin-left: 10px;">小时</span>
          </el-form-item>
          <el-form-item label="场地名称" prop="courtName">
            <el-input v-model="useForm.courtName" placeholder="请输入场地名称"></el-input>
          </el-form-item>
          <el-form-item label="场地类型" prop="courtType">
            <el-select v-model="useForm.courtType" placeholder="请选择场地类型">
              <el-option label="羽毛球场" value="羽毛球场"></el-option>
              <el-option label="篮球场" value="篮球场"></el-option>
              <el-option label="网球场" value="网球场"></el-option>
              <el-option label="乒乓球场" value="乒乓球场"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间" prop="startTime">
            <el-date-picker
              v-model="useForm.startTime"
              type="datetime"
              placeholder="选择开始时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
            ></el-date-picker>
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime">
            <el-date-picker
              v-model="useForm.endTime"
              type="datetime"
              placeholder="选择结束时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
            ></el-date-picker>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="useForm.remarks" type="textarea" placeholder="请输入备注信息"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="useDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmUsePackage" :loading="using">确认使用</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 使用记录对话框 -->
    <el-dialog v-model="recordDialogVisible" title="使用记录" width="70%">
      <el-table :data="usageRecords" v-loading="recordLoading">
        <el-table-column prop="usageTime" label="使用时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.usageTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="usedTime" label="使用时长" width="100">
          <template #default="scope">
            {{ scope.row.usedTime }}小时
          </template>
        </el-table-column>
        <el-table-column prop="courtName" label="场地名称" width="120"></el-table-column>
        <el-table-column prop="courtType" label="场地类型" width="120"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getUsageStatusColor(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" min-width="150"></el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post } from '@/net'
import { ElMessage } from 'element-plus'
import { ShoppingBag, Check, Clock, Coin } from '@element-plus/icons-vue'

const loading = ref(false)
const recordLoading = ref(false)
const using = ref(false)
const activeTab = ref('active')
const activePackages = ref([])
const allPackages = ref([])
const usageRecords = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const useDialogVisible = ref(false)
const recordDialogVisible = ref(false)
const selectedPackage = ref(null)

const statistics = reactive({
  totalPurchased: 0,
  activePurchased: 0,
  remainingHours: 0,
  totalSpent: 0
})

const filterForm = reactive({
  status: ''
})

const useForm = reactive({
  usedTime: 1,
  courtName: '',
  courtType: '',
  startTime: '',
  endTime: '',
  remarks: ''
})

const useRules = {
  usedTime: [
    { required: true, message: '请输入使用时长', trigger: 'blur' }
  ],
  courtName: [
    { required: true, message: '请输入场地名称', trigger: 'blur' }
  ],
  courtType: [
    { required: true, message: '请选择场地类型', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ]
}

// 加载数据
const loadData = () => {
  loadStatistics()
  if (activeTab.value === 'active') {
    loadActivePackages()
  } else {
    loadAllPackages()
  }
}

// 加载统计信息
const loadStatistics = () => {
  get('/api/auth/user-info', {},
    (userInfo) => {
      get(`/api/package-purchases/statistics/member-usage/${userInfo.memberId}`, {},
        (data) => {
          Object.assign(statistics, {
            totalPurchased: data.totalPackagesPurchased || 0,
            activePurchased: data.activePackages || 0,
            remainingHours: data.totalAvailableHours || 0,
            totalSpent: data.totalSpent || 0
          })
        },
        (error) => {
          console.error('加载统计信息失败：', error)
        }
      )
    }
  )
}

// 加载有效套餐
const loadActivePackages = () => {
  loading.value = true
  
  get('/api/auth/user-info', {},
    (userInfo) => {
      get(`/api/package-purchases/member/${userInfo.memberId}/valid`, {},
        (data) => {
          activePackages.value = data || []
          loading.value = false
        },
        (error) => {
          ElMessage.error('加载有效套餐失败：' + error)
          loading.value = false
        }
      )
    }
  )
}

// 加载全部套餐
const loadAllPackages = () => {
  loading.value = true
  
  get('/api/auth/user-info', {},
    (userInfo) => {
      let url = `/api/package-purchases/member/${userInfo.memberId}`
      
      get(url, {},
        (data) => {
          let packages = data || []
          
          // 根据状态筛选
          if (filterForm.status) {
            packages = packages.filter(pkg => pkg.status === filterForm.status)
          }
          
          allPackages.value = packages
          total.value = packages.length
          loading.value = false
        },
        (error) => {
          ElMessage.error('加载套餐列表失败：' + error)
          loading.value = false
        }
      )
    }
  )
}

// 刷新数据
const refreshData = () => {
  loadData()
}

// 标签页切换
const handleTabChange = (tab) => {
  activeTab.value = tab
  loadData()
}

// 筛选套餐
const filterPackages = () => {
  currentPage.value = 1
  loadAllPackages()
}

// 重置筛选
const resetFilter = () => {
  filterForm.status = ''
  currentPage.value = 1
  loadAllPackages()
}

// 使用套餐
const usePackage = (pkg) => {
  selectedPackage.value = pkg
  resetUseForm()
  useDialogVisible.value = true
}

// 确认使用套餐
const confirmUsePackage = () => {
  if (!useForm.usedTime || !useForm.courtName || !useForm.courtType || !useForm.startTime || !useForm.endTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  using.value = true
  
  const useData = {
    purchaseRecordId: selectedPackage.value.purchaseRecordId,
    bookingId: null, // 这里可以关联预约ID
    usedTime: useForm.usedTime,
    startTime: useForm.startTime,
    endTime: useForm.endTime,
    courtName: useForm.courtName,
    courtType: useForm.courtType,
    remarks: useForm.remarks
  }
  
  post('/api/package-usage/use-for-booking', useData,
    (data) => {
      ElMessage.success('套餐使用成功')
      useDialogVisible.value = false
      using.value = false
      loadData()
    },
    (error) => {
      ElMessage.error('使用失败：' + error)
      using.value = false
    }
  )
}

// 查看使用记录
const viewUsageRecords = (pkg) => {
  recordLoading.value = true
  recordDialogVisible.value = true
  
  get(`/api/package-usage/purchase/${pkg.purchaseRecordId}`, {},
    (data) => {
      usageRecords.value = data || []
      recordLoading.value = false
    },
    (error) => {
      ElMessage.error('加载使用记录失败：' + error)
      recordLoading.value = false
    }
  )
}

// 重置使用表单
const resetUseForm = () => {
  useForm.usedTime = 1
  useForm.courtName = ''
  useForm.courtType = ''
  useForm.startTime = ''
  useForm.endTime = ''
  useForm.remarks = ''
}

// 获取使用进度百分比
const getUsagePercentage = (record) => {
  if (!record || record.totalDuration == null || record.remainingDuration == null) return 0
  if (record.totalDuration === 0) return 0
  const percentage = Math.round(((record.totalDuration - record.remainingDuration) / record.totalDuration) * 100)
  return Math.max(0, Math.min(100, percentage)) // 确保百分比在 0-100 之间
}

// 获取进度条颜色
const getProgressColor = (record) => {
  const percentage = getUsagePercentage(record)
  if (percentage < 30) return '#67c23a'
  if (percentage < 70) return '#e6a23c'
  return '#f56c6c'
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    '有效': 'success',
    '已过期': 'warning',
    '已用完': 'danger'
  }
  return colorMap[status] || 'info'
}

// 获取使用状态颜色
const getUsageStatusColor = (status) => {
  const colorMap = {
    '进行中': 'primary',
    '已完成': 'success',
    '已取消': 'danger'
  }
  return colorMap[status] || 'info'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 格式化日期时间
const formatDateTime = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadAllPackages()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadAllPackages()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.my-packages {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.statistics-section {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.package-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.package-item {
  height: 100%;
}

.package-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.package-header h4 {
  margin: 0;
  color: #333;
}

.package-info p {
  margin-bottom: 8px;
  line-height: 1.5;
}

.package-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.dialog-footer {
  text-align: right;
}

.use-package-info {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.use-package-info h4 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
}
</style>