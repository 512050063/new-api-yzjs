<template>
  <div class="about-container">
    <el-card>
      <h1>关于页面</h1>
      <p>这是一个使用 Vue 3 + TypeScript + Vite 构建的项目示例</p>
      <p>包含以下技术栈：</p>
      <ul>
        <li>Vue 3</li>
        <li>Vue Router 4</li>
        <li>Pinia (状态管理)</li>
        <li>@tanstack/vue-query (数据获取)</li>
        <li>i18next + vue-i18next (国际化)</li>
        <li>Element Plus (UI 库)</li>
        <li>Axios (HTTP 客户端)</li>
        <li>dayjs (日期处理)</li>
        <li>@visactor/vchart (图表库)</li>
      </ul>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.about-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

h1 {
  margin-bottom: 20px;
}

ul {
  margin: 20px 0;
  padding-left: 20px;
}

li {
  margin: 8px 0;
}
</style>
