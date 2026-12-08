<template>
  <div class="summary-cards">
    <el-card class="stats-container">
      <div class="stats-grid">
        <div class="stat-item" v-for="(card, idx) in cards" :key="card.title">
          <div class="stat-header">
            <div class="stat-label-row">
              <el-icon class="stat-icon" :size="14">
                <component :is="card.icon" />
              </el-icon>
              <span class="stat-label">{{ card.title }}</span>
            </div>
            <el-button
              v-if="card.isRechargeButton"
              type="primary"
              size="small"
              text
              class="recharge-btn"
            >
              <el-icon><Wallet /></el-icon>
              充值
            </el-button>
          </div>
          <div class="stat-value">{{ card.value }}</div>
          <div class="stat-description">{{ card.description }}</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Wallet, TrendCharts, Link } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { formatNumber, formatQuota } from '@/utils/format'

interface CardConfig {
  title: string
  icon: any
  value: string
  description: string
  isRechargeButton?: boolean
}

const authStore = useAuthStore()

const cards = computed<CardConfig[]>(() => {
  const remainQuota = authStore.user?.quota || 0
  const usedQuota = authStore.user?.used_quota || 0
  const requestCount = authStore.user?.request_count || 0

  return [
    {
      title: '当前余额',
      icon: Wallet,
      value: formatQuota(remainQuota),
      description: '剩余配额 (Tokens)',
      isRechargeButton: true
    },
    {
      title: '使用统计',
      icon: Link,
      value: formatQuota(usedQuota),
      description: '总计消费'
    },
    {
      title: '请求次数',
      icon: TrendCharts,
      value: formatNumber(requestCount),
      description: '总请求数'
    }
  ]
})
</script>

<style scoped>
.summary-cards {
  margin-bottom: 16px;
}

.stats-container {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  overflow: hidden;
}

.stats-container :deep(.el-card__body) {
  padding: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  border-right: 1px solid var(--el-border-color-lighter);
}

.stat-item {
  padding: 14px 16px;
  border-left: 1px solid var(--el-border-color-lighter);
}

.stat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.stat-label-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.stat-icon {
  color: var(--el-text-color-placeholder);
}

.stat-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--el-text-color-placeholder);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.recharge-btn {
  height: 24px;
  font-size: 12px;
  padding: 0 8px;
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
  display: none;
}

@media (min-width: 768px) {
  .stat-description {
    display: block;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
    border-right: none;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  .stat-item {
    border-left: none;
    border-top: 1px solid var(--el-border-color-lighter);
  }

  .stat-item:first-child {
    border-top: none;
  }
}
</style>
