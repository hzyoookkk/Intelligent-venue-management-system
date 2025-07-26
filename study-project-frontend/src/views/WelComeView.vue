
<template>
  <div style="width: 100vw;height: 100vh;overflow: hidden;display: flex;">
    <div style="flex: 1">
      <el-image style="width: 100%;height: 100%" fit="cover"
                src="/background.png"/>
    </div>
    <div class="welcome-title">
      <div style="font-size: 30px;font-weight: bold">欢迎来到我们的智慧体育场馆平台！</div>
      <div style="margin-top: 10px">本系统集成多种智能设备与管理功能，</div>
      <div style="margin-top: 10px">全面覆盖场馆预约、灯控水控、门禁识别、自助购票、财务分析等多个核心模块，</div>
      <div style="margin-top: 10px">致力于为运营者降低管理成本、提升服务效率，为用户打造高效、便捷、智能的运动体验。</div>
      <div style="margin-top: 10px">让场馆管理更智慧，让运动体验更舒适！</div>
    </div>
    <div style="width: 500px;background-color: white;z-index: 1">
      <router-view v-slot="{ Component }">
        <transition name="el-fade-in-linear" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup>

</script>

<style scoped>
.welcome-title{
  position: absolute;
  bottom: 30px;
  left: 30px;
  color: white;
  text-shadow: 0 0 10px black;
}
</style>
