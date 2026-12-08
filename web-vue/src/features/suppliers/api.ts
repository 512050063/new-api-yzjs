import request from '@/utils/axios'
import type {
  ApiResponse,
  GetSuppliersParams,
  GetSuppliersResponse,
  CreateSupplierRequest,
  UpdateSupplierRequest,
  ModelSupplier,
} from './types'

// ============================================================================
// Model Suppliers API Functions
// ============================================================================

/**
 * Get suppliers list (paginated)
 */
export async function getSuppliers(
  params: GetSuppliersParams = {}
): Promise<GetSuppliersResponse> {
  const { page = 1, pageSize = 20, keyword } = params
  const reqData = {
    pageNum: page,
    pageSize: pageSize,
    entity: {
      name: keyword || undefined,
    }
  }
  const res = await request.post('/api/supplier/list', reqData)
  return res
}

/**
 * Get supplier by id
 */
export async function getSupplier(
  id: number
): Promise<ApiResponse<ModelSupplier>> {
  const res = await request.get(`/api/supplier/${id}`)
  return res
}

/**
 * Create supplier
 */
export async function createSupplier(
  data: CreateSupplierRequest
): Promise<ApiResponse> {
  const res = await request.post('/api/supplier/create', data)
  return res
}

/**
 * Update supplier
 */
export async function updateSupplier(
  data: UpdateSupplierRequest
): Promise<ApiResponse> {
  const res = await request.put('/api/supplier/update', data)
  return res
}

/**
 * Delete supplier
 */
export async function deleteSupplier(
  id: number
): Promise<ApiResponse> {
  const res = await request.delete(`/api/supplier/${id}`)
  return res
}
