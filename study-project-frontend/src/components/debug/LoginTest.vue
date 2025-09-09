<template>
  <div class="login-test">
    <el-card class="test-card">
      <template #header>
        <div class="card-header">
          <span>登录状态诊断工具</span>
        </div>
      </template>
      
      <div class="test-section">
        <h3>当前登录状态</h3>
        <el-button @click="checkLoginStatus" type="primary">检查登录状态</el-button>
        <div v-if="loginStatus" class="status-info">
          <p><strong>状态:</strong> {{ loginStatus.success ? '已登录' : '未登录' }}</p>
          <p v-if="loginStatus.success"><strong>用户名:</strong> {{ loginStatus.data?.username }}</p>
          <p v-if="loginStatus.success"><strong>角色:</strong> {{ loginStatus.data?.role }}</p>
          <p v-if="!loginStatus.success"><strong>错误信息:</strong> {{ loginStatus.message }}</p>
        </div>
      </div>

      <el-divider />

      <div class="test-section">
        <h3>快速登录测试</h3>
        <el-form :model="loginForm" label-width="80px">
          <el-form-item label="用户名">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" />
          </el-form-item>
          <el-form-item>
            <el-button @click="testLogin" type="success" :loading="loginLoading">测试登录</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-divider />

      <div class="test-section">
        <h3>课程管理接口测试</h3>
        <el-button @click="testCourseAPI" type="warning">测试课程管理接口</el-button>
        <div v-if="courseTestResult" class="status-info">
          <p><strong>接口状态:</strong> {{ courseTestResult.success ? '成功' : '失败' }}</p>
          <p><strong>消息:</strong> {{ courseTestResult.message }}</p>
          <p v-if="courseTestResult.success"><strong>课程数量:</strong> {{ courseTestResult.data?.courses?.length || 0 }}</p>
        </div>
      </div>

      <el-divider />

      <div class="test-section">
        <h3>Cookie信息</h3>
        <el-button @click="checkCookies" type="info">检查Cookie</el-button>
        <div v-if="cookieInfo" class="status-info">
          <p><strong>所有Cookie:</strong></p>
          <pre>{{ cookieInfo }}</pre>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { get, post } from '@/net'
import { ElMessage } from 'element-plus'

const loginStatus = ref(null)
const courseTestResult = ref(null)
const cookieInfo = ref('')
const loginLoading = ref(false)

const loginForm = reactive({
  username: 'admin',
  password: '123456'
})

const checkLoginStatus = () => {
  get('/api/auth/user-info', {}, 
    (data) => {
      loginStatus.value = {
        success: true,
        data: data,
        message: '登录成功'
      }
    },
    (message) => {
      loginStatus.value = {
        success: false,
        data: null,
        message: message
      }
    }
  )
}

const testLogin = () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  
  loginLoading.value = true
  const formData = new URLSearchParams()
  formData.append('username', loginForm.username)
  formData.append('password', loginForm.password)
  
  post('/api/auth/login', formData, 
    (message) => {
      ElMessage.success('登录成功')
      loginLoading.value = false
      // 登录成功后立即检查状态
      setTimeout(() => {
        checkLoginStatus()
      }, 500)
    },
    (message) => {
      ElMessage.error('登录失败: ' + message)
      loginLoading.value = false
    }
  )
}

const testCourseAPI = () => {
  get('/api/courses/admin', {}, 
    (data) => {
      courseTestResult.value = {
        success: true,
        data: data,
        message: '课程接口调用成功'
      }
    },
    (message) => {
      courseTestResult.value = {
        success: false,
        data: null,
        message: message
      }
    }
  )
}

const checkCookies = () => {
  cookieInfo.value = document.cookie || '没有找到Cookie'
}

// 组件挂载时自动检查登录状态
checkLoginStatus()
</script>

<style scoped>
.login-test {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.test-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.test-section {
  margin-bottom: 20px;
}

.test-section h3 {
  margin-bottom: 10px;
  color: #409eff;
}

.status-info {
  margin-top: 15px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  border-left: 4px solid #409eff;
}

.status-info p {
  margin: 5px 0;
}

.status-info pre {
  background-color: #fff;
  padding: 10px;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 12px;
}
</style>