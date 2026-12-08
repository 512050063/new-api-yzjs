<template>
  <AuthLayout>
    <div class="w-full space-y-8">
      <div class="space-y-2">
        <h2 class="text-center text-2xl font-semibold tracking-tight sm:text-left">
          {{ '登录' }}
        </h2>
        <p v-if="!status?.self_use_mode_enabled" class="text-muted-foreground text-left text-sm sm:text-base">
          {{ '还没有账号？' }}
          <router-link
            to="/sign-up"
            class="hover:text-primary font-medium underline underline-offset-4"
          >
            {{ '立即注册' }}
          </router-link>
          。
        </p>
      </div>

      <form
        class="grid gap-4"
        @submit.prevent="handleLogin"
      >
        <!-- Username Field -->
        <div class="space-y-2">
          <label class="text-sm font-medium leading-none peer-disabled:cursor-not-allowed peer-disabled:opacity-70">
            {{ '用户名或邮箱' }}
          </label>
          <input
            v-model="loginForm.username"
            type="text"
            :placeholder="'请输入用户名或邮箱'"
            class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
          />
        </div>

        <!-- Password Field -->
        <div class="space-y-2 relative">
          <label class="text-sm font-medium leading-none peer-disabled:cursor-not-allowed peer-disabled:opacity-70">
            {{ '密码' }}
          </label>
          <PasswordInput
            v-model="loginForm.password"
            :placeholder="'请输入密码'"
          />
          <router-link
            to="/forgot-password"
            class="text-muted-foreground absolute right-0 top-0 text-sm font-medium hover:opacity-75"
          >
            {{ '忘记密码？' }}
          </router-link>
        </div>

        <!-- Submit Button -->
        <button
          type="submit"
          class="mt-2 w-full justify-center gap-2 inline-flex items-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 bg-primary text-primary-foreground hover:bg-primary/90 h-10 px-4 py-2"
          :disabled="isLoading || (requiresLegalConsent && !legalConsentChecked)"
        >
          <span v-if="isLoading" class="animate-spin mr-2 h-4 w-4 border-2 border-current border-t-transparent rounded-full" />
          {{ '登录' }}
        </button>

        <LegalConsent
          v-model="legalConsentChecked"
          :status="status"
        />

        <!-- Passkey Login -->
        <div v-if="isPasskeyLoginEnabled" class="mt-2 space-y-1">
          <button
            type="button"
            class="h-11 w-full justify-center gap-2 inline-flex items-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 border border-input bg-background hover:bg-accent hover:text-accent-foreground rounded-lg"
            :disabled="!passkeySupported || !legalConsentChecked || isPasskeyLoading"
            @click="handlePasskeyLogin"
          >
            <span v-if="isPasskeyLoading" class="animate-spin h-4 w-4 border-2 border-current border-t-transparent rounded-full" />
            <svg
              v-else
              xmlns="http://www.w3.org/2000/svg"
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              class="h-4 w-4"
            >
              <path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z" />
              <circle cx="12" cy="12" r="3" />
            </svg>
            {{ '使用 Passkey 登录' }}
          </button>
          <p v-if="!passkeySupported" class="text-muted-foreground text-xs">
            {{ '您的设备不支持 Passkey。' }}
          </p>
        </div>
      </form>

      <OAuthProviders
        :status="status"
        :disabled="isLoading || !legalConsentChecked"
        :is-we-chat-loading="isWeChatSubmitting"
        @wechat-login="handleOpenWeChatDialog"
      />

      <TermsFooter
        variant="sign-in"
        :status="status"
        class="text-center"
      />
    </div>

    <!-- WeChat Dialog -->
    <div v-if="isWeChatDialogOpen" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="fixed inset-0 bg-black/50" @click="handleWeChatDialogClose" />
      <div class="relative bg-background rounded-lg shadow-lg max-w-sm w-full mx-4 p-6 z-50">
        <div class="text-left">
          <h3 class="text-lg font-semibold">{{ '微信登录' }}</h3>
          <p class="text-sm text-muted-foreground mt-2">
            {{ '扫描二维码关注官方账号并回复"验证码"获取验证码。' }}
          </p>
        </div>

        <div class="my-6">
          <div v-if="wechatQrCodeUrl" class="flex justify-center">
            <img
              :src="wechatQrCodeUrl"
              :alt="'微信登录二维码'"
              class="h-40 w-40 rounded-md border object-contain"
            />
          </div>
          <p v-else class="text-muted-foreground text-sm">
            {{ '二维码未配置，请联系支持人员。' }}
          </p>
        </div>

        <div class="grid gap-2">
          <label class="text-sm font-medium">{{ '验证码' }}</label>
          <input
            v-model="wechatForm.code"
            :placeholder="'请输入邮箱验证码'"
            autocomplete="one-time-code"
            class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
          />
        </div>

        <div class="flex justify-end gap-3 mt-6">
          <button
            type="button"
            class="inline-flex items-center justify-center gap-2 rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 border border-input bg-background hover:bg-accent hover:text-accent-foreground h-10 px-4 py-2"
            @click="handleWeChatDialogClose"
            :disabled="isWeChatSubmitting"
          >
            {{ '取消' }}
          </button>
          <button
            type="button"
            class="inline-flex items-center justify-center gap-2 rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 bg-primary text-primary-foreground hover:bg-primary/90 h-10 px-4 py-2"
            @click="handleWeChatLogin"
            :disabled="isWeChatSubmitting || !wechatForm.code.trim() || !legalConsentChecked"
          >
            <span v-if="isWeChatSubmitting" class="animate-spin h-4 w-4 border-2 border-current border-t-transparent rounded-full" />
            {{ '确认' }}
          </button>
        </div>
      </div>
    </div>
  </AuthLayout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from './AuthLayout.vue'
