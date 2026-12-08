<template>
  <header class="public-header public-header-glass">
    <nav class="public-nav" :aria-label="'公共导航'">
      <router-link to="/" class="public-brand" @click="mobileOpen = false">
        <span class="public-brand-mark">
          <el-icon><Platform /></el-icon>
        </span>
        <span>{{ '中转站 API' }}</span>
      </router-link>

      <div class="public-links">
        <router-link
          v-for="link in navLinks"
          :key="link.href"
          :to="link.href"
          class="public-link"
          :class="{ active: isActive(link.href) }"
        >
          {{ link.title }}
        </router-link>
      </div>

      <div class="public-actions">
        <ThemeModeMenu />
        <button class="public-icon-button" type="button" :aria-label="'打开文档'" @click="router.push('/api-docs')">
          <el-icon><Document /></el-icon>
        </button>
        <template v-if="isAuthenticated">
          <el-dropdown @command="handleCommand">
            <button class="public-user-button" type="button">
              <span class="public-avatar">{{ avatarText }}</span>
              <span class="public-username">{{ authStore.user?.username || '用户' }}</span>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="dashboard">
                  <el-icon><Odometer /></el-icon>
                  {{ '控制台' }}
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
        </template>
        <button v-else class="public-login-button" type="button" @click="handleSignIn">
          {{ '登录' }}
        </button>
        <button class="public-mobile-toggle" type="button" :aria-label="'导航菜单'" @click="mobileOpen = !mobileOpen">
          <el-icon><Menu /></el-icon>
        </button>
      </div>
    </nav>

    <div v-if="mobileOpen" class="public-mobile-panel">
      <router-link
        v-for="link in navLinks"
        :key="link.href"
        :to="link.href"
        class="public-mobile-link"
        @click="mobileOpen = false"
      >
        {{ link.title }}
      </router-link>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Document,
  Menu,
  Odometer,
  Platform,
  SwitchButton,
  User,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { logout } from '@/features/auth/api'
import ThemeModeMenu from './ThemeModeMenu.vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const mobileOpen = ref(false)

const isAuthenticated = computed(() => !!authStore.user)
const avatarText = computed(() => (authStore.user?.username || '用户').slice(0, 1))


const navLinks = computed(() => [
  { href: '/', title: '首页' },
  { href: '/app/dashboard', title: '控制台' },
  { href: '/pricing', title: '模型广场' },
  { href: '/api-docs', title: '文档' },
  { href: '/about', title: '关于' },
])


const isActive = (href: string) => {
  if (href === '/') return route.path === '/'
  return route.path.startsWith(href)
}

const handleSignIn = () => {
  router.push('/sign-in')
}

const handleCommand = async (command: string) => {
  switch (command) {
    case 'dashboard':
      router.push('/app/dashboard')
      break
    case 'profile':
      router.push('/app/profile')
      break
    case 'logout':
      try {
        await logout()
        authStore.reset()
        ElMessage.success('已退出登录')
        router.push('/')
      } catch (error) {
        console.error('Logout failed:', error)
        authStore.reset()
        router.push('/')
      }
      break
  }
}
</script>

<style scoped>
.public-header {
  position: fixed;
  inset: 0 0 auto;
  z-index: 50;
  height: 65px;
  border-bottom: 1px solid var(--panel-border);
  color: var(--home-text);
}

.public-header-glass {
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
}

.public-nav {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 0 24px;
}

.public-brand {
  min-width: 150px;
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: var(--home-text);
  text-decoration: none;
  font-size: 15px;
  font-weight: 800;
}

.public-brand-mark {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: var(--button-primary-text);
  background: var(--brand-orange);
}

.public-links {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.public-link {
  height: 36px;
  display: inline-flex;
  align-items: center;
  padding: 0 10px;
  border-radius: 8px;
  color: var(--home-text);
  text-decoration: none;
  font-size: 15px;
  font-weight: 700;
  white-space: nowrap;
  transition: color 160ms ease, background-color 160ms ease;
}

.public-link:hover,
.public-link.active {
  color: var(--brand-orange);
  background: var(--panel-muted);
}

.public-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
}

.public-icon-button,
.public-mobile-toggle {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 0;
  border-radius: var(--radius-pill);
  color: var(--home-muted);
  background: var(--panel-muted);
  cursor: pointer;
}

.public-user-button,
.public-login-button {
  height: 32px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  border: 0;
  border-radius: var(--radius-pill);
  color: var(--home-text);
  background: var(--panel-muted);
  padding: 0 10px 0 4px;
  cursor: pointer;
}

.public-login-button {
  padding: 0 14px;
  color: var(--button-primary-text);
  background: var(--brand-orange);
  font-weight: 700;
}

.public-avatar {
  width: 24px;
  height: 24px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: #fff;
  background: #0a9588;
  font-size: 12px;
  font-weight: 800;
}

.public-username {
  max-width: 96px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 13px;
  font-weight: 700;
}

.public-mobile-toggle {
  display: none;
}

.public-mobile-panel {
  display: none;
}

@media (max-width: 820px) {
  .public-nav {
    padding: 0 14px;
  }

  .public-links {
    display: none;
  }

  .public-brand {
    min-width: 0;
  }

  .public-icon-button,
  .public-username,
  .public-login-button {
    display: none;
  }

  .public-mobile-toggle {
    display: inline-flex;
  }

  .public-mobile-panel {
    display: grid;
    gap: 4px;
    padding: 10px 14px 14px;
    border-bottom: 1px solid var(--panel-border);
    background: var(--glass-bg);
    backdrop-filter: blur(16px);
  }

  .public-mobile-link {
    padding: 10px 12px;
    border-radius: 10px;
    color: var(--home-text);
    text-decoration: none;
    font-weight: 700;
    background: var(--panel-muted);
  }
}
</style>
