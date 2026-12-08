
import request from '@/utils/axios'
import type {
  ApiKey,
  ApiResponse,
  GetApiKeysParams,
  SearchApiKeysParams,
  AddTokenRequest,
  UpdateTokenRequest,
  PageResult,
  PageEntity,
  TokenQo,
} from './types'

// ============================================================================
// API Key Management
// ============================================================================

// Get paginated API keys list
export async function getApiKeys(
  params: GetApiKeysParams = {}
): Promise<ApiResponse<PageResult<ApiKey>>> {
  const { page = 1, pageSize = 10, entity } = params
  const pageEntity: PageEntity<TokenQo> = {
    pageNum: page,
    pageSize,
    entity: entity || {},
  }
  const res = await request.post(`/api/token/list`, pageEntity)
  return res
}

// Search API keys by keyword or token (with pagination)
export async function searchApiKeys(
  params: SearchApiKeysParams
): Promise<ApiResponse<PageResult<ApiKey>>> {
  const { keyword = '', tokenKey = '', page = 1, pageSize = 10 } = params
  const pageEntity: PageEntity<TokenQo> = {
    pageNum: page,
    pageSize,
    entity: { keyword, tokenKey },
  }
  const res = await request.post(`/api/token/search`, pageEntity)
  return res
}

// Get single API key by ID
export async function getApiKey(id: number): Promise<ApiResponse<ApiKey>> {
  const res = await request.get(`/api/token/${id}`)
  return res
}

// Fetch the real (unmasked) key for a token by ID
export async function fetchTokenKey(
  id: number
): Promise<ApiResponse<{ key: string }>> {
  const res = await request.get(`/api/token/${id}/key`)
  return res
}

// Create a 中转站 API key
export async function createApiKey(
  data: AddTokenRequest
): Promise<ApiResponse<ApiKey>> {
  const res = await request.post('/api/token/create', data)
  return res
}

// Update an existing API key
export async function updateApiKey(
  data: UpdateTokenRequest
): Promise<ApiResponse<ApiKey>> {
  const res = await request.put('/api/token/update', data)
  return res
}

// Delete a single API key
export async function deleteApiKey(id: number): Promise<ApiResponse<void>> {
  const res = await request.delete(`/api/token/${id}`)
  return res
}

// Batch delete multiple API keys
export async function batchDeleteApiKeys(
  ids: number[]
): Promise<ApiResponse<number>> {
  const res = await request.delete('/api/token/batch', { data: { ids } })
  return res
}

// Update API key status (enable/disable)
export async function updateApiKeyStatus(
  id: number,
  status: number
): Promise<ApiResponse<ApiKey>> {
  const res = await request.put('/api/token/status', { id, status })
  return res
}

// Fetch multiple real (unmasked) keys for tokens by IDs
export async function fetchTokenKeysBatch(
  ids: number[]
): Promise<ApiResponse<{ keys: Record<number, string> }>> {
  const res = await request.post('/api/token/batch/keys', { ids })
  return res
}

// ============================================================================
// User Models & Groups
// ============================================================================

// Get user available models
export async function getUserModels(): Promise<ApiResponse<string[]>> {
  const res = await request.get('/api/user/models')
  return res
}

// Get user available groups
export async function getUserGroups(): Promise<ApiResponse<Record<string, { desc?: string; ratio?: number }>>> {
  const res = await request.get('/api/user/self/groups')
  return res
}

// Get system options (for admin)
export async function getSystemOptions(): Promise<ApiResponse<Array<{ key: string; value: string }>>> {
  const res = await request.get('/api/system/options')
  return res
}

// Increase token quota
export async function increaseTokenQuota(
  id: number,
  quota: number
): Promise<ApiResponse<boolean>> {
  const res = await request.put(`/api/token/${id}/quota/increase`, { quota })
  return res
}

// Decrease token quota
export async function decreaseTokenQuota(
  id: number,
  quota: number
): Promise<ApiResponse<boolean>> {
  const res = await request.put(`/api/token/${id}/quota/decrease`, { quota })
  return res
}

// Override token quota
export async function overrideTokenQuota(
  id: number,
  quota: number
): Promise<ApiResponse<boolean>> {
  const res = await request.put(`/api/token/${id}/quota/override`, { quota })
  return res
}

