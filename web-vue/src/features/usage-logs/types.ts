
// ============================================================================
// Usage Logs Types
// ============================================================================

/**
 * Generic API response
 */
export interface ApiResponse<T = unknown> {
  success: boolean
  message?: string
  data?: T
}

// ============================================================================
// Common Log Types
// ============================================================================

/**
 * Usage Log Entry (matching Log.java entity)
 */
export interface UsageLog {
  id?: number
  userId?: number
  user_id?: number
  createdAt?: string
  created_at?: string
  type?: number
  content?: string
  username?: string
  tokenName?: string
  token_name?: string
  modelName?: string
  model_name?: string
  quota?: number
  promptTokens?: number
  prompt_tokens?: number
  completionTokens?: number
  completion_tokens?: number
  cacheReadTokens?: number
  cache_read_tokens?: number
  useTime?: number
  use_time?: number
  isStream?: boolean
  is_stream?: boolean
  channelId?: number
  channel?: number
  tokenId?: number
  token_id?: number
  group?: string
  ip?: string
  requestId?: string
  request_id?: string
  other?: string
}

/**
 * Page Result (matching PageResult.java)
 */
export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/**
 * Parsed Other Data from Usage Log
 */
export interface LogOtherData {
  admin_info?: {
    is_multi_key?: boolean
    multi_key_index?: number
    use_channel?: number[]
    local_count_tokens?: boolean
    channel_affinity?: ChannelAffinityInfo
    payment_method?: string
    callback_payment_method?: string
    caller_ip?: string
    server_ip?: string
    version?: string
    node_name?: string
    admin_username?: string
    admin_id?: number | string
  }
  request_path?: string
  request_conversion?: string[]
  ws?: boolean
  audio?: boolean
  audio_input?: number
  audio_output?: number
  text_input?: number
  text_output?: number
  cache_tokens?: number
  cache_creation_tokens?: number
  cache_creation_tokens_5m?: number
  cache_creation_tokens_1h?: number
  claude?: boolean
  model_ratio?: number
  modelRatio?: number
  completion_ratio?: number
  completionRatio?: number
  model_price?: number
  modelPrice?: number
  group_ratio?: number
  user_group_ratio?: number
  cache_ratio?: number
  cacheRatio?: number
  cache_creation_ratio?: number
  create_cache_ratio?: number
  createCacheRatio?: number
  cache_creation_ratio_5m?: number
  cache_creation_ratio_1h?: number
  is_model_mapped?: boolean
  upstream_model_name?: string
  audio_ratio?: number
  audioRatio?: number
  audio_completion_ratio?: number
  audioCompletionRatio?: number
  frt?: number
  billing_mode?: string
  billingMode?: string
  quota_type?: number
  quotaType?: number
  cache_creation_ratio_1h?: number
  matched_tier?: string
  reasoning_effort?: string
  image?: boolean
  image_ratio?: number
  image_output?: number
  web_search?: boolean
  web_search_call_count?: number
  web_search_price?: number
  file_search?: boolean
  file_search_call_count?: number
  file_search_price?: number
  audio_input_seperate_price?: boolean
  audio_input_token_count?: number
  audio_input_price?: number
  image_generation_call?: boolean
  image_generation_call_price?: number
  is_system_prompt_overwritten?: boolean
  po?: string[]
  billing_source?: string
  group?: string
  stream_status?: {
    status?: string
    end_reason?: string
    error_count?: number
    end_error?: string
    errors?: string[]
  }
  violation_fee?: boolean
  violation_fee_code?: string
  violation_fee_marker?: string
  fee_quota?: number
  reject_reason?: string
  is_task?: boolean
  task_id?: string
  reason?: string
  subscription_plan_id?: string
  subscription_plan_title?: string
  subscription_id?: string
  subscription_pre_consumed?: number
  subscription_post_delta?: number
  subscription_consumed?: number
  subscription_remain?: number
  subscription_total?: number
  inputTokens?: number
  input_tokens?: number
  outputTokens?: number
  output_tokens?: number
  outputSeconds?: number
  output_seconds?: number
  videoSeconds?: number
  video_seconds?: number
  imageWidth?: number
  image_width?: number
  imageHeight?: number
  image_height?: number
  videoWidth?: number
  video_width?: number
  videoHeight?: number
  video_height?: number
  resolution?: string
  inputImageCount?: number
  input_image_count?: number
  outputImageCount?: number
  output_image_count?: number
  modelCategory?: string
  model_category?: string
  isPreEstimate?: boolean
  is_pre_estimate?: boolean
  billing_details?: BillingDetailData
  billingDetails?: BillingDetailData
}

/**
 * Billing detail breakdown data (billing_details in log.other)
 */
export interface BillingDetailData {
  total_cost?: number
  totalCost?: number
  items?: BillingDetailItemData[]
}

/**
 * Single billing detail line item
 */
export interface BillingDetailItemData {
  fee_type?: string
  feeType?: string
  source_id?: string
  sourceId?: string
  usage?: string
  unit_price?: number
  unitPrice?: number
  coefficient?: number
  amount?: number
}

