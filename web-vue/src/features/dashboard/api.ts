import request from '@/utils/axios'
import type {
  ApiResponse,
  DashboardStats,
  SystemStatus,
  QuotaDataItem,
  QuotaDataResponse,
  UptimeStatusResponse,
  ApiResult,
  OverviewData,
  ModelsData,
  UserAnalysisData,
  AdminDashboardQuery,
  AdminOverviewData,
  AdminModelsData,
  AdminUsersData,
  DashboardPageResult,
  AdminRecentCallRow,
  AdminModelRow,
  AdminUserRow
} from './types'

// ============================================================================
// Dashboard APIs
// ============================================================================

/**
 * @deprecated API not available
 */
export async function getDashboardStats(): Promise<ApiResponse<DashboardStats>> {
  console.warn('getDashboardStats API is deprecated and not available')
  return { success: false, message: 'API not available', data: {} as DashboardStats }
}

/**
 * @deprecated API not available
 */
export async function getSystemStatus(): Promise<ApiResponse<SystemStatus>> {
  console.warn('getSystemStatus API is deprecated and not available')
  return { success: false, message: 'API not available', data: {} as SystemStatus }
}

/**
 * Get user quota data within a time range
 * Admin users get all users' data by default
 */
export async function getUserQuotaDates(params: {
  start_timestamp: number
  end_timestamp: number
  default_time?: string
  username?: string
}, isAdmin = false): Promise<QuotaDataResponse> {
  const endpoint = isAdmin ? '/api/data' : '/api/data/self'
  const { data } = await request.get<QuotaDataResponse>(endpoint, { params })
  return data
}

/**
 * Get quota data grouped by user (admin only)
 */
export async function getUserQuotaDataByUsers(params: {
  start_timestamp: number
  end_timestamp: number
}): Promise<QuotaDataResponse> {
  const { data } = await request.get<QuotaDataResponse>('/api/data/users', { params })
  return data
}

/**
 * @deprecated API not available
 */
export async function getUptimeStatus(): Promise<UptimeStatusResponse> {
  console.warn('getUptimeStatus API is deprecated and not available')
  return { success: false, message: 'API not available' } as unknown as UptimeStatusResponse
}

// ============================================================================
// 数据看板新 API
// ============================================================================

/**
 * 获取当前用户概览汇总
 */
export async function getDashboardOverview(params?: {
  startTime?: string
  endTime?: string
}): Promise<ApiResult<OverviewData>> {
  return await request.get<unknown, ApiResult<OverviewData>>('/api/dashboard/self/overview', { params })
}

/**
 * 获取当前用户模型分析
 */
export async function getDashboardModels(params?: {
  startTime?: string
  endTime?: string
  modelName?: string
  page?: number
  size?: number
}): Promise<ApiResult<ModelsData>> {
  return await request.get<unknown, ApiResult<ModelsData>>('/api/dashboard/self/models', { params })
}

/**
 * 获取当前用户自身分析
 */
export async function getDashboardUserAnalysis(params?: {
  startTime?: string
  endTime?: string
}): Promise<ApiResult<UserAnalysisData>> {
  return await request.get<unknown, ApiResult<UserAnalysisData>>('/api/dashboard/self/user-analysis', { params })
}

// ============================================================================
// 超级管理员数据看板 API
// ============================================================================

export function getAdminDashboardOverview(params?: AdminDashboardQuery): Promise<ApiResult<AdminOverviewData>> {
  return request.get<unknown, ApiResult<AdminOverviewData>>('/api/dashboard/admin/overview', { params })
}

export function getAdminDashboardModels(params?: AdminDashboardQuery): Promise<ApiResult<AdminModelsData>> {
  return request.get<unknown, ApiResult<AdminModelsData>>('/api/dashboard/admin/models', { params })
}

export function getAdminDashboardUsers(params?: AdminDashboardQuery): Promise<ApiResult<AdminUsersData>> {
  return request.get<unknown, ApiResult<AdminUsersData>>('/api/dashboard/admin/users', { params })
}

export function getAdminOverviewRecentCalls(params?: AdminDashboardQuery): Promise<ApiResult<DashboardPageResult<AdminRecentCallRow>>> {
  return request.get<unknown, ApiResult<DashboardPageResult<AdminRecentCallRow>>>('/api/dashboard/admin/overview/recent-calls', { params })
}

export function getAdminOverviewTopModels(params?: AdminDashboardQuery): Promise<ApiResult<DashboardPageResult<AdminModelRow>>> {
  return request.get<unknown, ApiResult<DashboardPageResult<AdminModelRow>>>('/api/dashboard/admin/overview/top-models', { params })
}

export function getAdminOverviewTopUsers(params?: AdminDashboardQuery): Promise<ApiResult<DashboardPageResult<AdminUserRow>>> {
  return request.get<unknown, ApiResult<DashboardPageResult<AdminUserRow>>>('/api/dashboard/admin/overview/top-users', { params })
}

export function getAdminModelDetails(params?: AdminDashboardQuery): Promise<ApiResult<DashboardPageResult<AdminModelRow>>> {
  return request.get<unknown, ApiResult<DashboardPageResult<AdminModelRow>>>('/api/dashboard/admin/models/details', { params })
}

export function getAdminUserDistribution(params?: AdminDashboardQuery): Promise<ApiResult<DashboardPageResult<AdminUserRow>>> {
  return request.get<unknown, ApiResult<DashboardPageResult<AdminUserRow>>>('/api/dashboard/admin/users/distribution', { params })
}

export function getAdminUserRanking(params?: AdminDashboardQuery): Promise<ApiResult<DashboardPageResult<AdminUserRow>>> {
  return request.get<unknown, ApiResult<DashboardPageResult<AdminUserRow>>>('/api/dashboard/admin/users/ranking', { params })
}
