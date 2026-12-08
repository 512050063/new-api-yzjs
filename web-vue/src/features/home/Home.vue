<template>
  <div class="home-container">
    <PublicHeader />
    <div class="pt-20">
      <div v-if="isLoading" class="loading-container">
        <el-icon class="is-loading"><Loading /></el-icon>
        <p>{{ '加载中...' }}</p>
      </div>
      <div v-else-if="content">
        <div v-if="isUrl" class="iframe-container">
          <iframe :src="content" :title="'自定义首页'" />
        </div>
        <div v-else class="content-container">
          <div v-html="content"></div>
        </div>
      </div>
      <div v-else>
        <HeroSection :isAuthenticated="isAuthenticated" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { getHomePageContent } from './api'
import HeroSection from './components/HeroSection.vue'
import PublicHeader from '@/components/layout/PublicHeader.vue'
import { Loading } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const isAuthenticated = ref(!!authStore.user)
const isLoading = ref(true)
const content = ref('')
const isUrl = ref(false)

onMounted(async () => {
  try {
    const response = await getHomePageContent()
    if (response.success && response.data) {
      content.value = response.data
      isUrl.value = /^(https?:\/\/)/.test(response.data)
    }
  } catch (error) {
    console.error('Failed to load home page content:', error)
  } finally {
    isLoading.value = false
  }
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: var(--home-bg);
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
}

.iframe-container {
  width: 100%;
  height: 100vh;
}

.iframe-container iframe {
  width: 100%;
  height: 100%;
  border: none;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
}
</style>
