import type { ApiKey, ApiKeyFormValues, AddTokenRequest } from './types'
import { DEFAULT_GROUP } from './types'

// 永不过期的阈值：20年（后端默认设置9999天约27年，这里设20年为阈值来判断）
const NEVER_EXPIRE_THRESHOLD_YEARS = 20

/**
 * 判断是否为永不过期时间
 */
export function isNeverExpire(date: Date | string | null | undefined): boolean {
  if (!date) return false
  const d = date instanceof Date ? date : new Date(date)
  if (isNaN(d.getTime())) return false
  const now = new Date()
  const yearsDiff = d.getFullYear() - now.getFullYear()
  return yearsDiff >= NEVER_EXPIRE_THRESHOLD_YEARS
}

/**
 * 获取永不过期的日期（设置为9999天后，与后端默认逻辑一致）
 */
export function getNeverExpireDate(): Date {
  const d = new Date()
  d.setDate(d.getDate() + 9999)
  d.setHours(23, 59, 59, 0)
  return d
}

// ============================================================================
// 数据转换工具函数
// ============================================================================

/**
 * 解析后端返回的日期字符串或Date对象为Date对象
 * 后端返回格式: yyyy-MM-dd HH:mm:ss (Jackson配置)
 */
function parseBackendDate(value: string | Date | null | undefined): Date | undefined {
  if (!value) return undefined
  if (value instanceof Date) {
    return isNaN(value.getTime()) ? undefined : value
  }
  if (typeof value === 'string') {
    let date = new Date(value)
    if (!isNaN(date.getTime())) {
      return date
    }
    const normalizedValue = value.replace(/-/g, '/').replace('T', ' ')
    date = new Date(normalizedValue)
    if (!isNaN(date.getTime())) {
      return date
    }
  }
  return undefined
}

/**
 * Transform form data to API payload
 */
export function transformFormDataToPayload(data: ApiKeyFormValues): AddTokenRequest {
  let expiredTimeDate: Date
  if (data.neverExpires) {
    expiredTimeDate = getNeverExpireDate()
  } else if (data.expiredTime) {
    expiredTimeDate = data.expiredTime
  } else {
    expiredTimeDate = getNeverExpireDate()
  }

  const year = expiredTimeDate.getFullYear()
  const month = String(expiredTimeDate.getMonth() + 1).padStart(2, '0')
  const day = String(expiredTimeDate.getDate()).padStart(2, '0')
  const hours = String(expiredTimeDate.getHours()).padStart(2, '0')
  const minutes = String(expiredTimeDate.getMinutes()).padStart(2, '0')
  const seconds = String(expiredTimeDate.getSeconds()).padStart(2, '0')
  const expiredTimeStr = year + '-' + month + '-' + day + ' ' + hours + ':' + minutes + ':' + seconds

  return {
    name: data.name,
    remainQuota: data.unlimitedQuota ? 0 : Number(Number(data.remainQuotaDollars).toFixed(2)),
    expiredTime: expiredTimeStr,
    unlimitedQuota: data.unlimitedQuota,
    modelLimitsEnabled: data.modelLimits.length > 0,
    modelLimits: data.modelLimits.join(','),
    allowIps: data.allowIps,
    group: data.group,
    crossGroupRetry: data.group === 'auto' ? !!data.crossGroupRetry : false,
  }
}

/**
 * 转换 API Key 数据为表单默认值
 */
export function transformApiKeyToFormDefaults(apiKey: ApiKey): ApiKeyFormValues {
  const getValue = <T>(val1: T, val2?: T): T => {
    return val1 !== undefined && val1 !== null ? val1 : (val2 as T)
  }

  const expiredTimeVal = getValue(apiKey.expiredTime, apiKey.expired_time)
  let parsedExpiredTime: Date | undefined = undefined
  let neverExpires = true

  if (expiredTimeVal) {
    const parsed = parseBackendDate(expiredTimeVal as string | Date)
    if (parsed) {
      if (isNeverExpire(parsed)) {
        neverExpires = true
        parsedExpiredTime = undefined
      } else {
        neverExpires = false
        parsedExpiredTime = parsed
      }
    }
  }

  return {
    name: apiKey.name,
    remainQuotaDollars: Number(Number(getValue(apiKey.remainQuota, apiKey.remain_quota) || 0).toFixed(2)),
    expiredTime: parsedExpiredTime,
    neverExpires,
    unlimitedQuota: getValue(apiKey.unlimitedQuota, apiKey.unlimited_quota),
    modelLimits:
      getValue(apiKey.modelLimits, apiKey.model_limits)
        ?.split(',')
        .filter(Boolean) || [],
    allowIps: getValue(apiKey.allowIps, apiKey.allow_ips) || '',
    group: apiKey.group || DEFAULT_GROUP,
    crossGroupRetry: !!getValue(apiKey.crossGroupRetry, apiKey.cross_group_retry),
    tokenCount: 1,
  }
}

/**
 * 获取表单默认值
 */
export function getApiKeyFormDefaultValues(
  defaultUseAutoGroup: boolean = false
): ApiKeyFormValues {
  return {
    name: '',
    remainQuotaDollars: 10,
    expiredTime: undefined,
    neverExpires: true,
    unlimitedQuota: true,
    modelLimits: [],
    allowIps: '',
    group: defaultUseAutoGroup ? 'auto' : DEFAULT_GROUP,
    crossGroupRetry: defaultUseAutoGroup,
    tokenCount: 1,
  }
}

// ============================================================================
// 格式化工具函数
// ============================================================================

/**
 * 格式化配额显示
 */
export function formatQuota(quota: number): string {
  if (quota >= 1000000) {
    return (quota / 1000000).toFixed(2) + 'M'
  } else if (quota >= 1000) {
    return (quota / 1000).toFixed(2) + 'K'
  }
  return quota.toString()
}

/**
 * 格式化日期字符串为本地化显示
 */
export function formatTimestampToDate(value: string | Date | null | undefined): string {
  if (!value) return '-'
  const date = value instanceof Date ? value : new Date(value)
  if (isNaN(date.getTime())) return '-'
  if (isNeverExpire(date)) return '永久有效'
  return date.toLocaleString('zh-CN', { hour12: false })
}

/**
 * 设置过期时间快捷选项
 */
export function setExpiryTime(
  months: number,
  days: number,
  hours: number
): { date: Date | undefined; neverExpires: boolean } {
  if (months === 0 && days === 0 && hours === 0) {
    return { date: undefined, neverExpires: true }
  }

  const now = new Date()
  if (months > 0) {
    now.setMonth(now.getMonth() + months)
  }
  if (days > 0) {
    now.setDate(now.getDate() + days)
  }
  if (hours > 0) {
    now.setHours(now.getHours() + hours)
  }
  return { date: now, neverExpires: false }
}

/**
 * 从 API Key 中获取安全的值（兼容两种命名风格）
 */
export function getApiKeyValue<T>(
  apiKey: ApiKey,
  camelKey: keyof ApiKey,
  snakeKey?: keyof ApiKey
): T {
  const val1 = apiKey[camelKey]
  if (val1 !== undefined && val1 !== null) {
    return val1 as T
  }
  if (snakeKey) {
    const val2 = apiKey[snakeKey]
    if (val2 !== undefined && val2 !== null) {
      return val2 as T
    }
  }
  return undefined as T
}

/**
 * 获取配额进度条颜色
 */
export function getQuotaProgressColor(percentage: number): string {
  if (percentage <= 10) return '#f56c6c'
  if (percentage <= 30) return '#e6a23c'
  return '#67c23a'
}
