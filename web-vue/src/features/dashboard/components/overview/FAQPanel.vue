<template>
  <el-card class="info-card">
    <template #header>
      <div class="card-header">
        <el-icon><Document /></el-icon>
        <span>Frequently Asked Questions</span>
      </div>
    </template>
    <el-scrollbar height="250px">
      <el-collapse v-model="activeNames">
        <el-collapse-item v-for="(item, index) in faqs" :key="index" :title="item.question" :name="index">
          <div>{{ item.answer }}</div>
        </el-collapse-item>
      </el-collapse>
      <el-empty v-if="!faqs" description="No FAQ entries" />
    </el-scrollbar>
  </el-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Document } from '@element-plus/icons-vue'
import { FAQS } from '../../constants'
import type { FAQItem } from '../../types'

const activeNames = ref<number[]>([0])
</script>

<style scoped>
.info-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
}
</style>
