
// ============================================================================
// Wallet Type Definitions
// ============================================================================

/**
 * Generic API response
 */
export interface ApiResponse<T = unknown> {
  success?: boolean
  message?: string
  data?: T
}

/**
 * Creem product configuration
 */
export interface CreemProduct {
  name: string
  productId: string
  price: number
  quota: number
  currency: 'USD' | 'EUR'
}

/**
 * Payment method configuration
 */
export interface PaymentMethod {
  name: string
  type: string
  color?: string
  min_topup?: number
  icon?: string
}

/**
 * Waffo payment method configuration
 */
export interface WaffoPayMethod {
  name: string
  icon?: string
  payMethodType?: string
  payMethodName?: string
}

/**
 * Topup configuration information
 */
export interface TopupInfo {
  enable_online_topup: boolean
  enable_stripe_topup: boolean
  pay_methods: PaymentMethod[]
  min_topup: number
  stripe_min_topup: number
  amount_options: number[]
  discount: Record<number, number>
  topup_link?: string
  enable_creem_topup?: boolean
  creem_products?: CreemProduct[]
  enable_waffo_topup?: boolean
  waffo_pay_methods?: WaffoPayMethod[]
  waffo_min_topup?: number
  enable_waffo_pancake_topup?: boolean
  waffo_pancake_min_topup?: number
}

/**
 * Preset amount option with optional discount
 */
export interface PresetAmount {
  value: number
  discount?: number
}

/**
 * Redemption request
 */
export interface RedemptionRequest {
  key: string
}

/**
 * Payment request parameters
 */
export interface PaymentRequest {
  amount: number
  payment_method: string
}

/**
 * Waffo payment request parameters
 */
export interface WaffoPaymentRequest {
  amount: number
  pay_method_index?: number
}

/**
 * Waffo Pancake payment request parameters
 */
export interface WaffoPancakePaymentRequest {
  amount: number
}

/**
 * Amount calculation request
 */
export interface AmountRequest {
  amount: number
}

/**
 * Affiliate transfer request
 */
export interface AffiliateTransferRequest {
  quota: number
}

/**
 * User wallet data
 */
export interface UserWalletData {
  id: number
  username: string
  displayName?: string
  quota: number
  usedQuota: number
  requestCount: number
  affQuota: number
  affHistoryQuota: number
  affCount: number
  group: string
  affCode?: string
  inviterId?: number
}

/**
 * Topup record status
 */
export type TopupStatus = 'success' | 'pending' | 'expired'

/**
 * Topup billing record.
 *
 * New wallet billing history is backed by token_recharge, while the legacy
 * top_ups shape remains optional for old callers.
 */
export interface TopupRecord {
  id: number
  userId?: string
  userName?: string
  rechargeSn?: string
  rechargeMoney?: number
  rechargeWay?: string
  payStatus?: string
  paymentPluginId?: string
  receivableNo?: string
  payTime?: string | string
  createTime?: string | string
  createdAt?: string
  updatedAt?: string
  user_id?: number
  amount?: number
  money?: number
  trade_no?: string
  payment_method?: string
  payment_provider?: string
  create_time?: string
  complete_time?: string
  status?: TopupStatus
}

/**
 * TopUp entity (same as TopupRecord for compatibility)
 */
export interface TopUp extends TopupRecord {}

/**
 * Page result generic type
 */
export interface PageResult<T> {
  items: T[]
  total: number
  page: number
  pageSize: number
  totalPages: number
}

/**
 * Get topups request parameters
 */
export interface GetTopupsParams {
  page?: number
  pageSize?: number
  keyword?: string
}

/**
 * Create topup request parameters
 */
export interface CreateTopupParams {
  amount: number
  money: number
  paymentMethod?: string
  paymentProvider?: string
}

/**
 * Topup info response (with page result)
 */
export interface TopupsResponse {
  success: boolean
  message?: string
  data?: PageResult<TopUp>
}

/**
 * Create topup response
 */
export interface CreateTopupResponse {
  success: boolean
  message?: string
  data?: TopUp
}

/**
 * Complete order request (admin)
 */
export interface CompleteOrderRequest {
  trade_no: string
}

/**
 * Billing history response
 */
export interface BillingHistoryResponse {
  items: TopupRecord[]
  total: number
}

/**
 * Redemption response
 */
export interface RedemptionResponse {
  success: boolean
  message?: string
  data?: unknown
}

/**
 * Amount response
 */
export interface AmountResponse {
  success: boolean
  message?: string
  data?: unknown
}

/**
 * Payment response
 */
export interface PaymentResponse {
  success: boolean
  message?: string
  data?: { url?: string; [key: string]: unknown }
  url?: string
}

/**
 * Affiliate code response
 */
export interface AffiliateCodeResponse {
  success: boolean
  message?: string
  data?: { code?: string; [key: string]: unknown }
}

/**
 * Affiliate transfer response
 */
export interface AffiliateTransferResponse {
  success: boolean
  message?: string
  data?: unknown
}

/**
 * Creem payment request
 */
export interface CreemPaymentRequest {
  product_id: string
  payment_method: 'creem'
}

/**
 * Creem payment response
 */
export interface CreemPaymentResponse {
  success: boolean
  message?: string
  data?: { checkout_url?: string }
}

/**
 * Waffo payment response
 */
export interface WaffoPaymentResponse {
  success: boolean
  message?: string
  data?: { payment_url?: string } | string
}

/**
 * Waffo Pancake payment response
 */
export interface WaffoPancakePaymentResponse {
  success: boolean
  message?: string
  data?: {
    checkout_url?: string
    session_id?: string
    expires_at?: number | string
    order_id?: string
  } | string
}

/**
 * Topup info response
 */
export interface TopupInfoResponse {
  success: boolean
  message?: string
  data?: TopupInfo
}
