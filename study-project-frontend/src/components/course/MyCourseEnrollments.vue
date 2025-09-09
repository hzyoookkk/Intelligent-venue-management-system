<template>
  <div class="my-course-enrollments">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的课程报名</span>
          <div class="header-actions">
            <el-button @click="refreshEnrollments" type="success" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
          <el-form-item label="报名状态">
            <el-select v-model="filterForm.enrollmentStatus" placeholder="选择状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="已报名" value="enrolled"></el-option>
              <el-option label="已签到" value="checked_in"></el-option>
              <el-option label="已完成" value="completed"></el-option>
              <el-option label="已取消" value="cancelled"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="课程类型">
            <el-select v-model="filterForm.courseType" placeholder="选择类型" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="健身" value="fitness"></el-option>
              <el-option label="瑜伽" value="yoga"></el-option>
              <el-option label="舞蹈" value="dance"></el-option>
              <el-option label="武术" value="martial_arts"></el-option>
              <el-option label="游泳" value="swimming"></el-option>
              <el-option label="其他" value="other"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-select v-model="filterForm.timeRange" placeholder="选择时间" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="即将上课" value="upcoming"></el-option>
              <el-option label="历史课程" value="past"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="filterEnrollments" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 报名列表 -->
      <el-table :data="enrollmentList" v-loading="loading" stripe>
        <el-table-column prop="courseName" label="课程名称" min-width="150"></el-table-column>
        <el-table-column prop="instructorName" label="教练" width="100"></el-table-column>
        <el-table-column label="上课时间" width="180">
          <template #default="scope">
            {{ formatScheduleTime(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="120"></el-table-column>
        <el-table-column prop="enrollmentStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusColor(scope.row.enrollmentStatus)" size="small">
              {{ getStatusText(scope.row.enrollmentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="enrollmentTime" label="报名时间" width="150">
          <template #default="scope">
            {{ formatDateTime(scope.row.enrollmentTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <div class="action-buttons">
              <el-button 
                v-if="canCheckIn(scope.row)" 
                @click="checkIn(scope.row)" 
                type="warning" 
                size="small"
              >
                签到
              </el-button>
              <el-button 
                v-if="canCancel(scope.row)" 
                @click="cancelEnrollment(scope.row)" 
                type="danger" 
                size="small"
              >
                取消报名
              </el-button>
              <el-button 
                v-if="canComplete(scope.row)" 
                @click="completeCourse(scope.row)" 
                type="primary" 
                size="small"
              >
                完成课程
              </el-button>
              <el-button 
                v-if="canReview(scope.row)" 
                @click="showReviewDialog(scope.row)" 
                type="success" 
                size="small"
              >
                评价
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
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
    </el-card>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="reviewDialogVisible" title="课程评价" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :max="5" show-text></el-rate>
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input 
            v-model="reviewForm.reviewContent" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入您的评价"
          ></el-input>
        </el-form-item>
        <el-form-item label="评价标签">
          <el-input v-model="reviewForm.tags" placeholder="用逗号分隔多个标签"></el-input>
        </el-form-item>
        <el-form-item label="匿名评价">
          <el-switch v-model="reviewForm.isAnonymous"></el-switch>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="reviewDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReview">提交评价</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put } from '@/net'
import { Refresh } from '@element-plus/icons-vue'

export default {
  name: 'MyCourseEnrollments',
  components: {
    Refresh
  },
  setup() {
    const loading = ref(false)
    const enrollmentList = ref([])
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const reviewDialogVisible = ref(false)
    const selectedEnrollment = ref(null)
    
    const filterForm = reactive({
      enrollmentStatus: '',
      courseType: '',
      timeRange: ''
    })
    
    const reviewForm = reactive({
      rating: 5,
      reviewContent: '',
      tags: '',
      isAnonymous: false
    })
    
    // 获取报名列表
    const fetchEnrollments = () => {
      loading.value = true
      const params = {
        page: currentPage.value,
        size: pageSize.value,
        ...filterForm
      }
      
      get('/api/courses/my-enrollments', params,
        (data) => {
          enrollmentList.value = data.enrollments || []
          total.value = data.total || 0
          loading.value = false
        },
        (error) => {
          ElMessage.error('获取报名列表失败')
          loading.value = false
        }
      )
    }
    
    // 筛选报名
    const filterEnrollments = () => {
      currentPage.value = 1
      fetchEnrollments()
    }
    
    // 重置筛选
    const resetFilter = () => {
      Object.keys(filterForm).forEach(key => {
        filterForm[key] = ''
      })
      currentPage.value = 1
      fetchEnrollments()
    }
    
    // 刷新报名
    const refreshEnrollments = () => {
      fetchEnrollments()
    }
    
    // 签到
    const checkIn = (enrollment) => {
      ElMessageBox.confirm('确认签到吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        post(`/api/courses/enrollments/${enrollment.enrollmentId}/checkin`, {},
          (data) => {
            ElMessage.success('签到成功')
            fetchEnrollments()
          },
          (error) => {
            ElMessage.error(error.message || '签到失败')
          }
        )
      })
    }
    
    // 取消报名
    const cancelEnrollment = (enrollment) => {
      ElMessageBox.prompt('请输入取消原因', '取消报名', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /.+/,
        inputErrorMessage: '请输入取消原因'
      }).then(({ value }) => {
        post(`/api/courses/enrollments/${enrollment.enrollmentId}/cancel`, {
          reason: value
        },
          (data) => {
            ElMessage.success('取消报名成功')
            fetchEnrollments()
          },
          (error) => {
            ElMessage.error(error.message || '取消报名失败')
          }
        )
      })
    }
    
    // 显示评价对话框
    const showReviewDialog = (enrollment) => {
      selectedEnrollment.value = enrollment
      // 重置表单
      reviewForm.rating = 5
      reviewForm.reviewContent = ''
      reviewForm.tags = ''
      reviewForm.isAnonymous = false
      reviewDialogVisible.value = true
    }
    
    // 完成课程
    const completeCourse = (enrollment) => {
      ElMessageBox.confirm(
        '确认完成此课程吗？完成后将获得积分奖励。',
        '完成课程',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'info'
        }
      ).then(() => {
        post(`/api/courses/enrollments/${enrollment.enrollmentId}/complete`, {},
          (data) => {
            ElMessage.success('课程完成成功，积分已发放')
            fetchEnrollments()
          },
          (error) => {
            ElMessage.error(error.message || '完成课程失败')
          }
        )
      })
    }

    // 提交评价
    const submitReview = () => {
      if (!reviewForm.rating) {
        ElMessage.warning('请选择评分')
        return
      }
      
      const reviewData = {
        enrollmentId: selectedEnrollment.value.enrollmentId,
        rating: reviewForm.rating,
        reviewContent: reviewForm.reviewContent,
        tags: reviewForm.tags,
        isAnonymous: reviewForm.isAnonymous ? 1 : 0
      }
      
      post('/api/courses/reviews', reviewData,
        (data) => {
          ElMessage.success('评价提交成功')
          reviewDialogVisible.value = false
          fetchEnrollments()
        },
        (error) => {
          ElMessage.error(error.message || '评价提交失败')
        }
      )
    }
    
    // 判断是否可以签到
    const canCheckIn = (enrollment) => {
      if (enrollment.enrollmentStatus !== 'enrolled') return false
      
      // 检查是否在签到时间范围内（开课前30分钟到开课后30分钟）
      const scheduleDateTime = new Date(`${enrollment.date} ${enrollment.startTime}`)
      const now = new Date()
      const timeDiff = now.getTime() - scheduleDateTime.getTime()
      
      return timeDiff >= -30 * 60 * 1000 && timeDiff <= 30 * 60 * 1000
    }

    // 判断是否可以取消报名
    const canCancel = (enrollment) => {
      if (enrollment.enrollmentStatus !== 'enrolled') return false
      
      // 开课前2小时可以取消
      const scheduleDateTime = new Date(`${enrollment.date} ${enrollment.startTime}`)
      const now = new Date()
      const timeDiff = scheduleDateTime.getTime() - now.getTime()
      
      return timeDiff > 2 * 60 * 60 * 1000
    }
    
    // 判断是否可以完成课程
    const canComplete = (enrollment) => {
      return enrollment.enrollmentStatus === 'checked_in'
    }

    // 判断是否可以评价
    const canReview = (enrollment) => {
      return enrollment.enrollmentStatus === 'completed'
    }
    
    // 获取状态文本
    const getStatusText = (status) => {
      const statusMap = {
        enrolled: '已报名',
        checked_in: '已签到',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || status
    }
    
    // 获取状态颜色
    const getStatusColor = (status) => {
      const colorMap = {
        enrolled: 'primary',
        checked_in: 'warning',
        completed: 'success',
        cancelled: 'danger'
      }
      return colorMap[status] || ''
    }
    
    // 格式化排课时间
    const formatScheduleTime = (enrollment) => {
      if (!enrollment.date || !enrollment.startTime) return ''
      const date = new Date(enrollment.date)
      const dateStr = date.toLocaleDateString('zh-CN')
      const timeStr = enrollment.startTime.substring(0, 5)
      return `${dateStr} ${timeStr}`
    }
    
    // 格式化日期时间
    const formatDateTime = (dateTimeStr) => {
      if (!dateTimeStr) return ''
      const date = new Date(dateTimeStr)
      return date.toLocaleString('zh-CN')
    }
    
    // 分页处理
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      fetchEnrollments()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchEnrollments()
    }
    
    onMounted(() => {
      fetchEnrollments()
    })
    
    return {
      loading,
      enrollmentList,
      currentPage,
      pageSize,
      total,
      filterForm,
      reviewDialogVisible,
      reviewForm,
      fetchEnrollments,
      filterEnrollments,
      resetFilter,
      refreshEnrollments,
      checkIn,
      cancelEnrollment,
      showReviewDialog,
      submitReview,
      canCheckIn,
      canCancel,
      canComplete,
      canReview,
      completeCourse,
      getStatusText,
      getStatusColor,
      formatScheduleTime,
      formatDateTime,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.my-course-enrollments {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.action-buttons {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>