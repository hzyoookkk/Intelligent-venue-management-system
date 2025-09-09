<template>
  <div class="member-profile">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="sport-pattern pattern-1"></div>
      <div class="sport-pattern pattern-2"></div>
      <div class="sport-pattern pattern-3"></div>
      <div class="sport-pattern pattern-4"></div>
      <div class="sport-pattern pattern-5"></div>
      <div class="floating-icon icon-1">
        <el-icon><Trophy /></el-icon>
      </div>
      <div class="floating-icon icon-2">
        <el-icon><Medal /></el-icon>
      </div>
      <div class="floating-icon icon-3">
        <el-icon><Star /></el-icon>
      </div>
      <div class="floating-icon icon-4">
        <el-icon><Trophy /></el-icon>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="content-wrapper">
      <el-card class="profile-card">
        <template #header>
          <div class="card-header">
            <div class="header-title">
              <el-icon class="title-icon"><User /></el-icon>
              <span class="title-text">会员信息</span>
            </div>
            <el-button v-if="!isEditing" @click="startEdit" type="primary" size="small" class="edit-btn">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <div v-else class="action-buttons">
              <el-button @click="saveProfile" type="success" size="small" class="save-btn">
                <el-icon><Check /></el-icon>
                保存
              </el-button>
              <el-button @click="cancelEdit" size="small" class="cancel-btn">
                <el-icon><Close /></el-icon>
                取消
              </el-button>
            </div>
          </div>
        </template>
      
      <el-form :model="memberForm" label-width="100px" v-loading="loading" class="profile-form">
        <!-- 头像部分 -->
        <el-form-item label="头像" class="avatar-form-item">
          <div class="avatar-section">
            <div class="avatar-container">
              <el-avatar :size="100" :src="getAvatarUrl()" class="avatar-display">
                <el-icon size="40"><User /></el-icon>
              </el-avatar>
              <div class="avatar-badge">
                <el-icon><Camera /></el-icon>
              </div>
            </div>
            <div class="avatar-upload">
              <el-upload
                :auto-upload="false"
                :show-file-list="false"
                :on-change="handleFileChange"
                accept="image/*"
                class="upload-component"
              >
                <el-button size="small" type="primary" class="upload-btn">
                  <el-icon><Upload /></el-icon>
                  更换头像
                </el-button>
              </el-upload>
              <el-text size="small" type="info" class="upload-tip">支持 JPG、PNG 格式，文件大小不超过 2MB</el-text>
            </div>
          </div>
        </el-form-item>
        
        <!-- 基本信息 -->
        <div class="form-section">
          <div class="section-title">
            <el-icon class="section-icon"><User /></el-icon>
            <span>基本信息</span>
          </div>
          
          <el-form-item label="用户名" class="form-item">
            <el-input v-model="memberForm.username" :disabled="true" class="custom-input">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="邮箱" class="form-item">
            <el-input v-model="memberForm.email" :disabled="!isEditing" class="custom-input">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="手机号" class="form-item">
            <el-input v-model="memberForm.phone" :disabled="!isEditing" class="custom-input">
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </div>
        
        <!-- 会员状态 -->
        <div class="form-section">
          <div class="section-title">
            <el-icon class="section-icon"><Medal /></el-icon>
            <span>会员状态</span>
          </div>
          
          <el-form-item label="会员等级" class="form-item">
            <div class="level-section">
              <div class="level-display">
                <el-tag :type="getLevelType(memberForm.level)" size="large" class="level-tag">
                   <el-icon><Medal /></el-icon>
                   {{ memberForm.level }}
                 </el-tag>
              </div>
              <el-button @click="viewLevelManagement" type="text" size="small" class="link-btn">
                <el-icon><Right /></el-icon>
                查看等级管理
              </el-button>
            </div>
          </el-form-item>
          
          <el-form-item label="积分" class="form-item">
            <div class="points-section">
              <div class="points-display">
                <el-icon class="points-icon"><Star /></el-icon>
                <el-text size="large" type="primary" class="points-value">{{ memberForm.points }}</el-text>
                <span class="points-unit">分</span>
              </div>
              <el-button @click="viewPointsRecord" type="text" size="small" class="link-btn">
                <el-icon><Right /></el-icon>
                查看积分记录
              </el-button>
            </div>
          </el-form-item>
          
          <el-form-item label="注册时间" class="form-item">
            <div class="time-display">
              <el-icon class="time-icon"><Calendar /></el-icon>
              <el-text class="time-value">{{ formatDate(memberForm.registerTime) }}</el-text>
            </div>
          </el-form-item>
        </div>
      </el-form>
    </el-card>
    
    <!-- 密码修改卡片 -->
    <el-card class="password-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon class="title-icon"><Lock /></el-icon>
            <span class="title-text">修改密码</span>
          </div>
        </div>
      </template>
      
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px" class="password-form">
        <el-form-item label="当前密码" prop="oldPassword" class="form-item">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password class="custom-input">
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword" class="form-item">
          <el-input v-model="passwordForm.newPassword" type="password" show-password class="custom-input">
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword" class="form-item">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password class="custom-input">
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item class="submit-item">
          <el-button @click="changePassword" type="primary" :loading="passwordLoading" class="change-password-btn">
            <el-icon v-if="!passwordLoading"><Check /></el-icon>
            修改密码
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put } from '@/net'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { 
  User, UserFilled, Edit, Check, Close, Trophy, Medal, Star, 
  Camera, Upload, Message, Phone, Right, Calendar, 
  Lock, Key
} from '@element-plus/icons-vue'

