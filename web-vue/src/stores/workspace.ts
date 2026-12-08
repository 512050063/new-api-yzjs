import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const WORKSPACE_IDS = {
  DEFAULT: 'default',
} as const

export type WorkspaceId = (typeof WORKSPACE_IDS)[keyof typeof WORKSPACE_IDS]

export interface WorkspaceConfig {
  id: WorkspaceId
  name: string
  pathPattern: string | RegExp
}

const workspaceRegistry: WorkspaceConfig[] = [
  {
    id: WORKSPACE_IDS.DEFAULT,
    name: 'Default',
    pathPattern: /.*/,
  },
]

export const useWorkspaceStore = defineStore('workspace', () => {
  const currentWorkspace = ref<WorkspaceConfig>(workspaceRegistry[workspaceRegistry.length - 1])

  const setWorkspace = (workspace: WorkspaceConfig) => {
    currentWorkspace.value = workspace
  }

  const getWorkspaceByPath = (pathname: string): WorkspaceConfig => {
    const workspace = workspaceRegistry.find((ws) => {
      if (typeof ws.pathPattern === 'string') {
        return pathname.includes(ws.pathPattern)
      }
      return ws.pathPattern.test(pathname)
    })
    return workspace || workspaceRegistry[workspaceRegistry.length - 1]
  }

  const updateWorkspaceByPath = (pathname: string) => {
    currentWorkspace.value = getWorkspaceByPath(pathname)
  }

  const isDefaultWorkspace = computed(() => {
    return currentWorkspace.value.id === WORKSPACE_IDS.DEFAULT
  })

  const switchToDefaultWorkspace = () => {
    return '/dashboard'
  }

  return {
    currentWorkspace,
    setWorkspace,
    getWorkspaceByPath,
    updateWorkspaceByPath,
    isDefaultWorkspace,
    switchToDefaultWorkspace,
    workspaceRegistry,
  }
})
