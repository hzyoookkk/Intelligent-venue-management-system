<template>
  <div class="unified-activity-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>统一活动管理</span>
          <div class="header-actions">
            <el-button @click="showCreateDialog" type="primary" size="small">
              <el-icon><Plus /></el-icon>
              创建活动
            </el-button>
            <el-button @click="updateEventStatuses" type="warning" size="small">
              <el-icon><Clock /></el-icon>
              更新状态
            </el-button>
            <el-button @click="refreshActivities" type="success" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="活动状态">
            <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="草稿" value="draft"></el-option>
              <el-option label="已发布" value="published"></el-option>
              <el-option label="进行中" value="ongoing"></el-option>
              <el-option label="已完成" value="completed"></el-option>
              <el-option label="已取消" value="cancelled"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="活动类型">
            <el-select v-model="filterForm.type" placeholder="选择类型" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="讲座" value="lecture"></el-option>
              <el-option label="工作坊" value="workshop"></el-option>
              <el-option label="研讨会" value="seminar"></el-option>
              <el-option label="竞赛" value="competition"></el-option>
              <el-option label="社交活动" value="social"></el-option>
              <el-option label="志愿服务" value="volunteer"></el-option>
              <el-option label="培训" value="training"></el-option>
              <el-option label="其他" value="other"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="积分奖励">
            <el-select v-model="filterForm.hasPoints" placeholder="积分筛选" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="有积分奖励" value="true"></el-option>
              <el-option label="无积分奖励" value="false"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="filterForm.keyword" placeholder="搜索活动名称或描述" clearable></el-input>
          </el-form-item>
          <el-form-item>
            <el-button @click="filterActivities" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 活动列表 -->
      <el-table :data="activityList" v-loading="loading" stripe>
        <el-table-column prop="eventId" label="活动ID" width="80"></el-table-column>
        <el-table-column prop="name" label="活动名称" min-width="150"></el-table-column>
        <el-table-column prop="eventType" label="类型" width="100">
          <template #default="scope">
            {{ getTypeText(scope.row.eventType) }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="120"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="pointsReward" label="积分奖励" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.pointsReward > 0" type="success" size="small">
              {{ scope.row.pointsReward }} 分
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="currentEnrollments" label="报名人数" width="100">
          <template #default="scope">
            {{ scope.row.currentEnrollments || 0 }}/{{ scope.row.maxParticipants || '∞' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusColor(scope.row.status)" size="small">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-dropdown @command="(command) => handleCommand(command, scope.row)">
              <el-button type="primary" size="small">
                操作<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="view">查看详情</el-dropdown-item>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="publish" v-if="scope.row.status === 'draft'">发布</el-dropdown-item>
                  <el-dropdown-item command="cancel" v-if="scope.row.status === 'published' || scope.row.status === 'ongoing'">取消</el-dropdown-item>
                  <el-dropdown-item command="participants">参与者</el-dropdown-item>

                  <el-dropdown-item command="statistics">统计</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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
    
    <!-- 创建/编辑活动对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="60%">
      <el-form :model="activityForm" :rules="activityRules" ref="activityFormRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="活动名称" prop="name">
              <el-input v-model="activityForm.name" placeholder="请输入活动名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动类型" prop="eventType">
              <el-select v-model="activityForm.eventType" placeholder="请选择活动类型">
                <el-option label="讲座" value="lecture"></el-option>
                <el-option label="工作坊" value="workshop"></el-option>
                <el-option label="研讨会" value="seminar"></el-option>
                <el-option label="竞赛" value="competition"></el-option>
                <el-option label="社交活动" value="social"></el-option>
                <el-option label="志愿服务" value="volunteer"></el-option>
                <el-option label="培训" value="training"></el-option>
                <el-option label="其他" value="other"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="活动描述" prop="description">
          <el-input v-model="activityForm.description" type="textarea" :rows="3" placeholder="请输入活动描述"></el-input>
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="活动地点" prop="location">
              <el-input v-model="activityForm.location" placeholder="请输入活动地点"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="积分奖励" prop="pointsReward">
              <el-input-number v-model="activityForm.pointsReward" :min="0" :max="1000" placeholder="积分奖励"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="activityForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="activityForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报名截止时间" prop="registrationDeadline">
              <el-date-picker
                v-model="activityForm.registrationDeadline"
                type="datetime"
                placeholder="选择报名截止时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大参与人数" prop="maxParticipants">
              <el-input-number v-model="activityForm.maxParticipants" :min="1" placeholder="最大参与人数"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报名费用" prop="registrationFee">
              <el-input-number v-model="activityForm.registrationFee" :min="0" :precision="2" placeholder="报名费用"></el-input-number>
            </el-form-item>
          </el-col>

        </el-row>
        
        <el-form-item label="活动要求">
          <el-input v-model="activityForm.requirements" type="textarea" :rows="2" placeholder="请输入活动要求"></el-input>
        </el-form-item>
        
        <el-form-item label="联系方式">
          <el-input v-model="activityForm.contactInfo" placeholder="请输入联系方式"></el-input>
        </el-form-item>
        
        <el-form-item label="活动图片">
          <el-input v-model="activityForm.imageUrl" placeholder="请输入图片URL"></el-input>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="activityForm.remarks" type="textarea" :rows="2" placeholder="请输入备注信息"></el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveActivity" :loading="saving">保存</el-button>
        </div>
      </template>
    </el-dialog>
    
    <!-- 活动详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="活动详情" width="60%">
      <div v-if="selectedActivity">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="活动名称">{{ selectedActivity.name }}</el-descriptions-item>
          <el-descriptions-item label="活动类型">{{ getTypeText(selectedActivity.eventType) }}</el-descriptions-item>
          <el-descriptions-item label="活动地点">{{ selectedActivity.location }}</el-descriptions-item>
          <el-descriptions-item label="积分奖励">
            <el-tag v-if="selectedActivity.pointsReward > 0" type="success" size="small">
              {{ selectedActivity.pointsReward }} 分
            </el-tag>
            <span v-else>无积分奖励</span>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDate(selectedActivity.startTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDate(selectedActivity.endTime) }}</el-descriptions-item>
          <el-descriptions-item label="报名截止">{{ formatDate(selectedActivity.registrationDeadline) }}</el-descriptions-item>
          <el-descriptions-item label="参与人数">{{ selectedActivity.currentEnrollments || 0 }}/{{ selectedActivity.maxParticipants || '不限' }}</el-descriptions-item>
          <el-descriptions-item label="报名费用">{{ selectedActivity.registrationFee || 0 }} 元</el-descriptions-item>

          <el-descriptions-item label="活动状态">
            <el-tag :type="getStatusColor(selectedActivity.status)" size="small">
              {{ getStatusText(selectedActivity.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(selectedActivity.createTime) }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="activity-description-full" v-if="selectedActivity.description">
          <h4>活动描述</h4>
          <p>{{ selectedActivity.description }}</p>
        </div>
        
        <div class="activity-requirements" v-if="selectedActivity.requirements">
          <h4>活动要求</h4>
          <p>{{ selectedActivity.requirements }}</p>
        </div>
        
        <div class="activity-contact" v-if="selectedActivity.contactInfo">
          <h4>联系方式</h4>
          <p>{{ selectedActivity.contactInfo }}</p>
        </div>
        
        <div class="activity-remarks" v-if="selectedActivity.remarks">
          <h4>备注信息</h4>
          <p>{{ selectedActivity.remarks }}</p>
        </div>
      </div>
    </el-dialog>
    

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, ArrowDown, Clock } from '@element-plus/icons-vue'
import { get, post, put, del } from '@/net'

const loading = ref(false)
const saving = ref(false)
const activityList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const dialogTitle = ref('')
const selectedActivity = ref(null)
const activityFormRef = ref()

const filterForm = reactive({
  status: '',
  type: '',
  hasPoints: '',
  keyword: ''
})

const activityForm = reactive({
  eventId: null,
  name: '',
  eventType: '',
  description: '',
  location: '',
  startTime: '',
  endTime: '',
  registrationDeadline: '',
  maxParticipants: null,
  registrationFee: 0,
  pointsReward: 0,

  requirements: '',
  contactInfo: '',
  imageUrl: '',
  remarks: ''
})

const activityRules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  eventType: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入活动描述', trigger: 'blur' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  registrationDeadline: [{ required: true, message: '请选择报名截止时间', trigger: 'change' }]
}

const loadActivities = () => {
  loading.value = true
  const params = {
    page: currentPage.value,
    size: pageSize.value
  }
  
  if (filterForm.status) params.status = filterForm.status
  if (filterForm.type) params.type = filterForm.type
  if (filterForm.keyword) params.keyword = filterForm.keyword
  
  // 使用Event API作为主要接口
  get('/api/events', params, (data) => {
    if (Array.isArray(data)) {
      activityList.value = data
      total.value = activityList.value.length
    } else if (data && Array.isArray(data.content)) {
      activityList.value = data.content
      total.value = data.totalElements || data.content.length
    } else {
      activityList.value = []
      total.value = 0
    }
    
    // 如果需要积分筛选，进行客户端过滤
    if (filterForm.hasPoints === 'true') {
      activityList.value = activityList.value.filter(activity => activity.pointsReward > 0)
    } else if (filterForm.hasPoints === 'false') {
      activityList.value = activityList.value.filter(activity => !activity.pointsReward || activity.pointsReward === 0)
    }
    
    loading.value = false
  }, (message) => {
    ElMessage.error('加载活动列表失败: ' + message)
    loading.value = false
  })
}

const showCreateDialog = () => {
  dialogTitle.value = '创建活动'
  resetForm()
  dialogVisible.value = true
}

const editActivity = (activity) => {
  dialogTitle.value = '编辑活动'
  Object.assign(activityForm, activity)
  dialogVisible.value = true
}

const saveActivity = () => {
  activityFormRef.value.validate((valid) => {
    if (valid) {
      saving.value = true
      const isEdit = activityForm.eventId !== null
      const url = isEdit ? '/api/events' : '/api/events'
      const method = isEdit ? put : post
      
      method(url, activityForm, (data) => {
        ElMessage.success(isEdit ? '活动更新成功' : '活动创建成功')
        dialogVisible.value = false
        loadActivities()
        saving.value = false
      }, (message) => {
        ElMessage.error((isEdit ? '更新' : '创建') + '失败: ' + message)
        saving.value = false
      })
    }
  })
}

const handleCommand = (command, activity) => {
  switch (command) {
    case 'view':
      viewActivityDetail(activity)
      break
    case 'edit':
      editActivity(activity)
      break
    case 'publish':
      publishActivity(activity)
      break
    case 'cancel':
      cancelActivity(activity)
      break
    case 'delete':
      deleteActivity(activity)
      break
    case 'participants':
      viewParticipants(activity)
      break

    case 'statistics':
      viewStatistics(activity)
      break
  }
}

const viewActivityDetail = (activity) => {
  selectedActivity.value = activity
  detailDialogVisible.value = true
}

const publishActivity = (activity) => {
  ElMessageBox.confirm('确认发布此活动？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    post(`/api/events/${activity.eventId}/publish`, {}, (data) => {
      ElMessage.success('活动发布成功')
      loadActivities()
    }, (message) => {
      ElMessage.error('发布失败: ' + message)
    })
  })
}

