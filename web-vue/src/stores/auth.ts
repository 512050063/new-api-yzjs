import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import type { AuthUser } from '@/features/auth/types'
import { saveUserId, removeUserId, saveToken, removeToken } from '@/features/auth/lib/storage'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<AuthUser | null>(null)
  const token = ref<string | null>(null)

  const initUser = (() => {
    try {
      if (typeof window !== 'undefined') {
        const saved = window.localStorage.getItem('user')
        return saved ? JSON.parse(saved) : null
      }
    } catch {
      if (typeof window !== 'undefined') {
        window.localStorage.removeItem('user')
      }
    }
    return null
  })()

  const initToken = (() => {
    try {
      if (typeof window !== 'undefined') {
        const saved = window.localStorage.getItem('token')
        return saved || null
      }
    } catch {
      if (typeof window !== 'undefined') {
        window.localStorage.removeItem('token')
      }
    }
    return null
  })()

  user.value = initUser
  token.value = initToken

  function setUser(newUser: AuthUser | null) {
    user.value = newUser
    if (newUser) {
      saveUserId(newUser.id)
    } else {
      removeUserId()
    }
  }

  function setToken(newToken: string | null) {
    token.value = newToken
    if (newToken) {
      saveToken(newToken)
    } else {
      removeToken()
    }
  }

  function reset() {
    user.value = null
    token.value = null
    removeUserId()
    removeToken()
  }

  watch(user, (newUser) => {
    if (typeof window !== 'undefined') {
      if (newUser) {
        window.localStorage.setItem('user', JSON.stringify(newUser))
      } else {
        window.localStorage.removeItem('user')
      }
    }
  }, { deep: true })

  watch(token, (newToken) => {
    if (typeof window !== 'undefined') {
      if (newToken) {
        window.localStorage.setItem('token', newToken)
      } else {
        window.localStorage.removeItem('token')
      }
    }
  })

  return {
    user,
    token,
    setUser,
    setToken,
    reset,
  }
})
