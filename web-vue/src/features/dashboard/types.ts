// ============================================================================
// Dashboard Stats Types
// ============================================================================

export interface ApiResponse<T = unknown> {
  success: boolean
  message: string
  data?: T
}

export interface RecentLogItem {
  id?: number
  userId?: number
  type?: number
  content?: string
  createdAt?: string
}

export interface ChannelStatItem {
  type?: string
  count?: number
  enabled?: number
}

export interface UserStatItem {
  role?: string
  count?: number
}

export interface DashboardStats {
  totalUsers: number
  activeUsers: number
  totalChannels: number
  enabledChannels: number
  totalTokens: number
  totalQuota: number
  usedQuota: number
  totalRequests: number
  totalRevenue: number
  recentLogs: RecentLogItem[]
  channelStats: ChannelStatItem[]
  userStats: UserStatItem[]
}

export interface MemoryInfo {
  total: number
  free: number
  max: number
  used: number
}

export interface CpuInfo {
  availableProcessors: number
}

export interface DatabaseInfo {
  status: string
}

export interface SystemStatus {
  timestamp: number
  memory: MemoryInfo
  cpu: CpuInfo
  database: DatabaseInfo
}

// ============================================================================
// Quota & Usage Data Types
// ============================================================================

export interface QuotaDataItem {
  id?: number
  userId?: number
  user_id?: number
  username?: string
  modelName?: string
  model_name?: string
  createdAt: string
  created_at?: string
  tokenUsed?: number
  token_used?: number
  count?: number
  quota?: number
}

export interface QuotaDataResponse {
  success: boolean
  message: string
  data?: QuotaDataItem[]
}

// ============================================================================
// Uptime Monitoring Types
// ============================================================================

export interface UptimeMonitor {
  name: string
  uptime: number
  status: number
  group?: string
}

export interface UptimeGroupResult {
  categoryName: string
  monitors: UptimeMonitor[]
}

export interface UptimeStatusResponse {
  success: boolean
  message?: string
  data?: UptimeGroupResult[]
}

// ============================================================================
// Dashboard Filter Types
// ============================================================================

export type TimeGranularity = 'hour' | 'day' | 'week'

export interface DashboardFilters {
  start_timestamp?: Date
  end_timestamp?: Date
  time_granularity?: TimeGranularity
  username?: string
}

export type ConsumptionDistributionChartType = 'bar' | 'area'

export type ModelAnalyticsChartTab = 'trend' | 'proportion' | 'top'

export interface DashboardChartPreferences {
  consumptionDistributionChart: ConsumptionDistributionChartType
  modelAnalyticsChart: ModelAnalyticsChartTab
  defaultTimeRangeDays: number
  defaultTimeGranularity: TimeGranularity
}

// ============================================================================
// API Info Types
// ============================================================================

export interface ApiInfoItem {
  url: string
  route: string
  description: string
  color: string
}

export interface PingStatus {
  latency: number | null
  testing: boolean
  error: boolean
}

export type PingStatusMap = Record<string, PingStatus>

// ============================================================================
// Chart Types
// ============================================================================

type VChartSpec = Record<string, any>

export interface ProcessedChartData {
  spec_pie: VChartSpec
  spec_line: VChartSpec
  spec_area: VChartSpec
  spec_model_line: VChartSpec
  spec_rank_bar: VChartSpec
  totalQuotaDisplay: string
  totalCountDisplay: string
}

export interface ProcessedUserChartData {
  spec_user_rank: VChartSpec
  spec_user_trend: VChartSpec
}

// ============================================================================
// Announcement Types
// ============================================================================

export interface AnnouncementItem {
  id?: number
  content: string
  publishDate?: string
  type?: 'default' | 'ongoing' | 'success' | 'warning' | 'error'
  extra?: string
}

// ============================================================================
// FAQ Types
// ============================================================================

export interface FAQItem {
  id?: number
  question: string
  answer: string
}

// ============================================================================
// Dashboard 看板新类型（匹配后端 API 返回格式）
// ============================================================================

export interface ApiResult<T = unknown> {
  success: boolean
  message: string
  data?: T
}

/** 概览 - 模型分布项 */
export interface ModelDistributionItem {
  modelName: string
  requestCount: number
  quotaUsed: number
  tokenUsed: number
}

/** 概览 - 汇总 */
export interface OverviewData {
  totalRequests: number
  totalQuota: number
  totalTokens: number
  balance: number
  usedQuota: number
  tokenCount: number
  enabledTokenCount?: number
  modelDistribution: ModelDistributionItem[]
  tokenTrend: TokenTrendItem[]
  recentUsage: RecentUsageItem[]
  startDate: string
  endDate: string
}

/** 概览 - Token 趋势项 */
export interface TokenTrendItem {
  date: string
  tokenUsed: number
  quotaUsed: number
  requestCount: number
}

/** 概览 - 最近使用记录项 */
export interface RecentUsageItem {
  id?: number
  modelName: string
  createdAt: string
  quota: number
  tokenUsed: number
}

