<template>
  <view class="train-container">
    <!-- 顶部栏 -->
    <view class="top-bar">
      <text class="back-btn" @click="handleBack">← 返回</text>
      <text class="grid-label">{{ gridSize }}×{{ gridSize }} {{ contentType === 'letter' ? '字母' : '数字' }} {{ orderType === 'asc' ? '递增' : '递减' }}</text>
      <text class="timer">{{ formattedTime }}</text>
    </view>

    <!-- 当前目标 -->
    <view class="target-info" v-if="isPlaying">
      请点击: <text class="target-value">{{ formatCellValue(nextValue) }}</text>
    </view>

    <!-- 方格区域 -->
    <view class="grid-wrapper">
      <view class="grid" :style="gridStyle">
        <view
          v-for="(cell, idx) in cells"
          :key="idx"
          class="cell"
          :class="getCellClass(cell)"
          @click="handleClick(cell)"
          :style="cellStyle"
        >
          <text class="cell-text">{{ formatCellValue(cell.value) }}</text>
        </view>
      </view>
    </view>

    <!-- 控制按钮 -->
    <view class="controls" v-if="!finished">
      <view class="btn-row">
        <button v-if="!isPlaying && !isPaused" class="btn btn-start" @click="startGame">开始</button>
        <button v-if="isPlaying" class="btn btn-pause" @click="pauseGame">暂停</button>
        <button v-if="isPaused" class="btn btn-resume" @click="resumeGame">继续</button>
        <button v-if="isPlaying || isPaused" class="btn btn-end" @click="endGame">结束</button>
      </view>
    </view>

    <!-- 暂停遮罩 -->
    <view class="pause-overlay" v-if="isPaused">
      <text class="pause-text">已暂停</text>
      <button class="btn btn-resume large" @click="resumeGame">继续训练</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '../store/user'
import { saveScore } from '../api/index'

const props = defineProps({
  gridSize: { type: Number, default: 3 },
  contentType: { type: String, default: 'number' },
  orderType: { type: String, default: 'asc' }
})
const emit = defineEmits(['back', 'finish'])

const userStore = useUserStore()

const cells = ref([])
const isPlaying = ref(false)
const isPaused = ref(false)
const finished = ref(false)
const nextValue = ref(1)
const clickedIndices = ref([])
const startTime = ref(0)
const elapsedMs = ref(0)
const totalMs = ref(0)
let timerInterval = null

const totalCells = computed(() => props.gridSize * props.gridSize)

const gridStyle = computed(() => ({
  display: 'grid',
  gridTemplateColumns: `repeat(${props.gridSize}, 1fr)`,
  gap: props.gridSize >= 7 ? '4px' : props.gridSize >= 5 ? '6px' : '8px'
}))

const cellStyle = computed(() => {
  const size = props.gridSize
  const fs = size >= 7 ? '16px' : size >= 5 ? '20px' : '26px'
  return { fontSize: fs }
})

