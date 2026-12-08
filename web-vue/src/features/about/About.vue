
<template>
  <div class="about-container">
    <div class="content-header">
      <h1 class="page-title">{{ '关于我们' }}</h1>
    </div>
    
    <el-card class="about-card">
      <h2>{{ '项目介绍' }}</h2>
      <p class="description">
        {{ '这是一个强大的 AI API 网关项目，提供统一的接口管理和调用功能。' }}
      </p>
      
      <h2>{{ '技术栈' }}</h2>
      <ul class="tech-list">
        <li>{{ '前端：Vue 3 + TypeScript + Element Plus' }}</li>
        <li>{{ '后端：Java / Go' }}</li>
        <li>{{ '图表：VChart' }}</li>
        <li>{{ '状态管理：Pinia' }}</li>
        <li>{{ '路由：Vue Router' }}</li>
      </ul>
      
      <h2>{{ '主要功能' }}</h2>
      <ul class="feature-list">
        <li>{{ '多模型聚合管理' }}</li>
        <li>{{ '渠道管理' }}</li>
        <li>{{ 'API Key 管理' }}</li>
        <li>{{ '使用统计' }}</li>
        <li>{{ '用户管理' }}</li>
        <li>{{ '计费系统' }}</li>
        <li>{{ '聊天游乐场' }}</li>
      </ul>
      
      <h2>{{ '联系方式' }}</h2>
      <p>{{ '如有问题，请通过以下方式联系我们：' }}</p>
      <ul class="contact-list">
        <li>GitHub: https://github.com/your-project</li>
        <li>Email: support@example.com</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.about-container {
  padding: 20px;
  background: var(--el-bg-color-page);
  min-height: 100%;
}

.content-header {
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: var(--el-text-color-primary);
}

.about-card {
  max-width: 800px;
}

.about-card h2 {
  margin: 24px 0 12px;
  font-size: 18px;
}

.description {
  font-size: 16px;
  color: var(--el-text-color-regular);
  line-height: 1.6;
}

.tech-list,
.feature-list,
.contact-list {
  padding-left: 20px;
}

.tech-list li,
.feature-list li,
.contact-list li {
  margin: 8px 0;
  color: var(--el-text-color-regular);
}
</style>