const emit = defineEmits(['avatar-updated'])

const loading = ref(false)
const isEditing = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref()
const router = useRouter()

const memberForm = reactive({
  username: '',
  email: '',
  phone: '',
  level: '',
  points: 0,
  registerTime: '',
  avatar: ''
})

const originalForm = reactive({})

const passwordForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

// 头像上传相关 - 现在使用自定义上传方法

const passwordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loadMemberProfile = () => {
  loading.value = true
  get('/api/members/profile', {}, (data) => {
    // 完全信任后端返回的数据，包括头像信息
    Object.assign(memberForm, data)
    Object.assign(originalForm, data)
    loading.value = false
  }, (message) => {
    ElMessage.error('加载会员信息失败：' + message)
    loading.value = false
  })
}

const startEdit = () => {
  isEditing.value = true
}

const cancelEdit = () => {
  isEditing.value = false
  // 保存当前的头像信息，避免取消编辑时丢失已上传的头像
  const currentAvatar = memberForm.avatar
  Object.assign(memberForm, originalForm)
  // 恢复头像信息
  if (currentAvatar && currentAvatar !== originalForm.avatar) {
    memberForm.avatar = currentAvatar
    originalForm.avatar = currentAvatar
  }
}

// 头像相关方法
const getAvatarUrl = () => {
  if (memberForm.avatar) {
    // 如果avatar已经是完整URL，直接返回；否则拼接服务器地址
    if (memberForm.avatar.startsWith('http')) {
      return memberForm.avatar
    }
    return `http://localhost:8080${memberForm.avatar}`
  }
  return ''
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  // 文件大小限制由后端配置控制，前端不再硬编码限制
  return true
}

const handleFileChange = (file) => {
  // 文件类型验证
  const isImage = file.raw.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return
  }
  
  const formData = new FormData()
  formData.append('file', file.raw)
  
  post('/api/upload/avatar', formData, (data) => {
    // 直接使用后端返回的avatar URL，不需要重新加载用户信息
    memberForm.avatar = data
    originalForm.avatar = data
    ElMessage.success('头像上传成功')
    // 通知父组件头像已更新
    emit('avatar-updated', data)
  }, (message) => {
    ElMessage.error(message || '头像上传失败，请重试')
  })
}

const saveProfile = () => {
  loading.value = true
  const updateData = {
    email: memberForm.email,
    phone: memberForm.phone
  }
  
  put('/api/members/profile', updateData, (message) => {
    ElMessage.success(message)
    // 保存成功后，确保originalForm包含当前的avatar信息
    Object.assign(originalForm, memberForm)
    isEditing.value = false
    loading.value = false
  }, (message) => {
    ElMessage.error(message)
    loading.value = false
  })
}

const changePassword = () => {
  passwordFormRef.value.validate((valid) => {
    if (valid) {
      passwordLoading.value = true
      const resetData = {
        email: memberForm.email,
        password: passwordForm.newPassword
      }
      
      post('/api/auth/reset-password', resetData, (message) => {
        ElMessage.success(message)
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
        passwordLoading.value = false
      }, (message) => {
        ElMessage.error(message)
        passwordLoading.value = false
      })
    }
  })
}

