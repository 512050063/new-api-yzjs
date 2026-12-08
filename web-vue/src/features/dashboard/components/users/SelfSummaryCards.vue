<template>
  <el-row :gutter="16">
    <el-col
      v-for="(card, idx) in cardConfigs"
      :key="idx"
      :xs="12"
      :sm="8"
      :md="8"
      style="margin-bottom: 16px"
    >
      <el-card shadow="never" class="metric-card">
        <el-skeleton :loading="loading" animated>
          <template #template>
            <div class="metric-skeleton">
              <el-skeleton-item variant="text" style="width: 40%; height: 14px; margin-bottom: 8px" />
              <el-skeleton-item variant="text" style="width: 70%; height: 28px" />
            </div>
          </template>
          <template #default>
            <div class="metric-header">
              <el-icon :size="14" class="metric-icon">
                <component :is="card.icon" />
              </el-icon>
              <span class="metric-label">{{ card.label }}</span>
            </div>
            <div class="metric-value">{{ card.displayValue }}</div>
          </template>
        </el-skeleton>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  List,
  PriceTag,
  Document,
  Calendar,
  TrendCharts,
  Clock
} from '@element-plus/icons-vue'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { UserAnalysisSummary } from '../../types'

const props = defineProps<{
  data: UserAnalysisSummary | null
  loading: boolean
}>()
interface CardConfig {
  label: string
  icon: any
  displayValue: string
}

const cardConfigs = computed<CardConfig[]>(() => {
  const d = props.data
  return [
    {
      label: '调用次数',
      icon: List,
      displayValue: d ? formatNumber(d.totalRequests) : '--'
    },
    {
      label: '消费金额',
      icon: PriceTag,
      displayValue: d ? formatYuanAmount(d.totalQuota) : '--'
    },
    {
      label: 'Token 使用',
      icon: Document,
      displayValue: d ? formatNumber(d.totalTokens) : '--'
    },
    {
      label: '活跃天数',
      icon: Calendar,
      displayValue: d ? formatNumber(d.activeDays) : '--'
    },
    {
      label: '日均请求',
      icon: TrendCharts,
      displayValue: d ? formatNumber(d.avgDailyRequests) : '--'
    },
    {
      label: '日均消费',
      icon: Clock,
      displayValue: d ? formatYuanAmount(d.avgDailyQuota) : '--'
    }
  ]
})
</script>

<style scoped>
.metric-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}

.metric-card :deep(.el-card__body) {
  padding: 14px 16px;
}

.metric-skeleton {
  padding: 4px 0;
}

.metric-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.metric-icon {
  color: var(--el-text-color-placeholder);
}

.metric-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--el-text-color-placeholder);
  letter-spacing: 0;
}

.metric-value {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
  font-size: 24px;
  font-weight: 800;
  color: var(--el-text-color-primary);
  letter-spacing: -0.5px;
}

@media (max-width: 768px) {
  .metric-value {
    font-size: 20px;
  }
}
</style>
