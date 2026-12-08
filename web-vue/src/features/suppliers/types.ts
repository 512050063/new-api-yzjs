// ============================================================================
// Model Suppliers Types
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
 * ModelSupplier entity
 */
export interface ModelSupplier {
  id: number
  name: string
  createdAt?: string
  updatedAt?: string
}

/**
 * Get suppliers params
 */
export interface GetSuppliersParams {
  page?: number
  pageSize?: number
  keyword?: string
}

/**
 * Get suppliers response
 */
export interface GetSuppliersResponse {
  code: number
  message?: string
  data?: {
    records?: ModelSupplier[]
    total?: number
    size?: number
    current?: number
    pages?: number
  }
}

/**
 * Create supplier request
 */
export interface CreateSupplierRequest {
  name: string
}

/**
 * Update supplier request
 */
export interface UpdateSupplierRequest {
  id: number
  name: string
}