export interface ChannelAffinityInfo {
  rule_name?: string
  selected_group?: string
  key_source?: string
  key_path?: string
  key_key?: string
  key_hint?: string
  key_fp?: string
  using_group?: string
}

/**
 * Get logs params (matching LogQueryRequest.java)
 */
export interface GetLogsParams {
  page?: number
  pageSize?: number
  p?: number // backward compatibility
  page_size?: number // backward compatibility
  type?: number
  username?: string
  tokenName?: string
  token_name?: string // backward compatibility
  modelName?: string
  model_name?: string // backward compatibility
  startTimestamp?: string
  start_timestamp?: string // backward compatibility
  endTimestamp?: string
  end_timestamp?: string // backward compatibility
  channelId?: number
  channel?: number
  group?: string
  requestId?: string
  request_id?: string // backward compatibility
}

/**
 * Get logs response
 */
export interface GetLogsResponse {
  success: boolean
  message?: string
  data?: PageResult<UsageLog>
}

/**
 * Log Statistics (matching LogStatResponse.java)
 */
export interface LogStatistics {
  quota: number
  rpm: number
  tpm: number
}

export interface GetLogStatsParams {
  type?: number
  username?: string
  tokenName?: string
  token_name?: string // backward compatibility
  modelName?: string
  model_name?: string // backward compatibility
  startTimestamp?: string
  start_timestamp?: string // backward compatibility
  endTimestamp?: string
  end_timestamp?: string // backward compatibility
  channelId?: number
  channel?: number
  group?: string
  requestId?: string
  request_id?: string // backward compatibility
}

export interface GetLogStatsResponse {
  success: boolean
  message?: string
  data?: LogStatistics
}

// ============================================================================
// Task Log Types
// ============================================================================

export interface TaskLog {
  id: number
  user_id: number
  username?: string
  platform: string
  task_id: string
  action: string
  channel_id: number
  submit_time: string
  finish_time?: string
  progress?: string
  progress_message_en?: string
  data?: string
  fail_reason?: string
  status: string
  other?: string
  created_at?: string
  updated_at?: string
}

export interface GetTaskLogsParams {
  p?: number
  page_size?: number
  channel_id?: string
  task_id?: string
  start_timestamp?: string
  end_timestamp?: string
}

export interface GetTaskLogsResponse {
  success: boolean
  message?: string
  data?: {
    items?: TaskLog[]
    total?: number
    page?: number
    page_size?: number
  }
}

// ============================================================================
// Midjourney (Drawing) Log Types
// ============================================================================

export interface MidjourneyLog {
  id: number
  user_id: number
  channel_id: number
  code: number
  mj_id: string
  action: string
  submit_time: string
  finish_time?: string
  start_time?: string
  fail_reason?: string
  progress: string
  prompt: string
  prompt_en?: string
  description?: string
  buttons?: string
  properties?: string
  image_url?: string
  status: string
  other?: string
  created_at?: string
  updated_at?: string
}

export interface GetMidjourneyLogsParams {
  p?: number
  page_size?: number
  channel_id?: string
  mj_id?: string
  start_timestamp?: string
  end_timestamp?: string
}

export interface GetMidjourneyLogsResponse {
  success: boolean
  message?: string
  data?: {
    items?: MidjourneyLog[]
    total?: number
    page?: number
    page_size?: number
  }
}

// ============================================================================
// Export Types
// ============================================================================

export interface ExportLogsParams {
  token?: string
  tokenName?: string
  type?: number
  modelName?: string
  model_name?: string
  startTimestamp?: string
  start_timestamp?: string
  endTimestamp?: string
  end_timestamp?: string
  username?: string
  channelId?: number
  channel?: number
  group?: string
  requestId?: string
  request_id?: string
}

// ============================================================================
// User Info Type
// ============================================================================

export interface UserInfo {
  id: number
  username: string
  display_name?: string
  quota: number
  used_quota: number
  request_count: number
  group?: string
  aff_code?: string
  aff_count?: number
  aff_quota?: number
  remark?: string
}

// ============================================================================
// Log Type Enum (Backward Compatibility)
// ============================================================================

/**
 * @deprecated Use LOG_TYPE_ENUM instead
 */
export enum LogType {
  Chat = 0,
  Image = 1,
  Audio = 2,
}

// ============================================================================
// Summary Types (Backward Compatibility)
// ============================================================================

export interface LogEntry {
  id?: number
  model_name?: string
  token_usage?: number
  quota_usage?: number
  timestamp?: number
  type?: number
  channel?: string
  [key: string]: unknown
}

export interface SummarizedLogEntry {
  model?: string
  type?: number
  quota_usage?: number
  token_usage?: number
  [key: string]: unknown
}

export interface SummarizedLogsResponse {
  success: boolean
  message?: string
  data?: SummarizedLogEntry[]
}

export interface ExportLogsRequest {
  token?: string
  type?: number
  model_name?: string
  start_timestamp?: string
  end_timestamp?: string
}
