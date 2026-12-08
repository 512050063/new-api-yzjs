export interface RechargeOrder {
  id: number
  rechargeSn: string
  userId: string
  userName: string
  rechargeMoney: number
  rechargeWay: string
  payStatus: string
  paymentPluginId: string
  receivableNo: string
  payTime: string
  createTime: string
}

import { getEnumLabel } from '@/services/useEnum'

export { getEnumLabel }

export function getPayStatusLabel(code: string | number): string {
  const strCode = String(code).toUpperCase()
  if (strCode === 'PAID' || strCode === '2') return '已支付'
  if (strCode === 'UNPAID' || strCode === '1') return '待支付'
  if (strCode === 'REFUND') return '已退款'
  if (strCode === 'CANCELLED' || strCode === 'CLOSED' || strCode === '3') return '已取消'

  const numCode = Number(code)
  return Number.isNaN(numCode) ? String(code) : getEnumLabel('PayStatus', numCode)
}
