<template>
  <div class="model-charts">
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>模型分析</span>
        </div>
      </template>
      <div v-loading="loading" class="chart-container" ref="chartRef"></div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { VChart } from '@visactor/vchart'
import { processChartData, VCHART_OPTION } from '../../utils'
import type { QuotaDataItem, TimeGranularity, ModelAnalyticsChartTab } from '../../types'

interface Props {
  data: QuotaDataItem[]
  loading?: boolean
  defaultChartTab?: ModelAnalyticsChartTab
  timeGranularity?: TimeGranularity
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  defaultChartTab: 'trend',
  timeGranularity: 'hour'
})

const chartRef = ref<HTMLElement>()
let chart: VChart | null = null

const updateChart = async () => {
  if (!chartRef.value) return

  await nextTick()

  const processedData = processChartData(props.data, props.timeGranularity)
  let spec = processedData.spec_model_line

  if (props.defaultChartTab === 'proportion') {
    spec = processedData.spec_pie
  } else if (props.defaultChartTab === 'top') {
    spec = processedData.spec_rank_bar
  }

  if (chart) {
    chart.updateSpec(spec)
  } else {
    chart = new VChart(spec, {
      dom: chartRef.value,
      mode: VCHART_OPTION.mode
    })
    chart.renderAsync()
  }
}

watch(() => [props.data, props.defaultChartTab, props.timeGranularity], () => {
  updateChart()
}, { deep: true })

onMounted(() => {
  updateChart()
})

onUnmounted(() => {
  if (chart) {
    try {
      // 安全释放图表，兼容不同版本的 API
      if (chart.release) {
        chart.release()
      } else if (chart.dispose) {
        chart.dispose()
      }
    } catch (e) {
      console.warn('Failed to release chart:', e)
    }
    chart = null
  }
})
</script>

<style scoped>
.model-charts {
  margin-bottom: 24px;
}

.chart-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

.chart-container {
  height: 400px;
}
</style>