const cancelActivity = (activity) => {
  ElMessageBox.prompt('请输入取消原因', '取消活动', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '取消原因不能为空'
  }).then(({ value }) => {
    post(`/api/events/${activity.eventId}/cancel`, { reason: value }, (data) => {
      ElMessage.success('活动取消成功')
      loadActivities()
    }, (message) => {
      ElMessage.error('取消失败: ' + message)
    })
  })
}

const deleteActivity = (activity) => {
  ElMessageBox.confirm('确认删除此活动？删除后无法恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'error'
  }).then(() => {
    del(`/api/events/${activity.eventId}`, {}, (data) => {
      ElMessage.success('活动删除成功')
      loadActivities()
    }, (message) => {
      ElMessage.error('删除失败: ' + message)
    })
  })
}

const viewParticipants = (activity) => {
  ElMessage.info('查看参与者功能开发中...')
}

const viewStatistics = (activity) => {
  ElMessage.info('查看统计功能开发中...')
}

const filterActivities = () => {
  currentPage.value = 1
  loadActivities()
}

const resetFilter = () => {
  Object.assign(filterForm, {
    status: '',
    type: '',
    hasPoints: '',
    keyword: ''
  })
  currentPage.value = 1
  loadActivities()
}

const refreshActivities = () => {
  loadActivities()
}

