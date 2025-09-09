<template>
  <div class="unified-activity-participation">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>活动参与</span>
          <div class="header-actions">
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
              <el-option label="已发布" value="published"></el-option>
              <el-option label="进行中" value="ongoing"></el-option>
              <el-option label="已完成" value="completed"></el-option>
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
          <el-form-item label="参与状态">
            <el-select v-model="filterForm.enrollmentStatus" placeholder="参与状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="未报名" value="not_enrolled"></el-option>
              <el-option label="已报名" value="enrolled"></el-option>
              <el-option label="已签到" value="attended"></el-option>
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
      <div class="activity-grid">
        <div v-for="activity in activityList" :key="activity.eventId" class="activity-card">
          <el-card shadow="hover" class="activity-item">
            <div class="activity-image" v-if="activity.imageUrl">
              <img :src="activity.imageUrl" :alt="activity.name" />
            </div>
            <div class="activity-content">
              <div class="activity-header">
                <h3 class="activity-title">{{ activity.name }}</h3>
                <div class="activity-badges">
                  <el-tag :type="getStatusColor(activity.status)" size="small">
                    {{ getStatusText(activity.status) }}
                  </el-tag>
                  <el-tag v-if="activity.pointsReward > 0" type="success" size="small">
                    {{ activity.pointsReward }} 积分
                  </el-tag>
                </div>
              </div>
              
              <div class="activity-info">
                <div class="info-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ formatDate(activity.startTime) }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ activity.location }}</span>
                </div>
                <div class="info-item">
                  <el-icon><User /></el-icon>
                  <span>{{ activity.currentEnrollments || 0 }}/{{ activity.maxParticipants || '∞' }} 人</span>
                </div>
                <div class="info-item" v-if="activity.registrationFee > 0">
                  <el-icon><Money /></el-icon>
                  <span>{{ activity.registrationFee }} 元</span>
                </div>
              </div>
              
              <div class="activity-description">
                <p>{{ activity.description }}</p>
              </div>
              
              <div class="activity-actions">
                <el-button @click="viewDetail(activity)" size="small">查看详情</el-button>
                <el-button 
                  v-if="!isEnrolled(activity)"
                  @click="enrollActivity(activity)" 
                  type="primary" 
                  size="small"
                  :disabled="!canEnroll(activity)"
                >
                  {{ getEnrollButtonText(activity) }}
                </el-button>
                <el-button 
                  v-else-if="canCancelEnrollment(activity)"
                  @click="cancelEnrollment(activity)" 
                  type="danger" 
                  size="small"
                >
                  取消报名
                </el-button>
                <!-- 签到按钮 -->
                <el-button 
                  v-if="shouldShowCheckInButton(activity)"
                  @click="checkIn(activity)" 
                  type="success" 
                  size="small"
                  :disabled="!canCheckIn(activity)"
                  :title="getCheckInButtonTooltip(activity)"
                >
                  {{ getCheckInButtonText(activity) }}
                </el-button>
                <!-- 完成活动按钮 -->
                <el-button 
                  v-else-if="shouldShowCompleteButton(activity)"
                  @click="completeActivity(activity)" 
                  type="primary" 
                  size="small"
                  :disabled="!canComplete(activity)"
                  :title="getCompleteButtonTooltip(activity)"
                >
                  {{ getCompleteButtonText(activity) }}
                </el-button>
                <el-button 
                  v-else-if="canRate(activity)"
                  @click="rateActivity(activity)" 
                  type="warning" 
                  size="small"
                >
                  评价
                </el-button>
                <span v-else class="enrollment-status">
                  {{ getEnrollmentStatusText(activity) }}
                </span>
              </div>
            </div>
          </el-card>
        </div>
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
    
    <!-- 活动详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="活动详情" width="60%">
      <div v-if="selectedActivity">
        <div class="detail-image" v-if="selectedActivity.imageUrl">
          <img :src="selectedActivity.imageUrl" :alt="selectedActivity.name" />
        </div>
        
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
          <el-descriptions-item label="需要审核">{{ selectedActivity.requiresApproval ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="活动状态">
            <el-tag :type="getStatusColor(selectedActivity.status)" size="small">
              {{ getStatusText(selectedActivity.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="我的状态">
            <el-tag :type="getEnrollmentStatusColor(selectedActivity)" size="small">
              {{ getEnrollmentStatusText(selectedActivity) }}
            </el-tag>
          </el-descriptions-item>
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
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button 
            v-if="!isEnrolled(selectedActivity)"
            @click="enrollActivity(selectedActivity)" 
            type="primary"
            :disabled="!canEnroll(selectedActivity)"
          >
            {{ getEnrollButtonText(selectedActivity) }}
          </el-button>
          <el-button 
            v-else-if="canCancelEnrollment(selectedActivity)"
            @click="cancelEnrollment(selectedActivity)" 
            type="danger"
          >
            取消报名
          </el-button>
          <!-- 签到按钮 -->
          <el-button 
            v-if="shouldShowCheckInButton(selectedActivity)"
            @click="checkIn(selectedActivity)" 
            type="success"
            :disabled="!canCheckIn(selectedActivity)"
            :title="getCheckInButtonTooltip(selectedActivity)"
          >
            {{ getCheckInButtonText(selectedActivity) }}
          </el-button>
          <!-- 完成活动按钮 -->
          <el-button 
            v-else-if="shouldShowCompleteButton(selectedActivity)"
            @click="completeActivity(selectedActivity)" 
            type="primary"
            :disabled="!canComplete(selectedActivity)"
            :title="getCompleteButtonTooltip(selectedActivity)"
          >
            {{ getCompleteButtonText(selectedActivity) }}
          </el-button>
          <el-button 
            v-else-if="canRate(selectedActivity)"
            @click="rateActivity(selectedActivity)" 
            type="warning"
          >
            评价
          </el-button>
        </div>
      </template>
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
import { Refresh, Calendar, Location, User, Money } from '@element-plus/icons-vue'
import { get, post, put } from '@/net'

const loading = ref(false)
const submittingRating = ref(false)
const activityList = ref([])
const enrollmentMap = ref(new Map()) // 存储用户的报名状态
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const detailDialogVisible = ref(false)
const ratingDialogVisible = ref(false)
const selectedActivity = ref(null)

const filterForm = reactive({
  status: '',
  type: '',
  hasPoints: '',
  enrollmentStatus: '',
  keyword: ''
})

const ratingForm = reactive({
  rating: 5,
  feedback: ''
})

const loadActivities = () => {
  loading.value = true
  const params = {
    page: currentPage.value,
    size: pageSize.value
  }
  
  if (filterForm.status) params.status = filterForm.status
  if (filterForm.type) params.type = filterForm.type
  if (filterForm.keyword) params.keyword = filterForm.keyword
  
  // 只显示已发布的活动
  if (!params.status) {
    params.status = 'published,ongoing,completed'
  }
  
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
    
    // 积分筛选
    if (filterForm.hasPoints === 'true') {
      activityList.value = activityList.value.filter(activity => activity.pointsReward > 0)
    } else if (filterForm.hasPoints === 'false') {
      activityList.value = activityList.value.filter(activity => !activity.pointsReward || activity.pointsReward === 0)
    }
    
    // 加载用户的报名状态
    loadEnrollmentStatus()
    
    loading.value = false
  }, (message) => {
    ElMessage.error('加载活动列表失败: ' + message)
    loading.value = false
  })
}

const loadEnrollmentStatus = () => {
  // 获取用户的所有报名记录
  get('/api/event-enrollments/my', {}, (data) => {
    enrollmentMap.value.clear()
    if (Array.isArray(data)) {
      data.forEach(enrollment => {
        enrollmentMap.value.set(enrollment.eventId, enrollment)
      })
    }
    
    // 根据参与状态筛选
    if (filterForm.enrollmentStatus) {
      filterByEnrollmentStatus()
    }
  }, (message, status) => {
    if (status === 401) {
      console.warn('用户未登录，无法加载报名状态')
    } else {
      console.warn('加载报名状态失败:', message)
    }
  })
}

const filterByEnrollmentStatus = () => {
  if (filterForm.enrollmentStatus === 'not_enrolled') {
    activityList.value = activityList.value.filter(activity => !enrollmentMap.value.has(activity.eventId))
  } else if (filterForm.enrollmentStatus === 'enrolled') {
    activityList.value = activityList.value.filter(activity => {
      const enrollment = enrollmentMap.value.get(activity.eventId)
      return enrollment && enrollment.enrollmentStatus === 'enrolled'
    })
  } else if (filterForm.enrollmentStatus === 'attended') {
    activityList.value = activityList.value.filter(activity => {
      const enrollment = enrollmentMap.value.get(activity.eventId)
      return enrollment && enrollment.enrollmentStatus === 'attended'
    })
  }
}

const isEnrolled = (activity) => {
  return enrollmentMap.value.has(activity.eventId)
}

const canEnroll = (activity) => {
  if (!activity) return false
  if (isEnrolled(activity)) return false
  if (activity.status !== 'published' && activity.status !== 'ongoing') return false
  if (activity.registrationDeadline && new Date(activity.registrationDeadline) < new Date()) return false
  if (activity.maxParticipants && activity.currentEnrollments >= activity.maxParticipants) return false
  return true
}

const canCancelEnrollment = (activity) => {
  if (!activity || !isEnrolled(activity)) return false
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment) return false
  if (enrollment.enrollmentStatus !== 'enrolled') return false
  if (activity.startTime && new Date(activity.startTime) <= new Date()) return false
  return true
}

const canCheckIn = (activity) => {
  if (!activity || !isEnrolled(activity)) return false
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment || enrollment.enrollmentStatus !== 'enrolled') return false
  if (activity.status !== 'ongoing') return false
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  const checkInStartTime = new Date(startTime.getTime() - 30 * 60 * 1000) // 开始前30分钟
  return now >= checkInStartTime && now <= endTime
}

const canComplete = (activity) => {
  if (!activity || !isEnrolled(activity)) return false
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment || enrollment.enrollmentStatus !== 'checkedIn') return false
  if (activity.status !== 'ongoing') return false
  const now = new Date()
  const endTime = new Date(activity.endTime)
  return now >= endTime // 活动结束后才能完成
}

