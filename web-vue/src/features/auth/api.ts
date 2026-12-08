import request from '@/utils/axios'
import type {
  LoginPayload,
  LoginResponse,
  Login2FAResponse,
  TwoFAPayload,
  RegisterPayload,
  ApiResponse,
  PasskeyStatus,
  PasskeyOptionsPayload,
  UserSetting,
  UpdateUserSettingPayload,
  AuthUser,
} from './types'

export async function login(payload: LoginPayload): Promise<LoginResponse> {
  const turnstile = payload.turnstile ?? ''
  const res = await request.post(`/api/user/login?turnstile=${turnstile}`, {
    username: payload.username,
    password: payload.password,
  })
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function login2fa(payload: TwoFAPayload): Promise<Login2FAResponse> {
  console.warn('login2fa is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/login/2fa', payload)
  return res
}

export async function logout(): Promise<ApiResponse> {
  const res = await request.get('/api/user/logout')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function sendPasswordResetEmail(
  email: string,
  turnstile?: string
): Promise<ApiResponse> {
  console.warn('sendPasswordResetEmail is deprecated and will be removed in a future version')
  const res = await request.get('/api/reset_password', {
    params: { email, turnstile },
  })
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function githubOAuthStart(clientId: string, state: string) {
  console.warn('githubOAuthStart is deprecated and will be removed in a future version')
  const url = `https://github.com/login/oauth/authorize?client_id=${clientId}&state=${state}&scope=user:email`
  window.open(url)
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function getOAuthState(): Promise<string> {
  console.warn('getOAuthState is deprecated and will be removed in a future version')
  const aff = typeof window !== 'undefined' ? (localStorage.getItem('aff') ?? '') : ''
  const res = await request.get('/api/oauth/state', { params: { aff } })
  if (res?.success) return res.data
  return ''
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function wechatLoginByCode(code: string): Promise<ApiResponse> {
  console.warn('wechatLoginByCode is deprecated and will be removed in a future version')
  const res = await request.get('/api/oauth/wechat', { params: { code } })
  return res
}

export async function register(payload: RegisterPayload): Promise<ApiResponse> {
  const res = await request.post(`/api/user/register`, payload, {
    params: { turnstile: payload.turnstile ?? '' },
  })
  return res
}

export interface CaptchaResponse {
  captchaKey: string
  imageBase64: string
}

export async function getCaptcha(): Promise<CaptchaResponse> {
  const res = await request.get('/api/user/captcha')
  return res?.data
}

export async function sendEmailVerifyCode(
  email: string,
  scene: 'register' | 'reset_password',
  captchaKey: string,
  captchaCode: string
): Promise<ApiResponse> {
  const res = await request.post('/api/user/email/verify-code/send', {
    email,
    scene,
    captchaKey,
    captchaCode,
  })
  return res
}

export async function resetPasswordByCode(payload: {
  email: string
  verificationCode: string
  newPassword: string
  confirmPassword: string
  captchaKey: string
  captchaCode: string
}): Promise<ApiResponse> {
  const res = await request.post('/api/user/password/reset', payload)
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function sendEmailVerification(
  email: string,
  turnstile?: string
): Promise<ApiResponse> {
  console.warn('sendEmailVerification is deprecated and will be removed in a future version')
  const res = await request.get('/api/verification', {
    params: { email, turnstile },
  })
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function bindEmail(
  email: string,
  code: string
): Promise<ApiResponse> {
  console.warn('bindEmail is deprecated and will be removed in a future version')
  const res = await request.post('/api/oauth/email/bind', {
    email,
    code,
  })
  return res
}

export async function getStatus() {
  const res = await request.get('/api/status')
  return res?.data
}

export async function getSelf() {
  const res = await request.get('/api/user/current')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function getPasskeyStatus(): Promise<ApiResponse<PasskeyStatus>> {
  console.warn('getPasskeyStatus is deprecated and will be removed in a future version')
  const res = await request.get('/api/user/passkey')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function beginPasskeyRegistration(): Promise<ApiResponse<PasskeyOptionsPayload>> {
  console.warn('beginPasskeyRegistration is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/passkey/register/begin')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function finishPasskeyRegistration(
  payload: Record<string, unknown>
): Promise<ApiResponse> {
  console.warn('finishPasskeyRegistration is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/passkey/register/finish', payload)
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function deletePasskey(): Promise<ApiResponse> {
  console.warn('deletePasskey is deprecated and will be removed in a future version')
  const res = await request.delete('/api/user/passkey')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function beginPasskeyLogin(): Promise<ApiResponse<PasskeyOptionsPayload>> {
  console.warn('beginPasskeyLogin is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/passkey/login/begin')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function finishPasskeyLogin(
  payload: Record<string, unknown>
): Promise<ApiResponse> {
  console.warn('finishPasskeyLogin is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/passkey/login/finish', payload)
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function beginPasskeyVerification(): Promise<ApiResponse<PasskeyOptionsPayload>> {
  console.warn('beginPasskeyVerification is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/passkey/verify/begin')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function finishPasskeyVerification(
  payload: Record<string, unknown>
): Promise<ApiResponse> {
  console.warn('finishPasskeyVerification is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/passkey/verify/finish', payload)
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function resetPassword(
  email: string,
  token: string
): Promise<ApiResponse<string>> {
  console.warn('resetPassword is deprecated and will be removed in a future version')
  const res = await request.post('/api/user/reset', { email, token })
  return res
}

export async function getUserInfo(): Promise<ApiResponse<AuthUser>> {
  const res = await request.get('/api/user/current')
  return res
}

export async function getUserSetting(): Promise<ApiResponse<UserSetting>> {
  const res = await request.get('/api/user/current')
  return res
}

/**
 * @deprecated This function is deprecated and will be removed in a future version.
 */
export async function updateUserSetting(
  payload: UpdateUserSettingPayload
): Promise<ApiResponse> {
  console.warn('updateUserSetting is deprecated and will be removed in a future version')
  const res = await request.put('/api/user/setting', payload)
  return res
}

export async function changePassword(
  oldPassword: string,
  newPassword: string
): Promise<ApiResponse> {
  const res = await request.put('/api/user/change-password', { oldPassword, newPassword })
  return res
}
