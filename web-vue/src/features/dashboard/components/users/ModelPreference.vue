<template>
  <el-card shadow="never" class="table-card">
    <template #header>
      <div class="card-header">
        <span>{{ '模型偏好' }}</span>
      </div>
    </template>
    <div v-loading="loading">
      <el-table
        v-if="props.data.length > 0"
        :data="props.data"
        stripe
        size="small"
        style="width: 100%"
      >
        <el-table-column prop="modelName" :label="'模型'" min-width="120" />
        <el-table-column prop="requestCount" :label="'请求次数'" min-width="100">
          <template #default="{ row }">
            {{ formatNumber(row.requestCount) }}
          </template>
        </el-table-column>
        <el-table-column prop="tokenUsed" :label="'Token'" min-width="100">
          <template #default="{ row }">
            {{ formatNumber(row.tokenUsed) }}
          </template>
        </el-table-column>
        <el-table-column prop="quotaUsed" :label="'消耗金额（元）'" min-width="100">
          <template #default="{ row }">
            {{ formatYuanAmount(row.quotaUsed) }}
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!loading && props.data.length === 0" class="empty-state">
        <el-empty :image-size="80" :description="'暂无模型偏好数据'" />
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { ModelPreferenceItem } from '../../types'

const props = defineProps<{
  data: ModelPreferenceItem[]
  loading: boolean
}>()
</script>

<style scoped>
.table-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}
</style>
