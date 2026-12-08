<template>
  <aside class="app-sidebar" :class="{ collapsed: isCollapsed, mobile: isMobile }">
    <nav class="sidebar-nav">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <!-- 使用动态菜单 -->
        <template v-if="menuStore.menus.length > 0 && workspaceStore.isDefaultWorkspace">
          <recursive-menu :items="menuStore.menus" :get-menu-icon="getMenuIcon" />
        </template>
        <!-- 降级到静态菜单 -->
        <template v-else-if="workspaceStore.isDefaultWorkspace">
          <el-menu-item-group :title="'聊天'">
            <el-menu-item index="/app/playground" @contextmenu.prevent="openMenuCtxMenu($event, '/app/playground')">
              <el-icon><Box /></el-icon>
              <template #title>{{ '操练场' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/creation-tool" @contextmenu.prevent="openMenuCtxMenu($event, '/app/creation-tool')">
              <el-icon><Box /></el-icon>
              <template #title>{{ 'AI 创作工具' }}</template>
            </el-menu-item>
          </el-menu-item-group>
          
          <el-menu-item-group :title="'控制台'">
            <el-menu-item index="/app/dashboard" @contextmenu.prevent="openMenuCtxMenu($event, '/app/dashboard')">
              <el-icon><Platform /></el-icon>
              <template #title>{{ '数据看板' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/keys" @contextmenu.prevent="openMenuCtxMenu($event, '/app/keys')">
              <el-icon><Key /></el-icon>
              <template #title>{{ '令牌管理' }}</template>
            </el-menu-item>
            <el-sub-menu index="usage-logs">
              <template #title>
                <el-icon><Document /></el-icon>
                <span>{{ '使用日志' }}</span>
              </template>
              <el-menu-item index="/app/usage-logs/common" @contextmenu.prevent="openMenuCtxMenu($event, '/app/usage-logs/common')">
                <el-icon><Document /></el-icon>
                <template #title>{{ '通用日志' }}</template>
              </el-menu-item>
              <el-menu-item index="/app/usage-logs/task" @contextmenu.prevent="openMenuCtxMenu($event, '/app/usage-logs/task')">
                <el-icon><List /></el-icon>
                <template #title>{{ '任务日志' }}</template>
              </el-menu-item>
            </el-sub-menu>
          </el-menu-item-group>

          <el-menu-item-group :title="'个人中心'">
            <el-menu-item index="/app/wallet" @contextmenu.prevent="openMenuCtxMenu($event, '/app/wallet')">
              <el-icon><Wallet /></el-icon>
              <template #title>{{ '钱包管理' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/profile" @contextmenu.prevent="openMenuCtxMenu($event, '/app/profile')">
              <el-icon><User /></el-icon>
              <template #title>{{ '个人设置' }}</template>
            </el-menu-item>
          </el-menu-item-group>

          <el-menu-item-group v-if="isAdminUser" :title="'管理员'">
            <el-menu-item index="/app/channels" @contextmenu.prevent="openMenuCtxMenu($event, '/app/channels')">
              <el-icon><Link /></el-icon>
              <template #title>{{ '渠道管理' }}</template>
            </el-menu-item>

            <el-menu-item index="/app/recharge-orders" @contextmenu.prevent="openMenuCtxMenu($event, '/app/recharge-orders')">
              <el-icon><Money /></el-icon>
              <template #title>{{ '充值订单' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/redemption-codes" @contextmenu.prevent="openMenuCtxMenu($event, '/app/redemption-codes')">
              <el-icon><Ticket /></el-icon>
              <template #title>{{ '兑换码管理' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/users" @contextmenu.prevent="openMenuCtxMenu($event, '/app/users')">
              <el-icon><UserFilled /></el-icon>
              <template #title>{{ '用户管理' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/roles" @contextmenu.prevent="openMenuCtxMenu($event, '/app/roles')">
              <el-icon><UserFilled /></el-icon>
              <template #title>{{ '角色管理' }}</template>
            </el-menu-item>
            <el-menu-item index="/app/menus" @contextmenu.prevent="openMenuCtxMenu($event, '/app/menus')">
              <el-icon><Menu /></el-icon>
              <template #title>{{ '菜单管理' }}</template>
            </el-menu-item>
            <el-sub-menu index="payment-settings">
              <template #title>
                <el-icon><Money /></el-icon>
                <span>{{ '支付设置' }}</span>
              </template>
              <el-menu-item index="/app/payment-settings/wechat" @contextmenu.prevent="openMenuCtxMenu($event, '/app/payment-settings/wechat')">
                <el-icon><ChatDotRound /></el-icon>
                <template #title>{{ '微信设置' }}</template>
              </el-menu-item>
              <el-menu-item index="/app/payment-settings/alipay" @contextmenu.prevent="openMenuCtxMenu($event, '/app/payment-settings/alipay')">
                <el-icon><Wallet /></el-icon>
                <template #title>{{ '支付宝设置' }}</template>
              </el-menu-item>
              <el-menu-item index="/app/payment-settings/wechat-payment" @contextmenu.prevent="openMenuCtxMenu($event, '/app/payment-settings/wechat-payment')">
                <el-icon><Money /></el-icon>
                <template #title>{{ '微信支付配置' }}</template>
              </el-menu-item>
            </el-sub-menu>
          </el-menu-item-group>
        </template>
      </el-menu>
    </nav>
  </aside>

  <teleport to="body">
    <div
      v-show="menuCtxMenu.visible"
      class="ctx-menu"
      :style="{ left: `${menuCtxMenu.x}px`, top: `${menuCtxMenu.y}px` }"
    >
      <div
        class="ctx-menu-item"
        :class="{ 'is-disabled': !menuCtxMenu.targetUrl }"
        @click="handleMenuOpenInNewTab"
      >
        {{ '在新页签中打开' }}
      </div>
    </div>
  </teleport>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Link,
  Key,
  Document,
  UserFilled,
  Box,
  Platform,
  List,
  Wallet,
  User,
  Ticket,
  Menu,
  Money,
  ChatDotRound
} from '@element-plus/icons-vue'
import { useLayoutStore } from '@/stores/layout'
import { useWorkspaceStore } from '@/stores/workspace'
import { useMenuStore } from '@/stores/menu'
import { useTabsStore } from '@/stores/tabs'
import { iconMap } from '@/components/icon-map'
import { useAuthStore } from '@/stores/auth'
import RecursiveMenu from './RecursiveMenu.vue'

