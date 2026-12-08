export interface StrategyStatisticsVo {
  id: number
  modelId: string
  strategyEnum: string       // cost_first | latency_first | smart
  priorityOrder: number
  channelId: number
  avgLatency: number | null   // ms
  channelCost: number | null  // 平均实际成本(元/次)
  callCount: number | null
  createdAt: string | null
  updatedAt: string | null
}

export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  size?: number
  current?: number
  pages?: number
}
