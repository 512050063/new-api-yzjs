// ============================================================================
// Profile Type Definitions
// ============================================================================

/**
 * Generic API response
 */
export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}

/**
 * User profile data
 */
export interface UserProfile {
  /** User ID */
  id: number
  /** Username */
  username: string
  /** Display name */
  displayName?: string
  display_name?: string
  /** User role (1=普通用户, 10=管理员, 100=超级管理员) */
  role: number
  /** Email address */
  email?: string
  /** User group */
  group: string
  /** Current quota balance */
  quota: number
  /** Total used quota */
  usedQuota?: number
  used_quota?: number
  /** Total request count */
  requestCount?: number
  request_count?: number
  /** Account status (1=启用, 2=禁用, 3=待审核, 4=已删除) */
  status: number
  /** Access token (system token) */
  accessToken?: string
  access_token?: string
  /** Affiliate code */
  affCode?: string
  aff_code?: string
  /** Number of successful affiliate invites */
  affCount?: number
  aff_count?: number
  /** Affiliate quota (pending rewards) */
  affQuota?: number
  aff_quota?: number
  /** Total affiliate quota earned (historical) */
  affHistoryQuota?: number
  aff_history_quota?: number
  /** Invite user ID */
  inviterId?: number
  invite_user_id?: number
  /** Account creation timestamp */
  createdAt?: string
  created_time?: string
  /** Last login timestamp */
  lastLoginAt?: string
  last_login_at?: string
  /** User settings (JSON string) */
  setting?: string
  /** WeChat ID (OAuth) */
  wechatId?: string
  wechat_id?: string
  /** GitHub ID (OAuth) */
  githubId?: string
  github_id?: string
  /** Discord ID (OAuth) */
  discordId?: string
  discord_id?: string
  /** OIDC ID (OAuth) */
  oidcId?: string
  oidc_id?: string
  /** Telegram ID (OAuth) */
  telegramId?: string
  telegram_id?: string
  /** LinuxDO ID (OAuth) */
  linuxDoId?: string
  linux_do_id?: string
  /** Sidebar modules configuration (JSON string) */
  sidebar_modules?: string
}

/**
 * Notification type
 */
export type NotifyType = 'email' | 'webhook' | 'bark' | 'gotify'

/**
 * Parsed user settings
 */
export interface UserSettings {
  /** Notification type */
  notify_type?: NotifyType
  /** Quota warning threshold */
  quota_warning_threshold?: number
  /** Webhook URL */
  webhook_url?: string
  /** Webhook secret */
  webhook_secret?: string
  /** Notification email */
  notification_email?: string
  /** Bark URL */
  bark_url?: string
  /** Gotify server URL */
  gotify_url?: string
  /** Gotify application token */
  gotify_token?: string
  /** Gotify message priority (0-10) */
  gotify_priority?: number
  /** Accept unset model ratio model */
  accept_unset_model_ratio_model?: boolean
  /** Record IP log */
  record_ip_log?: boolean
  /** Receive upstream model update notifications (admin only) */
  upstream_model_update_notify_enabled?: boolean
  /** Preferred interface/API response language */
  language?: string
}

/**
 * User update request
 */
export interface UpdateUserRequest {
  id?: number
  displayName?: string
  display_name?: string
  language?: string
  sidebar_modules?: string
}

/**
 * User setting (from backend)
 */
export interface UserSetting {
  notify_type?: string
  quota_warning_threshold?: number
  webhook_url?: string
  webhook_secret?: string
  notification_email?: string
  bark_url?: string
  gotify_url?: string
  gotify_token?: string
  gotify_priority?: number
  upstream_model_update_notify_enabled?: boolean
  accept_unset_model_ratio_model?: boolean
  record_ip_log?: boolean
  sidebar_modules?: string
  billing_preference?: string
  language?: string
}

/**
 * User settings update request
 */
export interface UpdateUserSettingsRequest {
  notify_type?: string
  quota_warning_threshold?: number
  webhook_url?: string
  webhook_secret?: string
  notification_email?: string
  bark_url?: string
  gotify_url?: string
  gotify_token?: string
  gotify_priority?: number
  accept_unset_model_ratio_model?: boolean
  record_ip_log?: boolean
  upstream_model_update_notify_enabled?: boolean
  sidebar_modules?: string
  billing_preference?: string
  language?: string
}

/**
 * User quota response
 */
export interface UserQuotaResponse {
  quota: number
  used_quota: number
  aff_quota: number
  aff_history_quota: number
}

/**
 * Quota manage request (admin only)
 */
export interface QuotaManageRequest {
  id: number
  value: number
  action: string
}

/**
 * Account deletion request
 */
export interface DeleteAccountRequest {
  password?: string
}

/**
 * Account binding item
 */
export interface BindingItem {
  id: string
  label: string
  icon: string
  value?: string
  isBound: boolean
  isEnabled: boolean
  onBind: () => void
}

/**
 * Two-Factor Authentication Status
 */
export interface TwoFAStatus {
  enabled: boolean
  locked: boolean
  backup_codes_remaining: number
}

/**
 * Two-Factor Authentication Setup Data
 */
export interface TwoFASetupData {
  secret: string
  qr_code_data: string
  backup_codes: string[]
}

// ============================================================================
// Checkin Type Definitions
// ============================================================================

/**
 * Checkin record for a specific date
 */
export interface CheckinRecord {
  /** Check-in date (YYYY-MM-DD) */
  checkin_date: string
  /** Quota awarded for this check-in */
  quota_awarded: number
}

/**
 * Checkin statistics
 */
export interface CheckinStats {
  /** Whether user has checked in today */
  checked_today?: boolean
  checked_in_today: boolean
  /** Current month checked dates */
  checked_dates?: string[]
  /** Quota earned for the queried month */
  total_quota: number
  /** Current month check-in count */
  checkin_count: number
  /** Days in queried month */
  days_in_month?: number
  /** Check-in records for the queried month */
  records?: CheckinRecord[]
}

/**
 * Check-in status response
 */
export interface CheckinStatusResponse {
  /** Whether check-in feature is enabled */
  enabled: boolean
  min_quota?: number
  max_quota?: number
  /** Check-in statistics */
  stats: CheckinStats
}

/**
 * Check-in action response
 */
export interface CheckinResponse {
  /** Quota awarded for this check-in */
  quota_awarded: number
}

// ============================================================================
// Custom OAuth Type Definitions
// ============================================================================

/**
 * Custom OAuth binding
 */
export interface CustomOAuthBinding {
  provider_id: string
  provider_name: string
  external_id?: string
}

// ============================================================================
// Sidebar Modules Type Definitions
// ============================================================================

export interface SidebarModuleConfig {
  enabled: boolean
  [key: string]: boolean
}

export interface SidebarModulesConfig {
  [key: string]: SidebarModuleConfig
}
