<template>
  <div class="consumption-chart">
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>消费分布</span>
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
import type { QuotaDataItem, TimeGranularity, ConsumptionDistributionChartType } from '../../types'

interface Props {
  data: QuotaDataItem[]
  loading?: boolean
  defaultChartType?: ConsumptionDistributionChartType
  timeGranularity?: TimeGranularity
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
  defaultChartType: 'bar',
  timeGranularity: 'hour'
})

const chartRef = ref<HTMLElement>()
let chart: VChart | null = null

const updateChart = async () => {
  if (!chartRef.value) return

  await nextTick()

  const processedData = processChartData(props.data, props.timeGranularity)
  const spec = props.defaultChartType === 'bar' ? processedData.spec_line : processedData.spec_area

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

watch(() => [props.data, props.defaultChartType, props.timeGranularity], () => {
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
.consumption-chart {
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
