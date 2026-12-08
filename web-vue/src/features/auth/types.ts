

export interface UserPermissions {
  sidebarSettings?: boolean
  sidebarModules?: Record<string, unknown>
}

export interface AuthUser {
  id: number | string
  username: string
  displayName?: string
  email?: string
  role?: number
  status?: number
  isSuperuser?: boolean
  group?: string
  quota?: number
  usedQuota?: number
  requestCount?: number
  affCode?: string
  affCount?: number
  affQuota?: number
  affHistoryQuota?: number
  inviterId?: number
  githubId?: string
  oidcId?: string
  wechatId?: string
  telegramId?: string
  linuxDoId?: string
  setting?: Record<string, unknown> | string
  stripeCustomer?: string
  sidebarModules?: string
  permissions?: UserPermissions
}

export interface LoginPayload {
  username: string
  password: string
  turnstile?: string
}

export interface TwoFAPayload {
  code: string
}

export interface RegisterPayload {
  username: string
  password: string
  email?: string
  verificationCode?: string
  aff?: string
  turnstile?: string
}

export interface PasswordResetPayload {
  email: string
  turnstile?: string
}

export interface EmailVerificationPayload {
  email: string
  turnstile?: string
}

export interface BindEmailPayload {
  email: string
  code: string
}

export interface LoginResponseData {
  token?: string
  type?: string
  id?: number
  username?: string
  displayName?: string
  role?: number
  email?: string
  require2fa?: boolean
}

export interface LoginResponse {
  code: number
  message: string
  data?: LoginResponseData
}

export interface Login2FAResponse {
  code: number
  message: string
  data?: AuthUser
}

export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data?: T
}

export interface CustomOAuthProviderInfo {
  id: number
  name: string
  slug: string
  icon: string
  clientId: string
  authorizationEndpoint: string
  scopes: string
}

export interface SystemStatus {
  code?: number
  message?: string
  data?: {
    version?: string
    systemName?: string
    logo?: string
    githubOauth?: boolean
    githubClientId?: string
    discordOauth?: boolean
    discordClientId?: string
    oidcEnabled?: boolean
    oidcAuthorizationEndpoint?: string
    oidcClientId?: string
    linuxdoOauth?: boolean
    linuxdoClientId?: string
    telegramOauth?: boolean
    passkeyLogin?: boolean
    wechatLogin?: boolean
    wechatQrcode?: string
    wechatQrcodeImageUrl?: string
    wechatAccountQrcodeImageUrl?: string
    turnstileCheck?: boolean
    turnstileSiteKey?: string
    emailVerification?: boolean
    selfUseModeEnabled?: boolean
    displayInCurrency?: boolean
    displayTokenStatEnabled?: boolean
    quotaPerUnit?: number
    quotaDisplayType?: string
    usdExchangeRate?: number
    customCurrencySymbol?: string
    customCurrencyExchangeRate?: number
    demoSiteEnabled?: boolean
    userAgreementEnabled?: boolean
    privacyPolicyEnabled?: boolean
    oauthRegisterEnabled?: boolean
    registerEnabled?: boolean
    passwordRegisterEnabled?: boolean
    customOauthProviders?: CustomOAuthProviderInfo[]
    [key: string]: unknown
  }
  version?: string
  systemName?: string
  logo?: string
  githubOauth?: boolean
  githubClientId?: string
  discordOauth?: boolean
  discordClientId?: string
  oidcEnabled?: boolean
  oidcAuthorizationEndpoint?: string
  oidcClientId?: string
  linuxdoOauth?: boolean
  linuxdoClientId?: string
  telegramOauth?: boolean
  passkeyLogin?: boolean
  wechatLogin?: boolean
  wechatQrcode?: string
  wechatQrcodeImageUrl?: string
  wechatAccountQrcodeImageUrl?: string
  turnstileCheck?: boolean
  turnstileSiteKey?: string
  emailVerification?: boolean
  selfUseModeEnabled?: boolean
  displayInCurrency?: boolean
  displayTokenStatEnabled?: boolean
  quotaPerUnit?: number
  quotaDisplayType?: string
  usdExchangeRate?: number
  customCurrencySymbol?: string
  customCurrencyExchangeRate?: number
  demoSiteEnabled?: boolean
  userAgreementEnabled?: boolean
  privacyPolicyEnabled?: boolean
  oauthRegisterEnabled?: boolean
  registerEnabled?: boolean
  passwordRegisterEnabled?: boolean
  customOauthProviders?: CustomOAuthProviderInfo[]
  [key: string]: unknown
}

export interface OAuthProvider {
  name: string
  type: 'github' | 'discord' | 'oidc' | 'linuxdo' | 'telegram' | 'wechat'
  enabled: boolean
  clientId?: string
  authEndpoint?: string
}

export interface AuthFormProps {
  redirectTo?: string
}

export interface PasskeyStatus {
  passkeys?: unknown[]
  enabled: boolean
}

export interface PasskeyOptionsPayload {
  publicKey?: unknown
}

export interface ResetPasswordConfirmQuery {
  email?: string
  token?: string
}

export interface UserSetting {
  notifyType?: string
  quotaWarningThreshold?: number
  webhookUrl?: string
  webhookSecret?: string
  notificationEmail?: string
  barkUrl?: string
  gotifyUrl?: string
  gotifyToken?: string
  gotifyPriority?: number
  upstreamModelUpdateNotifyEnabled?: boolean
  acceptUnsetModelRatioModel?: boolean
  recordIpLog?: boolean
  sidebarModules?: string
  billingPreference?: string
  language?: string
}

export interface UpdateUserSettingPayload {
  notifyType: string
  quotaWarningThreshold: number
  webhookUrl?: string
  webhookSecret?: string
  notificationEmail?: string
  barkUrl?: string
  gotifyUrl?: string
  gotifyToken?: string
  gotifyPriority?: number
  upstreamModelUpdateNotifyEnabled?: boolean
  acceptUnsetModelRatioModel: boolean
  recordIpLog: boolean
}

