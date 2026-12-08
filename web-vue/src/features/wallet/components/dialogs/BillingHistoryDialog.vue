
<template>
  <el-dialog
    v-model="dialogVisible"
    :title="'账单历史'"
    width="700px"
    :close-on-click-modal="false"
  >
    <div class="billing-history-content">
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          :placeholder="'搜索订单号...'"
          clearable
          style="flex: 1; max-width: 400px;"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="pageSize" style="width: 120px; margin-left: 12px;">
          <el-option label="10条/页" :value="10" />
          <el-option label="20条/页" :value="20" />
          <el-option label="50条/页" :value="50" />
          <el-option label="100条/页" :value="100" />
        </el-select>
      </div>

      <div class="records-wrapper">
        <el-skeleton v-if="loading" :rows="5" animated />
        <el-empty v-else-if="records.length === 0" :description="'暂无账单记录'" />
        <div v-else class="records-list">
          <div v-for="record in records" :key="record.id" class="record-item">
            <div class="record-header">
              <div class="trade-info">
                <span class="trade-no">{{ getRecordOrderNo(record) }}</span>
                <el-button
                  v-if="!copiedRecordId"
                  link
                  type="primary"
                  size="small"
                  @click="handleCopy(getRecordOrderNo(record), record.id)"
                >
                  <el-icon><DocumentCopy /></el-icon>
                  {{ '复制' }}
                </el-button>
                <el-icon v-else class="copied-icon"><Check /></el-icon>
              </div>
              <el-tag :type="getStatusType(getRecordStatus(record))" size="small">
                {{ getStatusText(getRecordStatus(record)) }}
              </el-tag>
            </div>
            <div class="record-details">
              <div class="detail-item">
                <span class="detail-label">{{ '支付方式' }}</span>
                <span class="detail-value">{{ getPaymentMethodName(getRecordPaymentMethod(record)) }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">{{ '充值金额' }}</span>
                <span class="detail-value amount">{{ formatNumber(getRecordAmount(record)) }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">{{ '支付金额' }}</span>
                <span class="detail-value payment">{{ formatNumber(getRecordAmount(record)) }}</span>
              </div>
            </div>
            <div class="record-time">{{ formatTimestamp(getRecordTime(record)) }}</div>
            <div v-if="isAdmin && getRecordStatus(record) === 'pending'" class="admin-actions">
              <el-button
                type="primary"
                size="small"
                :loading="completingRecordId === record.id"
                @click="handleCompleteOrder(getRecordOrderNo(record), record.id)"
              >
                {{ '完成订单' }}
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="!loading && records.length > 0" class="pagination-wrapper">
        <span class="pagination-info">
          {{ `显示 ${paginationMeta.start} - ${paginationMeta.end} / ${paginationMeta.total}` }}
        </span>
        <el-pagination
          v-model:current-page="page"
          :total="total"
          :page-size="pageSize"
          layout="prev, pager, next"
          :small="true"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="confirmDialogVisible"
      :title="'确认完成订单'"
      width="400px"
    >
      <p>{{ '您确定要手动完成此订单吗？用户将收到相应的配额。' }}</p>
      <template #footer>
        <el-button @click="confirmDialogVisible = false" :disabled="completing">{{ '取消' }}</el-button>
        <el-button type="primary" @click="confirmCompleteOrder" :loading="completing">{{ '确认' }}</el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, DocumentCopy, Check } from '@element-plus/icons-vue'
import { getUserBillingHistory, getAllBillingHistory, completeOrder } from '../../api'
import type { TopupRecord } from '../../types'
import { isApiSuccess } from '@/utils/axios'

interface Props {
  modelValue: boolean
  isAdmin?: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const records = ref<TopupRecord[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('')
const copiedRecordId = ref<number | null>(null)
const confirmDialogVisible = ref(false)
const completingRecordId = ref<number | null>(null)
const completingTradeNo = ref<string>('')
const completing = ref(false)

const isAdmin = computed(() => props.isAdmin ?? false)
const paginationMeta = computed(() => ({
  start: (page.value - 1) * pageSize.value + 1,
  end: Math.min(page.value * pageSize.value, total.value),
  total: total.value,
}))

const loadData = async () => {
  loading.value = true
  try {
    const api = isAdmin.value ? getAllBillingHistory : getUserBillingHistory
    const res = await api(page.value, pageSize.value, searchKeyword.value)
    if (isApiSuccess(res)) {
      const data = res.data as { records?: TopupRecord[]; items?: TopupRecord[]; total?: number } | undefined
      records.value = (data?.records || data?.items || []) as TopupRecord[]
      total.value = data?.total || 0
    }
  } catch (error) {
    console.error('Failed to load billing history:', error)
    ElMessage.error('加载账单历史失败')
  } finally {
    loading.value = false
  }
}

watch(dialogVisible, (val) => {
  if (val) {
    page.value = 1
    searchKeyword.value = ''
    loadData()
  }
})

const handleSearch = () => {
  page.value = 1
  loadData()
}

const handlePageChange = (newPage: number) => {
  page.value = newPage
  loadData()
}

const handleCopy = async (tradeNo: string, recordId: number) => {
  try {
    await navigator.clipboard.writeText(tradeNo)
    copiedRecordId.value = recordId
    ElMessage.success('已复制')
    setTimeout(() => {
      copiedRecordId.value = null
    }, 2000)
  } catch {
    ElMessage.error('复制失败')
  }
}

const normalizeStatus = (status?: string) => {
  const upperStatus = status?.toUpperCase()
  if (upperStatus === 'PAID') return 'success'
  if (upperStatus === 'UNPAID') return 'pending'
  if (upperStatus === 'CLOSED' || upperStatus === 'CANCELLED' || upperStatus === 'EXPIRED') return 'expired'
  return status || ''
}

const getRecordOrderNo = (record: TopupRecord) => {
  return record.rechargeSn || record.trade_no || '-'
}

const getRecordStatus = (record: TopupRecord) => {
  return normalizeStatus(record.payStatus || record.status)
}

const getRecordPaymentMethod = (record: TopupRecord) => {
  if (record.paymentPluginId === 'redemption_code') {
    return 'redemption_code'
  }
  return record.rechargeWay || record.payment_method || record.paymentPluginId || '-'
}

const getRecordAmount = (record: TopupRecord) => {
  return record.rechargeMoney ?? record.amount ?? record.money ?? 0
}

const getRecordTime = (record: TopupRecord) => {
  return record.payTime || record.createTime || record.createdAt || record.create_time
}

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    success: 'success',
    pending: 'warning',
    expired: 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    success: '成功',
    pending: '待处理',
    expired: '已过期'
  }
  return map[status] || status
}

const getPaymentMethodName = (method: string) => {
  const map: Record<string, string> = {
    alipay: '支付宝',
    wxpay: '微信支付',
    ALIPAY: '支付宝',
    WECHAT: '微信支付',
    WECHAT_PAY: '微信支付',
    redemption_code: '兑换码',
    '兑换码': '兑换码',
    stripe: 'Stripe',
    creem: 'Creem',
    waffo: 'Waffo',
    waffo_pancake: 'Waffo Pancake'
  }
  return map[method] || method
}

const formatNumber = (num: number) => {
  return `¥${Number(num || 0).toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 2,
  })}`
}

const formatTimestamp = (timestamp?: string | number) => {
  if (!timestamp) return '-'
  if (typeof timestamp === 'string') {
    return new Date(timestamp).toLocaleString('zh-CN')
  }
  const milliseconds = timestamp > 10_000_000_000 ? timestamp : timestamp * 1000
  return new Date(milliseconds).toLocaleString('zh-CN')
}

const handleCompleteOrder = (tradeNo: string, recordId: number) => {
  completingTradeNo.value = tradeNo
  completingRecordId.value = recordId
  confirmDialogVisible.value = true
}

const confirmCompleteOrder = async () => {
  if (!completingTradeNo.value) return

  completing.value = true
  try {
    const res = await completeOrder({ trade_no: completingTradeNo.value })
    if (isApiSuccess(res)) {
      ElMessage.success('订单已完成')
      confirmDialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch {
    ElMessage.error('操作失败')
  } finally {
    completing.value = false
    completingTradeNo.value = ''
    completingRecordId.value = null
  }
}
</script>

<style scoped>
.billing-history-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.records-wrapper {
  min-height: 200px;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-item {
  padding: 16px;
  background: var(--panel-muted);
  border-radius: 8px;
  border: 1px solid var(--panel-border);
}

.record-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.trade-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.trade-no {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
  font-size: 14px;
  color: var(--el-text-color-primary);
}

.copied-icon {
  color: var(--el-color-success);
  font-size: 16px;
}

.record-details {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 8px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.detail-value {
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.detail-value.amount {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
}

.detail-value.payment {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
  color: var(--el-color-danger);
}

.record-time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.admin-actions {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
  display: flex;
  justify-content: flex-end;
}

.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.pagination-info {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .record-details {
    grid-template-columns: 1fr;
  }

  .pagination-wrapper {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
