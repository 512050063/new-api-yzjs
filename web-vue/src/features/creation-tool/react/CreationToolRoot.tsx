import { useEffect, useRef, useState, type ReactElement } from 'react'
import {
  findCreationToken,
  loadCreationSession,
  loadTokenKey,
  type CreationModel,
  type CreationSession,
} from '../bridge/creation-tool-api'
import {
  creationStorageKeys,
  normalizeCreationPreferences,
  serializeCreationPreferences,
  type CreationPreferences,
} from '../bridge/creation-tool-config'
import {
  createCreationHistoryStore,
  type CreationHistoryKind,
  type CreationHistoryRecord,
} from '../bridge/creation-history'
import { createRelayClient, waitForVideoTask } from '../bridge/relay-client'
import { createCreationSessionManager } from '../bridge/creation-tool-session'
import CreationToolWorkbench, {
  type GenerateImageRequest,
  type GenerateVideoRequest,
  type ReverseImageRequest,
} from './CreationToolWorkbench'

type RootState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; session: CreationSession; preferences: CreationPreferences }

function historyId(kind: CreationHistoryKind): string {
  const random = typeof crypto !== 'undefined' && 'randomUUID' in crypto
    ? crypto.randomUUID()
    : `${Date.now()}-${Math.random().toString(16).slice(2)}`
  return `${kind}-${random}`
}

