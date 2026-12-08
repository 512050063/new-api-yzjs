
import { getEnumLabel } from '@/services/useEnum'

// ============================================================================
// Constants
// ============================================================================

export const USER_ROLE = {
  USER: 1,
  ADMIN: 10,
  ROOT: 100,
} as const

export const USER_ROLES = {
  [USER_ROLE.USER]: {
    label: '普通用户',
    value: USER_ROLE.USER,
  },
  [USER_ROLE.ADMIN]: {
    label: '管理员',
    value: USER_ROLE.ADMIN,
  },
  [USER_ROLE.ROOT]: {
    label: '超级管理员',
    value: USER_ROLE.ROOT,
  },
} as const

export function getUserStatusLabel(code: number): string {
  return getEnumLabel('UserStatus', code)
}

// ============================================================================
// User Schema & Types
// ============================================================================

/** User status: 1 = enabled, 2 = disabled */
export type UserStatus = number

/** User role: 1 = common user, 10 = admin, 100 = root */
export type UserRole = number

export interface User {
  id: number
  userId?: number
  username: string
  displayName: string
  password?: string
  githubId?: string
  discordId?: string
  oidcId?: string
  wechatId?: string
  telegramId?: string
  email?: string
  accessToken?: string
  quota: number
  usedQuota: number
  requestCount: number
  group: string
  affCode?: string
  affCount?: number
  affQuota?: number
  affHistoryQuota?: number
  inviterId?: number
  linuxDoId?: string
  stripeCustomer?: string
  status: UserStatus
  role: UserRole
  createdAt?: string
  createdTime?: string
  updatedAt?: string
  lastLoginAt?: string
  deletedAt?: any
  remark?: string
}

// ============================================================================
// API Request/Response Types
// ============================================================================

/** Generic API response */
export interface ApiResponse<T = unknown> {
  code: number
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

export interface GetUsersParams {
  page?: number
  pageSize?: number
  keyword?: string
  groupName?: string
}

export interface GetUsersResponse {
  code: number
  message?: string
  data?: PageResult<User>
}

export interface SearchUsersParams {
  keyword?: string
  group?: string
  page?: number
  pageSize?: number
}

export interface CreateUserRequest {
  username: string
  password: string
  displayName?: string
  role?: number
  status?: number
  quota?: number
  group?: string
  email?: string
  remark?: string
}

export interface UpdateUserRequest {
  id: number
  username?: string
  displayName?: string
  role?: number
  status?: number
  quota?: number
  email?: string
  group?: string
  remark?: string
}

export interface QuotaManageRequest {
  id: number
  value: number
  action: string
}

export interface BatchQuotaRequest {
  ids: number[]
  value: number
  action: string
}

export interface UserFormData {
  username: string
  displayName: string
  password?: string
  role?: number
  quota?: number
  group?: string
  email?: string
  remark?: string
}

export type ManageUserAction =
  | 'promote'
  | 'demote'
  | 'enable'
  | 'disable'
  | 'delete'
  | 'add_quota'

export type QuotaAdjustMode = 'add' | 'subtract' | 'override'

export interface ManageUserQuotaPayload {
  id: number
  action: 'add_quota'
  mode: QuotaAdjustMode
  value: number
}

// ============================================================================
// Dialog Types
// ============================================================================

export type UsersDialogType = 'create' | 'update' | 'delete'

// ============================================================================
// OAuth Binding Types
// ============================================================================

export interface OAuthBinding {
  providerId: string
  providerName: string
  userId?: number
  externalId?: string
}
