<template>
  <view class="home-container">
    <!-- 顶部标题 -->
    <view class="home-header">
      <text class="home-title">🧠 舒尔特方格</text>
      <text class="home-subtitle">提升专注力的经典训练工具</text>
    </view>

    <!-- 用户信息 -->
    <view class="user-section" @click="showUserInfo = !showUserInfo">
      <text class="user-name">{{ userStore.isLoggedIn ? (userStore.userInfo.nickname || '用户') : '未登录' }}</text>
    </view>

    <!-- 难度选择 -->
    <view class="section">
      <text class="section-title">选择难度</text>
      <view class="difficulty-grid">
        <view
          v-for="size in sizes"
          :key="size"
          class="difficulty-card"
          :class="{ selected: selectedSize === size }"
          @click="selectedSize = size"
        >
          <text class="diff-label">{{ size }}×{{ size }}</text>
          <text class="diff-desc">{{ getDifficultyDesc(size) }}</text>
          <text v-if="bestTimes[size]" class="best-time">
            最佳: {{ formatTime(bestTimes[size]) }}
          </text>
        </view>
      </view>
    </view>

    <!-- 内容类型 & 顺序 -->
    <view class="section">
      <view class="option-row">
        <text class="option-label">内容类型</text>
        <view class="option-group">
          <text :class="['option-btn', contentType === 'number' ? 'active' : '']" @click="contentType = 'number'">数字</text>
          <text :class="['option-btn', contentType === 'letter' ? 'active' : '']" @click="contentType = 'letter'">字母</text>
        </view>
      </view>
      <view class="option-row">
        <text class="option-label">顺序要求</text>
        <view class="option-group">
          <text :class="['option-btn', orderType === 'asc' ? 'active' : '']" @click="orderType = 'asc'">递增</text>
          <text :class="['option-btn', orderType === 'desc' ? 'active' : '']" @click="orderType = 'desc'">递减</text>
        </view>
      </view>
    </view>

    <!-- 开始按钮 -->
    <button class="btn-start" @click="handleStart">
      开始训练
    </button>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { getScoreStats } from '../api/index'

const emit = defineEmits(['start-train'])
const userStore = useUserStore()

const sizes = [3, 4, 5, 6, 7, 8]
const selectedSize = ref(3)
const contentType = ref('number')
const orderType = ref('asc')
const bestTimes = ref({})

const getDifficultyDesc = (size) => {
  const map = { 3: '入门', 4: '简单', 5: '普通', 6: '困难', 7: '挑战', 8: '极限' }
  return map[size] || ''
}

const formatTime = (ms) => {
  const s = Math.floor(ms / 1000)
  const m = Math.floor(s / 60)
  const sec = s % 60
  return m > 0 ? `${m}分${sec}秒` : `${sec}秒`
}

const loadBestTimes = async () => {
  if (!userStore.isLoggedIn) return
  try {
    for (const size of sizes) {
      const stats = await getScoreStats(size)
      if (stats && stats.bestTime > 0) {
        bestTimes.value[size] = stats.bestTime
      }
    }
  } catch (e) {
    // 忽略
  }
}

const handleStart = () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  emit('start-train', {
    gridSize: selectedSize.value,
    contentType: contentType.value,
    orderType: orderType.value
  })
}

onMounted(() => {
  loadBestTimes()
})
</script>

<style scoped>
.home-container { padding: 20px; min-height: 100vh; background: #f5f5f5; padding-bottom: 80px; }
.home-header { margin-bottom: 20px; }
.home-title { font-size: 28px; font-weight: bold; color: #333; display: block; }
.home-subtitle { font-size: 14px; color: #999; margin-top: 5px; display: block; }

.user-section { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 12px; padding: 15px 20px; margin-bottom: 20px; }
.user-name { font-size: 16px; color: #fff; font-weight: bold; }

.section { background: #fff; border-radius: 12px; padding: 20px; margin-bottom: 15px; }
.section-title { font-size: 16px; font-weight: bold; color: #333; display: block; margin-bottom: 15px; }

.difficulty-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; }
.difficulty-card { padding: 15px 10px; background: #f8f9fa; border-radius: 10px; text-align: center; border: 2px solid transparent; cursor: pointer; transition: all 0.2s; }
.difficulty-card.selected { background: #eef4ff; border-color: #4a90d9; }
.difficulty-card .diff-label { font-size: 18px; font-weight: bold; color: #333; display: block; }
.difficulty-card .diff-desc { font-size: 12px; color: #999; display: block; margin-top: 3px; }
.difficulty-card .best-time { font-size: 11px; color: #4a90d9; display: block; margin-top: 5px; }

.option-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.option-row:last-child { margin-bottom: 0; }
.option-label { font-size: 14px; color: #666; }
.option-group { display: flex; gap: 8px; }
.option-btn { padding: 6px 16px; border: 1px solid #ddd; border-radius: 15px; font-size: 13px; color: #666; }
.option-btn.active { background: #4a90d9; color: #fff; border-color: #4a90d9; }

.btn-start { width: 90%; margin: 0 auto; display: block; padding: 16px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; border: none; border-radius: 30px; font-size: 18px; font-weight: bold; }
</style>
