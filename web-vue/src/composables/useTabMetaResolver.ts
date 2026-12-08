import { useRouter } from 'vue-router'
import { useMenuStore } from '@/stores/menu'
import { menuLabelByUrl, menuLabelByName } from '@/components/layout/menu-label-map'
import type { Menu } from '@/features/menus/types'

interface TabMeta {
  title: string
  iconName: string
}

function findMenuByUrl(menus: Menu[], fullPath: string): Menu | null {
  for (const menu of menus) {
    if (menu.url === fullPath) {
      return menu
    }
    if (menu.children && menu.children.length > 0) {
      const found = findMenuByUrl(menu.children, fullPath)
      if (found) return found
    }
  }
  return null
}

function matchMenuByStartsWith(menus: Menu[], fullPath: string): Menu | null {
  for (const menu of menus) {
    if (menu.url && fullPath.startsWith(menu.url.replace(/\/:[^/]+/g, ''))) {
      return menu
    }
    if (menu.children && menu.children.length > 0) {
      const found = matchMenuByStartsWith(menu.children, fullPath)
      if (found) return found
    }
  }
  return null
}

export function useTabMetaResolver() {
  const router = useRouter()
  const menuStore = useMenuStore()

  function resolveTabMeta(fullPath: string): TabMeta {
    let title = ''
    let iconName = 'Document'

    const resolvedRoute = router.resolve(fullPath)
    if (resolvedRoute.matched && resolvedRoute.matched.length > 0) {
      const deepest = resolvedRoute.matched[resolvedRoute.matched.length - 1]
      const meta = deepest.meta as { title?: unknown; iconName?: unknown }
      if (typeof meta.title === 'string') {
        title = meta.title
      }
      if (typeof meta.iconName === 'string') {
        iconName = meta.iconName
      }
    }

    if (!title) {
      const menus = menuStore.menus
      let matchedMenu = findMenuByUrl(menus, fullPath)
      if (!matchedMenu) {
        matchedMenu = matchMenuByStartsWith(menus, fullPath)
      }
      if (matchedMenu) {
        const labelKey = menuLabelByName[matchedMenu.name]
        title = labelKey || matchedMenu.name
        if (matchedMenu.icon) {
          iconName = matchedMenu.icon
        }
      }
    }

    if (!title) {
      const urlKey = menuLabelByUrl[fullPath]
      title = urlKey || fullPath
    }

    return { title, iconName }
  }

  return { resolveTabMeta }
}
