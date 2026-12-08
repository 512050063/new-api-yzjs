<template>
  <el-dialog
    v-model="visible"
    :title="modalTitle"
    width="1080px"
    class="admin-detail-modal"
    destroy-on-close
    @open="fetchData"
  >
    <div class="modal-subtitle">{{ unitText }}</div>
    <el-alert v-if="error" type="error" :title="error" show-icon class="modal-alert" />
    <el-table
      v-loading="loading"
      :data="pageData.items"
      height="520"
      :empty-text="'暂无更多数据'"
      size="small"
    >
      <el-table-column
        v-for="column in columns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :min-width="column.width ?? 120"
      >
        <template #default="{ row }">
          {{ formatCell(row[column.prop], column.prop) }}
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        :total="pageData.total"
        @current-change="fetchData"
        @size-change="handleSizeChange"
      />
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import {
  getAdminModelDetails,
  getAdminOverviewRecentCalls,
  getAdminOverviewTopModels,
  getAdminOverviewTopUsers,
  getAdminUserDistribution,
  getAdminUserRanking
} from '../../api'
import { isApiSuccess } from '@/utils/axios'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { AdminDashboardQuery, AdminDetailKind, DashboardPageResult } from '../../types'

interface Column {
  prop: string
  label: string
  width?: number
}

const props = defineProps<{
  modelValue: boolean
  kind: AdminDetailKind
  baseQuery: AdminDashboardQuery
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()
const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const loading = ref(false)
const error = ref('')
const page = ref(1)
const size = ref(10)
const pageData = ref<DashboardPageResult<Record<string, any>>>({
  items: [],
  total: 0,
  page: 1,
  size: 10,
  totalPages: 0
})

const apiMap = {
  recentCalls: getAdminOverviewRecentCalls,
  topModels: getAdminOverviewTopModels,
  topUsers: getAdminOverviewTopUsers,
  modelDetails: getAdminModelDetails,
  userDistribution: getAdminUserDistribution,
  userRanking: getAdminUserRanking
}

const titleMap = computed<Record<AdminDetailKind, string>>(() => ({
  recentCalls: '最近调用详情',
  topModels: '模型排行详情',
  topUsers: '用户排行详情',
  modelDetails: '模型明细详情',
  userDistribution: '用户消耗分布详情',
  userRanking: '用户排行详情'
}))

const unitMap = computed<Record<AdminDetailKind, string>>(() => ({
  recentCalls: '单位：元 / Token / ms',
  topModels: '单位：次 / Token / 元',
  topUsers: '单位：次 / Token / 元',
  modelDetails: '单位：次 / Token / 元 / ms',
  userDistribution: '单位：元 / 占比',
  userRanking: '单位：次 / Token / 元 / 余额'
}))

const columnMap = computed<Record<AdminDetailKind, Column[]>>(() => ({
  recentCalls: [
    { prop: 'createdAt', label: '调用时间', width: 170 },
    { prop: 'username', label: '用户' },
    { prop: 'modelName', label: '模型', width: 180 },
    { prop: 'channelName', label: '渠道' },
    { prop: 'quota', label: '消耗金额（元）' },
    { prop: 'promptTokens', label: '输入 Token' },
    { prop: 'completionTokens', label: '输出 Token' },
    { prop: 'useTime', label: '响应时间（ms）' }
  ],
  topModels: [
    { prop: 'modelName', label: '模型', width: 180 },
    { prop: 'userCount', label: '使用用户数' },
    { prop: 'requestCount', label: '请求数（次）' },
    { prop: 'tokenUsed', label: 'Token' },
    { prop: 'quotaUsed', label: '消耗金额（元）' },
    { prop: 'avgResponseTime', label: '平均响应（ms）' },
    { prop: 'failCount', label: '失败数' }
  ],
  topUsers: [
    { prop: 'username', label: '用户' },
    { prop: 'role', label: '角色' },
    { prop: 'status', label: '状态' },
    { prop: 'requestCount', label: '请求数（次）' },
    { prop: 'tokenUsed', label: 'Token' },
    { prop: 'quotaUsed', label: '消耗金额（元）' },
    { prop: 'balance', label: '余额（元）' },
    { prop: 'tokenCount', label: 'Key 数' }
  ],
  modelDetails: [
    { prop: 'statDate', label: '日期' },
    { prop: 'modelName', label: '模型', width: 180 },
    { prop: 'userCount', label: '使用用户数' },
    { prop: 'requestCount', label: '请求数（次）' },
    { prop: 'tokenUsed', label: 'Token' },
    { prop: 'quotaUsed', label: '消耗金额（元）' },
    { prop: 'avgResponseTime', label: '平均响应（ms）' },
    { prop: 'failCount', label: '失败数' }
  ],
  userDistribution: [
    { prop: 'username', label: '用户' },
    { prop: 'requestCount', label: '请求数（次）' },
    { prop: 'tokenUsed', label: 'Token' },
    { prop: 'quotaUsed', label: '消耗金额（元）' },
    { prop: 'lastCallTime', label: '最近调用', width: 170 }
  ],
  userRanking: [
    { prop: 'username', label: '用户' },
    { prop: 'role', label: '角色' },
    { prop: 'status', label: '状态' },
    { prop: 'requestCount', label: '请求数（次）' },
    { prop: 'tokenUsed', label: 'Token' },
    { prop: 'quotaUsed', label: '消耗金额（元）' },
    { prop: 'balance', label: '余额（元）' },
    { prop: 'tokenCount', label: 'Key 数' }
  ]
}))

const modalTitle = computed(() => titleMap.value[props.kind])
const unitText = computed(() => unitMap.value[props.kind])
const columns = computed(() => columnMap.value[props.kind])

watch(() => props.kind, () => {
  page.value = 1
  if (visible.value) fetchData()
})

async function fetchData() {
  if (!visible.value) return
  loading.value = true
  error.value = ''
  try {
    const api = apiMap[props.kind]
    const res = await api({
      ...props.baseQuery,
      page: page.value,
      size: size.value
    })
    if (isApiSuccess(res) && res.data) {
      pageData.value = res.data as DashboardPageResult<Record<string, any>>
    } else {
      error.value = res.message || '详情数据加载失败'
    }
  } catch (e) {
    console.error('详情数据加载失败', e)
    error.value = '详情数据加载失败'
  } finally {
    loading.value = false
  }
}

function handleSizeChange() {
  page.value = 1
  fetchData()
}

function formatCell(value: unknown, prop: string): string {
  if (prop === 'amountEstimate') return formatYuanAmount(value as number)
  if (value == null || value === '') return '-'
  if (prop === 'createdAt' || prop === 'lastCallTime') return new Date(value as string).toLocaleString('zh-CN', { hour12: false })
  if (prop === 'role') return formatRole(value as number)
  if (prop === 'status') return formatStatus(value as number)
  if (prop === 'quotaUsed' || prop === 'quota' || prop === 'balance') return formatYuanAmount(value as number)
  if (typeof value === 'number') return formatNumber(value)
  return String(value)
}

function formatRole(role: number): string {
  if (role === 100) return '超级管理员'
  if (role === 10) return '管理员'
  if (role === 1) return '普通用户'
  return '未知'
}

function formatStatus(status: number): string {
  if (status === 1) return '启用'
  if (status === 2) return '禁用'
  return '未知'
}
</script>

<style scoped>
.modal-subtitle {
  margin: -6px 0 12px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.modal-alert {
  margin-bottom: 12px;
}
</style>
