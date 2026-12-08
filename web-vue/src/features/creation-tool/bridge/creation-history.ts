import localforage from 'localforage'
import { creationStorageKeys } from './creation-tool-config'

export type CreationHistoryKind = 'image' | 'video'
export type CreationHistoryStatus = 'pending' | 'success' | 'failed'

export interface CreationHistoryRecord {
  id: string
  kind: CreationHistoryKind
  status: CreationHistoryStatus
  model: string
  prompt: string
  createdAt: number
  tokenName?: string
  taskId?: string
  resultUrls?: string[]
  error?: string
  params?: Record<string, string | number | boolean>
}

export interface AsyncHistoryStorage {
  getItem<T>(key: string): Promise<T | null>
  setItem<T>(key: string, value: T): Promise<T>
}

const defaultStorage = localforage.createInstance({
  name: 'creation-tool',
  storeName: 'user_history',
}) as AsyncHistoryStorage

function normalizeRecord(value: unknown, kind: CreationHistoryKind): CreationHistoryRecord | null {
  if (!value || typeof value !== 'object') return null
  const item = value as Record<string, unknown>
  const id = typeof item.id === 'string' ? item.id : ''
  const model = typeof item.model === 'string' ? item.model : ''
  const prompt = typeof item.prompt === 'string' ? item.prompt : ''
  const createdAt = Number(item.createdAt)
  const statuses = new Set<CreationHistoryStatus>(['pending', 'success', 'failed'])
  const status = statuses.has(item.status as CreationHistoryStatus) ? item.status as CreationHistoryStatus : null
  if (!id || !model || !Number.isFinite(createdAt) || !status) return null
  const resultUrls = Array.isArray(item.resultUrls)
    ? item.resultUrls.filter((url): url is string => typeof url === 'string' && url.length > 0)
    : undefined
  let params: Record<string, string | number | boolean> | undefined
  if (item.params && typeof item.params === 'object') {
    params = {}
    for (const [key, entry] of Object.entries(item.params as Record<string, unknown>)) {
      if (typeof entry === 'string' || typeof entry === 'number' || typeof entry === 'boolean') {
        params[key] = entry
      }
    }
  }
  return {
    id,
    kind,
    status,
    model,
    prompt,
    createdAt,
    tokenName: typeof item.tokenName === 'string' ? item.tokenName : undefined,
    taskId: typeof item.taskId === 'string' ? item.taskId : undefined,
    resultUrls,
    error: typeof item.error === 'string' ? item.error : undefined,
    params,
  }
}

export function createCreationHistoryStore(
  userId: number,
  kind: CreationHistoryKind,
  storage: AsyncHistoryStorage = defaultStorage,
) {
  const key = kind === 'image'
    ? creationStorageKeys(userId).imageHistory
    : creationStorageKeys(userId).videoHistory

  async function list(): Promise<CreationHistoryRecord[]> {
    const value = await storage.getItem<unknown>(key)
    if (!Array.isArray(value)) return []
    return value
      .map((entry) => normalizeRecord(entry, kind))
      .filter((entry): entry is CreationHistoryRecord => Boolean(entry))
      .sort((left, right) => right.createdAt - left.createdAt)
  }

  async function replace(records: CreationHistoryRecord[]): Promise<CreationHistoryRecord[]> {
    const safe = records
      .map((record) => normalizeRecord(record, kind))
      .filter((record): record is CreationHistoryRecord => Boolean(record))
      .slice(0, 100)
    await storage.setItem(key, safe)
    return safe
  }

  async function upsert(record: CreationHistoryRecord): Promise<CreationHistoryRecord[]> {
    const current = await list()
    return replace([record, ...current.filter((item) => item.id !== record.id)])
  }

  async function remove(id: string): Promise<CreationHistoryRecord[]> {
    return replace((await list()).filter((record) => record.id !== id))
  }

  return { key, list, replace, upsert, remove }
}
