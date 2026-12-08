<template>
  <AuthLayout>
    <div class="sign-up">
      <h2 class="title">{{ '注册' }}</h2>

      <div class="links">
        <router-link to="/sign-in">{{ '已有账号？立即登录' }}</router-link>
      </div>

      <el-form :model="registerForm" class="register-form">
        <el-form-item :label="'用户名'">
          <el-input
            v-model="registerForm.username"
            :placeholder="'请输入用户名'"
          />
        </el-form-item>

        <el-form-item :label="'邮箱'">
          <el-input
            v-model="registerForm.email"
            type="email"
            :placeholder="'请输入邮箱'"
          />
        </el-form-item>

        <el-form-item :label="'密码'">
          <PasswordInput
            v-model="registerForm.password"
            :placeholder="'请输入密码 (8-20位)'"
          />
        </el-form-item>

        <el-form-item :label="'确认密码'">
          <PasswordInput
            v-model="registerForm.confirmPassword"
            :placeholder="'请再次输入密码'"
          />
        </el-form-item>

        <el-form-item :label="'图形验证码'">
          <div class="captcha-row">
            <el-input
              v-model="registerForm.captchaCode"
              :placeholder="'请输入图形验证码'"
              maxlength="6"
            />
            <img
              v-if="captchaImage"
              :src="captchaImage"
              class="captcha-img"
              alt="captcha"
              @click="refreshCaptcha"
              :title="'点击刷新'"
            />
            <div v-else class="captcha-img placeholder" @click="refreshCaptcha">
              {{ '加载中...' }}
            </div>
          </div>
        </el-form-item>

        <el-form-item :label="'邮箱验证码'">
          <div class="captcha-row">
            <el-input
              v-model="registerForm.verificationCode"
              :placeholder="'请输入邮箱验证码'"
              maxlength="6"
            />
            <el-button
              :disabled="isEmailCodeSending || emailCountdown > 0 || !registerForm.email || !registerForm.captchaCode"
              :loading="isEmailCodeSending"
              @click="handleSendEmailCode"
              class="send-code-btn"
            >
              {{ emailCountdown > 0 ? `${emailCountdown}s 后重试` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item :label="'推广码'">
          <el-input
            v-model="registerForm.aff"
            :placeholder="'选填，填写邀请人推广码'"
            maxlength="32"
            @input="handleAffInput"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="w-full"
            :loading="isLoading"
            @click="handleRegister"
          >
            {{ '注册' }}
          </el-button>
        </el-form-item>

        <Turnstile
          v-if="isTurnstileEnabled && turnstileSiteKey"
          :site-key="turnstileSiteKey"
          @verify="handleTurnstileVerify"
          @expire="handleTurnstileExpire"
          @error="handleTurnstileError"
        />

        <LegalConsent
          v-model="legalConsentChecked"
          :status="status"
        />
      </el-form>

      <OAuthProviders
        :status="status"
        :disabled="isLoading || !legalConsentChecked"
      />
    </div>
  </AuthLayout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from './AuthLayout.vue'
import PasswordInput from './components/PasswordInput.vue'
import Turnstile from './components/Turnstile.vue'
import LegalConsent from './components/LegalConsent.vue'
import OAuthProviders from './components/OAuthProviders.vue'
import {
  register,
  getStatus,
  getCaptcha,
  sendEmailVerifyCode,
} from './api'
import { useSystemConfigStore } from '@/stores/system-config'
import { getAffiliateCode, saveAffiliateCode } from './lib/storage'

const router = useRouter()
const systemConfigStore = useSystemConfigStore()

const registerForm = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  captchaKey: '',
  captchaCode: '',
  verificationCode: '',
  aff: '',
})

const captchaImage = ref('')
const isLoading = ref(false)
const isEmailCodeSending = ref(false)
const emailCountdown = ref(0)
const turnstileToken = ref('')
const legalConsentChecked = ref(true)
const affFromUrl = ref('')
const isAffEdited = ref(false)

let emailCountdownTimer: ReturnType<typeof setInterval> | null = null

const status = computed(() => systemConfigStore.config)
const isTurnstileEnabled = computed(
  () => !!(status.value?.turnstile_check && status.value?.turnstile_site_key)
)
const turnstileSiteKey = computed(() => status.value?.turnstile_site_key || '')
const hasUserAgreement = computed(() => !!status.value?.user_agreement_enabled)
const hasPrivacyPolicy = computed(() => !!status.value?.privacy_policy_enabled)
const requiresLegalConsent = computed(
  () => hasUserAgreement.value || hasPrivacyPolicy.value
)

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

async function refreshCaptcha() {
  try {
    const res = await getCaptcha()
    if (res?.captchaKey) {
      registerForm.value.captchaKey = res.captchaKey
      let src = res.imageBase64
      if (src && !src.startsWith('data:image')) {
        src = 'data:image/png;base64,' + src
      }
      captchaImage.value = src
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '图形验证码加载失败，请稍后重试')
  }
}

