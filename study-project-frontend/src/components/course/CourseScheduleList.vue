<template>
  <div class="course-schedule-list">
    <div class="schedule-header">
      <h3>{{ courseInfo?.courseName }} - 排课安排</h3>
      <p class="course-desc">{{ courseInfo?.description }}</p>
    </div>
    
    <el-table :data="scheduleList" v-loading="loading" stripe>
      <el-table-column prop="scheduleDate" label="上课日期" width="120">
        <template #default="scope">
          {{ formatDate(scope.row.scheduleDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="100">
        <template #default="scope">
          {{ formatTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="100">
        <template #default="scope">
          {{ formatTime(scope.row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="instructorName" label="教练" width="100"></el-table-column>
      <el-table-column prop="location" label="地点" width="120"></el-table-column>
      <el-table-column prop="currentEnrollments" label="报名情况" width="120">
        <template #default="scope">
          <span :class="{ 'full': scope.row.currentEnrollments >= scope.row.capacity }">
            {{ scope.row.currentEnrollments }}/{{ scope.row.capacity }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusColor(scope.row.status)" size="small">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button 
            @click="enrollSchedule(scope.row)" 
            type="primary" 
            size="small"
            :disabled="!canEnroll(scope.row)"
          >
            {{ getEnrollButtonText(scope.row) }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div v-if="scheduleList.length === 0 && !loading" class="empty-state">
      <el-empty description="暂无排课安排" />
    </div>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { get } from '@/net'

export default {
  name: 'CourseScheduleList',
  props: {
    courseId: {
      type: [Number, String],
      required: true
    }
  },
  emits: ['enroll'],
  setup(props, { emit }) {
    const loading = ref(false)
    const scheduleList = ref([])
    const courseInfo = ref(null)
    
    // 获取排课列表
    const fetchSchedules = () => {
      if (!props.courseId) return
      
      loading.value = true
      get(`/api/courses/${props.courseId}/schedules`, {},
        (data) => {
          scheduleList.value = data.schedules || []
          courseInfo.value = data.courseInfo
          loading.value = false
        },
        (error) => {
          ElMessage.error('获取排课信息失败')
          loading.value = false
        }
      )
    }
    
    // 报名排课
    const enrollSchedule = (schedule) => {
      if (!canEnroll(schedule)) {
        return
      }
      
      emit('enroll', schedule.scheduleId)
    }
    
    // 判断是否可以报名
    const canEnroll = (schedule) => {
      if (schedule.status !== 'scheduled') return false
      if (schedule.currentEnrollments >= schedule.capacity) return false
      
      // 检查是否已过报名时间（开课前30分钟停止报名）
      const scheduleDateTime = new Date(`${schedule.scheduleDate} ${schedule.startTime}`)
      const now = new Date()
      const timeDiff = scheduleDateTime.getTime() - now.getTime()
      return timeDiff > 30 * 60 * 1000 // 30分钟
    }
    
    // 获取报名按钮文本
    const getEnrollButtonText = (schedule) => {
      if (schedule.status !== 'scheduled') return '不可报名'
      if (schedule.currentEnrollments >= schedule.capacity) return '已满员'
      
      const scheduleDateTime = new Date(`${schedule.scheduleDate} ${schedule.startTime}`)
      const now = new Date()
      const timeDiff = scheduleDateTime.getTime() - now.getTime()
      
      if (timeDiff <= 30 * 60 * 1000) return '已截止'
      return '立即报名'
    }
    
    // 获取状态文本
    const getStatusText = (status) => {
      const statusMap = {
        scheduled: '已排课',
        ongoing: '进行中',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || status
    }
    
    // 获取状态颜色
    const getStatusColor = (status) => {
      const colorMap = {
        scheduled: 'primary',
        ongoing: 'warning',
        completed: 'success',
        cancelled: 'danger'
      }
      return colorMap[status] || ''
    }
    
    // 格式化日期
    const formatDate = (dateStr) => {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
      })
    }
    
    // 格式化时间
    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      return timeStr.substring(0, 5) // 只显示 HH:MM
    }
    
    // 监听courseId变化
    watch(() => props.courseId, () => {
      fetchSchedules()
    }, { immediate: true })
    
    onMounted(() => {
      fetchSchedules()
    })
    
    return {
      loading,
      scheduleList,
      courseInfo,
      enrollSchedule,
      canEnroll,
      getEnrollButtonText,
      getStatusText,
      getStatusColor,
      formatDate,
      formatTime
    }
  }
}
</script>

<style scoped>
.course-schedule-list {
  padding: 20px;
}

.schedule-header {
  margin-bottom: 20px;
}

.schedule-header h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.course-desc {
  color: #606266;
  font-size: 14px;
  margin: 0;
}

.full {
  color: #f56c6c;
  font-weight: bold;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}
</style>