/** 模型分析 - 概要 */
export interface ModelsSummary {
  totalRequests: number
  totalQuota: number
  totalTokens: number
}

/** 模型分析 - 趋势项 */
export interface ModelsTrendItem {
  date: string
  modelName: string
  requestCount: number
  quotaUsed: number
  tokenUsed: number
}

/** 模型分析 - 分布项 */
export interface ModelsDistributionItem {
  modelName: string
  requestCount: number
  quotaUsed: number
  tokenUsed: number
}

/** 模型分析 - 明细项 */
export interface ModelsDetailItem {
  statDate: string
  modelName: string
  requestCount: number
  tokenUsed: number
  quotaUsed: number
}

/** 模型分析 - 完整响应 */
export interface ModelsData {
  summary: ModelsSummary
  distribution: ModelsDistributionItem[]
  trend: ModelsTrendItem[]
  details: ModelsDetailItem[]
  total: number
}

/** 用户分析 - 概要 */
export interface UserAnalysisSummary {
  totalRequests: number
  totalQuota: number
  totalTokens: number
  activeDays: number
  avgDailyRequests: number
  avgDailyQuota: number
}

/** 用户分析 - 活跃趋势项 */
export interface ActivityTrendItem {
  date: string
  requestCount: number
  quotaUsed: number
  tokenUsed: number
}

/** 用户分析 - 模型偏好项 */
export interface ModelPreferenceItem {
  modelName: string
  requestCount: number
  quotaUsed: number
  tokenUsed: number
}

/** 用户分析 - 完整响应 */
export interface UserAnalysisData {
  summary: UserAnalysisSummary
  activityTrend: ActivityTrendItem[]
  modelPreference: ModelPreferenceItem[]
  insights: string[]
}

// ============================================================================
// Super Admin Dashboard Types
// ============================================================================

export type DashboardScope = 'self' | 'admin'
export type DashboardMetric = 'requests' | 'tokens' | 'quota' | 'amount'
export type AdminDetailKind =
  | 'recentCalls'
  | 'topModels'
  | 'topUsers'
  | 'modelDetails'
  | 'userDistribution'
  | 'userRanking'

export interface DashboardPageResult<T> {
  items: T[]
  total: number
  page: number
  size: number
  totalPages: number
}

export interface AdminDashboardQuery {
  startTime?: string
  endTime?: string
  metric?: DashboardMetric
  modelName?: string
  username?: string
  role?: number
  status?: number
  page?: number
  size?: number
  sortBy?: string
  sortOrder?: 'asc' | 'desc'
}

export interface AdminSummary {
  totalRequests?: number
  totalQuota?: number
  amountEstimate?: number | null
  amountEstimateUnit?: '元'
  amountEstimateNote?: string
  totalBalance?: number | null
  totalTokens?: number
  promptTokens?: number
  completionTokens?: number
  successCount?: number
  failCount?: number
  activeUsers?: number
  newUsers?: number
  consumingUsers?: number
  usedModels?: number
  avgRequestsPerActiveUser?: number
  avgQuotaPerActiveUser?: number
  avgAmountPerActiveUser?: number | null
  totalUsers?: number
  totalApiKeys?: number
  enabledApiKeys?: number
  enabledChannels?: number
  avgResponseTime?: number | null
}

export interface AdminTrendItem {
  statDate?: string
  date?: string
  modelName?: string
  requestCount?: number
  quotaUsed?: number
  tokenUsed?: number
  activeUserCount?: number
  newUserCount?: number
}

export interface AdminModelRow {
  statDate?: string
  modelName?: string
  requestCount?: number
  quotaUsed?: number
  tokenUsed?: number
  promptTokens?: number
  completionTokens?: number
  successCount?: number
  failCount?: number
  userCount?: number
  avgResponseTime?: number | null
  amountEstimate?: number | null
}

export interface AdminUserRow {
  userId?: number
  username?: string
  role?: number
  status?: number
  requestCount?: number
  quotaUsed?: number
  tokenUsed?: number
  promptTokens?: number
  completionTokens?: number
  successCount?: number
  failCount?: number
  balance?: number
  tokenCount?: number
  lastCallTime?: number
  amountEstimate?: number | null
}

export interface AdminRecentCallRow {
  id?: number
  createdAt?: number
  userId?: number
  username?: string
  modelName?: string
  channelName?: string
  quota?: number
  promptTokens?: number
  completionTokens?: number
  useTime?: number
  type?: number
  amountEstimate?: number | null
}

export interface AdminOverviewData {
  summary: AdminSummary
  platformTrend: AdminTrendItem[]
  modelDistribution: AdminModelRow[]
  recentCalls: AdminRecentCallRow[]
  topModels: AdminModelRow[]
  topUsers: AdminUserRow[]
}

export interface AdminModelsData {
  summary: AdminSummary
  trend: AdminTrendItem[]
  distribution: AdminModelRow[]
  details: AdminModelRow[]
}

export interface AdminUsersData {
  summary: AdminSummary
  activityTrend: AdminTrendItem[]
  distribution: AdminUserRow[]
  ranking: AdminUserRow[]
}
