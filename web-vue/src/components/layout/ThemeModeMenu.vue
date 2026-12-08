<template>
  <el-dropdown
    trigger="click"
    popper-class="theme-mode-popper"
    @command="handleCommand"
  >
    <button class="theme-mode-trigger" :aria-label="'切换主题'">
      <el-icon>
        <component :is="triggerIcon" />
      </el-icon>
    </button>
    <template #dropdown>
      <div class="theme-mode-menu">
        <button
          v-for="mode in modes"
          :key="mode.value"
          class="theme-mode-item"
          :class="{ active: themeStore.theme === mode.value }"
          type="button"
          @click="setMode(mode.value)"
        >
          <span class="theme-mode-icon">
            <el-icon>
              <component :is="mode.icon" />
            </el-icon>
          </span>
          <span class="theme-mode-copy">
            <span class="theme-mode-title">{{ mode.title }}</span>
            <span class="theme-mode-description">{{ mode.description }}</span>
          </span>
          <span v-if="themeStore.theme === mode.value" class="theme-mode-check">●</span>
        </button>
        <div class="theme-mode-status">
          {{ '当前跟随系统：{theme}' }}
        </div>
      </div>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Monitor, Moon, Sunny } from '@element-plus/icons-vue'
import { useThemeStore, type Theme } from '@/stores/theme'
const themeStore = useThemeStore()

const modes = computed<Array<{
  value: Theme
  title: string
  description: string
  icon: typeof Sunny
}>>(() => [
  {
    value: 'light',
    title: '浅色模式',
    description: '始终使用浅色主题',
    icon: Sunny,
  },
  {
    value: 'dark',
    title: '深色模式',
    description: '始终使用深色主题',
    icon: Moon,
  },
  {
    value: 'system',
    title: '自动模式',
    description: '跟随系统主题设置',
    icon: Monitor,
  },
])

const triggerIcon = computed(() => {
  if (themeStore.theme === 'system') return Monitor
  return themeStore.resolvedTheme === 'dark' ? Moon : Sunny
})

const resolvedThemeLabel = computed(() =>
  themeStore.resolvedTheme === 'dark'
    ? '深色'
    : '浅色'
)

function handleCommand(command: string | number | object) {
  if (command === 'light' || command === 'dark' || command === 'system') {
    setMode(command)
  }
}

function setMode(mode: Theme) {
  if (mode === 'light') {
    themeStore.setTheme('light')
    return
  }

  if (mode === 'dark') {
    themeStore.setTheme('dark')
    return
  }

  themeStore.setTheme('system')
}
</script>

<style scoped>
.theme-mode-trigger {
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
  transition: background-color 160ms ease, color 160ms ease, transform 160ms ease;
}

.theme-mode-trigger:hover {
  color: var(--brand-orange);
  background: var(--panel-muted-hover);
  transform: translateY(-1px);
}

.theme-mode-menu {
  min-width: 276px;
  padding: 8px;
  border-radius: var(--radius-panel);
  border: 1px solid var(--panel-border);
  background: var(--popover-bg);
  box-shadow: var(--shadow-popover);
}

.theme-mode-item {
  width: 100%;
  min-height: 52px;
  display: grid;
  grid-template-columns: 28px 1fr 14px;
  gap: 10px;
  align-items: center;
  padding: 8px 10px;
  border: 0;
  border-radius: 10px;
  text-align: left;
  color: var(--home-text);
  background: transparent;
  cursor: pointer;
  transition: background-color 160ms ease, color 160ms ease;
}

.theme-mode-item:hover,
.theme-mode-item.active {
  background: color-mix(in srgb, var(--brand-orange) 14%, transparent);
}

.theme-mode-icon {
  color: var(--brand-orange);
}

.theme-mode-copy {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.theme-mode-title {
  font-size: 14px;
  font-weight: 600;
  line-height: 20px;
}

.theme-mode-description {
  font-size: 12px;
  line-height: 18px;
  color: var(--home-muted);
}

.theme-mode-check {
  color: var(--brand-orange);
  font-size: 11px;
}

.theme-mode-status {
  margin: 6px 10px 4px;
  padding-top: 10px;
  border-top: 1px solid var(--panel-border);
  color: var(--home-muted);
  font-size: 12px;
  line-height: 18px;
}
</style>

<style>
.theme-mode-popper.el-popper {
  border: 0;
  background: transparent;
  box-shadow: none;
}

.theme-mode-popper .el-popper__arrow {
  display: none;
}
</style>
