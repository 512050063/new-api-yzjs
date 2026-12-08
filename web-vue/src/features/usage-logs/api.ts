
import request from '@/utils/axios'
import type {
  ApiResponse,
  GetLogsParams,
  GetLogsResponse,
  GetLogStatsParams,
  GetLogStatsResponse,
  SummarizedLogsResponse,
  ExportLogsParams,
  GetTaskLogsParams,
  GetTaskLogsResponse,
  TaskLog,
  GetMidjourneyLogsParams,
  GetMidjourneyLogsResponse,
  UserInfo,
} from './types'

// ============================================================================
// Usage Logs API Functions
// ============================================================================

/**
 * Check if API response is successful
 */
export function isApiSuccess(response: ApiResponse): boolean {
  return response.code === 200 || response.success === true || response.message?.toLowerCase() === 'success'
}

/**
 * Normalize params from snake_case to camelCase for 中转站 API
 */
function normalizeLogParams(params: GetLogsParams | GetLogStatsParams | ExportLogsParams): Record<string, any> {
  const normalized: Record<string, any> = {}

  // Page params - prefer camelCase, fall back to snake_case
  if ('page' in params && params.page !== undefined) normalized.page = params.page
  else if ('p' in params && params.p !== undefined) normalized.page = params.p

  if ('pageSize' in params && params.pageSize !== undefined) normalized.pageSize = params.pageSize
  else if ('page_size' in params && params.page_size !== undefined) normalized.pageSize = params.page_size

  // Other params - prefer camelCase, fall back to snake_case
  if (params.type !== undefined) normalized.type = params.type

  if ('modelName' in params && params.modelName) normalized.modelName = params.modelName
  else if ('model_name' in params && params.model_name) normalized.modelName = params.model_name

  if ('tokenName' in params && params.tokenName) normalized.tokenName = params.tokenName
  else if ('token_name' in params && params.token_name) normalized.tokenName = params.token_name
  else if ('token' in params && params.token) normalized.tokenName = params.token

  if ('startTimestamp' in params && params.startTimestamp !== undefined) normalized.startTimestamp = params.startTimestamp
  else if ('start_timestamp' in params && params.start_timestamp !== undefined) normalized.startTimestamp = params.start_timestamp

  if ('endTimestamp' in params && params.endTimestamp !== undefined) normalized.endTimestamp = params.endTimestamp
  else if ('end_timestamp' in params && params.end_timestamp !== undefined) normalized.endTimestamp = params.end_timestamp

  if ('group' in params && params.group) normalized.group = params.group

  if ('requestId' in params && params.requestId) normalized.requestId = params.requestId
  else if ('request_id' in params && params.request_id) normalized.requestId = params.request_id

  // Admin-only params
  if ('username' in params && params.username) normalized.username = params.username
  if ('channel' in params && params.channel !== undefined) normalized.channelId = params.channel

  return normalized
}

function toLogEntity(normalized: Record<string, any>): Record<string, any> {
  const { page, pageSize, ...entity } = normalized
  return Object.fromEntries(
    Object.entries(entity).filter(([, value]) => value !== undefined && value !== null && value !== '')
  )
}

function appendSearchParams(searchParams: URLSearchParams, entity: Record<string, any>): void {
  Object.entries(entity).forEach(([key, value]) => {
    searchParams.append(key, String(value))
  })
}

function normalizeTaskStatus(log: Record<string, any>): string {
  const status = log.status ?? log.taskStatus ?? log.task_status
  if (status === 0 || status === '0') return 'IN_PROGRESS'
  if (status === 1 || status === '1') return log.failReason || log.fail_reason ? 'FAILURE' : 'SUCCESS'
  return status ? String(status) : 'UNKNOWN'
}

function normalizeTaskLog(log: Record<string, any>): TaskLog {
  const rawProgress = log.progress
  const progress = rawProgress === undefined || rawProgress === null ? undefined : String(rawProgress)
  const failReason = log.fail_reason ?? log.failReason
  const taskType = log.action ?? log.type ?? log.modelName ?? log.model_name

  return {
    id: log.id,
    user_id: log.user_id ?? log.userId,
    username: log.username,
    platform: log.platform ?? log.modelName ?? log.model_name ?? 'unknown',
    task_id: log.task_id ?? log.taskId,
    action: taskType ?? 'UNKNOWN',
    channel_id: log.channel_id ?? log.channelId,
    submit_time: log.submit_time ?? log.startTimestamp ?? log.createdAt ?? log.created_at,
    finish_time: log.finish_time ?? log.endTimestamp ?? log.updatedAt ?? log.updated_at,
    progress,
    progress_message_en: log.progress_message_en ?? log.progressMessage,
    data: log.data ?? log.other ?? '',
    fail_reason: failReason,
    status: normalizeTaskStatus(log),
    other: log.other,
    created_at: log.created_at ?? log.createdAt,
    updated_at: log.updated_at ?? log.updatedAt,
  }
}