const updateEventStatuses = () => {
  ElMessageBox.confirm('确认更新所有活动状态？这将根据当前时间自动更新活动状态。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    post('/api/events/update-statuses', {}, (data) => {
      ElMessage.success('活动状态更新成功')
      loadActivities()
    }, (message) => {
      ElMessage.error('状态更新失败: ' + message)
    })
  })
}

const resetForm = () => {
  Object.assign(activityForm, {
    eventId: null,
    name: '',
    eventType: '',
    description: '',
    location: '',
    startTime: '',
    endTime: '',
    registrationDeadline: '',
    maxParticipants: null,
    registrationFee: 0,
    pointsReward: 0,

    requirements: '',
    contactInfo: '',
    imageUrl: '',
    remarks: ''
  })
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadActivities()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadActivities()
}

const getTypeText = (type) => {
  const typeMap = {
    lecture: '讲座',
    workshop: '工作坊',
    seminar: '研讨会',
    competition: '竞赛',
    social: '社交活动',
    volunteer: '志愿服务',
    training: '培训',
    other: '其他'
  }
  return typeMap[type] || type
}

const getStatusText = (status) => {
  const statusMap = {
    draft: '草稿',
    published: '已发布',
    ongoing: '进行中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const getStatusColor = (status) => {
  const colorMap = {
    draft: 'info',
    published: 'success',
    ongoing: 'warning',
    completed: 'primary',
    cancelled: 'danger'
  }
  return colorMap[status] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}



onMounted(() => {
  loadActivities()
})
</script>

<style scoped>
.unified-activity-management {
  padding: 24px;
  background: transparent;
}

.unified-activity-management :deep(.el-card) {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.header-actions .el-button {
  border-radius: 12px;
  font-weight: 500;
  padding: 8px 16px;
  transition: all 0.3s ease;
}

.header-actions .el-button--primary {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.header-actions .el-button--warning {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border: none;
}

.header-actions .el-button--success {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.header-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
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

.unified-activity-management :deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.unified-activity-management :deep(.el-table__header) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.unified-activity-management :deep(.el-table__header th) {
  background: transparent;
  color: white;
  font-weight: 600;
  border: none;
}

.unified-activity-management :deep(.el-table__body tr:hover) {
  background: #f8fafc;
}

.unified-activity-management :deep(.el-table td) {
  border-bottom: 1px solid #f1f5f9;
}

.unified-activity-management :deep(.el-tag) {
  border-radius: 20px;
  font-weight: 500;
  border: none;
}

.unified-activity-management :deep(.el-button) {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.unified-activity-management :deep(.el-button--primary) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.unified-activity-management :deep(.el-button--success) {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
}

.unified-activity-management :deep(.el-button--warning) {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  border: none;
}

.unified-activity-management :deep(.el-button--danger) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border: none;
}

.unified-activity-management :deep(.el-button:hover) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.pagination {
  margin-top: 32px;
  text-align: center;
}

.pagination :deep(.el-pagination) {
  background: white;
  padding: 16px 24px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  display: inline-block;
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

.dialog-footer {
  text-align: right;
}

.dialog-footer .el-button {
  border-radius: 10px;
  font-weight: 500;
  padding: 10px 20px;
}

.activity-description-full,
.activity-requirements,
.activity-contact,
.activity-remarks {
  margin-top: 24px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
  border-left: 4px solid #4facfe;
}

.activity-description-full h4,
.activity-requirements h4,
.activity-contact h4,
.activity-remarks h4 {
  margin-bottom: 12px;
  color: #1e293b;
  font-weight: 600;
  font-size: 16px;
}

.activity-description-full p,
.activity-requirements p,
.activity-contact p,
.activity-remarks p {
  margin: 0;
  line-height: 1.6;
  color: #64748b;
  font-size: 14px;
}

/* 对话框样式优化 */
.unified-activity-management :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.unified-activity-management :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  padding: 20px 24px;
}

.unified-activity-management :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

.unified-activity-management :deep(.el-dialog__body) {
  padding: 24px;
}

/* 表单样式优化 */
.unified-activity-management :deep(.el-form-item__label) {
  font-weight: 500;
  color: #374151;
}

.unified-activity-management :deep(.el-input__wrapper),
.unified-activity-management :deep(.el-textarea__inner),
.unified-activity-management :deep(.el-select .el-input__wrapper),
.unified-activity-management :deep(.el-date-editor .el-input__wrapper) {
  border-radius: 8px;
  border: 1px solid #d1d5db;
  transition: all 0.3s ease;
}

.unified-activity-management :deep(.el-input__wrapper:hover),
.unified-activity-management :deep(.el-textarea__inner:hover),
.unified-activity-management :deep(.el-select .el-input__wrapper:hover),
.unified-activity-management :deep(.el-date-editor .el-input__wrapper:hover) {
  border-color: #4facfe;
}

.unified-activity-management :deep(.el-input__wrapper.is-focus),
.unified-activity-management :deep(.el-textarea__inner:focus),
.unified-activity-management :deep(.el-select .el-input__wrapper.is-focus),
.unified-activity-management :deep(.el-date-editor .el-input__wrapper.is-focus) {
  border-color: #4facfe;
  box-shadow: 0 0 0 2px rgba(79, 172, 254, 0.2);
}
</style>