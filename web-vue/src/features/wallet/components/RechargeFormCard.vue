
<template>
  <el-card class="recharge-form-card">
    <template #header>
      <div class="card-header">
        <div class="header-left">
          <el-icon :size="18" class="header-icon">
            <Wallet />
          </el-icon>
          <span class="card-title">{{ '充值' }}</span>
          <span class="card-subtitle">{{ '选择金额和支付方式' }}</span>
        </div>
        <el-button v-if="onOpenBilling" type="info" @click="onOpenBilling">
          <el-icon><Document /></el-icon>
          {{ '账单历史' }}
        </el-button>
      </div>
    </template>

    <div>
      <div class="recharge-content">
        <!-- 预设金额 -->
        <div class="section">
          <div class="section-label">{{ '金额' }}</div>
          <div class="preset-amounts">
            <el-button
              v-for="preset in presetAmounts"
              :key="preset.value"
              :class="{ 'is-selected': selectedPreset === preset.value }"
              class="preset-btn"
              @click="handleSelectPreset(preset)"
            >
              <div class="preset-value">¥{{ preset.value }}</div>
            </el-button>
          </div>
        </div>

        <!-- 自定义金额 -->
        <div class="section">
          <div class="section-label">{{ '自定义金额' }}</div>
          <div class="custom-amount-wrapper">
            <el-input-number
              v-model="localAmount"
              :min="0.01"
              :step="1"
              :precision="2"
              class="custom-amount-input"
              controls-position="right"
              :placeholder="'请输入金额'"
              @change="handleAmountChange"
            />
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="section">
          <div class="section-label">{{ '支付方式' }}</div>
          <div class="payment-methods">
            <el-button
              :disabled="topupAmount <= 0 || processing"
              :loading="processing && processingMethod === 'wechat'"
              class="payment-method-btn"
              @click="handlePaymentMethodSelect('wechat')"
            >
              <div class="payment-method-icon wechat">{{ '微' }}</div>
              <span class="payment-method-name">{{ '微信支付' }}</span>
            </el-button>
            <el-button
              :disabled="topupAmount <= 0 || processing"
              :loading="processing && processingMethod === 'alipay'"
              class="payment-method-btn"
              @click="handlePaymentMethodSelect('alipay')"
            >
              <div class="payment-method-icon alipay">{{ '支' }}</div>
              <span class="payment-method-name">{{ '支付宝' }}</span>
            </el-button>
          </div>
        </div>
      </div>

      <!-- 兑换码 -->
      <div class="section redemption-section">
        <div class="section-label">
          <el-icon><Present /></el-icon>
          {{ '有兑换码？' }}
        </div>
        <div class="redemption-wrapper">
          <el-input
            v-model="localRedemptionCode"
            :placeholder="'请输入兑换码'"
            class="redemption-input"
            @keyup.enter="handleRedeem"
          />
          <el-button
            type="primary"
            :loading="redeeming"
            @click="handleRedeem"
          >
            {{ '兑换' }}
          </el-button>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { Wallet, Document, Present } from '@element-plus/icons-vue'

interface PresetAmount {
  value: number
}

interface Props {
  presetAmounts: PresetAmount[]
  selectedPreset: number | null
  topupAmount: number
  paymentAmount: number
  calculating: boolean
  processing?: boolean
  processingMethod?: string
  redemptionCode: string
  redeeming: boolean
  loading?: boolean
  onOpenBilling?: () => void
}

const props = withDefaults(defineProps<Props>(), {
  processing: false,
  processingMethod: '',
  loading: false,
  onOpenBilling: undefined
})
const emit = defineEmits<{
  selectPreset: [preset: PresetAmount]
  topupAmountChange: [amount: number]
  paymentMethodSelect: [method: string]
  redeem: []
  'update:redemptionCode': [code: string]
}>()

const localAmount = ref(props.topupAmount.toString())
const localRedemptionCode = ref(props.redemptionCode)

watch(() => props.topupAmount, (val) => {
  if (val > 0) {
    localAmount.value = val.toString()
  }
})

watch(() => props.redemptionCode, (val) => {
  localRedemptionCode.value = val
})

watch(localRedemptionCode, (val) => {
  emit('update:redemptionCode', val)
})

const handleSelectPreset = (preset: PresetAmount) => {
  emit('selectPreset', preset)
}

const handleAmountChange = (value: number | undefined) => {
  if (value !== undefined) {
    emit('topupAmountChange', value)
  }
}

const handlePaymentMethodSelect = (method: string) => {
  emit('paymentMethodSelect', method)
}

const handleRedeem = () => {
  emit('redeem')
}
</script>

<style scoped>
.recharge-form-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.header-icon {
  color: var(--el-text-color-primary);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.card-subtitle {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

.recharge-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.section-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--el-text-color-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  display: flex;
  align-items: center;
  gap: 6px;
}

.preset-amounts {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.preset-btn {
  height: auto;
  padding: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color);
}

.preset-btn:hover {
  border-color: var(--el-color-primary);
}

.preset-btn.is-selected {
  border-color: var(--el-color-primary);
  background-color: rgba(var(--el-color-primary-rgb), 0.08);
}

.preset-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.custom-amount-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.custom-amount-input {
  flex: 1;
  min-width: 200px;
}

.payment-methods {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.payment-method-btn {
  height: auto;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
  border: 1px solid var(--el-border-color);
}

.payment-method-btn:hover {
  border-color: var(--el-color-primary);
}

.payment-method-icon {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.payment-method-icon.wechat {
  background-color: #07c160;
}

.payment-method-icon.alipay {
  background-color: #1677ff;
}

.payment-method-name {
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.redemption-section {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.redemption-wrapper {
  display: flex;
  gap: 12px;
}

.redemption-input {
  flex: 1;
}
</style>
