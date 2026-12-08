<template>
  <el-row :gutter="16">
    <el-col
      v-for="(card, idx) in cardConfigs"
      :key="idx"
      :xs="12"
      :sm="12"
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
            <div v-if="card.note" class="metric-note">{{ card.note }}</div>
          </template>
        </el-skeleton>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Wallet, TrendCharts, List, Key, PriceTag, Document } from '@element-plus/icons-vue'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { OverviewData } from '../../types'

const props = defineProps<{
  data: OverviewData | null
  loading: boolean
}>()
interface CardConfig {
  label: string
  icon: any
  displayValue: string
  note?: string
}

const cardConfigs = computed<CardConfig[]>(() => {
  const d = props.data
  return [
    {
      label: '当前余额',
      icon: Wallet,
      displayValue: d ? formatYuanAmount(d.balance) : '--',
      note: '账号当前可用余额'
    },
    {
      label: '累计已用额度',
      icon: TrendCharts,
      displayValue: d ? formatYuanAmount(d.usedQuota) : '--',
      note: '账号历史累计消耗'
    },
    {
      label: '筛选期请求',
      icon: List,
      displayValue: d ? formatNumber(d.totalRequests) : '--',
      note: d ? `${d.startDate} ${'至'} ${d.endDate}` : undefined
    },
    {
      label: 'API 密钥',
      icon: Key,
      displayValue: d ? `${formatNumber(d.enabledTokenCount ?? 0)} / ${formatNumber(d.tokenCount)}` : '--',
      note: '启用 / 未删除总数'
    },
    {
      label: '筛选期消费金额',
      icon: PriceTag,
      displayValue: d ? formatYuanAmount(d.totalQuota) : '--',
      note: '来自当前筛选期调用记录'
    },
    {
      label: '筛选期 Token',
      icon: Document,
      displayValue: d ? `${formatNumber(d.totalTokens)} Token` : '--',
      note: '输入 Token + 输出 Token'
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

.metric-note {
  margin-top: 4px;
  font-size: 12px;
  line-height: 1.35;
  color: var(--el-text-color-placeholder);
}

@media (max-width: 768px) {
  .metric-value {
    font-size: 20px;
  }
}
</style>