function startEmailCountdown() {
  emailCountdown.value = 60
  if (emailCountdownTimer) {
    clearInterval(emailCountdownTimer)
  }
  emailCountdownTimer = setInterval(() => {
    emailCountdown.value--
    if (emailCountdown.value <= 0) {
      if (emailCountdownTimer) {
        clearInterval(emailCountdownTimer)
      }
      emailCountdown.value = 0
    }
  }, 1000)
}

onMounted(() => {
  loadStatus()
  refreshCaptcha()
  if (requiresLegalConsent.value) {
    legalConsentChecked.value = false
  }
  const params = new URLSearchParams(window.location.search)
  const urlAff = params.get('aff')
  if (urlAff) {
    affFromUrl.value = urlAff
    registerForm.value.aff = urlAff
    saveAffiliateCode(urlAff)
  }
})

function handleAffInput() {
  isAffEdited.value = true
}

function handleTurnstileVerify(token: string) {
  turnstileToken.value = token
}

function handleTurnstileExpire() {
  turnstileToken.value = ''
}

function handleTurnstileError() {
  turnstileToken.value = ''
}

function validateEmail(email: string): boolean {
  return /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)
}

async function handleSendEmailCode() {
  if (!validateEmail(registerForm.value.email)) {
    ElMessage.warning('请输入合法的邮箱')
    return
  }
  if (!registerForm.value.captchaCode) {
    ElMessage.warning('请先输入图形验证码')
    return
  }

  isEmailCodeSending.value = true
  try {
    const res = await sendEmailVerifyCode(
      registerForm.value.email,
      'register',
      registerForm.value.captchaKey,
      registerForm.value.captchaCode
    )
    if (res?.success || res?.code === 200) {
      ElMessage.success('验证码已发送，请注意查收邮件')
      startEmailCountdown()
      // 刷新图形验证码，避免被重复使用
      await refreshCaptcha()
    } else {
      ElMessage.error(res?.message || '验证码发送失败，请稍后重试')
      // 发送失败同样刷新，避免被一次性消耗
      await refreshCaptcha()
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '验证码发送失败，请稍后重试')
    await refreshCaptcha()
  } finally {
    isEmailCodeSending.value = false
  }
}

async function handleRegister() {
  if (!registerForm.value.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!validateEmail(registerForm.value.email)) {
    ElMessage.warning('请输入合法的邮箱')
    return
  }
  if (!registerForm.value.password || !registerForm.value.confirmPassword) {
    ElMessage.warning('请输入密码')
    return
  }
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (
    registerForm.value.password.length < 8 ||
    registerForm.value.password.length > 20
  ) {
    ElMessage.warning('密码长度应为 8-20 位')
    return
  }
  if (!registerForm.value.captchaCode || !registerForm.value.captchaKey) {
    ElMessage.warning('请完成图形验证码')
    return
  }
  if (!registerForm.value.verificationCode) {
    ElMessage.warning('请输入邮箱验证码')
    return
  }
  if (requiresLegalConsent.value && !legalConsentChecked.value) {
    ElMessage.warning('请先同意法律条款')
    return
  }

  isLoading.value = true
  try {
    let aff = ''
    if (isAffEdited.value) {
      aff = registerForm.value.aff
    } else {
      aff = affFromUrl.value || registerForm.value.aff
    }
    if (!aff) {
      aff = getAffiliateCode()
    }
    const res = await register({
      username: registerForm.value.username,
      email: registerForm.value.email,
      password: registerForm.value.password,
      verificationCode: registerForm.value.verificationCode,
      captchaKey: registerForm.value.captchaKey,
      captchaCode: registerForm.value.captchaCode,
      aff,
      turnstile: turnstileToken.value,
    } as any)

    if (res?.success || res?.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/sign-in')
    } else {
      ElMessage.error(res?.message || '注册失败')
      // 失败后刷新图形验证码
      await refreshCaptcha()
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '注册失败，请稍后重试')
    await refreshCaptcha()
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.sign-up {
  width: 100%;
}

.title {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  text-align: center;
}

.links {
  text-align: center;
  margin-bottom: 1.5rem;
}

.links a {
  color: var(--el-color-primary);
  text-decoration: none;
  font-size: 14px;
}

.links a:hover {
  text-decoration: underline;
}

.register-form {
  margin-bottom: 1rem;
}

.captcha-row {
  display: flex;
  gap: 8px;
  align-items: center;
  width: 100%;
}

.captcha-row :deep(.el-input) {
  flex: 1;
}

.captcha-img {
  height: 40px;
  width: 120px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid var(--el-border-color);
  cursor: pointer;
  user-select: none;
  background: #fff;
}

.captcha-img.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  background: var(--el-fill-color-light);
}

.send-code-btn {
  white-space: nowrap;
}

.w-full {
  width: 100%;
}
</style>
