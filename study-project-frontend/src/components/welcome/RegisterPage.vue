<template>
  <div class="register-container">
    <div class="register-card">
      <!-- 头部图标和标题 -->
      <div class="register-header">
        <div class="sport-icon">
          <el-icon size="48"><Medal /></el-icon>
        </div>
        <h2 class="register-title">加入智慧体育场馆</h2>
        <p class="register-subtitle">创建您的账户，开启智能运动体验</p>
      </div>

      <!-- 注册表单 -->
      <div class="register-form">
        <el-form :model="form" :rules="rules" @validate="onValidate" ref="formRef" size="large">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              type="text" 
              placeholder="用户名"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><User/></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="密码"
              class="custom-input"
              show-password
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock/></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password_repeat">
            <el-input 
              v-model="form.password_repeat" 
              type="password" 
              placeholder="确认密码"
              class="custom-input"
              show-password
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock/></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="email">
            <el-input 
              v-model="form.email" 
              type="email" 
              placeholder="电子邮件地址"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          

          
          <el-form-item prop="code">
            <el-row :gutter="12" class="verification-row">
              <el-col :span="15">
                <el-input 
                  v-model="form.code" 
                  type="text" 
                  placeholder="请输入验证码"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><EditPen /></el-icon>
                  </template>
                </el-input>
              </el-col>
              <el-col :span="9">
                <el-button 
                  class="verify-button"
                  @click="validateEmail" 
                  :disabled="!isEmailValid || coldTime>0"
                  :loading="emailLoading"
                >
                  {{coldTime > 0 ? coldTime + 's' : '获取验证码'}}
                </el-button>
              </el-col>
            </el-row>
          </el-form-item>
        </el-form>

        <el-button 
          class="register-button"
          @click="register" 
          size="large"
          :loading="registerLoading"
        >
          <el-icon class="button-icon"><UserFilled /></el-icon>
          立即注册
        </el-button>

        <div class="login-link">
          <span class="login-text">已有账号？</span>
          <el-link @click="router.push('/')" class="login-action">立即登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {EditPen, Lock, Message, User, Medal, UserFilled} from "@element-plus/icons-vue";
import router from "@/router/index.js";
import {reactive,ref} from "vue";
import {ElMessage} from "element-plus";
import {post} from "@/net";

const registerLoading = ref(false)
const emailLoading = ref(false)

const form = reactive({
  username: '',
  password: '',
  password_repeat: '',
  email: '',
  code: ''
})

const validateUsername = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请输入用户名'))
  } else if(!/^[\u4e00-\u9fa5a-zA-Z0-9]+$/.test(value)){
    callback(new Error('用户名不能包含特殊字符，只能是中文/英文'))
  } else {
    callback()
  }
}

const validatePassword= (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error("两次输入的密码不一致"))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { validator: validateUsername, trigger: ['blur', 'change'] },
    { min: 2, max: 10, message: '用户名长度必须在2-10个字符之间', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
    { min: 6, max: 16, message: '密码长度必须在6-16个字符之间', trigger: ['blur', 'change'] }
  ],
  password_repeat: [
    { required: true, message: '请再次输入密码', trigger: ['blur', 'change'] },
    { validator: validatePassword, trigger: ['blur', 'change'] }
  ],
  email: [
    { required: true, message: '请输入电子邮件地址', trigger: ['blur', 'change'] },
    {type: 'email', message: '请输入合法的电子邮件地址', trigger: ['blur', 'change'] }
  ],

  code: [
    { required: true, message: '请输入验证码', trigger: ['blur', 'change'] },
    { min: 6, max: 6, message: '验证码长度必须为6个字符', trigger: ['blur', 'change'] }

  ]
}

const isEmailValid = ref(false)
const formRef = ref()
const coldTime = ref(0)


const onValidate = (prop,isValid) => {
  if(prop === 'email')
    isEmailValid.value = isValid
}

