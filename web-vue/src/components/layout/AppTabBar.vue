<script setup lang="ts">
import { computed, reactive, watch, onMounted, onUnmounted } from 'vue'
import { useTabsStore, HOME_TAB_PATH, type TabItem } from '@/stores/tabs'
import { useRouter } from 'vue-router'
import { useTabMetaResolver } from '@/composables/useTabMetaResolver'
import { iconMap } from '@/components/icon-map'
import * as ElementPlusIcons from '@element-plus/icons-vue'
import { Document } from '@element-plus/icons-vue'

const tabsStore = useTabsStore()
const router = useRouter()
const { resolveTabMeta } = useTabMetaResolver()

const ctxMenu = reactive({
  visible: false,
  x: 0,
  y: 0,
  targetPath: '' as string | null
})

const activeValue = computed({
  get: () => tabsStore.activeTabPath,
  set: (val: string) => {
    tabsStore.activateTab(val)
    router.push(val)
  }
})

watch(
  () => tabsStore.tabs,
  (newTabs) => {
    for (const tab of newTabs) {
      if (!tab.title || tab.title.trim() === '') {
        const meta = resolveTabMeta(tab.path)
        tab.title = meta.title
        if (!tab.iconName) {
          tab.iconName = meta.iconName
        }
      }
    }
  },
  { deep: true }
)

function displayTitle(tab: TabItem): string {
  if (tab.title && tab.title.trim() !== '') {
    return tab.title
  }
  const meta = resolveTabMeta(tab.path)
  if (meta.title) {
    return meta.title
  }
  return '未命名页面'
}

function resolveIcon(iconName?: string) {
  if (!iconName) return Document
  if (iconMap[iconName as keyof typeof iconMap]) {
    return iconMap[iconName as keyof typeof iconMap]
  }
  const epIcons = ElementPlusIcons as Record<string, any>
  if (epIcons[iconName]) {
    return epIcons[iconName]
  }
  return Document
}

function isClosable(tab: TabItem): boolean {
  if (tab.path === HOME_TAB_PATH && tabsStore.tabs.length === 1) {
    return false
  }
  return true
}

function handleTabRemove(tabName: string) {
  const previousActive = tabsStore.activeTabPath
  tabsStore.closeTab(tabName)
  if (previousActive !== tabsStore.activeTabPath) {
    router.replace(tabsStore.activeTabPath)
  }
}

function handleTabClick(tabName: string) {
  if (tabsStore.activeTabPath !== tabName) {
    tabsStore.activateTab(tabName)
  }
  if (router.currentRoute.value.fullPath !== tabName) {
    router.push(tabName)
  }
}

function openCtxMenu(e: MouseEvent, tab: TabItem) {
  ctxMenu.x = e.clientX
  ctxMenu.y = e.clientY
  ctxMenu.targetPath = tab.path
  ctxMenu.visible = true
}

function hideCtxMenu() {
  ctxMenu.visible = false
  ctxMenu.targetPath = null
}

function isCloseCurrentDisabled(): boolean {
  return (
    ctxMenu.targetPath === HOME_TAB_PATH && tabsStore.tabs.length === 1
  )
}

function isCloseOthersDisabled(): boolean {
  const hasHome = tabsStore.tabs.some((t) => t.path === HOME_TAB_PATH)
  const minCount = (hasHome ? 1 : 0) + 1
  return tabsStore.tabs.length <= minCount
}

function handleOpenInNewTab() {
  if (!ctxMenu.targetPath) return
  tabsStore.openTab(ctxMenu.targetPath, { background: true })
  hideCtxMenu()
}

function handleRefresh() {
  if (!ctxMenu.targetPath) return
  tabsStore.refreshTab(ctxMenu.targetPath)
  hideCtxMenu()
}

function handleCloseCurrent() {
  if (!ctxMenu.targetPath) return
  const previousActive = tabsStore.activeTabPath
  tabsStore.closeTab(ctxMenu.targetPath)
  if (previousActive !== tabsStore.activeTabPath) {
    router.replace(tabsStore.activeTabPath)
  }
  hideCtxMenu()
}

function handleCloseOthers() {
  if (!ctxMenu.targetPath) return
  tabsStore.closeOtherTabs(ctxMenu.targetPath)
  router.replace(tabsStore.activeTabPath)
  hideCtxMenu()
}

function handleCloseAll() {
  tabsStore.closeAllTabs()
  router.replace(HOME_TAB_PATH)
  hideCtxMenu()
}

function onOutsideMousedown(e: MouseEvent) {
  if (!ctxMenu.visible) return
  const target = e.target as HTMLElement
  if (!target.closest('.ctx-menu')) {
    hideCtxMenu()
  }
}

function onWindowKeydown(e: KeyboardEvent) {
  if (e.key === 'Escape') {
    hideCtxMenu()
  }
}

function onWindowResize() {
  hideCtxMenu()
}

