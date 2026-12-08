
import service from '@/utils/axios'
import { API_ENDPOINTS } from './constants'
import type {
  ChatCompletionRequest,
  ChatCompletionResponse,
  ModelOption,
  GroupOption,
  TokenOption,
} from './types'

export async function sendChatCompletion(
  payload: ChatCompletionRequest,
  tokenKey: string
): Promise<ChatCompletionResponse> {
  if (!tokenKey) {
    throw new Error('必须提供令牌才能发送聊天请求')
  }

  const config: any = {
    skipErrorHandler: true,
    headers: {
      Authorization: `Bearer ${tokenKey}`,
    },
  }

  const res = await service.post(API_ENDPOINTS.CHAT_COMPLETIONS, payload, config)
  return res.data
}

export async function getUserModels(): Promise<ModelOption[]> {
  const res = await service.get(API_ENDPOINTS.USER_MODELS)

  if (!res.success || !Array.isArray(res.data)) {
    return []
  }

  return res.data.map((model: string) => ({
    label: model,
    value: model,
  }))
}

export async function getUserGroups(): Promise<GroupOption[]> {
  const res = await service.get(API_ENDPOINTS.USER_GROUPS)

  if (!res.success || !res.data) {
    return []
  }

  const groupData = res.data as Record<string, { desc: string; ratio: number }>

  return Object.entries(groupData).map(([group, info]) => ({
    label: group,
    value: group,
    ratio: info.ratio,
    desc: info.desc,
  }))
}

export async function getUserTokens(): Promise<TokenOption[]> {
  const res = await service.post(API_ENDPOINTS.USER_TOKENS, {
    pageNum: 1,
    pageSize: 100, // 获取足够多的令牌
  })

  if (!res.success || !res.data || !Array.isArray(res.data.records)) {
    return []
  }

  return res.data.records.map((token: any) => ({
    id: token.id,
    name: token.name || `Token ${token.id}`,
    key: token.key || '',
  }))
}

export async function getTokenKey(tokenId: number): Promise<string> {
  const res = await service.get(`/api/token/${tokenId}/key`)

  if (!res.success || !res.data) {
    return ''
  }

  return res.data.key || ''
}

export async function createImage(
  prompt: string,
  model: string,
  tokenKey: string
): Promise<string> {
  if (!tokenKey) {
    throw new Error('必须提供令牌才能生成图片')
  }

  const res = await service.post(
    API_ENDPOINTS.IMAGE_GENERATIONS,
    {
      model,
      prompt,
      n: 1,
      size: '1024x1024',
    },
    {
      headers: {
        Authorization: `Bearer ${tokenKey}`,
      },
      skipErrorHandler: true,
    } as any
  )

  // OpenAI 图片 API 响应格式: { created, data: [{ url }], task_id? }
  // 注意: axios 拦截器已返回 response.data，所以 res 直接是响应体
  if (!res.data || !Array.isArray(res.data) || !res.data[0]?.url) {
    throw new Error('Failed to generate image')
  }

  return res.data[0].url || ''
}

export interface VideoTask {
  taskId: string
  status: 'QUEUED' | 'PROCESSING' | 'SUCCESS' | 'FAILED' | string
  videoUrl?: string
  error?: string
}

export async function createVideoTask(
  prompt: string,
  model: string,
  tokenKey: string
): Promise<VideoTask> {
  if (!tokenKey) {
    throw new Error('必须提供令牌才能创建视频任务')
  }

  const res = await service.post(
    API_ENDPOINTS.VIDEO_TASKS,
    {
      model,
      prompt,
    },
    {
      headers: {
        Authorization: `Bearer ${tokenKey}`,
      },
      skipErrorHandler: true,
    } as any
  )

  // 视频任务 API 响应格式: { id, task_id, object, model, status: "queued", progress, created_at }
  // 注意: axios 拦截器已返回 response.data，所以 res 直接是响应体
  if (!res.task_id) {
    throw new Error('Failed to create video task')
  }

  return {
    taskId: res.task_id,
    status: (res.status || 'QUEUED').toUpperCase(),
  }
}

export async function getVideoTaskStatus(
  taskId: string,
  tokenKey: string
): Promise<VideoTask> {
  if (!tokenKey) {
    throw new Error('必须提供令牌才能查询视频任务状态')
  }

  const res = await service.get(`${API_ENDPOINTS.VIDEO_TASKS}/${taskId}`, {
    headers: {
      Authorization: `Bearer ${tokenKey}`,
    },
    skipErrorHandler: true,
  } as any)

  // 视频任务状态 API 响应格式: { code: "success", message: "", data: { status, result_url, fail_reason, ... } }
  // 注意: axios 拦截器已返回 response.data，所以 res 直接是响应体
  if (res.code !== 'success' || !res.data) {
    throw new Error('Failed to get video task status')
  }

  return {
    taskId: res.data.task_id,
    status: (res.data.status || '').toUpperCase(),
    videoUrl: res.data.result_url,
    error: res.data.fail_reason,
  }
}

export async function getVideoTaskResult(
  taskId: string,
  tokenKey: string
): Promise<{ videoUrl: string }> {
  if (!tokenKey) {
    throw new Error('必须提供令牌才能获取视频任务结果')
  }

  const res = await service.get(`${API_ENDPOINTS.VIDEO_TASKS}/${taskId}/result`, {
    headers: {
      Authorization: `Bearer ${tokenKey}`,
    },
    skipErrorHandler: true,
  } as any)

  if (!res.success || !res.data) {
    throw new Error('Failed to get video task result')
  }

  return {
    videoUrl: res.data.video_url || res.data.url || '',
  }
}

