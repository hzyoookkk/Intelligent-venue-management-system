<template>
  <div class="forget-container">
    <div class="forget-card">
      <!-- 头部图标和标题 -->  
      <div class="forget-header">
        <div class="sport-icon">
          <el-icon size="48"><Key /></el-icon>
        </div>
        <h2 class="forget-title">密码重置</h2>
        <p class="forget-subtitle">找回您的账户密码</p>
      </div>

      <!-- 步骤指示器 -->
      <div class="steps-container">
        <el-steps :active="active" finish-status="success" align-center class="custom-steps">
          <el-step title="验证邮箱" />
          <el-step title="重置密码" />
        </el-steps>
      </div>

      <!-- 第一步：验证邮箱 -->
      <transition name="el-fade-in-linear" mode="out-in">
        <div class="step-content" v-if="active === 0">
          <div class="step-info">
            <h3 class="step-title">验证您的邮箱</h3>
            <p class="step-description">请输入您注册时使用的邮箱地址</p>
          </div>
          
          <div class="form-container">
            <el-form :model="form" :rules="rules" @validate="onValidate" ref="formRef" size="large">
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
          </div>
          
          <div class="button-container">
            <el-button 
              class="action-button"
              @click="startReset" 
              size="large"
              :loading="resetLoading"
            >
              <el-icon class="button-icon"><Right /></el-icon>
              开始重置密码
            </el-button>
          </div>
        </div>
      </transition>

      <!-- 第二步：重置密码 -->
      <transition name="el-fade-in-linear" mode="out-in">
        <div class="step-content" v-if="active === 1">
          <div class="step-info">
            <h3 class="step-title">设置新密码</h3>
            <p class="step-description">请输入您的新密码，务必牢记</p>
          </div>
          
          <div class="form-container">
            <el-form :model="form" :rules="rules" @validate="onValidate" ref="formRef" size="large">
              <el-form-item prop="password">
                <el-input 
                  v-model="form.password" 
                  type="password" 
                  placeholder="新密码"
                  class="custom-input"
                  show-password
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              
              <el-form-item prop="password_repeat">
                <el-input 
                  v-model="form.password_repeat" 
                  type="password" 
                  placeholder="确认新密码"
                  class="custom-input"
                  show-password
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </el-form>
          </div>
          
          <div class="button-container">
            <el-button 
              class="action-button"
              @click="doReset" 
              size="large"
              :loading="passwordLoading"
            >
              <el-icon class="button-icon"><Check /></el-icon>
              完成重置
            </el-button>
          </div>
        </div>
      </transition>

      <!-- 返回登录链接 -->
      <div class="back-to-login">
        <el-link @click="router.push('/')" class="back-link">
          <el-icon><ArrowLeft /></el-icon>
          返回登录
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive,ref} from "vue";
import {EditPen, Lock, Message, Key, Right, Check, ArrowLeft} from "@element-plus/icons-vue";
import {post} from "@/net/index.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const form = reactive({
  email: "",
  code : "",
  password: "",
  password_repeat: ""
});

const active = ref(0)
const isEmailValid = ref(false)
const formRef = ref()
const coldTime = ref(0)
const emailLoading = ref(false)
const resetLoading = ref(false)
const passwordLoading = ref(false)

