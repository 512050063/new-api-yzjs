<template>
  <div class="user-analysis-page">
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

    <SelfSummaryCards :data="userData?.summary ?? null" :loading="loading" />

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :xs="24" :md="14">
        <ActivityTrend
          :data="userData?.activityTrend ?? []"
          :loading="loading"
          :metric="activeMetric"
          @update:metric="activeMetric = $event"
        />
      </el-col>
      <el-col :xs="24" :md="10">
        <ModelPreference :data="userData?.modelPreference ?? []" :loading="loading" />
      </el-col>
    </el-row>

    <UsageInsights :data="userData?.insights ?? []" :loading="loading" />
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getDashboardUserAnalysis } from './api'
import { isApiSuccess } from '@/utils/axios'
import { formatDateTimeForApi } from '@/utils/format'
import type { UserAnalysisData } from './types'
import SelfSummaryCards from './components/users/SelfSummaryCards.vue'
import ActivityTrend from './components/users/ActivityTrend.vue'
import ModelPreference from './components/users/ModelPreference.vue'
import UsageInsights from './components/users/UsageInsights.vue'

const loading = ref(false)
const userData = ref<UserAnalysisData | null>(null)
const activeMetric = ref('requestCount')
const props = defineProps<{
  dateRange: [Date, Date]
}>()
const emit = defineEmits<{
  'update:dateRange': [value: [Date, Date]]
}>()
const dateRange = computed<[Date, Date]>({
  get: () => props.dateRange,
  set: (value) => emit('update:dateRange', value)
})

const dateShortcuts = computed(() => [
  { text: '近 7 天', value: () => [new Date(Date.now() - 7 * 86400000), new Date()] },
  { text: '近 30 天', value: () => [new Date(Date.now() - 30 * 86400000), new Date()] }
])

const fetchData = async (range: [Date, Date] = dateRange.value) => {
  loading.value = true
  try {
    const [start, end] = range
    const res = await getDashboardUserAnalysis({
      startTime: formatDateTimeForApi(start),
      endTime: formatDateTimeForApi(end)
    })
    if (isApiSuccess(res) && res.data) {
      userData.value = res.data
    }
  } catch (e) {
    console.error('获取用户分析数据失败', e)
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

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.user-analysis-page {
  padding: 20px;
  background: var(--el-bg-color-page);
  min-height: 100%;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

@media (max-width: 768px) {
  .user-analysis-page {
    padding: 16px;
  }

  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
