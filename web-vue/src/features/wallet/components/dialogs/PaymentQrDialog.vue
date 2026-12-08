<template>
  <el-dialog
    v-model="visible"
    :title="dialogTitle"
    width="420px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @close="handleClose"
  >
    <div class="payment-qr-container">
      <!-- 生成中状态 -->
      <div v-if="status === 'creating'" class="status-section">
        <el-icon class="loading-icon" :size="48"><Loading /></el-icon>
        <div class="status-text">{{ '正在生成支付订单...' }}</div>
      </div>

      <!-- 二维码展示区域 -->
      <div v-if="status === 'waiting'" class="qr-section">
        <div class="qr-code-wrapper">
          <canvas ref="qrCanvas" width="240" height="240"></canvas>
        </div>

        <div class="payment-info">
          <div class="payment-amount">
            <span>{{ '支付金额' }}</span>
            <span class="amount-value">¥{{ amount.toFixed(2) }}</span>
          </div>
          <div class="payment-method-name">
            <span>{{ '支付方式' }}</span>
            <span>{{ methodLabel }}</span>
          </div>
          <div class="order-sn">
            <span>{{ '订单号' }}</span>
            <span class="sn-text">{{ orderSn }}</span>
          </div>
        </div>

        <div class="qr-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>请使用 {{ props.paymentMethod === 'wechat' ? '微信' : '支付宝' }} 扫描上方二维码完成支付</span>
        </div>

        <!-- 倒计时提示 -->
        <div v-if="countdown > 0" class="countdown-tip">
          {{ '剩余时间' }}:
          <span class="countdown-value">{{ countdown }}s</span>
        </div>
      </div>

      <!-- 支付中状态 -->
      <div v-if="status === 'paying'" class="status-section">
        <el-icon class="loading-icon" :size="48"><Loading /></el-icon>
        <div class="status-text">{{ '等待支付中...' }}</div>
        <div class="status-sub">{{ '请完成扫码支付' }}</div>
      </div>

      <!-- 支付成功状态 -->
      <div v-if="status === 'success'" class="status-section">
        <el-icon class="success-icon" :size="48"><CircleCheckFilled /></el-icon>
        <div class="status-text success-text">{{ '支付成功！' }}</div>
        <div class="status-sub">{{ '钱包余额已更新' }}</div>
      </div>

      <!-- 支付失败状态 -->
      <div v-if="status === 'failed'" class="status-section">
        <el-icon class="failed-icon" :size="48"><CircleCloseFilled /></el-icon>
        <div class="status-text failed-text">{{ '支付失败' }}</div>
        <div class="status-sub">{{ failMessage || '订单已超时或已取消' }}</div>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button v-if="status === 'waiting'" @click="handleClose">{{ '取消支付' }}</el-button>
        <el-button v-if="status === 'failed'" type="primary" @click="handleRetry">{{ '重试' }}</el-button>
        <el-button v-if="status === 'success'" type="primary" @click="handleClose">{{ '关闭' }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled, Loading, CircleCheckFilled, CircleCloseFilled } from '@element-plus/icons-vue'
import QRCode from 'qrcode'
import {
  cashierPay,
  queryPaymentResult,
  isApiSuccess,
  createRechargeOrder,
} from '@/features/wallet/api'

interface Props {
  modelValue: boolean
  amount: number
  paymentMethod: 'wechat' | 'alipay'
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void
  (e: 'success'): void
  (e: 'retry'): void
  (e: 'cancel'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()
const qrCanvas = ref<HTMLCanvasElement | null>(null)
const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
})

// 支付状态：creating -> waiting -> paying -> success/failed
const status = ref<'creating' | 'waiting' | 'paying' | 'success' | 'failed'>('creating')
const orderSn = ref('')
const payUrl = ref('')
const failMessage = ref('')
const countdown = ref(300) // 5分钟倒计时

let pollTimer: ReturnType<typeof setInterval> | null = null
let countdownTimer: ReturnType<typeof setInterval> | null = null

const dialogTitle = computed(() => {
  const map = {
    creating: '正在生成订单...',
    waiting: '扫码支付',
    paying: '等待支付',
    success: '支付成功',
    failed: '支付失败',
  }
  return map[status.value] || '扫码支付'
})

const methodLabel = computed(() => {
  return props.paymentMethod === 'wechat'
    ? '微信支付'
    : '支付宝'
})

// 生成二维码
const generateQR = async (url: string) => {
  await nextTick()
  if (qrCanvas.value) {
    try {
      await QRCode.toCanvas(qrCanvas.value, url, {
        width: 240,
        margin: 1,
        color: {
          dark: '#000000',
          light: '#ffffff',
        },
      })
    } catch (e) {
      console.error('QR code generation failed:', e)
      ElMessage.error('二维码生成失败')
    }
  }
}

