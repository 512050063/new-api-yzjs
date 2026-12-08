import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import en from 'element-plus/es/locale/lang/en'

export type AppLocale = 'zh-CN' | 'en-US'
export const DEFAULT_LOCALE: AppLocale = 'zh-CN'

const STORAGE_KEY = 'app-locale'

export function normalizeLocale(value?: string | null): AppLocale {
  if (!value) return DEFAULT_LOCALE
  const normalized = value.trim()
  if (normalized === 'en' || normalized.toLowerCase().startsWith('en')) {
    return 'en-US'
  }
  if (normalized === 'zh' || normalized.toLowerCase().startsWith('zh')) {
    return 'zh-CN'
  }
  return DEFAULT_LOCALE
}

export function toBackendLanguage(locale: AppLocale): string {
  return locale === 'en-US' ? 'en' : 'zh'
}

export function fromBackendLanguage(value?: string | null): AppLocale {
  return normalizeLocale(value)
}

function readStoredLocale(): AppLocale {
  if (typeof window === 'undefined') return DEFAULT_LOCALE
  try {
    return normalizeLocale(window.localStorage.getItem(STORAGE_KEY))
  } catch {
    return DEFAULT_LOCALE
  }
}

function writeStoredLocale(locale: AppLocale) {
  if (typeof window === 'undefined') return
  try {
    window.localStorage.setItem(STORAGE_KEY, locale)
  } catch {
    // Ignore storage failures; the runtime locale still changes.
  }
}

function parseSettings(setting?: unknown): Record<string, unknown> {
  if (!setting) return {}
  if (typeof setting === 'object') return setting as Record<string, unknown>
  if (typeof setting !== 'string') return {}
  try {
    const parsed = JSON.parse(setting)
    return parsed && typeof parsed === 'object' ? parsed : {}
  } catch {
    return {}
  }
}

export const useLocaleStore = defineStore('locale', () => {
  const locale = ref<AppLocale>(readStoredLocale())

  const elementLocale = computed(() => (locale.value === 'en-US' ? en : zhCn))
  const backendLanguage = computed(() => toBackendLanguage(locale.value))

  function applyLocale(nextLocale: AppLocale) {
    locale.value = nextLocale
    writeStoredLocale(nextLocale)
  }

  function init() {
    applyLocale(locale.value)
  }

  function setLocale(value: string) {
    applyLocale(normalizeLocale(value))
  }

  function syncFromUserSettings(setting?: unknown) {
    const settings = parseSettings(setting)
    const language = settings.language
    if (typeof language === 'string' && language.trim()) {
      applyLocale(fromBackendLanguage(language))
    }
  }

  return {
    locale,
    elementLocale,
    backendLanguage,
    init,
    setLocale,
    syncFromUserSettings,
  }
})
