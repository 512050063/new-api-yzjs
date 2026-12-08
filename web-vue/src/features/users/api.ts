
import request from '@/utils/axios'
import type {
  User,
  GetUsersParams,
  GetUsersResponse,
  SearchUsersParams,
  UserFormData,
  ManageUserAction,
  ManageUserQuotaPayload,
  ApiResponse,
  OAuthBinding,
  CreateUserRequest,
  UpdateUserRequest,
  QuotaManageRequest,
  BatchQuotaRequest,
} from './types'

// ============================================================================
// User Management APIs
// ============================================================================

/**
 * Get paginated users list
 */
export async function getUsers(
  params: GetUsersParams = {}
): Promise<GetUsersResponse> {
  const { page = 1, pageSize = 10, keyword, groupName } = params
  const reqData = {
    pageNum: page,
    pageSize: pageSize,
    entity: {
      username: keyword,
      displayName: keyword,
      group: groupName
    }
  }
  const res = await request.post('/api/user/list', reqData)
  return res
}

/**
 * Search users by keyword or group
 */
export async function searchUsers(
  params: SearchUsersParams
): Promise<GetUsersResponse> {
  const { keyword = '', group = '', page = 1, pageSize = 10 } = params
  const reqData = {
    pageNum: page,
    pageSize: pageSize,
    entity: {
      username: keyword,
      displayName: keyword,
      group: group
    }
  }
  const res = await request.post('/api/user/list', reqData)
  return res
}

/**
 * Get single user by ID
 */
export async function getUser(id: number): Promise<ApiResponse<User>> {
  const res = await request.get(`/api/user/${id}`)
  return res
}

/**
 * Create a new user
 */
export async function createUser(
  data: CreateUserRequest
): Promise<ApiResponse<void>> {
  const res = await request.post('/api/user/admin/create', data)
  return res
}

/**
 * Update an existing user
 */
export async function updateUser(
  data: UpdateUserRequest
): Promise<ApiResponse<void>> {
  const res = await request.put('/api/user/update', data)
  return res
}

/**
 * Delete a single user (hard delete)
 */
export async function deleteUser(id: number): Promise<ApiResponse<void>> {
  const res = await request.delete(`/api/user/${id}`)
  return res
}

/**
 * Manage user status (enable/disable)
 */
export async function manageUserStatus(
  id: number,
  action: 'enable' | 'disable'
): Promise<ApiResponse<void>> {
  const status = action === 'enable' ? 1 : 2
  const res = await request.put(`/api/user/${id}/status`, { status })
  return res
}

/**
 * Manage user quota
 * @deprecated 后端接口已更新，请使用 adjustQuota 或 overrideQuota
 */
export async function manageUserQuota(
  data: QuotaManageRequest
): Promise<ApiResponse<void>> {
  console.warn('manageUserQuota API is deprecated')
  return { code: 500, message: 'API deprecated, use adjustQuota or overrideQuota' }
}

/**
 * Adjust user quota (add/subtract)
 */
export async function adjustQuota(
  id: number,
  quota: number
): Promise<ApiResponse<void>> {
  const res = await request.put(`/api/user/${id}/quota/adjust`, { quota })
  return res
}

/**
 * Override user quota
 */
export async function overrideQuota(
  id: number,
  quota: number
): Promise<ApiResponse<void>> {
  const res = await request.put(`/api/user/${id}/quota/override`, { quota })
  return res
}

/**
 * Batch manage user quota
 * @deprecated 后端接口已更新，请使用 batchAdjustQuota 或 batchOverrideQuota
 */
export async function batchManageQuota(
  data: BatchQuotaRequest
): Promise<ApiResponse<void>> {
  console.warn('batchManageQuota API is deprecated')
  return { code: 500, message: 'API deprecated, use batchAdjustQuota or batchOverrideQuota' }
}

/**
 * Batch adjust user quota (add/subtract)
 */
export async function batchAdjustQuota(
  ids: number[],
  quota: number
): Promise<ApiResponse<void>> {
  const res = await request.put(`/api/user/batch/quota/adjust`, { ids, quota })
  return res
}

/**
 * Batch override user quota
 */
export async function batchOverrideQuota(
  ids: number[],
  quota: number
): Promise<ApiResponse<void>> {
  const res = await request.put(`/api/user/batch/quota/override`, { ids, quota })
  return res
}

/**
 * Manage user (promote, demote, enable, disable, delete)
 * @deprecated Use specific APIs like manageUserStatus instead
 */
export async function manageUser(
  id: number,
  action: ManageUserAction
): Promise<ApiResponse<Partial<User>>> {
  console.warn('manageUser API is deprecated and not available')
  return { code: 500, message: 'API deprecated, use specific APIs' }
}

/**
 * Adjust user quota atomically (add/subtract/override)
 * @deprecated Use adjustQuota or overrideQuota instead
 */
export async function adjustUserQuota(
  payload: ManageUserQuotaPayload
): Promise<ApiResponse<Partial<User>>> {
  console.warn('adjustUserQuota API is deprecated')
  return { code: 500, message: 'API deprecated, use adjustQuota or overrideQuota' }
}

/**
 * Reset user's Passkey registration
 */
export async function resetUserPasskey(id: number): Promise<ApiResponse> {
  console.warn('resetUserPasskey API is deprecated and not available')
  return { code: 500, message: 'API not available' }
}

/**
 * Reset user's Two-Factor Authentication setup
 */
export async function resetUserTwoFA(id: number): Promise<ApiResponse> {
  console.warn('resetUserTwoFA API is deprecated and not available')
  return { code: 500, message: 'API not available' }
}

/**
 * Get all available groups
 */
export async function getGroups(): Promise<ApiResponse<string[]>> {
  console.warn('getGroups API is deprecated and not available')
  return { code: 500, message: 'API not available' }
}

// ============================================================================
// Admin Binding Management APIs
// ============================================================================

/**
 * @deprecated
 */
export async function getUserOAuthBindings(
  userId: number
): Promise<ApiResponse<OAuthBinding[]>> {
  console.warn('getUserOAuthBindings API is deprecated')
  const res = await request.get(`/api/user/${userId}/oauth/bindings`)
  return res
}

/**
 * @deprecated
 */
export async function adminClearUserBinding(
  userId: number,
  bindingType: string
): Promise<ApiResponse> {
  console.warn('adminClearUserBinding API is deprecated')
  const res = await request.delete(`/api/user/${userId}/bindings/${bindingType}`)
  return res
}

/**
 * @deprecated
 */
export async function clearUserBuiltinBinding(
  userId: number,
  bindingType: string
): Promise<ApiResponse> {
  return adminClearUserBinding(userId, bindingType)
}

/**
 * @deprecated
 */
export async function adminUnbindCustomOAuth(
  userId: number,
  providerId: string
): Promise<ApiResponse> {
  console.warn('adminUnbindCustomOAuth API is deprecated')
  const res = await request.delete(
    `/api/user/${userId}/oauth/bindings/${providerId}`
  )
  return res
}

/**
 * @deprecated
 */
export async function unbindUserOAuthBinding(
  userId: number,
  providerId: string
): Promise<ApiResponse> {
  return adminUnbindCustomOAuth(userId, providerId)
}
