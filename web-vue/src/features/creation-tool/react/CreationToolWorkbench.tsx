import { useMemo, useState } from 'react'
import {
  Check,
  Clipboard,
  History,
  Image as ImageIcon,
  LoaderCircle,
  Plus,
  ScanSearch,
  Sparkles,
  Trash2,
  Upload,
  Video,
  X,
} from 'lucide-react'
import {
  filterUsableCreationModelsByTag,
  findCreationToken,
  isActiveCreationToken,
  type CreationModel,
  type CreationSession,
} from '../bridge/creation-tool-api'
import { resolveVideoEndpoint } from '../bridge/relay-client'
import type { CreationPreferences } from '../bridge/creation-tool-config'
import type { CreationHistoryKind, CreationHistoryRecord } from '../bridge/creation-history'
import CurrentStationConfigPanel from './components/CurrentStationConfigPanel'

type ToolTab = 'image' | 'video' | 'reverse'

export interface GenerateImageRequest {
  model: CreationModel
  prompt: string
  count: number
  size: string
  quality: string
  imageDataUrls?: string[]
}

export interface ReverseImageRequest {
  model: CreationModel
  imageDataUrl: string
  instruction: string
}

export interface GenerateVideoRequest {
  model: CreationModel
  prompt: string
  duration: number
  ratio: string
  resolution: string
  generateAudio: boolean
  watermark: boolean
  imageDataUrls?: string[]
}

interface CreationToolWorkbenchProps {
  session: CreationSession
  preferences: CreationPreferences
  runtimeTokenKeyLoaded: boolean
  runtimeTokenSuffix?: string
  tokenError?: string
  imageHistory: CreationHistoryRecord[]
  videoHistory: CreationHistoryRecord[]
  onPreferencesChange: (preferences: CreationPreferences) => void
  onTokenChange: (tokenId: number) => Promise<void>
  onLoadTokenKey: (tokenId: number) => Promise<void>
  onGenerateImages: (request: GenerateImageRequest) => Promise<string[]>
  onReverseImage: (request: ReverseImageRequest) => Promise<string>
  onGenerateVideo: (request: GenerateVideoRequest) => Promise<string>
  onDeleteHistory: (kind: CreationHistoryKind, id: string) => Promise<void>
}

const tabs: Array<{ id: ToolTab; label: string; icon: typeof ImageIcon }> = [
  { id: 'image', label: '生图工作台', icon: ImageIcon },
  { id: 'video', label: '视频工作台', icon: Video },
  { id: 'reverse', label: '图片反推提示词', icon: ScanSearch },
]

function readFileAsDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(typeof reader.result === 'string' ? reader.result : '')
    reader.onerror = () => reject(new Error('文件读取失败'))
    reader.readAsDataURL(file)
  })
}

interface ReferenceImage {
  name: string
  dataUrl: string
}

function ReferenceImagePicker({
  label,
  references,
  onChange,
  disabled = false,
}: {
  label: string
  references: ReferenceImage[]
  onChange: (references: ReferenceImage[]) => void
  disabled?: boolean
}) {
  const addFiles = (files: FileList | null) => {
    if (disabled) return
    const available = Math.max(0, 9 - references.length)
    const selected = Array.from(files ?? []).slice(0, available)
    if (selected.length === 0) return
    void Promise.all(selected.map(async (file) => ({ name: file.name, dataUrl: await readFileAsDataUrl(file) })))
      .then((next) => onChange([...references, ...next]))
  }

  return (
    <div className="creation-reference-picker" aria-label={label}>
      <label className={`creation-upload-zone creation-upload-compact${disabled ? ' is-disabled' : ''}`} aria-disabled={disabled}>
        <Upload size={20} /><span>添加参考图片</span>
        <input type="file" accept="image/*" multiple onChange={(event) => {
          addFiles(event.target.files)
          event.target.value = ''
        }} disabled={disabled} />
      </label>
      {disabled ? <InlineNotice type="info">参考图片功能暂不可用：需所选模型和渠道明确支持参考图输入，并且图片具备上游可访问的 HTTPS 地址。</InlineNotice> : null}
      {references.length ? (
        <div className="creation-reference-summary">
          <span>已添加 {references.length} 张参考图片</span>
          <div className="creation-reference-grid">
            {references.map((reference, index) => (
              <figure key={`${reference.name}-${reference.dataUrl}`}>
                <img src={reference.dataUrl} alt={`参考图片 ${index + 1}`} />
                <button
                  type="button"
                  className="creation-reference-remove"
                  title={`移除 ${reference.name}`}
                  aria-label={`移除参考图片 ${index + 1}`}
                  onClick={() => onChange(references.filter((_, itemIndex) => itemIndex !== index))}
                ><X size={14} /></button>
                <figcaption title={reference.name}>{reference.name}</figcaption>
              </figure>
            ))}
          </div>
        </div>
      ) : null}
    </div>
  )
}