function normalizeTaskLogsResponse(response: GetTaskLogsResponse): GetTaskLogsResponse {
  const data = response.data as any
  if (!data) return response

  const { records: rawItems, ...rest } = data
  const sourceItems = data.items ?? rawItems ?? []
  const normalized = sourceItems.map((item: Record<string, any>) => normalizeTaskLog(item))

  return {
    ...response,
    data: {
      ...rest,
      items: normalized,
      total: data.total ?? normalized.length,
      page: data.page ?? data.current,
      page_size: data.page_size ?? data.size,
    },
  }
}

/**
 * Get user's own common logs (中转站 API: /api/log/user/list)
 */
export async function getUserLogs(
  params: GetLogsParams
): Promise<GetLogsResponse> {
  const normalized = normalizeLogParams(params)
  const { page = 1, pageSize = 20 } = normalized
  const reqData = {
    pageNum: page,
    pageSize: pageSize,
    entity: toLogEntity(normalized)
  }
  const res = await request.post('/api/log/user/list', reqData)
  return res
}

/**
 * Get all users' common logs (admin only, 中转站 API: /api/log/list)
 */
export async function getAllLogs(
  params: GetLogsParams
): Promise<GetLogsResponse> {
  const normalized = normalizeLogParams(params)
  const { page = 1, pageSize = 20 } = normalized
  const reqData = {
    pageNum: page,
    pageSize: pageSize,
    entity: toLogEntity(normalized)
  }
  const res = await request.post('/api/log/list', reqData)
  return res
}

/**
 * Get common log statistics for current user (中转站 API: /api/log/user/statistics)
 */
export async function getUserLogStats(
  params: GetLogStatsParams = {}
): Promise<GetLogStatsResponse> {
  const normalized = normalizeLogParams(params)
  const reqData = toLogEntity(normalized)
  const res = await request.post('/api/log/user/statistics', reqData)
  return res
}

/**
 * Get common log statistics (admin only, 中转站 API: /api/log/statistics)
 */
export async function getLogStats(
  params: GetLogStatsParams = {}
): Promise<GetLogStatsResponse> {
  const normalized = normalizeLogParams(params)
  const reqData = toLogEntity(normalized)
  const res = await request.post('/api/log/statistics', reqData)
  return res
}

/**
 * Get summarized logs (grouped by model and type) for current user
 * @deprecated This API endpoint no longer exists
 */
