import { describe, expect, it, vi } from 'vitest'
import { createRelayClient, resolveVideoEndpoint, type RelayHttpClient } from './relay-client'
import type { CreationModel } from './creation-tool-api'

describe('creation relay client', () => {
  it('uses only the runtime token and the existing image relay route', async () => {
    const post = vi.fn(async () => ({ data: [{ url: 'https://media.example/image.png' }] }))
    const client = { post, get: vi.fn() } as RelayHttpClient

    const images = await createRelayClient('sk-runtime-only', client).generateImages({
      model: 'image-model',
      prompt: 'a product photo',
      count: 1,
      size: '1024x1024',
      quality: 'standard',
    })

    expect(images).toEqual(['https://media.example/image.png'])
    expect(post).toHaveBeenCalledWith(
      '/v1/images/generations',
      expect.objectContaining({ model: 'image-model', prompt: 'a product photo' }),
      expect.objectContaining({
        headers: {
          Authorization: 'Bearer sk-runtime-only',
          'Content-Type': 'application/json',
        },
        skipErrorHandler: true,
      }),
    )
    expect(JSON.stringify(post.mock.calls)).not.toContain('x-ai-proxy-target-base-url')
    expect(JSON.stringify(post.mock.calls)).not.toContain('api.openai.com')
  })

  it('rejects empty or malformed media responses', async () => {
    const client = {
      post: vi.fn(async () => ({ data: [] })),
      get: vi.fn(),
    } as RelayHttpClient
    await expect(createRelayClient('sk-runtime', client).generateImages({
      model: 'image-model',
      prompt: 'prompt',
      count: 1,
      size: '1024x1024',
      quality: 'standard',
    })).rejects.toThrow('图片接口没有返回可用图片')
  })

  it('uses the documented image edit relay with multipart data when reference images are present', async () => {
    const post = vi.fn(async () => ({ data: [{ url: 'https://media.example/edited.png' }] }))
    const client = { post, get: vi.fn() } as RelayHttpClient

    await expect(createRelayClient('sk-runtime-only', client).generateImages({
      model: 'image-edit-model',
      prompt: 'restyle this photo',
      count: 1,
      size: '1024x1024',
      quality: 'standard',
      imageDataUrls: ['data:image/png;base64,iVBORw0KGgo='],
    })).resolves.toEqual(['https://media.example/edited.png'])

    const [path, body, config] = post.mock.calls[0]
    expect(path).toBe('/v1/images/edits')
    expect(body).toBeInstanceOf(FormData)
    expect((body as FormData).getAll('image')).toHaveLength(1)
    expect(config).toMatchObject({ headers: { Authorization: 'Bearer sk-runtime-only' }, skipErrorHandler: true })
    expect((config as { headers: Record<string, string> }).headers['Content-Type']).toBeUndefined()
  })

  it('uses an explicitly declared MUX endpoint without model-name inference', async () => {
    const post = vi.fn(async () => ({ task_id: 'task-7' }))
    const get = vi.fn(async () => ({ status: 'succeeded', content: { video_url: 'https://media.example/video.mp4' } }))
    const client = { post, get } as RelayHttpClient
    const model: CreationModel = {
      model: 'opaque-model-name',
      hasPricing: true,
      tagName: '视频',
      supportedEndpointTypes: ['contents/generations/tasks'],
    }

    expect(resolveVideoEndpoint(model)).toBe('mux')
    const relay = createRelayClient('sk-runtime', client)
    const task = await relay.createVideoTask({
      model,
      prompt: 'camera moves forward',
      duration: 5,
      ratio: '16:9',
      resolution: '720p',
      generateAudio: true,
      watermark: false,
    })
    expect(task).toEqual({ id: 'task-7', endpoint: 'mux', model: 'opaque-model-name' })
    await expect(relay.queryVideoTask(task)).resolves.toEqual({
      status: 'completed',
      url: 'https://media.example/video.mp4',
    })
    expect(post).toHaveBeenCalledWith('/v3/contents/generations/tasks', expect.any(Object), expect.any(Object))
  })

  it('parses the documented MUX success envelope and nested result URL', async () => {
    const client = {
      post: vi.fn(),
      get: vi.fn(async () => ({
        code: 'success',
        data: {
          status: 'SUCCESS',
          data: { url: 'https://media.example/mux-result.mp4' },
        },
      })),
    } as RelayHttpClient
    const relay = createRelayClient('sk-runtime', client)

    await expect(relay.queryVideoTask({
      id: 'task-8',
      endpoint: 'mux',
      model: 'opaque-model-name',
    })).resolves.toEqual({
      status: 'completed',
      url: 'https://media.example/mux-result.mp4',
    })
  })

  it('does not choose a standard video route when endpoint metadata is absent', () => {
    expect(resolveVideoEndpoint({
      model: 'video-looking-name',
      hasPricing: true,
      tagName: '视频',
      supportedEndpointTypes: ['chat/completions'],
    })).toBeNull()
  })
})