import PasswordInput from './components/PasswordInput.vue'
import TermsFooter from './components/TermsFooter.vue'
import LegalConsent from './components/LegalConsent.vue'
import OAuthProviders from './components/OAuthProviders.vue'
import { login, wechatLoginByCode, getStatus, beginPasskeyLogin, finishPasskeyLogin } from './api'
import { useAuthStore } from '@/stores/auth'
import { useMenuStore } from '@/stores/menu'
import { useSystemConfigStore } from '@/stores/system-config'
import { useLocaleStore } from '@/stores/locale'
import { isPasskeySupported, prepareCredentialRequestOptions, buildAssertionResult } from './lib/passkey'
import type { AuthUser } from './types'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const menuStore = useMenuStore()
const systemConfigStore = useSystemConfigStore()
const localeStore = useLocaleStore()

const loginForm = ref({
  username: '',
  password: '',
})

const wechatForm = ref({
  code: '',
})

const isLoading = ref(false)
const isPasskeyLoading = ref(false)
const isWeChatDialogOpen = ref(false)
const isWeChatSubmitting = ref(false)
const passkeySupported = ref(false)
const legalConsentChecked = ref(true)

const status = computed(() => systemConfigStore.config)
const isTurnstileEnabled = computed(() => !!(status.value?.turnstile_check && status.value?.turnstile_site_key))
const isPasskeyLoginEnabled = computed(() => !!status.value?.passkey_login)
const hasUserAgreement = computed(() => !!status.value?.user_agreement_enabled)
const hasPrivacyPolicy = computed(() => !!status.value?.privacy_policy_enabled)
const requiresLegalConsent = computed(() => hasUserAgreement.value || hasPrivacyPolicy.value)

const wechatQrCodeUrl = computed(() => {
  return (
    status.value?.wechat_qrcode ||
    status.value?.wechat_qr_code ||
    status.value?.wechat_qrcode_image_url ||
    status.value?.wechat_qr_code_image_url ||
    status.value?.wechat_account_qrcode_image_url ||
    status.value?.WeChatAccountQRCodeImageURL ||
    ''
  )
})

async function loadStatus() {
  try {
    const data = await getStatus()
    if (data) {
      systemConfigStore.setConfig(data)
    }
  } catch {
    // ignore
  }
}

async function checkPasskeySupport() {
  try {
    passkeySupported.value = await isPasskeySupported()
  } catch {
    passkeySupported.value = false
  }
}

onMounted(() => {
  loadStatus()
  checkPasskeySupport()
  if (requiresLegalConsent.value) {
    legalConsentChecked.value = false
  }
})

