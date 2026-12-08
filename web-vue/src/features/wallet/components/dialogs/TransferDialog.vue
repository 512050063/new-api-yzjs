
<template>
  <el-dialog
    v-model="dialogVisible"
    :title="'转入余额'"
    width="400px"
    :close-on-click-modal="!transferring"
    :close-on-press-escape="!transferring"
  >
    <div class="transfer-content">
      <div class="info-row">
        <span class="label">{{ '待领取奖励' }}</span>
        <span class="value">{{ formatQuota(availableQuota) }}</span>
      </div>

      <el-divider />

      <el-alert type="info" :closable="false" style="margin-bottom: 16px;">
        <span v-html="transferMessage"></span>
      </el-alert>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" :disabled="transferring">
          {{ '取消' }}
        </el-button>
        <el-button type="primary" @click="handleConfirm" :loading="transferring">
          {{ '确认转入' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed } from 'vue'
interface Props {
  modelValue: boolean
  availableQuota: number
  transferring: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: []
}>()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const transferMessage = computed(() => {
  const quota = formatQuota(props.availableQuota)
  return `您将把 <strong>${quota}</strong> 奖励配额转入余额。`
})

const formatQuota = (quota: number): string => {
  if (quota >= 1000000) {
    return `${(quota / 1000000).toFixed(2)}M`
  }
  if (quota >= 1000) {
    return `${(quota / 1000).toFixed(2)}K`
  }
  return quota.toLocaleString()
}

const handleCancel = () => {
  dialogVisible.value = false
}

const handleConfirm = () => {
  emit('confirm')
}
</script>

<style scoped>
.transfer-content {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

.label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.value {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
