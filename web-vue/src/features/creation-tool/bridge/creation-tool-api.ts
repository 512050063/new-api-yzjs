import service from '@/utils/axios'

export interface CreationToolHttpClient {
  get: (url: string, config?: unknown) => Promise<unknown>
  post: (url: string, data?: unknown, config?: unknown) => Promise<unknown>
}

export interface CreationToken {
  id: number
  userId: number
  name: string
  status: number
  expiredTime: number
  remainQuota?: number
  unlimitedQuota?: boolean
  modelLimitsEnabled?: boolean
  modelLimits?: string
}

export const creationModelTags = ['文本', '语音', '图片', '视频', '多模态模型'] as const

export type CreationModelTag = typeof creationModelTags[number]

export interface CreationModel {
  model: string
  tagName: CreationModelTag
  hasPricing: boolean
  supportedEndpointTypes: string[]
}

export interface CreationSession {
  userId: number
  username: string
  displayName: string
  quota: string
  usedQuota: string
  models: CreationModel[]
  tokens: CreationToken[]
}

interface ApiEnvelope<T = unknown> {
  code?: number
  success?: boolean
  data?: T
  message?: string
}

const defaultClient = service as unknown as CreationToolHttpClient

function isSuccess(response: ApiEnvelope): boolean {
  return response.code === 200 || response.success === true
}

function unwrap<T>(response: unknown, message: string): T {
  const envelope = response as ApiEnvelope<T> | null
  if (!envelope || !isSuccess(envelope) || envelope.data === undefined || envelope.data === null) {
    throw new Error(message)
  }
  return envelope.data
}

function toNumber(value: unknown, fallback = 0): number {
  const result = Number(value)
  return Number.isFinite(result) ? result : fallback
}

function normalizeModels(value: unknown): CreationModel[] {
  if (!Array.isArray(value)) return []
  const seen = new Set<string>()
  const supportedTags = new Set<string>(creationModelTags)
  return value.flatMap((entry) => {
    if (!entry || typeof entry !== 'object') return []
    const item = entry as Record<string, unknown>
    const model = typeof item.model === 'string' ? item.model.trim() : ''
    if (!model || seen.has(model)) return []
    const tagName = typeof item.tagName === 'string' ? item.tagName : ''
    if (item.hasPricing !== true || !supportedTags.has(tagName)) return []
    seen.add(model)
    const supportedEndpointTypes = Array.isArray(item.supportedEndpointTypes)
      ? item.supportedEndpointTypes
        .filter((endpoint): endpoint is string => typeof endpoint === 'string')
        .map((endpoint) => endpoint.trim())
        .filter(Boolean)
      : []
    return [{ model, tagName: tagName as CreationModelTag, hasPricing: true, supportedEndpointTypes }]
  })
}

function normalizeTokens(value: unknown): CreationToken[] {
  if (!Array.isArray(value)) return []
  return value.flatMap((token) => {
    if (!token || typeof token !== 'object') return []
    const item = token as Record<string, unknown>
    const id = toNumber(item.id, -1)
    const userId = toNumber(item.userId, -1)
    if (id < 0 || userId < 0) return []
    return [{
      id,
      userId,
      name: typeof item.name === 'string' && item.name.trim() ? item.name : `Token ${id}`,
      status: toNumber(item.status),
      expiredTime: toNumber(item.expiredTime),
      remainQuota: item.remainQuota === undefined || item.remainQuota === null
        ? undefined
        : toNumber(item.remainQuota),
      unlimitedQuota: item.unlimitedQuota === true,
      modelLimitsEnabled: item.modelLimitsEnabled === true,
      modelLimits: typeof item.modelLimits === 'string' ? item.modelLimits : undefined,
    }]
  })
}

export function isActiveCreationToken(token: CreationToken, now = Date.now()): boolean {
  if (token.status !== 1) return false
  if (!token.unlimitedQuota && token.remainQuota !== undefined && token.remainQuota <= 0) return false
  if (token.expiredTime <= 0) return true
  const expiry = token.expiredTime < 10_000_000_000 ? token.expiredTime * 1000 : token.expiredTime
  return expiry > now
}

export function tokenAllowsCreationModel(token: CreationToken, model: string): boolean {
  if (!token.modelLimitsEnabled) return true
  const limits = (token.modelLimits ?? '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
  return limits.includes('*') || limits.includes(model)
}

export function findCreationToken(session: CreationSession, tokenId: number | null): CreationToken | undefined {
  return session.tokens.find((token) => token.id === tokenId && isActiveCreationToken(token))
}

export async function loadCreationSession(client = defaultClient): Promise<CreationSession> {
  const [userResponse, modelsResponse, tokensResponse] = await Promise.all([
    client.get('/api/user/current'),
    client.get('/api/user/creation-models'),
    client.post('/api/token/list', { pageNum: 1, pageSize: 100, entity: {} }),
  ])
  const user = unwrap<Record<string, unknown>>(userResponse, '当前用户信息无效')
  const userId = toNumber(user.id, -1)
  if (userId < 0) throw new Error('当前用户信息无效')

  const modelData = unwrap<unknown>(modelsResponse, '用户模型信息无效')
  const tokenPage = unwrap<Record<string, unknown>>(tokensResponse, '用户令牌信息无效')

  return {
    userId,
    username: typeof user.username === 'string' ? user.username : '',
    displayName: typeof user.displayName === 'string' ? user.displayName : '',
    quota: String(user.quota ?? '0'),
    usedQuota: String(user.usedQuota ?? '0'),
    models: normalizeModels(modelData),
    tokens: normalizeTokens(tokenPage.records),
  }
}

export function filterUsableCreationModelsByTag(
  models: CreationModel[],
  tagName: CreationModelTag,
  token?: CreationToken,
): CreationModel[] {
  return models.filter((model) => (
    model.hasPricing
    && model.tagName === tagName
    && (!token || tokenAllowsCreationModel(token, model.model))
  ))
}

export async function loadTokenKey(tokenId: number, client = defaultClient): Promise<string> {
  const response = await client.get(`/api/token/${tokenId}/key`)
  const data = unwrap<Record<string, unknown> | string>(response, '令牌密钥获取失败')
  if (typeof data === 'string') return data
  return typeof data.key === 'string' ? data.key : ''
}
