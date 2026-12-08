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
      <el-select v-model="metric" style="width: 160px" @change="refreshData">
        <el-option :label="'请求数（次）'" value="requests" />
        <el-option :label="'Token'" value="tokens" />
        <el-option :label="'消耗金额（元）'" value="quota" />
      </el-select>
      <el-button type="primary" :icon="Refresh" :loading="loading" @click="refreshData">
        {{ '刷新' }}
      </el-button>
    </div>

    <el-alert v-if="error" type="error" :title="error" show-icon class="state-alert" />
    <AdminMetricCards :summary="data?.summary" :loading="loading" />

    <el-row :gutter="16" class="dashboard-grid">
      <el-col :xs="24" :lg="14">
        <AdminSectionTable
          :title="'平台趋势'"
          :unit="'请求数：次 / Token / 消耗金额：元'"
          :rows="data?.platformTrend ?? []"
          :loading="loading"
          :columns="trendColumns"
        />
      </el-col>
      <el-col :xs="24" :lg="10">
        <AdminSectionTable
          :title="'模型消耗分布'"
          :unit="'元 / 占比'"
          :rows="data?.modelDistribution ?? []"
          :loading="loading"
          :columns="modelColumns"
        />
      </el-col>
    </el-row>

    <div class="overview-bottom-grid">
      <div class="overview-bottom-item">
        <AdminSectionTable
          :title="'最近调用'"
          :unit="'元 / Token / ms'"
          :rows="data?.recentCalls ?? []"
          :loading="loading"
          :columns="recentColumns"
          show-more
          @more="openModal('recentCalls')"
        />
      </div>
      <div class="overview-bottom-item">
        <AdminSectionTable
          :title="'模型排行'"
          :unit="'次 / Token / 元'"
          :rows="data?.topModels ?? []"
          :loading="loading"
          :columns="modelColumns"
          show-more
          @more="openModal('topModels')"
        />
      </div>
      <div class="overview-bottom-item">
        <AdminSectionTable
          :title="'用户排行'"
          :unit="'次 / Token / 元'"
          :rows="data?.topUsers ?? []"
          :loading="loading"
          :columns="userColumns"
          show-more
          @more="openModal('topUsers')"
        />
      </div>
    </div>

    <AdminDetailModal v-model="modalVisible" :kind="modalKind" :base-query="queryParams" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminDashboardOverview } from './api'
import { isApiSuccess } from '@/utils/axios'
import AdminDetailModal from './components/admin/AdminDetailModal.vue'
import AdminMetricCards from './components/admin/AdminMetricCards.vue'
import AdminSectionTable from './components/admin/AdminSectionTable.vue'
import type { AdminDetailKind, AdminOverviewData, DashboardMetric } from './types'
import { formatDateTimeForApi } from '@/utils/format'

const props = defineProps<{
  dateRange: [Date, Date]
}>()
const emit = defineEmits<{
  'update:dateRange': [value: [Date, Date]]
}>()
const loading = ref(false)
const error = ref('')
const data = ref<AdminOverviewData | null>(null)
const metric = ref<DashboardMetric>('quota')
const dateRange = computed<[Date, Date]>({
  get: () => props.dateRange,
  set: (value) => emit('update:dateRange', value)
})
const modalVisible = ref(false)
const modalKind = ref<AdminDetailKind>('recentCalls')

const dateShortcuts = computed(() => [
  { text: '近 7 天', value: () => [new Date(Date.now() - 7 * 86400000), new Date()] },
  { text: '近 30 天', value: () => [new Date(Date.now() - 30 * 86400000), new Date()] }
])

const queryParams = computed(() => {
  const [start, end] = dateRange.value
  return {
    startTime: formatDateTimeForApi(start),
    endTime: formatDateTimeForApi(end),
    metric: metric.value
  }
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
const recentColumns = computed(() => [
  { prop: 'createdAt', label: '调用时间' },
  { prop: 'username', label: '用户' },
  { prop: 'modelName', label: '模型' },
  { prop: 'quota', label: '消耗金额（元）' },
  { prop: 'useTime', label: '响应时间（ms）' }
])
const userColumns = computed(() => [
  { prop: 'username', label: '用户' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'tokenUsed', label: 'Token' },
  { prop: 'quotaUsed', label: '消耗金额（元）' }
])

async function fetchData(range: [Date, Date] = dateRange.value) {
  loading.value = true
  error.value = ''
  try {
    const res = await getAdminDashboardOverview(queryParams.value)
    if (isApiSuccess(res) && res.data) {
      data.value = res.data
    } else {
      error.value = res.message || '全平台概览数据加载失败'
    }
  } catch (e) {
    console.error('全平台概览数据加载失败', e)
    error.value = '全平台概览数据加载失败'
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

function openModal(kind: AdminDetailKind) {
  modalKind.value = kind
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

.overview-bottom-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  align-items: stretch;
  margin-top: 16px;
}

.overview-bottom-item {
  min-width: 0;
  height: 400px;
}

.overview-bottom-item :deep(.admin-section) {
  height: 100%;
  min-height: 0;
}

.state-alert {
  margin-bottom: 16px;
}

@media (max-width: 1200px) {
  .overview-bottom-grid {
    grid-template-columns: 1fr;
  }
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
