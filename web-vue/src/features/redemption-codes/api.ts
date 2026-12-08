
import request from '@/utils/axios'
import type {
  ApiResponse,
  Redemption,
  GetRedemptionsParams,
  GetRedemptionsResponse,
  CreateRedemptionRequest,
  UpdateRedemptionRequest,
  BatchCreateRedemptionsRequest,
} from './types'

// ============================================================================
// Redemption Codes API Functions
// ============================================================================

/**
 * Get redemption codes list (admin only)
 */
export async function getRedemptions(
  params: GetRedemptionsParams = {}
): Promise<GetRedemptionsResponse> {
  const { page = 1, pageSize = 20, keyword, status } = params
  const reqData = {
    pageNum: page,
    pageSize: pageSize,
    entity: {
      key: keyword,
      name: keyword,
      status
    }
  }
  const res = await request.post('/api/redemption/list', reqData)
  return res
}

/**
 * Get redemption code by id (admin only)
 */
export async function getRedemption(
  id: number
): Promise<ApiResponse<Redemption>> {
  const res = await request.get(`/api/redemption/${id}`)
  return res
}

/**
 * Create redemption codes (admin only)
 */
export async function createRedemption(
  data: CreateRedemptionRequest
): Promise<ApiResponse<string[]>> {
  const res = await request.post('/api/redemption/create', data)
  return res
}

/**
 * Batch create redemption codes (admin only)
 * @deprecated Use createRedemption instead
 */
export async function batchCreateRedemptions(
  data: BatchCreateRedemptionsRequest
): Promise<ApiResponse<{ count: number }>> {
  console.warn('batchCreateRedemptions API is deprecated, use createRedemption instead')
  return { code: 500, message: 'API deprecated, use createRedemption instead' }
}

/**
 * Update redemption code (admin only)
 */
export async function updateRedemption(
  data: UpdateRedemptionRequest
): Promise<ApiResponse> {
  const res = await request.put('/api/redemption/update', data)
  return res
}

/**
 * Delete redemption code (admin only)
 */
export async function deleteRedemption(
  id: number
): Promise<ApiResponse> {
  const res = await request.delete(`/api/redemption/${id}`)
  return res
}

/**
 * Delete invalid redemption codes (admin only)
 */
export async function deleteInvalidRedemptions(): Promise<ApiResponse> {
  const res = await request.delete('/api/redemption/invalid')
  return res
}

/**
 * Redeem a redemption code (for current user)
 */
export async function redeemRedemptionCode(key: string): Promise<ApiResponse> {
  const res = await request.post('/api/redemption/redeem', { key })
  return res
}
