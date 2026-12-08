<template>
  <el-card shadow="never" class="chart-card">
    <template #header>
      <div class="card-header">
        <span>{{ '模型调用趋势' }}</span>
        <el-radio-group v-model="selectedMetric" size="small" @change="onMetricChange">
          <el-radio-button value="requestCount">{{ '请求次数' }}</el-radio-button>
          <el-radio-button value="quotaUsed">{{ '消费额度' }}</el-radio-button>
          <el-radio-button value="tokenUsed">{{ 'Token' }}</el-radio-button>
        </el-radio-group>
      </div>
    </template>
    <div v-loading="loading" class="chart-container">
      <div v-if="!loading && (!props.data || props.data.length === 0)" class="empty-state">
        <el-empty :image-size="80" :description="'暂无趋势数据'" />
      </div>
      <div v-else ref="chartRef" class="chart-wrapper" />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import { VChart } from '@visactor/vchart'
import type { ModelsTrendItem } from '../../types'
import { buildYAxisLabelFormat, buildTooltipValueFormat } from '../../utils'

type MetricField = 'requestCount' | 'quotaUsed' | 'tokenUsed'

const props = defineProps<{
  data: ModelsTrendItem[]
  loading: boolean
}>()
const chartRef = ref<HTMLElement>()
const selectedMetric = ref<MetricField>('requestCount')
let chart: VChart | null = null
const MODEL_TREND_COLORS = ['#2563eb', '#16a34a', '#f97316', '#7c3aed', '#dc2626', '#0891b2']

const metricLabels = computed<Record<MetricField, string>>(() => ({
  requestCount: '请求次数',
  quotaUsed: '消费额度',
  tokenUsed: 'Token'
}))

function buildSpec() {
  const metric = selectedMetric.value
  const axisLabelFormatter = buildYAxisLabelFormat(metric)
  const tooltipValueFormatter = buildTooltipValueFormat(metric)
  return {
    type: 'bar',
    data: [
      {
        id: 'id0',
        values: props.data.map((item) => ({
          date: item.date,
          modelName: item.modelName,
          value: item[metric]
        }))
      }
    ],
    xField: 'date',
    yField: 'value',
    seriesField: 'modelName',
    color: MODEL_TREND_COLORS,
    legends: { visible: true, orient: 'top' },
    tooltip: {
      activeType: 'mark',
      dimension: { visible: false },
      group: { visible: false },
      mark: {
        title: (d: any) => d.modelName,
        content: [
          {
            key: metricLabels.value[metric],
            value: (d: any) => tooltipValueFormatter(d.value ?? 0)
          },
          { key: '日期', value: (d: any) => d.date }
        ]
      }
    },
    crosshair: {
      xField: { visible: false },
      yField: { visible: false }
    },
    bar: {
      style: {
        cornerRadius: [2, 2, 0, 0]
      }
    },
    axes: [
      {
        orient: 'bottom',
        label: {
          visible: true,
          style: { fontSize: 11 }
        }
      },
      {
        orient: 'left',
        title: { visible: true, text: metricLabels.value[metric] },
        label: {
          visible: true,
          style: { fontSize: 11 },
          formatMethod: axisLabelFormatter,
        }
      }
    ],
    stack: false,
    percent: false
  }
}

async function renderChart() {
  if (!props.data || props.data.length === 0) return
  await nextTick()
  if (!chartRef.value) return
  const spec = buildSpec()

  if (chart) {
    chart.updateSpec(spec)
  } else {
    chart = new VChart(spec, { dom: chartRef.value })
    chart.renderAsync()
  }
}

function onMetricChange() {
  renderChart()
}

watch(() => props.data, () => { renderChart() }, { deep: true })

onMounted(() => { renderChart() })

onUnmounted(() => {
  if (chart) {
    try {
      if (chart.release) {
        chart.release()
      } else if ((chart as any).dispose) {
        ;(chart as any).dispose()
      }
    } catch (e) {
      console.warn('Failed to release chart:', e)
    }
    chart = null
  }
})
</script>

<style scoped>
.chart-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.chart-container {
  min-height: 300px;
  position: relative;
}

.chart-wrapper {
  width: 100%;
  height: 300px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 300px;
}
</style>
