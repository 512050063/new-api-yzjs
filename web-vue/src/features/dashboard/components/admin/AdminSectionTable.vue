<template>
  <section class="admin-section">
    <header class="section-header">
      <div class="section-title-wrap">
        <h3>{{ title }}</h3>
        <p>{{ unit }}</p>
      </div>
      <el-button v-if="showMore" text type="primary" @click="$emit('more')">{{ '更多' }}</el-button>
    </header>

    <el-table
      v-loading="loading"
      :data="rows"
      :empty-text="'暂无数据'"
      size="small"
      class="section-table"
      height="100%"
    >
      <el-table-column
        v-for="column in resolvedColumns"
        :key="column.prop"
        :prop="column.prop"
        :label="column.label"
        :min-width="column.width ?? 110"
      >
        <template #default="{ row }">
          {{ formatCell(row[column.prop], column.prop) }}
        </template>
      </el-table-column>
    </el-table>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { formatNumber, formatYuanAmount } from '@/utils/format'

interface Column {
  prop: string
  label: string
  width?: number
}

const props = defineProps<{
  title: string
  unit: string
  rows: Record<string, any>[]
  loading?: boolean
  columns?: Column[]
  showMore?: boolean
}>()

defineEmits<{
  more: []
}>()
const labelMap = computed<Record<string, string>>(() => ({
  statDate: '日期',
  date: '日期',
  modelName: '模型',
  username: '用户',
  requestCount: '请求数（次）',
  quotaUsed: '消耗金额（元）',
  quota: '消耗金额（元）',
  tokenUsed: 'Token',
  promptTokens: '输入 Token',
  completionTokens: '输出 Token',
  userCount: '使用用户数',
  activeUserCount: '活跃用户（人）',
  newUserCount: '新增用户（人）',
  amountEstimate: '消耗金额（元）',
  avgResponseTime: '平均响应（ms）',
  failCount: '失败数',
  role: '角色',
  status: '状态',
  balance: '余额（元）',
  tokenCount: 'Key 数',
  lastCallTime: '最近调用',
  createdAt: '调用时间',
  channelName: '渠道',
  useTime: '响应时间（ms）'
}))

const preferredKeys = [
  'statDate',
  'createdAt',
  'username',
  'modelName',
  'channelName',
  'requestCount',
  'activeUserCount',
  'newUserCount',
  'tokenUsed',
  'quotaUsed',
  'quota',
  'amountEstimate',
  'userCount',
  'role',
  'status',
  'balance',
  'tokenCount',
  'lastCallTime',
  'avgResponseTime',
  'failCount'
]

const resolvedColumns = computed<Column[]>(() => {
  if (props.columns?.length) return props.columns
  const first = props.rows?.[0]
  if (!first) {
    return [
      { prop: 'statDate', label: '日期' },
      { prop: 'modelName', label: '模型' },
      { prop: 'requestCount', label: '请求数（次）' },
      { prop: 'quotaUsed', label: '消耗金额（元）' }
    ]
  }
  return preferredKeys
    .filter((key) => Object.prototype.hasOwnProperty.call(first, key))
    .slice(0, 6)
    .map((key) => ({ prop: key, label: labelMap.value[key] ?? key }))
})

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
.admin-section {
  border: 1px solid var(--el-border-color-light);
  border-radius: 8px;
  background: var(--el-bg-color);
  padding: 14px;
  min-height: 260px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
  margin-bottom: 12px;
}

.section-title-wrap h3 {
  margin: 0 0 4px;
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.section-title-wrap p {
  margin: 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.section-table {
  width: 100%;
  flex: 1;
}
</style>
