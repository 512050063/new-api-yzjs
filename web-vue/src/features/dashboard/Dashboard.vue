<template>
  <div class="dashboard-container">
    <div class="content-header">
      <div class="header-left">
        <h1 class="page-title">{{ pageTitle }}</h1>
        <p class="page-description">{{ pageDescription }}</p>
      </div>
      <div v-if="isRoot" class="header-right">
        <el-segmented
          v-model="dashboardScope"
          :options="scopeOptions"
          :aria-label="'数据范围'"
        />
      </div>
    </div>

    <el-tabs v-model="activeTab" class="dashboard-tabs" @tab-change="handleTabChange">
      <el-tab-pane :label="'概览'" name="overview" />
      <el-tab-pane v-if="isRoot" :label="'模型分析'" name="models" />
      <el-tab-pane :label="userTabLabel" name="users" />
    </el-tabs>

    <div class="tab-content">
      <AdminOverview
        v-if="dashboardScope === 'admin' && activeTab === 'overview'"
        :date-range="dateRange"
        @update:date-range="dateRange = $event"
      />

      <AdminModelsAnalysis
        v-else-if="dashboardScope === 'admin' && activeTab === 'models'"
        :date-range="dateRange"
        @update:date-range="dateRange = $event"
      />

      <AdminUserAnalysis
        v-else-if="dashboardScope === 'admin' && activeTab === 'users'"
        :date-range="dateRange"
        @update:date-range="dateRange = $event"
      />

      <Overview
        v-else-if="activeTab === 'overview'"
        :date-range="dateRange"
        @update:date-range="dateRange = $event"
      />

      <ModelsAnalysis
        v-else-if="activeTab === 'models'"
        :date-range="dateRange"
        @update:date-range="dateRange = $event"
      />

      <UserAnalysis
        v-else-if="activeTab === 'users'"
        :date-range="dateRange"
        @update:date-range="dateRange = $event"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import Overview from './Overview.vue'
import ModelsAnalysis from './ModelsAnalysis.vue'
import UserAnalysis from './UserAnalysis.vue'
import AdminOverview from './AdminOverview.vue'
import AdminModelsAnalysis from './AdminModelsAnalysis.vue'
import AdminUserAnalysis from './AdminUserAnalysis.vue'
import type { DashboardScope } from './types'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const activeTab = ref<string>('overview')
const isRoot = computed(() => authStore.user?.role === 100)
const dashboardScope = ref<DashboardScope>(isRoot.value ? 'admin' : 'self')
const dateRange = ref<[Date, Date]>([new Date(Date.now() - 7 * 86400000), new Date()])
const scopeOptions = computed(() => [
  { label: '全平台数据', value: 'admin' },
  { label: '我的数据', value: 'self' }
])

const userTabLabel = computed(() =>
  dashboardScope.value === 'admin'
    ? '用户分析'
    : '个人分析'
)

const pageTitle = computed(() => {
  switch (activeTab.value) {
    case 'overview':
      return '数据面板'
    case 'models':
      return '模型分析'
    case 'users':
      return userTabLabel.value
    default:
      return '数据面板'
  }
})

const pageDescription = computed(() => {
  switch (activeTab.value) {
    case 'overview':
      return dashboardScope.value === 'admin'
        ? '查看全平台用量、消耗和调用趋势'
        : '查看您的平台统计和系统信息'
    case 'models':
      return dashboardScope.value === 'admin'
        ? '分析全平台模型使用和消耗结构'
        : '分析模型使用和消费模式'
    case 'users':
      return dashboardScope.value === 'admin'
        ? '查看全平台用户活跃和消耗排行'
        : '查看您的个人活跃和消费统计'
    default:
      return '查看您的平台统计'
  }
})

const handleTabChange = (tabName: string) => {
  activeTab.value = tabName
  updateRoute()
}

const updateRoute = () => {
  const path = activeTab.value === 'overview' ? '/app/dashboard' : `/app/dashboard/${activeTab.value}`
  router.push(path)
}

const syncTabFromPath = (path: string) => {
  if (path.includes('overview')) {
    activeTab.value = 'overview'
  } else if (path.includes('models')) {
    activeTab.value = isRoot.value ? 'models' : 'overview'
  } else if (path.includes('users')) {
    activeTab.value = 'users'
  } else {
    activeTab.value = 'overview'
  }
}

watch(() => route.path, syncTabFromPath, { immediate: true })

watch(isRoot, (root) => {
  dashboardScope.value = root ? 'admin' : 'self'
}, { immediate: true })
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: var(--el-bg-color-page);
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  gap: 12px;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.page-title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 800;
  color: var(--el-text-color-primary);
}

.page-description {
  margin: 0;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.dashboard-tabs {
  margin-bottom: 16px;
}

.dashboard-tabs :deep(.el-tabs__header) {
  margin: 0 0 20px;
  padding-left: 16px;
}

.dashboard-tabs :deep(.el-tabs__nav-wrap),
.dashboard-tabs :deep(.el-tabs__nav-scroll) {
  overflow: visible;
}

.dashboard-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: var(--panel-border);
}

.dashboard-tabs :deep(.el-tabs__item) {
  height: 38px;
  padding: 0 14px;
  border-radius: 6px 6px 0 0;
  font-size: 14px;
  font-weight: 500;
}

.dashboard-tabs :deep(.el-tabs__item.is-active) {
  background: transparent !important;
  color: var(--el-color-primary) !important;
}

.dashboard-tabs :deep(.el-tabs__active-bar) {
  height: 2px;
  border-radius: 999px;
  background: var(--el-color-primary);
}

.tab-content {
  min-height: 400px;
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 16px;
  }

  .content-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-right {
    width: 100%;
    flex-direction: column;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
  }
}
</style>
