<template>
  <div class="tier-config-table">
    <el-table :data="localTiers" border style="width: 100%" :empty-text="'暂无数据'">
      <el-table-column :label="'序号'" width="80" align="center">
        <template #default="{ $index }">
          {{ $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column :label="'区间下限(Token)'" min-width="150">
        <template #default="{ row }">
          <el-input-number
            v-model="row.minTokens"
            :min="0"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'区间上限(Token)'" min-width="180">
        <template #default="{ row, $index }">
          <div style="display: flex; align-items: center; gap: 8px;">
            <el-input-number
              v-if="!($index === localTiers.length - 1 && row.maxTokens === -1)"
              v-model="row.maxTokens"
              :min="-1"
              :disabled="disabled"
              controls-position="right"
              style="flex: 1"
              @change="handleChange"
            />
            <span v-else style="font-size: 18px; color: #606266;">∞</span>
            <el-checkbox
              v-if="!disabled && $index === localTiers.length - 1"
              v-model="row.maxTokens"
              :true-label="-1"
              :false-label="0"
              @change="handleUnlimitedChange(row, $event)"
            >
              {{ '无上限' }}
            </el-checkbox>
          </div>
        </template>
      </el-table-column>
      <el-table-column :label="'单价(元/MToken)'" min-width="180">
        <template #default="{ row }">
          <el-input-number
            v-model="row.unitPrice"
            :min="0"
            :precision="6"
            :step="0.001"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <template v-if="props.tierType === 'text_input'">
        <el-table-column :label="'缓存写入价(元/MToken)'" min-width="180">
          <template #default="{ row }">
            <el-input-number
              v-model="row.cacheWritePrice"
              :min="0"
              :precision="6"
              :step="0.001"
              :disabled="disabled"
              controls-position="right"
              style="width: 100%"
              @change="handleChange"
            />
          </template>
        </el-table-column>
        <el-table-column :label="'缓存读取价(元/MToken)'" min-width="180">
          <template #default="{ row }">
            <el-input-number
              v-model="row.cacheReadPrice"
              :min="0"
              :precision="6"
              :step="0.001"
              :disabled="disabled"
              controls-position="right"
              style="width: 100%"
              @change="handleChange"
            />
          </template>
        </el-table-column>
      </template>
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
            :disabled="disabled || $index === localTiers.length - 1"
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
    <div v-if="showAddButton" style="margin-top: 12px;">
      <el-button type="primary" plain :disabled="disabled" @click="addRow">
        + {{ '添加阶梯' }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import type { TieredPricingTierDto } from '../types';
const props = defineProps<{
  modelValue: TieredPricingTierDto[];
  tierType: string;
  disabled?: boolean;
  showAddButton?: boolean;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: TieredPricingTierDto[]];
}>();

const localTiers = ref<TieredPricingTierDto[]>([]);

watch(
  () => props.modelValue,
  (val) => {
    localTiers.value = val ? [...val] : [];
  },
  { immediate: true, deep: true }
);

const updateSortOrder = () => {
  localTiers.value.forEach((item, index) => {
    item.sortOrder = index;
    item.tierType = props.tierType;
  });
};

const emitUpdate = () => {
  updateSortOrder();
  emit('update:modelValue', [...localTiers.value]);
};

const handleChange = () => {
  emitUpdate();
};

const handleUnlimitedChange = (row: TieredPricingTierDto, val: number) => {
  if (val === -1) {
    row.maxTokens = -1;
  } else {
    row.maxTokens = 0;
  }
  emitUpdate();
};

const addRow = () => {
  const newRow: TieredPricingTierDto = {
    tierType: props.tierType,
    minTokens: 0,
    maxTokens: 0,
    unitPrice: 0,
    cacheWritePrice: undefined,
    cacheReadPrice: undefined,
    sortOrder: localTiers.value.length,
  };
  if (localTiers.value.length > 0) {
    const lastRow = localTiers.value[localTiers.value.length - 1];
    if (lastRow.maxTokens && lastRow.maxTokens !== -1) {
      newRow.minTokens = lastRow.maxTokens;
    }
  }
  localTiers.value.push(newRow);
  emitUpdate();
};

const removeRow = (index: number) => {
  localTiers.value.splice(index, 1);
  emitUpdate();
};

const moveUp = (index: number) => {
  if (index === 0) return;
  const temp = localTiers.value[index];
  localTiers.value[index] = localTiers.value[index - 1];
  localTiers.value[index - 1] = temp;
  emitUpdate();
};

const moveDown = (index: number) => {
  if (index === localTiers.value.length - 1) return;
  const temp = localTiers.value[index];
  localTiers.value[index] = localTiers.value[index + 1];
  localTiers.value[index + 1] = temp;
  emitUpdate();
};
</script>

<style scoped>
.tier-config-table {
  width: 100%;
}
</style>
