<template>
  <el-card class="twofa-card" shadow="hover">
    <template #header>
      <div class="card-header">
        <el-icon><Lock /></el-icon>
        <span>{{ '双因素认证' }}</span>
        <span class="header-desc">{{ '为您的账户添加额外的安全层' }}</span>
      </div>
    </template>

    <div class="twofa-content">
      <div class="twofa-status">
        <div class="status-icon">
          <el-icon><Key /></el-icon>
        </div>
        <div class="status-info">
          <div class="status-title">
            {{ '两步验证' }}
            <el-tag :type="twoFAStatus.enabled ? 'success' : 'info'" size="small">
              {{ twoFAStatus.enabled ? '已启用' : '未启用' }}
            </el-tag>
          </div>
          <div class="status-desc">
            {{ twoFAStatus.enabled 
              ? `剩余备份验证码: ${twoFAStatus.backup_codes_remaining}` 
              : '为您的账户添加额外的安全层' 
            }}
          </div>
        </div>
      </div>

      <div v-if="twoFAStatus.enabled" class="twofa-actions">
        <el-button @click="openBackupDialog" :disabled="true">
          <el-icon><Refresh /></el-icon>
          {{ '重新生成备份验证码' }}
        </el-button>
        <el-button type="danger" @click="openDisableDialog" :disabled="true">
          <el-icon><CircleClose /></el-icon>
          {{ '禁用两步验证' }}
        </el-button>
      </div>

      <div v-else class="twofa-actions">
        <el-button type="primary" @click="openSetupDialog" :disabled="true">
          {{ '启用两步验证' }}
        </el-button>
      </div>
    </div>
  </el-card>

  <!-- Setup Dialog -->
  <el-dialog v-model="setupDialogVisible" :title="'设置两步验证'" width="450px">
    <div v-if="setupStep === 'qr'" class="setup-qr">
      <p class="setup-desc">{{ '请使用身份验证器应用扫描二维码' }}</p>
      <div class="qr-container" v-if="setupData?.qr_code_data">
        <img :src="setupData.qr_code_data" alt="QR Code" />
      </div>
      <p class="setup-manual">{{ '或手动输入密钥: ' }}<code>{{ setupData?.secret }}</code></p>
      <el-input 
        v-model="verifyCode" 
        :placeholder="'请输入6位验证码'"
        maxlength="6"
        class="verify-input"
      />
    </div>
    <div v-else-if="setupStep === 'backup'" class="setup-backup">
      <el-alert type="success" :title="'备份验证码'" :closable="false" show-icon>
        <template #default>
          <p>{{ '请妥善保存这些备份验证码，它们可以在您无法使用身份验证器时帮助您登录' }}</p>
        </template>
      </el-alert>
      <div class="backup-codes">
        <div v-for="(code, index) in setupData?.backup_codes" :key="index" class="backup-code">
          {{ code }}
        </div>
      </div>
    </div>
    <template #footer>
      <el-button v-if="setupStep === 'qr'" @click="setupDialogVisible = false">{{ '取消' }}</el-button>
      <el-button 
        v-if="setupStep === 'qr'" 
        type="primary" 
        @click="handleVerifyCode"
        :loading="verifying"
      >
        {{ '验证并启用' }}
      </el-button>
      <el-button v-else type="primary" @click="finishSetup">{{ '完成' }}</el-button>
    </template>
  </el-dialog>

  <!-- Disable Dialog -->
  <el-dialog v-model="disableDialogVisible" :title="'禁用两步验证'" width="400px">
    <p>{{ '您确定要禁用两步验证吗？这会降低您账户的安全性。' }}</p>
    <el-input 
      v-model="disableCode" 
      :placeholder="'请输入验证码确认'"
      class="verify-input"
    />
    <template #footer>
      <el-button @click="disableDialogVisible = false">{{ '取消' }}</el-button>
      <el-button type="danger" @click="handleDisable" :loading="disabling">
        {{ '确认禁用' }}
      </el-button>
    </template>
  </el-dialog>

  <!-- Backup Dialog -->
  <el-dialog v-model="backupDialogVisible" :title="'重新生成备份验证码'" width="450px">
    <el-alert type="warning" :title="'注意'" :closable="false" show-icon>
      <template #default>
        <p>{{ '重新生成后，旧的备份验证码将失效' }}</p>
      </template>
    </el-alert>
    <div v-if="newBackupCodes.length > 0" class="backup-codes">
      <div v-for="(code, index) in newBackupCodes" :key="index" class="backup-code">
        {{ code }}
      </div>
    </div>
    <template #footer>
      <template v-if="newBackupCodes.length > 0">
        <el-button @click="backupDialogVisible = false">{{ '关闭' }}</el-button>
      </template>
      <template v-else>
        <el-button @click="backupDialogVisible = false">{{ '取消' }}</el-button>
        <el-button 
          type="primary" 
          @click="handleRegenerateBackup"
          :loading="regenerating"
        >
          {{ '重新生成' }}
        </el-button>
      </template>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Lock, Key, Refresh, CircleClose } from '@element-plus/icons-vue'
import type { TwoFAStatus, TwoFASetupData } from '../types'

interface Props {
  loading: boolean
}

defineProps<Props>()
defineEmits<{
  (e: 'update'): void
}>()
const twoFAStatus = reactive<TwoFAStatus>({
  enabled: false,
  locked: false,
  backup_codes_remaining: 0,
})

const setupDialogVisible = ref(false)
const disableDialogVisible = ref(false)
const backupDialogVisible = ref(false)
const setupStep = ref<'qr' | 'backup'>('qr')
const setupData = ref<TwoFASetupData | null>(null)
const verifyCode = ref('')
const disableCode = ref('')
const verifying = ref(false)
const disabling = ref(false)
const regenerating = ref(false)
const newBackupCodes = ref<string[]>([])

async function openSetupDialog() {
  showUnavailable()
}

async function handleVerifyCode() {
  showUnavailable()
}

function finishSetup() {
  setupDialogVisible.value = false
  setupData.value = null
}

function openDisableDialog() {
  showUnavailable()
}

async function handleDisable() {
  showUnavailable()
}

function openBackupDialog() {
  showUnavailable()
}

async function handleRegenerateBackup() {
  showUnavailable()
}

function showUnavailable() {
  ElMessage.info('该功能暂未接入后端接口，当前版本暂不可用。')
}
</script>

<style scoped lang="scss">
.twofa-card {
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

.twofa-content {
  padding: 8px 0;
}

.twofa-status {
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

.twofa-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.setup-qr,
.setup-backup {
  text-align: center;
}

.setup-desc {
  margin-bottom: 16px;
  color: #4b5563;
}

.qr-container {
  display: flex;
  justify-content: center;
  margin: 20px 0;

  img {
    width: 200px;
    height: 200px;
  }
}

.setup-manual {
  margin-bottom: 20px;
  color: #6b7280;
  font-size: 13px;

  code {
    background: #f3f4f6;
    padding: 2px 6px;
    border-radius: 4px;
    font-family: monospace;
  }
}

.verify-input {
  margin-top: 8px;
}

.backup-codes {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-top: 16px;
}

.backup-code {
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  padding: 10px;
  font-family: monospace;
  text-align: center;
}
</style>
