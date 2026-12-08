import request from '@/utils/axios'
import type { RechargeOrder } from './types'

export interface RechargePageParams {
  pageNum: number
  pageSize: number
  entity?: Partial<RechargeOrder>
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface ApiResponse<T = any> {
  code: number
  data: T
  message: string
}

export function getRechargeOrders(params: RechargePageParams): Promise<ApiResponse<PageResult<RechargeOrder>>> {
  return request.post('/buyer/recharge/page', params)
}

export function refundOrder(id: number, reason: string): Promise<ApiResponse<any>> {
  return request.get('/api/payment/cashierRefund/refund', { params: { id, reason } })
}

export interface RefundLogPageParams {
  pageNum: number
  pageSize: number
  entity?: {
    orderSn?: string
    userId?: string
  }
}

export function getRefundLogs(params: RefundLogPageParams): Promise<ApiResponse<PageResult<any>>> {
  return request.post('/api/payment/cashierRefund/page', params)
}
