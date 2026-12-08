<template>
  <div class="api-docs-sidebar">
    <div class="sidebar-header">
      <button class="back-home-button" type="button" @click="goHome">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回首页</span>
      </button>
      <h3>API 文档</h3>
    </div>
    <div class="sidebar-tree">
      <el-menu
        :default-active="currentSlug"
        :default-openeds="defaultOpeneds"
        :collapse="false"
        :collapse-transition="false"
        class="sidebar-menu"
      >
        <template v-for="item in items" :key="item.id">
          <!-- Leaf node: render as menu item -->
          <el-menu-item
            v-if="!item.children || item.children.length === 0"
            :index="item.slug || item.id"
            @click="handleLeafClick(item)"
          >
            <div class="menu-item-content">
              <span class="item-label">{{ item.label }}</span>
              <span
                v-if="item.slug && getMethodForSlug(item.slug)"
                class="method-badge"
                :class="'method-' + getMethodForSlug(item.slug)!.toLowerCase()"
              >
                {{ getMethodForSlug(item.slug) }}
              </span>
            </div>
          </el-menu-item>
          <!-- Parent node: render as sub-menu and recurse -->
          <el-sub-menu v-else :index="item.id">
            <template #title>
              <span>{{ item.label }}</span>
            </template>
            <!-- Recursive rendering of children -->
            <sidebar-tree-items
              :items="item.children"
              :current-slug="currentSlug"
              @navigate="(slug: string) => emit('navigate', slug)"
            />
          </el-sub-menu>
        </template>
      </el-menu>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import type { SidebarItem } from './sidebar-data'
import { docsData } from './docs-data'
import SidebarTreeItems from './SidebarTreeItems.vue'

interface Props {
  items: SidebarItem[]
  currentSlug: string
}

const props = defineProps<Props>()
const router = useRouter()

const emit = defineEmits<{
  navigate: [slug: string]
}>()

function goHome() {
  router.push('/')
}

function getMethodForSlug(slug: string): string | null {
  return docsData[slug]?.method ?? null
}

function handleLeafClick(item: SidebarItem) {
  if (item.slug) {
    emit('navigate', item.slug)
  }
}

// Collect all parent ids that contain the current active item, plus all top-level parents
function collectOpenIds(items: SidebarItem[], targetSlug: string, path: string[] = []): string[] | null {
  for (const item of items) {
    if (item.slug === targetSlug) return path
    if (item.children) {
      const result = collectOpenIds(item.children, targetSlug, [...path, item.id])
      if (result) return result
    }
  }
  return null
}

const defaultOpeneds = computed(() => {
  const openIds = collectOpenIds(props.items, props.currentSlug)
  // Also always open top-level items so the tree is navigable
  const topLevelIds = props.items.filter(i => i.children).map(i => i.id)
  return [...new Set([...topLevelIds, ...(openIds || [])])]
})
</script>

<script lang="ts">
export default {
  name: 'ApiDocsSidebar',
}
</script>

<style scoped>
.api-docs-sidebar {
  width: 280px;
  min-width: 280px;
  height: 100%;
  background: var(--el-bg-color);
  border-right: 1px solid var(--el-border-color-lighter);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  padding: 16px 20px 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.back-home-button {
  width: 100%;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin: 0 0 12px;
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  color: var(--el-text-color-regular);
  background: var(--el-bg-color);
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition:
    border-color 0.2s,
    color 0.2s,
    background-color 0.2s;
}

.back-home-button:hover {
  color: var(--el-color-primary);
  border-color: var(--el-color-primary-light-5);
  background: var(--el-color-primary-light-9);
}

.sidebar-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.sidebar-tree {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.sidebar-menu {
  border-right: none;
  background-color: transparent;
}

:deep(.sidebar-menu .el-menu-item),
:deep(.sidebar-menu .el-sub-menu__title) {
  height: 38px;
  line-height: 38px;
  margin: 1px 8px;
  border-radius: 6px;
  font-size: 13px;
}

:deep(.sidebar-menu .el-menu-item:hover),
:deep(.sidebar-menu .el-sub-menu__title:hover) {
  background-color: var(--el-fill-color-light);
}

:deep(.sidebar-menu .el-menu-item.is-active) {
  background-color: var(--el-color-primary-light-7);
  color: var(--el-color-primary);
  font-weight: 500;
}

:deep(.sidebar-menu .el-sub-menu .el-menu-item) {
  padding-left: 40px !important;
  min-width: auto;
}

:deep(.sidebar-menu .el-sub-menu .el-sub-menu .el-menu-item) {
  padding-left: 56px !important;
}

:deep(.sidebar-menu .el-sub-menu__title) {
  font-weight: 500;
  color: var(--el-text-color-regular);
}

:deep(.sidebar-menu .el-menu-item .menu-item-content) {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  overflow: hidden;
}

:deep(.sidebar-menu .el-menu-item .menu-item-content .item-label) {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.method-badge {
  display: inline-block;
  padding: 0 5px;
  font-size: 10px;
  font-weight: 600;
  line-height: 18px;
  border-radius: 3px;
  text-transform: uppercase;
  flex-shrink: 0;
}

.method-get {
  background-color: #e1f3d8;
  color: #67c23a;
}

.method-post {
  background-color: #d9ecff;
  color: #409eff;
}

.method-delete {
  background-color: #fde2e2;
  color: #f56c6c;
}

.method-put {
  background-color: #faecd8;
  color: #e6a23c;
}
</style>
