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
      <el-input v-model="username" clearable :placeholder="'用户名'" style="width: 180px" @change="refreshData" />
      <el-select v-model="role" clearable :placeholder="'用户类型'" style="width: 140px" @change="refreshData">
        <el-option :label="'普通用户'" :value="1" />
        <el-option :label="'管理员'" :value="10" />
        <el-option :label="'超级管理员'" :value="100" />
      </el-select>
      <el-select v-model="status" clearable :placeholder="'用户状态'" style="width: 140px" @change="refreshData">
        <el-option :label="'启用'" :value="1" />
        <el-option :label="'禁用'" :value="2" />
      </el-select>
      <el-select v-model="metric" style="width: 160px" @change="refreshData">
        <el-option :label="'请求数（次）'" value="requests" />
        <el-option :label="'Token'" value="tokens" />
        <el-option :label="'消耗金额（元）'" value="quota" />
      </el-select>
      <el-button type="primary" :icon="Refresh" :loading="loading" @click="refreshData">{{ '刷新' }}</el-button>
    </div>

    <el-alert v-if="error" type="error" :title="error" show-icon class="state-alert" />
    <AdminUserMetricCards :summary="data?.summary" :loading="loading" />

    <div class="dashboard-grid">
      <AdminSectionTable
        :title="'活跃用户趋势'"
        :unit="'人 / 次 / 元'"
        :rows="data?.activityTrend ?? []"
        :loading="loading"
        :columns="trendColumns"
      />
    </div>

    <el-row :gutter="16" class="dashboard-grid">
      <el-col :xs="24" :lg="12">
        <AdminSectionTable
          :title="'用户消耗分布'"
          :unit="'元 / 占比'"
          :rows="data?.distribution ?? []"
          :loading="loading"
          :columns="userColumns"
          show-more
          @more="openModal('userDistribution')"
        />
      </el-col>
      <el-col :xs="24" :lg="12">
        <AdminSectionTable
          :title="'用户排行表'"
          :unit="'次 / Token / 元 / 余额'"
          :rows="data?.ranking ?? []"
          :loading="loading"
          :columns="rankingColumns"
          show-more
          @more="openModal('userRanking')"
        />
      </el-col>
    </el-row>

    <AdminDetailModal v-model="modalVisible" :kind="modalKind" :base-query="queryParams" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminDashboardUsers } from './api'
import { isApiSuccess } from '@/utils/axios'
import AdminDetailModal from './components/admin/AdminDetailModal.vue'
import AdminUserMetricCards from './components/admin/AdminUserMetricCards.vue'
import AdminSectionTable from './components/admin/AdminSectionTable.vue'
import type { AdminDetailKind, AdminUsersData, DashboardMetric } from './types'
import { formatDateTimeForApi } from '@/utils/format'

const props = defineProps<{
  dateRange: [Date, Date]
}>()
const emit = defineEmits<{
  'update:dateRange': [value: [Date, Date]]
}>()
const loading = ref(false)
const error = ref('')
const data = ref<AdminUsersData | null>(null)
const username = ref('')
const role = ref<number | undefined>()
const status = ref<number | undefined>()
const metric = ref<DashboardMetric>('quota')
const dateRange = computed<[Date, Date]>({
  get: () => props.dateRange,
  set: (value) => emit('update:dateRange', value)
})
const modalVisible = ref(false)
const modalKind = ref<AdminDetailKind>('userDistribution')

const dateShortcuts = computed(() => [
  { text: '近 7 天', value: () => [new Date(Date.now() - 7 * 86400000), new Date()] },
  { text: '近 30 天', value: () => [new Date(Date.now() - 30 * 86400000), new Date()] }
])

const queryParams = computed(() => {
  const [start, end] = dateRange.value
  return {
    startTime: formatDateTimeForApi(start),
    endTime: formatDateTimeForApi(end),
    username: username.value || undefined,
    role: role.value,
    status: status.value,
    metric: metric.value
  }
})

const trendColumns = computed(() => [
  { prop: 'statDate', label: '日期' },
  { prop: 'activeUserCount', label: '活跃用户（人）' },
  { prop: 'newUserCount', label: '新增用户（人）' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'quotaUsed', label: '消耗金额（元）' }
])
const userColumns = computed(() => [
  { prop: 'username', label: '用户' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'tokenUsed', label: 'Token' },
  { prop: 'quotaUsed', label: '消耗金额（元）' },
  { prop: 'lastCallTime', label: '最近调用' }
])
const rankingColumns = computed(() => [
  { prop: 'username', label: '用户' },
  { prop: 'role', label: '角色' },
  { prop: 'status', label: '状态' },
  { prop: 'requestCount', label: '请求数（次）' },
  { prop: 'tokenUsed', label: 'Token' },
  { prop: 'quotaUsed', label: '消耗金额（元）' },
  { prop: 'balance', label: '余额（元）' },
  { prop: 'tokenCount', label: 'Key 数' },
  { prop: 'lastCallTime', label: '最近调用' }
])

async function fetchData(range: [Date, Date] = dateRange.value) {
  loading.value = true
  error.value = ''
  try {
    const res = await getAdminDashboardUsers(queryParams.value)
    if (isApiSuccess(res) && res.data) {
      data.value = res.data
    } else {
      error.value = res.message || '用户分析数据加载失败'
    }
  } catch (e) {
    console.error('用户分析数据加载失败', e)
    error.value = '用户分析数据加载失败'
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
