import { describe, expect, it, vi } from 'vitest'
import {
  filterUsableCreationModelsByTag,
  loadCreationSession,
  tokenAllowsCreationModel,
  type CreationToolHttpClient,
} from './creation-tool-api'

describe('creation model tag contract', () => {
  it('uses source-grounded pricing tags and never infers media support from names', async () => {
    const get = vi.fn(async (url: string) => {
      if (url === '/api/user/current') {
        return { code: 200, data: { id: 7, username: 'alice', quota: 100, usedQuota: 0 } }
      }
      if (url === '/api/user/creation-models') {
        return {
          code: 200,
          data: [
            {
              model: 'image-video-model',
              hasPricing: false,
              tagName: '图片',
              supportedEndpointTypes: ['chat/completions'],
            },
            {
              model: 'deepseek-chat',
              hasPricing: true,
              tagName: '文本',
              supportedEndpointTypes: ['chat/completions'],
            },
          ],
        }
      }
      throw new Error(`unexpected GET ${url}`)
    })
    const client = {
      get,
      post: vi.fn(async () => ({ code: 200, data: { records: [] } })),
    } as CreationToolHttpClient

    const session = await loadCreationSession(client)

    expect(get).toHaveBeenCalledWith('/api/user/creation-models')
    expect(session.models[0].tagName).toBe('文本')
    expect(filterUsableCreationModelsByTag(session.models, '文本').map((model) => model.model))
      .toEqual(['deepseek-chat'])
    expect(filterUsableCreationModelsByTag(session.models, '图片')).toEqual([])
    expect(filterUsableCreationModelsByTag(session.models, '视频')).toEqual([])
    expect(filterUsableCreationModelsByTag(session.models, '多模态模型')).toEqual([])
  })

  it('applies the selected token model allowlist', () => {
    const token = {
      id: 9,
      userId: 7,
      name: 'limited',
      status: 1,
      expiredTime: 0,
      remainQuota: 100,
      modelLimitsEnabled: true,
      modelLimits: 'deepseek-chat, image-model',
    }
    expect(tokenAllowsCreationModel(token, 'image-model')).toBe(true)
    expect(tokenAllowsCreationModel(token, 'video-model')).toBe(false)
    expect(filterUsableCreationModelsByTag([
      { model: 'image-model', tagName: '图片', hasPricing: true, supportedEndpointTypes: ['images/generations'] },
      { model: 'video-model', tagName: '视频', hasPricing: true, supportedEndpointTypes: ['contents/generations/tasks'] },
    ], '图片', token).map((model) => model.model)).toEqual(['image-model'])
  })

  it('fails closed for unpriced, unknown, or malformed pricing tags', async () => {
    const client = {
      get: vi.fn(async (url: string) => url === '/api/user/current'
        ? { code: 200, data: { id: 7, username: 'alice' } }
        : { code: 200, data: [
          { model: 'unpriced', hasPricing: false, tagName: '图片' },
          { model: 'unknown', hasPricing: true, tagName: '图像' },
          { model: 'whitespace', hasPricing: true, tagName: ' 图片' },
          { model: 'valid', hasPricing: false, tagName: '图片' },
          { model: 'valid', hasPricing: true, tagName: '视频' },
        ] }),
      post: vi.fn(async () => ({ code: 200, data: { records: [] } })),
    } as CreationToolHttpClient

    const session = await loadCreationSession(client)

    expect(session.models).toEqual([{
      model: 'valid', tagName: '视频', hasPricing: true, supportedEndpointTypes: [],
    }])
  })
})
