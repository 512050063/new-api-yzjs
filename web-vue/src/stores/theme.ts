import { defineStore } from 'pinia'
import { ref, watch, computed } from 'vue'

export type Theme = 'dark' | 'light' | 'system'
export type ResolvedTheme = Exclude<Theme, 'system'>

const THEME_KEY = 'vite-ui-theme'
const DEFAULT_THEME: Theme = 'system'

function getStoredTheme(): Theme {
  if (typeof window === 'undefined') return DEFAULT_THEME
  const stored = window.localStorage.getItem(THEME_KEY)
  return (stored as Theme) || DEFAULT_THEME
}

function setStoredTheme(theme: Theme) {
  if (typeof window !== 'undefined') {
    window.localStorage.setItem(THEME_KEY, theme)
  }
}

function removeStoredTheme() {
  if (typeof window !== 'undefined') {
    window.localStorage.removeItem(THEME_KEY)
  }
}

function applyTheme(theme: ResolvedTheme) {
  if (typeof window === 'undefined') return
  const root = window.document.documentElement
  root.classList.remove('light', 'dark')
  root.classList.add(theme)
  root.style.colorScheme = theme
}

function getSystemTheme(): ResolvedTheme {
  if (typeof window === 'undefined') return 'light'
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
}

export const useThemeStore = defineStore('theme', () => {
  const theme = ref<Theme>(getStoredTheme())
  const resolvedTheme = ref<ResolvedTheme>(getSystemTheme())

  const setTheme = (newTheme: Theme) => {
    theme.value = newTheme
    setStoredTheme(newTheme)
  }

  const resetTheme = () => {
    theme.value = DEFAULT_THEME
    removeStoredTheme()
  }

  const updateResolvedTheme = () => {
    if (theme.value === 'system') {
      resolvedTheme.value = getSystemTheme()
    } else {
      resolvedTheme.value = theme.value as ResolvedTheme
    }
  }

  let mediaQuery: MediaQueryList | null = null

  const init = () => {
    updateResolvedTheme()
    applyTheme(resolvedTheme.value)

    if (typeof window !== 'undefined') {
      mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
      mediaQuery.addEventListener('change', handleSystemThemeChange)
    }
  }

  const handleSystemThemeChange = () => {
    if (theme.value === 'system') {
      updateResolvedTheme()
      applyTheme(resolvedTheme.value)
    }
  }

  watch(theme, () => {
    updateResolvedTheme()
    applyTheme(resolvedTheme.value)
  })

  watch(resolvedTheme, (newTheme) => {
    applyTheme(newTheme)
  })

  return {
    theme,
    resolvedTheme,
    setTheme,
    resetTheme,
    init,
  }
})
