import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { isValidAppRoute } from '@/utils/route-helper'

export interface TabItem {
  path: string
  title?: string
  iconName?: string
  query?: Record<string, any>
  hash?: string
}

const STORAGE_KEY = 'console_tabs_v1'
export const HOME_TAB_PATH = '/app/dashboard'

// 路由重定向别名映射：将经由 redirect 到达同一页面的路径归一化为规范路径，
// 避免同一页面（如 /app/tokens → /app/keys）被创建为多个重复标签。
const TAB_PATH_ALIASES: Record<string, string> = {
  '/app/tokens': '/app/keys',
}

function normalizeTabPath(path: string): string {
  return TAB_PATH_ALIASES[path] ?? path
}

function debounce<T extends (...args: any[]) => any>(fn: T, delay: number): (...args: Parameters<T>) => void {
  let timer: ReturnType<typeof setTimeout> | null = null
  return (...args: Parameters<T>) => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn(...args), delay)
  }
}

function saveToStorage(tabs: TabItem[], activeTabPath: string) {
  if (typeof window === 'undefined') return
  try {
    window.localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({ tabs, activeTabPath })
    )
  } catch (e) {
    console.error('Failed to save tabs to storage:', e)
  }
}

function createHomeTab(): TabItem {
  return { path: HOME_TAB_PATH }
}

function isValidTabItem(item: any): item is TabItem {
  return item && typeof item === 'object' && typeof item.path === 'string'
}

function restoreStateFromStorage(): { tabs: TabItem[]; activeTabPath: string } | null {
  if (typeof window === 'undefined') return null
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw)
    if (!parsed || !Array.isArray(parsed.tabs)) return null

    const validTabs: TabItem[] = []
    const seenPaths = new Set<string>()
    for (const item of parsed.tabs) {
      if (!isValidTabItem(item)) continue
      const normalizedPath = normalizeTabPath(item.path)
      if (seenPaths.has(normalizedPath)) continue
      // 过滤掉路由表中不存在的旧标签页，避免恢复时被 replace 到失效路径导致 404
      if (!isValidAppRoute(normalizedPath)) continue
      seenPaths.add(normalizedPath)
      validTabs.push({ ...item, path: normalizedPath })
    }
    if (validTabs.length === 0) return null

    if (!validTabs.some((t) => t.path === HOME_TAB_PATH)) {
      validTabs.unshift(createHomeTab())
    }

    let activeTabPath: string = normalizeTabPath(parsed.activeTabPath)
    if (typeof activeTabPath !== 'string' || !validTabs.some((t) => t.path === activeTabPath)) {
      activeTabPath = HOME_TAB_PATH
    }

    return { tabs: validTabs, activeTabPath }
  } catch (e) {
    console.error('Failed to restore tabs from storage:', e)
    return null
  }
}

