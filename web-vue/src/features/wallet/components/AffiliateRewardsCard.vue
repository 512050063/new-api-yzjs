
<template>
  <el-card class="affiliate-rewards-card">
    <el-skeleton v-if="loading" :rows="4" animated />
    <div v-else class="affiliate-content">
      <div class="affiliate-header">
        <div class="icon-wrapper">
          <el-icon :size="20">
            <Share />
          </el-icon>
        </div>
        <div class="header-text">
          <h3 class="title">{{ '推广奖励' }}</h3>
          <p class="subtitle">{{ '邀请好友充值，获取奖励。随时可以将奖励转入余额。' }}</p>
        </div>
      </div>

      <div class="stats-wrapper">
        <div class="stat-item">
          <div class="stat-label">{{ '待领取' }}</div>
          <div class="stat-value">{{ formatQuota(user?.affQuota ?? 0) }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">{{ '累计获得' }}</div>
          <div class="stat-value">{{ formatQuota(user?.affHistoryQuota ?? 0) }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">{{ '邀请人数' }}</div>
          <div class="stat-value">{{ user?.affCount ?? 0 }}</div>
        </div>
      </div>

      <div class="link-wrapper">
        <el-input
          :model-value="affiliateLink"
          readonly
          class="affiliate-link"
        />
        <el-button @click="handleCopy">
          <el-icon><DocumentCopy /></el-icon>
          {{ '复制链接' }}
        </el-button>
        <el-button
          v-if="hasRewards"
          type="primary"
          @click="handleTransfer"
        >
          {{ '转入余额' }}
        </el-button>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Share, DocumentCopy } from '@element-plus/icons-vue'
import type { UserWalletData } from '../types'

interface Props {
  user: UserWalletData | null
  affiliateLink: string
  loading?: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  transfer: []
}>()

const hasRewards = computed(() => (props.user?.affQuota ?? 0) > 0)

const formatQuota = (quota: number): string => {
  if (quota >= 1000000) {
    return `${(quota / 1000000).toFixed(2)}M`
  }
  if (quota >= 1000) {
    return `${(quota / 1000).toFixed(2)}K`
  }
  return quota.toLocaleString()
}

const handleCopy = async () => {
  try {
    await navigator.clipboard.writeText(props.affiliateLink)
    ElMessage.success('链接已复制到剪贴板')
  } catch {
    ElMessage.error('复制失败，请手动复制')
  }
}

const handleTransfer = () => {
  emit('transfer')
}
</script>

<style scoped>
.affiliate-rewards-card {
  border-radius: 8px;
  background-color: var(--el-fill-color-lighter);
}

.affiliate-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.affiliate-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.icon-wrapper {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--el-bg-color);
  border-radius: 8px;
  border: 1px solid var(--el-border-color);
  color: var(--el-text-color-secondary);
}

.header-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.subtitle {
  margin: 0;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
}

.stats-wrapper {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  text-align: center;
}

.stat-label {
  font-size: 12px;
  font-weight: 500;
  color: var(--el-text-color-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
}

.link-wrapper {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.affiliate-link {
  flex: 1;
  min-width: 200px;
}

@media (max-width: 768px) {
  .stats-wrapper {
    grid-template-columns: 1fr;
  }

  .link-wrapper {
    flex-direction: column;
  }

  .affiliate-link {
    width: 100%;
  }
}
</style>
