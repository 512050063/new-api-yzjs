<template>
  <div class="model-stat-cards">
    <div class="stats-grid">
      <el-card v-for="(card, idx) in cards" :key="idx" shadow="never" class="stat-card">
        <div class="stat-label-row">
          <el-icon class="stat-icon" :size="14">
            <component :is="card.icon" />
          </el-icon>
          <span class="stat-label">{{ card.label }}</span>
        </div>
        <div v-if="loading" class="loading-skeleton">
          <div class="skeleton-value" />
          <div class="skeleton-desc" />
        </div>
        <div v-else>
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-description">{{ card.description }}</div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { List, PriceTag, Document, TrendCharts, Star } from '@element-plus/icons-vue'
import { formatNumber, formatYuanAmount, safeDivide } from '@/utils/format'
import type { ModelsSummary } from '../../types'

const props = defineProps<{
  summary: ModelsSummary | null
  loading: boolean
  days?: number
}>()
const cards = computed(() => {
  const s = props.summary
  const totalRequests = s?.totalRequests ?? 0
  const totalQuota = s?.totalQuota ?? 0
  const totalTokens = s?.totalTokens ?? 0
  const dayCount = props.days ?? 1

  return [
    {
      label: '累计请求',
      icon: List,
      value: formatNumber(totalRequests),
      description: '总请求次数'
    },
    {
      label: '消费金额',
      icon: PriceTag,
      value: formatYuanAmount(totalQuota),
      description: '筛选期消费金额'
    },
    {
      label: 'Token 使用',
      icon: Document,
      value: formatNumber(totalTokens),
      description: '总 Token 消耗'
    },
    {
      label: '日均请求',
      icon: TrendCharts,
      value: formatNumber(safeDivide(totalRequests, dayCount)),
      description: '平均每日请求数'
    },
    {
      label: '日均 Token',
      icon: Star,
      value: formatNumber(safeDivide(totalTokens, dayCount)),
      description: '平均每日 Token 消耗'
    }
  ]
})
</script>

<style scoped>
.model-stat-cards {
  margin-bottom: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
}

@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}

.stat-card :deep(.el-card__body) {
  padding: 16px;
}

.stat-label-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.stat-icon {
  color: var(--el-text-color-placeholder);
}

.stat-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--el-text-color-placeholder);
  letter-spacing: 0;
}

.stat-value {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
  font-size: 24px;
  font-weight: 800;
  color: var(--el-text-color-primary);
  letter-spacing: -0.5px;
  margin-bottom: 4px;
}

.stat-description {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}

.loading-skeleton {
  margin-top: 6px;
}

.skeleton-value {
  height: 28px;
  width: 80px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
  margin-bottom: 6px;
}

.skeleton-desc {
  height: 14px;
  width: 100px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 2px;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style>
