import { creationStorageKeys, type CreationStorageKeys } from './creation-tool-config'

interface SessionManagerOptions {
  loadStorage: (keys: CreationStorageKeys) => Promise<void> | void
}

export function createCreationSessionManager(options: SessionManagerOptions) {
  let activeUserId: number | null = null
  let runtimeTokenKey = ''
  const requests = new Set<AbortController>()
  const disposables = new Set<() => void>()

  async function activateUser(userId: number): Promise<void> {
    if (activeUserId === userId) return
    for (const controller of requests) controller.abort()
    requests.clear()
    for (const dispose of disposables) dispose()
    disposables.clear()
    runtimeTokenKey = ''
    activeUserId = userId
    await options.loadStorage(creationStorageKeys(userId))
  }

  function trackRequest(controller: AbortController): () => void {
    requests.add(controller)
    return () => requests.delete(controller)
  }

  function trackDisposable(dispose: () => void): () => void {
    disposables.add(dispose)
    return () => disposables.delete(dispose)
  }

  return {
    activateUser,
    trackRequest,
    trackDisposable,
    setRuntimeTokenKey: (key: string) => { runtimeTokenKey = key },
    getRuntimeTokenKey: () => runtimeTokenKey,
    clearRuntimeTokenKey: () => { runtimeTokenKey = '' },
    abortRequests: () => {
      for (const controller of requests) controller.abort()
      requests.clear()
    },
    dispose: () => {
      for (const controller of requests) controller.abort()
      requests.clear()
      for (const dispose of disposables) dispose()
      disposables.clear()
      runtimeTokenKey = ''
      activeUserId = null
    },
  }
}