// 控制签到按钮是否显示
const shouldShowCheckInButton = (activity) => {
  if (!activity || !isEnrolled(activity)) return false
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment || enrollment.enrollmentStatus !== 'enrolled') return false
  return activity.status === 'ongoing'
}

// 控制完成按钮是否显示
const shouldShowCompleteButton = (activity) => {
  if (!activity || !isEnrolled(activity)) return false
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment || enrollment.enrollmentStatus !== 'checkedIn') return false
  return activity.status === 'ongoing'
}

// 获取签到按钮文本
const getCheckInButtonText = (activity) => {
  if (canCheckIn(activity)) {
    return '签到'
  }
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  const checkInStartTime = new Date(startTime.getTime() - 30 * 60 * 1000) // 开始前30分钟
  
  if (now < checkInStartTime) {
    const timeDiff = Math.ceil((checkInStartTime - now) / (1000 * 60)) // 分钟
    if (timeDiff > 60) {
      const hours = Math.ceil(timeDiff / 60)
      return `${hours}小时后可签到`
    }
    return `${timeDiff}分钟后可签到`
  }
  if (now > endTime) {
    return '签到已截止'
  }
  return '签到'
}

// 获取完成按钮文本
const getCompleteButtonText = (activity) => {
  if (canComplete(activity)) {
    return '完成活动'
  }
  const now = new Date()
  const endTime = new Date(activity.endTime)
  
  if (now < endTime) {
    const timeDiff = Math.ceil((endTime - now) / (1000 * 60)) // 分钟
    if (timeDiff > 60) {
      const hours = Math.ceil(timeDiff / 60)
      return `${hours}小时后可完成`
    }
    return `${timeDiff}分钟后可完成`
  }
  return '完成活动'
}

