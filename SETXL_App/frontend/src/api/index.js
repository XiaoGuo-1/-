// api.js - API接口封装
import { useUserStore } from '../store/user'

const BASE_URL = 'http://localhost:8080/api'

const request = async (url, method = 'GET', data = {}) => {
  const userStore = useUserStore()
  const config = {
    url: BASE_URL + url,
    method,
    header: {
      'Content-Type': 'application/json',
      'Authorization': userStore.token ? `Bearer ${userStore.token}` : ''
    },
    data
  }
  return new Promise((resolve, reject) => {
    uni.request({
      ...config,
      success: (res) => {
        if (res.statusCode === 200 && res.data.code === 200) {
          resolve(res.data.data)
        } else if (res.statusCode === 200 && res.data.code === 400) {
          reject(new Error(res.data.message || '请求失败'))
        } else if (res.statusCode === 401) {
          userStore.logout()
          reject(new Error('请重新登录'))
        } else {
          reject(new Error(res.data.message || '请求失败'))
        }
      },
      fail: () => reject(new Error('网络请求失败'))
    })
  })
}

export const sendSmsCode = (phone) => request('/user/sendCode', 'POST', { phone })

export const login = (phone, code) => request('/user/login', 'POST', { phone, code })

export const register = (phone, password, nickname, platform) =>
  request('/user/register', 'POST', { phone, password, nickname, platform })

export const platformLogin = (platform, openId, nickname, avatar) =>
  request('/user/platformLogin', 'POST', { platform, openId, nickname, avatar })

export const getUserInfo = () => request('/user/info', 'GET')

export const setRememberMe = (rememberMe) => request('/user/rememberMe', 'POST', { rememberMe })

export const saveScore = (data) => request('/score/save', 'POST', data)

export const getScoreList = (page = 1, pageSize = 50, gridSize) => {
  let url = `/score/list?page=${page}&pageSize=${pageSize}`
  if (gridSize) url += `&gridSize=${gridSize}`
  return request(url, 'GET')
}

export const getScoreStats = (gridSize) => {
  let url = '/score/stats'
  if (gridSize) url += `?gridSize=${gridSize}`
  return request(url, 'GET')
}

export const getAllSettings = () => request('/settings/all', 'GET')

export const saveSetting = (key, value) => request('/settings/save', 'POST', { key, value })

export const getBindings = () => request('/user/bindings', 'GET')

export const bindAccount = (platform, platformAccount, platformNickname) =>
  request('/user/bind', 'POST', { platform, platformAccount, platformNickname })

export const unbindAccount = (bindingId) =>
  request('/user/unbind', 'POST', { bindingId })
