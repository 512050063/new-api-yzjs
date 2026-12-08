import { describe, expect, it, vi } from 'vitest'
import { createCreationSessionManager } from './creation-tool-session'

describe('creation tool session manager', () => {
  it('clears runtime credentials, aborts requests and disposes storage when the user changes', async () => {
    const loadStorage = vi.fn(async () => undefined)
    const manager = createCreationSessionManager({ loadStorage })
    const controller = new AbortController()
    const dispose = vi.fn()

    await manager.activateUser(7)
    manager.setRuntimeTokenKey('sk-runtime-only')
    manager.trackRequest(controller)
    manager.trackDisposable(dispose)

    await manager.activateUser(8)

    expect(controller.signal.aborted).toBe(true)
    expect(dispose).toHaveBeenCalledTimes(1)
    expect(manager.getRuntimeTokenKey()).toBe('')
    expect(loadStorage).toHaveBeenNthCalledWith(1, {
      preferences: 'creation-tool:7:preferences',
      imageHistory: 'creation-tool:7:image-history',
      videoHistory: 'creation-tool:7:video-history',
    })
    expect(loadStorage).toHaveBeenNthCalledWith(2, {
      preferences: 'creation-tool:8:preferences',
      imageHistory: 'creation-tool:8:image-history',
      videoHistory: 'creation-tool:8:video-history',
    })
  })
})
