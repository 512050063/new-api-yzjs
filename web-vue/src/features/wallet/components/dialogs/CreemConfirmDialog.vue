
<template>
  <el-dialog
    v-model="dialogVisible"
    :title="'确认 Creem 支付'"
    width="400px"
    :close-on-click-modal="!processing"
    :close-on-press-escape="!processing"
  >
    <div class="creem-confirm-content">
      <div v-if="product" class="product-info">
        <div class="info-row">
          <span class="label">{{ '产品名称' }}</span>
          <span class="value">{{ product.name }}</span>
        </div>
        <div class="info-row">
          <span class="label">{{ '充值配额' }}</span>
          <span class="value quota">{{ formatQuota(product.quota) }}</span>
        </div>
        <div class="info-row">
          <span class="label">{{ '支付金额' }}</span>
          <span class="value price">{{ product.currency }} {{ product.price.toFixed(2) }}</span>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" :disabled="processing">
          {{ '取消' }}
        </el-button>
        <el-button type="primary" @click="handleConfirm" :loading="processing">
          {{ '确认支付' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { CreemProduct } from '../../types'

interface Props {
  modelValue: boolean
  product: CreemProduct | null
  processing: boolean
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
.creem-confirm-content {
  display: flex;
  flex-direction: column;
}

.product-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.info-row:not(:last-child) {
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.value {
  font-size: 16px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.value.quota {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
}

.value.price {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-color-primary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
