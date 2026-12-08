import type { CreationSession } from './creation-tool-api'

export interface CreationPreferences {
  tokenId: number | null
  model: string | null
  imageModel?: string
  videoModel?: string
  reverseModel?: string
  imageSize?: string
  imageQuality?: string
  videoDuration?: number
  videoRatio?: string
  videoResolution?: string
}

export interface CreationStorageKeys {
  preferences: string
  imageHistory: string
  videoHistory: string
}

const PREFERENCE_FIELDS = [
  'tokenId',
  'model',
  'imageModel',
  'videoModel',
  'reverseModel',
  'imageSize',
  'imageQuality',
  'videoDuration',
  'videoRatio',
  'videoResolution',
] as const

export function creationStorageKeys(userId: number | string): CreationStorageKeys {
  const namespace = `creation-tool:${String(userId)}`
  return {
    preferences: `${namespace}:preferences`,
    imageHistory: `${namespace}:image-history`,
    videoHistory: `${namespace}:video-history`,
  }
}

export function isActiveToken(token: CreationSession['tokens'][number]): boolean {
  if (token.status !== 1) return false
  if (!token.unlimitedQuota && token.remainQuota !== undefined && token.remainQuota <= 0) return false
  if (token.expiredTime <= 0) return true
  const expiry = token.expiredTime < 10_000_000_000 ? token.expiredTime * 1000 : token.expiredTime
  return expiry > Date.now()
}

function readNumber(value: unknown): number | undefined {
  return typeof value === 'number' && Number.isFinite(value) ? value : undefined
}

export function normalizeCreationPreferences(input: unknown, session: CreationSession): CreationPreferences {
  const value = input && typeof input === 'object' ? input as Record<string, unknown> : {}
  const activeToken = session.tokens.find(isActiveToken)
  const requestedTokenId = readNumber(value.tokenId)
  const tokenId = session.tokens.some((token) => token.id === requestedTokenId && isActiveToken(token))
    ? requestedTokenId!
    : activeToken?.id ?? null
  const selectedToken = session.tokens.find((token) => token.id === tokenId)
  const tokenModels = session.models.filter((model) => {
    if (!selectedToken?.modelLimitsEnabled) return true
    const limits = (selectedToken.modelLimits ?? '').split(',').map((item) => item.trim())
    return limits.includes('*') || limits.includes(model.model)
  })
  const requestedModel = typeof value.model === 'string' && tokenModels.some((model) => model.model === value.model)
    ? value.model
    : tokenModels[0]?.model ?? null
  const preferences: CreationPreferences = { tokenId, model: requestedModel }

  const stringFields = [
    'imageModel',
    'videoModel',
    'reverseModel',
    'imageSize',
    'imageQuality',
    'videoRatio',
    'videoResolution',
  ] as const
  for (const field of stringFields) {
    const candidate = value[field]
    if (typeof candidate === 'string' && candidate.length > 0) preferences[field] = candidate
  }
  const duration = readNumber(value.videoDuration)
  if (duration !== undefined) preferences.videoDuration = duration
  return preferences
}

export function serializeCreationPreferences(preferences: CreationPreferences): string {
  const safePreferences: CreationPreferences = {
    tokenId: preferences.tokenId,
    model: preferences.model,
  }
  for (const field of PREFERENCE_FIELDS.slice(2)) {
    const value = preferences[field]
    if (value !== undefined) safePreferences[field] = value as never
  }
  return JSON.stringify(safePreferences)
}
