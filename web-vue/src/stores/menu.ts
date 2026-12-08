import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCurrentUserMenus } from '@/features/menus/api'
import { isValidAppRoute } from '@/utils/route-helper'
import type { Menu } from '@/features/menus/types'

const CREATION_TOOL_GROUP_ID = -1000
const CREATION_TOOL_MENU_ID = -1001
const CREATION_TOOL_URL = '/app/creation-tool'

function cloneMenu(menu: Menu): Menu {
  return {
    ...menu,
    children: menu.children?.map(cloneMenu),
  }
}

function containsUrl(menu: Menu, url: string): boolean {
  return menu.url === url || Boolean(menu.children?.some((child) => containsUrl(child, url)))
}

/**
 * 递归过滤掉前端路由表中不存在的菜单项，避免点击后跳到 /404。
 * 保留了有效子项的分组。
 */
function filterValidMenus(menus: Menu[]): Menu[] {
  const result: Menu[] = []
  for (const menu of menus) {
    const children = menu.children ? filterValidMenus(menu.children) : undefined
    const hasChildren = children && children.length > 0
    if (hasChildren) {
      result.push({ ...menu, children })
    } else if (!menu.children?.length && isValidAppRoute(menu.url)) {
      result.push(menu)
    }
  }
  return result
}

function isChatGroup(menu: Menu): boolean {
  return menu.name === '聊天' || Boolean(menu.children?.some((child) => child.url === '/app/playground'))
}

export function mergeCreationToolMenu(menus: Menu[]): Menu[] {
  const merged = menus.map(cloneMenu)

  if (merged.some((menu) => containsUrl(menu, CREATION_TOOL_URL))) {
    return merged
  }

  const creationToolItem: Menu = {
    id: CREATION_TOOL_MENU_ID,
    pid: CREATION_TOOL_GROUP_ID,
    name: 'AI 创作工具',
    url: CREATION_TOOL_URL,
    type: 0,
    icon: 'Box',
    sort: 999,
  }
  const chatGroup = merged.find(isChatGroup)

  if (chatGroup) {
    chatGroup.children = [...(chatGroup.children ?? []), creationToolItem]
    return merged
  }

  merged.push({
    id: CREATION_TOOL_GROUP_ID,
    pid: 0,
    name: '聊天',
    type: 0,
    icon: 'ChatDotRound',
    sort: 0,
    children: [creationToolItem],
  })
  return merged
}

export const useMenuStore = defineStore('menu', () => {
  const menus = ref<Menu[]>([])
  const isLoading = ref(false)

  async function loadUserMenus() {
    isLoading.value = true
    try {
      const res = await getCurrentUserMenus()
      if (res.code === 200 && res.data) {
        menus.value = mergeCreationToolMenu(filterValidMenus(res.data))
      }
    } catch (error) {
      console.error('Failed to load menus:', error)
    } finally {
      isLoading.value = false
    }
  }

  function setMenus(newMenus: Menu[]) {
    menus.value = newMenus
  }

  function reset() {
    menus.value = []
  }

  return {
    menus,
    isLoading,
    loadUserMenus,
    setMenus,
    reset,
  }
})
