<template>
  <el-card shadow="never" class="chart-card">
    <template #header>
      <div class="card-header">
        <span class="card-title">{{ '活跃趋势' }}</span>
        <el-radio-group
          v-if="props.data && props.data.length > 0"
          :model-value="metric"
          size="small"
          @change="onMetricChange"
        >
          <el-radio-button value="requestCount">{{ '请求次数' }}</el-radio-button>
          <el-radio-button value="quotaUsed">{{ '消费额度' }}</el-radio-button>
          <el-radio-button value="tokenUsed">{{ 'Token' }}</el-radio-button>
        </el-radio-group>
      </div>
    </template>
    <div v-loading="loading" class="chart-container">
      <div v-if="!loading && (!props.data || props.data.length === 0)" class="empty-state">
        <el-empty :image-size="80" :description="'暂无活跃数据'" />
      </div>
      <div v-else ref="chartRef" class="chart-wrapper" />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue'
import { VChart } from '@visactor/vchart'
import type { ActivityTrendItem } from '../../types'
import { buildYAxisLabelFormat, buildTooltipValueFormat } from '../../utils'

const props = defineProps<{
  data: ActivityTrendItem[]
  loading: boolean
  metric: string
}>()

const emit = defineEmits<{
  'update:metric': [value: string]
}>()
const chartRef = ref<HTMLElement>()
let chart: VChart | null = null

const metricLabel = computed(() => {
  const labels: Record<string, string> = {
    requestCount: '请求次数',
    quotaUsed: '消费额度',
    tokenUsed: 'Token'
  }
  return labels[props.metric] || props.metric
})

function onMetricChange(val: string | number | boolean) {
  emit('update:metric', String(val))
}

function buildSpec() {
  const yField = props.metric
  const axisLabelFormatter = buildYAxisLabelFormat(yField)
  const tooltipValueFormatter = buildTooltipValueFormat(yField)
  return {
    type: 'bar',
    data: [
      {
        id: 'id0',
        values: props.data.map((item) => ({
          date: item.date,
          value: item[yField as keyof ActivityTrendItem] as number
        }))
      }
    ],
    xField: 'date',
    yField: 'value',
    title: { visible: false },
    bar: {
      style: {
        cornerRadius: [2, 2, 0, 0]
      }
    },
    tooltip: {
      mark: {
        title: (d: any) => d.date,
        content: [
          { key: metricLabel.value, value: (d: any) => tooltipValueFormatter(d.value) }
        ]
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
        title: { visible: true, text: metricLabel.value },
        label: {
          visible: true,
          style: { fontSize: 11 },
          formatMethod: axisLabelFormatter,
        }
      }
    ]
  }
}

async function renderChart() {
  if (!chartRef.value || !props.data || props.data.length === 0) return

  await nextTick()
  const spec = buildSpec()

  if (chart) {
    chart.updateSpec(spec)
  } else {
    chart = new VChart(spec, { dom: chartRef.value })
    chart.renderAsync()
  }
}

watch(() => [props.data, props.metric], () => { renderChart() }, { deep: true })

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
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.card-title {
  flex-shrink: 0;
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
