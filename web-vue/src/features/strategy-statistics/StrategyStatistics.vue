<template>
  <div class="strategy-stats-container">
    <div class="content-header">
      <h1 class="page-title">策略统计</h1>
      <div class="header-actions">
        <el-button type="primary" :loading="loading" @click="fetchData">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="模型">
          <el-select
            v-model="filters.modelId"
            placeholder="全部模型"
            clearable
            filterable
            style="width: 240px"
          >
            <el-option
              v-for="m in uniqueModelIds"
              :key="m"
              :label="m"
              :value="m"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="策略">
          <el-select
            v-model="filters.strategyEnum"
            placeholder="全部策略"
            clearable
            style="width: 160px"
          >
            <el-option label="成本优先" value="cost_first" />
            <el-option label="延迟优先" value="latency_first" />
            <el-option label="智能加权" value="smart" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-section">
      <el-table
        :data="pageData"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
        :span-method="tableSpanMethod"
      >
        <el-table-column prop="modelId" label="模型" min-width="180" show-overflow-tooltip />
        <el-table-column prop="strategyEnum" label="策略" width="130">
          <template #default="{ row }">
            <el-tag :type="getStrategyTagType(row.strategyEnum)">
              {{ getStrategyLabel(row.strategyEnum) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priorityOrder" label="优先级" width="90" align="center">
          <template #default="{ row }">
            <span class="priority-badge">{{ row.priorityOrder }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="channelId" label="渠道" width="160">
          <template #default="{ row }">
            <span class="channel-info">
              <span class="channel-name">{{ channelNameMap[row.channelId] || '-' }}</span>
              <span class="channel-id">#{{ row.channelId }}</span>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="avgLatency" label="平均延迟" width="120" align="right">
          <template #default="{ row }">
            <span v-if="row.avgLatency != null">{{ formatLatency(row.avgLatency) }}ms</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="channelCost" label="平均成本" width="160">
          <template #default="{ row }">
            <div v-if="row.channelCost != null" class="cost-cell">
              <span class="cost-value">¥{{ formatCost(row.channelCost) }}</span>
              <div class="cost-bar-track">
                <div
                  class="cost-bar-fill"
                  :class="{ 'cost-bar-better': isLowestCost(row) }"
                  :style="{ width: `${getCostBarWidth(row)}%` }"
                />
              </div>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="callCount" label="调用次数" width="110" align="right">
          <template #default="{ row }">
            <span v-if="row.callCount != null">{{ formatNumber(row.callCount) }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="170">
          <template #default="{ row }">
            <span v-if="row.updatedAt">{{ formatDate(row.updatedAt) }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="summary-bar">
        <span>共 {{ total }} 条记录</span>
      </div>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getStrategyStatistics, getStrategyStatisticsModelIds, isApiSuccess } from './api'
import { getChannels } from '@/features/channels/api'
import type { StrategyStatisticsVo } from './types'

const loading = ref(false)
const pageData = ref<StrategyStatisticsVo[]>([])
const channelNameMap = ref<Record<number, string>>({})

const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const uniqueModelIds = ref<string[]>([])

const filters = reactive({
  modelId: '',
  strategyEnum: '',
})

// ---- 数据获取 ----

const fetchChannelNames = async () => {
  try {
    const res = await getChannels({ page: 1, pageSize: 1000 })
    if (isApiSuccess(res) && res.data?.records) {
      const map: Record<number, string> = {}
      for (const ch of res.data.records) {
        map[ch.id] = ch.name
      }
      channelNameMap.value = map
    }
  } catch {
    console.error('Failed to fetch channel names')
  }
}

const fetchModelIds = async () => {
  try {
    const res = await getStrategyStatisticsModelIds()
    if (isApiSuccess(res) && res.data) {
      uniqueModelIds.value = res.data
    }
  } catch {
    console.error('Failed to fetch model ids')
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const statsRes = await getStrategyStatistics({
      modelId: filters.modelId || undefined,
      strategyEnum: filters.strategyEnum || undefined,
      page: page.value,
      pageSize: pageSize.value,
    })
    if (isApiSuccess(statsRes) && statsRes.data) {
      // 按 modelId 排序，确保相同 modelId 的记录连续排列，tableSpanMethod 才能正确合并单元格
      const sorted = [...statsRes.data.records].sort((a, b) =>
        a.modelId.localeCompare(b.modelId, undefined, { sensitivity: 'base' })
      )
      pageData.value = sorted
      total.value = statsRes.data.total
    } else {
      ElMessage.error(statsRes.message || '获取策略统计数据失败')
    }
  } catch {
    ElMessage.error('获取策略统计数据失败')
  } finally {
    loading.value = false
  }
}

// ---- 分页 / 搜索 / 重置 ----

const handlePageChange = (val: number) => {
  page.value = val
  fetchData()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  page.value = 1
  fetchData()
}

const handleSearch = () => {
  page.value = 1
  fetchData()
}

const handleReset = () => {
  filters.modelId = ''
  filters.strategyEnum = ''
  page.value = 1
  fetchData()
}

// ---- 表格合并单元格（modelId 列） ----

const tableSpanMethod = ({ row, column, rowIndex }: {
  row: StrategyStatisticsVo
  column: { property: string }
  rowIndex: number
}) => {
  if (column.property !== 'modelId') return
  const data = pageData.value
  // 找到当前 modelId 连续区间的起始位置
  if (rowIndex > 0 && data[rowIndex - 1].modelId === row.modelId) {
    return { rowspan: 0, colspan: 0 }
  }
  let span = 1
  for (let i = rowIndex + 1; i < data.length; i++) {
    if (data[i].modelId === row.modelId) span++
    else break
  }
  return { rowspan: span, colspan: 1 }
}

// ---- 格式化工具 ----

const strategyLabelMap: Record<string, string> = {
  cost_first: '成本优先',
  latency_first: '延迟优先',
  smart: '智能加权',
}

const strategyTagTypeMap: Record<string, string> = {
  cost_first: 'warning',
  latency_first: '',
  smart: 'success',
}

const getStrategyLabel = (val: string) => strategyLabelMap[val] || val
const getStrategyTagType = (val: string) => (strategyTagTypeMap[val] || 'info') as any

const formatNumber = (n: number) => n.toLocaleString('zh-CN')

const formatLatency = (n: number | string) => {
  const val = Number(n)
  return val % 1 === 0 ? val.toString() : val.toFixed(2)
}

const formatCost = (n: number | string) => {
  const val = Number(n)
  if (val === 0) return '0.000000'
  if (val < 0.001) return val.toFixed(6)
  if (val < 1) return val.toFixed(4)
  return val.toFixed(2)
}

const getModelMaxCost = (modelId: string): number => {
  let max = 0
  for (const r of pageData.value) {
    if (r.modelId === modelId && r.channelCost != null) {
      const c = Number(r.channelCost)
      if (c > max) max = c
    }
  }
  return max
}

const getCostBarWidth = (row: StrategyStatisticsVo): number => {
  const cost = Number(row.channelCost)
  if (cost <= 0) return 100
  const maxCost = getModelMaxCost(row.modelId)
  if (maxCost <= 0) return 50
  const ratio = (maxCost - cost) / maxCost
  return Math.max(Math.round(ratio * 100), 5)
}

const isLowestCost = (row: StrategyStatisticsVo): boolean => {
  const cost = Number(row.channelCost)
  let minCost = Infinity
  for (const r of pageData.value) {
    if (r.modelId === row.modelId && r.channelCost != null) {
      const c = Number(r.channelCost)
      if (c > 0 && c < minCost) minCost = c
    }
  }
  return minCost !== Infinity && cost === minCost
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

// ---- 初始化 ----

onMounted(() => {
  fetchData()
  fetchChannelNames()
  fetchModelIds()
})
</script>

<style scoped>
.strategy-stats-container {
  padding: 20px;
  background: var(--panel-surface);
  border: 1px solid var(--panel-border);
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: var(--el-text-color-primary);
}

.header-actions {
  display: flex;
  gap: 12px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background: var(--panel-muted);
  border: 1px solid var(--panel-border);
  border-radius: 8px;
}

.filter-form {
  margin: 0;
}

.table-section {
  margin-bottom: 20px;
  min-width: 0;
}

.table-section :deep(.el-table) {
  width: 100%;
}

.summary-bar {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.pagination-bar {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

.priority-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--panel-muted);
  font-size: 13px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.cost-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cost-value {
  font-variant-numeric: tabular-nums;
  min-width: 48px;
  font-size: 13px;
}

.cost-bar-track {
  flex: 1;
  height: 6px;
  background: var(--panel-muted);
  border-radius: 3px;
  overflow: hidden;
  min-width: 40px;
}

.cost-bar-fill {
  height: 100%;
  border-radius: 3px;
  background: var(--el-color-primary);
  transition: width 0.3s ease;
}

.cost-bar-better {
  background: var(--el-color-success);
}

.text-muted {
  color: var(--el-text-color-placeholder);
}

.channel-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.channel-name {
  font-weight: 500;
  color: var(--el-text-color-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 140px;
}

.channel-id {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .strategy-stats-container {
    padding: 16px;
  }

  .content-header {
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }

  .filter-section {
    padding: 16px;
  }
}
</style>
