
<template>
  <el-card class="wallet-stats-card" :body-style="{ padding: '0' }">
    <el-row :gutter="0">
      <el-col :xs="24" :sm="12" v-for="stat in stats" :key="stat.label">
        <div class="stat-item" :class="{ 'border-right': stat.borderRight }">
          <div class="stat-header">
            <el-icon :size="16" class="stat-icon">
              <component :is="stat.icon" />
            </el-icon>
            <span class="stat-label">{{ stat.label }}</span>
          </div>
          <el-tooltip v-if="stat.rawValue" :content="stat.rawValue" placement="top" effect="dark">
            <div class="stat-value stat-value--hint" :title="stat.rawValue" :aria-label="stat.rawValue">
              {{ stat.value }}
            </div>
          </el-tooltip>
          <div v-else class="stat-value">{{ stat.value }}</div>
          <div class="stat-description">{{ stat.description }}</div>
        </div>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Wallet, TrendCharts } from '@element-plus/icons-vue'
import { formatRawYuanAmount, formatYuanAmount } from '@/utils/format'
import type { UserWalletData } from '../types'

interface Props {
  user: UserWalletData | null
  loading?: boolean
}

const props = defineProps<Props>()
const stats = computed(() => [
  {
    label: '当前余额',
    value: props.loading ? '...' : formatYuanAmount(props.user?.quota ?? 0),
    rawValue: props.loading ? '' : formatRawYuanAmount(props.user?.quota ?? 0),
    description: '剩余配额',
    icon: Wallet,
    borderRight: true
  },
  {
    label: '总使用量',
    value: props.loading ? '...' : formatYuanAmount(props.user?.usedQuota ?? 0),
    rawValue: props.loading ? '' : formatRawYuanAmount(props.user?.usedQuota ?? 0),
    description: '已消耗配额',
    icon: TrendCharts,
    borderRight: false
  }
])
</script>

<style scoped>
.wallet-stats-card {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--el-border-color-lighter);
}

.stat-item {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-item.border-right {
  border-right: 1px solid var(--el-border-color-lighter);
}

.stat-header {
  display: flex;
  align-items: center;
  gap: 6px;
}

.stat-icon {
  color: var(--el-text-color-secondary);
}

.stat-label {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
}

.stat-value--hint {
  cursor: help;
  display: inline-block;
}

.stat-description {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .stat-item {
    padding: 16px;
  }

  .stat-item.border-right {
    border-right: none;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  .stat-value {
    font-size: 22px;
  }
}
</style>
