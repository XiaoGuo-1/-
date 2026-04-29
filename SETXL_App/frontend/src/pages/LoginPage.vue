<template>
  <view class="login-container">
    <view class="login-card">
      <view class="logo-section">
        <text class="logo-icon">🧠</text>
        <text class="logo-title">舒尔特方格训练</text>
        <text class="logo-desc">专注力训练，提升注意力</text>
      </view>

      <!-- 登录模式 -->
      <view v-if="!isRegister">
        <view class="form-group">
          <input class="input" type="number" v-model="phone" placeholder="请输入手机号" maxlength="11" />
        </view>
        <view class="form-group">
          <input class="input" type="text" v-model="code" placeholder="请输入验证码" maxlength="6" />
          <button class="btn-code" @click="sendCode" :disabled="countdown > 0">
            {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
          </button>
        </view>
        <view class="remember-row">
          <label class="remember-label" @click="rememberMe = !rememberMe">
            <text :class="['check-box', rememberMe ? 'checked' : '']">
              {{ rememberMe ? '✓' : '' }}
            </text>
            <text>记住我</text>
          </label>
        </view>
        <button class="btn-primary" @click="handleLogin">登录</button>
        <view class="switch-row">
          <text @click="isRegister = true">没有账号？去注册</text>
        </view>
      </view>

      <!-- 注册模式 -->
      <view v-else>
        <view class="form-group">
          <input class="input" type="number" v-model="phone" placeholder="请输入手机号" maxlength="11" />
        </view>
        <view class="form-group">
          <input class="input" type="password" v-model="password" placeholder="设置密码（至少6位）" maxlength="20" />
        </view>
        <view class="form-group">
          <input class="input" type="text" v-model="nickname" placeholder="请输入昵称（可选）" maxlength="20" />
        </view>
        <button class="btn-primary" @click="handleRegister">注册</button>

        <view class="bind-guide">
          <text class="bind-title">注册成功后可绑定第三方账号</text>
          <text class="bind-text">Google · 微信 · 手机号</text>
          <text class="bind-hint">可在设置页中补充绑定</text>
        </view>

        <view class="switch-row">
          <text @click="isRegister = false">已有账号？去登录</text>
        </view>
      </view>

      <!-- 平台授权登录 -->
      <view class="platform-login">
        <text class="platform-title">其他方式</text>
        <view class="platform-icons">
          <view class="platform-btn" @click="quickLogin('weixin')">微信</view>
          <view class="platform-btn" @click="quickLogin('web')">游客</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '../store/user'
import { login, sendSmsCode, register, setRememberMe } from '../api/index'

const emit = defineEmits(['login-success'])
const userStore = useUserStore()

const isRegister = ref(false)
const phone = ref('')
const code = ref('')
const password = ref('')
const nickname = ref('')
const countdown = ref(0)
const rememberMe = ref(false)

const sendCode = async () => {
  if (!/^1\d{10}$/.test(phone.value)) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  try {
    await sendSmsCode(phone.value)
    uni.showToast({ title: '验证码已发送', icon: 'success' })
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
  } catch (e) {
    uni.showToast({ title: '发送失败', icon: 'none' })
  }
}

const handleLogin = async () => {
  if (!phone.value || !code.value) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  try {
    const data = await login(phone.value, code.value)
    userStore.setUserInfo(data.user)
    userStore.setToken(data.token)
    if (rememberMe.value) {
      await setRememberMe(1)
    }
    uni.showToast({ title: '登录成功', icon: 'success' })
    emit('login-success')
  } catch (e) {
    uni.showToast({ title: e.message || '登录失败', icon: 'none' })
  }
}

const handleRegister = async () => {
  if (!/^1\d{10}$/.test(phone.value)) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  if (!password.value || password.value.length < 6) {
    uni.showToast({ title: '密码至少6位', icon: 'none' })
    return
  }
  try {
    const data = await register(phone.value, password.value, nickname.value || undefined, 'web')
    userStore.setUserInfo(data.user)
    userStore.setToken(data.token)
    uni.showToast({ title: '注册成功', icon: 'success' })
    // 注册成功后直接登录，跳过绑定引导
    emit('login-success')
  } catch (e) {
    uni.showToast({ title: e.message || '注册失败', icon: 'none' })
  }
}

const quickLogin = (platform) => {
  if (platform === 'web') {
    const guestId = 'guest_' + Date.now()
    userStore.setUserInfo({ nickname: '游客' + String(Date.now()).slice(-4), platform: 'web' })
    userStore.setToken(guestId)
    emit('login-success')
  } else {
    uni.showToast({ title: '请使用微信开发者工具测试', icon: 'none' })
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.login-card {
  background: #fff;
  border-radius: 20px;
  padding: 40px 30px;
  width: 100%;
  max-width: 400px;
}
.logo-section { text-align: center; margin-bottom: 30px; }
.logo-icon { font-size: 60px; display: block; }
.logo-title { font-size: 24px; font-weight: bold; color: #333; display: block; margin-top: 10px; }
.logo-desc { font-size: 14px; color: #999; display: block; margin-top: 5px; }

.form-group { display: flex; gap: 10px; margin-bottom: 15px; }
.input { flex: 1; padding: 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; }
.btn-code { padding: 12px 15px; background: #667eea; color: #fff; border: none; border-radius: 8px; font-size: 14px; white-space: nowrap; }

.remember-row { margin-bottom: 15px; }
.remember-label { display: flex; align-items: center; gap: 8px; }
.check-box { width: 18px; height: 18px; border: 2px solid #ddd; border-radius: 3px; display: flex; align-items: center; justify-content: center; font-size: 12px; color: #fff; }
.check-box.checked { background: #667eea; border-color: #667eea; }

.btn-primary { width: 100%; padding: 14px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; border: none; border-radius: 25px; font-size: 16px; margin-bottom: 15px; }

.switch-row { text-align: center; color: #667eea; font-size: 14px; margin-bottom: 20px; }

.bind-guide { background: #f8f8f8; border-radius: 10px; padding: 15px; margin-bottom: 15px; text-align: center; }
.bind-title { display: block; font-size: 14px; color: #333; font-weight: bold; margin-bottom: 5px; }
.bind-text { display: block; font-size: 12px; color: #666; margin-bottom: 3px; }
.bind-hint { display: block; font-size: 12px; color: #999; }

.platform-login { text-align: center; }
.platform-title { font-size: 14px; color: #999; display: block; margin-bottom: 10px; }
.platform-icons { display: flex; justify-content: center; gap: 20px; }
.platform-btn { padding: 8px 20px; border: 1px solid #ddd; border-radius: 20px; font-size: 14px; color: #666; }
</style>
