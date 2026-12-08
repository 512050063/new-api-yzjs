<template>
  <section class="features-section">
    <div class="features-header">
      <h2>强大功能</h2>
      <p>提供全方位的 AI API 管理解决方案</p>
    </div>
    <div class="features-grid">
      <div class="feature-card" v-for="feature in features" :key="feature.id">
        <div class="feature-icon">
          <el-icon :size="48">
            <component :is="feature.icon" />
          </el-icon>
        </div>
        <h3>{{ feature.title }}</h3>
        <p>{{ feature.description }}</p>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import {
  Tools,
  Platform,
  Key,
  Goods,
  TrendCharts,
  UserFilled
} from '@element-plus/icons-vue'

const features = ref([
  {
    id: 1,
    icon: Tools,
    title: '多渠道管理',
    description: '统一管理多个 AI 服务提供商，灵活配置渠道优先级'
  },
  {
    id: 2,
    icon: Platform,
    title: '实时监控',
    description: '全方位监控 API 调用情况，提供详细的数据分析'
  },
  {
    id: 3,
    icon: Key,
    title: 'API Key 管理',
    description: '安全的 API Key 管理，支持访问控制和配额管理'
  },
  {
    id: 4,
    icon: Goods,
    title: '灵活定价',
    description: '自定义模型价格，支持多种计费模式'
  },
  {
    id: 5,
    icon: TrendCharts,
    title: '数据分析',
    description: '详细的使用报表和趋势分析，助力业务决策'
  },
  {
    id: 6,
    icon: UserFilled,
    title: '用户管理',
    description: '完善的用户权限管理，支持多级权限控制'
  }
])
</script>

<style scoped>
.features-section {
  padding: 6rem 2rem;
}

.features-header {
  text-align: center;
  margin-bottom: 4rem;
}

.features-header h2 {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: #1e293b;
}

.features-header p {
  font-size: 1.125rem;
  color: #64748b;
}

.features-grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2rem;
}

.feature-card {
  padding: 2rem;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.feature-icon {
  color: #667eea;
  margin-bottom: 1.5rem;
}

.feature-card h3 {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  color: #1e293b;
}

.feature-card p {
  color: #64748b;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .features-grid {
    grid-template-columns: 1fr;
  }
}
</style>
