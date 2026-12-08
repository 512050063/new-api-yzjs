<template>
  <div class="overview-page">
    <div class="page-header">
      <h1 class="greeting">{{ greeting }}，{{ username }}</h1>
      <p class="page-description">{{ '查看您的账户用量和消费趋势' }}</p>
    </div>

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
      <el-button type="primary" :icon="Refresh" :loading="loading" @click="refreshData">
        {{ '刷新' }}
      </el-button>
    </div>

    <MetricCards :data="overviewData" :loading="loading" />

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :xs="24" :md="8">
        <ModelDistribution :data="overviewData?.modelDistribution ?? []" :loading="loading" />
      </el-col>
      <el-col :xs="24" :md="16">
        <TokenTrend :data="overviewData?.tokenTrend ?? []" :loading="loading" />
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :xs="24" :md="16">
        <RecentUsage :data="overviewData?.recentUsage ?? []" :loading="loading" />
      </el-col>
      <el-col :xs="24" :md="8">
        <QuickActions />
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { Refresh } from '@element-plus/icons-vue'
import { getDashboardOverview } from './api'
import { isApiSuccess } from '@/utils/axios'
import { formatDateTimeForApi } from '@/utils/format'
import type { OverviewData } from './types'
import MetricCards from './components/overview/MetricCards.vue'
import ModelDistribution from './components/overview/ModelDistribution.vue'
import TokenTrend from './components/overview/TokenTrend.vue'
import RecentUsage from './components/overview/RecentUsage.vue'
import QuickActions from './components/overview/QuickActions.vue'

const authStore = useAuthStore()
const props = defineProps<{
  dateRange: [Date, Date]
}>()
const emit = defineEmits<{
  'update:dateRange': [value: [Date, Date]]
}>()
const username = computed(() => authStore.user?.username || '用户')
const loading = ref(false)
const overviewData = ref<OverviewData | null>(null)

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const dateShortcuts = computed(() => [
  { text: '近 7 天', value: () => [new Date(Date.now() - 7 * 86400000), new Date()] },
  { text: '近 30 天', value: () => [new Date(Date.now() - 30 * 86400000), new Date()] }
])

const fetchData = async (range: [Date, Date] = dateRange.value) => {
  loading.value = true
  try {
    const [start, end] = range
    const params = {
      startTime: formatDateTimeForApi(start),
      endTime: formatDateTimeForApi(end)
    }
    const res = await getDashboardOverview(params)
    if (isApiSuccess(res) && res.data) {
      overviewData.value = res.data
    }
  } catch (e) {
    console.error('获取概览数据失败', e)
  } finally {
    loading.value = false
  }
}

const onDateChange = (value: [Date, Date] | null) => {
  const nextRange = value ?? dateRange.value
  emit('update:dateRange', nextRange)
  fetchData(nextRange)
}

const refreshData = () => {
  fetchData()
}

const dateRange = computed<[Date, Date]>({
  get: () => props.dateRange,
  set: (value) => emit('update:dateRange', value)
})

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.overview-page {
  padding: 20px;
  background: var(--el-bg-color-page);
  min-height: 100%;
}

.page-header {
  margin-bottom: 20px;
}

.greeting {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 800;
  color: var(--el-text-color-primary);
}

.page-description {
  margin: 0;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

@media (max-width: 768px) {
  .overview-page {
    padding: 16px;
  }

  .greeting {
    font-size: 24px;
  }

  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