const register = () => {
  formRef.value.validate((isValid) => {
    if(isValid) {
      registerLoading.value = true
      post('/api/auth/register',{
        username: form.username,
        password: form.password,
        email: form.email,
        code: form.code
      },(message) => {
        ElMessage.success(message)
        registerLoading.value = false
        router.push('/')
      }, (error) => {
        registerLoading.value = false
      })
    } else {
      ElMessage.warning('请完整填写上述注册表单内容')
    }
  })
}

const validateEmail = () => {
  emailLoading.value = true
  post('/api/auth/valid-register-email',{
    email: form.email
  },( message) => {
    ElMessage.success(message)
    emailLoading.value = false
    isEmailValid.value = true
    coldTime.value = 30
    setInterval( () => coldTime.value--, 1000)
  }, (error) => {
    emailLoading.value = false
  })
}


</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.register-card {
  width: 100%;
  max-width: 450px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px 30px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  max-height: 90vh;
  overflow-y: auto;
}

.register-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.sport-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 50%, #fecfef 100%);
  border-radius: 50%;
  margin-bottom: 20px;
  color: white;
  box-shadow: 0 10px 30px rgba(255, 154, 158, 0.3);
}

.register-title {
  font-size: 26px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.register-subtitle {
  font-size: 15px;
  color: #7f8c8d;
  margin: 0;
  font-weight: 400;
}

.register-form {
  width: 100%;
}

.custom-input {
  margin-bottom: 16px;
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
  border-color: #ff9a9e;
  background-color: #ffffff;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #ff9a9e;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(255, 154, 158, 0.1);
}

.input-icon {
  color: #ff9a9e;
  margin-right: 8px;
}

.verification-row {
  width: 100%;
  margin: 0;
}

.verification-row .el-col {
  padding: 0 6px;
}

.verification-row .el-col:first-child {
  padding-left: 0;
}

.verification-row .el-col:last-child {
  padding-right: 0;
}

.verify-button {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  border: none;
  color: white;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 154, 158, 0.3);
}

.verify-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(255, 154, 158, 0.4);
}

.verify-button:disabled {
  background: #e1e8ed;
  color: #95a5a6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.register-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
  color: white;
  margin-top: 20px;
  margin-bottom: 20px;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.3);
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(79, 172, 254, 0.4);
}

.register-button:active {
  transform: translateY(0);
}

.button-icon {
  margin-right: 8px;
}

.login-link {
  text-align: center;
  margin-top: 20px;
}

.login-text {
  font-size: 14px;
  color: #7f8c8d;
  margin-right: 8px;
}

.login-action {
  font-size: 14px;
  color: #ff9a9e;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.login-action:hover {
  color: #e91e63;
}

/* 表单验证错误样式 */
.custom-input :deep(.el-input__wrapper.is-error) {
  border-color: #f56565;
  box-shadow: 0 0 0 3px rgba(245, 101, 101, 0.1);
}

/* 滚动条样式 */
.register-card::-webkit-scrollbar {
  width: 6px;
}

.register-card::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

.register-card::-webkit-scrollbar-thumb {
  background: rgba(255, 154, 158, 0.5);
  border-radius: 3px;
}

.register-card::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 154, 158, 0.7);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .register-container {
    padding: 10px;
  }
  
  .register-card {
    padding: 30px 20px;
    max-height: 95vh;
  }
  
  .register-title {
    font-size: 22px;
  }
  
  .sport-icon {
    width: 60px;
    height: 60px;
  }
  
  .verification-row .el-col:nth-child(1) {
    flex: 0 0 65%;
    max-width: 65%;
  }
  
  .verification-row .el-col:nth-child(2) {
    flex: 0 0 35%;
    max-width: 35%;
  }
  
  .verify-button {
    font-size: 12px;
    padding: 0 8px;
  }
}

@media (max-width: 360px) {
  .verification-row .el-col:nth-child(1) {
    flex: 0 0 60%;
    max-width: 60%;
  }
  
  .verification-row .el-col:nth-child(2) {
    flex: 0 0 40%;
    max-width: 40%;
  }
}
</style>