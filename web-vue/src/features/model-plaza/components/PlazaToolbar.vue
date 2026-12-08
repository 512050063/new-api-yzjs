<template>
  <div class="rounded-lg bg-white dark:bg-gray-800 border border-gray-100 dark:border-gray-700 p-4 shadow-sm">
    <div class="flex flex-wrap items-center gap-3">
      <el-input
        :model-value="filters.keyword ?? ''"
        :placeholder="'搜索模型名称 / ID / 厂商 / 场景'"
        clearable
        size="default"
        class="w-full sm:w-[320px]"
        @update:model-value="onKeywordInput"
        @keyup.enter="submitKeywordNow"
        @clear="submitKeyword('')"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>

      <el-radio-group
        :model-value="filters.modelCategory"
        size="default"
        class="flex flex-wrap"
        @update:model-value="(v) => emitUpdate('modelCategory', v || null)"
      >
        <el-radio-button :value="null">{{ '全部' }}</el-radio-button>
        <el-radio-button value="text">{{ '文本' }}</el-radio-button>
        <el-radio-button value="vision">{{ '视觉' }}</el-radio-button>
        <el-radio-button value="voice">{{ '语音' }}</el-radio-button>
        <el-radio-button value="embedding">{{ '嵌入' }}</el-radio-button>
      </el-radio-group>

      <el-select
        :model-value="filters.pricingMode"
        :placeholder="'定价模式'"
        clearable
        size="default"
        style="min-width: 140px"
        @update:model-value="(v) => emitUpdate('pricingMode', v || null)"
      >
        <el-option :label="'全部'" :value="null" />
        <el-option :label="'单一价'" value="single" />
        <el-option :label="'阶梯价'" value="tiered" />
        <el-option :label="'按次计费'" value="per_call" />
      </el-select>

      <el-select
        :model-value="filters.sortBy"
        size="default"
        style="min-width: 160px"
        @update:model-value="(v) => emitUpdate('sortBy', v as any)"
      >
        <el-option :label="'最新更新'" value="updatedDesc" />
        <el-option :label="'最早更新'" value="updatedAsc" />
        <el-option :label="'名称 A→Z'" value="nameAsc" />
        <el-option :label="'名称 Z→A'" value="nameDesc" />
      </el-select>

      <el-button
        v-if="activeCount > 0"
        size="small"
        type="danger"
        plain
        :icon="Delete"
        @click="$emit('clear-all')"
      >
        {{ '清除全部' }}（{{ activeCount }}）
      </el-button>
    </div>

    <div v-if="activeChips.length > 0" class="mt-3 flex flex-wrap gap-2 items-center">
      <span class="text-xs text-gray-500 dark:text-gray-400">{{ '已选：' }}</span>
      <el-tag
        v-for="chip in activeChips"
        :key="chip.key"
        :closable="!!chip.removable"
        size="small"
        effect="light"
        type="info"
        @close="onChipClose(chip.key)"
      >
        {{ chip.label }}
      </el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { Search, Delete } from '@element-plus/icons-vue';
import type { Filters, ActiveChip } from '../types-ext';
import { buildActiveChips, activeFilterCount } from '../types-ext';
const props = defineProps<{ filters: Filters }>();
const emit = defineEmits<{
  (e: 'update:filters', f: Filters): void;
  (e: 'clear-all'): void;
}>();

const activeCount = computed(() => activeFilterCount(props.filters));
const activeChips = computed<ActiveChip[]>(() => buildActiveChips(props.filters));

const kwTimer = ref<number | null>(null);
const kwInputRaw = ref((props.filters.keyword ?? '') as string);
watch(() => props.filters.keyword, v => { kwInputRaw.value = v ?? ''; });

function emitUpdate<K extends keyof Filters>(key: K, val: Filters[K]) {
  emit('update:filters', { ...props.filters, [key]: val });
}
function submitKeyword(val: string) {
  const v = val.trim() || null;
  emitUpdate('keyword', v);
}
function submitKeywordNow() {
  submitKeyword(kwInputRaw.value);
}
function onKeywordInput(v: string) {
  kwInputRaw.value = v;
  if (kwTimer.value) window.clearTimeout(kwTimer.value);
  kwTimer.value = window.setTimeout(() => submitKeyword(v), 300);
}
function onChipClose(key: string) {
  if (key === 'keyword') return emitUpdate('keyword', null);
  if (key === 'modelCategory') return emitUpdate('modelCategory', null);
  if (key === 'pricingMode') return emitUpdate('pricingMode', null);
  if (key === 'sortBy') return emitUpdate('sortBy', 'updatedDesc');
}
</script>
