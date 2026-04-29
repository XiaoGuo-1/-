// vite.config.js - Vite构建工具配置
// 用于配置前端项目的构建选项

import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

export default defineConfig({
  // 使用uni-app插件
  plugins: [
    uni()
  ],
  
  // 开发服务器配置
  server: {
    // 端口号
    port: 5173,
    // 代理配置（解决跨域问题）
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  
  // 生产构建配置
  build: {
    // 关闭source-map以减小包体积
    sourcemap: false,
    // 压缩配置
    minify: 'terser',
    // 代码分割
    rollupOptions: {
      output: {
        // 分包配置
        manualChunks: {
          'vue': ['vue'],
          'uni': ['@dcloudio/uni-app']
        }
      }
    }
  }
})
