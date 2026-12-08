import type { DashboardChartPreferences, DashboardFilters } from './types'

export const ROLE = {
  GUEST: 0,
  USER: 1,
  ADMIN: 10,
  SUPER_ADMIN: 100,
} as const

export type RoleValue = (typeof ROLE)[keyof typeof ROLE]

export const TIME_GRANULARITY_STORAGE_KEY = 'data_export_default_time'
export const DASHBOARD_CHART_PREFERENCES_STORAGE_KEY =
  'dashboard_models_chart_preferences'
export const DEFAULT_TIME_GRANULARITY = 'hour' as const
export const MAX_CHART_TREND_POINTS = 7

export const DEFAULT_DASHBOARD_CHART_PREFERENCES: DashboardChartPreferences = {
  consumptionDistributionChart: 'bar',
  modelAnalyticsChart: 'trend',
  defaultTimeRangeDays: 1,
  defaultTimeGranularity: DEFAULT_TIME_GRANULARITY,
}

export const TIME_RANGE_BY_GRANULARITY = {
  hour: 1,
  day: 7,
  week: 30,
} as const

export const TIME_GRANULARITY_OPTIONS = [
  { label: '小时', value: 'hour' },
  { label: '按日', value: 'day' },
  { label: '按周', value: 'week' },
] as const

export const TIME_RANGE_PRESETS = [
  { label: '近 1 天', days: 1 },
  { label: '近 7 天', days: 7 },
  { label: '近 14 天', days: 14 },
  { label: '近 29 天', days: 29 },
] as const

export const CONSUMPTION_DISTRIBUTION_CHART_OPTIONS = [
  { value: 'bar', label: '柱状图' },
  { value: 'area', label: '面积图' },
] as const

export const MODEL_ANALYTICS_CHART_OPTIONS = [
  { value: 'trend', label: '调用趋势' },
  { value: 'proportion', label: '调用次数占比' },
  { value: 'top', label: '调用次数排行' },
] as const

export const EMPTY_DASHBOARD_FILTERS: DashboardFilters = {
  start_timestamp: undefined,
  end_timestamp: undefined,
  time_granularity: 'hour',
  username: '',
}

export type DashboardSectionId = 'overview' | 'models' | 'users'

export const DASHBOARD_SECTION_IDS: DashboardSectionId[] = ['overview', 'models', 'users']

export const DASHBOARD_DEFAULT_SECTION: DashboardSectionId = 'overview'

export const ANNOUNCEMENTS = [
  {
    type: 'success' as const,
    content: '欢迎使用 中转站 API',
    extra: '系统运行正常',
  },
  {
    type: 'warning' as const,
    content: '有新模型可用',
    extra: '可前往模型列表查看',
  },
]

export const FAQS = [
  {
    question: '中转站 API 是什么？',
    answer: '中转站 API 是用于管理、分发和监控 API 调用的平台。',
  },
  {
    question: '如何获取 API 密钥？',
    answer: '可以在“令牌管理”中创建和管理 API 密钥。',
  },
  {
    question: '如何查看使用日志？',
    answer: '可以在“使用日志”中查看历史调用记录。',
  },
  {
    question: '如何查看自己的用量？',
    answer: '当前数据看板会展示登录用户自己的用量、模型偏好和消费趋势。',
  },
]

export const API_INFO = [
  {
    url: '/api/openai/v1/chat/completions',
    route: '/v1/chat/completions',
    description: '聊天补全',
    color: '#409eff',
  },
  {
    url: '/api/openai/v1/completions',
    route: '/v1/completions',
    description: '文本补全',
    color: '#67c23a',
  },
  {
    url: '/api/openai/v1/images/generations',
    route: '/v1/images/generations',
    description: '图像生成',
    color: '#e6a23c',
  },
  {
    url: '/api/openai/v1/embeddings',
    route: '/v1/embeddings',
    description: '向量嵌入',
    color: '#f56c6c',
  },
]
