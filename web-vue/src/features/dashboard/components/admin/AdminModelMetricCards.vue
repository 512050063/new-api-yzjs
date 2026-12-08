<template>
  <div class="metric-row">
    <div v-for="card in cards" :key="card.label" class="metric-card">
      <span class="metric-label">{{ card.label }}</span>
      <strong class="metric-value">{{ card.value }}</strong>
      <small v-if="card.note" class="metric-note">{{ card.note }}</small>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { AdminSummary } from '../../types'

const props = defineProps<{
  summary?: AdminSummary | null
  periodDays: number
  loading?: boolean
}>()
const placeholder = computed(() => props.loading ? '加载中' : '-')

const cards = computed(() => [
  {
    label: '累计请求',
    value: props.summary ? withUnit(formatNumber(props.summary.totalRequests), 'times') : placeholder.value
  },
  {
    label: '筛选期消耗金额',
    value: props.summary ? formatYuanAmount(props.summary.totalQuota) : placeholder.value,
    note: '按当前筛选期用量汇总，当前业务口径为人民币额度'
  },
  {
    label: '累计 Token',
    value: props.summary ? `${formatNumber(props.summary.totalTokens)} Token` : placeholder.value
  },
  {
    label: '使用模型数',
    value: props.summary?.usedModels != null ? withUnit(formatNumber(props.summary.usedModels), 'count') : placeholder.value
  },
  {
    label: '日均请求',
    value: props.summary && props.periodDays > 0
      ? withUnit(formatNumber((props.summary.totalRequests ?? 0) / props.periodDays), 'times')
      : placeholder.value,
    note: '按当前筛选周期计算'
  }
])

function withUnit(value: string, unitKey: 'times' | 'count'): string {
  const unitMap: Record<string, string> = { times: '次', count: '个' }
  const unit = unitMap[unitKey]
  return unit ? `${value} ${unit}` : value
}
</script>

<style scoped>
.metric-row {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 16px;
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

@media (max-width: 1200px) {
  .metric-row {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .metric-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
