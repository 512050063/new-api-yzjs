
import { getEnumLabel } from '@/services/useEnum'

// ============================================================================
// Constants
// ============================================================================

export function getRedemptionStatusLabel(code: number): string {
  return getEnumLabel('RedemptionStatus', code)
}

// ============================================================================
// Redemption Codes Types
// ============================================================================

/**
 * Generic API response
 */
export interface ApiResponse<T = unknown> {
  code: number
  message?: string
  data?: T
}

/**
 * Redemption entity
 */
export interface Redemption {
  id: number
  userId?: number
  key: string
  status: number
  name: string
  quota: number
  createdTime: number
  redeemedTime?: number
  usedUserId?: number
  expiredTime?: number
}

/**
 * Get redemption codes params
 */
export interface GetRedemptionsParams {
  page?: number
  pageSize?: number
  p?: number
  page_size?: number
  keyword?: string
  status?: number
}

/**
 * Get redemption codes response
 */
export interface GetRedemptionsResponse {
  code: number
  message?: string
  data?: {
    records?: Redemption[]
    total?: number
    size?: number
    current?: number
    pages?: number
  }
}

/**
 * Create redemption code request
 */
export interface CreateRedemptionRequest {
  name: string
  quota: number
  key?: string
  expiredTime?: number
  count?: number
}

/**
 * Batch create redemption codes request
 */
export interface BatchCreateRedemptionsRequest {
  name: string
  quota: number
  count: number
  expiredTime?: number
}

/**
 * Update redemption code request
 */
export interface UpdateRedemptionRequest {
  id: number
  name?: string
  quota?: number
  expiredTime?: number
}
