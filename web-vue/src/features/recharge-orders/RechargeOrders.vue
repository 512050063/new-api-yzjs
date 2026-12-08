<template>
  <div class="recharge-orders-container">
    <div class="content-header">
      <div class="header-left">
        <h1 class="page-title">{{ '充值订单' }}</h1>
      </div>
      <div class="header-right">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            :placeholder="'订单号 / 用户名'"
            prefix-icon="Search"
            clearable
            style="width: 300px"
          />
          <el-select v-model="filterStatus" :placeholder="'支付状态'" clearable style="width: 120px">
            <el-option :label="'未支付'" value="UNPAID" />
            <el-option :label="'已支付'" value="PAID" />
          </el-select>
          <el-button type="primary" @click="fetchOrders">{{ '查询' }}</el-button>
          <el-button @click="resetFilters">{{ '重置' }}</el-button>
        </div>
      </div>
    </div>

    <div class="table-section">
      <el-table
        :data="orders"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column prop="rechargeSn" :label="'订单号'" width="200" />
        <el-table-column prop="userId" :label="'用户 ID'" width="100" />
        <el-table-column prop="userName" :label="'用户名'" width="150" />
        <el-table-column prop="rechargeMoney" :label="'充值金额'" width="120">
          <template #default="{ row }">
            ¥{{ row.rechargeMoney?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="rechargeWay" :label="'充值方式'" width="100">
          <template #default="{ row }">
            {{ formatRechargeWay(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="payStatus" :label="'支付状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.payStatus)" effect="dark">
              {{ getPayStatusLabel(row.payStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'支付时间'" width="180">
          <template #default="{ row }">
            {{ row.payTime ? formatTimestamp(row.payTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="'创建时间'" width="180">
          <template #default="{ row }">
            {{ formatTimestampStr(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="isPaidWechatOrder(row)"
              type="danger"
              size="small"
              @click="openRefundDialog(row)"
            >
              退款
            </el-button>
            <el-button
              v-if="isRefundWechatOrder(row)"
              type="info"
              size="small"
              @click="openRefundLogDialog(row)"
            >
              退款日志
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <div class="pagination-info">显示第 1 条 - 第 {{ Math.min(pagination.page * pagination.pageSize, pagination.total) }} 条，共 {{ pagination.total }} 条</div>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />
        <div class="page-size-selector">
          <span>{{ '每页条数：' }}</span>
          <el-select v-model="pagination.pageSize" @change="handleSizeChange" style="width: 100px">
            <el-option :value="10" label="10" />
            <el-option :value="20" label="20" />
            <el-option :value="50" label="50" />
          </el-select>
        </div>
      </div>
    </div>

    <!-- 退款弹窗 -->
    <el-dialog
      v-model="refundDialogVisible"
      title="申请退款"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="refundForm" label-width="80px">
        <el-form-item label="订单编号">
          <span>{{ currentOrder?.rechargeSn }}</span>
        </el-form-item>
        <el-form-item label="充值金额">
          <span>¥{{ currentOrder?.rechargeMoney?.toFixed(2) }}</span>
        </el-form-item>
        <el-form-item label="退款原因" required>
          <el-input
            v-model="refundForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入退款原因"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="refundLoading" @click="handleRefund">确认退款</el-button>
      </template>
    </el-dialog>

    <!-- 退款日志弹窗 -->
    <el-dialog
      v-model="refundLogDialogVisible"
      title="退款日志"
      width="900px"
      :close-on-click-modal="false"
    >
      <el-table :data="refundLogs" v-loading="refundLogLoading" border stripe>
        <el-table-column prop="afterSaleNo" label="售后单号" width="180" />
        <el-table-column prop="orderSn" label="订单编号" width="180" />
        <el-table-column prop="totalAmount" label="退款金额" width="100">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="isRefund" label="退款状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isRefund ? 'success' : 'info'">
              {{ row.isRefund ? '已退款' : '未退款' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="refundReason" label="退款原因" min-width="150" show-overflow-tooltip />
        <el-table-column prop="errorMessage" label="错误信息" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.errorMessage || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTimestampStr(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="refundLogDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRechargeOrders, refundOrder, getRefundLogs, type PageResult } from './api'
import type { RechargeOrder } from './types'
import { getPayStatusLabel } from './types'

const loading = ref(false)
const orders = ref<RechargeOrder[]>([])
const searchKeyword = ref('')
const filterStatus = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
})

// 退款相关
const refundDialogVisible = ref(false)
const refundLoading = ref(false)
const currentOrder = ref<RechargeOrder | null>(null)
const refundForm = reactive({
  reason: ''
})

// 退款日志相关
const refundLogDialogVisible = ref(false)
const refundLogLoading = ref(false)
const refundLogs = ref<any[]>([])

const fetchOrders = async () => {
  loading.value = true
  try {
    const entity: Partial<RechargeOrder> = {}
    if (searchKeyword.value) {
      entity.rechargeSn = searchKeyword.value
      entity.userName = searchKeyword.value
    }
    if (filterStatus.value) {
      entity.payStatus = filterStatus.value
    }

    const result = await getRechargeOrders({
      pageNum: pagination.page,
      pageSize: pagination.pageSize,
      entity,
    })
    if (result.code === 200 && result.data) {
      orders.value = result.data.records || []
      pagination.total = result.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取充值订单列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  searchKeyword.value = ''
  filterStatus.value = ''
  pagination.page = 1
  fetchOrders()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchOrders()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchOrders()
}

const getStatusTagType = (status: string | number): 'success' | 'info' | 'warning' | 'danger' => {
  const strStatus = String(status).toUpperCase()
  if (strStatus === 'PAID' || strStatus === '1') return 'success'
  if (strStatus === 'UNPAID' || strStatus === '0') return 'info'
  if (strStatus === 'REFUND') return 'warning'
  return 'info'
}

const formatRechargeWay = (row: RechargeOrder) => {
  if (row.paymentPluginId === 'redemption_code') {
    return '兑换码'
  }
  return row.rechargeWay || '-'
}

const isWechatOrder = (row: RechargeOrder) => {
  const way = (row.rechargeWay || '').toUpperCase()
  return way.includes('WECHAT') || way.includes('WX') || way.includes('微信')
}

const isPaidWechatOrder = (row: RechargeOrder) => {
  const status = String(row.payStatus).toUpperCase()
  return (status === 'PAID' || status === '2') && isWechatOrder(row)
}

const isRefundWechatOrder = (row: RechargeOrder) => {
  const status = String(row.payStatus).toUpperCase()
  return status === 'REFUND_FAIL' && isWechatOrder(row)
}

const formatTimestamp = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

const formatTimestampStr = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

// 打开退款弹窗
const openRefundDialog = (row: RechargeOrder) => {
  currentOrder.value = row
  refundForm.reason = ''
  refundDialogVisible.value = true
}

// 处理退款
const handleRefund = async () => {
  if (!refundForm.reason.trim()) {
    ElMessage.warning('请输入退款原因')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要对订单 ${currentOrder.value?.rechargeSn} 进行退款操作吗？`,
      '确认退款',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    refundLoading.value = true
    const result = await refundOrder(currentOrder.value!.id, refundForm.reason)
    if (result.code === 200) {
      ElMessage.success('退款申请已提交')
      refundDialogVisible.value = false
      fetchOrders()
    } else {
      ElMessage.error(result.message || '退款失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '退款失败')
    }
  } finally {
    refundLoading.value = false
  }
}

// 打开退款日志弹窗
const openRefundLogDialog = async (row: RechargeOrder) => {
  currentOrder.value = row
  refundLogDialogVisible.value = true
  refundLogLoading.value = true
  
  try {
    const result = await getRefundLogs({
      pageNum: 1,
      pageSize: 100,
      entity: {
        orderSn: row.rechargeSn
      }
    })
    if (result.code === 200 && result.data) {
      refundLogs.value = result.data.records || []
    } else {
      ElMessage.error(result.message || '获取退款日志失败')
    }
  } catch (error) {
    ElMessage.error('获取退款日志失败')
    console.error(error)
  } finally {
    refundLogLoading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.recharge-orders-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
}

.table-section {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-info {
  font-size: 14px;
  color: #6b7280;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}
</style>
