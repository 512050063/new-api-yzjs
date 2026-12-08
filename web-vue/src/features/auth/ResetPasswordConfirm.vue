<template>
  <AuthLayout>
    <div class="reset-password-confirm">
      <h2 class="title">{{ '重置密码' }}</h2>

      <p class="description">
        {{ newPassword ? '您的密码已重置成功' : '确认重置请求以生成新密码。' }}
      </p>

      <div v-if="!isValidResetLink" class="error-alert">
        <el-alert
          :title="'无效的重置链接'"
          type="error"
          :closable="false"
        >
          {{ '请请求一个新的密码重置链接。' }}
        </el-alert>
      </div>

      <el-form class="reset-password-form" v-else>
        <el-form-item :label="'邮箱'">
          <el-input
            :model-value="email"
            type="email"
            disabled
            :placeholder="'等待邮箱...'"
          />
        </el-form-item>

        <el-form-item v-if="newPassword" :label="'新密码'">
          <div class="password-row">
            <el-input
              :model-value="newPassword"
              disabled
              class="password-input"
            />
            <el-button
              type="default"
              :icon="isCopied ? Check : DocumentCopy"
              @click="handleCopy"
            >
              {{ isCopied ? '已复制' : '复制' }}
            </el-button>
          </div>
          <p class="password-hint">
            {{ '密码已复制到剪贴板' }}
          </p>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="w-full"
            :loading="isLoading"
            :disabled="isCounting"
            @click="newPassword ? handleGoToLogin : handleSubmit"
          >
            {{ newPassword ? '返回登录' : (isCounting ? `重试 (${countdown}s)` : '确认重置密码') }}
          </el-button>
        </el-form-item>

        <el-form-item v-if="!newPassword">
          <el-button
            class="w-full"
            @click="handleGoToLogin"
          >
            {{ '返回登录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </AuthLayout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Check, DocumentCopy } from '@element-plus/icons-vue'
import AuthLayout from './AuthLayout.vue'
import { resetPassword } from './api'

const router = useRouter()
const route = useRoute()
const email = computed(() => (route.query.email as string) || '')
const token = computed(() => (route.query.token as string) || '')

const isValidResetLink = computed(() => !!(email.value && token.value))

const newPassword = ref('')
const isLoading = ref(false)
const isCounting = ref(false)
const isCopied = ref(false)
const countdown = ref(30)

let countdownTimer: ReturnType<typeof setInterval> | null = null

function startCountdown() {
  isCounting.value = true
  countdown.value = 30

  if (countdownTimer) {
    clearInterval(countdownTimer)
  }

  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      if (countdownTimer) {
        clearInterval(countdownTimer)
      }
      isCounting.value = false
    }
  }, 1000)
}

async function handleSubmit() {
  if (!isValidResetLink.value) {
    ElMessage.error('无效的重置链接，请请求一个新的密码重置')
    return
  }

  isLoading.value = true
  try {
    const res = await resetPassword(email.value, token.value)
    if (res?.success) {
      if (res.data) {
        newPassword.value = res.data as string
        await handleCopy()
      }
      startCountdown()
    } else {
      ElMessage.error(res?.message || '密码重置失败，请稍后重试')
    }
  } catch (error) {
    console.error('Reset password failed:', error)
  } finally {
    isLoading.value = false
  }
}

function handleGoToLogin() {
  router.push('/sign-in')
}

async function handleCopy() {
  if (!newPassword.value) return

  try {
    await navigator.clipboard.writeText(newPassword.value)
    isCopied.value = true
    ElMessage.success('密码已复制到剪贴板')
    
    setTimeout(() => {
      isCopied.value = false
    }, 2000)
  } catch {
    ElMessage.error('复制失败，请手动复制')
  }
}

onMounted(() => {
  // 组件挂载时的初始化
})
</script>

<style scoped>
.reset-password-confirm {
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
  margin-bottom: 1.5rem;
}

.error-alert {
  margin-bottom: 1.5rem;
}

.reset-password-form {
  margin-bottom: 1rem;
}

.w-full {
  width: 100%;
}

.password-row {
  display: flex;
  gap: 8px;
}

.password-input {
  flex: 1;
}

.password-hint {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}
</style>
