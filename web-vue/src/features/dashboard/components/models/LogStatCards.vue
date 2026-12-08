<template>
  <div class="log-stat-cards">
    <el-card class="stats-container">
      <div class="stats-grid" :class="{ 'grid-cols-2': stats.length === 5 }">
        <div 
          class="stat-item" 
          v-for="(stat, idx) in stats" 
          :key="stat.label"
          :class="{ 'col-span-2': idx === stats.length - 1 && stats.length % 2 !== 0 }"
        >
          <div class="stat-label-row">
            <el-icon class="stat-icon" :size="14">
              <component :is="stat.icon" />
            </el-icon>
            <span class="stat-label">{{ stat.label }}</span>
          </div>
          <div v-if="loading" class="loading-skeleton">
            <div class="skeleton-value"></div>
            <div class="skeleton-desc"></div>
          </div>
          <div v-else>
            <div class="stat-value">{{ stat.formattedValue }}</div>
            <div class="stat-description">{{ stat.description }}</div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { List, PriceTag, Document, TrendCharts, Star } from '@element-plus/icons-vue'
import { getUserQuotaDates } from '../../api'
import type { DashboardFilters, QuotaDataItem } from '../../types'
import { isAdmin } from '../../utils'
import { useAuthStore } from '@/stores/auth'
import { isApiSuccess } from '@/utils/axios'
import { formatNumber, formatQuota, safeDivide } from '@/utils/format'

interface Props {
  filters: DashboardFilters
  onDataUpdate?: (data: QuotaDataItem[], loading: boolean) => void
}

const props = defineProps<Props>()

const authStore = useAuthStore()
const loading = ref(false)
const quotaData = ref<QuotaDataItem[]>([])
const timeRangeMinutes = ref(0)

interface StatConfig {
  label: string
  icon: any
  description: string
  getValue: (totalCount: number, totalQuota: number, totalTokens: number, minutes: number) => string | number
}

const statConfigs: StatConfig[] = [
  {
    label: '请求次数',
    icon: List,
    description: '统计请求数',
    getValue: (count) => formatNumber(count)
  },
  {
    label: '消费配额',
    icon: PriceTag,
    description: '统计配额',
    getValue: (_, quota) => formatQuota(quota)
  },
  {
    label: 'Token使用',
    icon: Document,
    description: '统计Token',
    getValue: (_, __, tokens) => formatNumber(tokens)
  },
  {
    label: '平均 RPM',
    icon: TrendCharts,
    description: '每分钟请求数',
    getValue: (count, _, __, minutes) => formatNumber(safeDivide(count, minutes))
  },
  {
    label: '平均 TPM',
    icon: Star,
    description: '每分钟Token',
    getValue: (_, __, tokens, minutes) => formatNumber(safeDivide(tokens, minutes))
  }
]

const stats = computed(() => {
  let totalCount = 0
  let totalQuota = 0
  let totalTokens = 0

  quotaData.value.forEach(item => {
    totalCount += item.count || 0
    totalQuota += item.quota || 0
    totalTokens += item.token_used || 0
  })

  return statConfigs.map(config => ({
    label: config.label,
    icon: config.icon,
    description: config.description,
    formattedValue: config.getValue(totalCount, totalQuota, totalTokens, timeRangeMinutes.value || 1)
  }))
})

const fetchData = async () => {
  loading.value = true
  try {
    const startTimestamp = props.filters.start_timestamp ? Math.floor(new Date(props.filters.start_timestamp).getTime() / 1000) : Math.floor(Date.now() / 1000) - 24 * 60 * 60
    const endTimestamp = props.filters.end_timestamp ? Math.floor(new Date(props.filters.end_timestamp).getTime() / 1000) : Math.floor(Date.now() / 1000)
    
    timeRangeMinutes.value = (endTimestamp - startTimestamp) / 60
    
    const res = await getUserQuotaDates(
      {
        start_timestamp: startTimestamp,
        end_timestamp: endTimestamp,
        username: props.filters.username
      },
      isAdmin(authStore.user?.role)
    )

    if (isApiSuccess(res) && res.data) {
      quotaData.value = Array.isArray(res.data) ? res.data : []
    } else {
      quotaData.value = generateMockData()
    }
  } catch (error) {
    console.error('Failed to fetch quota data:', error)
    quotaData.value = generateMockData()
  } finally {
    loading.value = false
    if (props.onDataUpdate) {
      props.onDataUpdate(quotaData.value, loading.value)
    }
  }
}

const generateMockData = (): QuotaDataItem[] => {
  const models = ['gpt-4', 'gpt-3.5-turbo', 'claude-3', 'gemini-pro', 'llama-2']
  const now = Math.floor(Date.now() / 1000)
  const data: QuotaDataItem[] = []
  
  for (let i = 0; i < 100; i++) {
    const model = models[Math.floor(Math.random() * models.length)]
    const timestamp = now - (i * 3600)
    data.push({
      created_at: timestamp,
      model_name: model,
      quota: Math.floor(Math.random() * 1000) + 100,
      count: Math.floor(Math.random() * 50) + 5,
      token_used: Math.floor(Math.random() * 50000) + 1000
    })
  }
  return data
}

watch(() => props.filters, () => {
  fetchData()
}, { deep: true })

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.log-stat-cards {
  margin-bottom: 16px;
}

.stats-container {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  overflow: hidden;
}

.stats-container :deep(.el-card__body) {
  padding: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  border-right: 1px solid var(--el-border-color-lighter);
}

.stats-grid.grid-cols-2 {
  grid-template-columns: repeat(3, 1fr);
}

@media (min-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(5, 1fr);
  }
  
  .stats-grid.grid-cols-2 {
    grid-template-columns: repeat(5, 1fr);
  }
}

.stat-item {
  padding: 12px 14px;
  border-left: 1px solid var(--el-border-color-lighter);
}

.stat-item.col-span-2 {
  grid-column: span 2;
}

@media (min-width: 1024px) {
  .stat-item.col-span-2 {
    grid-column: span 1;
  }
}

.stat-label-row {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
}

.stat-icon {
  color: var(--el-text-color-placeholder);
}

.stat-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--el-text-color-placeholder);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-value {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', monospace;
  font-size: 24px;
  font-weight: 800;
  color: var(--el-text-color-primary);
  letter-spacing: -0.5px;
  margin-bottom: 4px;
}

.stat-description {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  display: none;
}

@media (min-width: 768px) {
  .stat-description {
    display: block;
  }
}

.loading-skeleton {
  margin-top: 6px;
}

.skeleton-value {
  height: 28px;
  width: 80px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
  margin-bottom: 6px;
}

.skeleton-desc {
  height: 14px;
  width: 100px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 2px;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
    border-right: none;
    border-bottom: 1px solid var(--el-border-color-lighter);
  }

  .stat-item {
    border-left: none;
    border-top: 1px solid var(--el-border-color-lighter);
  }

  .stat-item:first-child {
    border-top: none;
  }
  
  .stat-item.col-span-2 {
    grid-column: span 1;
  }
}
</style>
