<template>
  <AuthLayout>
    <div class="forgot-password">
      <h2 class="title">{{ '找回密码' }}</h2>

      <p class="description">
        {{ '请输入您注册时使用的邮箱，我们将向您发送验证码以完成密码重置。' }}
      </p>

      <div class="links">
        <router-link to="/sign-in">{{ '返回登录' }}</router-link>
      </div>

      <el-form :model="form" class="forgot-password-form">
        <el-form-item :label="'邮箱'">
          <el-input
            v-model="form.email"
            type="email"
            :placeholder="'请输入邮箱'"
          />
        </el-form-item>

        <el-form-item :label="'图形验证码'">
          <div class="captcha-row">
            <el-input
              v-model="form.captchaCode"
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
              v-model="form.verificationCode"
              :placeholder="'请输入邮箱验证码'"
              maxlength="6"
            />
            <el-button
              :disabled="isEmailCodeSending || emailCountdown > 0 || !form.email || !form.captchaCode"
              :loading="isEmailCodeSending"
              @click="handleSendEmailCode"
              class="send-code-btn"
            >
              {{ emailCountdown > 0 ? `${emailCountdown}s 后重试` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item :label="'新密码'">
          <PasswordInput
            v-model="form.newPassword"
            :placeholder="'请输入新密码 (8-20位)'"
          />
        </el-form-item>

        <el-form-item :label="'确认新密码'">
          <PasswordInput
            v-model="form.confirmPassword"
            :placeholder="'请再次输入新密码'"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="w-full"
            :loading="isLoading"
            @click="handleSubmit"
          >
            {{ '重置密码' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </AuthLayout>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from './AuthLayout.vue'
import PasswordInput from './components/PasswordInput.vue'
import { getCaptcha, sendEmailVerifyCode, resetPasswordByCode } from './api'

const router = useRouter()
const form = ref({
  email: '',
  captchaKey: '',
  captchaCode: '',
  verificationCode: '',
  newPassword: '',
  confirmPassword: '',
})

const captchaImage = ref('')
const isLoading = ref(false)
const isEmailCodeSending = ref(false)
const emailCountdown = ref(0)
let emailCountdownTimer: ReturnType<typeof setInterval> | null = null

function validateEmail(email: string): boolean {
  return /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(email)
}

async function refreshCaptcha() {
  try {
    const res = await getCaptcha()
    if (res?.captchaKey) {
      form.value.captchaKey = res.captchaKey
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
  refreshCaptcha()
})

async function handleSendEmailCode() {
  if (!validateEmail(form.value.email)) {
    ElMessage.warning('请输入合法的邮箱')
    return
  }
  if (!form.value.captchaCode) {
    ElMessage.warning('请先输入图形验证码')
    return
  }

  isEmailCodeSending.value = true
  try {
    const res = await sendEmailVerifyCode(
      form.value.email,
      'reset_password',
      form.value.captchaKey,
      form.value.captchaCode
    )
    if (res?.success || res?.code === 200) {
      ElMessage.success('验证码已发送，请注意查收邮件')
      startEmailCountdown()
      await refreshCaptcha()
    } else {
      ElMessage.error(res?.message || '验证码发送失败，请稍后重试')
      await refreshCaptcha()
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '验证码发送失败，请稍后重试')
    await refreshCaptcha()
  } finally {
    isEmailCodeSending.value = false
  }
}

async function handleSubmit() {
  if (!validateEmail(form.value.email)) {
    ElMessage.warning('请输入合法的邮箱')
    return
  }
  if (!form.value.captchaCode || !form.value.captchaKey) {
    ElMessage.warning('请完成图形验证码')
    return
  }
  if (!form.value.verificationCode) {
    ElMessage.warning('请输入邮箱验证码')
    return
  }
  if (!form.value.newPassword || !form.value.confirmPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (form.value.newPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (
    form.value.newPassword.length < 8 ||
    form.value.newPassword.length > 20
  ) {
    ElMessage.warning('密码长度应为 8-20 位')
    return
  }

  isLoading.value = true
  try {
    const res = await resetPasswordByCode({
      email: form.value.email,
      verificationCode: form.value.verificationCode,
      newPassword: form.value.newPassword,
      confirmPassword: form.value.confirmPassword,
      captchaKey: form.value.captchaKey,
      captchaCode: form.value.captchaCode,
    })
    if (res?.success || res?.code === 200) {
      ElMessage.success('密码重置成功，请使用新密码登录')
      router.push('/sign-in')
    } else {
      ElMessage.error(res?.message || '密码重置失败，请稍后重试')
      await refreshCaptcha()
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '密码重置失败，请稍后重试')
    await refreshCaptcha()
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.forgot-password {
  width: 100%;
}

.title {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  text-align: center;
}

.description {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  text-align: center;
  margin-bottom: 1rem;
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

.forgot-password-form {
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
