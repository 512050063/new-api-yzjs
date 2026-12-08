<template>
  <el-card shadow="never" class="chart-card">
    <template #header>
      <div class="card-header">
        <span>{{ '模型消费占比' }}</span>
      </div>
    </template>
    <div v-loading="loading" class="chart-container">
      <div v-if="!loading && (!props.data || props.data.length === 0)" class="empty-state">
        <el-empty :image-size="80" :description="'暂无分布数据'" />
      </div>
      <div v-else ref="chartRef" class="chart-wrapper" />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { VChart } from '@visactor/vchart'
import type { ModelsDistributionItem } from '../../types'
import { formatDecimal2 } from '../../utils'

const props = defineProps<{
  data: ModelsDistributionItem[]
  loading: boolean
}>()
const chartRef = ref<HTMLElement>()
let chart: VChart | null = null

function buildSpec() {
  return {
    type: 'pie',
    data: [
      {
        id: 'id0',
        values: props.data.map((item) => ({
          type: item.modelName,
          value: item.quotaUsed
        }))
      }
    ],
    outerRadius: 0.8,
    innerRadius: 0.5,
    valueField: 'value',
    categoryField: 'type',
    title: { visible: false },
    legends: { visible: true, orient: 'left' },
    label: {
      visible: true,
      style: { fontSize: 11 },
      formatMethod: (_text: string, datum: any) => {
        return `${datum?.type ?? _text}\n${formatDecimal2(datum?.value)}`
      },
    },
    tooltip: {
      mark: {
        content: [
          { key: '模型', value: (d: any) => d.type },
          {
            key: '消费额度',
            value: (d: any) => formatDecimal2(d.value ?? 0),
          }
        ]
      }
    }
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
  height: 100%;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.chart-container {
  min-height: 350px;
  position: relative;
}

.chart-wrapper {
  width: 100%;
  height: 350px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 350px;
}
</style>
