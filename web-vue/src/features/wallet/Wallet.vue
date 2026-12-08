
<template>
  <div class="wallet-page">
    <div class="page-header">
      <h1 class="page-title">{{ '我的钱包' }}</h1>
      <p class="page-desc">{{ '管理您的余额和支付方式' }}</p>
    </div>

    <div class="wallet-content">
      <!-- 统计卡片 -->
      <WalletStatsCard :user="user" :loading="userLoading" />

      <!-- 充值按钮 -->
      <div class="recharge-action">
        <el-button type="primary" size="large" @click="scrollToRechargeSection" class="recharge-btn">
          <el-icon><Money /></el-icon>
          <span>{{ '立即充值' }}</span>
        </el-button>
      </div>

      <!-- 充值表单 -->
      <div class="recharge-section" id="recharge-section">
        <RechargeFormCard
          :preset-amounts="presetAmounts"
          :selected-preset="selectedPreset"
          :topup-amount="topupAmount"
          :payment-amount="topupAmount"
          :calculating="false"
          :processing="qrProcessing"
          :processing-method="selectedQrPaymentMethod"
          v-model:redemption-code="redemptionCode"
          :redeeming="redeeming"
          @select-preset="handleSelectPreset"
          @topup-amount-change="handleTopupAmountChange"
          @payment-method-select="handlePaymentMethodSelect"
          @redeem="handleRedeem"
          @open-billing="openBillingDialog"
        />
      </div>

      <!-- 推广奖励 -->
      <AffiliateRewardsCard
        :user="user"
        :affiliate-link="affiliateLink"
        :loading="affiliateLoading"
        @transfer="openTransferDialog"
      />
    </div>

    <!-- 转账对话框 -->
    <TransferDialog
      v-model="transferDialogOpen"
      :available-quota="user?.affQuota || 0"
      :transferring="transferring"
      @confirm="handleTransferConfirm"
    />

    <!-- 账单历史对话框 -->
    <BillingHistoryDialog
      v-model="billingDialogOpen"
      :is-admin="false"
    />

    <!-- 支付二维码对话框 -->
    <PaymentQrDialog
      v-model="paymentQrDialogOpen"
      :amount="topupAmount"
      :payment-method="selectedQrPaymentMethod"
      @success="handlePaymentQrSuccess"
      @cancel="handlePaymentQrCancel"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Money } from '@element-plus/icons-vue'
import WalletStatsCard from './components/WalletStatsCard.vue'
import RechargeFormCard from './components/RechargeFormCard.vue'
import AffiliateRewardsCard from './components/AffiliateRewardsCard.vue'
import TransferDialog from './components/dialogs/TransferDialog.vue'
import BillingHistoryDialog from './components/dialogs/BillingHistoryDialog.vue'
import PaymentQrDialog from './components/dialogs/PaymentQrDialog.vue'
import {
  redeemTopupCode,
  transferAffiliateQuota,
  isApiSuccess,
  getCurrentUser
} from './api'
import type {
  UserWalletData
} from './types'
// 用户数据
const user = ref<UserWalletData | null>(null)
const userLoading = ref(true)

// 充值信息
const topupAmount = ref(10)
const selectedPreset = ref<number | null>(10)
const redeeming = ref(false)

// 推广相关
const affiliateLink = ref('')
const affiliateLoading = ref(true)
const transferring = ref(false)

// 兑换码
const redemptionCode = ref('')

// 对话框状态
const transferDialogOpen = ref(false)
const billingDialogOpen = ref(false)

// 支付二维码对话框
const paymentQrDialogOpen = ref(false)
const selectedQrPaymentMethod = ref<'wechat' | 'alipay'>('wechat')
const qrProcessing = ref(false)

// 预设金额
const presetAmounts = computed(() => [10, 50, 100, 200].map(value => ({ value })))

