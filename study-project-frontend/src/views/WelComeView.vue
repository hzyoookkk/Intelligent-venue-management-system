
<template>
  <div class="welcome-container">
    <!-- 背景装饰 -->
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="floating-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
    </div>
    
    <!-- 左侧背景图片区域 -->
    <div class="image-section">
      <el-image class="background-image" fit="cover" src="/background.png"/>
      <div class="image-overlay"></div>
    </div>
    
    <!-- 中间标题区域 -->
    <div class="welcome-content">
      <div class="welcome-header">
        <div class="logo-section">
          <div class="logo-icon">
            <el-icon size="48"><Trophy /></el-icon>
          </div>
          <h1 class="main-title">智慧体育场馆平台</h1>
        </div>
        
        <div class="description-section">
          <p class="subtitle">集成多种智能设备与管理功能</p>
          <div class="feature-list">
            <div class="feature-item">
              <el-icon class="feature-icon"><Calendar /></el-icon>
              <span>场馆预约</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><Setting /></el-icon>
              <span>智能控制</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><User /></el-icon>
              <span>会员管理</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon"><Coin /></el-icon>
              <span>积分商城</span>
            </div>
          </div>
          <p class="slogan">让场馆管理更智慧，让运动体验更舒适！</p>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录表单区域 -->
    <div class="form-section">
      <router-view v-slot="{ Component }">
        <transition name="slide-fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup>
import { Trophy, Calendar, Setting, User, Coin } from '@element-plus/icons-vue'
</script>

<style scoped>
.welcome-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

/* 背景装饰 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 200px;
  height: 200px;
  top: 10%;
  left: 5%;
  animation-delay: 0s;
}

.circle-2 {
  width: 150px;
  height: 150px;
  top: 60%;
  right: 10%;
  animation-delay: 2s;
}

.circle-3 {
  width: 100px;
  height: 100px;
  bottom: 20%;
  left: 15%;
  animation-delay: 4s;
}

.floating-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
}

.shape {
  position: absolute;
  background: rgba(255, 255, 255, 0.05);
  animation: rotate 20s linear infinite;
}

.shape-1 {
  width: 80px;
  height: 80px;
  top: 25%;
  left: 20%;
  transform: rotate(45deg);
  animation-delay: 0s;
}

.shape-2 {
  width: 60px;
  height: 60px;
  top: 70%;
  right: 25%;
  border-radius: 30%;
  animation-delay: 5s;
}

.shape-3 {
  width: 40px;
  height: 40px;
  bottom: 30%;
  left: 40%;
  clip-path: polygon(50% 0%, 0% 100%, 100% 100%);
  animation-delay: 10s;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) scale(1); }
  50% { transform: translateY(-20px) scale(1.1); }
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 左侧图片区域 */
.image-section {
  flex: 1;
  position: relative;
  z-index: 2;
}

.background-image {
  width: 100%;
  height: 100%;
  border-radius: 0 20px 20px 0;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(45deg, rgba(79, 172, 254, 0.3), rgba(0, 242, 254, 0.3));
  border-radius: 0 20px 20px 0;
}

/* 中间内容区域 */
.welcome-content {
  position: absolute;
  left: 50px;
  bottom: 50px;
  max-width: 500px;
  z-index: 3;
  color: white;
}

.welcome-header {
  text-align: left;
}

.logo-section {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  box-shadow: 0 10px 30px rgba(79, 172, 254, 0.3);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.main-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0;
  text-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
  background: linear-gradient(135deg, #ffffff 0%, #f0f8ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.description-section {
  margin-top: 20px;
}

.subtitle {
  font-size: 18px;
  margin: 0 0 25px 0;
  opacity: 0.9;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.feature-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 25px;
}

.feature-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.feature-icon {
  font-size: 20px;
  margin-right: 10px;
  color: #4facfe;
}

.feature-item span {
  font-size: 14px;
  font-weight: 500;
}

.slogan {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  color: #ffd700;
}

/* 右侧表单区域 */
.form-section {
  width: 500px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-left: 1px solid rgba(255, 255, 255, 0.2);
  z-index: 4;
  position: relative;
}

/* 过渡动画 */
.slide-fade-enter-active {
  transition: all 0.3s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.3s cubic-bezier(1.0, 0.5, 0.8, 1.0);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateX(20px);
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .welcome-content {
    left: 30px;
    bottom: 30px;
    max-width: 400px;
  }
  
  .main-title {
    font-size: 28px;
  }
  
  .form-section {
    width: 450px;
  }
}

@media (max-width: 768px) {
  .welcome-container {
    flex-direction: column;
  }
  
  .image-section {
    height: 40%;
  }
  
  .welcome-content {
    position: relative;
    left: 0;
    bottom: 0;
    padding: 20px;
    max-width: 100%;
    text-align: center;
  }
  
  .logo-section {
    justify-content: center;
  }
  
  .feature-list {
    grid-template-columns: 1fr;
  }
  
  .form-section {
    width: 100%;
    height: 60%;
  }
}
</style>
