<template>
  <div class="resolution-config-table">
    <div style="margin-bottom: 12px;">
      <span style="margin-right: 12px; color: #606266;">{{ '快速添加' }}：</span>
      <el-button
        v-for="preset in presets"
        :key="preset.name"
        size="small"
        :disabled="disabled"
        @click="addPreset(preset)"
      >
        {{ preset.name }}
      </el-button>
    </div>
    <el-table :data="localResolutions" border style="width: 100%" :empty-text="'暂无数据'">
      <el-table-column :label="'序号'" width="80" align="center">
        <template #default="{ $index }">
          {{ $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column :label="'档位名称'" min-width="150">
        <template #default="{ row }">
          <el-input
            v-model="row.tierName"
            :disabled="disabled"
            :placeholder="'档位名称'"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'宽度(px)'" width="140">
        <template #default="{ row }">
          <el-input-number
            v-model="row.width"
            :min="1"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'高度(px)'" width="140">
        <template #default="{ row }">
          <el-input-number
            v-model="row.height"
            :min="1"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'溢价系数'" width="140">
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
      <el-table-column
        v-if="resolutionType === 'image_output'"
        :label="'单张价格（元/张）'"
        width="160"
      >
        <template #default="{ row }">
          <el-input-number
            v-model="row.pricePerImage"
            :precision="4"
            :step="0.01"
            :min="0"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            @change="handleChange"
          />
        </template>
      </el-table-column>
      <el-table-column :label="'固定单价'" width="160">
        <template #default="{ row }">
          <el-input-number
            v-model="row.fixedPrice"
            :min="0"
            :precision="4"
            :step="0.01"
            :disabled="disabled"
            controls-position="right"
            style="width: 100%"
            :placeholder="'可选'"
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
            :disabled="disabled || $index === localResolutions.length - 1"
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
        + {{ '添加分辨率' }}
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import type { TieredPricingResolutionDto } from '../types';
const props = defineProps<{
  modelValue: TieredPricingResolutionDto[];
  resolutionType: string;
  disabled?: boolean;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: TieredPricingResolutionDto[]];
}>();

const localResolutions = ref<TieredPricingResolutionDto[]>([]);

const presets = [
  { name: '512*512', width: 512, height: 512, tierName: '512x512' },
  { name: '768*768', width: 768, height: 768, tierName: '768x768' },
  { name: '1024*1024', width: 1024, height: 1024, tierName: '1024x1024' },
  { name: '2K(2560*1440)', width: 2560, height: 1440, tierName: '2K' },
  { name: '4K(3840*2160)', width: 3840, height: 2160, tierName: '4K' },
];

watch(
  () => props.modelValue,
  (val) => {
    localResolutions.value = val ? [...val] : [];
  },
  { immediate: true, deep: true }
);

const updateSortOrder = () => {
  localResolutions.value.forEach((item, index) => {
    item.sortOrder = index;
    item.resolutionType = props.resolutionType;
  });
};

const emitUpdate = () => {
  updateSortOrder();
  emit('update:modelValue', [...localResolutions.value]);
};

const handleChange = () => {
  emitUpdate();
};

const addRow = () => {
  const newRow: TieredPricingResolutionDto = {
    resolutionType: props.resolutionType,
    tierName: '',
    width: 512,
    height: 512,
    priceMultiplier: 1,
    pricePerImage: undefined,
    fixedPrice: undefined,
    sortOrder: localResolutions.value.length,
  };
  localResolutions.value.push(newRow);
  emitUpdate();
};

const addPreset = (preset: { name: string; width: number; height: number; tierName: string }) => {
  const newRow: TieredPricingResolutionDto = {
    resolutionType: props.resolutionType,
    tierName: preset.tierName,
    width: preset.width,
    height: preset.height,
    priceMultiplier: 1,
    pricePerImage: undefined,
    fixedPrice: undefined,
    sortOrder: localResolutions.value.length,
  };
  localResolutions.value.push(newRow);
  emitUpdate();
};

const removeRow = (index: number) => {
  localResolutions.value.splice(index, 1);
  emitUpdate();
};

const moveUp = (index: number) => {
  if (index === 0) return;
  const temp = localResolutions.value[index];
  localResolutions.value[index] = localResolutions.value[index - 1];
  localResolutions.value[index - 1] = temp;
  emitUpdate();
};

const moveDown = (index: number) => {
  if (index === localResolutions.value.length - 1) return;
  const temp = localResolutions.value[index];
  localResolutions.value[index] = localResolutions.value[index + 1];
  localResolutions.value[index + 1] = temp;
  emitUpdate();
};
</script>

<style scoped>
.resolution-config-table {
  width: 100%;
}
</style>
