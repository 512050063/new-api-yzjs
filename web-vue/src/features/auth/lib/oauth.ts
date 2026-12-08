import type { SystemStatus, OAuthProvider, CustomOAuthProviderInfo } from '../types'
import { getOAuthState, logout } from '../api'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

export function buildGitHubOAuthUrl(clientId: string, state: string): string {
  return `https://github.com/login/oauth/authorize?client_id=${clientId}&state=${state}&scope=user:email`
}

export function buildDiscordOAuthUrl(clientId: string, state: string): string {
  const redirectUri = encodeURIComponent(`${window.location.origin}/oauth/discord`)
  return `https://discord.com/api/oauth2/authorize?client_id=${clientId}&redirect_uri=${redirectUri}&response_type=code&scope=identify+email&state=${state}`
}

export function buildOIDCOAuthUrl(
  authorizationEndpoint: string,
  clientId: string,
  state: string
): string {
  const redirectUri = encodeURIComponent(`${window.location.origin}/oauth/oidc`)
  const url = new URL(authorizationEndpoint)
  url.searchParams.set('client_id', clientId)
  url.searchParams.set('redirect_uri', redirectUri)
  url.searchParams.set('response_type', 'code')
  url.searchParams.set('state', state)
  url.searchParams.set('scope', 'openid email profile')
  return url.toString()
}

export function buildLinuxDOOAuthUrl(clientId: string, state: string): string {
  const redirectUri = encodeURIComponent(`${window.location.origin}/oauth/linuxdo`)
  return `https://connect.linux.do/oauth2/authorize?client_id=${clientId}&redirect_uri=${redirectUri}&response_type=code&scope=read:user&state=${state}`
}

export function buildCustomOAuthUrl(
  provider: CustomOAuthProviderInfo,
  state: string
): string {
  const redirectUri = encodeURIComponent(`${window.location.origin}/oauth/${provider.slug}`)
  const url = new URL(provider.authorization_endpoint)
  url.searchParams.set('client_id', provider.client_id)
  url.searchParams.set('redirect_uri', redirectUri)
  url.searchParams.set('response_type', 'code')
  url.searchParams.set('state', state)
  if (provider.scopes) {
    url.searchParams.set('scope', provider.scopes)
  }
  return url.toString()
}

export function getAvailableOAuthProviders(
  status: SystemStatus | null
): OAuthProvider[] {
  if (!status) return []

  const providers: OAuthProvider[] = []

  if (status.github_oauth) {
    providers.push({
      name: 'GitHub',
      type: 'github',
      enabled: true,
      clientId: status.github_client_id,
    })
  }

  if (status.discord_oauth) {
    providers.push({
      name: 'Discord',
      type: 'discord',
      enabled: true,
      clientId: status.discord_client_id,
    })
  }

  if (status.oidc_enabled) {
    providers.push({
      name: 'OIDC',
      type: 'oidc',
      enabled: true,
      clientId: status.oidc_client_id,
      authEndpoint: status.oidc_authorization_endpoint,
    })
  }

  if (status.linuxdo_oauth) {
    providers.push({
      name: 'LinuxDO',
      type: 'linuxdo',
      enabled: true,
      clientId: status.linuxdo_client_id,
    })
  }

  if (status.telegram_oauth) {
    providers.push({
      name: 'Telegram',
      type: 'telegram',
      enabled: true,
    })
  }

  return providers
}

export function hasOAuthProviders(status: SystemStatus | null): boolean {
  if (!status) return false
  return !!(
    status.github_oauth ||
    status.discord_oauth ||
    status.oidc_enabled ||
    status.linuxdo_oauth ||
    status.telegram_oauth ||
    status.wechat_login ||
    (status.custom_oauth_providers && status.custom_oauth_providers.length > 0)
  )
}

export function useOAuthLogin() {
  const authStore = useAuthStore()

  async function handleGitHubLogin(clientId?: string) {
    if (!clientId) return

    try {
      await logout()
      authStore.reset()
      const state = await getOAuthState()
      if (!state) {
        ElMessage.error('Failed to initialize OAuth')
        return
      }
      const url = buildGitHubOAuthUrl(clientId, state)
      window.location.href = url
    } catch {
      ElMessage.error('Failed to start GitHub login')
    }
  }

  async function handleDiscordLogin(clientId?: string) {
    if (!clientId) return

    try {
      await logout()
      authStore.reset()
      const state = await getOAuthState()
      if (!state) {
        ElMessage.error('Failed to initialize OAuth')
        return
      }
      const url = buildDiscordOAuthUrl(clientId, state)
      window.location.href = url
    } catch {
      ElMessage.error('Failed to start Discord login')
    }
  }

  async function handleOIDCLogin(authEndpoint?: string, clientId?: string) {
    if (!authEndpoint || !clientId) return

    try {
      await logout()
      authStore.reset()
      const state = await getOAuthState()
      if (!state) {
        ElMessage.error('Failed to initialize OAuth')
        return
      }
      const url = buildOIDCOAuthUrl(authEndpoint, clientId, state)
      window.location.href = url
    } catch {
      ElMessage.error('Failed to start OIDC login')
    }
  }

  async function handleLinuxDOLogin(clientId?: string) {
    if (!clientId) return

    try {
      await logout()
      authStore.reset()
      const state = await getOAuthState()
      if (!state) {
        ElMessage.error('Failed to initialize OAuth')
        return
      }
      const url = buildLinuxDOOAuthUrl(clientId, state)
      window.location.href = url
    } catch {
      ElMessage.error('Failed to start LinuxDO login')
    }
  }

  function handleTelegramLogin() {
    ElMessage.info('Telegram login coming soon')
  }

  async function handleCustomOAuthLogin(provider: CustomOAuthProviderInfo) {
    try {
      await logout()
      authStore.reset()
      const state = await getOAuthState()
      if (!state) {
        ElMessage.error('Failed to initialize OAuth')
        return
      }
      const url = buildCustomOAuthUrl(provider, state)
      window.location.href = url
    } catch {
      ElMessage.error(`Failed to start ${provider.name} login`)
    }
  }

  return {
    handleGitHubLogin,
    handleDiscordLogin,
    handleOIDCLogin,
    handleLinuxDOLogin,
    handleTelegramLogin,
    handleCustomOAuthLogin,
  }
}
