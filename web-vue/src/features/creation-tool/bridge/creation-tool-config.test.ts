import { describe, expect, it } from 'vitest'
import {
  creationStorageKeys,
  normalizeCreationPreferences,
  serializeCreationPreferences,
} from './creation-tool-config'
import type { CreationSession } from './creation-tool-api'

const session: CreationSession = {
  userId: 7,
  username: 'alice',
  displayName: 'Alice',
  quota: '100',
  usedQuota: '10',
  models: [
    { model: 'deepseek-chat', tagName: '文本', hasPricing: true, supportedEndpointTypes: ['chat/completions'] },
    { model: 'other-model', tagName: '文本', hasPricing: true, supportedEndpointTypes: ['chat/completions'] },
  ],
  tokens: [
    { id: 91, userId: 7, name: '永不过期令牌', status: 1, expiredTime: -1 },
    { id: 92, userId: 7, name: '禁用令牌', status: 2, expiredTime: 0 },
  ],
}

describe('creation tool persisted preferences', () => {
  it('uses per-user storage namespaces', () => {
    expect(creationStorageKeys(7)).toEqual({
      preferences: 'creation-tool:7:preferences',
      imageHistory: 'creation-tool:7:image-history',
      videoHistory: 'creation-tool:7:video-history',
    })
  })

  it('keeps valid selections and discards credential-like fields', () => {
    const preferences = normalizeCreationPreferences(
      {
        tokenId: 91,
        model: 'other-model',
        imageSize: '1024x1024',
        apiKey: 'sk-must-not-persist',
        Authorization: 'Bearer jwt',
        baseURL: 'https://third-party.example',
      },
      session,
    )
    const serialized = serializeCreationPreferences(preferences)

    expect(preferences).toMatchObject({ tokenId: 91, model: 'other-model', imageSize: '1024x1024' })
    expect(serialized).not.toContain('sk-must-not-persist')
    expect(serialized).not.toContain('Bearer jwt')
    expect(serialized).not.toContain('third-party.example')
  })

  it('falls back only to real active tokens and models', () => {
    const preferences = normalizeCreationPreferences(
      { tokenId: 92, model: 'gpt-image-2', apiKey: 'default-key' },
      session,
    )

    expect(preferences.tokenId).toBe(91)
    expect(preferences.model).toBe('deepseek-chat')
    expect(JSON.stringify(preferences)).not.toContain('gpt-image-2')
    expect(JSON.stringify(preferences)).not.toContain('default-key')
  })
})
