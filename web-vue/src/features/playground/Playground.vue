
<template>
  <div class="relative flex size-full overflow-hidden">
    <!-- 左侧会话列表侧边栏 -->
    <div class="hidden md:flex md:w-64 md:flex-shrink-0">
      <ChatSidebar
        :sessions="chatStore.sessions"
        :current-session-id="chatStore.currentSessionId"
        @create-session="handleCreateSession"
        @switch-session="handleSwitchSession"
        @delete-session="handleDeleteSession"
        @rename-session="handleRenameSession"
      />
    </div>

    <!-- 中间配置面板（可折叠） -->
    <div class="hidden lg:flex lg:w-72 lg:flex-shrink-0">
      <SettingsPanel
        :config="config"
        :parameter-enabled="parameterEnabled"
        :models="models"
        :groups="groups"
        @update:config="updateConfig"
        @update:parameter-enabled="updateParameterEnabled"
      />
    </div>

    <!-- 右侧聊天区域 -->
    <div class="flex flex-1 flex-col overflow-hidden">
      <div class="flex flex-1 flex-col overflow-hidden">
        <PlaygroundChat
          :messages="messages"
          :is-generating="isGenerating"
          :editing-key="editingMessageKey"
          @copy-message="handleCopyMessage"
          @regenerate-message="handleRegenerateMessage"
          @edit-message="handleEditMessage"
          @delete-message="handleDeleteMessage"
          @retry-message="handleRetryMessage"
          @cancel-edit="handleEditOpenChange(false)"
          @save-edit="applyEdit($event, false)"
          @save-edit-and-submit="applyEdit($event, true)"
        />
      </div>
      <div class="mx-auto w-full max-w-4xl">
        <PlaygroundInput
          :disabled="isGenerating"
          :is-generating="isGenerating"
          :is-model-loading="isLoadingModels"
          :models="models"
          :model-value="config.model"
          :tokens="tokens"
          :token-value="selectedTokenId"
          :endpoint-value="config.endpointType"
          @submit="handleSendMessage"
          @stop="stopGeneration"
          @update:model-value="updateConfig('model', $event)"
          @update:token-value="handleTokenChange"
          @update:endpoint-value="handleEndpointChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed, nextTick } from 'vue'
import { useQuery } from '@tanstack/vue-query'
import { ElMessage } from 'element-plus'
import { getUserModels, getUserGroups, getUserTokens, getTokenKey, createImage, createVideoTask, getVideoTaskStatus } from './api'
import { DEFAULT_GROUP, COMMAND_PATTERNS } from './constants'
import { usePlaygroundState, useChatHandler } from './hooks'
import { useChatStore } from './stores/chatStore'
import { createUserMessage, createLoadingAssistantMessage } from './lib'
import PlaygroundChat from './components/PlaygroundChat.vue'
import PlaygroundInput from './components/PlaygroundInput.vue'
import SettingsPanel from './components/SettingsPanel.vue'
import ChatSidebar from './components/ChatSidebar.vue'
import type { Message, PlaygroundConfig } from './types'

const chatStore = useChatStore()

const {
  config,
  parameterEnabled,
  messages,
  models,
  groups,
  tokens,
  updateConfig,
  updateParameterEnabled,
  updateMessages,
  setModels,
  setGroups,
  setTokens
} = usePlaygroundState()

// 同步消息到 chatStore - 使用标志位防止循环更新
const currentSessionId = computed(() => chatStore.currentSessionId)
let isSyncingMessages = false

watch(messages, (newMessages) => {
  if (isSyncingMessages) return
  if (currentSessionId.value) {
    isSyncingMessages = true
    chatStore.updateSessionMessages(currentSessionId.value, newMessages)
    nextTick(() => { isSyncingMessages = false })
  }
}, { deep: true })

// 从 chatStore 加载消息
watch(() => chatStore.currentMessages, (newMessages) => {
  if (isSyncingMessages) return
  isSyncingMessages = true
  updateMessages(newMessages || [])
  nextTick(() => { isSyncingMessages = false })
}, { immediate: true })

const { sendChat, stopGeneration, isStreaming: isGenerating } = useChatHandler({
  config,
  parameterEnabled,
  onMessageUpdate: (updater) => {
    if (typeof updater === 'function') {
      updateMessages(updater(messages.value))
    } else {
      updateMessages(updater)
    }
  }
})

const editingMessageKey = ref<string | null>(null)
const selectedTokenId = ref<number | null>(null)

// 获取模型列表
const { data: modelsData, isLoading: isLoadingModels } = useQuery({
  queryKey: ['playground-models'],
  queryFn: getUserModels,
  staleTime: 50 * 60 * 1000, // 5分钟内数据保持新鲜
  refetchOnWindowFocus: false, // 禁用窗口聚焦时的重新获取
  refetchOnReconnect: false, // 禁用网络重新连接时的重新获取
  refetchInterval: false, // 禁用定时重新获取
})

