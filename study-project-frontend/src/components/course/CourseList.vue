<template>
  <div class="course-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程列表</span>
          <div class="header-actions">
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
          <el-form-item label="难度等级">
            <el-select v-model="filterForm.difficulty" placeholder="选择难度" clearable>
              <el-option label="全部" value=""></el-option>
              <el-option label="初级" value="beginner"></el-option>
              <el-option label="中级" value="intermediate"></el-option>
              <el-option label="高级" value="advanced"></el-option>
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
      
      <!-- 课程卡片列表 -->
      <div class="course-grid" v-loading="loading">
        <div v-for="course in courseList" :key="course.courseId" class="course-card">
          <el-card shadow="hover" class="course-item">
            <div class="course-image">
              <img :src="getCourseImage(course.courseType)" alt="课程图片" />
              <div class="course-type-tag">
                <el-tag :type="getTypeColor(course.courseType)" size="small">
                  {{ getTypeText(course.courseType) }}
                </el-tag>
              </div>
            </div>
            <div class="course-content">
              <h3 class="course-title">{{ course.courseName }}</h3>
              <p class="course-description">{{ course.description }}</p>
              <div class="course-info">
                <div class="info-item">
                  <el-icon><Clock /></el-icon>
                  <span>{{ course.duration }}分钟</span>
                </div>
                <div class="info-item">
                  <el-icon><User /></el-icon>
                  <span>容量{{ course.capacity }}人</span>
                </div>
                <div class="info-item">
                  <el-icon><Star /></el-icon>
                  <span>{{ getDifficultyText(course.difficultyLevel) }}</span>
                </div>
              </div>
              <div class="course-price">
                <span class="price">¥{{ course.price }}</span>
                <span class="points" v-if="course.pointsReward > 0">
                  +{{ course.pointsReward }}积分
                </span>
              </div>
              <div class="course-actions">
                <el-button @click="viewSchedules(course)" type="primary" size="small">
                  查看排课
                </el-button>
                <el-button @click="enrollCourse(course)" type="success" size="small">
                  立即报名
                </el-button>
              </div>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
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
    
    <!-- 排课列表对话框 -->
    <el-dialog v-model="scheduleDialogVisible" title="课程排课" width="80%">
      <course-schedule-list 
        v-if="scheduleDialogVisible" 
        :course-id="selectedCourse?.courseId"
        @enroll="handleEnrollFromSchedule"
      />
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '@/net'
import { Clock, User, Star, Refresh } from '@element-plus/icons-vue'
import CourseScheduleList from './CourseScheduleList.vue'

// 导入课程图片
import yogaImg from '@/assets/course-images/yoga.png'
import fitnessImg from '@/assets/course-images/fitness.png'
import danceImg from '@/assets/course-images/dance.png'
import swimmingImg from '@/assets/course-images/swimming.png'
import martialArtsImg from '@/assets/course-images/martial_arts.png'

export default {
  name: 'CourseList',
  components: {
    Clock,
    User,
    Star,
    Refresh,
    CourseScheduleList
  },
  setup() {
    const loading = ref(false)
    const courseList = ref([])
    const currentPage = ref(1)
    const pageSize = ref(12)
    const total = ref(0)
    const scheduleDialogVisible = ref(false)
    const selectedCourse = ref(null)
    
    // 课程图片映射
    const courseImages = {
      'yoga': yogaImg,
      'fitness': fitnessImg,
      'dance': danceImg,
      'swimming': swimmingImg,
      'martial_arts': martialArtsImg
    }
    
    // 获取课程图片
    const getCourseImage = (courseType) => {
      return courseImages[courseType] || '/default-course.jpg'
    }
    
    const filterForm = reactive({
      courseType: '',
      difficulty: '',
      status: '',
      keyword: ''
    })
    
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
          ElMessage.error('获取课程列表失败: ' + error)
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
    
    // 查看排课
    const viewSchedules = (course) => {
      selectedCourse.value = course
      scheduleDialogVisible.value = true
    }
    
    // 报名课程
    const enrollCourse = (course) => {
      selectedCourse.value = course
      scheduleDialogVisible.value = true
    }
    
    // 从排课列表报名
    const handleEnrollFromSchedule = (scheduleId) => {
      post(`/api/courses/schedules/${scheduleId}/enroll?memberId=1`, {},
        (data) => {
          ElMessage.success('报名成功')
          scheduleDialogVisible.value = false
        },
        (error) => {
          ElMessage.error(error.message || '报名失败')
        }
      )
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
    
    // 获取类型颜色
    const getTypeColor = (type) => {
      const colorMap = {
        fitness: 'danger',
        yoga: 'success',
        dance: 'warning',
        martial_arts: 'info',
        swimming: 'primary',
        other: ''
      }
      return colorMap[type] || ''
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
      scheduleDialogVisible,
      selectedCourse,
      fetchCourses,
      filterCourses,
      resetFilter,
      refreshCourses,
      viewSchedules,
      enrollCourse,
      handleEnrollFromSchedule,
      handleSizeChange,
      handleCurrentChange,
      getTypeText,
      getTypeColor,
      getDifficultyText,
      getCourseImage
    }
  }
}
</script>

<style scoped>
.course-list {
  padding: 24px;
  background: transparent;
}

.course-list :deep(.el-card) {
  border-radius: 16px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.course-list :deep(.el-card:hover) {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
}

.header-actions .el-button {
  border-radius: 12px;
  font-weight: 500;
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

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.course-card {
  height: 100%;
}

.course-item {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: none;
  background: white;
}

.course-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
}

.course-image {
  position: relative;
  height: 200px;
  overflow: hidden;
  margin-bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
}

.course-image img {
  width: 100%;
  height: auto;
  max-height: 100%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.course-item:hover .course-image img {
  transform: scale(1.05);
}

.course-type-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 2;
}

.course-type-tag :deep(.el-tag) {
  border-radius: 20px;
  font-weight: 500;
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.9);
  border: none;
}

.course-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.course-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 12px 0;
  color: #1e293b;
  line-height: 1.3;
}

.course-description {
  color: #64748b;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 16px;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.course-info {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
  padding: 6px 12px;
  background: #f1f5f9;
  border-radius: 20px;
}

.info-item .el-icon {
  font-size: 14px;
  color: #4facfe;
}

.course-price {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 12px 0;
  border-top: 1px solid #f1f5f9;
}

.price {
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.points {
  font-size: 12px;
  color: #10b981;
  font-weight: 600;
  padding: 4px 8px;
  background: #ecfdf5;
  border-radius: 12px;
}

.course-actions {
  display: flex;
  gap: 12px;
}

.course-actions .el-button {
  flex: 1;
  border-radius: 12px;
  font-weight: 600;
  padding: 12px 16px;
  transition: all 0.3s ease;
}

.course-actions .el-button--primary {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
}

.course-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.3);
}

.course-actions .el-button--success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
}

.course-actions .el-button--success:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.pagination-wrapper :deep(.el-pagination) {
  background: white;
  padding: 16px 24px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.pagination-wrapper :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  transition: all 0.3s ease;
}

.pagination-wrapper :deep(.el-pager li:hover),
.pagination-wrapper :deep(.el-pager li.is-active) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .course-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .filter-section {
    padding: 16px;
  }
  
  .course-info {
    gap: 8px;
  }
  
  .info-item {
    font-size: 12px;
    padding: 4px 8px;
  }
}
</style>