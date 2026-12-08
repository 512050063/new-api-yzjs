
<template>
  <el-dialog
    v-model="dialogVisible"
    :title="'确认支付'"
    width="500px"
    :close-on-click-modal="!processing"
    :close-on-press-escape="!processing"
  >
    <div class="payment-confirm-content">
      <p class="description">{{ '请确认您的支付信息' }}</p>

      <div class="info-row">
        <span class="label">{{ '充值金额' }}</span>
        <span class="value">{{ formatLocalCurrency(topupAmount) }}</span>
      </div>

      <div class="info-row">
        <span class="label">{{ '实际支付' }}</span>
        <div class="payment-amount">
          <el-skeleton v-if="calculating" :rows="1" style="width: 80px;" />
          <div v-else class="amount-wrapper">
            <span class="amount">{{ formatCurrency(paymentAmount) }}</span>
            <span v-if="hasDiscount" class="original-amount">{{ formatCurrency(originalAmount) }}</span>
          </div>
        </div>
      </div>

      <div v-if="hasDiscount" class="discount-row">
        <el-tag type="success" size="large">
          <el-icon><Present /></el-icon>
          优惠 {{ formatCurrency(discountAmount) }}
        </el-tag>
      </div>

      <div class="info-row payment-method-row">
        <span class="label">{{ '支付方式' }}</span>
        <div class="method-wrapper">
          <div class="method-icon">
            {{ getPaymentIconText(paymentMethod?.type) }}
          </div>
          <span class="method-name">{{ paymentMethod?.name }}</span>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" :disabled="processing">
          {{ '取消' }}
        </el-button>
        <el-button type="primary" @click="handleConfirm" :loading="processing" :disabled="calculating">
          {{ '确认支付' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'
import { Present } from '@element-plus/icons-vue'
import type { PaymentMethod } from '../../types'
import { DEFAULT_DISCOUNT_RATE } from '../../constants'

interface Props {
  modelValue: boolean
  topupAmount: number
  paymentAmount: number
  paymentMethod: PaymentMethod | undefined
  calculating: boolean
  processing: boolean
  discountRate?: number
  usdExchangeRate?: number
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

const discountRate = computed(() => props.discountRate ?? DEFAULT_DISCOUNT_RATE)
const hasDiscount = computed(() => discountRate.value > 0 && discountRate.value < 1 && props.paymentAmount > 0)
const originalAmount = computed(() => hasDiscount.value ? props.paymentAmount / discountRate.value : 0)
const discountAmount = computed(() => hasDiscount.value ? originalAmount.value - props.paymentAmount : 0)

const formatCurrency = (amount: number): string => {
  return `$${amount.toFixed(2)}`
}

const formatLocalCurrency = (amount: number): string => {
  const rate = props.usdExchangeRate ?? 1
  const localAmount = amount * rate
  if (localAmount >= 1000000) {
    return `$${(localAmount / 1000000).toFixed(2)}M`
  }
  if (localAmount >= 1000) {
    return `$${(localAmount / 1000).toFixed(2)}K`
  }
  return `$${localAmount.toFixed(2)}`
}

const getPaymentIconText = (type?: string): string => {
  const map: Record<string, string> = {
    alipay: '支',
    wxpay: '微',
    stripe: 'St',
    creem: 'Cr',
    waffo: 'W',
    waffo_pancake: 'Wp'
  }
  return type ? (map[type] || type.charAt(0).toUpperCase()) : ''
}

const handleCancel = () => {
  dialogVisible.value = false
}

const handleConfirm = () => {
  emit('confirm')
}

watch(() => props.processing, (val) => {
  if (!val) {
    dialogVisible.value = false
  }
})
</script>

<style scoped>
.payment-confirm-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.description {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.info-row:last-of-type {
  border-bottom: none;
}

.label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.value {
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.payment-amount {
  display: flex;
  align-items: center;
}

.amount-wrapper {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.amount {
  font-size: 24px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.original-amount {
  font-size: 14px;
  color: var(--el-text-color-placeholder);
  text-decoration: line-through;
}

.discount-row {
  display: flex;
  justify-content: center;
  padding: 12px;
  background-color: var(--el-color-success-light-9);
  border-radius: 8px;
}

.payment-method-row {
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
  border-bottom: none;
}

.method-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.method-icon {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--el-color-primary);
  color: white;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.method-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
