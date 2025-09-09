<template>
  <div class="course-schedule-management">
    <div class="schedule-header">
      <h3>{{ courseInfo?.courseName }} - 排课管理</h3>
      <el-button @click="showCreateDialog" type="primary" size="small">
        <el-icon><Plus /></el-icon>
        新增排课
      </el-button>
    </div>
    
    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-form :model="filterForm" inline>
        <el-form-item label="排课状态">
          <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="已排课" value="scheduled"></el-option>
            <el-option label="进行中" value="ongoing"></el-option>
            <el-option label="已完成" value="completed"></el-option>
            <el-option label="已取消" value="cancelled"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button @click="filterSchedules" type="primary">筛选</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 排课列表 -->
    <el-table :data="scheduleList" v-loading="loading" stripe>
      <el-table-column prop="scheduleId" label="排课ID" width="80"></el-table-column>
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
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <div class="action-buttons">
            <el-button @click="editSchedule(scope.row)" type="primary" size="small">
              编辑
            </el-button>
            <el-button 
              v-if="scope.row.status === 'scheduled'"
              @click="cancelSchedule(scope.row)" 
              type="danger" 
              size="small"
            >
              取消
            </el-button>
            <el-button @click="deleteSchedule(scope.row)" type="danger" size="small">
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 创建/编辑排课对话框 -->
    <el-dialog 
      v-model="scheduleDialogVisible" 
      :title="isEdit ? '编辑排课' : '新增排课'" 
      width="500px"
    >
      <el-form :model="scheduleForm" :rules="scheduleRules" ref="scheduleFormRef" label-width="100px">
        <el-form-item label="上课日期" prop="scheduleDate">
          <el-date-picker
            v-model="scheduleForm.scheduleDate"
            type="date"
            placeholder="选择上课日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker
            v-model="scheduleForm.startTime"
            format="HH:mm"
            value-format="HH:mm:ss"
            placeholder="选择开始时间"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker
            v-model="scheduleForm.endTime"
            format="HH:mm"
            value-format="HH:mm:ss"
            placeholder="选择结束时间"
          />
        </el-form-item>
        <el-form-item label="教练姓名" prop="instructorName">
          <el-input v-model="scheduleForm.instructorName" placeholder="请输入教练姓名"></el-input>
        </el-form-item>
        <el-form-item label="上课地点" prop="location">
          <el-input v-model="scheduleForm.location" placeholder="请输入上课地点"></el-input>
        </el-form-item>
        <el-form-item label="课程容量" prop="capacity">
          <el-input-number v-model="scheduleForm.capacity" :min="1" :max="100"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="scheduleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitSchedule">{{ isEdit ? '更新' : '创建' }}</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put, del } from '@/net'
import { Plus } from '@element-plus/icons-vue'

