<template>
  <div class="chart-preferences">
    <el-select
      v-model="consumptionChartType"
      placeholder="消费图表"
      @change="updateConsumptionType"
      class="select-input"
    >
      <el-option
        v-for="option in consumptionOptions"
        :key="option.value"
        :label="option.label"
        :value="option.value"
      />
    </el-select>
    <el-select
      v-model="modelAnalyticsTab"
      placeholder="模型分析"
      @change="updateAnalyticsTab"
      class="select-input"
    >
      <el-option
        v-for="option in analyticsOptions"
        :key="option.value"
        :label="option.label"
        :value="option.value"
      />
    </el-select>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import {
  CONSUMPTION_DISTRIBUTION_CHART_OPTIONS,
  MODEL_ANALYTICS_CHART_OPTIONS
} from '../../constants'
import type {
  ConsumptionDistributionChartType,
  DashboardChartPreferences,
  ModelAnalyticsChartTab
} from '../../types'
import { saveChartPreferences } from '../../utils'

interface Props {
  preferences: DashboardChartPreferences
  onPreferencesChange?: (preferences: DashboardChartPreferences) => void
}

const props = defineProps<Props>()

const emit = defineEmits<{
  preferencesChange: [preferences: DashboardChartPreferences]
  'update:preferences': [preferences: DashboardChartPreferences]
}>()

const consumptionChartType = ref<ConsumptionDistributionChartType>(props.preferences.consumptionDistributionChart)
const modelAnalyticsTab = ref<ModelAnalyticsChartTab>(props.preferences.modelAnalyticsChart)

const consumptionOptions = CONSUMPTION_DISTRIBUTION_CHART_OPTIONS
const analyticsOptions = MODEL_ANALYTICS_CHART_OPTIONS

const updateConsumptionType = (value: ConsumptionDistributionChartType) => {
  const newPreferences = {
    ...props.preferences,
    consumptionDistributionChart: value
  }
  saveChartPreferences(newPreferences)
  if (props.onPreferencesChange) {
    props.onPreferencesChange(newPreferences)
  }
  emit('preferencesChange', newPreferences)
  emit('update:preferences', newPreferences)
}

const updateAnalyticsTab = (value: ModelAnalyticsChartTab) => {
  const newPreferences = {
    ...props.preferences,
    modelAnalyticsChart: value
  }
  saveChartPreferences(newPreferences)
  if (props.onPreferencesChange) {
    props.onPreferencesChange(newPreferences)
  }
  emit('preferencesChange', newPreferences)
  emit('update:preferences', newPreferences)
}

watch(() => props.preferences, (newPrefs) => {
  consumptionChartType.value = newPrefs.consumptionDistributionChart
  modelAnalyticsTab.value = newPrefs.modelAnalyticsChart
}, { deep: true })
</script>

<style scoped>
.chart-preferences {
  display: flex;
  gap: 12px;
  align-items: center;
}

.select-input {
  min-width: 160px;
}
</style>