export async function getUserSummarizedLogs(
  type?: number,
  startTimestamp?: number,
  endTimestamp?: number
): Promise<SummarizedLogsResponse> {
  console.warn('getUserSummarizedLogs API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

// ============================================================================
// Task Logs API Functions
// ============================================================================

/**
 * @deprecated
 */
export async function getUserTaskLogs(
  params: GetTaskLogsParams
): Promise<GetTaskLogsResponse> {
  console.warn('getUserTaskLogs API is deprecated')
  const searchParams = new URLSearchParams()
  if (params.p !== undefined) searchParams.append('p', params.p.toString())
  if (params.page_size !== undefined) searchParams.append('pageSize', params.page_size.toString())
  if (params.task_id) searchParams.append('taskId', params.task_id)
  if (params.channel_id) searchParams.append('channelId', params.channel_id)
  if (params.start_timestamp !== undefined) searchParams.append('startTimestamp', params.start_timestamp.toString())
  if (params.end_timestamp !== undefined) searchParams.append('endTimestamp', params.end_timestamp.toString())

  const url = searchParams.toString() ? `/api/task/self?${searchParams.toString()}` : '/api/task/self'
  const res = await request.get(url)
  return normalizeTaskLogsResponse(res)
}

/**
 * @deprecated
 */
export async function getAllTaskLogs(
  params: GetTaskLogsParams
): Promise<GetTaskLogsResponse> {
  console.warn('getAllTaskLogs API is deprecated')
  const searchParams = new URLSearchParams()
  if (params.p !== undefined) searchParams.append('p', params.p.toString())
  if (params.page_size !== undefined) searchParams.append('pageSize', params.page_size.toString())
  if (params.task_id) searchParams.append('taskId', params.task_id)
  if (params.channel_id) searchParams.append('channelId', params.channel_id)
  if (params.start_timestamp !== undefined) searchParams.append('startTimestamp', params.start_timestamp.toString())
  if (params.end_timestamp !== undefined) searchParams.append('endTimestamp', params.end_timestamp.toString())

  const url = searchParams.toString() ? `/api/task?${searchParams.toString()}` : '/api/task'
  const res = await request.get(url)
  return normalizeTaskLogsResponse(res)
}

// ============================================================================
// Midjourney (Drawing) Logs API Functions
// ============================================================================

/**
 * @deprecated
 */
export async function getUserMidjourneyLogs(
  params: GetMidjourneyLogsParams
): Promise<GetMidjourneyLogsResponse> {
  console.warn('getUserMidjourneyLogs API is deprecated')
  const searchParams = new URLSearchParams()
  if (params.p !== undefined) searchParams.append('p', params.p.toString())
  if (params.page_size !== undefined) searchParams.append('page_size', params.page_size.toString())
  if (params.mj_id) searchParams.append('mj_id', params.mj_id)
  if (params.channel_id) searchParams.append('channel_id', params.channel_id)
  if (params.start_timestamp !== undefined) searchParams.append('start_timestamp', params.start_timestamp.toString())
  if (params.end_timestamp !== undefined) searchParams.append('end_timestamp', params.end_timestamp.toString())

  const url = searchParams.toString() ? `/api/mj/self?${searchParams.toString()}` : '/api/mj/self'
  const res = await request.get(url)
  return res
}

/**
 * @deprecated
 */
export async function getAllMidjourneyLogs(
  params: GetMidjourneyLogsParams
): Promise<GetMidjourneyLogsResponse> {
  console.warn('getAllMidjourneyLogs API is deprecated')
  const searchParams = new URLSearchParams()
  if (params.p !== undefined) searchParams.append('p', params.p.toString())
  if (params.page_size !== undefined) searchParams.append('page_size', params.page_size.toString())
  if (params.mj_id) searchParams.append('mj_id', params.mj_id)
  if (params.channel_id) searchParams.append('channel_id', params.channel_id)
  if (params.start_timestamp !== undefined) searchParams.append('start_timestamp', params.start_timestamp.toString())
  if (params.end_timestamp !== undefined) searchParams.append('end_timestamp', params.end_timestamp.toString())

  const url = searchParams.toString() ? `/api/mj?${searchParams.toString()}` : '/api/mj'
  const res = await request.get(url)
  return res
}

// ============================================================================
// Export API Functions
// ============================================================================

/**
 * @deprecated
 */
export async function exportLogs(
  params: ExportLogsParams,
  isAdmin: boolean = false
): Promise<Blob> {
  console.warn('exportLogs API is deprecated')
  const normalized = normalizeLogParams(params)
  const entity = toLogEntity(normalized)
  const searchParams = new URLSearchParams()
  appendSearchParams(searchParams, entity)

  const endpoint = isAdmin ? '/api/log/export' : '/api/log/user/export'
  const url = searchParams.toString() ? `${endpoint}?${searchParams.toString()}` : endpoint

  const res = await request.get(url, { responseType: 'blob' })
  return res as unknown as Blob
}

/**
 * Helper to download CSV from Blob
 */
export function downloadLogCSV(blob: Blob, filename: string = 'usage-logs.csv'): void {
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  a.remove()
  window.URL.revokeObjectURL(url)
}

// ============================================================================
// User Info API Function
// ============================================================================

/**
 * Get user information by user ID (admin only)
 */
export async function getUserInfo(
  userId: number
): Promise<{ success: boolean; message?: string; data?: UserInfo }> {
  const res = await request.get(`/api/user/${userId}`)
  return res
}

// ============================================================================
// Backward Compatibility
// ============================================================================

/**
 * @deprecated Use getUserLogs or getAllLogs instead
 */
export async function exportLogsLegacy(
  params: any,
  isAdmin: boolean = false
): Promise<Blob> {
  return exportLogs(params, isAdmin)
}

/**
 * @deprecated Use getUserLogs or getAllLogs instead
 */
export async function getAllLogsLegacy(
  params: any
): Promise<GetLogsResponse> {
  return getAllLogs(params)
}
