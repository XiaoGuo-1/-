<template>
  <view class="app-container">
    <!-- 登录页（未登录时显示） -->
    <LoginPage v-if="!userStore.isLoggedIn && currentPage === 'login'" @login-success="onLoginSuccess" />

    <!-- 首页 -->
    <HomePage
      v-if="currentPage === 'home'"
      @start-train="startTrain"
    />

    <!-- 训练页（全屏） -->
    <TrainPage
      v-if="currentPage === 'train'"
      :grid-size="trainGridSize"
      :content-type="trainContentType"
      :order-type="trainOrderType"
      @back="currentPage = 'home'"
      @finish="onTrainFinish"
    />

    <!-- 结果页（全屏） -->
    <ResultPage
      v-if="currentPage === 'result'"
      :time-used="resultTimeUsed"
      :grid-size="resultGridSize"
      :content-type="resultContentType"
      :order-type="resultOrderType"
      @again="startTrain"
      @back-home="currentPage = 'home'"
    />

    <!-- 数据统计页 -->
    <StatsPage v-if="currentPage === 'stats'" />

    <!-- 设置页 -->
    <SettingsPage
      v-if="currentPage === 'settings'"
      @update-settings="onSettingsUpdate"
    />

    <!-- 底部导航栏（仅主页/统计/设置显示） -->
    <view class="tab-bar" v-if="['home', 'stats', 'settings'].includes(currentPage)">
      <view class="tab-item" :class="{ active: currentPage === 'home' }" @click="currentPage = 'home'">
        <text class="tab-icon">🏠</text>
        <text class="tab-text">首页</text>
      </view>
      <view class="tab-item" :class="{ active: currentPage === 'stats' }" @click="currentPage = 'stats'">
        <text class="tab-icon">📊</text>
        <text class="tab-text">统计</text>
      </view>
      <view class="tab-item" :class="{ active: currentPage === 'settings' }" @click="currentPage = 'settings'">
        <text class="tab-icon">⚙️</text>
        <text class="tab-text">设置</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from './store/user'
import HomePage from './pages/HomePage.vue'
import TrainPage from './pages/TrainPage.vue'
import ResultPage from './pages/ResultPage.vue'
import StatsPage from './pages/StatsPage.vue'
import SettingsPage from './pages/SettingsPage.vue'
import LoginPage from './pages/LoginPage.vue'

const userStore = useUserStore()

// 当前页面
const currentPage = ref(userStore.isLoggedIn ? 'home' : 'login')

// 训练参数
const trainGridSize = ref(3)
const trainContentType = ref('number')
const trainOrderType = ref('asc')

// 结果数据
const resultTimeUsed = ref(0)
const resultGridSize = ref(3)
const resultContentType = ref('number')
const resultOrderType = ref('asc')

const onLoginSuccess = () => {
  currentPage.value = 'home'
}

const startTrain = (params) => {
  trainGridSize.value = params.gridSize || 3
  trainContentType.value = params.contentType || 'number'
  trainOrderType.value = params.orderType || 'asc'
  currentPage.value = 'train'
}

const onTrainFinish = (result) => {
  resultTimeUsed.value = result.timeUsed
  resultGridSize.value = result.gridSize
  resultContentType.value = result.contentType
  resultOrderType.value = result.orderType
  currentPage.value = 'result'
}

const onSettingsUpdate = (settings) => {
  // 设置更新后无需额外操作
}
</script>

<style>
page {
  background-color: #f5f5f5;
  height: 100%;
}
.app-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
}
.tab-bar {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background-color: #fff;
  padding: 10px 0;
  padding-bottom: calc(10px + env(safe-area-inset-bottom));
  border-top: 1px solid #e0e0e0;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
}
.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 5px 20px;
  cursor: pointer;
}
.tab-item.active .tab-text {
  color: #4a90d9;
}
.tab-icon {
  font-size: 24px;
  margin-bottom: 4px;
}
.tab-text {
  font-size: 12px;
  color: #666;
}
</style>