const route = useRoute()
const router = useRouter()
const layoutStore = useLayoutStore()
const workspaceStore = useWorkspaceStore()
const menuStore = useMenuStore()
const authStore = useAuthStore()
const tabsStore = useTabsStore()
const isMobile = ref(false)

const menuCtxMenu = reactive({
  visible: false,
  x: 0,
  y: 0,
  targetUrl: ''
})

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
}

const activeMenu = computed(() => {
  if (route.path.startsWith('/app/dashboard')) {
    return '/app/dashboard'
  }
  if (route.path.startsWith('/app/creation-tool')) {
    return '/app/creation-tool'
  }
  if (route.path.startsWith('/app/usage-logs')) {
    return '/app/usage-logs/common'
  }
  if (route.path.startsWith('/app/payment-settings')) {
    return route.path
  }
  if (route.path.startsWith('/app/recharge-orders')) {
    return '/app/recharge-orders'
  }
  return route.path
})

const isCollapsed = computed(() => {
  return layoutStore.collapsible === 'icon' && !layoutStore.sidebarOpen
})

const isAdminUser = computed(() => (authStore.user?.role ?? 0) >= 10)

const handleMenuSelect = (index: string) => {
  if (index.startsWith('/app/')) {
    tabsStore.openTab(index)
    router.push(index)
  }
}

function openMenuCtxMenu(e: MouseEvent, url: string) {
  menuCtxMenu.x = e.clientX
  menuCtxMenu.y = e.clientY
  menuCtxMenu.targetUrl = url
  menuCtxMenu.visible = true
}

function hideMenuCtxMenu() {
  menuCtxMenu.visible = false
  menuCtxMenu.targetUrl = ''
}

function handleMenuOpenInNewTab() {
  if (!menuCtxMenu.targetUrl) return
  tabsStore.openTab(menuCtxMenu.targetUrl, { background: true })
  hideMenuCtxMenu()
}

function onOutsideMousedown(e: MouseEvent) {
  if (!menuCtxMenu.visible) return
  const target = e.target as HTMLElement
  if (!target.closest('.ctx-menu')) {
    hideMenuCtxMenu()
  }
}

function onWindowKeydown(e: KeyboardEvent) {
  if (e.key === 'Escape') {
    hideMenuCtxMenu()
  }
}

function onWindowResize() {
  hideMenuCtxMenu()
}

const getMenuIcon = (iconName?: string) => {
  if (!iconName) return Document
  // 尝试从 iconMap 中获取，找不到就返回默认图标
  const iconKey = iconName as keyof typeof iconMap
  return iconMap[iconKey] || Document
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  window.addEventListener('mousedown', onOutsideMousedown)
  window.addEventListener('keydown', onWindowKeydown)
  window.addEventListener('resize', onWindowResize)
  // 如果已经登录但没有菜单数据，尝试加载菜单
  if (authStore.user && menuStore.menus.length === 0) {
    menuStore.loadUserMenus()
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
  window.removeEventListener('mousedown', onOutsideMousedown)
  window.removeEventListener('keydown', onWindowKeydown)
  window.removeEventListener('resize', onWindowResize)
})
</script>

<style scoped>
.app-sidebar {
  width: 180px;
  height: 100%;
  background-color: var(--panel-surface);
  border-right: 1px solid var(--panel-border);
  transition: width 0.3s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.app-sidebar.collapsed {
  width: 64px;
}

.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  padding: 12px 0;
}

.sidebar-menu {
  border-right: none;
  background-color: transparent;
}

:deep(.sidebar-menu .el-menu-item),
:deep(.sidebar-menu .el-sub-menu__title) {
  height: 38px;
  line-height: 38px;
  margin: 0 8px;
  border-radius: 8px;
  color: var(--home-muted);
}

:deep(.sidebar-menu .el-menu-item:hover),
:deep(.sidebar-menu .el-sub-menu__title:hover) {
  background-color: var(--panel-muted);
  color: var(--home-text);
}

:deep(.sidebar-menu .el-menu-item.is-active) {
  background-color: color-mix(in srgb, var(--brand-orange) 16%, transparent);
  color: var(--brand-orange);
}

:deep(.sidebar-menu .el-menu-item-group .el-menu-item-group__title) {
  font-size: 12px;
  color: var(--home-subtle);
  font-weight: 600;
  text-transform: uppercase;
  padding: 14px 16px 8px;
  letter-spacing: 0;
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
</style>
