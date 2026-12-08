<template>
  <el-card shadow="never" class="recent-card">
    <template #header>
      <div class="card-header">
        <span>{{ '最近使用记录' }}</span>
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
        <el-table-column prop="createdAt" :label="'调用时间'" min-width="160">
          <template #default="{ row }">
            {{ row.createdAt }}
          </template>
        </el-table-column>
        <el-table-column prop="quota" :label="'消耗金额（元）'" min-width="100">
          <template #default="{ row }">
            {{ formatYuanAmount(row.quota) }}
          </template>
        </el-table-column>
        <el-table-column prop="tokenUsed" :label="'Token'" min-width="80">
          <template #default="{ row }">
            {{ formatNumber(row.tokenUsed) }}
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!loading && props.data.length === 0" class="empty-state">
        <el-empty :image-size="80" :description="'暂无调用记录'" />
      </div>
      <div v-if="props.data.length > 0" class="view-more">
        <el-button text type="primary" @click="goToUsageLogs">
          {{ '查看更多' }}
        </el-button>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { RecentUsageItem } from '../../types'

const props = defineProps<{
  data: RecentUsageItem[]
  loading: boolean
}>()
const router = useRouter()
const goToUsageLogs = () => {
  router.push('/app/usage-logs/common')
}
</script>

<style scoped>
.recent-card {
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

.view-more {
  text-align: center;
  padding: 8px 0;
}
</style>
