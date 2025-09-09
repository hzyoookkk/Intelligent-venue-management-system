<template>
  <div class="package-usage-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>套餐使用记录管理</span>
          <el-button @click="refreshData" type="primary" size="small">刷新</el-button>
        </div>
      </template>
      
      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总使用记录" :value="statistics.totalUsageRecords" suffix="条">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Document />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="进行中" :value="statistics.ongoingRecords" suffix="条">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Loading />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="已完成" :value="statistics.completedRecords" suffix="条">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Check />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="总使用时长" :value="statistics.totalUsedHours" suffix="小时">
              <template #prefix>
                <el-icon style="vertical-align: -0.125em">
                  <Clock />
                </el-icon>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
      </div>
      
      <!-- 筛选区域 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="会员ID">
            <el-input v-model="filterForm.memberId" placeholder="请输入会员ID" clearable></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="进行中" value="进行中"></el-option>
              <el-option label="已完成" value="已完成"></el-option>
              <el-option label="已取消" value="已取消"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="场地类型">
            <el-select v-model="filterForm.courtType" placeholder="选择场地类型" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="羽毛球场" value="羽毛球场"></el-option>
              <el-option label="篮球场" value="篮球场"></el-option>
              <el-option label="网球场" value="网球场"></el-option>
              <el-option label="乒乓球场" value="乒乓球场"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="使用时间">
            <el-date-picker
              v-model="filterForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            ></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button @click="filterRecords" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
            <el-button @click="exportRecords" type="success">导出</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 使用记录表格 -->
      <el-table :data="usageRecords" v-loading="loading" stripe>
        <el-table-column prop="usageRecordId" label="记录ID" width="100"></el-table-column>
        <el-table-column prop="memberId" label="会员ID" width="100"></el-table-column>
        <el-table-column prop="memberName" label="会员姓名" width="120"></el-table-column>
        <el-table-column prop="packageName" label="套餐名称" width="150"></el-table-column>
        <el-table-column prop="usageTime" label="使用时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.usageTime) }}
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
            <el-tag :type="getStatusColor(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" min-width="150"></el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button @click="viewDetails(scope.row)" type="primary" size="small">详情</el-button>
            <el-button 
              v-if="scope.row.status === '进行中'"
              @click="completeRecord(scope.row)" 
              type="success" 
              size="small"
            >
              完成
            </el-button>
            <el-button 
              v-if="scope.row.status === '进行中'"
              @click="cancelRecord(scope.row)" 
              type="danger" 
              size="small"
            >
              取消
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
    
    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="使用记录详情" width="60%">
      <div v-if="selectedRecord" class="record-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="记录ID">{{ selectedRecord.usageRecordId }}</el-descriptions-item>
          <el-descriptions-item label="会员ID">{{ selectedRecord.memberId }}</el-descriptions-item>
          <el-descriptions-item label="会员姓名">{{ selectedRecord.memberName }}</el-descriptions-item>
          <el-descriptions-item label="套餐名称">{{ selectedRecord.packageName }}</el-descriptions-item>
          <el-descriptions-item label="使用时间">{{ formatDateTime(selectedRecord.usageTime) }}</el-descriptions-item>
          <el-descriptions-item label="使用时长">{{ selectedRecord.usedTime }}小时</el-descriptions-item>
          <el-descriptions-item label="场地名称">{{ selectedRecord.courtName }}</el-descriptions-item>
          <el-descriptions-item label="场地类型">{{ selectedRecord.courtType }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDateTime(selectedRecord.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDateTime(selectedRecord.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusColor(selectedRecord.status)">{{ selectedRecord.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ selectedRecord.remarks || '无' }}</el-descriptions-item>
        </el-descriptions>
        
        <!-- 相关套餐信息 -->
        <div class="package-info" v-if="packageInfo">
          <h4>相关套餐信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="购买记录ID">{{ packageInfo.purchaseRecordId }}</el-descriptions-item>
            <el-descriptions-item label="套餐名称">{{ packageInfo.packageName }}</el-descriptions-item>
            <el-descriptions-item label="购买时间">{{ formatDateTime(packageInfo.purchaseTime) }}</el-descriptions-item>
            <el-descriptions-item label="到期时间">{{ formatDateTime(packageInfo.expiryTime) }}</el-descriptions-item>
            <el-descriptions-item label="总时长">{{ packageInfo.totalDuration }}小时</el-descriptions-item>
            <el-descriptions-item label="剩余时长">{{ packageInfo.remainingDuration }}小时</el-descriptions-item>
            <el-descriptions-item label="套餐状态">
              <el-tag :type="getPackageStatusColor(packageInfo.status)">{{ packageInfo.status }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ packageInfo.paymentMethod }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post } from '@/net'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Loading, Check, Clock } from '@element-plus/icons-vue'

const loading = ref(false)
const usageRecords = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const detailDialogVisible = ref(false)
const selectedRecord = ref(null)
const packageInfo = ref(null)

const statistics = reactive({
  totalUsageRecords: 0,
  ongoingRecords: 0,
  completedRecords: 0,
  totalUsedHours: 0
})

const filterForm = reactive({
  memberId: '',
  status: '',
  courtType: '',
  dateRange: []
})

// 加载数据
const loadData = () => {
  loadStatistics()
  loadUsageRecords()
}

// 加载统计信息
const loadStatistics = () => {
  get('/api/package-usage/statistics/overall', {},
    (data) => {
      Object.assign(statistics, data)
    },
    (error) => {
      console.error('加载统计信息失败：', error)
    }
  )
}

// 加载使用记录
const loadUsageRecords = () => {
  loading.value = true
  
  const params = {
    page: currentPage.value - 1,
    size: pageSize.value
  }
  
  // 添加筛选条件
  if (filterForm.memberId) {
    params.memberId = filterForm.memberId
  }
  if (filterForm.status) {
    params.status = filterForm.status
  }
  if (filterForm.courtType) {
    params.courtType = filterForm.courtType
  }
  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    params.startDate = filterForm.dateRange[0]
    params.endDate = filterForm.dateRange[1]
  }
  
  get('/api/package-usage/all', params,
    (data) => {
      if (data && data.content) {
        usageRecords.value = data.content || []
        total.value = data.totalElements || 0
      } else if (Array.isArray(data)) {
        usageRecords.value = data
        total.value = data.length
      } else {
        usageRecords.value = []
        total.value = 0
      }
      loading.value = false
    },
    (error) => {
      ElMessage.error('加载使用记录失败：' + error)
      loading.value = false
    }
  )
}