// 加载用户数据
const fetchUser = async () => {
  userLoading.value = true
  try {
    const res = await getCurrentUser()
    if (isApiSuccess(res) && res.data) {
      user.value = res.data
    }
  } catch (error) {
    console.error('Failed to fetch user:', error)
  } finally {
    userLoading.value = false
  }
}

// 加载推广链接
const fetchAffiliateCode = async () => {
  affiliateLoading.value = true
  try {
    const res = await getCurrentUser()
    if (isApiSuccess(res) && res.data?.id) {
      affiliateLink.value = `${window.location.origin}/sign-up?aff=${res.data.affCode}`
    } else {
      affiliateLink.value = window.location.origin
    }
  } catch (error) {
    console.error('Failed to fetch affiliate code:', error)
    affiliateLink.value = window.location.origin
  } finally {
    affiliateLoading.value = false
  }
}

// 处理预设金额选择
const handleSelectPreset = (preset: { value: number }) => {
  selectedPreset.value = preset.value
  topupAmount.value = preset.value
}

// 处理充值金额变化
const handleTopupAmountChange = (amount: number) => {
  topupAmount.value = amount
  selectedPreset.value = null
}

// 处理支付方式选择
const handlePaymentMethodSelect = (method: string) => {
  if (method === 'wechat' || method === 'alipay') {
    selectedQrPaymentMethod.value = method
    qrProcessing.value = true
    paymentQrDialogOpen.value = true
  }
}

// 支付二维码支付成功回调
const handlePaymentQrSuccess = async () => {
  paymentQrDialogOpen.value = false
  qrProcessing.value = false
  await refreshData()
}

// 支付二维码取消回调
const handlePaymentQrCancel = () => {
  qrProcessing.value = false
}

// 处理兑换码
const handleRedeem = async () => {
  if (!redemptionCode.value.trim()) {
    ElMessage.warning('请输入兑换码')
    return
  }
  redeeming.value = true
  try {
    const res = await redeemTopupCode({ key: redemptionCode.value.trim() })
    if (isApiSuccess(res)) {
      ElMessage.success('兑换成功')
      redemptionCode.value = ''
      await refreshData()
    } else {
      ElMessage.error(res.message || '兑换失败')
    }
  } catch (error) {
    console.error('Failed to redeem code:', error)
    ElMessage.error('兑换失败')
  } finally {
    redeeming.value = false
  }
}

// 打开转账对话框
const openTransferDialog = () => {
  transferDialogOpen.value = true
}

// 处理转账确认
const handleTransferConfirm = async () => {
  if (!user.value || user.value.affQuota <= 0) return
  transferring.value = true
  try {
    const res = await transferAffiliateQuota({ quota: user.value.affQuota })
    if (isApiSuccess(res)) {
      ElMessage.success('转账成功')
      transferDialogOpen.value = false
      await refreshData()
    } else {
      ElMessage.error(res.message || '转账失败')
    }
  } catch (error) {
    console.error('Failed to transfer:', error)
    ElMessage.error('转账失败')
  } finally {
    transferring.value = false
  }
}

// 打开账单对话框
const openBillingDialog = () => {
  billingDialogOpen.value = true
}

// 滚动到充值区域
const scrollToRechargeSection = () => {
  const element = document.getElementById('recharge-section')
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

// 刷新所有数据
const refreshData = async () => {
  await Promise.all([
    fetchUser(),
    fetchAffiliateCode()
  ])
}

onMounted(() => {
  refreshData()
})
</script>

<style scoped>
.wallet-page {
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.page-desc {
  margin: 0;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.wallet-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.recharge-action {
  display: flex;
  justify-content: center;
}

.recharge-btn {
  font-size: 16px;
  padding: 16px 32px;
  height: auto;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.recharge-btn .el-icon {
  font-size: 20px;
}

.recharge-section {
  width: 100%;
}

@media (max-width: 768px) {
  .wallet-page {
    padding: 16px;
  }

  .page-title {
    font-size: 22px;
  }
}
</style>
