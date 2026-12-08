<template>
  <el-card class="info-card">
    <template #header>
      <div class="card-header">
        <el-icon><Document /></el-icon>
        <span>System Announcements</span>
      </div>
    </template>
    <el-scrollbar height="250px">
      <div class="announcement-list">
        <div v-for="(item, index) in announcements" :key="index" class="announcement-item">
          <div class="announcement-icon" :class="`type-${item.type || 'default'}`">
            <el-icon><Document /></el-icon>
          </div>
          <div class="announcement-content">
            <p class="announcement-text">{{ item.content }}</p>
            <p class="announcement-extra" v-if="item.extra">{{ item.extra }}</p>
          </div>
        </div>
        <el-empty v-if="!announcements" description="No announcements" />
      </div>
    </el-scrollbar>
  </el-card>
</template>

<script setup lang="ts">
import { Document } from '@element-plus/icons-vue'
import { ANNOUNCEMENTS } from '../../constants'
import type { AnnouncementItem } from '../../types'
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

.announcement-list {
  padding: 8px 0;
}

.announcement-item {
  display: flex;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
  transition: background-color 0.2s;
}

.announcement-item:last-child {
  border-bottom: none;
}

.announcement-item:hover {
  background-color: var(--el-fill-color-lighter);
}

.announcement-icon {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.announcement-icon.type-default {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.announcement-icon.type-success {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.announcement-icon.type-warning {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.announcement-icon.type-error {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.announcement-content {
  flex: 1;
  min-width: 0;
}

.announcement-text {
  margin: 0 0 4px;
  color: var(--el-text-color-primary);
  font-size: 14px;
}

.announcement-extra {
  margin: 0;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