// 获取签到按钮提示
const getCheckInButtonTooltip = (activity) => {
  if (canCheckIn(activity)) {
    return '点击签到参加活动'
  }
  const now = new Date()
  const startTime = new Date(activity.startTime)
  const endTime = new Date(activity.endTime)
  const checkInStartTime = new Date(startTime.getTime() - 30 * 60 * 1000) // 开始前30分钟
  
  if (now < checkInStartTime) {
    return `签到开始时间：${formatDateTime(checkInStartTime)}`
  }
  if (now > endTime) {
    return '活动已结束，无法签到'
  }
  return '签到时间：活动开始前30分钟至活动结束'
}

// 获取完成按钮提示
const getCompleteButtonTooltip = (activity) => {
  if (canComplete(activity)) {
    return '点击完成活动'
  }
  const now = new Date()
  const endTime = new Date(activity.endTime)
  
  if (now < endTime) {
    return `活动结束时间：${formatDateTime(activity.endTime)}`
  }
  return '活动结束后可完成'
}

const canRate = (activity) => {
  if (!activity || !isEnrolled(activity)) return false
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment || enrollment.enrollmentStatus !== 'completed') return false
  if (activity.status !== 'completed') return false
  return !enrollment.rating // 还没有评价过
}

const getEnrollButtonText = (activity) => {
  if (!canEnroll(activity)) {
    if (activity.maxParticipants && activity.currentEnrollments >= activity.maxParticipants) {
      return '已满员'
    }
    if (activity.registrationDeadline && new Date(activity.registrationDeadline) < new Date()) {
      return '报名已截止'
    }
    return '无法报名'
  }
  return activity.registrationFee > 0 ? `报名 (${activity.registrationFee}元)` : '免费报名'
}

