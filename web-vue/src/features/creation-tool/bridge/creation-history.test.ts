import { describe, expect, it } from 'vitest'
import { createCreationHistoryStore, type AsyncHistoryStorage, type CreationHistoryRecord } from './creation-history'

function memoryStorage(): AsyncHistoryStorage {
  const values = new Map<string, unknown>()
  return {
    async getItem<T>(key: string) { return (values.get(key) as T | undefined) ?? null },
    async setItem<T>(key: string, value: T) { values.set(key, value); return value },
  }
}

function imageRecord(id: string): CreationHistoryRecord {
  return {
    id,
    kind: 'image',
    status: 'success',
    model: 'real-model',
    prompt: 'real prompt',
    createdAt: 100,
    resultUrls: ['https://media.example/image.png'],
  }
}

describe('creation history storage', () => {
  it('isolates records by user ID', async () => {
    const storage = memoryStorage()
    const alice = createCreationHistoryStore(7, 'image', storage)
    const bob = createCreationHistoryStore(8, 'image', storage)
    await alice.upsert(imageRecord('alice-image'))
    await bob.upsert(imageRecord('bob-image'))

    expect((await alice.list()).map((item) => item.id)).toEqual(['alice-image'])
    expect((await bob.list()).map((item) => item.id)).toEqual(['bob-image'])
    expect(alice.key).toBe('creation-tool:7:image-history')
  })

  it('persists only the explicit history contract', async () => {
    const storage = memoryStorage()
    const store = createCreationHistoryStore(7, 'image', storage)
    await store.upsert({
      ...imageRecord('safe-image'),
      apiKey: 'sk-must-not-persist',
      Authorization: 'Bearer secret',
      baseURL: 'https://provider.example',
    } as CreationHistoryRecord)

    const serialized = JSON.stringify(await store.list())
    expect(serialized).not.toContain('sk-must-not-persist')
    expect(serialized).not.toContain('Bearer secret')
    expect(serialized).not.toContain('provider.example')
  })
})
