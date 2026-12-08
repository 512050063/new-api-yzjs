<template>
  <div class="model-mapping-editor">
    <div class="mapping-columns" aria-hidden="true">
      <span>{{ '上游模型名' }}</span>
      <span>{{ '对外模型名' }}</span>
      <span />
    </div>

    <div v-if="modelValue.length === 0" class="mapping-empty">
      {{ '选择上游模型后，将在此处配置对外模型名。' }}
    </div>

    <div v-for="(row, index) in modelValue" :key="index" class="mapping-row">
      <el-select
        :model-value="row.upstreamModel"
        filterable
        allow-create
        default-first-option
        :placeholder="'请先获取并选择上游模型'"
        @update:model-value="(value) => updateRow(index, { upstreamModel: value })"
      >
        <el-option
          v-for="model in availableUpstreamModels"
          :key="model"
          :label="model"
          :value="model"
        />
      </el-select>

      <el-input
        :model-value="row.publicModel"
        :placeholder="'输入客户端调用的模型名'"
        @update:model-value="(value) => updateRow(index, { publicModel: value })"
      />

      <el-tooltip :content="'删除'" placement="top">
        <el-button
          circle
          type="danger"
          plain
          :icon="Delete"
          :aria-label="'删除'"
          @click="removeRow(index)"
        />
      </el-tooltip>
    </div>

    <el-button class="add-mapping-button" size="small" :icon="Plus" @click="addRow">
      {{ '添加映射' }}
    </el-button>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Delete, Plus } from '@element-plus/icons-vue'
import { uniqueModelNames, type ChannelModelMappingRow } from '../model-mapping'

interface Props {
  modelValue: ChannelModelMappingRow[]
  upstreamModels: string[]
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:modelValue': [value: ChannelModelMappingRow[]]
}>()
const availableUpstreamModels = computed(() =>
  uniqueModelNames([
    ...props.upstreamModels,
    ...props.modelValue.map((row) => row.upstreamModel)
  ])
)

function updateRow(index: number, patch: Partial<ChannelModelMappingRow>) {
  emit('update:modelValue', props.modelValue.map((row, rowIndex) => (
    rowIndex === index ? { ...row, ...patch } : { ...row }
  )))
}

function removeRow(index: number) {
  emit('update:modelValue', props.modelValue.filter((_, rowIndex) => rowIndex !== index))
}

function addRow() {
  const firstAvailableModel = availableUpstreamModels.value[0] ?? ''
  emit('update:modelValue', [
    ...props.modelValue.map((row) => ({ ...row })),
    {
      upstreamModel: firstAvailableModel,
      publicModel: firstAvailableModel
    }
  ])
}
</script>

<style scoped>
.model-mapping-editor {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.mapping-columns,
.mapping-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) 32px;
  gap: 8px;
  align-items: center;
}

.mapping-columns {
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 20px;
}

.mapping-empty {
  padding: 8px 0;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.add-mapping-button {
  align-self: flex-start;
}

@media (max-width: 768px) {
  .mapping-columns {
    display: none;
  }

  .mapping-row {
    grid-template-columns: 1fr 32px;
  }

  .mapping-row :deep(.el-select) {
    grid-column: 1;
  }

  .mapping-row :deep(.el-input) {
    grid-column: 1;
  }

  .mapping-row :deep(.el-button) {
    grid-column: 2;
    grid-row: 1 / span 2;
  }
}
</style>