const getEnrollmentStatusText = (activity) => {
  if (!isEnrolled(activity)) return '未报名'
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment) return '未报名'
  
  switch (enrollment.enrollmentStatus) {
    case 'pending': return '待审核'
    case 'enrolled': return '已报名'
    case 'attended': return '已签到'
    case 'checkedIn': return '已签到'
    case 'completed': return '已完成'
    case 'cancelled': return '已取消'
    default: return enrollment.enrollmentStatus
  }
}

const getEnrollmentStatusColor = (activity) => {
  if (!isEnrolled(activity)) return 'info'
  const enrollment = enrollmentMap.value.get(activity.eventId)
  if (!enrollment) return 'info'
  
  switch (enrollment.enrollmentStatus) {
    case 'pending': return 'warning'
    case 'enrolled': return 'primary'
    case 'attended': return 'success'
    case 'checkedIn': return 'success'
    case 'completed': return 'primary'
    case 'cancelled': return 'danger'
    default: return 'info'
  }
}

const enrollActivity = (activity) => {
  if (!canEnroll(activity)) {
    ElMessage.warning('无法报名此活动')
    return
  }
  
  const confirmText = activity.registrationFee > 0 
    ? `确认报名此活动？需要支付 ${activity.registrationFee} 元报名费。`
    : '确认报名此活动？'
  
  ElMessageBox.confirm(confirmText, '确认报名', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    const formData = new URLSearchParams()
    formData.append('eventId', activity.eventId)
    post('/api/event-enrollments', formData, (data) => {
      ElMessage.success('报名成功')
      loadEnrollmentStatus()
      loadActivities()
    }, (message) => {
      ElMessage.error('报名失败: ' + message)
    })
  })
}