// 开始支付流程
const startPayment = async () => {
  status.value = 'creating'
  countdown.value = 300

  try {
    // Step 1: 创建充值订单
    const createRes = await createRechargeOrder(props.amount)
    if (!isApiSuccess(createRes) || !createRes.data?.rechargeSn) {
      status.value = 'failed'
      failMessage.value = createRes.message || '创建订单失败'
      ElMessage.error(failMessage.value)
      return
    }

    orderSn.value = createRes.data.rechargeSn

    // Step 2: 调用收银台支付获取支付链接
    const payMethod = props.paymentMethod === 'wechat' ? 'WECHAT' : 'ALIPAY'
    const payRes = await cashierPay(payMethod, 'NATIVE', {
      orderType: 'RECHARGE',
      sn: orderSn.value,
      clientType: 'PC',
    })

    if (!isApiSuccess(payRes) || !payRes.data) {
      status.value = 'failed'
      failMessage.value = payRes.message || '获取支付链接失败'
      ElMessage.error(failMessage.value)
      return
    }

    payUrl.value = payRes.data
    status.value = 'waiting'

    // Step 3: 生成二维码
    await generateQR(payUrl.value)

    // Step 4: 开始轮询支付结果
    startPolling()
    startCountdown()
  } catch (error: any) {
    status.value = 'failed'
    failMessage.value = error?.message || '支付请求失败'
    ElMessage.error(failMessage.value)
  }
}

// 轮询支付结果
const startPolling = () => {
  if (pollTimer) clearInterval(pollTimer)

  pollTimer = setInterval(async () => {
    try {
      const result = await queryPaymentResult('RECHARGE', orderSn.value)
      if (isApiSuccess(result) && result.data === true) {
        // 支付成功
        stopPolling()
        stopCountdown()
        status.value = 'success'
        ElMessage.success('支付成功！')
        emit('success')
      }
    } catch (e) {
      // 轮询失败不提示，继续等待
      console.debug('Payment polling error:', e)
    }
  }, 2000) // 每2秒轮询一次
}

const stopPolling = () => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

// 倒计时
const startCountdown = () => {
  if (countdownTimer) clearInterval(countdownTimer)

  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      stopCountdown()
      stopPolling()
      status.value = 'failed'
      failMessage.value = '订单已超时，请重新发起支付'
      ElMessage.warning('订单已超时')
    }
  }, 1000)
}

const stopCountdown = () => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

const handleClose = () => {
  stopPolling()
  stopCountdown()
  visible.value = false
  status.value = 'creating'
  orderSn.value = ''
  payUrl.value = ''
  emit('cancel')
}

const handleRetry = () => {
  emit('retry')
  status.value = 'creating'
  orderSn.value = ''
  payUrl.value = ''
  // 重新发起支付
  startPayment()
}

// 监听对话框打开
watch(() => props.modelValue, (val) => {
  if (val && props.amount > 0) {
    startPayment()
  }
})

onUnmounted(() => {
  stopPolling()
  stopCountdown()
})
</script>

<style scoped>
.payment-qr-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0;
}

.qr-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  width: 100%;
}

.qr-code-wrapper {
  width: 240px;
  height: 240px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 12px;
}

.payment-info {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 16px;
  background: #f9fafb;
  border-radius: 8px;
  font-size: 14px;
}

.payment-amount {
  display: flex;
  justify-content: space-between;
  color: #6b7280;
}

.amount-value {
  font-size: 18px;
  font-weight: 700;
  color: #f59e0b;
}

.payment-method-name {
  display: flex;
  justify-content: space-between;
  color: #6b7280;
}

.order-sn {
  display: flex;
  justify-content: space-between;
  color: #6b7280;
  font-size: 12px;
}

.sn-text {
  font-family: monospace;
  color: #9ca3af;
}

.qr-tip {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
}

.countdown-tip {
  font-size: 13px;
  color: #ef4444;
}

.countdown-value {
  font-weight: 600;
}

.status-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 40px 0;
}

.loading-icon {
  color: #3b82f6;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.success-icon {
  color: #10b981;
}

.failed-icon {
  color: #ef4444;
}

.status-text {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.success-text {
  color: #10b981;
}

.failed-text {
  color: #ef4444;
}

.status-sub {
  font-size: 14px;
  color: #6b7280;
}

.dialog-footer {
  display: flex;
  justify-content: center;
}
</style>