onMounted(() => {
  window.addEventListener('mousedown', onOutsideMousedown)
  window.addEventListener('keydown', onWindowKeydown)
  window.addEventListener('resize', onWindowResize)
})

onUnmounted(() => {
  window.removeEventListener('mousedown', onOutsideMousedown)
  window.removeEventListener('keydown', onWindowKeydown)
  window.removeEventListener('resize', onWindowResize)
})
</script>

<template>
  <div class="tab-bar-scroll">
    <el-tabs
      v-model="activeValue"
      type="border-card"
      class="app-tab-bar"
      @tab-remove="handleTabRemove"
      @tab-click="handleTabClick"
    >
      <el-tab-pane
        v-for="tab in tabsStore.tabs"
        :key="tab.path"
        :name="tab.path"
        :closable="isClosable(tab)"
      >
        <template #label>
          <span
            class="tab-label"
            @contextmenu.prevent="openCtxMenu($event, tab)"
            draggable="false"
          >
            <el-icon class="tab-icon">
              <component :is="resolveIcon(tab.iconName)" />
            </el-icon>
            <span class="tab-title">{{ displayTitle(tab) }}</span>
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>
  </div>

  <teleport to="body">
    <div
      v-show="ctxMenu.visible"
      class="ctx-menu"
      :style="{ left: `${ctxMenu.x}px`, top: `${ctxMenu.y}px` }"
    >
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': false }"
        @click="handleOpenInNewTab"
      >
        {{ '在新页签中打开' }}
      </div>
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': false }"
        @click="handleRefresh"
      >
        {{ '刷新当前' }}
      </div>
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': isCloseCurrentDisabled() }"
        @click="handleCloseCurrent"
      >
        {{ '关闭当前' }}
      </div>
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': isCloseOthersDisabled() }"
        @click="handleCloseOthers"
      >
        {{ '关闭其他' }}
      </div>
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': false }"
        @click="handleCloseAll"
      >
        {{ '关闭所有' }}
      </div>
    </div>
  </teleport>
</template>

<style scoped>
.tab-bar-scroll {
  overflow-x: auto;
  overflow-y: hidden;
  white-space: nowrap;
  width: 100%;
  background: var(--glass-bg);
  min-height: 41px;
  scrollbar-width: thin;
  scrollbar-color: color-mix(in srgb, var(--home-subtle) 50%, transparent) transparent;
}

.tab-bar-scroll::-webkit-scrollbar {
  height: 4px;
}
.tab-bar-scroll::-webkit-scrollbar-thumb {
  background: color-mix(in srgb, var(--home-subtle) 50%, transparent);
  border-radius: 2px;
}
.tab-bar-scroll::-webkit-scrollbar-track {
  background: transparent;
}

.app-tab-bar {
  flex: 0 0 auto;
  background: var(--glass-bg);
  border: none;
}

.app-tab-bar :deep(.el-tabs__nav-wrap) {
  background: transparent;
}

:deep(.el-tabs__header) {
  margin-bottom: 0;
  border-bottom: 1px solid var(--panel-border);
  padding: 0 8px;
}

:deep(.el-tabs__item) {
  height: 40px;
  line-height: 40px;
  padding: 0 16px;
  border-radius: 6px 6px 0 0;
  font-size: 14px;
  color: var(--home-muted);
}

:deep(.el-tabs__item:hover) {
  color: var(--home-text);
  background-color: color-mix(in srgb, var(--panel-muted) 80%, transparent);
}

:deep(.el-tabs__item.is-active) {
  color: var(--brand-orange);
  background-color: color-mix(in srgb, var(--brand-orange) 10%, transparent);
  font-weight: 500;
}

:deep(.el-tabs__active-bar) {
  background-color: var(--brand-orange);
  height: 2px;
  bottom: 0px;
}

:deep(.el-tabs__item .el-icon-close) {
  color: var(--home-muted);
}

:deep(.el-tabs__item .el-icon-close:hover) {
  color: var(--home-text);
}

.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  user-select: none;
}

.tab-icon {
  font-size: 16px;
}

.ctx-menu {
  position: fixed;
  z-index: 9999;
  min-width: 160px;
  background: var(--panel-surface);
  border: 1px solid var(--panel-border);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  border-radius: 6px;
  padding: 4px 0;
  font-size: 14px;
}

.ctx-menu-item {
  padding: 6px 16px;
  cursor: pointer;
  color: var(--home-text);
}

.ctx-menu-item:hover {
  background-color: var(--panel-muted);
}

.ctx-menu-item.is-disabled {
  opacity: 0.4;
  cursor: not-allowed;
  pointer-events: none;
}

@media (max-width: 768px) {
  :deep(.el-tabs__item) {
    padding: 0 10px;
    font-size: 13px;
  }
  :deep(.el-tabs__item .tab-icon) {
    font-size: 14px;
  }
  :deep(.el-tabs__item .el-icon-close) {
    font-size: 12px;
  }
  .tab-title {
    max-width: 80px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>
