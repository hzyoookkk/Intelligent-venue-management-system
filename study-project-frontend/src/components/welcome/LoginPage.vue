<template>
  <div class="login-container">
    <div class="login-card">
      <!-- 头部图标和标题 -->
      <div class="login-header">
        <div class="sport-icon">
          <el-icon size="48"><Trophy /></el-icon>
        </div>
        <h2 class="login-title">智慧体育场馆</h2>
        <p class="login-subtitle">欢迎回来，请登录您的账户</p>
      </div>

      <!-- 登录表单 -->
      <div class="login-form">
        <el-form :model="form" size="large">
          <el-form-item>
            <el-input 
              v-model="form.username" 
              type="text" 
              placeholder="用户名/邮箱"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><User/></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="密码"
              class="custom-input"
              show-password
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-row class="login-options">
            <el-col :span="12">
              <el-checkbox v-model="form.remember" class="remember-checkbox">
                记住我
              </el-checkbox>
            </el-col>
            <el-col :span="12" class="text-right">
              <el-link @click="router.push('/forget')" class="forgot-link">
                忘记密码?
              </el-link>
            </el-col>
          </el-row>

          <el-form-item class="login-button-item">
            <el-button 
              @click="login" 
              type="primary" 
              class="login-button"
              size="large"
              :loading="loginLoading"
            >
              <el-icon class="button-icon"><Right /></el-icon>
              立即登录
            </el-button>
          </el-form-item>
        </el-form>

        <el-divider class="divider">
          <span class="divider-text">还没有账号？</span>
        </el-divider>

        <el-button 
          @click="() => {router.push('/register')}" 
          class="register-button"
          size="large"
          plain
        >
          <el-icon class="button-icon"><UserFilled /></el-icon>
          注册新账号
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import {Lock, User, Trophy, Right, UserFilled} from '@element-plus/icons-vue'
import {reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {post} from "@/net";
import router from "@/router";

const loginLoading = ref(false)

const form = reactive({
  username: '',
  password: '',
  remember: false
})

const login = () => {
  if(!form.username || !form.password){
    ElMessage.warning('请填写用户名和密码')
    return
  }
  
  loginLoading.value = true
  // 使用URLSearchParams格式发送表单数据，符合Spring Security的要求
  const formData = new URLSearchParams()
  formData.append('username', form.username)
  formData.append('password', form.password)
  if(form.remember) {
    formData.append('remember', 'true')
  }
  
  post('/api/auth/login', formData, (message) => {
    ElMessage.success(message)
    loginLoading.value = false
    // 添加短暂延迟确保会话完全建立
    setTimeout(() => {
      router.push('/index')
    }, 100)
  }, (error) => {
    loginLoading.value = false
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px 30px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.sport-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border-radius: 50%;
  margin-bottom: 20px;
  color: white;
  box-shadow: 0 10px 30px rgba(79, 172, 254, 0.3);
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-subtitle {
  font-size: 16px;
  color: #7f8c8d;
  margin: 0;
  font-weight: 400;
}

.login-form {
  width: 100%;
}

.custom-input {
  margin-bottom: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  border: 2px solid #e1e8ed;
  background-color: #f8fafc;
  transition: all 0.3s ease;
  padding: 12px 16px;
  box-shadow: none;
}

.custom-input :deep(.el-input__wrapper:hover) {
  border-color: #4facfe;
  background-color: #ffffff;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #4facfe;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(79, 172, 254, 0.1);
}

.input-icon {
  color: #4facfe;
  margin-right: 8px;
}

.login-options {
  margin: 20px 0 30px 0;
  align-items: center;
}

.remember-checkbox {
  color: #7f8c8d;
}

.remember-checkbox :deep(.el-checkbox__label) {
  color: #7f8c8d;
  font-size: 14px;
}

.text-right {
  text-align: right;
}

.forgot-link {
  font-size: 14px;
  color: #4facfe;
  text-decoration: none;
  transition: color 0.3s ease;
}

.forgot-link:hover {
  color: #2980b9;
}

.login-button-item {
  margin-bottom: 20px;
}

.login-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.3);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(79, 172, 254, 0.4);
}

.login-button:active {
  transform: translateY(0);
}

.button-icon {
  margin-right: 8px;
}

.divider {
  margin: 30px 0;
}

.divider-text {
  color: #95a5a6;
  font-size: 14px;
  background-color: rgba(255, 255, 255, 0.95);
  padding: 0 15px;
}

.register-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  border: 2px solid #4facfe;
  color: #4facfe;
  font-size: 16px;
  font-weight: 600;
  background: transparent;
  transition: all 0.3s ease;
}

.register-button:hover {
  background: #4facfe;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.3);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-container {
    padding: 10px;
  }
  
  .login-card {
    padding: 30px 20px;
  }
  
  .login-title {
    font-size: 24px;
  }
  
  .sport-icon {
    width: 60px;
    height: 60px;
  }
}
</style>