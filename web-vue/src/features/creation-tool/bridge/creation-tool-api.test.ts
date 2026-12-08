import { describe, expect, it, vi } from 'vitest'
import { loadCreationSession, loadTokenKey, type CreationToolHttpClient } from './creation-tool-api'

describe('creation tool account API', () => {
  it('normalizes the current user, models and token records without retaining masked keys', async () => {
    const get = vi.fn(async (url: string) => {
      if (url === '/api/user/current') {
        return { code: 200, data: { id: 7, username: 'alice', displayName: 'Alice', quota: '125.50', usedQuota: '8.25' } }
      }
      if (url === '/api/user/creation-models') {
        return {
          code: 200,
          data: [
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
    const post = vi.fn(async () => ({
      code: 200,
      data: {
        records: [
          { id: 91, userId: 7, name: '默认令牌', status: 1, key: 'sk-masked', expiredTime: 0 },
        ],
      },
    }))
    const client = { get, post } as CreationToolHttpClient

    const session = await loadCreationSession(client)

    expect(session).toEqual({
      userId: 7,
      username: 'alice',
      displayName: 'Alice',
      quota: '125.50',
      usedQuota: '8.25',
      models: [{
        model: 'deepseek-chat',
        hasPricing: true,
        tagName: '文本',
        supportedEndpointTypes: ['chat/completions'],
      }],
      tokens: [
        expect.objectContaining({ id: 91, userId: 7, name: '默认令牌', status: 1, expiredTime: 0 }),
      ],
    })
    expect(JSON.stringify(session)).not.toContain('sk-masked')
    expect(post).toHaveBeenCalledWith('/api/token/list', { pageNum: 1, pageSize: 100, entity: {} })
  })

  it('loads a full token key only through the dedicated runtime call', async () => {
    const client = {
      get: vi.fn(async () => ({ code: 200, data: { key: 'sk-runtime-only' } })),
      post: vi.fn(),
    } as CreationToolHttpClient

    await expect(loadTokenKey(91, client)).resolves.toBe('sk-runtime-only')
    expect(client.get).toHaveBeenCalledWith('/api/token/91/key')
  })

  it('rejects malformed account responses instead of creating fallback data', async () => {
    const client = {
      get: vi.fn(async () => ({ code: 200, data: null })),
      post: vi.fn(async () => ({ code: 200, data: { records: [] } })),
    } as CreationToolHttpClient

    await expect(loadCreationSession(client)).rejects.toThrow('当前用户信息无效')
  })
})