// 获取分组列表
const { data: groupsData } = useQuery({
  queryKey: ['playground-groups'],
  queryFn: getUserGroups,
  staleTime: 50 * 60 * 1000,
  refetchOnWindowFocus: false,
  refetchOnReconnect: false,
  refetchInterval: false,
})

// 获取令牌列表
const { data: tokensData } = useQuery({
  queryKey: ['playground-tokens'],
  queryFn: getUserTokens,
  staleTime: 50 * 60 * 1000,
  refetchOnWindowFocus: false,
  refetchOnReconnect: false,
  refetchInterval: false,
})

watch(modelsData, (newModels) => {
  if (newModels) {
    setModels(newModels)
    const isValidModel = newModels.some((m: any) => m.value === config.value.model)
    if (newModels.length > 0 && !isValidModel) {
      updateConfig('model', newModels[0].value)
    }
  }
})

watch(groupsData, (newGroups) => {
  if (newGroups) {
    const hasAutoGroup = newGroups.some((g: any) => g.value === DEFAULT_GROUP)
    const processedGroups = hasAutoGroup
      ? newGroups
      : [
          {
            value: DEFAULT_GROUP,
            label: 'Auto',
            ratio: 1,
            desc: 'Circuit Breaker'
          },
          ...newGroups
        ]
    setGroups(processedGroups)
  }
})

watch(tokensData, (newTokens) => {
  if (newTokens) {
    setTokens(newTokens)
  }
})

// 会话管理
function handleCreateSession() {
  chatStore.createSession()
  updateMessages([])
}

function handleSwitchSession(sessionId: string) {
  chatStore.switchSession(sessionId)
}

function handleDeleteSession(sessionId: string) {
  chatStore.deleteSession(sessionId)
}

function handleRenameSession(sessionId: string, title: string) {
  chatStore.renameSession(sessionId, title)
}

// 令牌选择 - 合并为一次 updateConfig 避免多次触发深度 watch
async function handleTokenChange(tokenId: number | null) {
  selectedTokenId.value = tokenId
  if (tokenId) {
    try {
      const key = await getTokenKey(tokenId)
      const token = tokens.value.find(t => t.id === tokenId)
      // 合并为一次更新，避免多次触发 config 的深度 watch
      updateConfig({
        tokenKey: key,
        token: token?.name || ''
      })
    } catch (error) {
      ElMessage.error('获取令牌密钥失败')
    }
  } else {
    updateConfig({
      tokenKey: '',
      token: ''
    })
  }
}

// 端点类型切换
function handleEndpointChange(endpointType: string) {
  updateConfig('endpointType', endpointType)
}

// 发送消息（支持指令分发）
async function handleSendMessage(text: string, images?: string[]) {
  // 检查是否是 /img 指令
  const imgMatch = text.match(COMMAND_PATTERNS.IMAGE)
  if (imgMatch) {
    await handleImageGeneration(imgMatch[1])
    return
  }

  // 检查是否是 /video 指令
  const videoMatch = text.match(COMMAND_PATTERNS.VIDEO)
  if (videoMatch) {
    await handleVideoGeneration(videoMatch[1])
    return
  }

  // 普通聊天消息
  const userMessage = createUserMessage(text)
  
  // 如果有图片，添加到 mediaUrls
  if (images && images.length > 0) {
    userMessage.mediaUrls = images
    userMessage.type = 'image'
  }
  
  const assistantMessage = createLoadingAssistantMessage()
  const newMessages = [...messages.value, userMessage, assistantMessage]
  updateMessages(newMessages)
  sendChat(newMessages)
}

// 图片生成
async function handleImageGeneration(prompt: string) {
  if (!config.value.tokenKey) {
    ElMessage.warning('请先选择令牌')
    return
  }

  const userMessage = createUserMessage(`/img ${prompt}`)
  const assistantMessage = createLoadingAssistantMessage()
  updateMessages([...messages.value, userMessage, assistantMessage])

  try {
    const imageUrl = await createImage(prompt, config.value.model, config.value.tokenKey)
    const newMessages = messages.value.map(m => 
      m.key === assistantMessage.key
        ? {
            ...m,
            type: 'image' as const,
            mediaUrls: [imageUrl],
            versions: [{ ...m.versions[0], content: `已生成图片：${prompt}` }],
            status: 'complete' as const,
          }
        : m
    )
    updateMessages(newMessages)
  } catch (error: any) {
    const newMessages = messages.value.map(m =>
      m.key === assistantMessage.key
        ? {
            ...m,
            versions: [{ ...m.versions[0], content: error?.message || '图片生成失败' }],
            status: 'error' as const,
          }
        : m
    )
    updateMessages(newMessages)
  }
}

