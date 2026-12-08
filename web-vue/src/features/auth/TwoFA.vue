<template>
  <AuthLayout>
    <div class="two-fa">
      <h2 class="title">{{ '双重验证' }}</h2>

      <p class="description">
        {{ '请输入身份验证器中的验证码以继续。' }}
      </p>

      <div class="links">
        <router-link to="/sign-in">{{ '会话超时？重新登录' }}</router-link>
      </div>

      <el-form :model="form" class="two-fa-form">
        <el-form-item :label="'验证码'">
          <el-input
            v-model="form.code"
            :placeholder="'请输入6位验证码'"
            maxlength="6"
            autocomplete="one-time-code"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            class="w-full"
            :loading="isLoading"
            @click="handleSubmit"
          >
            {{ '验证并登录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </AuthLayout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from './AuthLayout.vue'
import { login2fa } from './api'
import { useAuthStore } from '@/stores/auth'
import type { AuthUser } from './types'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const form = ref({
  code: '',
})

const isLoading = ref(false)

async function handleSubmit() {
  if (!form.value.code) {
    ElMessage.warning('请输入邮箱验证码')
    return
  }

  isLoading.value = true
  try {
    const res = await login2fa({ code: form.value.code })

    if (res?.success && res?.data) {
      const userData = res.data
      
      if (typeof userData === 'object' && 'token' in userData) {
        const authData = userData as any
        if (authData.token) {
          authStore.setToken(authData.token)
        }

        const user: AuthUser = {
          id: authData.id || 1,
          username: authData.username || '',
          displayName: authData.displayName || authData.display_name,
          email: authData.email || '',
          role: authData.role,
          is_superuser: authData.role === 100 || authData.role === 1,
        }

        authStore.setUser(user)
        ElMessage.success('登录成功')
      } else {
        authStore.setUser(userData as AuthUser)
        ElMessage.success('登录成功')
      }

      const redirectTo = (route.query.redirectTo as string) || '/app/dashboard'
      setTimeout(() => {
        router.push(redirectTo)
      }, 100)
    } else {
      ElMessage.error(res?.message || '验证失败，请检查验证码')
    }
  } catch (error: any) {
    console.error('Two-factor auth failed:', error)
    ElMessage.error(error?.message || '验证失败，请稍后重试')
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.two-fa {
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

.two-fa-form {
  margin-bottom: 1rem;
}

.w-full {
  width: 100%;
}
</style>