export const useTabsStore = defineStore('tabs', () => {
  const restored = restoreStateFromStorage()
  const tabs = ref<TabItem[]>(
    restored ? restored.tabs : [createHomeTab()]
  )
  const activeTabPath = ref<string>(
    restored ? restored.activeTabPath : HOME_TAB_PATH
  )
  const refreshKeys = ref<Record<string, number>>({})

  const debouncedSave = debounce(() => {
    saveToStorage(tabs.value, activeTabPath.value)
  }, 50)

  watch(
    [tabs, activeTabPath],
    () => {
      debouncedSave()
    },
    { deep: true }
  )

  const openTab = (
    fullPath: string,
    opts?: { background?: boolean; title?: string; iconName?: string }
  ) => {
    const background = opts?.background ?? false
    const normalizedPath = normalizeTabPath(fullPath)
    const existingIndex = tabs.value.findIndex((t) => t.path === normalizedPath)

    if (existingIndex !== -1) {
      if (!background) {
        activateTab(normalizedPath)
      }
      return
    }

    const newTab: TabItem = {
      path: normalizedPath,
      title: opts?.title,
      iconName: opts?.iconName,
    }
    tabs.value.push(newTab)

    if (!background) {
      activeTabPath.value = normalizedPath
    }
  }

  const activateTab = (fullPath: string) => {
    const normalizedPath = normalizeTabPath(fullPath)
    const exists = tabs.value.some((t) => t.path === normalizedPath)
    if (exists) {
      activeTabPath.value = normalizedPath
    }
  }

  const ensureTabAndActivate = (
    fullPath: string,
    meta?: { title?: string; iconName?: string }
  ) => {
    const normalizedPath = normalizeTabPath(fullPath)
    const existing = tabs.value.find((t) => t.path === normalizedPath)
    if (existing) {
      if (meta?.title !== undefined) existing.title = meta.title
      if (meta?.iconName !== undefined) existing.iconName = meta.iconName
      activateTab(normalizedPath)
    } else {
      openTab(normalizedPath, { title: meta?.title, iconName: meta?.iconName })
    }
  }

  const closeTab = (fullPath: string): boolean => {
    const normalizedPath = normalizeTabPath(fullPath)
    const index = tabs.value.findIndex((t) => t.path === normalizedPath)
    if (index === -1) return false

    if (normalizedPath === HOME_TAB_PATH && tabs.value.length === 1) {
      return false
    }

    const isActive = activeTabPath.value === normalizedPath

    tabs.value.splice(index, 1)

    if (tabs.value.length === 0) {
      tabs.value.push(createHomeTab())
      activeTabPath.value = HOME_TAB_PATH
      return true
    }

    if (isActive) {
      const leftNeighbor = tabs.value[index - 1]
      const rightNeighbor = tabs.value[index]
      if (leftNeighbor) {
        activeTabPath.value = leftNeighbor.path
      } else if (rightNeighbor) {
        activeTabPath.value = rightNeighbor.path
      } else {
        activeTabPath.value = tabs.value[0].path
      }
    }

    return true
  }

  const closeOtherTabs = (fullPath: string) => {
    const normalizedPath = normalizeTabPath(fullPath)
    const hasHome = tabs.value.some((t) => t.path === HOME_TAB_PATH)
    const keepPaths = new Set<string>([HOME_TAB_PATH, normalizedPath])

    tabs.value = tabs.value.filter((t) => keepPaths.has(t.path))

    if (!hasHome) {
      tabs.value.unshift(createHomeTab())
    }

    const targetExists = tabs.value.some((t) => t.path === normalizedPath)
    activeTabPath.value = targetExists ? normalizedPath : HOME_TAB_PATH
  }

  const closeAllTabs = () => {
    const hasHome = tabs.value.some((t) => t.path === HOME_TAB_PATH)
    tabs.value = hasHome
      ? tabs.value.filter((t) => t.path === HOME_TAB_PATH)
      : [createHomeTab()]
    activeTabPath.value = HOME_TAB_PATH
  }

  const refreshTab = (fullPath: string) => {
    if (refreshKeys.value[fullPath] == null) {
      refreshKeys.value[fullPath] = 0
    }
    refreshKeys.value[fullPath]++
  }

  const viewKey = (fullPath: string): number | string => {
    return refreshKeys.value[fullPath] ?? 0
  }

  const restoreFromStorage = () => {
    const restored = restoreStateFromStorage()
    if (restored) {
      tabs.value = restored.tabs
      activeTabPath.value = restored.activeTabPath
    } else {
      tabs.value = [createHomeTab()]
      activeTabPath.value = HOME_TAB_PATH
    }
  }

  const reset = () => {
    tabs.value = [createHomeTab()]
    activeTabPath.value = HOME_TAB_PATH
    refreshKeys.value = {}
    if (typeof window !== 'undefined') {
      window.localStorage.removeItem(STORAGE_KEY)
    }
  }

  return {
    tabs,
    activeTabPath,
    refreshKeys,
    HOME_TAB_PATH,
    openTab,
    activateTab,
    ensureTabAndActivate,
    closeTab,
    closeOtherTabs,
    closeAllTabs,
    refreshTab,
    viewKey,
    restoreFromStorage,
    reset,
  }
})