const getLevelType = (level) => {
  switch (level) {
    case 'VIP会员': return 'success'
    case '普通会员': return 'info'
    default: return 'info'
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

// 查看积分记录
const viewPointsRecord = () => {
  router.push('/points-record')
}

// 查看等级管理
const viewLevelManagement = () => {
  router.push('/level-management')
}

onMounted(() => {
  loadMemberProfile()
})
</script>

<style scoped>
.member-profile {
  position: relative;
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 50%, #a8edea 100%);
  background-attachment: fixed;
  overflow: hidden;
}

/* 背景装饰 */
.background-decoration {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.background-decoration::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: 
    radial-gradient(circle at 20% 80%, rgba(120, 119, 198, 0.3) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 40% 40%, rgba(240, 147, 251, 0.2) 0%, transparent 50%);
  animation: backgroundMove 20s ease-in-out infinite;
}

.sport-pattern {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  animation: float 8s ease-in-out infinite;
  backdrop-filter: blur(1px);
}

.pattern-1 {
  width: 300px;
  height: 300px;
  top: 5%;
  left: 5%;
  animation-delay: 0s;
  background: linear-gradient(45deg, rgba(255, 255, 255, 0.1), rgba(102, 126, 234, 0.1));
}

.pattern-2 {
  width: 200px;
  height: 200px;
  top: 50%;
  right: 10%;
  animation-delay: 3s;
  background: linear-gradient(135deg, rgba(240, 147, 251, 0.1), rgba(255, 255, 255, 0.05));
}

.pattern-3 {
  width: 150px;
  height: 150px;
  bottom: 15%;
  left: 15%;
  animation-delay: 6s;
  background: linear-gradient(225deg, rgba(118, 75, 162, 0.1), rgba(255, 255, 255, 0.08));
}

/* 添加更多装饰元素 */
.pattern-4 {
  width: 100px;
  height: 100px;
  top: 25%;
  right: 25%;
  animation-delay: 2s;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 30% 70% 70% 30% / 30% 30% 70% 70%;
}

.pattern-5 {
  width: 80px;
  height: 80px;
  bottom: 40%;
  right: 5%;
  animation-delay: 4s;
  background: rgba(240, 147, 251, 0.1);
  border-radius: 60% 40% 30% 70% / 60% 30% 70% 40%;
}

.floating-icon {
  position: absolute;
  color: rgba(255, 255, 255, 0.12);
  font-size: 3rem;
  animation: float 10s ease-in-out infinite;
  text-shadow: 0 0 20px rgba(255, 255, 255, 0.3);
}

.icon-1 {
  top: 15%;
  right: 20%;
  animation-delay: 1s;
  color: rgba(102, 126, 234, 0.15);
}

.icon-2 {
  bottom: 30%;
  right: 10%;
  animation-delay: 3s;
  color: rgba(240, 147, 251, 0.15);
}

.icon-3 {
  top: 50%;
  left: 5%;
  animation-delay: 5s;
  color: rgba(255, 255, 255, 0.12);
}

.icon-4 {
  top: 70%;
  left: 70%;
  animation-delay: 7s;
  color: rgba(118, 75, 162, 0.15);
  font-size: 2.5rem;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg) scale(1);
  }
  33% {
    transform: translateY(-15px) rotate(120deg) scale(1.1);
  }
  66% {
    transform: translateY(-10px) rotate(240deg) scale(0.9);
  }
}

@keyframes backgroundMove {
  0%, 100% {
    transform: translateX(0) translateY(0) rotate(0deg);
  }
  25% {
    transform: translateX(5px) translateY(-10px) rotate(1deg);
  }
  50% {
    transform: translateX(-5px) translateY(-5px) rotate(-1deg);
  }
  75% {
    transform: translateX(-10px) translateY(5px) rotate(0.5deg);
  }
}

