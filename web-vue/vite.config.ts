import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue(), react()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 3000,
    open: true,
    proxy: {
      '/token-api': {
        target: 'http://localhost:8095',
        changeOrigin: true,
        secure: false,
      },
      '/v1': {
        target: 'http://localhost:8095/token-api',
        changeOrigin: true,
        secure: false,
      }
    }
  }
})
