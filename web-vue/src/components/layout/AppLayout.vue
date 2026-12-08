<template>
  <div class="app-layout">
    <AppHeader />
    <div class="layout-body">
      <AppSidebar v-if="!isMobile || sidebarOpen" />
      <div v-if="isMobile && sidebarOpen" class="sidebar-overlay" @click="closeSidebar"></div>
      <div class="content-column">
        <AppTabBar />
        <main class="layout-content">
          <router-view :key="viewKey" />
        </main>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import AppTabBar from './AppTabBar.vue'
import { useLayoutStore } from '@/stores/layout'
import { useTabsStore } from '@/stores/tabs'
import { useAuthStore } from '@/stores/auth'
import { isValidAppRoute } from '@/utils/route-helper'
import { useRouter, useRoute } from 'vue-router'

const layoutStore = useLayoutStore()
const tabsStore = useTabsStore()
const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()

const isMobile = ref(false)
const sidebarOpen = computed({
  get: () => layoutStore.sidebarOpen,
  set: (val) => layoutStore.setSidebarOpen(val)
})

const viewKey = computed(() => tabsStore.viewKey(route.fullPath))

watch(
  () => route.fullPath,
  (newPath) => {
    if (!newPath.startsWith('/app')) return
    tabsStore.ensureTabAndActivate(newPath)
    if (tabsStore.activeTabPath !== newPath) {
      tabsStore.activateTab(newPath)
    }
  },
  { immediate: true }
)

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) {
    sidebarOpen.value = false
  }
}

const closeSidebar = () => {
  if (isMobile.value) {
    sidebarOpen.value = false
  }
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)

  tabsStore.restoreFromStorage()
  const active = tabsStore.activeTabPath
  if (active && active !== route.fullPath && isValidAppRoute(active)) {
    router.replace(active)
  }

  watch(
    () => authStore.user,
    (newUser, oldUser) => {
      if (oldUser && !newUser) {
        tabsStore.reset()
      }
    }
  )
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
})
</script>

<style scoped>
.app-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100%;
  overflow: hidden;
  position: relative;
}

.layout-body {
  display: flex;
  flex: 1;
  overflow: hidden;
  position: relative;
}

.content-column {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.layout-content {
  flex: 1;
  overflow: auto;
  padding: 24px;
  background-color: var(--home-bg);
}

.sidebar-overlay {
  position: fixed;
  top: 65px;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 998;
}

@media (max-width: 768px) {
  .layout-content {
    padding: 12px;
  }
}
</style>
