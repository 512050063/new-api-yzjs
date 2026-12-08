// ============================================================================
// Number Formatting
// ============================================================================

function currentLocale(): string {
  return 'zh-CN'
}

export function formatNumber(value: number | null | undefined): string {
  if (value == null || Number.isNaN(value as number)) return '-'
  return Intl.NumberFormat(currentLocale(), { maximumFractionDigits: 2 }).format(
    value as number
  )
}

export function formatQuota(quota: number): string {
  if (quota == null || Number.isNaN(quota)) return '-'
  if (quota >= 1000000) {
    return (quota / 1000000).toFixed(2) + 'M'
  }
  if (quota >= 1000) {
    return (quota / 1000).toFixed(2) + 'K'
  }
  // 小于 1000 也统一保留 2 位小数，保证和看板图表/tooltip 的金额口径一致
  return Number(quota).toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

export function safeDivide(a: number, b: number): number {
  if (b === 0) return 0
  return a / b
}

export function formatYuanAmount(value: number | null | undefined): string {
  if (value == null || Number.isNaN(value)) return '--'
  const locale = currentLocale()
  const amount = Intl.NumberFormat(locale, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(Number(value))
  return locale === 'en-US' ? `CNY ${amount}` : `¥${amount} 元`
}

export function formatRawYuanAmount(value: number | null | undefined): string {
  if (value == null || Number.isNaN(value)) return '--'
  const locale = currentLocale()
  const amount = Intl.NumberFormat(locale, {
    minimumFractionDigits: 8,
    maximumFractionDigits: 8,
    useGrouping: false
  }).format(value)
  return locale === 'en-US' ? `CNY ${amount}` : `${amount} 元`
}

export function formatDateTimeFromSeconds(value: number | null | undefined): string {
  if (value == null || Number.isNaN(value)) return '-'
  return new Date(value * 1000).toLocaleString(currentLocale(), { hour12: false })
}

export function formatUserRole(role: number | null | undefined): string {
  if (role === 100) return '超级管理员'
  if (role === 10) return '管理员'
  if (role === 1) return '普通用户'
  return '未知'
}

export function formatUserStatus(status: number | null | undefined): string {
  if (status === 1) return '启用'
  if (status === 2) return '禁用'
  return '未知'
}

export function formatDateTimeForApi(date: Date | null | undefined): string | undefined {
  if (!date || !(date instanceof Date) || isNaN(date.getTime())) {
    return undefined
  }
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

export function formatDateTimeString(value: string | null | undefined): string {
  if (!value || typeof value !== 'string') return '-'
  const date = new Date(value)
  if (isNaN(date.getTime())) return '-'
  return date.toLocaleString(currentLocale(), { hour12: false })
}
