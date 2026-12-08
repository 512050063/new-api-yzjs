<template>
  <el-card class="passkey-card" shadow="hover">
    <template #header>
      <div class="card-header">
        <el-icon><Key /></el-icon>
        <span>{{ 'Passkey 登录' }}</span>
        <span class="header-desc">{{ '使用 Passkey 无需输入密码即可登录' }}</span>
      </div>
    </template>

    <div class="passkey-content">
      <div class="passkey-status">
        <div class="status-icon">
          <el-icon><Lock /></el-icon>
        </div>
        <div class="status-info">
          <div class="status-title">
            {{ 'Passkey 认证' }}
            <el-tag :type="passkeyEnabled ? 'success' : 'info'" size="small">
              {{ passkeyEnabled ? '已启用' : '未启用' }}
            </el-tag>
          </div>
          <div class="status-desc">
            最后使用: {{ lastUsed }}
          </div>
        </div>
      </div>

      <div v-if="passkeyEnabled" class="passkey-actions">
        <el-button type="danger" @click="handleRemove" :disabled="true">
          <el-icon><Delete /></el-icon>
          {{ '移除 Passkey' }}
        </el-button>
      </div>

      <div v-else class="passkey-actions">
        <el-button 
          type="primary" 
          @click="handleRegister" 
          :disabled="true"
        >
          {{ '启用 Passkey' }}
        </el-button>
      </div>

      <div v-if="!supported && !passkeyEnabled" class="passkey-warning">
        <el-icon><Warning /></el-icon>
        <div>
          <p class="warning-title">{{ '此设备不支持 Passkey' }}</p>
          <p class="warning-desc">{{ '请使用支持生物识别或安全密钥的兼容浏览器或设备来注册 Passkey' }}</p>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Key, Lock, Delete, Warning } from '@element-plus/icons-vue'

const passkeyEnabled = ref(false)
const supported = ref(true)
const lastUsed = computed(() => '未使用')

async function handleRegister() {
  ElMessage.info('该功能暂未接入后端接口，当前版本暂不可用。')
}

async function handleRemove() {
  ElMessage.info('该功能暂未接入后端接口，当前版本暂不可用。')
}
</script>

<style scoped lang="scss">
.passkey-card {
  border-radius: 12px;

  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #e5e7eb;
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;

  .el-icon {
    color: #667eea;
  }

  .header-desc {
    margin-left: auto;
    font-size: 14px;
    font-weight: 400;
    color: #6b7280;
  }
}

.passkey-content {
  padding: 8px 0;
}

.passkey-status {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 20px;
}

.status-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 8px;
  background: #f3f4f6;
  color: #4b5563;

  .el-icon {
    font-size: 24px;
  }
}

.status-info {
  flex: 1;
}

.status-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.status-desc {
  font-size: 14px;
  color: #6b7280;
}

.passkey-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.passkey-warning {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-top: 20px;
  padding: 16px;
  background: #fffbeb;
  border-radius: 8px;
  border: 1px solid #fef3c7;

  .el-icon {
    color: #f59e0b;
    font-size: 20px;
    flex-shrink: 0;
    margin-top: 2px;
  }

  .warning-title {
    font-weight: 600;
    color: #92400e;
    margin-bottom: 4px;
  }

  .warning-desc {
    font-size: 13px;
    color: #78350f;
  }
}
</style>
