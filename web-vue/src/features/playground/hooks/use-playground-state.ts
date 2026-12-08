
import { ref, watch } from 'vue'
import { DEFAULT_CONFIG, DEFAULT_PARAMETER_ENABLED } from '../constants'
import {
  loadConfig,
  saveConfig,
  loadParameterEnabled,
  saveParameterEnabled,
  loadMessages,
  saveMessages,
} from '../lib'
import type {
  Message,
  PlaygroundConfig,
  ParameterEnabled,
  ModelOption,
  GroupOption,
  TokenOption,
} from '../types'

export function usePlaygroundState() {
  const config = ref<PlaygroundConfig>({
    ...DEFAULT_CONFIG,
    ...loadConfig(),
  })

  const parameterEnabled = ref<ParameterEnabled>({
    ...DEFAULT_PARAMETER_ENABLED,
    ...loadParameterEnabled(),
  })

  const messages = ref<Message[]>(loadMessages() || [])
  const models = ref<ModelOption[]>([])
  const groups = ref<GroupOption[]>([])
  const tokens = ref<TokenOption[]>([])

  watch(config, (newConfig) => {
    saveConfig(newConfig)
  }, { deep: true })

  watch(parameterEnabled, (newParams) => {
    saveParameterEnabled(newParams)
  }, { deep: true })

  watch(messages, (newMessages) => {
    saveMessages(newMessages)
  }, { deep: true })

  function updateConfig<K extends keyof PlaygroundConfig>(
    keyOrObj: K | Partial<PlaygroundConfig>,
    value?: PlaygroundConfig[K]
  ) {
    if (typeof keyOrObj === 'string' && value !== undefined) {
      config.value[keyOrObj] = value
    } else if (typeof keyOrObj === 'object') {
      Object.assign(config.value, keyOrObj)
    }
  }

  function updateParameterEnabled(
    keyOrObj: keyof ParameterEnabled | Partial<ParameterEnabled>,
    value?: boolean
  ) {
    if (typeof keyOrObj === 'string' && value !== undefined) {
      parameterEnabled.value[keyOrObj] = value
    } else if (typeof keyOrObj === 'object') {
      Object.assign(parameterEnabled.value, keyOrObj)
    }
  }

  function addImageUrl(url: string) {
    if (url.trim()) {
      config.value.imageUrls.push(url.trim())
    }
  }

  function removeImageUrl(index: number) {
    config.value.imageUrls.splice(index, 1)
  }

  function updateImageUrl(index: number, url: string) {
    if (index >= 0 && index < config.value.imageUrls.length) {
      config.value.imageUrls[index] = url
    }
  }

  function clearImageUrls() {
    config.value.imageUrls = []
  }

  function updateMessages(newMessages: Message[]) {
    messages.value = newMessages
  }

  function clearMessages() {
    messages.value = []
  }

  function resetConfig() {
    config.value = { ...DEFAULT_CONFIG }
    parameterEnabled.value = { ...DEFAULT_PARAMETER_ENABLED }
  }

  function setModels(newModels: ModelOption[]) {
    models.value = newModels
  }

  function setGroups(newGroups: GroupOption[]) {
    groups.value = newGroups
  }

  function setTokens(newTokens: TokenOption[]) {
    tokens.value = newTokens
  }

  return {
    config,
    parameterEnabled,
    messages,
    models,
    groups,
    tokens,
    updateConfig,
    updateParameterEnabled,
    updateMessages,
    clearMessages,
    resetConfig,
    setModels,
    setGroups,
    setTokens,
    addImageUrl,
    removeImageUrl,
    updateImageUrl,
    clearImageUrls,
  }
}