// 视频生成
async function handleVideoGeneration(prompt: string) {
  if (!config.value.tokenKey) {
    ElMessage.warning('请先选择令牌')
    return
  }

  const userMessage = createUserMessage(`/video ${prompt}`)
  const assistantMessage = createLoadingAssistantMessage()
  updateMessages([...messages.value, userMessage, assistantMessage])

  try {
    const task = await createVideoTask(prompt, config.value.model, config.value.tokenKey)
    
    // 轮询视频任务状态
    const maxAttempts = 60
    let attempts = 0
    const pollInterval = setInterval(async () => {
      attempts++
      if (attempts > maxAttempts) {
        clearInterval(pollInterval)
        const newMessages = messages.value.map(m =>
          m.key === assistantMessage.key
            ? {
                ...m,
                versions: [{ ...m.versions[0], content: '视频生成超时' }],
                status: 'error' as const,
              }
            : m
        )
        updateMessages(newMessages)
        return
      }

      try {
        const status = await getVideoTaskStatus(task.taskId, config.value.tokenKey)
        if (status.status === 'SUCCESS' && status.videoUrl) {
          clearInterval(pollInterval)
          const newMessages = messages.value.map(m =>
            m.key === assistantMessage.key
              ? {
                  ...m,
                  type: 'video' as const,
                  mediaUrls: [status.videoUrl!],
                  versions: [{ ...m.versions[0], content: `已生成视频：${prompt}` }],
                  status: 'complete' as const,
                }
              : m
          )
          updateMessages(newMessages)
        } else if (status.status === 'FAILED') {
          clearInterval(pollInterval)
          const newMessages = messages.value.map(m =>
            m.key === assistantMessage.key
              ? {
                  ...m,
                  versions: [{ ...m.versions[0], content: status.error || '视频生成失败' }],
                  status: 'error' as const,
                }
              : m
          )
          updateMessages(newMessages)
        }
      } catch (error: any) {
        clearInterval(pollInterval)
        const newMessages = messages.value.map(m =>
          m.key === assistantMessage.key
            ? {
                ...m,
                versions: [{ ...m.versions[0], content: error?.message || '视频生成失败' }],
                status: 'error' as const,
              }
            : m
        )
        updateMessages(newMessages)
      }
    }, 3000)
  } catch (error: any) {
    const newMessages = messages.value.map(m =>
      m.key === assistantMessage.key
        ? {
            ...m,
            versions: [{ ...m.versions[0], content: error?.message || '视频生成失败' }],
            status: 'error' as const,
          }
        : m
    )
    updateMessages(newMessages)
  }
}

function handleCopyMessage(message: Message) {
  console.log('Message copied:', message.key)
}

function handleRegenerateMessage(message: Message) {
  const messageIndex = messages.value.findIndex((m) => m.key === message.key)
  if (messageIndex === -1) return

  const messagesUpToHere = messages.value.slice(0, messageIndex)
  const loadingMessage = createLoadingAssistantMessage()
  const newMessages = [...messagesUpToHere, loadingMessage]

  updateMessages(newMessages)
  sendChat(newMessages)
}

function handleRetryMessage(message: Message) {
  // 找到错误消息之前的最后一条用户消息
  const errorIndex = messages.value.findIndex((m) => m.key === message.key)
  if (errorIndex === -1) return

  // 找到对应的用户消息（错误消息的前一条）
  let userMessageIndex = errorIndex - 1
  while (userMessageIndex >= 0 && messages.value[userMessageIndex].from !== 'user') {
    userMessageIndex--
  }

  if (userMessageIndex < 0) return

  // 截取到用户消息，重新发送
  const messagesUpToUser = messages.value.slice(0, userMessageIndex + 1)
  const loadingMessage = createLoadingAssistantMessage()
  const newMessages = [...messagesUpToUser, loadingMessage]

  updateMessages(newMessages)
  sendChat(newMessages)
}

function handleEditMessage(message: Message) {
  editingMessageKey.value = message.key
}

function handleEditOpenChange(open: boolean) {
  if (!open) {
    editingMessageKey.value = null
  }
}

function applyEdit(newContent: string, submit: boolean) {
  if (!editingMessageKey.value) return
  const index = messages.value.findIndex((m) => m.key === editingMessageKey.value)
  if (index === -1) return

  const updated = messages.value.map((m) =>
    m.key === editingMessageKey.value
      ? { ...m, versions: [{ ...m.versions[0], content: newContent }] }
      : m
  )

  editingMessageKey.value = null

  if (!submit || updated[index].from !== 'user') {
    updateMessages(updated)
    return
  }

  const toSubmit = [
    ...updated.slice(0, index + 1),
    createLoadingAssistantMessage()
  ]
  updateMessages(toSubmit)
  sendChat(toSubmit)
}

function handleDeleteMessage(message: Message) {
  const newMessages = messages.value.filter((m) => m.key !== message.key)
  updateMessages(newMessages)
}
</script>