// 刷新数据
const refreshData = () => {
  loadData()
}

// 筛选记录
const filterRecords = () => {
  currentPage.value = 1
  loadUsageRecords()
}

// 重置筛选
const resetFilter = () => {
  filterForm.memberId = ''
  filterForm.status = ''
  filterForm.courtType = ''
  filterForm.dateRange = []
  currentPage.value = 1
  loadUsageRecords()
}

// 导出记录
const exportRecords = () => {
  const params = {
    memberId: filterForm.memberId,
    status: filterForm.status,
    courtType: filterForm.courtType
  }
  
  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    params.startDate = filterForm.dateRange[0]
    params.endDate = filterForm.dateRange[1]
  }
  
  // 这里可以实现导出功能
  ElMessage.info('导出功能开发中...')
}

// 查看详情
const viewDetails = (record) => {
  selectedRecord.value = record
  detailDialogVisible.value = true
  
  // 加载相关套餐信息
  get(`/api/package-purchases/${record.purchaseRecordId}`, {},
    (data) => {
      packageInfo.value = data
    },
    (error) => {
      console.error('加载套餐信息失败：', error)
    }
  )
}

// 完成记录
const completeRecord = (record) => {
  ElMessageBox.confirm(
    `确定要完成使用记录 ${record.usageRecordId} 吗？`,
    '确认完成',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    post(`/api/package-usage/${record.usageRecordId}/complete`, {},
      (data) => {
        ElMessage.success('记录已完成')
        loadUsageRecords()
      },
      (error) => {
        ElMessage.error('完成失败：' + error)
      }
    )
  })
}

// 取消记录
const cancelRecord = (record) => {
  ElMessageBox.confirm(
    `确定要取消使用记录 ${record.usageRecordId} 吗？取消后将退还相应的套餐时长。`,
    '确认取消',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    post(`/api/package-usage/${record.usageRecordId}/cancel`, {},
      (data) => {
        ElMessage.success('记录已取消')
        loadUsageRecords()
      },
      (error) => {
        ElMessage.error('取消失败：' + error)
      }
    )
  })
}

// 获取状态颜色
const getStatusColor = (status) => {
  const colorMap = {
    '进行中': 'primary',
    '已完成': 'success',
    '已取消': 'danger'
  }
  return colorMap[status] || 'info'
}

// 获取套餐状态颜色
const getPackageStatusColor = (status) => {
  const colorMap = {
    '有效': 'success',
    '已过期': 'warning',
    '已用完': 'danger'
  }
  return colorMap[status] || 'info'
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
  loadUsageRecords()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadUsageRecords()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.package-usage-management {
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

.pagination {
  margin-top: 20px;
  text-align: center;
}

.record-detail {
  max-height: 600px;
  overflow-y: auto;
}

.package-info {
  margin-top: 30px;
}

.package-info h4 {
  margin-bottom: 15px;
  color: #333;
}

.dialog-footer {
  text-align: right;
}
</style>