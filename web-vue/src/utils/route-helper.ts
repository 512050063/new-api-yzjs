/**
 * 路由有效性校验。
 * 后端菜单表可能配置前端尚未实现的 URL，点击后会落到 /404。
 * 在菜单渲染、标签页恢复时使用本校验过滤掉失效路径。
 */

// 动态匹配的前缀：这些路径段的后续部分是有效路由
const VALID_PREFIXES = [
  '/app/dashboard',
  '/app/usage-logs',
  '/app/payment-settings',
]

// 精确匹配的完整路径
const VALID_PATHS = new Set([
  '/app',
  '/app/dashboard',
  '/app/playground',
  '/app/creation-tool',
  '/app/keys',
  '/app/tokens',
  '/app/wallet',
  '/app/profile',
  '/app/channels',
  '/app/tiered-pricing',
  '/app/official-pricing',
  '/app/price-sync',
  '/app/strategy-statistics',
  '/app/channel-tiered-pricing',
  '/app/users',
  '/app/roles',
  '/app/menus',
  '/app/suppliers',
  '/app/redemption-codes',
  '/app/recharge-orders',
])

export function isValidAppRoute(path: unknown): path is string {
  if (typeof path !== 'string' || !path.startsWith('/app')) return false
  // 去掉 query / hash 后判断
  const clean = path.split('?')[0].split('#')[0]
  if (VALID_PATHS.has(clean)) return true
  return VALID_PREFIXES.some((prefix) => clean === prefix || clean.startsWith(prefix + '/'))
}
