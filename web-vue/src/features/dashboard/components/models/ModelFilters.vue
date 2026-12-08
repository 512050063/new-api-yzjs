<template>
  <div class="model-filters">
    <el-form :inline="true" class="filter-form">
      <el-form-item :label="'模型'">
        <el-select
          v-model="localFilters.modelName"
          :placeholder="'全部模型'"
          clearable
          filterable
          style="width: 200px"
          @change="refreshFilters"
        >
          <el-option :label="'全部模型'" value="" />
          <el-option
            v-for="name in modelNames"
            :key="name"
            :label="name"
            :value="name"
          />
        </el-select>
      </el-form-item>
      <el-form-item :label="'时间范围'">
        <el-date-picker
          v-model="selectedDateRange"
          type="daterange"
          :range-separator="'至'"
          :start-placeholder="'开始日期'"
          :end-placeholder="'结束日期'"
          :shortcuts="dateShortcuts"
          @change="onDateChange"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Refresh" :loading="loading" @click="refreshFilters">
          {{ '刷新' }}
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

interface FilterState {
  modelName: string
}

const props = defineProps<{
  modelNames: string[]
  loading: boolean
  dateRange: [Date, Date]
}>()

const emit = defineEmits<{
  filterChange: [filters: { startTime: Date; endTime: Date; modelName: string }]
  'update:dateRange': [value: [Date, Date]]
}>()
const dateShortcuts = computed(() => [
  { text: '近 7 天', value: () => [new Date(Date.now() - 7 * 86400000), new Date()] },
  { text: '近 30 天', value: () => [new Date(Date.now() - 30 * 86400000), new Date()] }
])

const localFilters = ref<FilterState>({
  modelName: ''
})

const selectedDateRange = computed<[Date, Date]>({
  get: () => props.dateRange,
  set: (value) => emit('update:dateRange', value)
})

function emitFilterChange(range: [Date, Date] = selectedDateRange.value) {
  const [start, end] = range
  emit('filterChange', {
    startTime: start instanceof Date ? start : new Date(start),
    endTime: end instanceof Date ? end : new Date(end),
    modelName: localFilters.value.modelName
  })
}

function refreshFilters() {
  emitFilterChange()
}

function onDateChange(value: [Date, Date] | null) {
  const nextRange = value ?? selectedDateRange.value
  emit('update:dateRange', nextRange)
  emitFilterChange(nextRange)
}
</script>

<style scoped>
.model-filters {
  margin-bottom: 16px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 16px;
}
</style>