export default {
  name: 'CourseScheduleManagement',
  components: {
    Plus
  },
  props: {
    courseId: {
      type: [Number, String],
      required: true
    },
    courseInfo: {
      type: Object,
      default: () => ({})
    }
  },
  setup(props) {
    const loading = ref(false)
    const scheduleList = ref([])
    const scheduleDialogVisible = ref(false)
    const isEdit = ref(false)
    const scheduleFormRef = ref(null)
    const dateRange = ref([])
    
    const filterForm = reactive({
      status: '',
      startDate: '',
      endDate: ''
    })
    
    const scheduleForm = reactive({
      scheduleId: null,
      courseId: props.courseId,
      courseName: '',
      scheduleDate: '',
      startTime: '',
      endTime: '',
      instructorName: '',
      location: '',
      capacity: 20
    })
    
    const scheduleRules = {
      scheduleDate: [{ required: true, message: '请选择上课日期', trigger: 'change' }],
      startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
      endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
      instructorName: [{ required: true, message: '请输入教练姓名', trigger: 'blur' }],
      location: [{ required: true, message: '请输入上课地点', trigger: 'blur' }],
      capacity: [{ required: true, message: '请输入课程容量', trigger: 'blur' }]
    }
    
    // 获取排课列表
    const fetchSchedules = () => {
      loading.value = true
      const params = {
        ...filterForm
      }
      
      get(`/api/courses/${props.courseId}/schedules`, params,
        (data) => {
          scheduleList.value = data.schedules || []
          loading.value = false
        },
        (error) => {
          ElMessage.error('获取排课列表失败')
          loading.value = false
        }
      )
    }
    
    // 筛选排课
    const filterSchedules = () => {
      fetchSchedules()
    }
    
    // 重置筛选
    const resetFilter = () => {
      Object.keys(filterForm).forEach(key => {
        filterForm[key] = ''
      })
      dateRange.value = []
      fetchSchedules()
    }
    
    // 处理日期范围变化
    const handleDateRangeChange = (dates) => {
      if (dates && dates.length === 2) {
        filterForm.startDate = dates[0]
        filterForm.endDate = dates[1]
      } else {
        filterForm.startDate = ''
        filterForm.endDate = ''
      }
    }
    
    // 显示创建对话框
    const showCreateDialog = () => {
      isEdit.value = false
      resetScheduleForm()
      scheduleDialogVisible.value = true
    }
    
    // 编辑排课
    const editSchedule = (schedule) => {
      isEdit.value = true
      Object.keys(scheduleForm).forEach(key => {
        scheduleForm[key] = schedule[key]
      })
      scheduleDialogVisible.value = true
    }
    
    // 重置排课表单
    const resetScheduleForm = () => {
      Object.keys(scheduleForm).forEach(key => {
        if (key === 'courseId') {
          scheduleForm[key] = props.courseId
        } else if (key === 'courseName') {
          scheduleForm[key] = props.courseInfo?.courseName || ''
        } else if (key === 'capacity') {
          scheduleForm[key] = props.courseInfo?.capacity || 20
        } else if (key === 'location') {
          scheduleForm[key] = props.courseInfo?.location || ''
        } else {
          scheduleForm[key] = key === 'scheduleId' ? null : ''
        }
      })
    }
    
    // 提交排课
    const submitSchedule = () => {
      scheduleFormRef.value.validate((valid) => {
        if (valid) {
          // 验证时间逻辑
          if (scheduleForm.startTime >= scheduleForm.endTime) {
            ElMessage.warning('结束时间必须晚于开始时间')
            return
          }
          
          const url = isEdit.value 
            ? `/api/courses/schedules/${scheduleForm.scheduleId}`
            : '/api/courses/schedules'
          const method = isEdit.value ? put : post
          
          method(url, scheduleForm,
            (data) => {
              ElMessage.success(isEdit.value ? '更新排课成功' : '创建排课成功')
              scheduleDialogVisible.value = false
              fetchSchedules()
            },
            (error) => {
              ElMessage.error(error.message || (isEdit.value ? '更新排课失败' : '创建排课失败'))
            }
          )
        }
      })
    }
    
    // 取消排课
    const cancelSchedule = (schedule) => {
      ElMessageBox.prompt('请输入取消原因', '取消排课', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /.+/,
        inputErrorMessage: '请输入取消原因'
      }).then(({ value }) => {
        put(`/api/courses/schedules/${schedule.scheduleId}/cancel`, {
          cancellationReason: value
        },
          (data) => {
            ElMessage.success('取消排课成功')
            fetchSchedules()
          },
          (error) => {
            ElMessage.error(error.message || '取消排课失败')
          }
        )
      })
    }
    
    // 删除排课
    const deleteSchedule = (schedule) => {
      ElMessageBox.confirm(`确认删除该排课吗？此操作不可恢复！`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        del(`/api/courses/schedules/${schedule.scheduleId}`,
          (data) => {
            ElMessage.success('删除排课成功')
            fetchSchedules()
          },
          (error) => {
            ElMessage.error(error.message || '删除排课失败')
          }
        )
      })
    }
    
    // 禁用过去的日期
    const disabledDate = (time) => {
      return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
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
    
    onMounted(() => {
      fetchSchedules()
    })
    
    return {
      loading,
      scheduleList,
      scheduleDialogVisible,
      isEdit,
      scheduleFormRef,
      dateRange,
      filterForm,
      scheduleForm,
      scheduleRules,
      fetchSchedules,
      filterSchedules,
      resetFilter,
      handleDateRangeChange,
      showCreateDialog,
      editSchedule,
      submitSchedule,
      cancelSchedule,
      deleteSchedule,
      disabledDate,
      getStatusText,
      getStatusColor,
      formatDate,
      formatTime
    }
  }
}
</script>

<style scoped>
.course-schedule-management {
  padding: 20px;
}

.schedule-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.schedule-header h3 {
  margin: 0;
  color: #303133;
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

.full {
  color: #f56c6c;
  font-weight: bold;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>