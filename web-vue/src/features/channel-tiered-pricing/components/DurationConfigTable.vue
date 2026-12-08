<template>
  <div class="duration-config-table">
    <el-table :data="localDurations" border style="width: 100%" :empty-text="'暂无数据'">
      <el-table-column :label="'序号'" width="80" align="center">
        <template #default="{ $index }">
          {{ $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column :label="'最小时长(秒)'" min-width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.minSeconds"
            :min="0"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'最大时长(秒)'" min-width="180">
        <template #default="{ row, $index }">
          <div style="display: flex; align-items: center; gap: 8px;">
            <el-input-number
              v-if="!($index === localDurations.length - 1 && row.maxSeconds === -1)"
              v-model="row.maxSeconds"
              :min="-1"
              :disabled="disabled"
              controls-position="right"
              style="flex: 1"
              @change="handleChange"
            />
            <span v-else style="font-size: 18px; color: #606266;">∞</span>
            <el-checkbox
              v-if="!disabled && $index === localDurations.length - 1"
              v-model="row.maxSeconds"
              :true-label="-1"
              :false-label="0"
              @change="handleUnlimitedChange(row, $event)"
            >
              {{ '无上限' }}
            </el-checkbox>
          </div>
        </template>
      </el-table-column>
      <el-table-column :label="'溢价系数'" min-width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.priceMultiplier"
            :min="0"
            :precision="2"
            :step="0.1"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'操作'" width="150" align="center">
        <template #default="{ $index }">
          <el-button
            type="primary"
            link
            :disabled="disabled || $index === 0"
            @click="moveUp($index)"
          >
            {{ '上移' }}
          </el-button>
          <el-button
            type="primary"
            link
            :disabled="disabled || $index === localDurations.length - 1"
            @click="moveDown($index)"
          >
            {{ '下移' }}
          </el-button>
          <el-button
            type="danger"
            link
            :disabled="disabled"
            @click="removeRow($index)"
          >
            {{ '删除' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top: 12px;">
      <el-button type="primary" plain :disabled="disabled" @click="addRow">
        + {{ '添加时长档位' }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import type { TieredPricingDurationDto } from '../types';
const props = defineProps<{
  modelValue: TieredPricingDurationDto[];
  durationType: string;
  disabled?: boolean;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: TieredPricingDurationDto[]];
}>();

const localDurations = ref<TieredPricingDurationDto[]>([]);

watch(
  () => props.modelValue,
  (val) => {
    localDurations.value = val ? [...val] : [];
  },
  { immediate: true, deep: true }
);

const updateSortOrder = () => {
  localDurations.value.forEach((item, index) => {
    item.sortOrder = index;
    item.durationType = props.durationType;
  });
};

const emitUpdate = () => {
  updateSortOrder();
  emit('update:modelValue', [...localDurations.value]);
};

const handleChange = () => {
  emitUpdate();
};

const handleUnlimitedChange = (row: TieredPricingDurationDto, val: number) => {
  if (val === -1) {
    row.maxSeconds = -1;
  } else {
    row.maxSeconds = 0;
  }
  emitUpdate();
};

const addRow = () => {
  const newRow: TieredPricingDurationDto = {
    durationType: props.durationType,
    minSeconds: 0,
    maxSeconds: 0,
    priceMultiplier: 1,
    sortOrder: localDurations.value.length,
  };
  if (localDurations.value.length > 0) {
    const lastRow = localDurations.value[localDurations.value.length - 1];
    if (lastRow.maxSeconds && lastRow.maxSeconds !== -1) {
      newRow.minSeconds = lastRow.maxSeconds;
    }
  }
  localDurations.value.push(newRow);
  emitUpdate();
};

const removeRow = (index: number) => {
  localDurations.value.splice(index, 1);
  emitUpdate();
};

const moveUp = (index: number) => {
  if (index === 0) return;
  const temp = localDurations.value[index];
  localDurations.value[index] = localDurations.value[index - 1];
  localDurations.value[index - 1] = temp;
  emitUpdate();
};

const moveDown = (index: number) => {
  if (index === localDurations.value.length - 1) return;
  const temp = localDurations.value[index];
  localDurations.value[index] = localDurations.value[index + 1];
  localDurations.value[index + 1] = temp;
  emitUpdate();
};
</script>

<style scoped>
.duration-config-table {
  width: 100%;
}
</style>
