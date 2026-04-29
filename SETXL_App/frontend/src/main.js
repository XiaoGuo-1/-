import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'

// 创建Vue应用实例的工厂函数
// 这是uni-app的入口文件，用于创建SSR应用
export function createApp() {
  const app = createSSRApp(App)
  const pinia = createPinia()
  
  // 注册Pinia状态管理
  app.use(pinia)
  
  return {
    app
  }
}
