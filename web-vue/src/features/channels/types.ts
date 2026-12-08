
// ============================================================================
// Channel Schema & Types (匹配 Java 后端 Entity)
// ============================================================================

export interface ChannelInfo {
  isMultiKey?: boolean
  multiKeySize?: number
  multiKeyStatusList?: Record<string, number>
  multiKeyDisabledReason?: Record<string, string>
  multiKeyDisabledTime?: Record<string, number>
  multiKeyPollingIndex?: number
  multiKeyMode?: 'random' | 'polling'
}

export interface Channel {
  id: number
  type: number
  key: string
  openAiOrganization?: string
  testModel?: string
  status: number
  name: string
  weight?: number
  createdTime?: number
  testTime?: number
  responseTime?: number
  baseUrl?: string
  other?: string
  balance?: number
  balanceUpdatedTime?: number
  models: string
  group: string
  usedQuota?: number
  modelMapping?: string
  statusCodeMapping?: string
  priority?: number
  autoBan?: number
  otherInfo?: string
  tag?: string
  setting?: string
  paramOverride?: string
  headerOverride?: string
  remark?: string
  channelInfo?: ChannelInfo | string
  settings?: string
}

// ============================================================================
// Channel Settings Types
// ============================================================================

export interface ChannelSettings {
  forceFormat?: boolean
  thinkingToContent?: boolean
  proxy?: string
  passThroughBodyEnabled?: boolean
  systemPrompt?: string
  systemPromptOverride?: boolean
}

// ============================================================================
// API Response Types
// ============================================================================

export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export interface PageEntity<T> {
  pageNum: number
  pageSize: number
  entity?: T
}

export interface ChannelQo {
  id?: number
  type?: number
  name?: string
  status?: number
  group?: string
  tag?: string
  priority?: number
}

export interface ChannelVo {
  id: number
  type: number
  key?: string
  openAiOrganization?: string
  testModel?: string
  status: number
  name: string
  weight?: number
  createdAt?: string
  updatedAt?: string
  testTime?: string
  responseTime?: number
  baseUrl?: string
  other?: string
  balance?: number
  balanceUpdatedTime?: string
  models: string
  group: string
  usedQuota?: number
  modelMapping?: string
  statusCodeMapping?: string
  priority?: number
  autoBan?: number
  otherInfo?: string
  tag?: string
  setting?: string
  paramOverride?: string
  headerOverride?: string
  remark?: string
  channelInfo?: string
  settings?: string
}

export interface GetChannelsResponse extends ApiResponse<PageResult<ChannelVo>> {}

export interface SearchChannelsResponse extends ApiResponse<ChannelVo[]> {}

export interface GetChannelResponse extends ApiResponse<ChannelVo> {}

export interface ChannelTestResponse extends ApiResponse<number> {}

export interface ChannelKeyResponse extends ApiResponse<{ key: string }> {}

export interface FetchModelsResponse extends ApiResponse<string[]> {}

export interface GetAllModelsResponse extends ApiResponse<string[]> {}

export interface GetGroupsResponse extends ApiResponse<string[]> {}

// ============================================================================
// Multi-Key Response Types
// ============================================================================

export interface MultiKeyStatus {
  key: string
  status: number
  index: number
  testTime?: number
}

export interface MultiKeyStatusResponse extends ApiResponse<{
  keys: MultiKeyStatus[]
}> {}

// ============================================================================
// API Request Parameters
// ============================================================================

export interface PageRequest {
  page?: number
  pageSize?: number
}

export interface GetChannelsParams extends PageRequest {
  status?: string
  type?: string
}

export interface SearchChannelsParams {
  keyword?: string
  group?: string
  model?: string
  status?: string
  type?: string
}

export interface ChannelBatchRequest {
  ids: number[]
  tag?: string | null
}

export interface ChannelTagRequest {
  tag: string
  newTag?: string
  priority?: number
  weight?: number
  modelMapping?: string
  models?: string
  groups?: string
}

export interface CopyChannelParams {
  suffix?: string
  resetBalance?: boolean
}

// ============================================================================
// Form Data Types (匹配 Java 后端 DTO)
// ============================================================================

export interface ChannelDTO {
  id?: number
  type: number
  key: string
  openaiOrganization?: string
  testModel?: string
  status: number
  name: string
  weight?: number
  baseUrl?: string
  other?: string
  balance?: number
  models?: string
  group?: string
  modelMapping?: string
  statusCodeMapping?: string
  priority?: number
  autoBan?: number
  otherInfo?: string
  tag?: string
  setting?: string
  paramOverride?: string
  headerOverride?: string
  remark?: string
  channelInfo?: string
  settings?: string
}

export interface AddChannelRequest {
  mode?: string
  multiKeyMode?: string
  batchAddSetKeyPrefix2Name?: boolean
  channel: ChannelDTO
}

export interface UpdateChannelRequest {
  id: number
  type?: number
  key?: string
  openaiOrganization?: string
  testModel?: string
  status?: number
  name?: string
  weight?: number
  baseUrl?: string
  other?: string
  balance?: number
  models?: string
  group?: string
  modelMapping?: string
  statusCodeMapping?: string
  priority?: number
  autoBan?: number
  otherInfo?: string
  tag?: string
  setting?: string
  paramOverride?: string
  headerOverride?: string
  remark?: string
  channelInfo?: string
  settings?: string
  multiKeyMode?: string
  keyMode?: string
}

export interface ChannelFormData {
  name: string
  type: number
  baseUrl?: string
  key: string
  openaiOrganization?: string
  models: string
  group: string
  modelMapping?: string
  priority?: number
  weight?: number
  testModel?: string
  autoBan?: number
  status: number
  statusCodeMapping?: string
  tag?: string
  remark?: string
  setting?: string
  paramOverride?: string
  headerOverride?: string
  settings?: string
  other?: string
  mode?: string
  multiKeyMode?: string
  batchAddSetKeyPrefix2Name?: boolean
}
