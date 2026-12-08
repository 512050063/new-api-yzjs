<template>
  <el-card shadow="never" class="actions-card">
    <template #header>
      <div class="card-header">
        <span>{{ '快捷操作' }}</span>
      </div>
    </template>
    <div class="actions-list">
      <div class="action-item" @click="router.push('/app/keys')">
        <el-icon class="action-icon"><Key /></el-icon>
        <div class="action-info">
          <div class="action-title">{{ '创建 API 密钥' }}</div>
          <div class="action-desc">{{ '管理您的 API 访问密钥' }}</div>
        </div>
        <el-icon class="action-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="action-item" @click="router.push('/app/usage-logs/common')">
        <el-icon class="action-icon"><List /></el-icon>
        <div class="action-info">
          <div class="action-title">{{ '查看使用记录' }}</div>
          <div class="action-desc">{{ '查看您的 API 调用详情' }}</div>
        </div>
        <el-icon class="action-arrow"><ArrowRight /></el-icon>
      </div>
      <div class="action-item" @click="router.push('/app/wallet')">
        <el-icon class="action-icon"><Wallet /></el-icon>
        <div class="action-info">
          <div class="action-title">{{ '充值额度' }}</div>
          <div class="action-desc">{{ '为您的账户充值' }}</div>
        </div>
        <el-icon class="action-arrow"><ArrowRight /></el-icon>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Key, List, Wallet, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
</script>

<style scoped>
.actions-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.actions-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.action-item:hover {
  background-color: var(--el-fill-color-lighter);
}

.action-icon {
  font-size: 20px;
  color: var(--el-color-primary);
}

.action-info {
  flex: 1;
  min-width: 0;
}

.action-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 2px;
}

.action-desc {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.action-arrow {
  font-size: 14px;
  color: var(--el-text-color-placeholder);
}
</style>
