<template>
  <section class="how-it-works-section">
    <div class="how-it-works-container">
      <h2>工作原理</h2>
      <p class="subtitle">简单三步，快速上手</p>
      <div class="steps-grid">
        <div class="step-card" v-for="(step, index) in steps" :key="step.id">
          <div class="step-number">{{ index + 1 }}</div>
          <div class="step-icon">
            <el-icon :size="48">
              <component :is="step.icon" />
            </el-icon>
          </div>
          <h3>{{ step.title }}</h3>
          <p>{{ step.description }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Tools, TrendCharts } from '@element-plus/icons-vue'

const steps = ref([
  {
    id: 1,
    icon: Plus,
    title: '添加渠道',
    description: '添加您的 AI 服务提供商渠道，支持多种主流平台'
  },
  {
    id: 2,
    icon: Tools,
    title: '配置路由',
    description: '配置模型路由规则，灵活分配请求流量'
  },
  {
    id: 3,
    icon: TrendCharts,
    title: '监控分析',
    description: '实时监控使用情况，分析数据优化配置'
  }
])
</script>

<style scoped>
.how-it-works-section {
  padding: 6rem 2rem;
  background: #f8fafc;
}

.how-it-works-container {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.how-it-works-container h2 {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
  color: #1e293b;
}

.subtitle {
  font-size: 1.125rem;
  color: #64748b;
  margin-bottom: 4rem;
}

.steps-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 3rem;
}

.step-card {
  position: relative;
  padding: 2rem;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.step-number {
  position: absolute;
  top: -1rem;
  left: 50%;
  transform: translateX(-50%);
  width: 3rem;
  height: 3rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
  font-weight: 700;
}

.step-icon {
  margin: 2rem 0 1.5rem;
  color: #667eea;
}

.step-card h3 {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
  color: #1e293b;
}

.step-card p {
  color: #64748b;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .steps-grid {
    grid-template-columns: 1fr;
  }
}
</style>