export default function CreationToolRoot(): ReactElement {
  const [state, setState] = useState<RootState>({ status: 'loading' })
  const [runtimeTokenSuffix, setRuntimeTokenSuffix] = useState('')
  const [tokenError, setTokenError] = useState('')
  const [imageHistory, setImageHistory] = useState<CreationHistoryRecord[]>([])
  const [videoHistory, setVideoHistory] = useState<CreationHistoryRecord[]>([])
  const managerRef = useRef(createCreationSessionManager({ loadStorage: () => undefined }))
  const imageStoreRef = useRef<ReturnType<typeof createCreationHistoryStore> | null>(null)
  const videoStoreRef = useRef<ReturnType<typeof createCreationHistoryStore> | null>(null)

  const loadRuntimeToken = async (tokenId: number) => {
    managerRef.current.abortRequests()
    managerRef.current.clearRuntimeTokenKey()
    setRuntimeTokenSuffix('')
    setTokenError('')
    try {
      const key = await loadTokenKey(tokenId)
      if (!key.trim()) throw new Error('令牌密钥为空')
      managerRef.current.setRuntimeTokenKey(key)
      setRuntimeTokenSuffix(key.slice(-4))
    } catch (error) {
      managerRef.current.clearRuntimeTokenKey()
      setRuntimeTokenSuffix('')
      const message = error instanceof Error ? error.message : '令牌载入失败'
      setTokenError(message)
      throw error
    }
  }

  useEffect(() => {
    let cancelled = false
    void (async () => {
      try {
        const session = await loadCreationSession()
        await managerRef.current.activateUser(session.userId)
        let stored: unknown = {}
        try {
          const raw = window.localStorage.getItem(creationStorageKeys(session.userId).preferences)
          stored = raw ? JSON.parse(raw) : {}
        } catch {
          stored = {}
        }
        const preferences = normalizeCreationPreferences(stored, session)
        const imageStore = createCreationHistoryStore(session.userId, 'image')
        const videoStore = createCreationHistoryStore(session.userId, 'video')
        imageStoreRef.current = imageStore
        videoStoreRef.current = videoStore
        const [images, videos] = await Promise.all([imageStore.list(), videoStore.list()])
        if (cancelled) return
        setImageHistory(images)
        setVideoHistory(videos)
        setState({ status: 'ready', session, preferences })
        if (preferences.tokenId) {
          try {
            await loadRuntimeToken(preferences.tokenId)
          } catch {
            // The visible token error keeps generation disabled.
          }
        }
      } catch (error) {
        if (!cancelled) setState({ status: 'error', message: error instanceof Error ? error.message : 'AI 创作工具加载失败' })
      }
    })()
    return () => {
      cancelled = true
      managerRef.current.dispose()
    }
  }, [])

  if (state.status === 'loading') {
    return <div className="creation-root-state" role="status">正在载入当前账号配置...</div>
  }
  if (state.status === 'error') {
    return <div className="creation-root-state is-error" role="alert">{state.message}</div>
  }

  const updatePreferences = (preferences: CreationPreferences) => {
    const normalized = normalizeCreationPreferences(preferences, state.session)
    try {
      window.localStorage.setItem(
        creationStorageKeys(state.session.userId).preferences,
        serializeCreationPreferences(normalized),
      )
    } catch {
      // In-memory preferences remain usable when browser storage is unavailable.
    }
    setState({ ...state, preferences: normalized })
  }

  const handleTokenChange = async (tokenId: number) => {
    const preferences = normalizeCreationPreferences({ ...state.preferences, tokenId }, state.session)
    updatePreferences(preferences)
    await loadRuntimeToken(tokenId)
  }

  const refreshAccountSnapshot = async () => {
    try {
      const refreshed = await loadCreationSession()
      if (refreshed.userId !== state.session.userId) return
      setState((current) => {
        if (current.status !== 'ready' || current.session.userId !== refreshed.userId) return current
        const refreshedPreferences = normalizeCreationPreferences(current.preferences, refreshed)
        if (!findCreationToken(refreshed, refreshedPreferences.tokenId)) {
          managerRef.current.clearRuntimeTokenKey()
          setRuntimeTokenSuffix('')
        }
        return { status: 'ready', session: refreshed, preferences: refreshedPreferences }
      })
    } catch {
      // Generation results remain valid when a follow-up account refresh fails.
    }
  }

  const withRuntimeRelay = <T,>(run: (relay: ReturnType<typeof createRelayClient>, signal: AbortSignal) => Promise<T>) => {
    const key = managerRef.current.getRuntimeTokenKey()
    if (!key) return Promise.reject(new Error('请先选择并载入有效令牌'))
    const controller = new AbortController()
    const untrack = managerRef.current.trackRequest(controller)
    return run(createRelayClient(key), controller.signal).finally(async () => {
      untrack()
      await refreshAccountSnapshot()
    })
  }

  const selectedToken = findCreationToken(state.session, state.preferences.tokenId)
  const tokenName = selectedToken?.name

  const generateImages = async (request: GenerateImageRequest): Promise<string[]> => {
    const record: CreationHistoryRecord = {
      id: historyId('image'),
      kind: 'image',
      status: 'pending',
      model: request.model.model,
      prompt: request.prompt,
      createdAt: Date.now(),
      tokenName,
      params: { count: request.count, size: request.size, quality: request.quality, referenceCount: request.imageDataUrls?.length ?? 0 },
    }
    const store = imageStoreRef.current
    if (store) setImageHistory(await store.upsert(record))
    try {
      const urls = await withRuntimeRelay((relay, signal) => relay.generateImages({
        model: request.model.model,
        prompt: request.prompt,
        count: request.count,
        size: request.size,
        quality: request.quality,
        imageDataUrls: request.imageDataUrls,
      }, { signal }))
      if (store) setImageHistory(await store.upsert({ ...record, status: 'success', resultUrls: urls }))
      return urls
    } catch (error) {
      const message = error instanceof Error ? error.message : '图片生成失败'
      if (store) setImageHistory(await store.upsert({ ...record, status: 'failed', error: message }))
      throw error
    }
  }

  const reverseImage = (request: ReverseImageRequest): Promise<string> => withRuntimeRelay((relay, signal) => (
    relay.reverseImage({
      model: request.model.model,
      imageDataUrl: request.imageDataUrl,
      instruction: request.instruction,
    }, { signal })
  ))

  const generateVideo = async (request: GenerateVideoRequest): Promise<string> => {
    let taskId: string | undefined
    const record: CreationHistoryRecord = {
      id: historyId('video'),
      kind: 'video',
      status: 'pending',
      model: request.model.model,
      prompt: request.prompt,
      createdAt: Date.now(),
      tokenName,
      params: {
        duration: request.duration,
        ratio: request.ratio,
        resolution: request.resolution,
        generateAudio: request.generateAudio,
        watermark: request.watermark,
      },
    }
    const store = videoStoreRef.current
    if (store) setVideoHistory(await store.upsert(record))
    try {
      const url = await withRuntimeRelay(async (relay, signal) => {
        const task = await relay.createVideoTask(request, { signal })
        taskId = task.id
        if (store) setVideoHistory(await store.upsert({ ...record, taskId }))
        return waitForVideoTask(relay, task, { signal })
      })
      if (store) setVideoHistory(await store.upsert({ ...record, taskId, status: 'success', resultUrls: [url] }))
      return url
    } catch (error) {
      const message = error instanceof Error ? error.message : '视频生成失败'
      if (store) setVideoHistory(await store.upsert({ ...record, taskId, status: 'failed', error: message }))
      throw error
    }
  }

  const deleteHistory = async (kind: CreationHistoryKind, id: string) => {
    const store = kind === 'image' ? imageStoreRef.current : videoStoreRef.current
    if (!store) return
    const records = await store.remove(id)
    if (kind === 'image') setImageHistory(records)
    else setVideoHistory(records)
  }

  return (
    <CreationToolWorkbench
      session={state.session}
      preferences={state.preferences}
      runtimeTokenKeyLoaded={Boolean(runtimeTokenSuffix)}
      runtimeTokenSuffix={runtimeTokenSuffix}
      tokenError={tokenError}
      imageHistory={imageHistory}
      videoHistory={videoHistory}
      onPreferencesChange={updatePreferences}
      onTokenChange={handleTokenChange}
      onLoadTokenKey={loadRuntimeToken}
      onGenerateImages={generateImages}
      onReverseImage={reverseImage}
      onGenerateVideo={generateVideo}
      onDeleteHistory={deleteHistory}
    />
  )
}
