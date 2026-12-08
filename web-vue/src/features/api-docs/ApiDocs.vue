<template>
  <div class="api-docs-page">
    <ApiDocsSidebar
      :items="sidebarData"
      :current-slug="currentSlug"
      @navigate="handleNavigate"
    />
    <ApiDocsContent :page="currentPage" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { sidebarData } from './sidebar-data'
import { docsData } from './docs-data'
import ApiDocsSidebar from './ApiDocsSidebar.vue'
import ApiDocsContent from './ApiDocsContent.vue'

const route = useRoute()
const router = useRouter()

const currentSlug = computed(() => {
  const pathMatch = route.params.pathMatch
  if (pathMatch) {
    if (Array.isArray(pathMatch)) {
      return pathMatch.join('/')
    }
    return pathMatch as string
  }
  return 'overview'
})

const currentPage = computed(() => {
  return docsData[currentSlug.value] || null
})

function handleNavigate(slug: string) {
  router.push(`/api-docs/${slug}`)
}
</script>

<style scoped>
.api-docs-page {
  display: flex;
  height: 100vh;
  background: var(--el-bg-color-page);
}

@media (max-width: 768px) {
  .api-docs-page {
    flex-direction: column;
  }
}
</style>
