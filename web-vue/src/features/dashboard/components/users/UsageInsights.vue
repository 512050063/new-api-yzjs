<template>
  <el-card shadow="never" class="insights-card">
    <template #header>
      <div class="card-header">
        <span>{{ '行为摘要' }}</span>
      </div>
    </template>
    <el-skeleton :loading="loading" animated :count="3">
      <template #default>
        <div v-if="props.data && props.data.length > 0" class="insights-list">
          <el-card
            v-for="(insight, idx) in props.data"
            :key="idx"
            shadow="never"
            class="insight-item"
          >
            <p class="insight-text">
              <span class="insight-icon">{{ getIcon(insight) }}</span>
              {{ insight }}
            </p>
          </el-card>
        </div>
        <div v-else class="empty-state">
          <el-empty :image-size="80" :description="'暂无足够的调用数据生成行为摘要'" />
        </div>
      </template>
    </el-skeleton>
  </el-card>
</template>

<script setup lang="ts">
const props = defineProps<{
  data: string[]
  loading: boolean
}>()
function getIcon(text: string): string {
  if (text.includes('调用')) return '\u{1F4DE}'
  if (text.includes('使用')) return '\u{1F3AF}'
  if (text.includes('Token')) return '\u{26A1}'
  if (text.includes('余额')) return '\u{1F4B0}'
  return '\u{1F4DD}'
}
</script>

<style scoped>
.insights-card {
  border-radius: 8px;
  border: 1px solid var(--el-border-color-lighter);
  margin-bottom: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.insights-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.insight-item {
  background: var(--el-color-info-light-9);
  border: none;
  border-radius: 6px;
}

.insight-item :deep(.el-card__body) {
  padding: 10px 14px;
}

.insight-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--el-text-color-regular);
}

.insight-icon {
  margin-right: 8px;
  font-size: 16px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}
</style>
