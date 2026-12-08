<template>
  <div class="error-container">
    <div class="error-content">
      <el-icon class="error-icon" :size="120" color="#909399"><Document /></el-icon>
      <h1 class="error-code">404</h1>
      <h2 class="error-title">{{ '页面未找到' }}</h2>
      <p class="error-description">{{ '抱歉，您访问的页面不存在' }}</p>
      <el-button type="primary" size="large" @click="goHome">
        {{ '返回首页' }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Document } from '@element-plus/icons-vue'

const router = useRouter()
const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.error-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.error-content {
  text-align: center;
  padding: 40px;
}

.error-icon {
  margin-bottom: 20px;
}

.error-code {
  font-size: 72px;
  font-weight: 800;
  color: #303133;
  margin: 0 0 10px;
}

.error-title {
  font-size: 24px;
  color: #606266;
  margin: 0 0 15px;
}

.error-description {
  font-size: 16px;
  color: #909399;
  margin: 0 0 30px;
}
</style>
