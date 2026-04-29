<template>
  <view class="stats-container">
    <view class="header">
      <text class="title">数据统计</text>
    </view>

    <!-- 统计卡片 -->
    <view class="stats-cards">
      <view class="stat-card">
        <text class="stat-value">{{ stats.totalCount }}</text>
        <text class="stat-label">训练总次数</text>
      </view>
      <view class="stat-card">
        <text class="stat-value">{{ formatTimeShort(stats.avgTime) }}</text>
        <text class="stat-label">平均用时</text>
      </view>
      <view class="stat-card">
        <text class="stat-value best">{{ formatTimeShort(stats.bestTime) }}</text>
        <text class="stat-label">最佳成绩</text>
      </view>
    </view>

    <!-- 难度筛选 -->
    <view class="filter-section">
      <text class="filter-label">按难度筛选：</text>
      <scroll-view class="filter-scroll" scroll-x>
        <view class="filter-options">
          <text :class="['filter-btn', filterGrid === null ? 'active' : '']" @click="filterGrid = null; loadData()">全部</text>
          <text v-for="size in [3,4,5,6,7,8]" :key="size"
            :class="['filter-btn', filterGrid === size ? 'active' : '']"
            @click="filterGrid = size; loadData()">{{ size }}×{{ size }}</text>
        </view>
      </scroll-view>
    </view>

    <!-- 趋势图（简单柱状图） -->
    <view class="chart-section" v-if="scores.length > 0">
      <text class="section-title">训练用时趋势（最近20次）</text>
      <view class="chart-container">
        <view class="chart-bars">
          <view v-for="(s, idx) in chartData" :key="idx" class="bar-item" :style="{ height: s.height + '%' }">
            <text class="bar-value">{{ formatTimeShort(s.time) }}</text>
          </view>
        </view>
        <view class="chart-labels">
          <text v-for="(s, idx) in chartData" :key="'l'+idx" class="chart-label">{{ s.label }}</text>
        </view>
      </view>
    </view>

    <!-- 历史记录列表 -->
    <view class="score-list">
      <view class="list-header">
        <text>历史记录</text>
      </view>
      <view v-if="scores.length === 0" class="empty-state">
        <text>暂无训练记录</text>
        <text class="empty-hint">快去首页开始训练吧！</text>
      </view>
      <view v-for="score in scores" :key="score.id" class="score-item">
        <view class="score-info">
          <text class="score-size">{{ score.gridSize }}×{{ score.gridSize }}
            <text class="score-type">{{ score.contentType === 'letter' ? '字母' : '数字' }} {{ score.orderType === 'asc' ? '↑' : '↓' }}</text>
          </text>
          <text class="score-date">{{ formatDate(score.createdAt) }}</text>
        </view>
        <view class="score-time">{{ formatTimeShort(score.timeUsed) }}</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { getScoreList, getScoreStats } from '../api/index'

const userStore = useUserStore()
const scores = ref([])
const filterGrid = ref(null)
const stats = ref({ totalCount: 0, avgTime: 0, bestTime: 0 })

const formatTimeShort = (ms) => {
  if (!ms) return '0秒'
  const s = Math.floor(ms / 1000)
  const m = Math.floor(s / 60)
  const sec = s % 60
  return m > 0 ? `${m}分${sec}秒` : `${sec}秒`
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getMonth()+1}月${d.getDate()}日 ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
}

const chartData = computed(() => {
  const items = scores.value.slice(0, 20)
  const maxTime = Math.max(...items.map(s => s.timeUsed), 1)
  return items.map(s => ({
    time: s.timeUsed,
    height: Math.max((s.timeUsed / maxTime) * 100, 5),
    label: formatDate(s.createdAt).slice(5)
  })).reverse()
})

const loadData = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const data = await getScoreList(1, 50, filterGrid.value)
    scores.value = data.list || []
    const statsData = await getScoreStats(filterGrid.value)
    if (statsData) {
      stats.value = { totalCount: statsData.totalCount || 0, avgTime: statsData.avgTime || 0, bestTime: statsData.bestTime || 0 }
    }
  } catch (e) {
    console.error('加载数据失败:', e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.stats-container { padding: 20px; min-height: 100vh; background: #f5f5f5; padding-bottom: 80px; }
.header { margin-bottom: 20px; }
.title { font-size: 28px; font-weight: bold; color: #333; }

.stats-cards { display: flex; gap: 10px; margin-bottom: 15px; }
.stat-card { flex: 1; background: #fff; border-radius: 12px; padding: 15px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.stat-value { display: block; font-size: 18px; font-weight: bold; color: #4a90d9; margin-bottom: 5px; }
.stat-value.best { color: #f39c12; }
.stat-label { font-size: 12px; color: #999; }

.filter-section { background: #fff; border-radius: 12px; padding: 12px 15px; margin-bottom: 15px; }
.filter-label { font-size: 13px; color: #666; display: block; margin-bottom: 8px; }
.filter-options { display: flex; gap: 8px; white-space: nowrap; }
.filter-btn { padding: 5px 14px; border: 1px solid #ddd; border-radius: 15px; font-size: 13px; color: #666; }
.filter-btn.active { background: #4a90d9; color: #fff; border-color: #4a90d9; }

.chart-section { background: #fff; border-radius: 12px; padding: 15px; margin-bottom: 15px; }
.section-title { font-size: 14px; font-weight: bold; color: #333; display: block; margin-bottom: 15px; }
.chart-container { height: 130px; display: flex; flex-direction: column; }
.chart-bars { flex: 1; display: flex; align-items: flex-end; gap: 3px; padding-bottom: 5px; }
.bar-item { flex: 1; background: linear-gradient(180deg, #667eea, #764ba2); border-radius: 3px 3px 0 0; min-height: 5px; position: relative; display: flex; align-items: flex-start; justify-content: center; }
.bar-value { font-size: 9px; color: #333; position: absolute; top: -14px; white-space: nowrap; }
.chart-labels { display: flex; gap: 3px; }
.chart-label { flex: 1; font-size: 8px; color: #999; text-align: center; }

.score-list { background: #fff; border-radius: 12px; overflow: hidden; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.list-header { padding: 15px; font-size: 16px; font-weight: bold; color: #333; border-bottom: 1px solid #f0f0f0; }
.score-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 15px; border-bottom: 1px solid #f0f0f0; }
.score-info { display: flex; flex-direction: column; gap: 3px; }
.score-size { font-size: 15px; color: #333; font-weight: bold; }
.score-type { font-size: 11px; color: #999; font-weight: normal; }
.score-date { font-size: 11px; color: #999; }
.score-time { font-size: 16px; font-weight: bold; color: #4a90d9; }
.empty-state { padding: 40px; text-align: center; color: #999; }
.empty-hint { display: block; margin-top: 10px; font-size: 14px; }
</style>
