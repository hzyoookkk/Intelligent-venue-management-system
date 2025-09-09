<template>
  <div class="network-test">
    <el-card>
      <template #header>
        <span>网络连接测试</span>
      </template>
      
      <div class="test-section">
        <h3>诊断信息</h3>
        <el-alert
          title="预约功能故障诊断"
          type="warning"
          :closable="false"
          show-icon>
          <p>检测到网络请求失败，可能的原因：</p>
          <ul>
            <li>浏览器扩展程序干扰（如广告拦截器、安全扩展等）</li>
            <li>网络连接问题</li>
            <li>后端服务未启动</li>
            <li>认证状态异常</li>
          </ul>
        </el-alert>
      </div>
      
      <div class="test-section">
        <h3>连接测试</h3>
        <el-space direction="vertical" style="width: 100%">
          <el-button @click="testBackendConnection" :loading="testing.backend">测试后端连接</el-button>
          <el-button @click="testAuthStatus" :loading="testing.auth">测试认证状态</el-button>
          <el-button @click="testBookingAPI" :loading="testing.booking">测试预约接口</el-button>
        </el-space>
      </div>
      
      <div class="test-section" v-if="testResults.length > 0">
        <h3>测试结果</h3>
        <div v-for="(result, index) in testResults" :key="index" class="test-result">
          <el-tag :type="result.success ? 'success' : 'danger'">
            {{ result.test }}: {{ result.success ? '成功' : '失败' }}
          </el-tag>
          <p v-if="result.message">{{ result.message }}</p>
          <pre v-if="result.details">{{ result.details }}</pre>
        </div>
      </div>
      
      <div class="test-section">
        <h3>解决方案</h3>
        <el-steps direction="vertical" :active="currentStep">
          <el-step title="禁用浏览器扩展" description="暂时禁用所有浏览器扩展，特别是广告拦截器和安全扩展"></el-step>
          <el-step title="清除浏览器缓存" description="清除浏览器缓存和Cookie，然后重新登录"></el-step>
          <el-step title="检查网络连接" description="确保网络连接正常，可以访问其他网站"></el-step>
          <el-step title="重启服务" description="重启前端和后端服务"></el-step>
          <el-step title="使用隐私模式" description="尝试在浏览器的隐私/无痕模式下访问"></el-step>
        </el-steps>
      </div>
      
      <div class="test-section">
        <h3>手动预约测试</h3>
        <el-form :model="manualTest" label-width="120px">
          <el-form-item label="场地ID">
            <el-input v-model="manualTest.courtId" placeholder="输入场地ID"></el-input>
          </el-form-item>
          <el-form-item label="开始时间">
            <el-date-picker
              v-model="manualTest.startTime"
              type="datetime"
              placeholder="选择开始时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss">
            </el-date-picker>
          </el-form-item>
          <el-form-item label="结束时间">
            <el-date-picker
              v-model="manualTest.endTime"
              type="datetime"
              placeholder="选择结束时间"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button @click="testManualBooking" :loading="testing.manual" type="primary">测试预约</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '@/net'
import axios from 'axios'

const testing = reactive({
  backend: false,
  auth: false,
  booking: false,
  manual: false
})

const testResults = ref([])
const currentStep = ref(0)

const manualTest = reactive({
  courtId: '1',
  startTime: '',
  endTime: ''
})

const addTestResult = (test, success, message, details = null) => {
  testResults.value.push({
    test,
    success,
    message,
    details,
    timestamp: new Date().toLocaleString()
  })
}

const testBackendConnection = async () => {
  testing.backend = true
  try {
    const response = await axios.get('http://localhost:8080/api/courts', {
      withCredentials: true,
      timeout: 5000
    })
    addTestResult('后端连接', true, '后端服务正常运行', `状态码: ${response.status}`)
  } catch (error) {
    addTestResult('后端连接', false, '后端连接失败', error.message)
  } finally {
    testing.backend = false
  }
}

const testAuthStatus = () => {
  testing.auth = true
  get('/api/auth/user-info', {},
    (data) => {
      addTestResult('认证状态', true, '用户已登录', `用户: ${data.username}`)
      testing.auth = false
    },
    (error) => {
      addTestResult('认证状态', false, '认证失败', error)
      testing.auth = false
    },
    (error) => {
      addTestResult('认证状态', false, '网络错误', error.message)
      testing.auth = false
    }
  )
}

const testBookingAPI = () => {
  testing.booking = true
  
  // 测试获取场地列表
  get('/api/courts', {},
    (data) => {
      addTestResult('场地列表API', true, '场地列表获取成功', `获取到 ${data.length} 个场地`)
      testing.booking = false
    },
    (error) => {
      addTestResult('场地列表API', false, '场地列表获取失败', error)
      testing.booking = false
    },
    (error) => {
      addTestResult('场地列表API', false, '网络错误', error.message)
      testing.booking = false
    }
  )
}

const testManualBooking = () => {
  if (!manualTest.courtId || !manualTest.startTime || !manualTest.endTime) {
    ElMessage.warning('请填写完整的预约信息')
    return
  }
  
  testing.manual = true
  
  const bookingData = {
    courtId: parseInt(manualTest.courtId),
    memberId: 1, // 测试用户ID
    startTime: manualTest.startTime,
    endTime: manualTest.endTime,
    estimatedPeople: 2,
    remarks: '网络测试预约',
    finalAmount: 100.0
  }
  
  post('/api/bookings', bookingData,
    (data) => {
      addTestResult('手动预约测试', true, '预约创建成功', JSON.stringify(data, null, 2))
      testing.manual = false
      ElMessage.success('预约测试成功！')
    },
    (error) => {
      addTestResult('手动预约测试', false, '预约创建失败', error)
      testing.manual = false
    },
    (error) => {
      addTestResult('手动预约测试', false, '网络错误', error.message)
      testing.manual = false
    }
  )
}
</script>

<style scoped>
.network-test {
  padding: 20px;
}

.test-section {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.test-result {
  margin: 10px 0;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.test-result pre {
  margin-top: 10px;
  padding: 10px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 12px;
  overflow-x: auto;
}

ul {
  margin: 10px 0;
  padding-left: 20px;
}

li {
  margin: 5px 0;
}
</style>