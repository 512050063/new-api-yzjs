<template>
  <div class="min-h-screen bg-gray-50 dark:bg-gray-900">
    <PublicHeader />

    <section class="px-4 py-8 sm:px-6 lg:px-10 bg-white dark:bg-gray-800 border-b border-gray-100 dark:border-gray-700">
      <h1 class="text-3xl sm:text-4xl font-bold text-gray-900 dark:text-white">{{ '模型广场' }}</h1>
      <p class="mt-2 text-gray-500 dark:text-gray-400 text-sm sm:text-base">{{ '精选文本/视觉/语音大模型，透明计费，一键复制调用ID' }}</p>
      <div class="mt-6 flex flex-wrap gap-3 text-sm text-gray-500 dark:text-gray-400">
        <el-tag type="primary" effect="plain" round>{{ totalCount }}{{ '个模型' }}</el-tag>
        <el-tag effect="plain" round>{{ backendStats.textCount }} {{ '文本' }}</el-tag>
        <el-tag effect="plain" round>{{ backendStats.visionCount }} {{ '视觉' }}</el-tag>
        <el-tag effect="plain" round>{{ backendStats.voiceCount }} {{ '语音' }}</el-tag>
        <el-tag effect="plain" round>{{ backendStats.embeddingCount }} {{ '嵌入' }}</el-tag>
      </div>
    </section>

    <main class="px-4 py-6 sm:px-6 lg:px-10 max-w-[1440px] mx-auto">
      <PlazaToolbar
        class="mb-4"
        :filters="filters"
        @update:filters="(f) => (filters = f)"
        @clear-all="handleClearFilters"
      />
      <div class="mb-4 flex justify-end">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button value="grid">卡片视图</el-radio-button>
          <el-radio-button value="table">表格视图</el-radio-button>
        </el-radio-group>
      </div>

      <PlazaCardGrid
        v-if="viewMode === 'grid'"
        :records="listData"
        :loading="loading"
        :total="total"
        :page-num="pageNum"
        :page-size="pageSize"
        @card-click="onCardClick"
        @page-change="onPageChange"
        @clear-filters="handleClearFilters"
      />

      <PlazaModelTable
        v-else
        :records="listData"
        :loading="loading"
        :total="total"
        :page-num="pageNum"
        :page-size="pageSize"
        @card-click="onCardClick"
        @page-change="onPageChange"
        @clear-filters="handleClearFilters"
      />

      <PlazaModelDetailDrawer
        v-model="drawerVisible"
        :current="selected"
      />
    </main>
  </div>
</template>

<script setup lang="ts">
import PublicHeader from '@/components/layout/PublicHeader.vue';
import { onMounted, ref, computed, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { getPlazaList } from './api';
import type { PlazaCardModel } from './types';
import type { Filters } from './types-ext';
import { DEFAULT_FILTERS, applyFrontendFilters } from './types-ext';
import PlazaCardGrid from './components/PlazaCardGrid.vue';
import PlazaModelTable from './components/PlazaModelTable.vue';
import PlazaToolbar from './components/PlazaToolbar.vue';
import PlazaModelDetailDrawer from './components/PlazaModelDetailDrawer.vue';
const loading = ref(false);
const pageNum = ref(1);
const pageSize = ref(24);
const total = ref(0);
const listData = ref<PlazaCardModel[]>([]);
const backendRecords = ref<PlazaCardModel[]>([]);
const selected = ref<PlazaCardModel | null>(null);
const drawerVisible = ref(false);
const filters = ref<Filters>({ ...DEFAULT_FILTERS });
const viewMode = ref<'grid' | 'table'>('table');

const totalCount = computed(() => total.value);
const backendStats = computed(() => ({
  textCount: backendRecords.value.filter(d => (d.modelCategory ?? '').toLowerCase() === 'text').length,
  visionCount: backendRecords.value.filter(d => (d.modelCategory ?? '').toLowerCase() === 'vision').length,
  voiceCount: backendRecords.value.filter(d => (d.modelCategory ?? '').toLowerCase() === 'voice').length,
  embeddingCount: backendRecords.value.filter(d => (d.modelCategory ?? '').toLowerCase() === 'embedding').length,
}));

const fetchList = async () => {
  loading.value = true;
  try {
    const res = await getPlazaList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sortField: 'updatedAt',
      sortOrder: 'desc',
      keyword: filters.value.keyword || undefined,
      modelCategory: filters.value.modelCategory || undefined,
      pricingMode: filters.value.pricingMode || undefined,
    });
    if (res?.data?.current != null && res.data.pages != null && res.data.current > res.data.pages && res.data.pages > 0) {
      pageNum.value = 1;
      loading.value = false;
      await fetchList();
      return;
    }
    const records = res?.data?.records ?? [];
    backendRecords.value = records;
    listData.value = applyFrontendFilters(backendRecords.value, filters.value);
    total.value = res?.data?.total ?? records.length;
  } catch (e: unknown) {
    ElMessage.error('获取列表失败');
    console.error(e);
  } finally {
    loading.value = false;
  }
};

watch(filters, (n, o) => {
  if (n.keyword !== o?.keyword || n.modelCategory !== o?.modelCategory || n.pricingMode !== o?.pricingMode) {
    pageNum.value = 1;
    fetchList();
  } else if (n.sortBy !== o?.sortBy) {
    listData.value = applyFrontendFilters(backendRecords.value, filters.value);
  }
}, { deep: true });

const onCardClick = (m: PlazaCardModel) => {
  selected.value = m;
  drawerVisible.value = true;
};
const onPageChange = ({ pageNum: p, pageSize: s }: { pageNum: number; pageSize: number }) => {
  pageNum.value = p; pageSize.value = s; fetchList();
  window.scrollTo({ top: 0, behavior: 'smooth' });
};
const handleClearFilters = () => {
  filters.value = { ...DEFAULT_FILTERS };
  pageNum.value = 1;
  fetchList();
  ElMessage.info('已重置');
};

onMounted(fetchList);
</script>
