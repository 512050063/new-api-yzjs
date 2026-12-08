import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import type { SystemStatus } from '@/features/auth/types'

export const useSystemConfigStore = defineStore('system-config', () => {
  const config = ref<SystemStatus | null>(null)

  const initConfig = (() => {
    try {
      if (typeof window !== 'undefined') {
        const saved = window.localStorage.getItem('status')
        return saved ? JSON.parse(saved) : null
      }
    } catch {
    }
    return null
  })()

  config.value = initConfig

  function setConfig(newConfig: SystemStatus | null) {
    config.value = newConfig
  }

  watch(config, (newConfig) => {
    if (typeof window !== 'undefined' && newConfig) {
      window.localStorage.setItem('status', JSON.stringify(newConfig))
    }
  }, { deep: true })

  return {
    config,
    setConfig,
  }
})
