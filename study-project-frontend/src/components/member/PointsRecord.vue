<template>
  <div class="points-record">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>积分记录</span>
          <el-button @click="refreshRecords" type="primary" size="small">刷新</el-button>
        </div>
      </template>
      
      <!-- 积分统计 -->
      <div class="points-stats">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.totalPoints || 0 }}</div>
                <div class="stat-label">总积分</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.monthlyChange || 0 }}</div>
                <div class="stat-label">本月变化</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="stat-content">
                <div class="stat-number">{{ statistics.totalRecords || 0 }}</div>
                <div class="stat-label">记录总数</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
      
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="变化类型">
            <el-select v-model="filterForm.changeType" placeholder="选择类型" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="消费" value="CONSUMPTION"></el-option>
              <el-option label="充值" value="RECHARGE"></el-option>
              <el-option label="奖励" value="REWARD"></el-option>
              <el-option label="扣除" value="DEDUCTION"></el-option>
              <el-option label="退款" value="REFUND"></el-option>
              <el-option label="系统调整" value="SYSTEM_ADJUSTMENT"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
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
            <el-button @click="filterRecords" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 积分记录列表 -->
      <el-table :data="recordList" v-loading="loading" stripe>
        <el-table-column prop="recordId" label="记录ID" width="100"></el-table-column>
        <el-table-column prop="pointsChange" label="积分变化" width="120">
          <template #default="scope">
            <span :class="scope.row.pointsChange > 0 ? 'points-increase' : 'points-decrease'">
              {{ scope.row.pointsChange > 0 ? '+' : '' }}{{ scope.row.pointsChange }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="changeType" label="变化类型" width="120">
          <template #default="scope">
            <el-tag :type="getChangeTypeColor(scope.row.changeType)">{{ getChangeTypeText(scope.row.changeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200"></el-table-column>
        <el-table-column prop="balanceAfter" label="变化后余额" width="120"></el-table-column>
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get } from '@/net'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const recordList = ref([])
const statistics = ref({})
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filterForm = reactive({
  changeType: '',
  dateRange: []
})

const loadPointsRecords = () => {
  loading.value = true
  let url = '/api/members/profile/points/records'
  
  // 构建查询参数
  const params = new URLSearchParams()
  if (filterForm.changeType) {
    params.append('changeType', filterForm.changeType)
  }
  if (filterForm.dateRange && filterForm.dateRange.length === 2) {
    params.append('startDate', filterForm.dateRange[0])
    params.append('endDate', filterForm.dateRange[1])
  }
  params.append('page', currentPage.value)
  params.append('size', pageSize.value)
  
  if (params.toString()) {
    url += '?' + params.toString()
  }
  
  get(url, {}, (data) => {
    if (data.records) {
      recordList.value = data.records
      total.value = data.total || data.records.length
    } else {
      recordList.value = Array.isArray(data) ? data : []
      total.value = recordList.value.length
    }
    loading.value = false
  }, (message) => {
    ElMessage.error(message)
    loading.value = false
  })
}

const loadPointsStatistics = () => {
  get('/api/members/profile/points/statistics', {}, (data) => {
    statistics.value = data
  }, (message) => {
    console.log('获取积分统计失败:', message)
  })
}

const refreshRecords = () => {
  loadPointsRecords()
  loadPointsStatistics()
}

const filterRecords = () => {
  currentPage.value = 1
  loadPointsRecords()
}

const resetFilter = () => {
  filterForm.changeType = ''
  filterForm.dateRange = []
  currentPage.value = 1
  loadPointsRecords()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadPointsRecords()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadPointsRecords()
}

const getChangeTypeColor = (type) => {
  const colorMap = {
    'CONSUMPTION': 'danger',
    'RECHARGE': 'success',
    'REWARD': 'success',
    'DEDUCTION': 'danger',
    'REFUND': 'warning',
    'TRANSFER_IN': 'success',
    'TRANSFER_OUT': 'danger',
    'SYSTEM_ADJUSTMENT': 'info'
  }
  return colorMap[type] || 'info'
}

const getChangeTypeText = (type) => {
  const textMap = {
    'CONSUMPTION': '消费',
    'RECHARGE': '充值',
    'REWARD': '奖励',
    'DEDUCTION': '扣除',
    'REFUND': '退款',
    'TRANSFER_IN': '转入',
    'TRANSFER_OUT': '转出',
    'SYSTEM_ADJUSTMENT': '系统调整'
  }
  return textMap[type] || type
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

onMounted(() => {
  loadPointsRecords()
  loadPointsStatistics()
})
</script>

<style scoped>
.points-record {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.points-stats {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-content {
  padding: 10px;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.filter-section {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.points-increase {
  color: #67c23a;
  font-weight: bold;
}

.points-decrease {
  color: #f56c6c;
  font-weight: bold;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>