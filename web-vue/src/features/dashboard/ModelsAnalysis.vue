<template>
  <div class="models-analysis-page">
    <ModelFilters
      :model-names="modelNames"
      :loading="loading"
      :date-range="dateRange"
      @update:date-range="emit('update:dateRange', $event)"
      @filter-change="onFilterChange"
    />

    <ModelStatCards
      :summary="modelsData?.summary ?? null"
      :loading="loading"
      :days="statDays"
    />

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :xs="24" :md="16">
        <ModelTrendChart
          :data="modelsData?.trend ?? []"
          :loading="loading"
        />
      </el-col>
      <el-col :xs="24" :md="8">
        <ModelDistributionChart
          :data="modelsData?.distribution ?? []"
          :loading="loading"
        />
      </el-col>
    </el-row>

    <ModelDetailTable
      :data="modelsData?.details ?? []"
      :total="modelsData?.total ?? 0"
      :loading="loading"
      :page="filters.page"
      :size="filters.size"
      @page-change="onPageChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getDashboardModels } from './api'
import { isApiSuccess } from '@/utils/axios'
import { formatDateTimeForApi } from '@/utils/format'
import type { ModelsData } from './types'
import ModelFilters from './components/models/ModelFilters.vue'
import ModelStatCards from './components/models/ModelStatCards.vue'
import ModelTrendChart from './components/models/ModelTrendChart.vue'
import ModelDistributionChart from './components/models/ModelDistributionChart.vue'
import ModelDetailTable from './components/models/ModelDetailTable.vue'

interface Filters {
  modelName: string
  page: number
  size: number
}

const loading = ref(false)
const modelsData = ref<ModelsData | null>(null)
const props = defineProps<{
  dateRange: [Date, Date]
}>()
const emit = defineEmits<{
  'update:dateRange': [value: [Date, Date]]
}>()

const filters = ref<Filters>({
  modelName: '',
  page: 1,
  size: 20
})

const dateRange = computed<[Date, Date]>(() => props.dateRange)

const modelNames = computed<string[]>(() => {
  if (!modelsData.value?.distribution) return []
  return modelsData.value.distribution.map((item) => item.modelName)
})

const statDays = computed(() => {
  const diff = props.dateRange[1].getTime() - props.dateRange[0].getTime()
  return Math.max(1, Math.ceil(diff / 86400000))
})

async function fetchData(range: [Date, Date] = props.dateRange) {
  loading.value = true
  try {
    const params = {
      startTime: formatDateTimeForApi(range[0]),
      endTime: formatDateTimeForApi(range[1]),
      modelName: filters.value.modelName || undefined,
      page: filters.value.page,
      size: filters.value.size
    }
    const res = await getDashboardModels(params)
    if (isApiSuccess(res) && res.data) {
      modelsData.value = res.data
    }
  } catch (e) {
    console.error('获取模型分析数据失败', e)
  } finally {
    loading.value = false
  }
}

function onFilterChange(f: { startTime: Date; endTime: Date; modelName: string }) {
  emit('update:dateRange', [f.startTime, f.endTime])
  filters.value.modelName = f.modelName
  filters.value.page = 1
  fetchData([f.startTime, f.endTime])
}

function onPageChange(page: number) {
  filters.value.page = page
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.models-analysis-page {
  padding: 20px;
  background: var(--el-bg-color-page);
  min-height: 100%;
}

@media (max-width: 768px) {
  .models-analysis-page {
    padding: 16px;
  }
}
</style>
