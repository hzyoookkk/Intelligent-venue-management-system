<template>
  <div class="unified-my-activities">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的活动</span>
          <div class="header-actions">
            <el-button @click="refreshData" type="success" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总参与活动" :value="statistics.totalActivities">
              <template #suffix>
                <span>次</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="累计积分" :value="statistics.totalPoints">
              <template #suffix>
                <span>分</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="本月参与" :value="statistics.monthlyActivities">
              <template #suffix>
                <span>次</span>
              </template>
            </el-statistic>
          </el-col>
          <el-col :span="6">
            <el-statistic title="平均评分" :value="statistics.averageRating" :precision="1">
              <template #suffix>
                <span>/5.0</span>
              </template>
            </el-statistic>
          </el-col>
        </el-row>
      </div>
      
      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 我参与的活动 -->
        <el-tab-pane label="我参与的" name="participated">
          <div class="filter-section">
            <el-form :model="participatedFilter" inline>
              <el-form-item label="参与状态">
                <el-select v-model="participatedFilter.status" placeholder="选择状态" clearable>
                  <el-option label="全部" value=""></el-option>
                  <el-option label="待审核" value="pending"></el-option>
                  <el-option label="已报名" value="enrolled"></el-option>
                  <el-option label="已签到" value="attended"></el-option>
                  <el-option label="已取消" value="cancelled"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="活动类型">
                <el-select v-model="participatedFilter.type" placeholder="选择类型" clearable>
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
              <el-form-item label="时间范围">
                <el-date-picker
                  v-model="participatedFilter.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                >
                </el-date-picker>
              </el-form-item>
              <el-form-item>
                <el-button @click="filterParticipated" type="primary">筛选</el-button>
                <el-button @click="resetParticipatedFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <el-table :data="participatedList" v-loading="participatedLoading" stripe>
            <el-table-column prop="eventName" label="活动名称" min-width="150"></el-table-column>
            <el-table-column prop="eventType" label="类型" width="100">
              <template #default="scope">
                {{ getTypeText(scope.row.eventType) }}
              </template>
            </el-table-column>
            <el-table-column prop="eventStartTime" label="活动时间" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.eventStartTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="参与状态" width="100">
              <template #default="scope">
                <el-tag :type="getEnrollmentStatusColor(scope.row.status)" size="small">
                  {{ getEnrollmentStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="pointsEarned" label="获得积分" width="100">
              <template #default="scope">
                <el-tag v-if="scope.row.pointsEarned > 0" type="success" size="small">
                  {{ scope.row.pointsEarned }} 分
                </el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="rating" label="我的评分" width="120">
              <template #default="scope">
                <el-rate v-if="scope.row.rating" :model-value="scope.row.rating" disabled show-score></el-rate>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="enrollmentTime" label="报名时间" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.enrollmentTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button @click="viewActivityDetail(scope.row)" type="primary" size="small">查看</el-button>
                <el-button 
                  v-if="canCheckIn(scope.row)"
                  @click="checkIn(scope.row)" 
                  type="success" 
                  size="small"
                >
                  签到
                </el-button>
                <el-button 
                  v-if="canComplete(scope.row)"
                  @click="completeActivity(scope.row)" 
                  type="warning" 
                  size="small"
                >
                  完成
                </el-button>
                <el-button 
                  v-if="canRate(scope.row)"
                  @click="rateActivity(scope.row)" 
                  type="warning" 
                  size="small"
                >
                  评价
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination">
            <el-pagination
              v-model:current-page="participatedPage"
              v-model:page-size="participatedPageSize"
              :page-sizes="[10, 20, 50]"
              :total="participatedTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleParticipatedSizeChange"
              @current-change="handleParticipatedCurrentChange"
            />
          </div>
        </el-tab-pane>
        
        <!-- 我创建的活动 -->
        <el-tab-pane label="我创建的" name="created">
          <div class="filter-section">
            <el-form :model="createdFilter" inline>
              <el-form-item label="活动状态">
                <el-select v-model="createdFilter.status" placeholder="选择状态" clearable>
                  <el-option label="全部" value=""></el-option>
                  <el-option label="草稿" value="draft"></el-option>
                  <el-option label="已发布" value="published"></el-option>
                  <el-option label="进行中" value="ongoing"></el-option>
                  <el-option label="已完成" value="completed"></el-option>
                  <el-option label="已取消" value="cancelled"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="活动类型">
                <el-select v-model="createdFilter.type" placeholder="选择类型" clearable>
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
              <el-form-item>
                <el-button @click="filterCreated" type="primary">筛选</el-button>
                <el-button @click="resetCreatedFilter">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <el-table :data="createdList" v-loading="createdLoading" stripe>
            <el-table-column prop="name" label="活动名称" min-width="150"></el-table-column>
            <el-table-column prop="eventType" label="类型" width="100">
              <template #default="scope">
                {{ getTypeText(scope.row.eventType) }}
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.startTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusColor(scope.row.status)" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentEnrollments" label="报名人数" width="100">
              <template #default="scope">
                {{ scope.row.currentEnrollments || 0 }}/{{ scope.row.maxParticipants || '∞' }}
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
            <el-table-column prop="createTime" label="创建时间" width="150">
              <template #default="scope">
                {{ formatDate(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-dropdown @command="(command) => handleCreatedCommand(command, scope.row)">
                  <el-button type="primary" size="small">
                    操作<el-icon class="el-icon--right"><arrow-down /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="view">查看详情</el-dropdown-item>
                      <el-dropdown-item command="edit">编辑</el-dropdown-item>
                      <el-dropdown-item command="participants">参与者</el-dropdown-item>
                <el-dropdown-item command="statistics">统计</el-dropdown-item>
                      <el-dropdown-item command="publish" v-if="scope.row.status === 'draft'">发布</el-dropdown-item>
                      <el-dropdown-item command="cancel" v-if="scope.row.status === 'published' || scope.row.status === 'ongoing'">取消</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination">
            <el-pagination
              v-model:current-page="createdPage"
              v-model:page-size="createdPageSize"
              :page-sizes="[10, 20, 50]"
              :total="createdTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleCreatedSizeChange"
              @current-change="handleCreatedCurrentChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <!-- 活动详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="活动详情" width="60%">
      <div v-if="selectedActivity">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="活动名称">{{ selectedActivity.name || selectedActivity.eventName }}</el-descriptions-item>
          <el-descriptions-item label="活动类型">{{ getTypeText(selectedActivity.eventType) }}</el-descriptions-item>
          <el-descriptions-item label="活动地点">{{ selectedActivity.location }}</el-descriptions-item>
          <el-descriptions-item label="积分奖励">
            <el-tag v-if="selectedActivity.pointsReward > 0" type="success" size="small">
              {{ selectedActivity.pointsReward }} 分
            </el-tag>
            <span v-else>无积分奖励</span>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDate(selectedActivity.eventStartTime) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatDate(selectedActivity.eventEndTime) }}</el-descriptions-item>
          <el-descriptions-item label="活动状态">
            <el-tag :type="getStatusColor(selectedActivity.status)" size="small">
              {{ getStatusText(selectedActivity.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="参与人数" v-if="selectedActivity.currentEnrollments !== undefined">
            {{ selectedActivity.currentEnrollments || 0 }}/{{ selectedActivity.maxParticipants || '不限' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 如果是参与的活动，显示参与信息 -->
        <div v-if="selectedActivity.status" class="participation-info">
          <h4>参与信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="参与状态">
              <el-tag :type="getEnrollmentStatusColor(selectedActivity.status)" size="small">
                {{ getEnrollmentStatusText(selectedActivity.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="报名时间">{{ formatDate(selectedActivity.enrollmentTime) }}</el-descriptions-item>
            <el-descriptions-item label="签到时间">
              <span v-if="selectedActivity.checkInTime">{{ formatDate(selectedActivity.checkInTime) }}</span>
              <span v-else-if="selectedActivity.attendanceTime">{{ formatDate(selectedActivity.attendanceTime) }}</span>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="完成时间">
              <span v-if="selectedActivity.completionTime">{{ formatDate(selectedActivity.completionTime) }}</span>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="取消时间" v-if="selectedActivity.cancellationTime">
              {{ formatDate(selectedActivity.cancellationTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="取消原因" v-if="selectedActivity.cancellationReason">
              {{ selectedActivity.cancellationReason }}
            </el-descriptions-item>
            <el-descriptions-item label="获得积分">
              <el-tag v-if="selectedActivity.pointsEarned > 0" type="success" size="small">
                {{ selectedActivity.pointsEarned }} 分
              </el-tag>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="我的评分">
              <el-rate v-if="selectedActivity.rating" :model-value="selectedActivity.rating" disabled show-score></el-rate>
              <span v-else>未评价</span>
            </el-descriptions-item>
          </el-descriptions>
          
          <div v-if="selectedActivity.feedback" class="feedback-section">
            <h4>我的评价</h4>
            <p>{{ selectedActivity.feedback }}</p>
          </div>
        </div>
        
        <div class="activity-description-full" v-if="selectedActivity.description">
          <h4>活动描述</h4>
          <p>{{ selectedActivity.description }}</p>
        </div>
      </div>
    </el-dialog>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="ratingDialogVisible" title="活动评价" width="40%">
      <el-form :model="ratingForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="ratingForm.rating" :max="5" show-text></el-rate>
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input 
            v-model="ratingForm.feedback" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入您的评价内容"
          ></el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="ratingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRating" :loading="submittingRating">提交评价</el-button>
        </div>
      </template>
    </el-dialog>


  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, ArrowDown } from '@element-plus/icons-vue'
import { get, post, put } from '@/net'

const activeTab = ref('participated')
const participatedLoading = ref(false)
const createdLoading = ref(false)
const submittingRating = ref(false)
const detailDialogVisible = ref(false)
const ratingDialogVisible = ref(false)
const selectedActivity = ref(null)
const selectedEnrollment = ref(null)

// 统计数据
const statistics = reactive({
  totalActivities: 0,
  totalPoints: 0,
  monthlyActivities: 0,
  averageRating: 0
})

// 参与的活动
const participatedList = ref([])
const participatedPage = ref(1)
const participatedPageSize = ref(10)
const participatedTotal = ref(0)

const participatedFilter = reactive({
  status: '',
  type: '',
  dateRange: null
})

// 创建的活动
const createdList = ref([])
const createdPage = ref(1)
const createdPageSize = ref(10)
const createdTotal = ref(0)

const createdFilter = reactive({
  status: '',
  type: ''
})

// 评价表单
const ratingForm = reactive({
  rating: 5,
  feedback: ''
})

const loadStatistics = () => {
  get('/api/members/profile/statistics', {}, (data) => {
    if (data) {
      Object.assign(statistics, data)
    }
  }, (message) => {
    console.warn('加载统计数据失败:', message)
  })
}

const loadParticipatedActivities = () => {
  participatedLoading.value = true
  const params = {
    page: participatedPage.value,
    size: participatedPageSize.value
  }
  
  if (participatedFilter.status) params.status = participatedFilter.status
  if (participatedFilter.type) params.type = participatedFilter.type
  if (participatedFilter.dateRange && participatedFilter.dateRange.length === 2) {
    params.startDate = participatedFilter.dateRange[0]
    params.endDate = participatedFilter.dateRange[1]
  }
  
  get('/api/event-enrollments/my', params, (data) => {
    if (Array.isArray(data)) {
      participatedList.value = data
      participatedTotal.value = participatedList.value.length
    } else if (data && Array.isArray(data.content)) {
      participatedList.value = data.content
      participatedTotal.value = data.totalElements || data.content.length
    } else {
      participatedList.value = []
      participatedTotal.value = 0
    }
    participatedLoading.value = false
  }, (message, status) => {
    if (status === 401) {
      ElMessage.warning('请先登录后查看参与活动')
    } else {
      ElMessage.error('加载参与活动失败: ' + message)
    }
    participatedLoading.value = false
  })
}

const loadCreatedActivities = () => {
  createdLoading.value = true
  const params = {
    page: createdPage.value,
    size: createdPageSize.value,
    createdByMe: true
  }
  
  if (createdFilter.status) params.status = createdFilter.status
  if (createdFilter.type) params.type = createdFilter.type
  
  get('/api/events', params, (data) => {
    if (Array.isArray(data)) {
      createdList.value = data
      createdTotal.value = createdList.value.length
    } else if (data && Array.isArray(data.content)) {
      createdList.value = data.content
      createdTotal.value = data.totalElements || data.content.length
    } else {
      createdList.value = []
      createdTotal.value = 0
    }
    createdLoading.value = false
  }, (message) => {
    ElMessage.error('加载创建活动失败: ' + message)
    createdLoading.value = false
  })
}

const handleTabChange = (tabName) => {
  if (tabName === 'participated') {
    loadParticipatedActivities()
  } else if (tabName === 'created') {
    loadCreatedActivities()
  }
}

const canCheckIn = (activity) => {
  if (!activity) return false
  // 只有已报名状态且活动进行中才能签到
  if (activity.status !== 'enrolled') return false
  // 需要从活动详情中获取活动状态，这里暂时简化判断
  return true
}

const canComplete = (activity) => {
  if (!activity) return false
  // 只有已签到状态才能完成活动
  return activity.status === 'checkedIn'
}

const canRate = (activity) => {
  return activity.status === 'completed' && !activity.rating
}

const viewActivityDetail = (activity) => {
  selectedActivity.value = activity
  detailDialogVisible.value = true
}

const rateActivity = (activity) => {
  selectedActivity.value = activity
  selectedEnrollment.value = activity
  ratingForm.rating = 5
  ratingForm.feedback = ''
  ratingDialogVisible.value = true
}

const checkIn = (activity) => {
  ElMessageBox.confirm('确认签到？', '活动签到', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    post(`/api/event-enrollments/${activity.enrollmentId}/checkin`, {}, (data) => {
      ElMessage.success('签到成功！')
      if (activity.pointsReward > 0) {
        ElMessage.success(`获得 ${activity.pointsReward} 积分奖励！`)
      }
      loadParticipatedActivities()
      loadStatistics()
    }, (message) => {
      ElMessage.error('签到失败: ' + message)
    })
  })
}

const completeActivity = (activity) => {
  ElMessageBox.confirm('确认完成此活动？', '完成活动', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    post(`/api/event-enrollments/${activity.enrollmentId}/complete`, {}, (data) => {
      ElMessage.success('活动完成！')
      if (activity.pointsReward > 0) {
        ElMessage.success(`获得 ${activity.pointsReward} 积分奖励！`)
      }
      loadParticipatedActivities()
      loadStatistics()
    }, (message) => {
      ElMessage.error('完成活动失败: ' + message)
    })
  })
}

const submitRating = () => {
  if (!selectedEnrollment.value) return
  
  submittingRating.value = true
  put(`/api/event-enrollments/${selectedEnrollment.value.enrollmentId}/rate`, {
    rating: ratingForm.rating,
    feedback: ratingForm.feedback
  }, (data) => {
    ElMessage.success('评价提交成功')
    ratingDialogVisible.value = false
    loadParticipatedActivities()
    loadStatistics()
    submittingRating.value = false
  }, (message) => {
    ElMessage.error('评价提交失败: ' + message)
    submittingRating.value = false
  })
}

const handleCreatedCommand = (command, activity) => {
  switch (command) {
    case 'view':
      viewActivityDetail(activity)
      break
    case 'edit':
      ElMessage.info('编辑功能开发中...')
      break
    case 'participants':
      ElMessage.info('查看参与者功能开发中...')
      break
    case 'statistics':
      ElMessage.info('查看统计功能开发中...')
      break
    case 'publish':
      publishActivity(activity)
      break
    case 'cancel':
      cancelActivity(activity)
      break
  }
}

const publishActivity = (activity) => {
  ElMessageBox.confirm('确认发布此活动？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    post(`/api/events/${activity.eventId}/publish`, {}, (data) => {
      ElMessage.success('活动发布成功')
      loadCreatedActivities()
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
      loadCreatedActivities()
    }, (message) => {
      ElMessage.error('取消失败: ' + message)
    })
  })
}



const filterParticipated = () => {
  participatedPage.value = 1
  loadParticipatedActivities()
}

const resetParticipatedFilter = () => {
  Object.assign(participatedFilter, {
    status: '',
    type: '',
    dateRange: null
  })
  participatedPage.value = 1
  loadParticipatedActivities()
}

const filterCreated = () => {
  createdPage.value = 1
  loadCreatedActivities()
}

const resetCreatedFilter = () => {
  Object.assign(createdFilter, {
    status: '',
    type: ''
  })
  createdPage.value = 1
  loadCreatedActivities()
}

const refreshData = () => {
  loadStatistics()
  if (activeTab.value === 'participated') {
    loadParticipatedActivities()
  } else if (activeTab.value === 'created') {
    loadCreatedActivities()
  }
}

const handleParticipatedSizeChange = (size) => {
  participatedPageSize.value = size
  loadParticipatedActivities()
}

const handleParticipatedCurrentChange = (page) => {
  participatedPage.value = page
  loadParticipatedActivities()
}

const handleCreatedSizeChange = (size) => {
  createdPageSize.value = size
  loadCreatedActivities()
}

const handleCreatedCurrentChange = (page) => {
  createdPage.value = page
  loadCreatedActivities()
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

const getEnrollmentStatusText = (status) => {
  const statusMap = {
    pending: '待审核',
    enrolled: '已报名',
    attended: '已签到',
    checkedIn: '已签到',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || status
}

const getEnrollmentStatusColor = (status) => {
  const colorMap = {
    pending: 'warning',
    enrolled: 'primary',
    attended: 'success',
    checkedIn: 'success',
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
  loadStatistics()
  loadParticipatedActivities()
})
</script>

<style scoped>
.unified-my-activities {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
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

.dialog-footer {
  text-align: right;
}

.participation-info {
  margin-top: 20px;
}

.participation-info h4 {
  margin-bottom: 15px;
  color: #333;
  font-weight: bold;
}

.feedback-section {
  margin-top: 15px;
}

.feedback-section h4 {
  margin-bottom: 10px;
  color: #333;
  font-weight: bold;
}

.feedback-section p {
  margin: 0;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  line-height: 1.6;
  color: #666;
}

.activity-description-full {
  margin-top: 20px;
}

.activity-description-full h4 {
  margin-bottom: 10px;
  color: #333;
  font-weight: bold;
}

.activity-description-full p {
  margin: 0;
  line-height: 1.6;
  color: #666;
}
</style>