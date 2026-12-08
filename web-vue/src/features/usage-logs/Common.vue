
<template>
  <div class="common-logs-container">
    <!-- 页面标题和操作 -->
    <div class="page-header">
      <h1 class="page-title">{{ '使用日志' }}</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleExport" :loading="exporting">
              <el-icon><Document /></el-icon>
              {{ '导出 CSV' }}
            </el-button>
        <el-button @click="handleToggleSensitive">
          <el-icon><component :is="showSensitive ? View : Hide" /></el-icon>
          {{ showSensitive ? '隐藏敏感信息' : '显示敏感信息' }}
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards" v-if="!loading">
      <el-card class="stat-card">
        <div class="stat-content">
          <span class="stat-label">{{ '额度消耗' }}</span>
          <span class="stat-value">{{ formatQuota(stats.quota) }}</span>
          <span class="stat-hint">{{ '当前筛选范围内实际消耗的额度' }}</span>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-content">
          <span class="stat-label">{{ '请求次数' }}</span>
          <span class="stat-value">{{ stats.rpm }}</span>
          <span class="stat-hint">{{ '当前筛选范围内的调用次数' }}</span>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-content">
          <span class="stat-label">{{ 'Token 总量' }}</span>
          <span class="stat-value">{{ stats.tpm }}</span>
          <span class="stat-hint">{{ '输入 Token + 输出 Token 合计' }}</span>
        </div>
      </el-card>
    </div>

    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item :label="'时间范围'">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            :range-separator="'至'"
            :start-placeholder="'开始时间'"
            :end-placeholder="'结束时间'"
            :shortcuts="timeShortcuts"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        <el-form-item :label="'日志类型'">
          <el-select v-model="filters.type" :placeholder="'全部类型'" clearable style="width: 140px">
            <el-option
              v-for="type in logTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="'模型'">
          <el-input
            v-model="filters.modelName"
            :placeholder="'模型名称'"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item :label="'令牌'">
          <el-input
            v-model="filters.tokenName"
            :placeholder="'令牌名称'"
            autocomplete="off"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item :label="'分组'">
          <el-input
            v-model="filters.group"
            :placeholder="'分组名称'"
            autocomplete="off"
            clearable
            style="width: 140px"
          />
        </el-form-item>
        <template v-if="isAdmin">
          <el-form-item :label="'用户名'">
            <el-input
              v-model="filters.username"
              :placeholder="'用户名'"
              autocomplete="off"
              clearable
              style="width: 140px"
            />
          </el-form-item>
        </template>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">
            <el-icon><Search /></el-icon>
            {{ '搜索' }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            {{ '重置' }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 日志表格 -->
    <el-card class="table-card">
      <el-table
        :data="logs"
        v-loading="loading"
        style="width: 100%"
        stripe
      >
        <el-table-column :label="'时间'" width="180">
          <template #default="{ row }">
            <div class="time-cell">
              <span class="time-text">{{ formatTimestamp(getFieldValue(row, 'createdAt', 'created_at')) }}</span>
              <el-tag :type="getLogTypeColor(row.type)" size="small" class="type-tag">
                {{ getLogTypeLabel(row.type) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column v-if="isAdmin" :label="'用户'" width="140">
          <template #default="{ row }">
            <div class="user-cell" v-if="row.username">
              <el-avatar :size="24" class="user-avatar">
                {{ showSensitive ? (row.username || '?')[0]?.toUpperCase() : '?' }}
              </el-avatar>
              <span class="username">{{ showSensitive ? row.username : '••••••' }}</span>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'令牌'" width="160">
          <template #default="{ row }">
            <div class="token-cell" v-if="getFieldValue(row, 'tokenName', 'token_name')">
              <el-tag size="small" type="info" class="token-tag">
                <el-icon><Key /></el-icon>
                {{ showSensitive ? getFieldValue(row, 'tokenName', 'token_name') : '••••••' }}
              </el-tag>
              <span v-if="row.group" class="group-text">
                {{ showSensitive ? row.group : '••••••' }}
              </span>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'模型'" min-width="180">
          <template #default="{ row }">
            <div class="model-cell" v-if="getFieldValue(row, 'modelName', 'model_name')">
              <el-tag size="small" type="primary" class="model-tag">
                {{ getFieldValue(row, 'modelName', 'model_name') }}
              </el-tag>
              <div v-if="isModelMapped(row)" class="model-mapping">
                <span class="mapping-text">→ {{ getActualModel(row) }}</span>
              </div>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>


        <el-table-column :label="'调用状态'" min-width="100">
          <template #default="{ row }">
            <div  class="quota-cell">
              <el-tag type="warning" size="small" class="quota-tag">
                {{ row.callStatus }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column :label="'Tokens'" width="140">
          <template #default="{ row }">
            <div v-if="isTimingLog(row.type)" class="tokens-cell">
              <div class="tokens-row">
                <span class="token-count">
                  <span class="prompt-label">{{ '输入:' }}</span> {{ (getFieldValue(row, 'promptTokens', 'prompt_tokens') || 0).toLocaleString() }}
                </span>
                <span class="token-separator">/</span>
                <span class="token-count">
                  <span class="completion-label">{{ '输出:' }}</span> {{ (getFieldValue(row, 'completionTokens', 'completion_tokens') || 0).toLocaleString() }}
                </span>
              </div>
              <div v-if="hasCacheTokens(row)" class="cache-row">
                <span class="cache-label">{{ '缓存↓:' }} {{ getCacheReadTokens(row).toLocaleString() }}</span>
                <span class="cache-write-label">↑: {{ getCacheWriteTokens(row).toLocaleString() }}</span>
              </div>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'时长'" width="140">
          <template #default="{ row }">
            <div v-if="isTimingLog(row.type)" class="timing-cell">
              <el-tag :type="getTimingColor(getFieldValue(row, 'useTime', 'use_time'))" size="small">
                {{ formatUseTime(getFieldValue(row, 'useTime', 'use_time') || 0) }}
              </el-tag>
              <el-tag
                v-if="getFieldValue(row, 'isStream', 'is_stream')"
                :type="getFirstResponseTimeColor(getFirstResponseTime(row))"
                size="small"
              >
                {{ formatUseTime(getFirstResponseTime(row) / 1000) }}
              </el-tag>
              <span v-if="getFieldValue(row, 'isStream', 'is_stream')" class="stream-tag">{{ '流式' }}</span>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'花费'" width="120">
          <template #default="{ row }">
            <div v-if="isDisplayableLog(row.type)" class="quota-cell">
              <el-tag type="warning" size="small" class="quota-tag">
                {{ formatQuota(row.quota || 0) }}
              </el-tag>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column v-if="isAdmin" :label="'渠道'" width="140">
          <template #default="{ row }">
            <div v-if="isDisplayableLog(row.type)" class="channel-cell">
              <el-tag :type="getChannelColor(getFieldValue(row, 'channelId', 'channel'))" size="small">
                {{ showSensitive ? (row.channel_name || `#${getFieldValue(row, 'channelId', 'channel')}`) : `#${getFieldValue(row, 'channelId', 'channel')}` }}
              </el-tag>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'IP'" width="120">
          <template #default="{ row }">
            <span v-if="row.ip" class="ip-text">{{ row.ip }}</span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'详情'" min-width="180">
          <template #default="{ row }">
            <div v-if="isDisplayableLog(row.type)" class="details-cell">
              <el-button link type="primary" @click="showDetailsDialog(row)" size="small">
                <el-icon><Document /></el-icon>
                {{ '查看详情' }}
              </el-button>
            </div>
            <span v-else class="text-muted">{{ row.content || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="pageSizeOptions"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailsDialogVisible"
      :title="'使用日志详情'"
      width="800px"
      destroy-on-close
    >
      <div v-if="selectedLog" class="details-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedLog.id }}</el-descriptions-item>
          <el-descriptions-item :label="'时间'">{{ formatTimestamp(getFieldValue(selectedLog, 'createdAt', 'created_at')) }}</el-descriptions-item>
          <el-descriptions-item :label="'日志类型'">{{ getLogTypeLabel(selectedLog.type) }}</el-descriptions-item>
          <el-descriptions-item :label="'模型'">{{ getFieldValue(selectedLog, 'modelName', 'model_name') || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'令牌'">
            {{ showSensitive ? (getFieldValue(selectedLog, 'tokenName', 'token_name') || '-') : '••••••' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'分组'">
            {{ showSensitive ? (selectedLog.group || '-') : '••••••' }}
          </el-descriptions-item>
          <el-descriptions-item :label="'请求ID'">{{ getFieldValue(selectedLog, 'requestId', 'request_id') || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'IP'">{{ selectedLog.ip || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'花费'">{{ formatQuota(selectedLog.quota || 0) }}</el-descriptions-item>
          <el-descriptions-item :label="'输入:'">{{ (getFieldValue(selectedLog, 'promptTokens', 'prompt_tokens') || 0).toLocaleString() }}</el-descriptions-item>
          <el-descriptions-item :label="'输出:'">{{ (getFieldValue(selectedLog, 'completionTokens', 'completion_tokens') || 0).toLocaleString() }}</el-descriptions-item>
          <el-descriptions-item :label="'缓存↓:'">{{ getCacheReadTokens(selectedLog).toLocaleString() }}</el-descriptions-item>
          <el-descriptions-item :label="'时长'">{{ formatUseTime(getFieldValue(selectedLog, 'useTime', 'use_time') || 0) }}</el-descriptions-item>
          <el-descriptions-item :label="'流式'">{{ getFieldValue(selectedLog, 'isStream', 'is_stream') ? '是' : '否' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div class="other-data-section">
          <h4>{{ '计费详情' }}</h4>

          <div class="section-sub-title" style="font-size:13px;font-weight:600;color:#606266;margin:12px 0 8px;">计费比例与附加价</div>
          <el-descriptions :column="2" border size="small" class="billing-form">
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.model_ratio !== undefined" :label="'模型倍率(输入价格/M)'">
              {{ getParsedOther(selectedLog)!.model_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.model_price !== undefined" :label="'模型单价'">
              {{ getParsedOther(selectedLog)!.model_price ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.completion_ratio !== undefined" :label="'完成倍率(输出价格/M)'">
              {{ getParsedOther(selectedLog)!.completion_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.cache_ratio !== undefined" :label="'缓存倍率(输出价格/M)'">
              {{ getParsedOther(selectedLog)!.cache_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.create_cache_ratio !== undefined" :label="'创建缓存倍率(缓存构建价格/M)'">
              {{ getParsedOther(selectedLog)!.create_cache_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.image_ratio !== undefined" :label="'图片倍率(输入价格/M)'">
              {{ getParsedOther(selectedLog)!.image_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.audio_ratio !== undefined" :label="'音频倍率(输入价格/M)'">
              {{ getParsedOther(selectedLog)!.audio_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.audio_completion_ratio !== undefined" :label="'音频完成倍率(输出价格/M)'">
              {{ getParsedOther(selectedLog)!.audio_completion_ratio ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item v-if="getParsedOther(selectedLog)?.billing_mode !== undefined" :label="'收费模式'">
              {{ formatBillingMode(getParsedOther(selectedLog)!.billing_mode) }}
            </el-descriptions-item>
          </el-descriptions>

          <h4 v-if="billingDetailRows.length > 0" class="billing-detail-title">计费明细</h4>
          <el-table
            v-if="billingDetailRows.length > 0"
            :data="billingDetailRows"
            border
            size="small"
            style="width:100%"
            show-summary
            :summary-method="billingDetailSummary"
          >
            <el-table-column prop="fee_type" label="费用类型" />
            <!-- <el-table-column prop="source_id" label="来源配置 ID" width="150" /> -->
            <el-table-column prop="usage" label="用量" width="100" />
            <el-table-column prop="unit_price" label="单价(元/MToken)" width="120" />
            <el-table-column prop="coefficient" label="系数" width="90" />
            <el-table-column prop="amount" label="分项金额" width="100" />
          </el-table>

          <!-- <div class="section-sub-title" style="font-size:13px;font-weight:600;color:#606266;margin:16px 0 8px;">计费上下文（PricingContext）</div>
          <el-table :data="pricingContextRows" border size="small" style="width:100%">
            <el-table-column prop="label" label="字段名" width="180" />
            <el-table-column prop="value" label="字段值" />
          </el-table> -->
        </div> 
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import {
  Search,
  Refresh,
  Document,
  View,
  Hide,
  Key,
} from '@element-plus/icons-vue'
import {
  getUserLogs,
  getAllLogs,
  getUserLogStats,
  getLogStats,
  exportLogs,
  downloadLogCSV,
  isApiSuccess,
} from './api'
import {
  LOG_TYPES,
  DISPLAYABLE_LOG_TYPES,
  TIMING_LOG_TYPES,
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  TIME_RANGE_PRESETS,
  DEFAULT_LOG_STATS,
} from './constants'
import type { UsageLog, LogOtherData } from './types'
import { formatDateTimeForApi } from '@/utils/format'
const authStore = useAuthStore()

// 状态管理
const loading = ref(false)
const exporting = ref(false)
const logs = ref<UsageLog[]>([])
const isAdmin = computed(() => (authStore.user?.role ?? 0) >= 10)
const showSensitive = ref(false)
const selectedLog = ref<UsageLog | null>(null)
const detailsDialogVisible = ref(false)

// 筛选
const filters = reactive({
  type: undefined as number | undefined,
  modelName: '',
  tokenName: '',
  group: '',
  username: '',
  channel: undefined as number | undefined,
  requestId: '',
})

// 日期范围
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const pagination = reactive({
  page: 1,
  pageSize: DEFAULT_PAGE_SIZE,
  total: 0,
})

// 统计
const stats = reactive({ ...DEFAULT_LOG_STATS })

// 时间快捷选项
const timeShortcuts = computed(() => TIME_RANGE_PRESETS.map(preset => ({
  text: getTimePresetLabel(preset.days),
  value: () => {
    const now = Date.now()
    const start = now - preset.days * 24 * 60 * 60 * 1000
    return [new Date(start), new Date(now)]
  },
})))

// 计算属性
const logTypes = computed(() => LOG_TYPES.map(type => ({
  ...type,
  label: getLogTypeLabel(type.value),
})))
const pageSizeOptions = PAGE_SIZE_OPTIONS

const pricingContextRows = computed(() => {
  const data = getParsedOther(selectedLog.value)
  const normalize = <T>(key: string, snakeKey?: string): T | undefined => {
    if (!data) return undefined
    const v = (data as any)[key]
    if (v !== undefined && v !== null) return v as T
    if (snakeKey) {
      const sv = (data as any)[snakeKey]
      if (sv !== undefined && sv !== null) return sv as T
    }
    return undefined
  }
  const fmtNum = (n: number | undefined, unit?: string): string => {
    if (n === undefined || n === null) return '-'
    const formatted = Number(n).toLocaleString()
    return unit ? `${formatted} ${unit}` : formatted
  }
  const fmtBool = (b: boolean | undefined): string => {
    if (b === undefined || b === null) return '-'
    return b ? '是' : '否'
  }
  const fmtStr = (s: string | undefined): string => s || '-'

  const rows: Array<{ label: string; value: string }> = [
    { label: '输入 Tokens', value: fmtNum(normalize<number>('inputTokens', 'input_tokens') ?? normalize<number>('text_input')) },
    { label: '输出 Tokens', value: fmtNum(normalize<number>('outputTokens', 'output_tokens') ?? normalize<number>('text_output')) },
    { label: '缓存读取 Tokens', value: fmtNum(normalize<number>('cacheReadTokens', 'cache_read_tokens')) },
    { label: '输出音频秒数', value: fmtNum(normalize<number>('outputSeconds', 'output_seconds') ?? normalize<number>('audio_output'), 's') },
    { label: '视频时长秒', value: fmtNum(normalize<number>('videoSeconds', 'video_seconds'), 's') },
    { label: '图片宽', value: fmtNum(normalize<number>('imageWidth', 'image_width'), 'px') },
    { label: '图片高', value: fmtNum(normalize<number>('imageHeight', 'image_height'), 'px') },
    { label: '视频宽', value: fmtNum(normalize<number>('videoWidth', 'video_width'), 'px') },
    { label: '视频高', value: fmtNum(normalize<number>('videoHeight', 'video_height'), 'px') },
    { label: '分辨率', value: fmtStr(normalize<string>('resolution')) },
    { label: '输入图片数', value: fmtNum(normalize<number>('inputImageCount', 'input_image_count'), '张') },
    { label: '输出图片数', value: fmtNum(normalize<number>('outputImageCount', 'output_image_count'), '张') },
    { label: '模型品类', value: fmtStr(normalize<string>('modelCategory', 'model_category')) },
    { label: '是否预估算', value: fmtBool(normalize<boolean>('isPreEstimate', 'is_pre_estimate')) },
  ]
  return rows
})

// 计费明细（billing_details）相关
const billingDetailRows = computed(() => {
  const other = parseLogOther(selectedLog.value?.other)
  if (!other) return []
  const details = other.billing_details ?? other.billingDetails
  if (!details?.items || details.items.length === 0) return []
  return details.items.map(item => ({
    fee_type: item.fee_type ?? item.feeType ?? '-',
    source_id: item.source_id ?? item.sourceId ?? '-',
    usage: item.usage ?? '-',
    unit_price: formatAmountValue(item.unit_price ?? item.unitPrice),
    coefficient: formatCoefficient(item.coefficient),
    amount: formatAmountValue(item.amount),
  }))
})

const billingDetailTotal = computed<number | undefined>(() => {
  const other = parseLogOther(selectedLog.value?.other)
  if (!other) return undefined
  const details = other.billing_details ?? other.billingDetails
  return details?.total_cost ?? details?.totalCost
})

const billingDetailSummary = ({ columns }: { columns: Array<{ property?: string }> }): string[] => {
  const total = billingDetailTotal.value
  return columns.map((column, index) => {
    if (index === 0) return '合计'
    if (column.property === 'amount') {
      return total === undefined || total === null ? '-' : formatAmountValue(total)
    }
    return ''
  })
}

function formatAmountValue(value: number | null | undefined): string {
  if (value === undefined || value === null) return '-'
  return parseFloat(value.toFixed(8)).toString()
}

function formatCoefficient(value: number | null | undefined): string {
  return formatAmountValue(value)
}

function getTimePresetLabel(days: number): string {
  if (days === 1) return '24小时'
  if (days === 7) return '7天'
  if (days === 14) return '14天'
  if (days === 30) return '30天'
  return `${days}d`
}

// 辅助函数 - 兼容驼峰和下划线两种命名格式
function getFieldValue<T>(log: UsageLog, camelKey: string, snakeKey?: string): T | undefined {
  if (camelKey in log && (log as any)[camelKey] !== undefined) {
    return (log as any)[camelKey]
  }
  if (snakeKey && snakeKey in log && (log as any)[snakeKey] !== undefined) {
    return (log as any)[snakeKey]
  }
  return undefined
}

function formatTimestamp(timestamp: string | undefined) {
  if (!timestamp) return '-'
  return new Date(timestamp).toLocaleString('zh-CN')
}

function formatUseTime(seconds: number) {
  if (!seconds) return '-'
  if (seconds < 1) return `${(seconds * 1000).toFixed(0)}ms`
  if (seconds < 60) return `${seconds.toFixed(2)}s`
  const minutes = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${minutes}m ${secs.toFixed(0)}s`
}

function formatQuota(quota: number) {
  if (quota === 0) return '0'
  if (Math.abs(quota) >= 1000000) {
    return `${(quota / 1000000).toFixed(2)}M`
  }
  if (Math.abs(quota) >= 1000) {
    return `${(quota / 1000).toFixed(2)}K`
  }
  // 对于小于1的极小值，保留7位小数以显示完整精度
  if (Math.abs(quota) < 1) {
    // 去除末尾多余的0
    return parseFloat(quota.toFixed(7)).toString()
  }
  return parseFloat(quota.toFixed(4)).toString()
}

const LOG_TYPE_LABEL_MAP: Record<number, string> = {
  0: '未知',
  1: '充值',
  2: '消费',
  3: '管理',
  4: '系统',
  5: '错误',
  6: '退款',
}

function getLogTypeLabel(type: number | undefined) {
  if (type === undefined) return '未知'
  return LOG_TYPE_LABEL_MAP[type] ?? '未知'
}

function getLogTypeColor(type: number | undefined) {
  const found = LOG_TYPES.find(t => t.value === type)
  return found?.color || 'info'
}

function isDisplayableLog(type: number | undefined) {
  return DISPLAYABLE_LOG_TYPES.includes(type as any)
}

function isTimingLog(type: number | undefined) {
  return TIMING_LOG_TYPES.includes(type as any)
}

function parseLogOther(other: string | undefined): LogOtherData | null {
  if (!other) return null
  try {
    return JSON.parse(other)
  } catch {
    return null
  }
}

function isModelMapped(log: UsageLog) {
  const other = parseLogOther(log.other)
  return !!(other?.is_model_mapped && other?.upstream_model_name)
}

function getActualModel(log: UsageLog) {
  const other = parseLogOther(log.other)
  return other?.upstream_model_name || ''
}

function hasCacheTokens(log: UsageLog) {
  const direct = getFieldValue<number>(log, 'cacheReadTokens', 'cache_read_tokens')
  if ((direct || 0) > 0) return true
  const other = parseLogOther(log.other)
  return (
    (other?.cache_tokens || 0) > 0 ||
    (other?.cache_creation_tokens || 0) > 0 ||
    (other?.cache_creation_tokens_5m || 0) > 0 ||
    (other?.cache_creation_tokens_1h || 0) > 0
  )
}

function getCacheReadTokens(log: UsageLog) {
  const direct = getFieldValue<number>(log, 'cacheReadTokens', 'cache_read_tokens')
  if (direct !== undefined && direct !== null) return direct
  const other = parseLogOther(log.other)
  return other?.cache_tokens || 0
}

function getCacheWriteTokens(log: UsageLog) {
  const other = parseLogOther(log.other)
  const write5m = other?.cache_creation_tokens_5m || 0
  const write1h = other?.cache_creation_tokens_1h || 0
  const write = other?.cache_creation_tokens || 0
  return write5m + write1h + write
}

function getFirstResponseTime(log: UsageLog) {
  const other = parseLogOther(log.other)
  return other?.frt || 0
}

function getTimingColor(seconds: number | undefined) {
  if (seconds === undefined) return 'info'
  if (seconds < 10) return 'success'
  if (seconds < 30) return 'warning'
  return 'danger'
}

function getFirstResponseTimeColor(ms: number | undefined) {
  if (ms === undefined) return 'info'
  const seconds = ms / 1000
  if (seconds < 5) return 'success'
  if (seconds < 10) return 'warning'
  return 'danger'
}

function getChannelColor(channel: number | undefined) {
  const colors = ['primary', 'success', 'warning', 'danger', 'info']
  return colors[((channel || 0) % colors.length)]
}

function formatOtherData(other: string | undefined) {
  if (!other) return '{}'
  try {
    const parsed = JSON.parse(other)
    return JSON.stringify(parsed, null, 2)
  } catch {
    return other
  }
}

function getParsedOther(log: UsageLog | null): LogOtherData | null {
  if (!log?.other) return null
  const parsed = parseLogOther(log.other)
  if (!parsed) return null
  
  // 规范化字段名：将驼峰转为下划线，兼容后端返回的 camelCase 字段
  const normalized: LogOtherData = { ...parsed }
  
  // 驼峰 → 下划线映射
  if (parsed.modelRatio !== undefined) normalized.model_ratio = parsed.modelRatio
  if (parsed.modelPrice !== undefined) normalized.model_price = parsed.modelPrice
  if (parsed.completionRatio !== undefined) normalized.completion_ratio = parsed.completionRatio
  if (parsed.cacheRatio !== undefined) normalized.cache_ratio = parsed.cacheRatio
  if (parsed.createCacheRatio !== undefined) normalized.create_cache_ratio = parsed.createCacheRatio
  if (parsed.imageRatio !== undefined) normalized.image_ratio = parsed.imageRatio
  if (parsed.audioRatio !== undefined) normalized.audio_ratio = parsed.audioRatio
  if (parsed.audioCompletionRatio !== undefined) normalized.audio_completion_ratio = parsed.audioCompletionRatio
  if (parsed.billingMode !== undefined) normalized.billing_mode = parsed.billingMode
  if (parsed.quotaType !== undefined) normalized.quota_type = parsed.quotaType
  
  return normalized
}

function formatBillingMode(billingMode: string | undefined): string {
  if (!billingMode) return '-'
  const modeMap: Record<string, string> = {
    'per_usage': '按量计费',
    'per_time': '按次计费',
  }
  return modeMap[billingMode] || billingMode
}

// 数据获取
async function fetchLogs() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      ...filters,
      startTimestamp: formatDateTimeForApi(dateRange.value?.[0]),
      endTimestamp: formatDateTimeForApi(dateRange.value?.[1]),
    }

    const result = isAdmin.value ? await getAllLogs(params) : await getUserLogs(params)
    if (isApiSuccess(result) && result.data) {
      logs.value = result.data.records || []
      pagination.total = result.data.total || 0
    } else {
      ElMessage.error(result.message || '获取日志失败')
    }
  } catch (error) {
    ElMessage.error('获取日志失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

async function fetchStats() {
  try {
    const params = {
      ...filters,
      startTimestamp: formatDateTimeForApi(dateRange.value?.[0]),
      endTimestamp: formatDateTimeForApi(dateRange.value?.[1]),
    }

    const result = isAdmin.value ? await getLogStats(params) : await getUserLogStats(params)
    if (isApiSuccess(result) && result.data) {
      Object.assign(stats, result.data)
    }
  } catch (error) {
    console.error('获取统计失败', error)
  }
}

// 事件处理
function handleSearch() {
  pagination.page = 1
  fetchLogs()
  fetchStats()
}

function handleReset() {
  Object.assign(filters, {
    type: undefined,
    modelName: '',
    tokenName: '',
    group: '',
    username: '',
    channel: undefined,
    requestId: '',
  })
  const now = new Date()
  const yesterday = new Date(now.getTime() - 24 * 60 * 60 * 1000)
  dateRange.value = [yesterday, now] // 默认过去24小时
  pagination.page = 1
  fetchLogs()
  fetchStats()
}

function handleDateRangeChange() {
  handleSearch()
}

function handleSizeChange(size: number) {
  pagination.pageSize = size
  pagination.page = 1
  fetchLogs()
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchLogs()
}

function handleToggleSensitive() {
  showSensitive.value = !showSensitive.value
}

function showDetailsDialog(log: UsageLog) {
  selectedLog.value = log
  detailsDialogVisible.value = true
}

async function handleExport() {
  try {
    await ElMessageBox.confirm('确定要导出当前筛选条件的日志吗？', '导出确认', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info',
    })

    exporting.value = true
    const params = {
      ...filters,
      start_timestamp: formatDateTimeForApi(dateRange.value?.[0]),
      end_timestamp: formatDateTimeForApi(dateRange.value?.[1]),
    }

    const blob = await exportLogs(params, isAdmin.value)
    const filename = `usage-logs-${new Date().toISOString().split('T')[0]}.csv`
    downloadLogCSV(blob, filename)
    ElMessage.success('导出成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('导出失败')
      console.error(error)
    }
  } finally {
    exporting.value = false
  }
}

// 初始化
onMounted(() => {
  // 设置默认时间范围为过去24小时
  const now = Date.now()
  dateRange.value = [now - 24 * 60 * 60 * 1000, now]
  fetchLogs()
  fetchStats()
})
</script>

<style scoped>
.common-logs-container {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.stat-card {
  padding: 16px;
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-hint {
  font-size: 12px;
  line-height: 1.5;
  color: #909399;
}

.filter-card {
  padding: 20px;
}

.filter-form {
  margin: 0;
}

.table-card {
  padding: 20px;
}

.time-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.time-text {
  font-size: 13px;
  color: var(--home-text);
}

.type-tag {
  width: fit-content;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  background-color: #409eff;
  color: white;
}

.username {
  font-size: 14px;
}

.token-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-start;
}

.token-tag {
  max-width: 140px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.group-text {
  font-size: 12px;
  color: var(--home-muted);
}

.model-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-start;
}

.model-tag {
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.model-mapping {
  font-size: 12px;
}

.mapping-text {
  color: var(--home-muted);
}

.tokens-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.tokens-row {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.token-count {
  font-family: monospace;
}

.prompt-label {
  color: #409eff;
}

.completion-label {
  color: #67c23a;
}

.token-separator {
  color: var(--home-muted);
}

.cache-row {
  display: flex;
  gap: 12px;
  font-size: 11px;
}

.cache-label {
  color: #67c23a;
}

.cache-write-label {
  color: #e6a23c;
}

.timing-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: center;
}

.stream-tag {
  font-size: 11px;
  color: var(--home-muted);
}

.quota-cell {
  display: flex;
  align-items: center;
}


.quota-tag {
  font-family: monospace;
}

.channel-cell {
  display: flex;
  align-items: center;
}

.details-cell {
  display: flex;
  align-items: center;
}

.text-muted {
  color: var(--home-muted);
  font-size: 13px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.details-content {
  padding: 10px 0;
}

.other-data-section {
  margin-top: 16px;
}

.other-data-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: var(--home-text);
}

.billing-form {
  margin-bottom: 12px;
}

.other-data-json {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 400px;
  overflow-y: auto;
  margin: 0;
}

.ip-text {
  font-family: monospace;
  color: var(--home-text);
}
</style>
