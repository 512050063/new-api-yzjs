<template>
  <el-card shadow="never" class="chart-card">
    <template #header>
      <div class="card-header">
        <span>{{ 'Token 趋势' }}</span>
      </div>
    </template>
    <div v-loading="loading" class="chart-container">
      <div v-if="!loading && (!props.data || props.data.length === 0)" class="empty-state">
        <el-empty :image-size="80" :description="'暂无数据'" />
      </div>
      <div v-else ref="chartRef" class="chart-wrapper" />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { VChart } from '@visactor/vchart'
import type { TokenTrendItem } from '../../types'
import { formatDecimal2, formatInt0 } from '../../utils'

const props = defineProps<{
  data: TokenTrendItem[]
  loading: boolean
}>()
const chartRef = ref<HTMLElement>()
let chart: VChart | null = null

function buildSpec() {
  return {
    type: 'bar',
    data: [
      {
        id: 'id0',
        values: props.data.map((item) => ({
          date: item.date,
          value: item.tokenUsed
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
      activeType: 'mark',
      dimension: { visible: false },
      group: { visible: false },
      mark: {
        title: (d: any) => d.date,
        content: [
          // Token 值按千分位保留整数，若后续把 tokenTrend 换成金额指标，只需把这里改为 formatDecimal2 即可
          { key: 'Token 数', value: (d: any) => formatInt0(d.value) }
        ]
      }
    },
    crosshair: {
      xField: { visible: false },
      yField: { visible: false }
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
        title: { visible: true, text: 'Token' },
        label: {
          visible: true,
          style: { fontSize: 11 },
          // 非金额也统一显式挂 formatter：整数 Token 值保留 0 位小数，避免 VChart 默认自动加 0~1 位小数而看起来像金额
          formatMethod: formatInt0,
        }
      }
    ]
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
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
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