const cancelEnrollment = (activity) => {
  ElMessageBox.confirm('确认取消报名？', '取消报名', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const enrollment = enrollmentMap.value.get(activity.eventId)
    if (enrollment) {
      put(`/api/event-enrollments/${enrollment.enrollmentId}/cancel`, {}, (data) => {
        ElMessage.success('取消报名成功')
        loadEnrollmentStatus()
        loadActivities()
      }, (message) => {
        ElMessage.error('取消报名失败: ' + message)
      })
    }
  })
}

const checkIn = (activity) => {
  ElMessageBox.confirm('确认签到？', '活动签到', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    const enrollment = enrollmentMap.value.get(activity.eventId)
    if (enrollment) {
      post(`/api/event-enrollments/${enrollment.enrollmentId}/checkin`, {}, (data) => {
        ElMessage.success('签到成功！')
        if (activity.pointsReward > 0) {
          ElMessage.success(`获得 ${activity.pointsReward} 积分奖励！`)
        }
        loadEnrollmentStatus()
        loadActivities()
      }, (message) => {
        ElMessage.error('签到失败: ' + message)
      })
    }
  })
}

const completeActivity = (activity) => {
  ElMessageBox.confirm('确认完成此活动？', '完成活动', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    const enrollment = enrollmentMap.value.get(activity.eventId)
    if (enrollment) {
      post(`/api/event-enrollments/${enrollment.enrollmentId}/complete`, {}, (data) => {
        ElMessage.success('活动完成！')
        if (activity.pointsReward > 0) {
          ElMessage.success(`获得 ${activity.pointsReward} 积分奖励！`)
        }
        loadEnrollmentStatus()
        loadActivities()
      }, (message) => {
        ElMessage.error('完成活动失败: ' + message)
      })
    }
  })
}

const rateActivity = (activity) => {
  selectedActivity.value = activity
  ratingForm.rating = 5
  ratingForm.feedback = ''
  ratingDialogVisible.value = true
}

const submitRating = () => {
  if (!selectedActivity.value) return
  
  submittingRating.value = true
  const enrollment = enrollmentMap.value.get(selectedActivity.value.eventId)
  
  if (enrollment) {
    put(`/api/event-enrollments/${enrollment.enrollmentId}/rate`, {
      rating: ratingForm.rating,
      feedback: ratingForm.feedback
    }, (data) => {
      ElMessage.success('评价提交成功')
      ratingDialogVisible.value = false
      loadEnrollmentStatus()
      submittingRating.value = false
    }, (message) => {
      ElMessage.error('评价提交失败: ' + message)
      submittingRating.value = false
    })
  }
}

const viewDetail = (activity) => {
  selectedActivity.value = activity
  detailDialogVisible.value = true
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
    enrollmentStatus: '',
    keyword: ''
  })
  currentPage.value = 1
  loadActivities()
}

const refreshActivities = () => {
  loadActivities()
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
.unified-activity-participation {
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

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.activity-card {
  height: 100%;
}

.activity-item {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.activity-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 15px;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.activity-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.activity-title {
  margin: 0;
  font-size: 18px;
  font-weight: bold;
  color: #333;
  flex: 1;
  margin-right: 10px;
}

.activity-badges {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.activity-info {
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}

.info-item .el-icon {
  margin-right: 8px;
  color: #999;
}

.activity-description {
  flex: 1;
  margin-bottom: 15px;
}

.activity-description p {
  margin: 0;
  color: #666;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.enrollment-status {
  color: #999;
  font-size: 14px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}

.detail-image {
  width: 100%;
  height: 300px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 20px;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.dialog-footer {
  text-align: right;
}

.activity-description-full,
.activity-requirements,
.activity-contact {
  margin-top: 20px;
}

.activity-description-full h4,
.activity-requirements h4,
.activity-contact h4 {
  margin-bottom: 10px;
  color: #333;
  font-weight: bold;
}

.activity-description-full p,
.activity-requirements p,
.activity-contact p {
  margin: 0;
  line-height: 1.6;
  color: #666;
}
</style>