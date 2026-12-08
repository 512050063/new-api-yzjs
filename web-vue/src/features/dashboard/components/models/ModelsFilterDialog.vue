<template>
  <div class="filter-dialog">
    <el-button @click="showDialog = true" :icon="Filter">
      筛选
    </el-button>

    <el-dialog
      v-model="showDialog"
      title="数据筛选"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="localFilters" label-position="top">
        <el-form-item label="时间范围">
          <el-radio-group v-model="timeRangePreset" @change="applyTimeRangePreset">
            <el-radio-button v-for="preset in timeRangePresets" :key="preset.days" :value="preset.days">
              {{ preset.label }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间">
              <el-date-picker
                v-model="localFilters.start_timestamp"
                type="datetime"
                placeholder="开始时间"
                value-format="YYYY-MM-DDTHH:mm:ssZ"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间">
              <el-date-picker
                v-model="localFilters.end_timestamp"
                type="datetime"
                placeholder="结束时间"
                value-format="YYYY-MM-DDTHH:mm:ssZ"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="时间粒度">
          <el-radio-group v-model="localFilters.time_granularity">
            <el-radio-button v-for="option in timeGranularityOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="用户名（仅管理员）" v-if="isUserAdmin">
          <el-input
            v-model="localFilters.username"
            placeholder="按用户名筛选"
            clearable
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="handleReset">重置</el-button>
        <el-button type="primary" @click="handleApply">应用</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { Filter } from '@element-plus/icons-vue'
import {
  TIME_RANGE_PRESETS,
  TIME_GRANULARITY_OPTIONS,
  DEFAULT_DASHBOARD_CHART_PREFERENCES,
  ROLE
} from '../../constants'
import type { DashboardFilters, DashboardChartPreferences } from '../../types'
import { buildDefaultDashboardFilters } from '../../utils'
import { useAuthStore } from '@/stores/auth'

interface Props {
  preferences: DashboardChartPreferences
  onFilterChange?: (filters: DashboardFilters) => void
  onReset?: () => void
}

const props = defineProps<Props>()

const emit = defineEmits<{
  filterChange: [filters: DashboardFilters]
  reset: []
  'update:preferences': [preferences: DashboardChartPreferences]
}>()

const authStore = useAuthStore()
const showDialog = ref(false)
const timeRangePreset = ref(1)

const isUserAdmin = computed(() => {
  return authStore.user?.role !== undefined && authStore.user.role >= ROLE.ADMIN
})

const localFilters = ref<DashboardFilters>(buildDefaultDashboardFilters(props.preferences))

const timeRangePresets = TIME_RANGE_PRESETS
const timeGranularityOptions = TIME_GRANULARITY_OPTIONS

const applyTimeRangePreset = (days: number) => {
  const now = new Date()
  const start = new Date(now.getTime() - days * 24 * 60 * 60 * 1000)
  localFilters.value.start_timestamp = start
  localFilters.value.end_timestamp = now
}

const handleApply = () => {
  if (props.onFilterChange) {
    props.onFilterChange({ ...localFilters.value })
  }
  emit('filterChange', { ...localFilters.value })
  showDialog.value = false
}

const handleReset = () => {
  localFilters.value = buildDefaultDashboardFilters(props.preferences)
  timeRangePreset.value = DEFAULT_DASHBOARD_CHART_PREFERENCES.defaultTimeRangeDays
  if (props.onReset) {
    props.onReset()
  }
  emit('reset')
}

watch(() => props.preferences, (newPrefs) => {
  localFilters.value = buildDefaultDashboardFilters(newPrefs)
  timeRangePreset.value = newPrefs.defaultTimeRangeDays
}, { deep: true })

watch(showDialog, (val) => {
  if (val) {
    localFilters.value = { ...props.preferences, ...localFilters.value }
  }
})
</script>

<style scoped>
.filter-dialog {
  display: inline-block;
}
</style>
