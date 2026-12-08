import request from '@/utils/axios'
import type { StrategyStatisticsVo, ApiResponse, PageResult } from './types'

export function isApiSuccess(response: ApiResponse): boolean {
  return (
    response.code === 200 ||
    response.success === true ||
    response.message === 'success' ||
    response.message === 'Success'
  )
}

export async function getStrategyStatistics(params?: {
  modelId?: string
  strategyEnum?: string
  page?: number
  pageSize?: number
}): Promise<ApiResponse<PageResult<StrategyStatisticsVo>>> {
  const res = await request.get('/api/strategy-statistics', {
    params: {
      modelId: params?.modelId || undefined,
      strategyEnum: params?.strategyEnum || undefined,
      page: params?.page || 1,
      pageSize: params?.pageSize || 10,
    },
  })
  return res
}

export async function getStrategyStatisticsModelIds(): Promise<ApiResponse<string[]>> {
  const res = await request.get('/api/strategy-statistics/model-ids')
  return res
}
