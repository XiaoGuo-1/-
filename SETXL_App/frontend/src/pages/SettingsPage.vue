<template>
  <view class="settings-container">
    <view class="header">
      <text class="title">设置</text>
    </view>

    <!-- 训练参数设置 -->
    <view class="section">
      <text class="section-title">训练参数</text>
      <view class="setting-item">
        <text class="setting-label">默认方格尺寸</text>
        <view class="setting-btns">
          <text v-for="s in [3,4,5,6,7,8]" :key="s"
            :class="['btn-sm', defaultGridSize === s ? 'active' : '']"
            @click="defaultGridSize = s; saveTrainParam('defaultGridSize', s)">{{ s }}×{{ s }}</text>
        </view>
      </view>
      <view class="setting-item">
        <text class="setting-label">默认内容类型</text>
        <view class="setting-btns">
          <text :class="['btn-sm', defaultContentType === 'number' ? 'active' : '']"
            @click="defaultContentType = 'number'; saveTrainParam('defaultContentType', 'number')">数字</text>
          <text :class="['btn-sm', defaultContentType === 'letter' ? 'active' : '']"
            @click="defaultContentType = 'letter'; saveTrainParam('defaultContentType', 'letter')">字母</text>
        </view>
      </view>
      <view class="setting-item">
        <text class="setting-label">默认顺序要求</text>
        <view class="setting-btns">
          <text :class="['btn-sm', defaultOrderType === 'asc' ? 'active' : '']"
            @click="defaultOrderType = 'asc'; saveTrainParam('defaultOrderType', 'asc')">递增</text>
          <text :class="['btn-sm', defaultOrderType === 'desc' ? 'active' : '']"
            @click="defaultOrderType = 'desc'; saveTrainParam('defaultOrderType', 'desc')">递减</text>
        </view>
      </view>
    </view>

    <!-- 提醒设置 -->
    <view class="section">
      <text class="section-title">每日提醒</text>
      <view class="setting-item">
        <text class="setting-label">开启每日训练提醒</text>
        <text :class="['toggle', reminderEnabled ? 'on' : '']" @click="toggleReminder">
          {{ reminderEnabled ? '已开启' : '已关闭' }}
        </text>
      </view>
      <view class="setting-item" v-if="reminderEnabled">
        <text class="setting-label">提醒时间</text>
        <view class="time-picker">
          <text v-for="h in reminderHours" :key="h"
            :class="['btn-sm', reminderHour === h ? 'active' : '']"
            @click="reminderHour = h; saveTrainParam('reminderHour', String(h))">{{ h }}:00</text>
        </view>
      </view>
      <view class="setting-hint">
        <text>开启后将在设定时间推送训练提醒</text>
      </view>
    </view>

    <!-- 账号绑定管理 -->
    <view class="section" v-if="userStore.isLoggedIn">
      <text class="section-title">账号绑定管理</text>
      <view class="setting-item" v-for="b in bindings" :key="b.id">
        <text class="setting-label">{{ getPlatformName(b.platform) }}: {{ b.platformNickname || b.platformAccount }}</text>
        <text class="btn-unbind" @click="handleUnbind(b.id)">解绑</text>
      </view>
      <view class="setting-item" v-if="bindings.length === 0">
        <text class="setting-hint">暂无第三方账号绑定</text>
      </view>
      <view class="bind-actions">
        <text class="btn-bind" @click="showBindModal = true">+ 绑定账号</text>
      </view>
      <view class="setting-hint">
        <text>绑定后可以使用第三方账号快捷登录，至少保留一种登录方式</text>
      </view>
    </view>

    <!-- 账号绑定弹窗 -->
    <view class="modal" v-if="showBindModal">
      <view class="modal-content">
        <text class="modal-title">绑定第三方账号</text>
        <view class="platform-list">
          <view class="platform-item" @click="simulateBind('google')">Google</view>
          <view class="platform-item" @click="simulateBind('weixin')">微信</view>
          <view class="platform-item" @click="simulateBind('phone')">手机号</view>
        </view>
        <button class="btn-close" @click="showBindModal = false">取消</button>
      </view>
    </view>

    <!-- 使用说明 -->
    <view class="section">
      <text class="section-title">使用说明</text>
      <view class="help-content">
        <text class="help-title">什么是舒尔特方格？</text>
        <text class="help-text">舒尔特方格是一种经典的注意力训练工具，通过在方格中按顺序点击数字或字母，可以有效提升视觉搜索能力和专注力。</text>
        <text class="help-title">训练方法</text>
        <text class="help-text">1. 选择难度（3×3~8×8）\n2. 点击「开始」按钮\n3. 从最小到最大按顺序点击所有方格\n4. 用时越短代表注意力越集中</text>
        <text class="help-title">训练益处</text>
        <text class="help-text">- 提升注意力和专注力\n- 增强视觉搜索能力\n- 锻炼反应速度\n- 缓解脑力疲劳\n- 预防认知衰退</text>
      </view>
    </view>

    <!-- 版本信息 -->
    <view class="version-info">
      <text>版本 2.0.0</text>
      <text>舒尔特方格训练 App</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../store/user'
