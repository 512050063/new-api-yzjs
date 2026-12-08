<template>
  <div class="logs-page">
    <el-card class="logs-card">
      <el-tabs v-model="activeTab" class="logs-tabs">
        <el-tab-pane label="通用日志" name="common">
          <CommonLogs />
        </el-tab-pane>
        <el-tab-pane label="任务日志" name="task">
          <TaskLogs />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { CommonLogs, TaskLogs } from '@/features/usage-logs'

const activeTab = ref('common')
</script>

<style scoped>
.logs-page {
  width: 100%;
}

.logs-card {
  border: none;
  border-radius: 0;
}

.logs-card :deep(.el-card__body) {
  padding: 0;
}

.logs-tabs {
  padding: 0 20px;
}

.logs-tabs :deep(.el-tabs__content) {
  padding: 20px 0 0 0;
}
</style>
