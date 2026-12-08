<template>
  <el-card shadow="never" class="detail-table-card">
    <template #header>
      <div class="card-header">
        <span>{{ '调用明细' }}</span>
        <el-button size="small" :icon="Download" @click="exportCSV">
          {{ '导出 CSV' }}
        </el-button>
      </div>
    </template>
    <div class="table-wrapper">
      <el-table
        :data="data"
        v-loading="loading"
        stripe
        style="width: 100%"
        size="small"
        :empty-text="'暂无明细数据'"
      >
        <el-table-column prop="statDate" :label="'日期'" width="180" />
        <el-table-column prop="modelName" :label="'模型'" min-width="160" />
        <el-table-column prop="requestCount" :label="'请求次数'" width="120" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.requestCount) }}
          </template>
        </el-table-column>
        <el-table-column prop="tokenUsed" :label="'Token'" width="140" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.tokenUsed) }}
          </template>
        </el-table-column>
        <el-table-column prop="quotaUsed" :label="'消耗金额（元）'" width="140" align="right">
          <template #default="{ row }">
            {{ formatYuanAmount(row.quotaUsed) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="pagination-wrapper" v-if="total > 0">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="emitPageChange"
        @update:current-page="emitPageChange"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { Download } from '@element-plus/icons-vue'
import { formatNumber, formatYuanAmount } from '@/utils/format'
import type { ModelsDetailItem } from '../../types'

const props = defineProps<{
  data: ModelsDetailItem[]
  total: number
  loading: boolean
  page: number
  size: number
}>()

const emit = defineEmits<{
  pageChange: [page: number]
  sizeChange: [size: number]
}>()
function emitPageChange(page: number) {
  emit('pageChange', page)
}

function exportCSV() {
  const headers = [
    '日期',
    '模型',
    '请求次数',
    'Token',
    '消耗金额（元）'
  ]
  const rows = props.data.map((item) => [
    item.statDate,
    item.modelName,
    String(item.requestCount),
    String(item.tokenUsed),
    String(item.quotaUsed)
  ])
  const csvContent = [headers.join(','), ...rows.map((r) => r.join(','))].join('\n')
  const blob = new Blob(['﻿' + csvContent], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${'模型分析明细'}_${new Date().toISOString().slice(0, 10)}.csv`
  a.click()
  URL.revokeObjectURL(url)
}
</script>

<style scoped>
.detail-table-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  margin-top: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  font-size: 14px;
}

.table-wrapper {
  width: 100%;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 0;
}
</style>