import { getAllSettings, saveSetting, getBindings, bindAccount, unbindAccount } from '../api/index'

const emit = defineEmits(['update-settings'])
const userStore = useUserStore()

const defaultGridSize = ref(3)
const defaultContentType = ref('number')
const defaultOrderType = ref('asc')
const reminderEnabled = ref(false)
const reminderHour = ref(9)
const reminderHours = [8, 9, 10, 18, 19, 20]
const bindings = ref([])
const showBindModal = ref(false)

const getPlatformName = (p) => {
  const map = { google: 'Google', weixin: '微信', phone: '手机号' }
  return map[p] || p
}

const loadSettings = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const settings = await getAllSettings()
    if (settings.defaultGridSize) defaultGridSize.value = Number(settings.defaultGridSize)
    if (settings.defaultContentType) defaultContentType.value = settings.defaultContentType
    if (settings.defaultOrderType) defaultOrderType.value = settings.defaultOrderType
    if (settings.reminderEnabled) reminderEnabled.value = settings.reminderEnabled === 'true'
    if (settings.reminderHour) reminderHour.value = Number(settings.reminderHour)
  } catch (e) {
    console.error('加载设置失败:', e)
  }
}

const loadBindings = async () => {
  if (!userStore.isLoggedIn) return
  try {
    bindings.value = await getBindings()
  } catch (e) {
    console.error('加载绑定失败:', e)
  }
}

const saveTrainParam = async (key, value) => {
  if (!userStore.isLoggedIn) return
  try {
    await saveSetting(key, String(value))
    emit('update-settings', { key, value })
    uni.showToast({ title: '已保存', icon: 'success' })
  } catch (e) {
    console.error('保存设置失败:', e)
  }
}

const toggleReminder = () => {
  reminderEnabled.value = !reminderEnabled.value
  saveTrainParam('reminderEnabled', reminderEnabled.value)
}

const handleUnbind = async (bindingId) => {
  try {
    const res = await unbindAccount(bindingId)
    uni.showToast({ title: '解绑成功', icon: 'success' })
    loadBindings()
  } catch (e) {
    uni.showToast({ title: e.message || '解绑失败', icon: 'none' })
  }
}

const simulateBind = async (platform) => {
  showBindModal.value = false
  const fakeAccount = platform + '_' + String(Date.now()).slice(-6)
  try {
    await bindAccount(platform, fakeAccount, platform + '用户')
    uni.showToast({ title: '绑定成功', icon: 'success' })
    loadBindings()
  } catch (e) {
    uni.showToast({ title: e.message || '绑定失败', icon: 'none' })
  }
}

onMounted(() => {
  loadSettings()
  loadBindings()
})
</script>

<style scoped>
.settings-container { padding: 20px; min-height: 100vh; background: #f5f5f5; padding-bottom: 80px; }
.header { margin-bottom: 20px; }
.title { font-size: 28px; font-weight: bold; color: #333; }
.section { background: #fff; border-radius: 12px; padding: 20px; margin-bottom: 15px; }
.section-title { font-size: 16px; font-weight: bold; color: #333; display: block; margin-bottom: 15px; }
.setting-item { display: flex; align-items: center; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
.setting-item:last-child { border-bottom: none; }
.setting-label { font-size: 14px; color: #333; }
.setting-hint { font-size: 12px; color: #999; margin-top: 10px; display: block; }

.btn-sm { padding: 4px 12px; border: 1px solid #ddd; border-radius: 12px; font-size: 12px; color: #666; margin: 0 3px; }
.btn-sm.active { background: #4a90d9; color: #fff; border-color: #4a90d9; }
.setting-btns { display: flex; gap: 5px; }

.toggle { padding: 6px 16px; background: #ddd; border-radius: 15px; font-size: 12px; color: #fff; }
.toggle.on { background: #27ae60; }

.time-picker { display: flex; gap: 5px; }
.btn-unbind { color: #e74c3c; font-size: 13px; }
.btn-bind { display: inline-block; color: #4a90d9; font-size: 14px; margin-top: 10px; }
.bind-actions { margin-top: 10px; }

.modal { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; align-items: center; justify-content: center; z-index: 200; }
.modal-content { background: #fff; border-radius: 16px; padding: 25px; width: 80%; max-width: 320px; text-align: center; }
.modal-title { font-size: 18px; font-weight: bold; color: #333; display: block; margin-bottom: 20px; }
.platform-list { margin-bottom: 15px; }
.platform-item { padding: 12px; border: 1px solid #eee; border-radius: 10px; margin-bottom: 8px; font-size: 14px; color: #333; }
.btn-close { width: 100%; padding: 12px; background: #f5f5f5; border: none; border-radius: 10px; font-size: 14px; color: #666; }

.help-content { }
.help-title { display: block; font-size: 14px; font-weight: bold; color: #333; margin-top: 15px; margin-bottom: 5px; }
.help-title:first-child { margin-top: 0; }
.help-text { display: block; font-size: 13px; color: #666; line-height: 1.8; white-space: pre-line; }

.version-info { text-align: center; padding: 20px; color: #ccc; font-size: 12px; }
</style>
