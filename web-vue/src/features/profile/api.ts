
import request from '@/utils/axios'
import type {
  ApiResponse,
  UserProfile,
  UpdateUserRequest,
  UpdateUserSettingsRequest,
  DeleteAccountRequest,
  CheckinStatusResponse,
  CheckinResponse,
  CustomOAuthBinding,
  TwoFAStatus,
  TwoFASetupData,
  UserSetting,
  UserQuotaResponse,
  QuotaManageRequest,
} from './types'

// ============================================================================
// User Profile APIs
// ============================================================================

/**
 * Get current user profile
 */
export async function getUserProfile(): Promise<ApiResponse<UserProfile>> {
  const res = await request.get('/api/user/current')
  return res
}

/**
 * Update user profile
 */
export async function updateUserProfile(
  data: UpdateUserRequest
): Promise<ApiResponse> {
  const res = await request.put('/api/user/update', data)
  return res
}

/**
 * Change user password
 */
export async function changePassword(
  oldPassword: string,
  newPassword: string
): Promise<ApiResponse> {
  const res = await request.put('/api/user/change-password', { oldPassword, newPassword })
  return res
}

/**
 * Get user settings
 */
export async function getUserSetting(): Promise<ApiResponse<UserSetting>> {
  const res = await request.get('/api/user/settings')
  return res
}

/**
 * Update user settings
 */
export async function updateUserSettings(
  data: UpdateUserSettingsRequest
): Promise<ApiResponse> {
  const res = await request.put('/api/user/settings', data)
  return res
}

/**
 * Get user quota
 * @deprecated This API endpoint no longer exists
 */
export async function getUserQuota(): Promise<ApiResponse<UserQuotaResponse>> {
  console.warn('getUserQuota API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

/**
 * Update user quota (admin only)
 * @deprecated Use adjustQuota or overrideQuota from users instead
 */
export async function updateUserQuota(
  data: QuotaManageRequest
): Promise<ApiResponse> {
  console.warn('updateUserQuota API is deprecated, use adjustQuota or overrideQuota instead')
  return { success: false, message: 'API deprecated' }
}

/**
 * Update interface language preference
 * @deprecated Use updateUserProfile instead
 */
export async function updateUserLanguage(
  language: string
): Promise<ApiResponse> {
  console.warn('updateUserLanguage API is deprecated, use updateUserProfile instead')
  return updateUserProfile({ language } as UpdateUserRequest)
}

/**
 * Delete user account
 */
export async function deleteUserAccount(
  data?: DeleteAccountRequest
): Promise<ApiResponse> {
  const res = await request.delete('/api/user/current', {
    data: { currentPassword: data?.password },
  })
  return res
}

/**
 * Generate/regenerate system access token for current user
 */
export async function generateAccessToken(userId: number): Promise<ApiResponse<string>> {
  const res = await request.post(`/api/user/${userId}/access-token`)
  return res
}

// ============================================================================
// Account Binding APIs
// ============================================================================

/**
 * Send email verification code
 */
export async function sendEmailVerification(
  email: string
): Promise<ApiResponse> {
  const res = await request.post('/api/user/email/bind/send-code', { email }, { timeout: 60000 })
  return res
}

/**
 * Bind email account
 */
export async function bindEmail(
  email: string,
  code: string
): Promise<ApiResponse> {
  const res = await request.post('/api/user/email/bind/confirm', { email, code })
  return res
}

/**
 * Unbind email account
 */
export async function unbindEmail(): Promise<ApiResponse> {
  const res = await request.post('/api/user/email/unbind')
  return res
}

/**
 * Bind WeChat account
 * @deprecated This API endpoint no longer exists
 */
export async function bindWeChat(code: string): Promise<ApiResponse> {
  console.warn('bindWeChat API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

// ============================================================================
// Custom OAuth Binding APIs - All deprecated
// ============================================================================

/**
 * Get current user's custom OAuth bindings
 * @deprecated This API endpoint no longer exists
 */
export async function getSelfOAuthBindings(): Promise<
  ApiResponse<CustomOAuthBinding[]>
> {
  console.warn('getSelfOAuthBindings API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

/**
 * Unbind a custom OAuth provider for current user
 * @deprecated This API endpoint no longer exists
 */
export async function unbindCustomOAuth(
  providerId: string
): Promise<ApiResponse> {
  console.warn('unbindCustomOAuth API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

// ============================================================================
// Checkin APIs
// ============================================================================

/**
 * Get check-in status for a specific month
 */
export async function getCheckinStatus(
  month: string
): Promise<ApiResponse<CheckinStatusResponse>> {
  const res = await request.get('/api/checkin/status', { params: { month } })
  return res
}

/**
 * Perform daily check-in
 */
export async function performCheckin(): Promise<ApiResponse<CheckinResponse>> {
  const res = await request.post('/api/checkin/perform')
  return res
}

// ============================================================================
// Two-Factor Authentication APIs - All deprecated
// ============================================================================

/**
 * Get 2FA status
 * @deprecated This API endpoint no longer exists
 */
export async function getTwoFAStatus(): Promise<ApiResponse<TwoFAStatus>> {
  console.warn('getTwoFAStatus API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

/**
 * Setup 2FA
 * @deprecated This API endpoint no longer exists
 */
export async function setupTwoFA(): Promise<ApiResponse<TwoFASetupData>> {
  console.warn('setupTwoFA API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

/**
 * Enable 2FA
 * @deprecated This API endpoint no longer exists
 */
export async function enableTwoFA(code: string): Promise<ApiResponse> {
  console.warn('enableTwoFA API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

/**
 * Disable 2FA
 * @deprecated This API endpoint no longer exists
 */
export async function disableTwoFA(code: string): Promise<ApiResponse> {
  console.warn('disableTwoFA API is deprecated and not available')
  return { success: false, message: 'API not available' }
}

/**
 * Regenerate backup codes
 * @deprecated This API endpoint no longer exists
 */
export async function regenerateBackupCodes(): Promise<ApiResponse<string[]>> {
  console.warn('regenerateBackupCodes API is deprecated and not available')
  return { success: false, message: 'API not available' }
}