function ModelSelect({
  models,
  label,
  value,
  onChange,
}: {
  models: CreationModel[]
  label: string
  value: string
  onChange: (value: string) => void
}) {
  return (
    <label className="creation-field">
      <span>{label}</span>
      <select disabled={models.length === 0} value={value} onChange={(event) => onChange(event.target.value)}>
        {models.length === 0 ? <option value="">暂无可用模型</option> : null}
        {models.map((model) => <option key={model.model} value={model.model}>{model.model}</option>)}
      </select>
    </label>
  )
}

function CapabilityEmpty({ children }: { children: string }) {
  return (
    <div className="creation-empty-state" role="status">
      <span><Sparkles size={18} /></span>
      <strong>{children}</strong>
    </div>
  )
}

function InlineNotice({ type, children }: { type: 'error' | 'success' | 'info'; children: string }) {
  return <div className={`creation-inline-notice is-${type}`} role={type === 'error' ? 'alert' : 'status'}>{children}</div>
}

function formatDate(value: number): string {
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(value)
}

function HistoryDialog({
  title,
  records,
  onClose,
  onDelete,
}: {
  title: string
  records: CreationHistoryRecord[]
  onClose: () => void
  onDelete: (kind: CreationHistoryKind, id: string) => Promise<void>
}) {
  return (
    <div className="creation-modal-backdrop" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="creation-history-modal" role="dialog" aria-modal="true" aria-label={title}>
        <header className="creation-history-header">
          <div><span className="creation-kicker">HISTORY</span><h2>{title}</h2></div>
          <button type="button" className="creation-icon-button" title="关闭" onClick={onClose}><X size={18} /></button>
        </header>
        {records.length === 0 ? (
          <div className="creation-history-empty"><History size={22} /><span>暂无历史记录</span></div>
        ) : (
          <div className="creation-history-list">
            {records.map((record) => (
              <article key={record.id} className="creation-history-row">
                <div className="creation-history-meta">
                  <span className={`creation-history-status is-${record.status}`}>
                    {record.status === 'pending' ? '处理中' : record.status === 'success' ? '成功' : '失败'}
                  </span>
                  <strong>{record.model}</strong>
                  <time>{formatDate(record.createdAt)}</time>
                </div>
                <p>{record.prompt}</p>
                {record.error ? <InlineNotice type="error">{record.error}</InlineNotice> : null}
                {record.resultUrls?.length ? (
                  record.kind === 'image' ? (
                    <div className="creation-history-images">
                      {record.resultUrls.map((url) => <img key={url} src={url} alt="历史生成结果" />)}
                    </div>
                  ) : <video controls preload="metadata" src={record.resultUrls[0]} />
                ) : null}
                <button type="button" className="creation-danger-icon" title="删除记录" onClick={() => void onDelete(record.kind, record.id)}>
                  <Trash2 size={16} />
                </button>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}

export default function CreationToolWorkbench({
  session,
  preferences,
  runtimeTokenKeyLoaded,
  runtimeTokenSuffix,
  tokenError,
  imageHistory,
  videoHistory,
  onPreferencesChange,
  onTokenChange,
  onLoadTokenKey,
  onGenerateImages,
  onReverseImage,
  onGenerateVideo,
  onDeleteHistory,
}: CreationToolWorkbenchProps) {
  const [tab, setTab] = useState<ToolTab>('image')
  const [historyKind, setHistoryKind] = useState<CreationHistoryKind | null>(null)
  const [imagePrompt, setImagePrompt] = useState('')
  const [imageCount, setImageCount] = useState(1)
  const [imageResult, setImageResult] = useState<string[]>([])
  const [imageBusy, setImageBusy] = useState(false)
  const [imageError, setImageError] = useState('')
  const [imageReferences, setImageReferences] = useState<ReferenceImage[]>([])
  const [videoPrompt, setVideoPrompt] = useState('')
  const [videoResult, setVideoResult] = useState('')
  const [videoBusy, setVideoBusy] = useState(false)
  const [videoError, setVideoError] = useState('')
  const [videoReferences, setVideoReferences] = useState<ReferenceImage[]>([])
  const [reverseFile, setReverseFile] = useState<{ name: string; dataUrl: string } | null>(null)
  const [reverseInstruction, setReverseInstruction] = useState('')
  const [reverseResult, setReverseResult] = useState('')
  const [reverseBusy, setReverseBusy] = useState(false)
  const [reverseError, setReverseError] = useState('')
  const [copied, setCopied] = useState(false)

  const selectedToken = findCreationToken(session, preferences.tokenId)
  const imageModels = useMemo(
    () => filterUsableCreationModelsByTag(session.models, '图片', selectedToken),
    [session.models, selectedToken],
  )
  const videoModels = useMemo(
    () => filterUsableCreationModelsByTag(session.models, '视频', selectedToken),
    [session.models, selectedToken],
  )
  const reverseModels = useMemo(
    () => filterUsableCreationModelsByTag(session.models, '多模态模型', selectedToken),
    [session.models, selectedToken],
  )
  const imageModelName = imageModels.some((model) => model.model === preferences.imageModel)
    ? preferences.imageModel!
    : imageModels[0]?.model ?? ''
  const videoModelName = videoModels.some((model) => model.model === preferences.videoModel)
    ? preferences.videoModel!
    : videoModels[0]?.model ?? ''
  const reverseModelName = reverseModels.some((model) => model.model === preferences.reverseModel)
    ? preferences.reverseModel!
    : reverseModels[0]?.model ?? ''
  const imageModel = imageModels.find((model) => model.model === imageModelName)
  const videoModel = videoModels.find((model) => model.model === videoModelName)
  const videoEndpointAvailable = Boolean(videoModel && resolveVideoEndpoint(videoModel))
  const reverseModel = reverseModels.find((model) => model.model === reverseModelName)

  const runImage = async () => {
    if (!imageModel || !imagePrompt.trim()) return
    setImageBusy(true)
    setImageError('')
    try {
      setImageResult(await onGenerateImages({
        model: imageModel,
        prompt: imagePrompt.trim(),
        count: imageCount,
        size: preferences.imageSize ?? '1024x1024',
        quality: preferences.imageQuality ?? 'standard',
        imageDataUrls: imageReferences.map((reference) => reference.dataUrl),
      }))
    } catch (error) {
      setImageError(error instanceof Error ? error.message : '图片生成失败')
    } finally {
      setImageBusy(false)
    }
  }

  const runVideo = async () => {
    if (!videoModel || !videoPrompt.trim()) return
    setVideoBusy(true)
    setVideoError('')
    try {
      setVideoResult(await onGenerateVideo({
        model: videoModel,
        prompt: videoPrompt.trim(),
        duration: preferences.videoDuration ?? 5,
        ratio: preferences.videoRatio ?? '16:9',
        resolution: preferences.videoResolution ?? '720p',
        generateAudio: true,
        watermark: false,
        imageDataUrls: videoReferences.map((reference) => reference.dataUrl),
      }))
    } catch (error) {
      setVideoError(error instanceof Error ? error.message : '视频生成失败')
    } finally {
      setVideoBusy(false)
    }
  }

  const runReverse = async () => {
    if (!reverseModel || !reverseFile) return
    setReverseBusy(true)
    setReverseError('')
    setReverseResult('')
    try {
      setReverseResult(await onReverseImage({
        model: reverseModel,
        imageDataUrl: reverseFile.dataUrl,
        instruction: reverseInstruction.trim(),
      }))
    } catch (error) {
      setReverseError(error instanceof Error ? error.message : '图片分析失败')
    } finally {
      setReverseBusy(false)
    }
  }

  const renderImageWorkbench = () => (
    <section className="creation-workbench" aria-label="生图工作台">
      <div className="creation-workbench-toolbar">
        <div><span className="creation-kicker">IMAGE</span><h2>生图工作台</h2></div>
        <div className="creation-command-group">
          <button type="button" className="creation-icon-button" title="新建" onClick={() => { setImagePrompt(''); setImageResult([]); setImageError(''); setImageReferences([]) }}><Plus size={17} /></button>
          <button type="button" className="creation-secondary-button" onClick={() => setHistoryKind('image')}><History size={16} /> 历史</button>
        </div>
      </div>
      <div className="creation-compose-grid">
        <div className="creation-compose-main">
          <label className="creation-field creation-prompt-field">
            <span>图片提示词</span>
            <textarea value={imagePrompt} onChange={(event) => setImagePrompt(event.target.value)} rows={8} placeholder="描述主体、场景、构图、光线和风格" />
          </label>
          <ReferenceImagePicker label="生图参考图片" references={imageReferences} onChange={setImageReferences} disabled />
          {imageError ? <InlineNotice type="error">{imageError}</InlineNotice> : null}
          {imageResult.length ? (
            <div className="creation-result-grid" aria-label="图片生成结果">
              {imageResult.map((url) => <img key={url} src={url} alt="生成图片" />)}
            </div>
          ) : null}
        </div>
        <aside className="creation-parameters" aria-label="图片生成参数">
          <ModelSelect models={imageModels} label="图片模型" value={imageModelName} onChange={(value) => onPreferencesChange({ ...preferences, imageModel: value })} />
          <label className="creation-field"><span>尺寸</span><select value={preferences.imageSize ?? '1024x1024'} onChange={(event) => onPreferencesChange({ ...preferences, imageSize: event.target.value })}><option>1024x1024</option><option>1536x1024</option><option>1024x1536</option></select></label>
          <label className="creation-field"><span>质量</span><select value={preferences.imageQuality ?? 'standard'} onChange={(event) => onPreferencesChange({ ...preferences, imageQuality: event.target.value })}><option value="standard">标准</option><option value="high">高清</option></select></label>
          <label className="creation-field"><span>生成数量</span><input type="number" min="1" max="4" value={imageCount} onChange={(event) => setImageCount(Math.min(4, Math.max(1, Number(event.target.value) || 1)))} /></label>
          <button data-action="generate-image" type="button" className="creation-primary-button" disabled={imageBusy || !runtimeTokenKeyLoaded || !imageModel || !imagePrompt.trim()} onClick={() => void runImage()}>
            {imageBusy ? <LoaderCircle className="creation-spin" size={17} /> : <Sparkles size={17} />}{imageBusy ? '生成中' : '开始生成'}
          </button>
        </aside>
      </div>
      {imageModels.length === 0 ? <CapabilityEmpty>当前中转站未登记可用且已定价的图片生成模型</CapabilityEmpty> : null}
    </section>
  )

  const renderVideoWorkbench = () => (
    <section className="creation-workbench" aria-label="视频工作台">
      <div className="creation-workbench-toolbar">
        <div><span className="creation-kicker">VIDEO</span><h2>视频工作台</h2></div>
        <button type="button" className="creation-secondary-button" onClick={() => setHistoryKind('video')}><History size={16} /> 历史</button>
      </div>
      <div className="creation-compose-grid">
        <div className="creation-compose-main">
          <label className="creation-field creation-prompt-field"><span>视频提示词</span><textarea value={videoPrompt} onChange={(event) => setVideoPrompt(event.target.value)} rows={8} placeholder="描述镜头运动、主体动作、场景和节奏" /></label>
          <ReferenceImagePicker label="视频参考图片" references={videoReferences} onChange={setVideoReferences} disabled />
          {videoError ? <InlineNotice type="error">{videoError}</InlineNotice> : null}
          {videoResult ? <video className="creation-video-result" controls preload="metadata" src={videoResult} /> : null}
        </div>
        <aside className="creation-parameters" aria-label="视频生成参数">
          <ModelSelect models={videoModels} label="视频模型" value={videoModelName} onChange={(value) => onPreferencesChange({ ...preferences, videoModel: value })} />
          <label className="creation-field"><span>画面比例</span><select value={preferences.videoRatio ?? '16:9'} onChange={(event) => onPreferencesChange({ ...preferences, videoRatio: event.target.value })}><option>16:9</option><option>9:16</option><option>1:1</option></select></label>
          <label className="creation-field"><span>时长</span><select value={preferences.videoDuration ?? 5} onChange={(event) => onPreferencesChange({ ...preferences, videoDuration: Number(event.target.value) })}><option value="5">5 秒</option><option value="10">10 秒</option></select></label>
          <label className="creation-field"><span>分辨率</span><select value={preferences.videoResolution ?? '720p'} onChange={(event) => onPreferencesChange({ ...preferences, videoResolution: event.target.value })}><option>720p</option><option>1080p</option></select></label>
          <button type="button" className="creation-primary-button" disabled={videoBusy || !runtimeTokenKeyLoaded || !videoModel || !videoEndpointAvailable || !videoPrompt.trim()} onClick={() => void runVideo()}>
            {videoBusy ? <LoaderCircle className="creation-spin" size={17} /> : <Sparkles size={17} />}{videoBusy ? '任务处理中' : '开始生成'}
          </button>
        </aside>
      </div>
      {videoModels.length === 0 ? <CapabilityEmpty>当前中转站未登记可用且已定价的视频生成模型</CapabilityEmpty> : null}
      {videoModel && !videoEndpointAvailable ? <InlineNotice type="info">当前渠道未登记可用的视频接口</InlineNotice> : null}
    </section>
  )

  const renderReverseWorkbench = () => (
    <section className="creation-workbench" aria-label="图片反推提示词">
      <div className="creation-workbench-toolbar"><div><span className="creation-kicker">VISION</span><h2>图片反推提示词</h2></div></div>
      <div className="creation-compose-grid">
        <div className="creation-compose-main">
          <label className="creation-upload-zone creation-upload-large">
            {reverseFile ? <img className="creation-upload-preview" src={reverseFile.dataUrl} alt="待分析图片" /> : <ScanSearch size={24} />}
            <span>{reverseFile?.name || '选择待分析图片'}</span>
            <input type="file" accept="image/*" onChange={(event) => {
              const file = event.target.files?.[0]
              if (!file) return
              void readFileAsDataUrl(file).then((dataUrl) => setReverseFile({ name: file.name, dataUrl }))
            }} />
          </label>
          <label className="creation-field"><span>补充要求</span><input value={reverseInstruction} onChange={(event) => setReverseInstruction(event.target.value)} placeholder="可选，例如：输出适合电商主图的中文提示词" /></label>
          <label className="creation-field creation-prompt-field creation-result-field">
            <span>分析结果</span>
            <textarea rows={9} readOnly value={reverseResult} placeholder="分析结果将在这里显示" />
            {reverseResult ? <button type="button" className="creation-copy-button" title="复制结果" onClick={() => {
              void navigator.clipboard.writeText(reverseResult).then(() => { setCopied(true); window.setTimeout(() => setCopied(false), 1200) })
            }}>{copied ? <Check size={16} /> : <Clipboard size={16} />}</button> : null}
          </label>
          {reverseError ? <InlineNotice type="error">{reverseError}</InlineNotice> : null}
        </div>
        <aside className="creation-parameters">
          <ModelSelect models={reverseModels} label="图片理解模型" value={reverseModelName} onChange={(value) => onPreferencesChange({ ...preferences, reverseModel: value })} />
          <button type="button" className="creation-primary-button" disabled={reverseBusy || !runtimeTokenKeyLoaded || !reverseModel || !reverseFile} onClick={() => void runReverse()}>
            {reverseBusy ? <LoaderCircle className="creation-spin" size={17} /> : <ScanSearch size={17} />}{reverseBusy ? '分析中' : '开始分析'}
          </button>
        </aside>
      </div>
      {reverseModels.length === 0 ? <CapabilityEmpty>当前中转站未登记支持图片输入的文本模型</CapabilityEmpty> : null}
    </section>
  )

  return (
    <div className="creation-tool-shell">
      <header className="creation-tool-header">
        <div><span className="creation-kicker">AI CREATION</span><h1>AI 创作小工具</h1></div>
        <span className={`creation-header-status ${runtimeTokenKeyLoaded ? 'is-ready' : ''}`}>{runtimeTokenKeyLoaded ? '账号已连接' : '等待账号令牌'}</span>
      </header>
      {tokenError ? <InlineNotice type="error">{tokenError}</InlineNotice> : null}
      {!session.tokens.some(isActiveCreationToken) ? <InlineNotice type="info">当前账号没有可用令牌，请先到令牌管理创建或启用令牌。</InlineNotice> : null}
      <div className="creation-tabs" role="tablist" aria-label="AI 创作工具功能">
        {tabs.map(({ id, label, icon: Icon }) => (
          <button key={id} type="button" role="tab" aria-selected={tab === id} className={tab === id ? 'is-active' : ''} onClick={() => setTab(id)}><Icon size={17} /><span>{label}</span></button>
        ))}
      </div>
      <div className="creation-tool-layout">
        <div className="creation-main-column">
          {tab === 'image' ? renderImageWorkbench() : null}
          {tab === 'video' ? renderVideoWorkbench() : null}
          {tab === 'reverse' ? renderReverseWorkbench() : null}
        </div>
        <CurrentStationConfigPanel
          session={session}
          preferences={preferences}
          runtimeTokenKeyLoaded={runtimeTokenKeyLoaded}
          runtimeTokenSuffix={runtimeTokenSuffix}
          tokenError={tokenError}
          onTokenChange={onTokenChange}
          onLoadTokenKey={onLoadTokenKey}
        />
      </div>
      {historyKind ? (
        <HistoryDialog
          title={historyKind === 'image' ? '图片生成历史' : '视频生成历史'}
          records={historyKind === 'image' ? imageHistory : videoHistory}
          onClose={() => setHistoryKind(null)}
          onDelete={onDeleteHistory}
        />
      ) : null}
    </div>
  )
}
