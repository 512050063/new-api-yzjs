<template>
  <div>
    <div v-if="loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
      <PlazaSkeletonCard v-for="i in 12" :key="'sk' + i" />
    </div>

    <template v-else>
      <div v-if="records.length === 0" class="py-20">
        <el-empty :description="'暂未找到匹配的模型'">
          <template #image>
            <svg class="mx-auto h-40 w-40" viewBox="0 0 200 200" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
              <defs>
                <linearGradient id="gA" x1="0" x2="1" y1="0" y2="1">
                  <stop offset="0" stop-color="#c7d2fe" stop-opacity="0.6" />
                  <stop offset="1" stop-color="#a5b4fc" stop-opacity="0.2" />
                </linearGradient>
                <linearGradient id="gB" x1="0" x2="1" y1="0" y2="1">
                  <stop offset="0" stop-color="#fbbf24" />
                  <stop offset="1" stop-color="#f59e0b" />
                </linearGradient>
              </defs>
              <circle cx="100" cy="110" r="70" fill="url(#gA)" />
              <rect x="40" y="60" width="120" height="80" rx="10" fill="#fff" stroke="#e5e7eb" stroke-width="2" />
              <rect x="52" y="74" width="40" height="8" rx="4" fill="#e5e7eb" />
              <rect x="52" y="90" width="96" height="6" rx="3" fill="#f3f4f6" />
              <rect x="52" y="102" width="80" height="6" rx="3" fill="#f3f4f6" />
              <rect x="52" y="114" width="60" height="6" rx="3" fill="#f3f4f6" />
              <circle cx="150" cy="56" r="14" fill="url(#gB)" />
              <path d="M145 56 L149 60 L156 52" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </template>
          <div class="mt-2 text-xs text-gray-400 dark:text-gray-500 mb-4">
            {{ '尝试修改搜索关键词或清除筛选条件' }}
          </div>
          <el-button type="primary" :icon="RefreshLeft" @click="$emit('clear-filters')">
            {{ '清空筛选' }}
          </el-button>
        </el-empty>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        <PlazaModelCard
          v-for="m in records"
          :key="m.id"
          :model="m"
          @click="(x) => $emit('card-click', x)"
          @more-click="(e) => $emit('card-click', m)"
        />
      </div>
    </template>

    <div class="mt-8 flex justify-center items-center min-h-[48px]">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="currentSize"
        :page-sizes="[12, 24, 48, 96]"
        :total="total"
        layout="sizes, prev, pager, next, jumper, total"
        background
        small
        hide-on-single-page
        @size-change="(s) => $emit('page-change', { pageNum: 1, pageSize: s })"
        @current-change="(p) => $emit('page-change', { pageNum: p, pageSize: currentSize })"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { RefreshLeft } from '@element-plus/icons-vue';
import PlazaModelCard from './PlazaModelCard.vue';
import PlazaSkeletonCard from './PlazaSkeletonCard.vue';
import type { PlazaCardModel } from '../types';
const props = withDefaults(defineProps<{
  records: PlazaCardModel[];
  loading: boolean;
  total: number;
  pageNum: number;
  pageSize: number;
}>(), { loading: false });

defineEmits<{
  (e: 'card-click', m: PlazaCardModel): void;
  (e: 'page-change', p: { pageNum: number; pageSize: number }): void;
  (e: 'clear-filters'): void;
}>();

const currentPage = computed({ get: () => props.pageNum, set: () => {} });
const currentSize = computed({ get: () => props.pageSize, set: () => {} });
</script>
