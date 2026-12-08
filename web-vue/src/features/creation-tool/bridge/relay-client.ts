import service from '@/utils/axios'
import type { CreationModel } from './creation-tool-api'

export interface RelayHttpClient {
  get: (url: string, config?: unknown) => Promise<unknown>
  post: (url: string, data?: unknown, config?: unknown) => Promise<unknown>
}

export interface RelayRequestOptions {
  signal?: AbortSignal
}

export interface ImageGenerationInput {
  model: string
  prompt: string
  count: number
  size: string
  quality: string
  imageDataUrls?: string[]
}

export interface ReverseImageInput {
  model: string
  imageDataUrl: string
  instruction?: string
}

export interface VideoGenerationInput {
  model: CreationModel
  prompt: string
  duration: number
  ratio: string
  resolution: string
  generateAudio: boolean
  watermark: boolean
  imageDataUrls?: string[]
}

export interface VideoTask {
  id: string
  endpoint: 'mux' | 'video/generations' | 'videos/generations' | 'videos'
  model: string
}

export type VideoTaskState =
  | { status: 'pending'; rawStatus?: string }
  | { status: 'completed'; url: string }
  | { status: 'failed'; error: string }

const defaultClient = service as unknown as RelayHttpClient

function requestConfig(tokenKey: string, options?: RelayRequestOptions): Record<string, unknown> {
  if (!tokenKey.trim()) throw new Error('当前账号令牌未加载')
  return {
    headers: {
      Authorization: `Bearer ${tokenKey}`,
      'Content-Type': 'application/json',
    },
    signal: options?.signal,
    skipErrorHandler: true,
  }
}

function multipartRequestConfig(tokenKey: string, options?: RelayRequestOptions): Record<string, unknown> {
  if (!tokenKey.trim()) throw new Error('当前账号令牌未加载')
  return {
    headers: { Authorization: `Bearer ${tokenKey}` },
    signal: options?.signal,
    skipErrorHandler: true,
  }
}

async function createImageEditForm(input: ImageGenerationInput): Promise<FormData> {
  const form = new FormData()
  form.set('model', input.model)
  form.set('prompt', input.prompt)
  form.set('n', String(input.count))
  form.set('size', input.size)
  form.set('quality', input.quality)
  form.set('response_format', 'url')
  for (const [index, dataUrl] of (input.imageDataUrls ?? []).entries()) {
    const response = await fetch(dataUrl)
    if (!response.ok) throw new Error('参考图片读取失败')
    form.append('image', await response.blob(), `reference-${index + 1}.png`)
  }
  return form
}

function asRecord(value: unknown): Record<string, unknown> | null {
  return value && typeof value === 'object' ? value as Record<string, unknown> : null
}

function unwrapEnvelope(value: unknown): unknown {
  const record = asRecord(value)
  if (!record) return value
  const hasEnvelopeMarker = 'code' in record || 'success' in record
  if (!hasEnvelopeMarker) return value
  const numericCode = Number(record.code)
  const stringCode = typeof record.code === 'string' ? record.code.trim().toLowerCase() : ''
  const success = record.success === true || numericCode === 0 || numericCode === 200 || stringCode === 'success'
  if (!success) throw new Error(readError(value, '中转接口请求失败'))
  return record.data ?? value
}

function readString(record: Record<string, unknown> | null, keys: string[]): string {
  if (!record) return ''
  for (const key of keys) {
    const value = record[key]
    if (typeof value === 'string' && value.trim()) return value.trim()
  }
  return ''
}

function readError(value: unknown, fallback: string): string {
  const record = asRecord(value)
  const direct = readString(record, ['message', 'msg', 'detail'])
  if (direct) return direct
  const nested = asRecord(record?.error)
  return readString(nested, ['message', 'msg', 'detail']) || fallback
}

function findTaskId(value: unknown): string {
  const payload = asRecord(unwrapEnvelope(value))
  return readString(payload, ['task_id', 'taskId', 'id'])
}

function findMediaUrlInRecord(payload: Record<string, unknown> | null, depth = 0): string {
  if (!payload || depth > 3) return ''
  const direct = readString(payload, ['video_url', 'result_url', 'url', 'output_url'])
  if (direct) return direct
  for (const key of ['data', 'content', 'output', 'result']) {
    const nested = findMediaUrlInRecord(asRecord(payload[key]), depth + 1)
    if (nested) return nested
  }
  return ''
}

function findMediaUrl(value: unknown): string {
  return findMediaUrlInRecord(asRecord(unwrapEnvelope(value)))
}

function readTaskStatus(value: unknown): string {
  const payload = asRecord(unwrapEnvelope(value))
  return readString(payload, ['status', 'state']).toLowerCase()
}

