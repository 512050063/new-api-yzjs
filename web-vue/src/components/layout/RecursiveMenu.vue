<template>
  <template v-for="item in items" :key="item.id">
    <!-- 有子菜单的情况 -->
    <el-sub-menu v-if="item.children && item.children.length > 0" :index="String(item.id)">
      <template #title>
        <el-icon v-if="item.icon">
          <component :is="getMenuIcon(item.icon)" />
        </el-icon>
        <el-icon v-else>
          <Document />
        </el-icon>
        <span>{{ getMenuLabel(item) }}</span>
      </template>
      <recursive-menu :items="item.children" :get-menu-icon="getMenuIcon" />
    </el-sub-menu>
    <!-- 无子菜单但有 url 的情况 -->
    <el-menu-item v-else-if="item.url" :index="item.url" @contextmenu.prevent="onItemCtxMenu($event, item.url)">
      <el-icon v-if="item.icon">
        <component :is="getMenuIcon(item.icon)" />
      </el-icon>
      <el-icon v-else>
        <Document />
      </el-icon>
      <template #title>{{ getMenuLabel(item) }}</template>
    </el-menu-item>
  </template>

  <teleport to="body">
    <div
      v-show="ctxMenu.visible"
      class="ctx-menu"
      :style="{ left: `${ctxMenu.x}px`, top: `${ctxMenu.y}px` }"
    >
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': !ctxMenu.targetUrl }"
        @click="handleOpenInNewTab"
      >
        {{ '在新页签中打开' }}
      </div>
    </div>
  </teleport>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, reactive } from 'vue'
import { Document } from '@element-plus/icons-vue'
import { useTabsStore } from '@/stores/tabs'
import { menuLabelByUrl, menuLabelByName } from './menu-label-map'

defineOptions({
  name: 'RecursiveMenu'
})

interface MenuItem {
  id: number
  name: string
  url?: string
  icon?: string
  children?: MenuItem[]
}

defineProps<{
  items: MenuItem[]
  getMenuIcon: (iconName?: string) => any
}>()
const tabsStore = useTabsStore()

const ctxMenu = reactive({
  visible: false,
  x: 0,
  y: 0,
  targetUrl: ''
})

function getMenuLabel(item: MenuItem): string {
  const key = (item.url && menuLabelByUrl[item.url]) || menuLabelByName[item.name]
  return key ? key : item.name
}

function onItemCtxMenu(e: MouseEvent, url: string) {
  ctxMenu.x = e.clientX
  ctxMenu.y = e.clientY
  ctxMenu.targetUrl = url
  ctxMenu.visible = true
}

function hideCtxMenu() {
  ctxMenu.visible = false
  ctxMenu.targetUrl = ''
}

function handleOpenInNewTab() {
  if (!ctxMenu.targetUrl) return
  tabsStore.openTab(ctxMenu.targetUrl, { background: true })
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

<style scoped>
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
</style>