/* 主要内容 */
.content-wrapper {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

/* 卡片样式 */
.profile-card, .password-card {
  margin-bottom: 30px;
  border-radius: 25px;
  box-shadow: 
    0 25px 50px rgba(0, 0, 0, 0.15),
    0 10px 20px rgba(102, 126, 234, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(20px);
  background: linear-gradient(145deg, 
    rgba(255, 255, 255, 0.9) 0%, 
    rgba(255, 255, 255, 0.8) 50%, 
    rgba(255, 255, 255, 0.85) 100%);
  border: 2px solid rgba(255, 255, 255, 0.3);
  overflow: hidden;
  position: relative;
  transition: all 0.3s ease;
}

.profile-card:hover, .password-card:hover {
  transform: translateY(-5px);
  box-shadow: 
    0 35px 60px rgba(0, 0, 0, 0.2),
    0 15px 30px rgba(102, 126, 234, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.profile-card::before, .password-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, 
    transparent, 
    rgba(102, 126, 234, 0.5), 
    rgba(240, 147, 251, 0.5), 
    transparent);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.title-icon {
  font-size: 20px;
  color: #4facfe;
}

.title-text {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 按钮样式 */
.action-buttons {
  display: flex;
  gap: 10px;
}

.edit-btn, .save-btn, .cancel-btn {
  border-radius: 25px;
  padding: 8px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.edit-btn {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  border: none;
}

.edit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(79, 172, 254, 0.4);
}

.save-btn {
  background: linear-gradient(135deg, #56ab2f, #a8e6cf);
  border: none;
}

.cancel-btn {
  background: linear-gradient(135deg, #ff6b6b, #ffa8a8);
  border: none;
  color: white;
}

/* 表单样式 */
.profile-form, .password-form {
  padding: 20px;
}

.form-section {
  margin-bottom: 30px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 15px;
  border: 1px solid rgba(102, 126, 234, 0.1);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  padding-bottom: 10px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.2);
}

.section-icon {
  font-size: 18px;
  color: #667eea;
}

.form-item {
  margin-bottom: 20px;
}

.custom-input, .custom-select, .custom-date-picker {
  border-radius: 12px;
  transition: all 0.3s ease;
}

.custom-input:focus-within {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
  border-color: #4facfe;
}

/* 头像部分 */
.avatar-form-item {
  margin-bottom: 30px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 15px;
  border: 2px dashed rgba(102, 126, 234, 0.3);
}

.avatar-container {
  position: relative;
}

.avatar-display {
  border: 4px solid rgba(102, 126, 234, 0.2);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
}

.avatar-display:hover {
  transform: scale(1.05);
  box-shadow: 0 12px 35px rgba(0, 0, 0, 0.2);
}

.avatar-badge {
  position: absolute;
  bottom: -5px;
  right: -5px;
  width: 30px;
  height: 30px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  border: 3px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.upload-btn {
  border-radius: 25px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: none;
  padding: 10px 25px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.upload-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.upload-tip {
  color: #666;
  font-size: 12px;
  line-height: 1.4;
}

/* 等级和积分显示 */
.level-section, .points-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.1);
}

.level-display, .points-display {
  display: flex;
  align-items: center;
  gap: 10px;
}

.level-tag {
  padding: 8px 16px;
  border-radius: 20px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.points-display {
  background: linear-gradient(135deg, #ffd89b, #19547b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 600;
}

.points-icon {
  color: #f39c12;
  font-size: 20px;
}

.points-value {
  font-size: 24px;
  font-weight: 700;
}

.points-unit {
  font-size: 14px;
  color: #666;
  margin-left: 4px;
}

.time-display {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 10px;
}

.time-icon {
  color: #4facfe;
  font-size: 16px;
}

.time-value {
  color: #2c3e50;
  font-weight: 500;
}

.link-btn {
  color: #4facfe;
  font-weight: 500;
  transition: all 0.3s ease;
}

.link-btn:hover {
  color: #00f2fe;
  transform: translateX(5px);
}

/* 密码修改按钮 */
.submit-item {
  text-align: center;
  margin-top: 30px;
}

.change-password-btn {
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  border: none;
  border-radius: 25px;
  padding: 12px 40px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.change-password-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .member-profile {
    padding: 10px;
  }
  
  .content-wrapper {
    max-width: 100%;
  }
  
  .avatar-section {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .level-section, .points-section {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }
  
  .floating-icon {
    font-size: 2rem;
  }
  
  .sport-pattern {
    opacity: 0.3;
  }
}
</style>