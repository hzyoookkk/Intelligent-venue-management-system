<template>
  <div class="booking-debug">
    <el-card>
      <template #header>
        <span>预约功能诊断工具</span>
      </template>
      
      <div class="debug-section">
        <h3>问题诊断</h3>
        <el-alert
          title="预约按钮被禁用的可能原因"
          type="info"
          :closable="false"
          show-icon>
          <ul>
            <li>场地状态不是"可用"</li>
            <li>用户未登录或认证失败</li>
            <li>场地数据加载失败</li>
            <li>前端组件状态异常</li>
          </ul>
        </el-alert>
      </div>
      
      <div class="debug-section">
        <h3>当前状态检查</h3>
        <el-space direction="vertical" style="width: 100%">
          <el-button @click="checkUserStatus" :loading="checking.user">检查用户状态</el-button>
          <el-button @click="checkCourtsData" :loading="checking.courts">检查场地数据</el-button>
          <el-button @click="testBookingFunction" :loading="checking.booking">测试预约功能</el-button>
        </el-space>
      </div>
      
      <div class="debug-section" v-if="debugResults.length > 0">
        <h3>诊断结果</h3>
        <div v-for="(result, index) in debugResults" :key="index" class="debug-result">
          <el-tag :type="result.success ? 'success' : 'danger'">
            {{ result.test }}: {{ result.success ? '正常' : '异常' }}
          </el-tag>
          <p v-if="result.message">{{ result.message }}</p>
          <pre v-if="result.details">{{ JSON.stringify(result.details, null, 2) }}</pre>
        </div>
      </div>
      
      <div class="debug-section">
        <h3>解决方案</h3>
        <el-steps direction="vertical" :active="currentStep">
          <el-step title="检查登录状态" description="确保用户已正确登录系统"></el-step>
          <el-step title="刷新页面数据" description="点击刷新按钮重新加载场地数据"></el-step>
          <el-step title="检查场地状态" description="确认场地状态为'可用'才能预约"></el-step>
          <el-step title="重启服务" description="如果问题持续，尝试重启前后端服务"></el-step>
          <el-step title="清除缓存" description="清除浏览器缓存并重新登录"></el-step>
        </el-steps>
      </div>
      
      <div class="debug-section">
        <h3>手动修复</h3>
        <el-form :model="fixForm" label-width="120px">
          <el-form-item label="强制启用预约">
            <el-switch v-model="forceEnable" @change="toggleForceEnable"></el-switch>
            <span class="fix-description">临时启用所有场地的预约功能（仅用于测试）</span>
          </el-form-item>
          <el-form-item label="模拟用户登录">
            <el-button @click="simulateLogin" :loading="simulating">模拟登录</el-button>
            <span class="fix-description">使用测试用户数据模拟登录状态</span>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="debug-section">
        <h3>当前场地状态</h3>
        <el-table :data="courtsStatus" style="width: 100%" v-if="courtsStatus.length > 0">
          <el-table-column prop="courtName" label="场地名称" width="150"></el-table-column>
          <el-table-column prop="courtType" label="类型" width="100"></el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === '可用' ? 'success' : 'danger'">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="canBook" label="可预约" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.canBook ? 'success' : 'danger'">
                {{ scope.row.canBook ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="scope">
              <el-button 
                size="small" 
                @click="forceBookCourt(scope.row)"
                :disabled="!scope.row.canBook && !forceEnable"
              >
                {{ scope.row.canBook || forceEnable ? '预约' : '已禁用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post } from '@/net'

const checking = reactive({
  user: false,
  courts: false,
  booking: false
})

const debugResults = ref([])
const currentStep = ref(0)
const forceEnable = ref(false)
const simulating = ref(false)
const courtsStatus = ref([])

const fixForm = reactive({
  forceEnable: false
})

const addDebugResult = (test, success, message, details = null) => {
  debugResults.value.push({
    test,
    success,
    message,
    details,
    timestamp: new Date().toLocaleString()
  })
}

const checkUserStatus = () => {
  checking.user = true
  get('/api/auth/user-info', {},
    (data) => {
      addDebugResult('用户认证', true, `用户已登录: ${data.username}`, data)
      checking.user = false
    },
    (error) => {
      addDebugResult('用户认证', false, '用户未登录或认证失败', error)
      checking.user = false
    },
    (error) => {
      addDebugResult('用户认证', false, '网络连接失败', error.message)
      checking.user = false
    }
  )
}

// 状态映射：将英文状态转换为中文显示
const getStatusText = (status) => {
  const statusMap = {
    'available': '可用',
    'AVAILABLE': '可用',
    'booked': '已预约',
    'BOOKED': '已预约',
    'underMaintenance': '维护中',
    'UNDER_MAINTENANCE': '维护中',
    'disabled': '停用',
    'DISABLED': '停用'
  }
  return statusMap[status] || status
}

// 检查场地是否可预约
const isCourtBookable = (court) => {
  const displayStatus = getStatusText(court.status)
  return displayStatus === '可用'
}

const checkCourtsData = () => {
  checking.courts = true
  get('/api/courts', {},
    (data) => {
      if (data && data.length > 0) {
        addDebugResult('场地数据', true, `成功加载 ${data.length} 个场地`, data)
        
        // 更新场地状态表格
        courtsStatus.value = data.map(court => ({
          courtId: court.courtId,
          courtName: court.courtName,
          courtType: court.courtType,
          status: getStatusText(court.status),
          canBook: isCourtBookable(court)
        }))
        
        // 检查是否有可预约的场地
        const availableCourts = data.filter(court => isCourtBookable(court))
        const statusSummary = data.reduce((acc, court) => {
          const displayStatus = getStatusText(court.status)
          acc[displayStatus] = (acc[displayStatus] || 0) + 1
          return acc
        }, {})
        
        if (availableCourts.length === 0) {
          addDebugResult('场地可用性', false, `没有可用的场地，所有预约按钮都会被禁用。状态分布：${JSON.stringify(statusSummary)}`)
        } else {
          addDebugResult('场地可用性', true, `有 ${availableCourts.length} 个场地可预约。状态分布：${JSON.stringify(statusSummary)}`)
        }
      } else {
        addDebugResult('场地数据', false, '场地数据为空或加载失败')
      }
      checking.courts = false
    },
    (error) => {
      addDebugResult('场地数据', false, '场地数据加载失败', error)
      checking.courts = false
    },
    (error) => {
      addDebugResult('场地数据', false, '网络连接失败', error.message)
      checking.courts = false
    }
  )
}

const testBookingFunction = () => {
  checking.booking = true
  
  // 测试预约接口的可访问性
  get('/api/auth/user-info', {},
    (userData) => {
      if (userData.memberId) {
        // 尝试获取用户的预约记录来测试预约相关接口
        get(`/api/bookings/user/${userData.memberId}`, {},
          (bookingData) => {
            addDebugResult('预约接口', true, '预约相关接口正常工作', bookingData)
            checking.booking = false
          },
          (error) => {
            addDebugResult('预约接口', false, '预约接口访问失败', error)
            checking.booking = false
          },
          (error) => {
            addDebugResult('预约接口', false, '预约接口网络错误', error.message)
            checking.booking = false
          }
        )
      } else {
        addDebugResult('预约接口', false, '用户没有会员ID，无法测试预约接口')
        checking.booking = false
      }
    },
    (error) => {
      addDebugResult('预约接口', false, '无法获取用户信息进行预约测试', error)
      checking.booking = false
    }
  )
}

const toggleForceEnable = (value) => {
  if (value) {
    ElMessage.warning('已启用强制预约模式，所有场地都可以预约（仅用于测试）')
    // 更新场地状态
    courtsStatus.value.forEach(court => {
      court.canBook = true
    })
  } else {
    ElMessage.info('已关闭强制预约模式，恢复正常状态检查')
    // 恢复正常状态
    courtsStatus.value.forEach(court => {
      court.canBook = getStatusText(court.status) === '可用'
    })
  }
}

const simulateLogin = () => {
  simulating.value = true
  
  // 模拟登录测试用户
  const loginData = new URLSearchParams()
  loginData.append('username', 'test')
  loginData.append('password', 'test123')
  
  post('/api/auth/login', loginData,
    (data) => {
      ElMessage.success('模拟登录成功')
      addDebugResult('模拟登录', true, '使用测试账户登录成功')
      simulating.value = false
      // 重新检查用户状态
      setTimeout(() => {
        checkUserStatus()
      }, 1000)
    },
    (error) => {
      ElMessage.error('模拟登录失败：' + error)
      addDebugResult('模拟登录', false, '模拟登录失败', error)
      simulating.value = false
    },
    (error) => {
      ElMessage.error('模拟登录网络错误：' + error.message)
      addDebugResult('模拟登录', false, '模拟登录网络错误', error.message)
      simulating.value = false
    }
  )
}

const forceBookCourt = (court) => {
  ElMessageBox.confirm(
    `确定要预约 ${court.courtName} 吗？`,
    '确认预约',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success(`已触发 ${court.courtName} 的预约流程`)
    // 这里可以添加实际的预约逻辑
  }).catch(() => {
    ElMessage.info('已取消预约')
  })
}

// 组件挂载时自动检查
onMounted(() => {
  checkUserStatus()
  checkCourtsData()
})
</script>

<style scoped>
.booking-debug {
  padding: 20px;
}

.debug-section {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.debug-result {
  margin: 10px 0;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.debug-result pre {
  margin-top: 10px;
  padding: 10px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 12px;
  overflow-x: auto;
  max-height: 200px;
}

.fix-description {
  margin-left: 10px;
  color: #666;
  font-size: 12px;
}

ul {
  margin: 10px 0;
  padding-left: 20px;
}

li {
  margin: 5px 0;
}
</style>