import request from '@/utils/axios'
import type {
  RedemptionRequest,
  PaymentRequest,
  AmountRequest,
  AffiliateTransferRequest,
  ApiResponse,
  TopupInfoResponse,
  RedemptionResponse,
  AmountResponse,
  PaymentResponse,
  AffiliateCodeResponse,
  AffiliateTransferResponse,
  CompleteOrderRequest,
  CreemPaymentRequest,
  CreemPaymentResponse,
  WaffoPaymentRequest,
  WaffoPaymentResponse,
  WaffoPancakePaymentRequest,
  WaffoPancakePaymentResponse,
  GetTopupsParams,
  CreateTopupParams,
  TopupsResponse,
  CreateTopupResponse,
  TopUp,
  UserWalletData
} from './types'

export function isApiSuccess(response: ApiResponse): boolean {
  return response.success === true || response.message === 'success'
}

export async function getTopupInfo(): Promise<TopupInfoResponse> {
  return { success: true, data: {
    enable_online_topup: false,
    enable_stripe_topup: false,
    pay_methods: [],
    min_topup: 1,
    stripe_min_topup: 1,
    amount_options: [],
    discount: {}
  } }
}

export async function redeemTopupCode(
  payload: RedemptionRequest
): Promise<RedemptionResponse> {
  const res = await request.post('/api/redemption/redeem', payload)
  return res
}

export async function calculateAmount(
  payload: AmountRequest
): Promise<AmountResponse> {
  return { success: true, data: payload.amount }
}

export async function calculateStripeAmount(
  payload: AmountRequest
): Promise<AmountResponse> {
  return { success: true, data: payload.amount }
}

export async function requestPayment(
  payload: PaymentRequest
): Promise<PaymentResponse> {
  return { success: false, message: '暂不支持' }
}

export async function requestStripePayment(
  payload: PaymentRequest
): Promise<ApiResponse> {
  return { success: false, message: '暂不支持' }
}

export async function requestCreemPayment(
  payload: CreemPaymentRequest
): Promise<CreemPaymentResponse> {
  return { success: false, message: '暂不支持' }
}

export async function requestWaffoPayment(
  payload: WaffoPaymentRequest
): Promise<WaffoPaymentResponse> {
  return { success: false, message: '暂不支持' }
}

export async function calculateWaffoPancakeAmount(
  payload: AmountRequest
): Promise<AmountResponse> {
  return { success: true, data: payload.amount }
}

export async function requestWaffoPancakePayment(
  payload: WaffoPancakePaymentRequest
): Promise<WaffoPancakePaymentResponse> {
  return { success: false, message: '暂不支持' }
}

export async function getAffiliateCode(): Promise<AffiliateCodeResponse> {
  const userRes = await getCurrentUser()
  if (userRes.success && userRes.data?.id) {
    const res = await request.get(`/api/user/${userRes.data.id}/aff-code`)
    if (isApiSuccess(res)) {
      return { success: true, data: { code: res.data } }
    }
  }
  return { success: false, message: '获取邀请码失败' }
}

export async function transferAffiliateQuota(
  payload: AffiliateTransferRequest
): Promise<AffiliateTransferResponse> {
  const userRes = await getCurrentUser()
  if (userRes.success && userRes.data?.id) {
    const res = await request.post(`/api/user/${userRes.data.id}/transfer-aff-quota`, payload)
    return res
  }
  return { success: false, message: '获取用户信息失败' }
}

export async function getUserBillingHistory(
  page: number,
  pageSize: number,
  keyword?: string
): Promise<ApiResponse<unknown>> {
  const userRes = await getCurrentUser()
  if (userRes.success && userRes.data?.id) {
    const res = await request.post('/buyer/recharge/page', {
      pageNum: page,
      pageSize,
      entity: {
        userId: String(userRes.data.id),
        rechargeSn: keyword || undefined,
      }
    })
    return res
  }
  return { success: false, message: '获取用户信息失败' }
}

export async function getAllBillingHistory(
  page: number,
  pageSize: number,
  keyword?: string
): Promise<ApiResponse<unknown>> {
  const res = await request.post('/buyer/recharge/page', {
    pageNum: page,
    pageSize,
    entity: {
      rechargeSn: keyword || undefined,
    }
  })
  return res
}

export async function completeOrder(
  payload: CompleteOrderRequest
): Promise<ApiResponse> {
  return { success: false, message: '暂不支持' }
}

export async function getUserTopups(
  params: GetTopupsParams = {}
): Promise<TopupsResponse> {
  const userRes = await getCurrentUser()
  if (userRes.success && userRes.data?.id) {
    const res = await request.post('/api/topup/list', {
      pageNum: params.page || 1,
      pageSize: params.pageSize || 10,
      entity: {
        userId: userRes.data.id
      }
    })
    return res
  }
  return { success: false, message: '获取用户信息失败' } as TopupsResponse
}

export async function createTopup(
  params: CreateTopupParams
): Promise<CreateTopupResponse> {
  const res = await request.post('/api/topup/create', params)
  return res
}

export async function getAllTopups(
  params: GetTopupsParams = {}
): Promise<TopupsResponse> {
  const res = await request.post('/api/topup/list', {
    pageNum: params.page || 1,
    pageSize: params.pageSize || 10,
    entity: {}
  })
  return res
}

export async function getTopupById(id: number): Promise<ApiResponse<TopUp>> {
  const res = await request.get(`/api/topup/${id}`)
  return res
}

export async function manualCompleteTopup(tradeNo: string): Promise<ApiResponse> {
  return { success: false, message: '暂不支持' }
}

export async function getCurrentUser(): Promise<ApiResponse<UserWalletData>> {
  const res = await request.get('/api/user/current')
  return res
}

// ============================================================================
// 充值订单支付流程 API
// ============================================================================

export interface CreateRechargeResponse {
  success: boolean
  data?: {
    id: number
    rechargeSn: string
    userId: string
    userName: string
    rechargeMoney: number
    rechargeWay: string
    payStatus: string
    payTime: string
    createTime: string
  }
  message: string
}

export interface CashierPayRequest {
  orderType: string
  sn: string
  clientType: string
}

export interface CashierPayResponse {
  success: boolean
  code: number
  message: string
  data: string
}

export interface PaymentResultResponse {
  success: boolean
  code: number
  message: string
  data: boolean
}

/**
 * 创建充值订单
 * @param price 充值金额
 */
export async function createRechargeOrder(price: number): Promise<CreateRechargeResponse> {
  const res = await request.post('/buyer/recharge', null, { params: { price } })
  return res
}

/**
 * 调用收银台支付
 * @param paymentMethod 支付方式：WECHAT / ALIPAY
 * @param paymentClient 客户端类型：NATIVE（扫码）/ H5 / JSAPI 等
 * @param params 支付参数
 */
export async function cashierPay(
  paymentMethod: string,
  paymentClient: string,
  params: CashierPayRequest
): Promise<CashierPayResponse> {
  const res = await request.post(
    `/api/payment/cashier/pay/${paymentMethod}/${paymentClient}`,
    params
  )
  return res
}

/**
 * 查询支付结果
 * @param orderType 订单类型：RECHARGE
 * @param sn 订单号
 */
export async function queryPaymentResult(
  orderType: string,
  sn: string
): Promise<PaymentResultResponse> {
  const res = await request.get('/api/payment/cashier/result', {
    params: { orderType, sn }
  })
  return res
}
