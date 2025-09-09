<template>
  <div class="course-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程管理</span>
          <div class="header-actions">
            <el-button @click="showCreateDialog" type="primary" size="small">
              <el-icon><Plus /></el-icon>
              创建课程
            </el-button>
            <el-button @click="refreshCourses" type="success" size="small">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <div class="filter-section">
        <el-form :model="filterForm" inline>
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
          <el-form-item label="课程状态">
            <el-select v-model="filterForm.status" placeholder="选择状态" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="激活" value="active"></el-option>
              <el-option label="停用" value="inactive"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="filterForm.keyword" placeholder="搜索课程名称" clearable></el-input>
          </el-form-item>
          <el-form-item>
            <el-button @click="filterCourses" type="primary">筛选</el-button>
            <el-button @click="resetFilter">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 课程列表 -->
      <el-table :data="courseList" v-loading="loading" stripe>
        <el-table-column prop="courseId" label="课程ID" width="80"></el-table-column>
        <el-table-column prop="name" label="课程名称" width="150"></el-table-column>
        <el-table-column prop="courseType" label="类型" width="100">
          <template #default="scope">
            {{ getTypeText(scope.row.courseType) }}
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="scope">
            {{ getDifficultyText(scope.row.difficulty) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="80">
          <template #default="scope">
            {{ scope.row.duration }}分钟
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="容量" width="80"></el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 'active' ? '激活' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <div class="action-buttons">
              <el-button @click="editCourse(scope.row)" type="primary" size="small">
                编辑
              </el-button>
              <el-button @click="manageSchedules(scope.row)" type="warning" size="small">
                排课
              </el-button>
              <el-button 
                @click="toggleCourseStatus(scope.row)" 
                :type="scope.row.status === 'active' ? 'danger' : 'success'" 
                size="small"
              >
                {{ scope.row.status === 'active' ? '停用' : '激活' }}
              </el-button>
              <el-button @click="deleteCourse(scope.row)" type="danger" size="small">
                删除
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
    
    <!-- 创建/编辑课程对话框 -->
    <el-dialog 
      v-model="courseDialogVisible" 
      :title="isEdit ? '编辑课程' : '创建课程'" 
      width="600px"
    >
      <el-form :model="courseForm" :rules="courseRules" ref="courseFormRef" label-width="100px">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="courseForm.name" placeholder="请输入课程名称"></el-input>
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input 
            v-model="courseForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入课程描述"
          ></el-input>
        </el-form-item>
        <el-form-item label="教练ID" prop="instructorId">
          <el-input-number v-model="courseForm.instructorId" :min="1" placeholder="请输入教练ID"></el-input-number>
        </el-form-item>
        <el-form-item label="上课地点" prop="location">
          <el-input v-model="courseForm.location" placeholder="请输入上课地点"></el-input>
        </el-form-item>
        <el-form-item label="课程容量" prop="capacity">
          <el-input-number v-model="courseForm.capacity" :min="1" :max="100"></el-input-number>
        </el-form-item>
        <el-form-item label="课程价格" prop="price">
          <el-input-number v-model="courseForm.price" :min="0" :precision="2" :step="10"></el-input-number>
        </el-form-item>
        <el-form-item label="课程类型" prop="courseType">
          <el-select v-model="courseForm.courseType" placeholder="选择课程类型">
            <el-option label="健身" value="fitness"></el-option>
            <el-option label="瑜伽" value="yoga"></el-option>
            <el-option label="舞蹈" value="dance"></el-option>
            <el-option label="武术" value="martial_arts"></el-option>
            <el-option label="游泳" value="swimming"></el-option>
            <el-option label="其他" value="other"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="难度等级" prop="difficulty">
          <el-select v-model="courseForm.difficulty" placeholder="选择难度等级">
            <el-option label="初级" value="beginner"></el-option>
            <el-option label="中级" value="intermediate"></el-option>
            <el-option label="高级" value="advanced"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="课程时长" prop="duration">
          <el-input-number v-model="courseForm.duration" :min="15" :max="180" :step="15"></el-input-number>
          <span style="margin-left: 10px;">分钟</span>
        </el-form-item>
        <el-form-item label="课程要求">
          <el-input 
            v-model="courseForm.requirements" 
            type="textarea" 
            :rows="2" 
            placeholder="请输入课程要求"
          ></el-input>
        </el-form-item>
        <el-form-item label="积分奖励">
          <el-input-number v-model="courseForm.pointsReward" :min="0" :max="100"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="courseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitCourse">{{ isEdit ? '更新' : '创建' }}</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 排课管理对话框 -->
    <el-dialog v-model="scheduleDialogVisible" title="排课管理" width="90%">
      <course-schedule-management 
        v-if="scheduleDialogVisible" 
        :course-id="selectedCourse?.courseId"
        :course-info="selectedCourse"
      />
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put, del } from '@/net'
import { Plus, Refresh } from '@element-plus/icons-vue'
import CourseScheduleManagement from './CourseScheduleManagement.vue'

export default {
  name: 'CourseManagement',
  components: {
    Plus,
    Refresh,
    CourseScheduleManagement
  },
  setup() {
    const loading = ref(false)
    const courseList = ref([])
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const courseDialogVisible = ref(false)
    const scheduleDialogVisible = ref(false)
    const isEdit = ref(false)
    const selectedCourse = ref(null)
    const courseFormRef = ref(null)
    
    const filterForm = reactive({
      courseType: '',
      status: '',
      keyword: ''
    })
    
    const courseForm = reactive({
      courseId: null,
      name: '',
      description: '',
      instructorId: null,
      location: '',
      capacity: 20,
      price: 0,
      courseType: '',
      difficulty: 'beginner',
      duration: 60,
      requirements: '',
      pointsReward: 0
    })
    
    const courseRules = {
      name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
      description: [{ required: true, message: '请输入课程描述', trigger: 'blur' }],
      instructorId: [{ required: true, message: '请输入教练ID', trigger: 'blur' }],
      location: [{ required: true, message: '请输入上课地点', trigger: 'blur' }],
      capacity: [{ required: true, message: '请输入课程容量', trigger: 'blur' }],
      price: [{ required: true, message: '请输入课程价格', trigger: 'blur' }],
      courseType: [{ required: true, message: '请选择课程类型', trigger: 'change' }],
      difficulty: [{ required: true, message: '请选择难度等级', trigger: 'change' }],
      duration: [{ required: true, message: '请输入课程时长', trigger: 'blur' }]
    }
    
    // 获取课程列表
    const fetchCourses = () => {
      loading.value = true
      const params = {
        page: currentPage.value,
        size: pageSize.value,
        ...filterForm
      }
      
      get('/api/courses', params,
        (data) => {
          courseList.value = data.courses || []
          total.value = data.total || 0
          loading.value = false
        },
        (error) => {
          ElMessage.error('获取课程列表失败')
          loading.value = false
        }
      )
    }
    
    // 筛选课程
    const filterCourses = () => {
      currentPage.value = 1
      fetchCourses()
    }
    
    // 重置筛选
    const resetFilter = () => {
      Object.keys(filterForm).forEach(key => {
        filterForm[key] = ''
      })
      currentPage.value = 1
      fetchCourses()
    }
    
    // 刷新课程
    const refreshCourses = () => {
      fetchCourses()
    }
    
    // 显示创建对话框
    const showCreateDialog = () => {
      isEdit.value = false
      resetCourseForm()
      courseDialogVisible.value = true
    }
    
    // 编辑课程
    const editCourse = (course) => {
      isEdit.value = true
      Object.keys(courseForm).forEach(key => {
        courseForm[key] = course[key]
      })
      courseDialogVisible.value = true
    }
    
    // 重置课程表单
    const resetCourseForm = () => {
      Object.keys(courseForm).forEach(key => {
        if (key === 'capacity') {
          courseForm[key] = 20
        } else if (key === 'price' || key === 'pointsReward') {
          courseForm[key] = 0
        } else if (key === 'difficultyLevel') {
          courseForm[key] = 'beginner'
        } else if (key === 'duration') {
          courseForm[key] = 60
        } else {
          courseForm[key] = key === 'instructorId' ? null : ''
        }
      })
    }
    
    // 提交课程
    const submitCourse = () => {
      courseFormRef.value.validate((valid) => {
        if (valid) {
          const url = isEdit.value ? `/api/courses/${courseForm.courseId}` : '/api/courses'
          const method = isEdit.value ? put : post
          
          method(url, courseForm,
            (data) => {
              ElMessage.success(isEdit.value ? '更新课程成功' : '创建课程成功')
              courseDialogVisible.value = false
              fetchCourses()
            },
            (error) => {
              ElMessage.error(error.message || (isEdit.value ? '更新课程失败' : '创建课程失败'))
            }
          )
        }
      })
    }
    
    // 切换课程状态
    const toggleCourseStatus = (course) => {
      const newStatus = course.status === 'active' ? 'inactive' : 'active'
      const action = newStatus === 'active' ? '激活' : '停用'
      
      ElMessageBox.confirm(`确认${action}课程「${course.courseName}」吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const url = newStatus === 'active' 
          ? `/api/courses/${course.courseId}/activate`
          : `/api/courses/${course.courseId}/deactivate`
        
        put(url, {},
          (data) => {
            ElMessage.success(`${action}课程成功`)
            fetchCourses()
          },
          (error) => {
            ElMessage.error(error.message || `${action}课程失败`)
          }
        )
      })
    }
    
    // 删除课程
    const deleteCourse = (course) => {
      ElMessageBox.confirm(`确认删除课程「${course.courseName}」吗？此操作不可恢复！`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        del(`/api/courses/${course.courseId}`,
          (data) => {
            ElMessage.success('删除课程成功')
            fetchCourses()
          },
          (error) => {
            ElMessage.error(error.message || '删除课程失败')
          }
        )
      })
    }
    
    // 管理排课
    const manageSchedules = (course) => {
      selectedCourse.value = course
      scheduleDialogVisible.value = true
    }
    
    // 获取类型文本
    const getTypeText = (type) => {
      const typeMap = {
        fitness: '健身',
        yoga: '瑜伽',
        dance: '舞蹈',
        martial_arts: '武术',
        swimming: '游泳',
        other: '其他'
      }
      return typeMap[type] || type
    }
    
    // 获取难度文本
    const getDifficultyText = (level) => {
      const levelMap = {
        beginner: '初级',
        intermediate: '中级',
        advanced: '高级'
      }
      return levelMap[level] || level
    }
    
    // 分页处理
    const handleSizeChange = (val) => {
      pageSize.value = val
      currentPage.value = 1
      fetchCourses()
    }
    
    const handleCurrentChange = (val) => {
      currentPage.value = val
      fetchCourses()
    }
    
    onMounted(() => {
      fetchCourses()
    })
    
    return {
      loading,
      courseList,
      currentPage,
      pageSize,
      total,
      filterForm,
      courseDialogVisible,
      scheduleDialogVisible,
      isEdit,
      selectedCourse,
      courseForm,
      courseRules,
      courseFormRef,
      fetchCourses,
      filterCourses,
      resetFilter,
      refreshCourses,
      showCreateDialog,
      editCourse,
      submitCourse,
      toggleCourseStatus,
      deleteCourse,
      manageSchedules,
      getTypeText,
      getDifficultyText,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.course-management {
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