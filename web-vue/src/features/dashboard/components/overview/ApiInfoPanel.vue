<template>
  <el-card class="info-card">
    <template #header>
      <div class="card-header">
        <el-icon><Link /></el-icon>
        <span>API Endpoints</span>
      </div>
    </template>
    <div class="api-info-list">
      <div v-for="api in apis" :key="api.route" class="api-item">
        <div class="api-icon" :style="{ backgroundColor: api.color + '20', color: api.color }">
          <el-icon><Link /></el-icon>
        </div>
        <div class="api-details">
          <div class="api-route">{{ api.route }}</div>
          <div class="api-description">{{ api.description }}</div>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { Link } from '@element-plus/icons-vue'
import { API_INFO } from '../../constants'
import type { ApiInfoItem } from '../../types'
</script>

<style scoped>
.info-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
}

.api-info-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.api-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.api-item:hover {
  background-color: var(--el-fill-color-lighter);
}

.api-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.api-details {
  flex: 1;
  min-width: 0;
}

.api-route {
  font-weight: 600;
  color: var(--el-text-color-primary);
  font-size: 14px;
  margin-bottom: 4px;
}

.api-description {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
</style>
