
import { getEnumLabel } from '@/services/useEnum'

// ============================================================================
// API Key Schema & Types
// ============================================================================

// 同时支持两种命名风格（兼容新旧数据）
export interface ApiKey {
  id: number
  userId?: number
  name: string
  key: string
  status: number // 1: enabled, 2: disabled, 3: expired, 4: exhausted
  
  // 配额相关 - 两种命名风格都支持
  remainQuota: number
  remain_quota?: number
  usedQuota: number
  used_quota?: number
  unlimitedQuota: boolean
  unlimited_quota?: boolean
  
  // 时间相关 - 两种命名风格都支持
  expiredTime: string
  expired_time?: string
  createdTime: string
  created_time?: string
  accessedTime: string
  accessed_time?: string
  
  // 分组相关
  group: string
  crossGroupRetry: boolean
  cross_group_retry?: boolean
  
  // 模型限制
  modelLimitsEnabled: boolean
  model_limits_enabled?: boolean
  modelLimits?: string
  model_limits?: string
  
  // IP 限制
  allowIps?: string
  allow_ips?: string
}

export const DEFAULT_GROUP = 'default'

export interface ApiKeyFormValues {
  name: string
  remainQuotaDollars: number
  expiredTime?: Date
  neverExpires: boolean
  unlimitedQuota: boolean
  modelLimits: string[]
  allowIps: string
  group: string
  crossGroupRetry: boolean
  tokenCount: number
}

export interface ApiKeyFormData {
  name: string
  remainQuota: number
  expiredTime: number
  unlimitedQuota: boolean
  modelLimitsEnabled: boolean
  modelLimits: string
  allowIps: string
  group: string
  crossGroupRetry: boolean
}

// 分组选项
export interface ApiKeyGroupOption {
  value: string
  label: string
  desc?: string
  ratio?: number
}

// ============================================================================
// API Key Status Configuration
// ============================================================================

export function getApiKeyStatusLabel(code: number): string {
  return getEnumLabel('KeyStatus', code)
}

// ============================================================================
// API Request/Response Types
// ============================================================================

export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data?: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

export interface TokenQo {
  id?: number
  userId?: number
  name?: string
  status?: number
  group?: string
  keyword?: string
  tokenKey?: string
}

export interface PageEntity<T> {
  pageNum: number
  pageSize: number
  entity?: T
}

export interface GetApiKeysParams {
  page?: number
  pageSize?: number
  entity?: TokenQo
}

export interface SearchApiKeysParams {
  keyword?: string
  tokenKey?: string
  page?: number
  pageSize?: number
}

export interface AddTokenRequest {
  name: string
  expiredTime: string | null
  remainQuota: number
  unlimitedQuota: boolean
  modelLimitsEnabled: boolean
  modelLimits: string
  allowIps: string
  group: string
  crossGroupRetry: boolean
}

export interface UpdateTokenRequest {
  id: number
  name: string
  status?: number
  expiredTime?: string | null
  remainQuota: number
  unlimitedQuota: boolean
  modelLimitsEnabled: boolean
  modelLimits: string
  allowIps: string
  group: string
  crossGroupRetry: boolean
}

export interface TokenBatchRequest {
  ids: number[]
}

// ============================================================================
// Dialog Types
// ============================================================================

export type ApiKeysDialogType =
  | 'create'
  | 'update'
  | 'delete'
  | 'batch-delete'
  | 'cc-switch'

