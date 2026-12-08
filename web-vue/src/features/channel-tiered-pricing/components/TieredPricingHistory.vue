<template>
  <div class="tiered-pricing-history" v-loading="loading">
    <el-table :data="historyList" border style="width: 100%" :empty-text="'暂无数据'">
      <el-table-column :label="'版本号'" prop="version" width="150" />
      <el-table-column :label="'修改摘要'" prop="changeSummary" min-width="200" />
      <el-table-column :label="'操作时间'" prop="createdAt" width="180" />
      <el-table-column :label="'操作'" width="120" align="center">
        <template #default="{ row }">
          <el-button type="primary" link @click="toggleExpand(row)">
            {{ expandedId === row.id ? '收起' : '查看快照' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="expandedData" class="snapshot-container">
      <div class="snapshot-header">
        <span class="snapshot-title">{{ '版本快照' }}</span>
      </div>
      <SnapshotViewer :snapshot-data="expandedData" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { getChannelPricingHistory, isApiSuccess } from '../api';
import type { TieredPricingHistoryVo } from '../types';
import SnapshotViewer from './SnapshotViewer.vue';
const props = defineProps<{
  pricingId: number | undefined;
}>();

const loading = ref(false);
const historyList = ref<TieredPricingHistoryVo[]>([]);
const expandedId = ref<number | null>(null);
const expandedData = ref<string>('');

const fetchHistory = async (id: number) => {
  loading.value = true;
  try {
    const res = await getChannelPricingHistory(id);
    if (isApiSuccess(res) && res.data) {
      historyList.value = res.data;
    }
  } catch (error) {
    ElMessage.error('加载历史版本失败');
    console.error(error);
  } finally {
    loading.value = false;
  }
};

const toggleExpand = (row: TieredPricingHistoryVo) => {
  if (expandedId.value === row.id) {
    expandedId.value = null;
    expandedData.value = '';
  } else {
    expandedId.value = row.id ?? null;
    expandedData.value = row.snapshotData || '';
  }
};

watch(
  () => props.pricingId,
  (val) => {
    if (val) {
      historyList.value = [];
      expandedId.value = null;
      expandedData.value = '';
      fetchHistory(val);
    }
  },
  { immediate: true }
);
</script>

<style scoped>
.tiered-pricing-history {
  width: 100%;
}

.snapshot-container {
  margin-top: 16px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fafafa;
}

.snapshot-header {
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
}

.snapshot-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
</style>