const onValidate = (prop,isValid) => {
  if(prop === 'email')
    isEmailValid.value = isValid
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

const validateEmail = () => {
  emailLoading.value = true
  post('/api/auth/valid-reset-email',{
    email: form.email
  },( message) => {
    ElMessage.success(message)
    isEmailValid.value = true
    coldTime.value = 30
    setInterval( () => coldTime.value--, 1000)
    emailLoading.value = false
  }, (error) => {
    emailLoading.value = false
  })
}

const startReset = () => {
  formRef.value.validate((isValid) => {
    if(isValid) {
      resetLoading.value = true
      post('/api/auth/start-reset',{
        email: form.email,
        code: form.code,
      },() => {
        active.value++
        resetLoading.value = false
      }, (error) => {
        resetLoading.value = false
      })
    } else {
      ElMessage.warning('请填写电子邮件地址和验证码')
    }
  })
}

const doReset = () => {
  formRef.value.validate((isValid) => {
    if(isValid) {
      passwordLoading.value = true
      post('/api/auth/do-password',{
        password: form.password
      },() => {
        ElMessage.success('密码重置成功！')
        passwordLoading.value = false
        router.push('/')
      }, (error) => {
        passwordLoading.value = false
      })
    } else {
      ElMessage.warning('请填写新的密码')
    }
  })
}


const rules = {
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
</script>

<style scoped>
.forget-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.forget-card {
  width: 100%;
  max-width: 480px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 40px 30px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.forget-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
}

.forget-header {
  text-align: center;
  margin-bottom: 30px;
}

.sport-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #ffa726 0%, #ff7043 100%);
  border-radius: 50%;
  margin-bottom: 20px;
  color: white;
  box-shadow: 0 10px 30px rgba(255, 167, 38, 0.3);
}

.forget-title {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 10px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.forget-subtitle {
  font-size: 16px;
  color: #7f8c8d;
  margin: 0;
  font-weight: 400;
}

.steps-container {
  margin-bottom: 40px;
}

.custom-steps {
  margin: 0 auto;
}

.custom-steps :deep(.el-step__title) {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 500;
}

.custom-steps :deep(.el-step__title.is-finish) {
  color: #ffa726;
}

.custom-steps :deep(.el-step__title.is-process) {
  color: #ffa726;
  font-weight: 600;
}

.custom-steps :deep(.el-step__icon.is-text) {
  background-color: #ffa726;
  border-color: #ffa726;
}

.custom-steps :deep(.el-step__icon.is-finish) {
  background-color: #ffa726;
  border-color: #ffa726;
}

.custom-steps :deep(.el-step__line) {
  background-color: #e1e8ed;
}

.custom-steps :deep(.el-step__line.is-finish) {
  background-color: #ffa726;
}

.step-content {
  width: 100%;
}

.step-info {
  text-align: center;
  margin-bottom: 30px;
}

.step-title {
  font-size: 22px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 10px 0;
}

.step-description {
  font-size: 15px;
  color: #7f8c8d;
  margin: 0;
}

.form-container {
  margin-bottom: 30px;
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
  border-color: #ffa726;
  background-color: #ffffff;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #ffa726;
  background-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(255, 167, 38, 0.1);
}

.input-icon {
  color: #ffa726;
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
  background: linear-gradient(135deg, #ffa726 0%, #ff7043 100%);
  border: none;
  color: white;
  font-size: 13px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 167, 38, 0.3);
}

.verify-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(255, 167, 38, 0.4);
}

.verify-button:disabled {
  background: #e1e8ed;
  color: #95a5a6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.button-container {
  text-align: center;
  margin-bottom: 20px;
}

.action-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
  color: white;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.3);
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(255, 167, 38, 0.4);
}

.action-button:active {
  transform: translateY(0);
}

.button-icon {
  margin-right: 8px;
}

.back-to-login {
  text-align: center;
  margin-top: 30px;
}

.back-link {
  font-size: 14px;
  color: #ffa726;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.back-link:hover {
  color: #ff7043;
}

/* 表单验证错误样式 */
.custom-input :deep(.el-input__wrapper.is-error) {
  border-color: #f56565;
  box-shadow: 0 0 0 3px rgba(245, 101, 101, 0.1);
}

/* 响应式设计 */
@media (max-width: 480px) {
  .forget-container {
    padding: 10px;
  }
  
  .forget-card {
    padding: 30px 20px;
  }
  
  .forget-title {
    font-size: 24px;
  }
  
  .step-title {
    font-size: 20px;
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