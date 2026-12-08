<template>
  <el-card class="info-card">
    <template #header>
      <div class="card-header">
        <el-icon><Platform /></el-icon>
        <span>System Status</span>
      </div>
    </template>
    <div class="uptime-container">
      <div v-loading="loading" element-loading-text="Loading status...">
        <div v-if="systemStatus.length > 0" class="status-list">
          <div v-for="group in systemStatus" :key="group.categoryName" class="status-group">
            <div class="group-title">{{ group.categoryName }}</div>
            <div class="group-items">
              <div v-for="monitor in group.monitors" :key="monitor.name" class="monitor-item">
                <div class="monitor-indicator" :class="getStatusClass(monitor.status)"></div>
                <div class="monitor-info">
                  <div class="monitor-name">{{ monitor.name }}</div>
                  <div class="monitor-uptime">{{ monitor.uptime }}% uptime</div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="No status data available" />
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Platform } from '@element-plus/icons-vue'
import { getUptimeStatus } from '../../api'
import type { UptimeGroupResult } from '../../types'
import { isApiSuccess } from '@/utils/axios'

const loading = ref(false)
const systemStatus = ref<UptimeGroupResult[]>([])

const getStatusClass = (status: number) => {
  if (status === 1) return 'status-up'
  if (status === 0) return 'status-down'
  return 'status-unknown'
}

const fetchStatus = async () => {
  loading.value = true
  try {
    const res = await getUptimeStatus()
    if (isApiSuccess(res) && res.data) {
      systemStatus.value = res.data
    }
  } catch (error) {
    console.error('Failed to fetch system status:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStatus()
})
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

.uptime-container {
  max-height: 250px;
  overflow-y: auto;
}

.status-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.group-title {
  font-weight: 600;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.group-items {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.monitor-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border-radius: 8px;
  background-color: var(--el-fill-color-lighter);
}

.monitor-indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.monitor-indicator.status-up {
  background-color: #67c23a;
  box-shadow: 0 0 0 4px rgba(103, 194, 58, 0.2);
}

.monitor-indicator.status-down {
  background-color: #f56c6c;
  box-shadow: 0 0 0 4px rgba(245, 108, 108, 0.2);
}

.monitor-indicator.status-unknown {
  background-color: #909399;
  box-shadow: 0 0 0 4px rgba(144, 147, 153, 0.2);
}

.monitor-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.monitor-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.monitor-uptime {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
</style>