async function handleLoginSuccess(userData: any, redirectTo?: string) {
  if (userData?.token) {
    authStore.setToken(userData.token)
  }

  const user: AuthUser = {
    id: userData?.id || 1,
    username: userData?.username || loginForm.value.username,
    displayName: userData?.displayName || userData?.display_name,
    email: userData?.email || '',
    role: userData?.role,
    is_superuser: userData?.role === 100 || userData?.role === 1,
  }

  authStore.setUser(user)
  localeStore.syncFromUserSettings(userData?.setting)
  ElMessage.success('登录成功')

  // 加载用户菜单
  await menuStore.loadUserMenus()

  const targetRoute = redirectTo || '/app/dashboard'
  setTimeout(() => {
    router.push(targetRoute)
  }, 100)
}

async function handleLogin() {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }

  if (requiresLegalConsent.value && !legalConsentChecked.value) {
    ElMessage.warning('请先同意法律条款')
    return
  }

  isLoading.value = true
  try {
    const res = await login({
      username: loginForm.value.username,
      password: loginForm.value.password,
    })

    if (res?.code === 200 && res?.data) {
      if (res.data.require_2fa) {
        router.push({
          path: '/2fa',
          query: { redirectTo: (route.query.redirectTo as string) || '/app/dashboard' },
        })
        return
      }

      await handleLoginSuccess(res.data, route.query.redirectTo as string)
    } else {
      ElMessage.error(res?.message || '登录失败，请检查用户名和密码')
    }
  } catch (error: any) {
    console.error('Login failed:', error)
    ElMessage.error(error?.message || '登录失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}

function handleOpenWeChatDialog() {
  if (requiresLegalConsent.value && !legalConsentChecked.value) {
    ElMessage.warning('请先同意法律条款')
    return
  }

  isWeChatDialogOpen.value = true
}

function handleWeChatDialogClose() {
  isWeChatDialogOpen.value = false
  wechatForm.value.code = ''
  isWeChatSubmitting.value = false
}

async function handleWeChatLogin() {
  if (!wechatForm.value.code.trim()) {
    ElMessage.warning('请输入验证码')
    return
  }

  isWeChatSubmitting.value = true
  try {
    const res = await wechatLoginByCode(wechatForm.value.code)
    if (res?.code === 200) {
      await handleLoginSuccess(res.data, route.query.redirectTo as string)
      handleWeChatDialogClose()
    } else {
      ElMessage.error(res?.message || '微信登录失败')
    }
  } catch {
    ElMessage.error('微信登录失败')
  } finally {
    isWeChatSubmitting.value = false
  }
}

async function handlePasskeyLogin() {
  if (requiresLegalConsent.value && !legalConsentChecked.value) {
    ElMessage.warning('请先同意法律条款')
    return
  }

  if (!passkeySupported.value) {
    ElMessage.error('您的设备不支持 Passkey')
    return
  }

  if (typeof navigator?.credentials === 'undefined') {
    ElMessage.error('您的浏览器不支持 Passkey')
    return
  }

  isPasskeyLoading.value = true
  try {
    const beginRes = await beginPasskeyLogin()
    if (beginRes?.code !== 200) {
      throw new Error(beginRes?.message || '无法开始 Passkey 登录')
    }

    const options = prepareCredentialRequestOptions(beginRes?.data?.options || beginRes?.data)
    const credential = await navigator.credentials.get({ publicKey: options }) as PublicKeyCredential | null

    if (!credential) {
      ElMessage.info('Passkey 登录已取消')
      return
    }

    const assertion = buildAssertionResult(credential)
    if (!assertion) {
      throw new Error('无效的 Passkey 响应')
    }

    const finishRes = await finishPasskeyLogin(assertion)
    if (finishRes?.code !== 200) {
      throw new Error(finishRes?.message || '无法完成 Passkey 登录')
    }

    if (!finishRes?.data) {
      throw new Error('Passkey 登录响应缺少用户数据')
    }

    await handleLoginSuccess(finishRes.data, route.query.redirectTo as string)
    ElMessage.success('Passkey 登录成功')
  } catch (error: any) {
    if (error?.name === 'NotAllowedError') {
      ElMessage.info('Passkey 登录已取消或超时')
    } else {
      ElMessage.error(error?.message || 'Passkey 登录失败')
    }
  } finally {
    isPasskeyLoading.value = false
  }
}
</script>
