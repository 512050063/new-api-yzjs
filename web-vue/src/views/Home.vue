<template>
  <div class="home-container">
    <h1>欢迎</h1>
    
    <el-card class="mb-4">
      <h2 class="mb-4">计数: {{ counterStore.count }}</h2>
      <h3 class="mb-4">双倍计数: {{ counterStore.doubleCount }}</h3>
      <div class="button-group">
        <el-button type="primary" @click="counterStore.increment">
          增加
        </el-button>
        <el-button type="warning" @click="counterStore.decrement">
          减少
        </el-button>
        <el-button @click="counterStore.reset">
          重置
        </el-button>
      </div>
    </el-card>

    <el-card class="mb-4">
      <h2 class="mb-4">Vue Query 示例</h2>
      <div v-if="dataQuery.isLoading">加载中...</div>
      <div v-else-if="dataQuery.isError">
        错误: {{ dataQuery.error?.message }}
      </div>
      <div v-else>数据: {{ dataQuery.data }}</div>
    </el-card>

    <el-card class="mb-4">
      <h2 class="mb-4">VChart 示例</h2>
      <div ref="chartContainer" style="width: 100%; height: 300px;"></div>
    </el-card>

    <div class="date-info">
      <p>当前时间: {{ currentTime }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useCounterStore } from '@/stores/counter'
import { useQuery } from '@tanstack/vue-query'
import VChart from '@visactor/vchart'
import dayjs from 'dayjs'

const counterStore = useCounterStore()

const dataQuery = useQuery({
  queryKey: ['sampleData'],
  queryFn: async () => {
    await new Promise(resolve => setTimeout(resolve, 1000))
    return { message: '这是来自 Vue Query 的数据', timestamp: Date.now() }
  }
})

const chartContainer = ref<HTMLElement | null>(null)
let chart: VChart | null = null

onMounted(() => {
  if (chartContainer.value) {
    const spec = {
      type: 'bar',
      data: {
        values: [
          { name: 'Mon', value: 20 },
          { name: 'Tue', value: 46 },
          { name: 'Wed', value: 35 },
          { name: 'Thu', value: 50 },
          { name: 'Fri', value: 49 },
          { name: 'Sat', value: 70 },
          { name: 'Sun', value: 91 }
        ]
      },
      xField: 'name',
      yField: 'value'
    }
    chart = new VChart(spec, {
      dom: chartContainer.value
    })
    chart.renderAsync()
  }
})

onUnmounted(() => {
  if (chart) {
    chart.release()
  }
})

const currentTime = ref('')
let timer: number | null = null

const updateTime = () => {
  currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss')
}

onMounted(() => {
  updateTime()
  timer = window.setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
.home-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.mb-4 {
  margin-bottom: 20px;
}

.button-group {
  display: flex;
  gap: 10px;
}

.date-info {
  margin-top: 20px;
  text-align: center;
  color: #666;
}
</style>
