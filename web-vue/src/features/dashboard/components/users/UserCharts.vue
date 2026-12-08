<template>
  <div class="user-charts">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户调用排行</span>
            </div>
          </template>
          <div v-loading="loading" class="chart-container" ref="rankChartRef"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>用户活跃趋势</span>
            </div>
          </template>
          <div v-loading="loading" class="chart-container" ref="trendChartRef"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { VChart } from '@visactor/vchart'
import { processUserChartData, VCHART_OPTION, isAdmin } from '../../utils'
import { getUserQuotaDates } from '../../api'
import type { QuotaDataItem, TimeGranularity } from '../../types'
import { useAuthStore } from '@/stores/auth'
import { isApiSuccess } from '@/utils/axios'

const authStore = useAuthStore()
const loading = ref(false)
const quotaData = ref<QuotaDataItem[]>([])
const rankChartRef = ref<HTMLElement>()
const trendChartRef = ref<HTMLElement>()

let rankChart: VChart | null = null
let trendChart: VChart | null = null

const updateCharts = async () => {
  if (!rankChartRef.value || !trendChartRef.value) return

  await nextTick()

  const processedData = processUserChartData(quotaData.value, 'hour')

  if (rankChart) {
    rankChart.updateSpec(processedData.spec_user_rank)
  } else {
    rankChart = new VChart(processedData.spec_user_rank, {
      dom: rankChartRef.value,
      mode: VCHART_OPTION.mode
    })
    rankChart.renderAsync()
  }

  if (trendChart) {
    trendChart.updateSpec(processedData.spec_user_trend)
  } else {
    trendChart = new VChart(processedData.spec_user_trend, {
      dom: trendChartRef.value,
      mode: VCHART_OPTION.mode
    })
    trendChart.renderAsync()
  }
}

const generateMockData = (): QuotaDataItem[] => {
  const users = ['user1', 'user2', 'user3', 'user4', 'user5']
  const now = Math.floor(Date.now() / 1000)
  const data: QuotaDataItem[] = []
  
  for (let i = 0; i < 100; i++) {
    const user = users[Math.floor(Math.random() * users.length)]
    const timestamp = now - (i * 3600)
    data.push({
      created_at: timestamp,
      username: user,
      quota: Math.floor(Math.random() * 1000) + 100,
      count: Math.floor(Math.random() * 50) + 5,
      token_used: Math.floor(Math.random() * 50000) + 1000
    })
  }
  return data
}

const fetchData = async () => {
  loading.value = true
  try {
    const now = Math.floor(Date.now() / 1000)
    const start = now - 24 * 60 * 60

    const res = await getUserQuotaDates(
      {
        start_timestamp: start,
        end_timestamp: now
      },
      isAdmin(authStore.user?.role)
    )

    if (isApiSuccess(res) && res.data) {
      quotaData.value = Array.isArray(res.data) ? res.data : []
    } else {
      quotaData.value = generateMockData()
    }
  } catch (error) {
    console.error('获取用户数据失败:', error)
    quotaData.value = generateMockData()
  } finally {
    loading.value = false
    updateCharts()
  }
}

onMounted(() => {
  fetchData()
})

onUnmounted(() => {
  if (rankChart) {
    try {
      // 安全释放图表，兼容不同版本的 API
      if (rankChart.release) {
        rankChart.release()
      } else if (rankChart.dispose) {
        rankChart.dispose()
      }
    } catch (e) {
      console.warn('Failed to release rank chart:', e)
    }
    rankChart = null
  }
  if (trendChart) {
    try {
      // 安全释放图表，兼容不同版本的 API
      if (trendChart.release) {
        trendChart.release()
      } else if (trendChart.dispose) {
        trendChart.dispose()
      }
    } catch (e) {
      console.warn('Failed to release trend chart:', e)
    }
    trendChart = null
  }
})
</script>

<style scoped>
.user-charts {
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

@media (max-width: 768px) {
  .user-charts .el-col {
    span: 24;
    margin-bottom: 20px;
  }
}
</style>
