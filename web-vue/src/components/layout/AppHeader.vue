<template>
  <header class="app-header app-header-glass">
    <div class="header-left">
      <router-link to="/" class="logo-link">
        <div class="logo-container">
          <el-icon :size="24" class="logo-icon">
            <Platform />
          </el-icon>
          <span class="logo-text">中转站 API</span>
        </div>
      </router-link>
      <div class="divider" />
      <button class="sidebar-toggle" @click="toggleSidebar">
        <el-icon><Menu /></el-icon>
      </button>

    </div>
    <div class="header-right">
      <ThemeModeMenu />
      <el-dropdown @command="handleCommand">
        <span class="user-info">
          <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <span class="username">{{ authStore.user?.username || '用户' }}</span>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="home">
              <el-icon><House /></el-icon>
              {{ '首页' }}
            </el-dropdown-item>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>
              {{ '个人资料' }}
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>
              {{ '退出登录' }}
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Menu,
  User,
  Platform,
  House,
  SwitchButton,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useLayoutStore } from '@/stores/layout'
import { logout } from '@/features/auth/api'
import ThemeModeMenu from './ThemeModeMenu.vue'

const router = useRouter()
const authStore = useAuthStore()
const layoutStore = useLayoutStore()
const toggleSidebar = () => {
  layoutStore.toggleSidebar()
}

const handleCommand = async (command: string) => {
  switch (command) {
    case 'home':
      router.push('/')
      break
    case 'logout':
      try {
        await logout()
        authStore.reset()
        ElMessage.success('已退出登录')
        router.push('/sign-in')
      } catch (error) {
        console.error('Logout failed:', error)
        authStore.reset()
        router.push('/sign-in')
      }
      break
    case 'profile':
      router.push('/app/profile')
      break
  }
}
</script>

<style scoped>
.app-header {
  height: 65px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid var(--panel-border);
  background-color: var(--glass-bg);
  color: var(--home-text);
  flex: 0 0 65px;
}

.app-header-glass {
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-link {
  text-decoration: none;
  color: inherit;
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
}

.logo-container:hover {
  opacity: 0.8;
}

.logo-icon {
  color: var(--brand-orange);
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.divider {
  width: 1px;
  height: 24px;
  background-color: var(--el-border-color-lighter);
}

.sidebar-toggle {
  background: none;
  border: none;
  cursor: pointer;
  padding: 8px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--el-text-color-regular);
  transition: background-color 0.2s;
}

.sidebar-toggle:hover {
  background-color: var(--el-fill-color-light);
}

.sidebar-toggle .el-icon {
  font-size: 20px;
}

.workspace-switcher {
  display: flex;
  align-items: center;
}

.workspace-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
  color: var(--el-text-color-primary);
}

.workspace-trigger:hover {
  background-color: var(--el-fill-color-light);
}

.workspace-name {
  font-size: 14px;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-size: 14px;
  color: var(--el-text-color-primary);
}
</style>