const formattedTime = computed(() => {
  const ms = elapsedMs.value
  const totalSeconds = Math.floor(ms / 1000)
  const minutes = Math.floor(totalSeconds / 60)
  const seconds = totalSeconds % 60
  const millis = ms % 1000
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}.${String(millis).padStart(3, '0')}`
})

const generateCells = () => {
  const total = props.gridSize * props.gridSize
  const values = []
  for (let i = 1; i <= total; i++) {
    values.push(i)
  }
  // Fisher-Yates 洗牌
  for (let i = values.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1))
    ;[values[i], values[j]] = [values[j], values[i]]
  }
  return values.map((v, idx) => ({
    value: v,
    index: idx,
    clicked: false,
    wrong: false
  }))
}

const formatCellValue = (v) => {
  if (props.contentType === 'letter') {
    return String.fromCharCode(64 + v)
  }
  return String(v)
}

const getTargetSequence = () => {
  const total = props.gridSize * props.gridSize
  if (props.orderType === 'desc') {
    return Array.from({ length: total }, (_, i) => total - i)
  }
  return Array.from({ length: total }, (_, i) => i + 1)
}

const getCellClass = (cell) => {
  if (cell.clicked) return 'cell-clicked'
  if (cell.wrong) return 'cell-wrong'
  return ''
}

const startGame = () => {
  cells.value = generateCells()
  clickedIndices.value = []
  const seq = getTargetSequence()
  nextValue.value = seq[0]
  finished.value = false
  isPlaying.value = true
  isPaused.value = false
  startTime.value = Date.now()
  totalMs.value = 0

  if (timerInterval) clearInterval(timerInterval)
  timerInterval = setInterval(() => {
    if (!isPaused.value) {
      elapsedMs.value = totalMs.value + (Date.now() - startTime.value)
    }
  }, 10)
}

const pauseGame = () => {
  if (!isPlaying.value) return
  totalMs.value += Date.now() - startTime.value
  isPaused.value = true
  isPlaying.value = false
}

const resumeGame = () => {
  if (!isPaused.value) return
  startTime.value = Date.now()
  isPlaying.value = true
  isPaused.value = false
}

const endGame = () => {
  if (timerInterval) clearInterval(timerInterval)
  if (isPlaying.value || isPaused.value) {
    totalMs.value += isPlaying.value ? (Date.now() - startTime.value) : 0
  }
  isPlaying.value = false
  isPaused.value = false
  finished.value = true
  const finalMs = totalMs.value

  saveScoreToBackend(finalMs, 0).then(() => {
    emit('finish', {
      timeUsed: finalMs,
      gridSize: props.gridSize,
      contentType: props.contentType,
      orderType: props.orderType
    })
  }).catch(() => {
    emit('finish', {
      timeUsed: finalMs,
      gridSize: props.gridSize,
      contentType: props.contentType,
      orderType: props.orderType
    })
  })
}

const handleClick = (cell) => {
  if (!isPlaying.value || cell.clicked) return

  if (cell.value === nextValue.value) {
    cell.clicked = true
    clickedIndices.value.push(cell.index)

    const seq = getTargetSequence()
    const nextIdx = clickedIndices.value.length
    if (nextIdx < seq.length) {
      nextValue.value = seq[nextIdx]
    }

    // 检查完成
    if (clickedIndices.value.length >= totalCells.value) {
      if (timerInterval) clearInterval(timerInterval)
      totalMs.value += Date.now() - startTime.value
      isPlaying.value = false
      const finalMs = totalMs.value

      saveScoreToBackend(finalMs, 1).then(() => {
        emit('finish', {
          timeUsed: finalMs,
          gridSize: props.gridSize,
          contentType: props.contentType,
          orderType: props.orderType
        })
      }).catch(() => {
        emit('finish', {
          timeUsed: finalMs,
          gridSize: props.gridSize,
          contentType: props.contentType,
          orderType: props.orderType
        })
      })
    }
  } else {
    // 错误点击反馈
    cell.wrong = true
    uni.showToast({ title: '顺序错误，请重试', icon: 'none', duration: 800 })
    setTimeout(() => { cell.wrong = false }, 400)
  }
}

const saveScoreToBackend = async (timeUsed, isCompleted) => {
  if (!userStore.isLoggedIn) return
  try {
    await saveScore({
      gridSize: props.gridSize,
      contentType: props.contentType,
      orderType: props.orderType,
      timeUsed,
      isCompleted
    })
  } catch (e) {
    console.error('保存成绩失败:', e)
  }
}

const handleBack = () => {
  if (isPlaying.value || isPaused.value) {
    if (timerInterval) clearInterval(timerInterval)
  }
  emit('back')
}

onMounted(() => {
  elapsedMs.value = 0
})

onUnmounted(() => {
  if (timerInterval) clearInterval(timerInterval)
})
</script>

<style scoped>
.train-container { min-height: 100vh; background: #1a1a2e; display: flex; flex-direction: column; padding: 10px; position: relative; }
.top-bar { display: flex; justify-content: space-between; align-items: center; padding: 10px 5px; color: #fff; }
.back-btn { font-size: 16px; color: #4a90d9; }
.grid-label { font-size: 13px; color: #aaa; }
.timer { font-size: 20px; font-weight: bold; color: #ffd700; font-family: monospace; }

.target-info { text-align: center; color: #fff; font-size: 16px; margin: 5px 0; }
.target-value { font-size: 24px; font-weight: bold; color: #ffd700; }

.grid-wrapper { flex: 1; display: flex; align-items: center; justify-content: center; padding: 10px; }
.grid { width: 100%; max-width: 400px; }
.cell { display: flex; align-items: center; justify-content: center; background: #16213e; border: 2px solid #0f3460; border-radius: 8px; aspect-ratio: 1; cursor: pointer; transition: all 0.15s; }
.cell:active { transform: scale(0.95); }
.cell-text { color: #e0e0e0; font-weight: bold; }
.cell-clicked { background: #1a5276; opacity: 0.4; }
.cell-wrong { background: #e74c3c; animation: shake 0.3s; }
@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-4px); }
  75% { transform: translateX(4px); }
}

.controls { padding: 10px 0 20px; }
.btn-row { display: flex; justify-content: center; gap: 15px; }
.btn { padding: 12px 30px; border: none; border-radius: 25px; font-size: 16px; font-weight: bold; }
.btn-start { background: #27ae60; color: #fff; }
.btn-pause { background: #f39c12; color: #fff; }
.btn-resume { background: #2980b9; color: #fff; }
.btn-end { background: #e74c3c; color: #fff; }
.large { padding: 15px 50px; font-size: 18px; }

.pause-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.8); display: flex; flex-direction: column; align-items: center; justify-content: center; z-index: 200; gap: 20px; }
.pause-text { font-size: 36px; color: #fff; font-weight: bold; }
</style>
