import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'node:path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import compression from 'vite-plugin-compression'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: 'src/auto-imports.d.ts',
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/components.d.ts',
    }),
    compression({
      algorithm: 'gzip',
      ext: '.gz',
      threshold: 10240,
      deleteOriginFile: false,
    }),
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),
    },
  },
  css: {
    preprocessorOptions: {
      scss: {
        // Element Plus 主题色注入（火焰橙 #FF6B00）
        // 这些变量在所有 .scss 文件中可用，确保按需加载的组件也能获取主题色
        additionalData: `$--el-color-primary: #FF6B00;\n$--el-color-primary-light-3: #FF8833;\n$--el-color-primary-light-5: #FFA566;\n$--el-color-primary-light-7: #FFC499;\n$--el-color-primary-light-8: #FFD4B3;\n$--el-color-primary-light-9: #FFE4CC;\n$--el-color-success: #52C41A;\n$--el-color-warning: #FAAD14;\n$--el-color-danger: #FF4D4F;\n$--el-color-info: #909399;\n`,
        api: 'modern-compiler',
      },
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    chunkSizeWarningLimit: 1000,
    rollupOptions: {
      output: {
        manualChunks: {
          echarts: ['echarts', 'vue-echarts'],
          'element-plus': ['element-plus', '@element-plus/icons-vue'],
        },
      },
    },
  },
})