export function resolveVideoEndpoint(model: CreationModel): VideoTask['endpoint'] | null {
  const endpoints = new Set(model.supportedEndpointTypes.map((endpoint) => endpoint.replace(/^\/+|\/+$|^v\d+\//g, '')))
  if (endpoints.has('contents/generations/tasks')) return 'mux'
  if (endpoints.has('video/generations')) return 'video/generations'
  if (endpoints.has('videos/generations')) return 'videos/generations'
  if (endpoints.has('videos')) return 'videos'
  return null
}

export function createRelayClient(tokenKey: string, client: RelayHttpClient = defaultClient) {
  async function generateImages(input: ImageGenerationInput, options?: RelayRequestOptions): Promise<string[]> {
    const hasReferences = Boolean(input.imageDataUrls?.length)
    const response = hasReferences
      ? await client.post('/v1/images/edits', await createImageEditForm(input), multipartRequestConfig(tokenKey, options))
      : await client.post('/v1/images/generations', {
        model: input.model,
        prompt: input.prompt,
        n: input.count,
        size: input.size,
        quality: input.quality,
        response_format: 'url',
      }, requestConfig(tokenKey, options))
    const payload = asRecord(unwrapEnvelope(response))
    const data = Array.isArray(payload?.data) ? payload.data : []
    const images = data.flatMap((item) => {
      const record = asRecord(item)
      const url = readString(record, ['url'])
      if (url) return [url]
      const base64 = readString(record, ['b64_json'])
      return base64 ? [`data:image/png;base64,${base64}`] : []
    })
    if (images.length === 0) throw new Error(readError(response, '图片接口没有返回可用图片'))
    return images
  }

  async function reverseImage(input: ReverseImageInput, options?: RelayRequestOptions): Promise<string> {
    const response = await client.post('/v1/chat/completions', {
      model: input.model,
      stream: false,
      messages: [{
        role: 'user',
        content: [
          {
            type: 'text',
            text: input.instruction || '请分析这张图片，并生成可复现主体、场景、构图、光线和风格的详细中文提示词。',
          },
          { type: 'image_url', image_url: { url: input.imageDataUrl } },
        ],
      }],
    }, requestConfig(tokenKey, options))
    const payload = asRecord(unwrapEnvelope(response))
    const choices = Array.isArray(payload?.choices) ? payload.choices : []
    const first = asRecord(choices[0])
    const message = asRecord(first?.message)
    const text = readString(message, ['content']) || readString(first, ['text'])
    if (!text) throw new Error(readError(response, '图片分析接口没有返回文本'))
    return text
  }

  async function createVideoTask(input: VideoGenerationInput, options?: RelayRequestOptions): Promise<VideoTask> {
    const endpoint = resolveVideoEndpoint(input.model)
    if (!endpoint) throw new Error('当前模型没有登记可用的视频端点')
    const body = endpoint === 'mux'
      ? {
          model: input.model.model,
          content: [
            { type: 'text', text: input.prompt },
            ...(input.imageDataUrls ?? []).map((url) => ({ type: 'image_url', image_url: { url }, role: 'reference_image' })),
          ],
          ratio: input.ratio,
          resolution: input.resolution,
          duration: input.duration,
          generate_audio: input.generateAudio,
          watermark: input.watermark,
        }
      : {
          model: input.model.model,
          prompt: input.prompt,
          duration: input.duration,
          aspect_ratio: input.ratio,
          resolution: input.resolution,
        }
    const path = endpoint === 'mux' ? '/v3/contents/generations/tasks' : `/v1/${endpoint}`
    const response = await client.post(path, body, requestConfig(tokenKey, options))
    const id = findTaskId(response)
    if (!id) throw new Error(readError(response, '视频接口没有返回任务 ID'))
    return { id, endpoint, model: input.model.model }
  }

  async function queryVideoTask(task: VideoTask, options?: RelayRequestOptions): Promise<VideoTaskState> {
    const path = task.endpoint === 'mux'
      ? `/v3/contents/generations/tasks/${encodeURIComponent(task.id)}`
      : `/v1/video/generations/${encodeURIComponent(task.id)}`
    const response = await client.get(path, requestConfig(tokenKey, options))
    const url = findMediaUrl(response)
    if (url) return { status: 'completed', url }
    const status = readTaskStatus(response)
    if (['succeeded', 'completed', 'success'].includes(status) && task.endpoint === 'mux') {
      const result = await client.get(
        `/v3/contents/generations/tasks/${encodeURIComponent(task.id)}/result`,
        requestConfig(tokenKey, options),
      )
      const resultUrl = findMediaUrl(result)
      return resultUrl
        ? { status: 'completed', url: resultUrl }
        : { status: 'failed', error: '视频任务已完成，但接口没有返回视频地址' }
    }
    if (['failed', 'cancelled', 'canceled', 'expired', 'error'].includes(status)) {
      return { status: 'failed', error: readError(response, '视频生成失败') }
    }
    return { status: 'pending', rawStatus: status || undefined }
  }

  return { generateImages, reverseImage, createVideoTask, queryVideoTask }
}

export async function waitForVideoTask(
  relay: ReturnType<typeof createRelayClient>,
  task: VideoTask,
  options: RelayRequestOptions & { intervalMs?: number; maxAttempts?: number } = {},
): Promise<string> {
  const intervalMs = options.intervalMs ?? 5000
  const maxAttempts = options.maxAttempts ?? 120
  for (let attempt = 0; attempt < maxAttempts; attempt += 1) {
    if (options.signal?.aborted) throw new DOMException('Aborted', 'AbortError')
    const state = await relay.queryVideoTask(task, options)
    if (state.status === 'completed') return state.url
    if (state.status === 'failed') throw new Error(state.error)
    if (attempt < maxAttempts - 1) {
      await new Promise<void>((resolve, reject) => {
        const timer = window.setTimeout(resolve, intervalMs)
        options.signal?.addEventListener('abort', () => {
          window.clearTimeout(timer)
          reject(new DOMException('Aborted', 'AbortError'))
        }, { once: true })
      })
    }
  }
  throw new Error('视频生成超时，请稍后在历史记录中查看')
}
