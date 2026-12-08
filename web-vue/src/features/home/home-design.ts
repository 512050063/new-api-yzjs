export const homeGatewayBaseUrl = 'https://opc.xiangpiaotianxia.cn:8475/token-api'

export const endpointSwitchIntervalMs = 2800
export const endpointScrollDurationMs = 180

export const homeEndpointOptions = [
  '/v1/chat/completions',
  '/v1/completions',
  '/v1/embeddings',
  '/v1/models',
  '/v1/images/generations',
  '/v1/audio/transcriptions',
  '/v1/messages',
]

export type ProviderIconKey =
  | 'openai'
  | 'anthropic'
  | 'gemini'
  | 'deepseek'
  | 'qwen'
  | 'glm'
  | 'moonshot'
  | 'hunyuan'
  | 'azure'
  | 'volcano'
  | 'cohere'
  | 'minimax'
  | 'spark'
  | 'more'

export const homeProviderLogos: Array<{
  name: string
  iconKey: ProviderIconKey
  colorLight: string
  colorDark: string
}> = [
  { name: 'OpenAI', iconKey: 'openai', colorLight: '#111827', colorDark: '#f8fafc' },
  { name: 'Claude', iconKey: 'anthropic', colorLight: '#111827', colorDark: '#f4f0ea' },
  { name: 'Gemini', iconKey: 'gemini', colorLight: '#4285f4', colorDark: '#8ab4f8' },
  { name: 'DeepSeek', iconKey: 'deepseek', colorLight: '#2563eb', colorDark: '#5b8cff' },
  { name: 'Qwen', iconKey: 'qwen', colorLight: '#6d28d9', colorDark: '#8b5cf6' },
  { name: 'GLM', iconKey: 'glm', colorLight: '#0891b2', colorDark: '#22d3ee' },
  { name: 'Moonshot', iconKey: 'moonshot', colorLight: '#111827', colorDark: '#e5e7eb' },
  { name: 'Hunyuan', iconKey: 'hunyuan', colorLight: '#0f9f6e', colorDark: '#31d48a' },
  { name: 'Azure AI', iconKey: 'azure', colorLight: '#0078d4', colorDark: '#38bdf8' },
  { name: 'Volcano', iconKey: 'volcano', colorLight: '#ef4444', colorDark: '#fb7185' },
  { name: 'Cohere', iconKey: 'cohere', colorLight: '#14b8a6', colorDark: '#5eead4' },
  { name: 'Minimax', iconKey: 'minimax', colorLight: '#f59e0b', colorDark: '#fbbf24' },
  { name: 'Spark', iconKey: 'spark', colorLight: '#dc2626', colorDark: '#f87171' },
  { name: '30+', iconKey: 'more', colorLight: '#111827', colorDark: '#f8fafc' },
]

export const homeFeatureCards = [
  {
    title: '统一模型路由',
    description: '把 OpenAI、Claude、Gemini、DeepSeek 等模型接入同一套 API 网关，前端和业务侧只认一个入口。',
  },
  {
    title: '密钥与额度控制',
    description: '按用户、分组和令牌管理额度、速率与有效期，让 API Key 可控、可追踪、可回收。',
  },
  {
    title: '调用日志与成本看板',
    description: '集中查看模型、渠道、消耗、延迟和错误信息，方便定位异常调用和优化成本。',
  },
]

export const homeSteps = [
  {
    title: '创建 API Key',
    description: '在控制台生成业务密钥，并按用户或项目配置额度。',
  },
  {
    title: '替换 Base URL',
    description: `把 SDK 或请求中的接口基址替换为 ${homeGatewayBaseUrl}。`,
  },
  {
    title: '查看调用状态',
    description: '在控制台按模型、渠道和用户追踪消耗、延迟与失败原因。',
  },
]
