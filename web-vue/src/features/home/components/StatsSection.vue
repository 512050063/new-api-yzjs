<template>
  <section class="stats-section">
    <div class="stats-container">
      <div class="stat-item" v-for="stat in stats" :key="stat.id">
        <div class="stat-icon">
          <el-icon :size="40">
            <component :is="stat.icon" />
          </el-icon>
        </div>
        <div class="stat-content">
          <h3 class="stat-number">{{ stat.number }}</h3>
          <p class="stat-label">{{ stat.label }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { TrendCharts, Link, Document, Star } from '@element-plus/icons-vue'

const stats = ref([
  {
    id: 1,
    icon: TrendCharts,
    number: '500+',
    label: '支持的模型'
  },
  {
    id: 2,
    icon: Link,
    number: '100K+',
    label: '每日请求'
  },
  {
    id: 3,
    icon: Document,
    number: '99.9%',
    label: '可用性'
  },
  {
    id: 4,
    icon: Star,
    number: '10K+',
    label: '活跃用户'
  }
])
</script>

<style scoped>
.stats-section {
  padding: 4rem 2rem;
  background: #f8fafc;
}

.stats-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 2rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  color: #667eea;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  margin: 0;
  color: #1e293b;
}

.stat-label {
  margin: 0;
  color: #64748b;
}

@media (max-width: 768px) {
  .stats-container {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .stats-container {
    grid-template-columns: 1fr;
  }
}
</style>
