<template>
  <el-row :gutter="16" class="metric-row">
    <el-col v-for="card in cards" :key="card.label" :xs="12" :md="8" :lg="4">
      <div class="metric-card">
        <span class="metric-label">{{ card.label }}</span>
        <strong class="metric-value">{{ card.value }}</strong>
        <small v-if="card.note" class="metric-note">{{ card.note }}</small>
      </div>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { AdminSummary } from '../../types'

const props = defineProps<{
  summary?: AdminSummary | null
  loading?: boolean
}>()
const placeholder = computed(() => props.loading ? '加载中' : '-')

const cards = computed(() => [
  {
    label: '总用户数',
    value: props.summary?.totalUsers != null ? withUnit(formatNumber(props.summary.totalUsers), 'people') : placeholder.value
  },
  {
    label: '活跃用户数',
    value: props.summary?.activeUsers != null ? withUnit(formatNumber(props.summary.activeUsers), 'people') : placeholder.value
  },
  {
    label: '新增用户数',
    value: props.summary?.newUsers != null ? withUnit(formatNumber(props.summary.newUsers), 'people') : placeholder.value
  },
  {
    label: '消耗用户数',
    value: props.summary?.consumingUsers != null ? withUnit(formatNumber(props.summary.consumingUsers), 'people') : placeholder.value
  },
  {
    label: '人均请求',
    value: props.summary?.avgRequestsPerActiveUser != null
      ? withUnit(formatNumber(props.summary.avgRequestsPerActiveUser), 'times')
      : placeholder.value,
    note: '按活跃用户计算'
  },
  {
    label: '人均消耗',
    value: props.summary?.avgAmountPerActiveUser != null || props.summary?.avgQuotaPerActiveUser != null
      ? formatYuanAmount(props.summary.avgAmountPerActiveUser ?? props.summary.avgQuotaPerActiveUser)
      : placeholder.value,
    note: '按活跃用户计算'
  }
])

function withUnit(value: string, unitKey: 'times' | 'people'): string {
  const unitMap: Record<string, string> = { times: '次', people: '人' }
  const unit = unitMap[unitKey]
  return unit ? `${value} ${unit}` : value
}
</script>

<style scoped>
.metric-row {
  row-gap: 16px;
}

.metric-card {
  min-height: 116px;
  padding: 16px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 8px;
  background: var(--el-bg-color);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.metric-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.metric-value {
  font-size: 22px;
  line-height: 1.25;
  color: var(--el-text-color-primary);
  word-break: break-word;
}

.metric-note {
  color: var(--el-text-color-secondary);
  line-height: 1.35;
}
</style>
