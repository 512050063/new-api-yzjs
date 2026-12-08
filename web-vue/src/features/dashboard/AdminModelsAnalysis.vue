<template>
  <div class="admin-dashboard-page">
    <div class="filter-bar">
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        :range-separator="'至'"
        :start-placeholder="'开始日期'"
        :end-placeholder="'结束日期'"
        :shortcuts="dateShortcuts"
        @change="onDateChange"
      />
      <el-input v-model="modelName" clearable :placeholder="'模型名称'" style="width: 180px" @change="refreshData" />
      <el-input v-model="username" clearable :placeholder="'用户名'" style="width: 180px" @change="refreshData" />
      <el-select v-model="metric" style="width: 160px" @change="refreshData">
        <el-option :label="'请求数（次）'" value="requests" />
        <el-option :label="'Token'" value="tokens" />
        <el-option :label="'消耗金额（元）'" value="quota" />
      </el-select>
      <el-button type="primary" :icon="Refresh" :loading="loading" @click="refreshData">{{ '刷新' }}</el-button>
    </div>

    <el-alert v-if="error" type="error" :title="error" show-icon class="state-alert" />
    <AdminModelMetricCards :summary="data?.summary" :period-days="periodDays" :loading="loading" />

    <el-row :gutter="16" class="dashboard-grid">
      <el-col :xs="24" :lg="15">
        <AdminSectionTable
          :title="'模型调用趋势'"
          :unit="'当前指标单位随筛选切换：次 / Token / 元'"
          :rows="data?.trend ?? []"
          :loading="loading"
          :columns="trendColumns"
        />
      </el-col>
      <el-col :xs="24" :lg="9">
        <AdminSectionTable
          :title="'模型占比'"
          :unit="'绝对值 + 占比'"
          :rows="data?.distribution ?? []"
          :loading="loading"
          :columns="modelColumns"
        />
      </el-col>
    </el-row>

    <div class="dashboard-grid">
      <AdminSectionTable
        :title="'模型明细表'"
        :unit="'次 / Token / 元 / ms'"
        :rows="data?.details ?? []"
        :loading="loading"
        :columns="detailColumns"
        show-more
        @more="openModal"
      />
    </div>

    <AdminDetailModal v-model="modalVisible" kind="modelDetails" :base-query="queryParams" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminDashboardModels } from './api'
import { isApiSuccess } from '@/utils/axios'
import AdminDetailModal from './components/admin/AdminDetailModal.vue'
import AdminModelMetricCards from './components/admin/AdminModelMetricCards.vue'
import AdminSectionTable from './components/admin/AdminSectionTable.vue'
import type { AdminModelsData, DashboardMetric } from './types'
import { formatDateTimeForApi } from '@/utils/format'

const props = defineProps<{
  dateRange: [Date, Date]
}>()
const emit = defineEmits<{
  'update:dateRange': [value: [Date, Date]]
}>()
const loading = ref(false)
const error = ref('')
const data = ref<AdminModelsData | null>(null)
const metric = ref<DashboardMetric>('quota')
const modelName = ref('')
const username = ref('')
const dateRange = computed<[Date, Date]>({
  get: () => props.dateRange,
  set: (value) => emit('update:dateRange', value)
})
const modalVisible = ref(false)

const dateShortcuts = computed(() => [
  { text: '近 7 天', value: () => [new Date(Date.now() - 7 * 86400000), new Date()] },
  { text: '近 30 天', value: () => [new Date(Date.now() - 30 * 86400000), new Date()] }
])

const queryParams = computed(() => {
  const [start, end] = dateRange.value
  return {
    startTime: formatDateTimeForApi(start),
    endTime: formatDateTimeForApi(end),
    metric: metric.value,
    modelName: modelName.value || undefined,
    username: username.value || undefined
  }
})

const periodDays = computed(() => {
  const [start, end] = dateRange.value
  return Math.max(1, Math.ceil((end.getTime() - start.getTime()) / 86400000))
})

const trendColumns = computed(() => [
  { prop: 'statDate', label: '日期' },
  { prop: 'modelName', label: '模型' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'tokenUsed', label: 'Token' },
  { prop: 'quotaUsed', label: '消耗金额（元）' }
])
const modelColumns = computed(() => [
  { prop: 'modelName', label: '模型' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'tokenUsed', label: 'Token' },
  { prop: 'quotaUsed', label: '消耗金额（元）' }
])
const detailColumns = computed(() => [
  { prop: 'statDate', label: '日期' },
  { prop: 'modelName', label: '模型' },
  { prop: 'userCount', label: '使用用户数' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'tokenUsed', label: 'Token' },
  { prop: 'quotaUsed', label: '消耗金额（元）' }
])

async function fetchData(range: [Date, Date] = dateRange.value) {
  loading.value = true
  error.value = ''
  try {
    const res = await getAdminDashboardModels(queryParams.value)
    if (isApiSuccess(res) && res.data) {
      data.value = res.data
    } else {
      error.value = res.message || '模型分析数据加载失败'
    }
  } catch (e) {
    console.error('模型分析数据加载失败', e)
    error.value = '模型分析数据加载失败'
  } finally {
    loading.value = false
  }
}

function onDateChange(value: [Date, Date] | null) {
  const nextRange = value ?? dateRange.value
  emit('update:dateRange', nextRange)
  fetchData(nextRange)
}

function refreshData() {
  fetchData()
}

function openModal() {
  modalVisible.value = true
}

onMounted(refreshData)
</script>

<style scoped>
.admin-dashboard-page {
  padding: 20px;
  background: var(--el-bg-color-page);
  min-height: 100%;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.dashboard-grid {
  margin-top: 16px;
  row-gap: 16px;
}

.state-alert {
  margin-bottom: 16px;
}

@media (max-width: 768px) {
  .admin-dashboard-page {
    padding: 16px;
  }

  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
