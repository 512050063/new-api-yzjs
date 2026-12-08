<template>
  <el-card class="profile-header-card" shadow="hover">
    <template v-if="loading">
      <div class="profile-header-loading">
        <el-skeleton :rows="3" animated />
      </div>
    </template>
    <template v-else-if="profile">
      <div class="profile-header-content">
        <div class="profile-header-left">
          <el-avatar :size="80" class="profile-avatar">
            {{ userInitials }}
          </el-avatar>
          <div class="profile-info">
            <div class="profile-name-row">
              <h2 class="profile-display-name">{{ displayName }}</h2>
              <el-tag size="small" type="info">{{ roleLabel }}</el-tag>
            </div>
            <div class="profile-details">
              <span class="profile-username">@{{ profile.username }}</span>
              <span v-if="profile.email" class="profile-separator">•</span>
              <span v-if="profile.email" class="profile-email">{{ profile.email }}</span>
              <span v-if="profile.group" class="profile-separator">•</span>
              <span v-if="profile.group" class="profile-group">{{ profile.group }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="profile-stats">
        <div class="stat-item">
          <div class="stat-icon">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">{{ '当前余额' }}</div>
            <el-tooltip :content="formatRawQuota(profile.quota)" placement="top" effect="dark">
              <div
                class="stat-value stat-value--hint"
                :title="formatRawQuota(profile.quota)"
                :aria-label="formatRawQuota(profile.quota)"
              >
                {{ formatQuota(profile.quota) }}
              </div>
            </el-tooltip>
            <div class="stat-desc">{{ '剩余配额' }}</div>
          </div>
        </div>
        <div class="stat-item">
          <div class="stat-icon">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">{{ '总使用量' }}</div>
            <el-tooltip :content="formatRawQuota(usedQuota)" placement="top" effect="dark">
              <div
                class="stat-value stat-value--hint"
                :title="formatRawQuota(usedQuota)"
                :aria-label="formatRawQuota(usedQuota)"
              >
                {{ formatQuota(usedQuota) }}
              </div>
            </el-tooltip>
            <div class="stat-desc">{{ '已消耗配额' }}</div>
          </div>
        </div>
      </div>
    </template>
  </el-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Wallet, TrendCharts } from '@element-plus/icons-vue'
import { formatRawYuanAmount, formatYuanAmount } from '@/utils/format'
import type { UserProfile } from '../types'

interface Props {
  profile: UserProfile | null
  loading: boolean
}

const props = defineProps<Props>()
const displayName = computed(() => {
  if (!props.profile) return ''
  return props.profile.displayName || props.profile.display_name || props.profile.username
})

const usedQuota = computed(() => {
  return Number(props.profile?.usedQuota ?? props.profile?.used_quota ?? 0)
})

const userInitials = computed(() => {
  if (!props.profile) return ''
  const name = displayName.value
  return name.charAt(0).toUpperCase()
})

const roleLabel = computed(() => {
  if (!props.profile) return ''
  const role = props.profile.role
  if (role === 100) return '超级管理员'
  if (role === 10) return '管理员'
  return '用户'
})

function formatQuota(quota?: number): string {
  return formatYuanAmount(Number(quota || 0))
}

function formatRawQuota(quota?: number): string {
  return formatRawYuanAmount(Number(quota || 0))
}
</script>

<style scoped lang="scss">
.profile-header-card {
  border-radius: 12px;
  overflow: hidden;

  :deep(.el-card__body) {
    padding: 0;
  }
}

.profile-header-loading {
  padding: 24px;
}

.profile-header-content {
  padding: 24px;
}

.profile-header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.profile-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 28px;
  font-weight: 600;
}

.profile-info {
  flex: 1;
}

.profile-name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.profile-display-name {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
}

.profile-details {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #6b7280;
}

.profile-separator {
  color: #d1d5db;
}

.profile-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  border-top: 1px solid #e5e7eb;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-right: 1px solid #e5e7eb;

  &:last-child {
    border-right: none;
  }
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: #f3f4f6;
  color: #6b7280;

  .el-icon {
    font-size: 20px;
  }
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #6b7280;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', monospace;
  margin-bottom: 2px;
}

.stat-value--hint {
  cursor: help;
  display: inline-block;
}

.stat-desc {
  font-size: 12px;
  color: #9ca3af;
}

@media (max-width: 768px) {
  .profile-stats {
    grid-template-columns: 1fr;
  }

  .stat-item {
    border-right: none;
    border-bottom: 1px solid #e5e7eb;

    &:last-child {
      border-bottom: none;
    }
  }
}
</style>
