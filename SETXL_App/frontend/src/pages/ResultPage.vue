<template>
  <view class="result-container">
    <view class="result-card">
      <text class="result-emoji">{{ isNewRecord ? '🎉' : '✅' }}</text>
      <text class="result-title">{{ isNewRecord ? '新纪录！' : '训练完成' }}</text>

      <view class="result-info">
        <view class="info-row">
          <text class="info-label">难度</text>
          <text class="info-value">{{ gridSize }}×{{ gridSize }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">内容</text>
          <text class="info-value">{{ contentType === 'letter' ? '字母' : '数字' }} {{ orderType === 'asc' ? '递增' : '递减' }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">本次用时</text>
          <text class="info-value highlight">{{ formatTime(timeUsed) }}</text>
        </view>
        <view class="info-row" v-if="bestTime > 0">
          <text class="info-label">历史最佳</text>
          <text class="info-value">{{ formatTime(bestTime) }}</text>
        </view>
        <view class="info-row" v-if="bestTime > 0">
          <text class="info-label">差距</text>
          <text class="info-value" :class="isNewRecord ? 'green' : 'red'">
            {{ isNewRecord ? '-' : '+' }}{{ formatTime(Math.abs(timeUsed - bestTime)) }}
          </text>
        </view>
      </view>

      <view class="btn-group">
        <button class="btn btn-primary" @click="$emit('again')">再来一次</button>
        <button class="btn btn-secondary" @click="$emit('back-home')">返回首页</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { getScoreStats } from '../api/index'

const props = defineProps({
  timeUsed: { type: Number, default: 0 },
  gridSize: { type: Number, default: 3 },
  contentType: { type: String, default: 'number' },
  orderType: { type: String, default: 'asc' }
})

defineEmits(['again', 'back-home'])

const userStore = useUserStore()
const bestTime = ref(0)

const isNewRecord = computed(() => bestTime.value === 0 || props.timeUsed < bestTime.value)

const formatTime = (ms) => {
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  const millis = ms % 1000
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}.${String(millis).padStart(3, '0')}`
}

onMounted(async () => {
  if (!userStore.isLoggedIn) return
  try {
    const stats = await getScoreStats(props.gridSize)
    if (stats && stats.bestTime > 0) {
      bestTime.value = stats.bestTime
    }
  } catch (e) {
    // 忽略
  }
})
</script>

<style scoped>
.result-container { min-height: 100vh; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); display: flex; align-items: center; justify-content: center; padding: 20px; }
.result-card { background: #fff; border-radius: 20px; padding: 40px 30px; width: 100%; max-width: 380px; text-align: center; }
.result-emoji { font-size: 60px; display: block; margin-bottom: 10px; }
.result-title { font-size: 24px; font-weight: bold; color: #333; display: block; margin-bottom: 25px; }

.result-info { margin-bottom: 30px; }
.info-row { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.info-label { font-size: 14px; color: #999; }
.info-value { font-size: 16px; color: #333; font-weight: bold; }
.info-value.highlight { color: #667eea; font-size: 20px; }
.info-value.green { color: #27ae60; }
.info-value.red { color: #e74c3c; }

.btn-group { display: flex; flex-direction: column; gap: 10px; }
.btn { width: 100%; padding: 14px; border-radius: 25px; font-size: 16px; font-weight: bold; border: none; }
.btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.btn-secondary { background: #f5f5f5; color: #666; }
</style>
