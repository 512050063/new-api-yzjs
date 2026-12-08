<template>
  <el-row :gutter="16" class="metric-row">
    <el-col v-for="card in cards" :key="card.label" :xs="24" :sm="12" :md="8" :lg="8" :xl="8">
      <div class="metric-card">
        <span class="metric-label">
          {{ card.label }}
          <el-tooltip v-if="card.help" :content="card.help" placement="top" effect="dark">
            <el-icon class="metric-help" :title="card.help" :aria-label="card.help"><QuestionFilled /></el-icon>
          </el-tooltip>
        </span>
        <el-tooltip v-if="card.rawValue" :content="card.rawValue" placement="top" effect="dark">
          <strong class="metric-value metric-value--hint" :title="card.rawValue" :aria-label="card.rawValue">{{ card.value }}</strong>
        </el-tooltip>
        <strong v-else class="metric-value">{{ card.value }}</strong>
        <small v-if="card.note" class="metric-note">{{ card.note }}</small>
      </div>
    </el-col>
  </el-row>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { QuestionFilled } from '@element-plus/icons-vue'
import { formatNumber, formatRawYuanAmount, formatYuanAmount } from '@/utils/format'
import type { AdminSummary } from '../../types'

const props = defineProps<{
  summary?: AdminSummary | null
  loading?: boolean
}>()
const placeholder = computed(() => props.loading ? '加载中' : '-')

const cards = computed(() => [
  {
    label: '筛选期消耗金额',
    value: props.summary ? formatYuanAmount(props.summary.totalQuota) : placeholder.value,
    rawValue: props.summary ? `原始金额：${formatYuanAmount(props.summary.totalQuota)}` : undefined,
    note: props.summary ? `历史累计已消耗：${formatYuanAmount(props.summary.totalQuota)}` : undefined,
    help: props.summary ? `历史累计原始金额：${formatYuanAmount(props.summary.totalQuota)}` : undefined
  },
  {
    label: '平台剩余额度',
    value: props.summary ? formatYuanAmount(props.summary.totalBalance) : placeholder.value,
    rawValue: props.summary ? `原始金额：${formatYuanAmount(props.summary.totalBalance)}` : undefined,
    note: '按平台用户剩余额度汇总，当前业务口径为人民币额度'
  },
  {
    label: '总请求数',
    value: props.summary ? withUnit(formatNumber(props.summary.totalRequests), 'times') : placeholder.value
  },
  {
    label: '总 Token',
    value: props.summary ? `${formatNumber(props.summary.totalTokens)} Token` : placeholder.value,
    note: '输入 Token + 输出 Token'
  },
  {
    label: '活跃用户',
    value: props.summary?.activeUsers != null ? withUnit(formatNumber(props.summary.activeUsers), 'people') : placeholder.value
  },
  {
    label: '总用户数',
    value: props.summary?.totalUsers != null ? withUnit(formatNumber(props.summary.totalUsers), 'people') : placeholder.value
  },
  {
    label: '全平台 API Key',
    value: props.summary?.totalApiKeys != null
      ? withUnit(`${formatNumber(props.summary.enabledApiKeys)} / ${formatNumber(props.summary.totalApiKeys)}`, 'count')
      : placeholder.value,
    help: '启用 / 未删除总数；令牌管理页只显示当前用户自己的 API Key'
  },
  {
    label: '启用上游渠道',
    value: props.summary?.enabledChannels != null ? withUnit(formatNumber(props.summary.enabledChannels), 'count') : placeholder.value,
    help: '上游渠道指可用于转发模型请求的供应商/API 接入配置，例如 ollama、有道等。当前统计 channels 表中状态为启用且未删除的渠道数量。'
  },
  {
    label: '平均响应',
    value: props.summary?.avgResponseTime != null ? withUnit(formatNumber(props.summary.avgResponseTime), 'ms') : placeholder.value,
    note: '仅统计有响应时间样本的数据'
  }
])

function withUnit(value: string, unitKey: 'times' | 'people' | 'count' | 'ms'): string {
  const unitMap: Record<string, string> = { times: '次', people: '人', count: '个', ms: 'ms' }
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
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.metric-help {
  font-size: 14px;
  cursor: help;
  color: var(--el-text-color-placeholder);
}

.metric-value {
  font-size: 22px;
  line-height: 1.25;
  color: var(--el-text-color-primary);
  word-break: break-word;
}

.metric-value--hint {
  cursor: help;
}

.metric-note {
  color: var(--el-text-color-secondary);
  line-height: 1.35;
}
</style>
