import { act } from 'react'
import { createRoot } from 'react-dom/client'
import { afterEach, describe, expect, it } from 'vitest'
import type { CreationSession } from '../bridge/creation-tool-api'
import type { CreationPreferences } from '../bridge/creation-tool-config'
import CreationToolWorkbench from './CreationToolWorkbench'

;(globalThis as typeof globalThis & { IS_REACT_ACT_ENVIRONMENT: boolean }).IS_REACT_ACT_ENVIRONMENT = true

const session: CreationSession = {
  userId: 7,
  username: 'alice',
  displayName: 'Alice',
  quota: '100.00000000',
  usedQuota: '10.00000000',
  models: [
    {
      model: 'deepseek-chat',
      hasPricing: true,
      tagName: '文本',
      supportedEndpointTypes: ['chat/completions'],
    },
  ],
  tokens: [{ id: 91, userId: 7, name: '默认令牌', status: 1, expiredTime: 0 }],
}

const preferences: CreationPreferences = { tokenId: 91, model: 'deepseek-chat' }
let container: HTMLDivElement | null = null

afterEach(() => {
  container?.remove()
  container = null
})

describe('CreationToolWorkbench', () => {
  it('renders three workbench tabs and factual capability empty states', async () => {
    container = document.createElement('div')
    document.body.appendChild(container)
    const root = createRoot(container)

    await act(async () => {
      root.render(
        <CreationToolWorkbench
          session={session}
          preferences={preferences}
          runtimeTokenKeyLoaded
          imageHistory={[]}
          videoHistory={[]}
          onPreferencesChange={() => undefined}
          onTokenChange={async () => undefined}
          onLoadTokenKey={async () => undefined}
          onGenerateImages={async () => []}
          onReverseImage={async () => ''}
          onGenerateVideo={async () => ''}
          onDeleteHistory={async () => undefined}
        />,
      )
    })

    const text = container.textContent ?? ''
    expect(text).toContain('生图工作台')
    expect(text).toContain('视频工作台')
    expect(text).toContain('图片反推提示词')
    expect(text).not.toContain('配置与用户偏好')
    expect(container.querySelectorAll('[role="tab"]')).toHaveLength(3)
    expect(container.querySelector('[aria-label="生图参考图片"]')).not.toBeNull()
    expect(container.textContent).toContain('参考图片功能暂不可用')
    expect(container.querySelector<HTMLInputElement>('[aria-label="生图参考图片"] input[type="file"]')?.disabled).toBe(true)
    expect(text).toContain('当前中转站未登记可用且已定价的图片生成模型')
    expect(text).toContain('当前中转站配置')
    expect(container.querySelector('input[name="base-url"]')).toBeNull()
    expect(container.querySelector('input[name="api-key"]')).toBeNull()
    expect(container.querySelector<HTMLButtonElement>('[data-action="generate-image"]')?.disabled).toBe(true)

    const videoTab = Array.from(container.querySelectorAll<HTMLButtonElement>('[role="tab"]'))
      .find((button) => button.textContent?.includes('视频工作台'))
    await act(async () => videoTab?.click())
    expect(container.querySelector('[aria-label="视频参考图片"]')).not.toBeNull()
    expect(container.querySelector<HTMLInputElement>('[aria-label="视频参考图片"] input[type="file"]')?.disabled).toBe(true)

    await act(async () => root.unmount())
  })

  it('does not accept reference images while the public image URL flow is unavailable', async () => {
    container = document.createElement('div')
    document.body.appendChild(container)
    const root = createRoot(container)
    const imageSession: CreationSession = {
      ...session,
      models: [{
        model: 'image-model',
        tagName: '图片',
        hasPricing: true,
        supportedEndpointTypes: ['images/generations'],
      }],
    }

    await act(async () => {
      root.render(
        <CreationToolWorkbench
          session={imageSession}
          preferences={preferences}
          runtimeTokenKeyLoaded
          imageHistory={[]}
          videoHistory={[]}
          onPreferencesChange={() => undefined}
          onTokenChange={async () => undefined}
          onLoadTokenKey={async () => undefined}
          onGenerateImages={async () => []}
          onReverseImage={async () => ''}
          onGenerateVideo={async () => ''}
          onDeleteHistory={async () => undefined}
        />,
      )
    })

    const expectDisabled = (ariaLabel: string) => {
      const input = container?.querySelector<HTMLInputElement>(`[aria-label="${ariaLabel}"] input[type="file"]`)
      expect(input).not.toBeNull()
      expect(input?.disabled).toBe(true)
      expect(container?.querySelector(`[aria-label="${ariaLabel}"] .creation-inline-notice`)).not.toBeNull()
    }

    expectDisabled('生图参考图片')

    const videoTab = Array.from(container.querySelectorAll<HTMLButtonElement>('[role="tab"]'))
      .find((button) => button.textContent?.includes('视频工作台'))
    await act(async () => videoTab?.click())
    expectDisabled('视频参考图片')

    await act(async () => root.unmount())
  })

  it('keeps a tagged video model visible but disables generation when no endpoint is registered', async () => {
    container = document.createElement('div')
    document.body.appendChild(container)
    const root = createRoot(container)
    const videoSession: CreationSession = {
      ...session,
      models: [{
        model: 'opaque-video-model',
        tagName: '视频',
        hasPricing: true,
        supportedEndpointTypes: [],
      }],
    }

    await act(async () => {
      root.render(
        <CreationToolWorkbench
          session={videoSession}
          preferences={{ ...preferences, videoModel: 'opaque-video-model' }}
          runtimeTokenKeyLoaded
          imageHistory={[]}
          videoHistory={[]}
          onPreferencesChange={() => undefined}
          onTokenChange={async () => undefined}
          onLoadTokenKey={async () => undefined}
          onGenerateImages={async () => []}
          onReverseImage={async () => ''}
          onGenerateVideo={async () => ''}
          onDeleteHistory={async () => undefined}
        />,
      )
    })

    const videoTab = Array.from(container.querySelectorAll<HTMLButtonElement>('[role="tab"]'))
      .find((button) => button.textContent?.includes('视频工作台'))
    expect(videoTab).toBeDefined()
    await act(async () => videoTab?.click())

    expect(container.textContent).toContain('当前渠道未登记可用的视频接口')
    expect(container.querySelector<HTMLButtonElement>('.creation-primary-button')?.disabled).toBe(true)

    await act(async () => root.unmount())
  })
})
