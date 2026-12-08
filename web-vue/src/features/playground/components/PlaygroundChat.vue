<template>
  <div ref="scrollContainer" class="flex-1 overflow-y-auto">
    <div class="mx-auto w-full max-w-4xl px-4 py-4">
      <div v-for="message in messages" :key="message.key" class="group mb-6">
        <div class="flex items-start gap-4">
          <div
            :class="[
              'w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0',
              message.from === 'user'
                ? 'bg-blue-500 text-white'
                : 'bg-green-500 text-white'
            ]"
          >
            <el-icon>
              <User v-if="message.from === 'user'" />
              <ChatDotRound v-else />
            </el-icon>
          </div>

          <div class="flex-1 min-w-0">
            <template v-if="isEditing(message.key)">
              <el-input
                v-model="editValue"
                type="textarea"
                :rows="8"
                class="mb-2 font-mono text-sm"
                @keyup.enter.ctrl="applyEditAndSubmit"
              />
              <div class="flex gap-2">
                <el-button
                  v-if="message.from === 'user'"
                  size="small"
                  type="primary"
                  :disabled="isEmpty || !isChanged"
                  @click="applyEditAndSubmit"
                >
                  保存并提交
                </el-button>
                <el-button
                  size="small"
                  :disabled="isEmpty || !isChanged"
                  @click="applyEdit"
                >
                  保存
                </el-button>
                <el-button size="small" @click="cancelEdit">
                  取消
                </el-button>
              </div>
            </template>

            <template v-else>
              <template v-if="showReasoning(message)">
                <div class="mb-2 p-3 bg-gray-50 dark:bg-gray-800 rounded-lg">
                  <div class="flex items-center gap-2 text-sm text-gray-600 dark:text-gray-400 mb-2">
                    <el-icon><ChatLineSquare /></el-icon>
                    <span>思考过程</span>
                    <el-icon v-if="message.isReasoningStreaming" class="animate-spin">
                      <Loading />
                    </el-icon>
                  </div>
                  <div class="text-sm text-gray-700 dark:text-gray-300 whitespace-pre-wrap">
                    {{ message.reasoning?.content }}
                  </div>
                </div>
              </template>

              <template v-if="showLoader(message)">
                <div class="flex items-center gap-2 py-2">
                  <div class="typing-indicator">
                    <span class="typing-dot"></span>
                    <span class="typing-dot"></span>
                    <span class="typing-dot"></span>
                  </div>
                  <span class="text-gray-500">正在思考...</span>
                </div>
              </template>

              <template v-if="message.status === 'error'">
                <div class="flex items-start gap-2">
                  <div class="flex-1">
                    <div class="text-red-500 dark:text-red-400 mb-2">
                      <el-icon class="inline-block mr-1"><WarningFilled /></el-icon>
                      <span>{{ getErrorMessage(message) }}</span>
                    </div>
                    <el-button
                      size="small"
                      type="primary"
                      @click="onRetryMessage(message)"
                    >
                      <el-icon><RefreshRight /></el-icon>
                      重试
                    </el-button>
                  </div>
                </div>
              </template>

              <template v-else-if="showContent(message)">
                <!-- 用户消息 -->
                <div v-if="message.from === 'user'" class="prose prose-sm max-w-none dark:prose-invert">
                  <div class="whitespace-pre-wrap">{{ displayContent(message) }}</div>
                </div>
                
                <!-- AI 消息 - 使用 Markdown 渲染 -->
                <div v-else class="message-content">
                  <MarkdownRender :content="displayContent(message)" />
                </div>
              </template>

              <!-- 媒体预览 -->
              <template v-if="message.mediaUrls && message.mediaUrls.length > 0">
                <div class="mt-2">
                  <MediaPreview
                    v-for="(url, index) in message.mediaUrls"
                    :key="index"
                    :type="message.type === 'image' ? 'image' : 'video'"
                    :url="url"
                  />
                </div>
              </template>

              <MessageActions
                v-if="hasActions"
                :message="message"
                :is-generating="isGenerating"
                :always-visible="isLastAssistantMessage(message)"
                @copy="onCopyMessage"
                @regenerate="onRegenerateMessage"
                @edit="onEditMessage"
                @delete="onDeleteMessage"
              />
            </template>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import {
  User,
  ChatDotRound,
  ChatLineSquare,
  Loading,
  WarningFilled,
  RefreshRight
} from '@element-plus/icons-vue'
import { MESSAGE_ROLES, MESSAGE_STATUS } from '../constants'
import { parseThinkTags } from '../lib'
import MessageError from './MessageError.vue'
import MessageActions from './MessageActions.vue'
import MarkdownRender from './MarkdownRender.vue'
import MediaPreview from './MediaPreview.vue'
import { useAutoScroll } from '../hooks/use-auto-scroll'
import type { Message } from '../types'

interface Props {
  messages: Message[]
  isGenerating?: boolean
  editingKey?: string | null
}

const props = defineProps<Props>()
const emit = defineEmits<{
  copyMessage: [message: Message]
  regenerateMessage: [message: Message]
  editMessage: [message: Message]
  deleteMessage: [message: Message]
  retryMessage: [message: Message]
  cancelEdit: []
  saveEdit: [newContent: string]
  saveEditAndSubmit: [newContent: string]
}>()

const scrollContainer = ref<HTMLElement | null>(null)
const editValue = ref('')
const originalText = ref('')

// 自动滚动
const messagesRef = computed(() => props.messages)
useAutoScroll(scrollContainer, [messagesRef])

watch(() => props.editingKey, (newKey) => {
  if (newKey) {
    const message = props.messages.find(m => m.key === newKey)
    const content = message?.versions?.[0]?.content || ''
    editValue.value = content
    originalText.value = content
  }
})

const isEmpty = computed(() => !editValue.value.trim())
const isChanged = computed(() => editValue.value !== originalText.value)

function isEditing(key: string) {
  return props.editingKey === key
}

function isLastAssistantMessage(message: Message) {
  const lastMessage = props.messages[props.messages.length - 1]
  return lastMessage?.key === message.key && message.from === MESSAGE_ROLES.ASSISTANT
}

function displayContent(message: Message) {
  if (message.from === MESSAGE_ROLES.ASSISTANT) {
    return parseThinkTags(message.versions[0]?.content || '').visibleContent
  }
  return message.versions[0]?.content || ''
}

function showReasoning(message: Message) {
  return message.from === MESSAGE_ROLES.ASSISTANT && !!message.reasoning?.content
}

function showLoader(message: Message) {
  return (
    message.from === MESSAGE_ROLES.ASSISTANT &&
    !message.isReasoningStreaming &&
    (message.status === MESSAGE_STATUS.LOADING ||
      (message.status === MESSAGE_STATUS.STREAMING && !message.versions[0]?.content))
  )
}

function showContent(message: Message) {
  return (
    message.from === MESSAGE_ROLES.USER ||
    !message.isReasoningStreaming
  ) && !!message.versions[0]?.content
}

function getErrorMessage(message: Message): string {
  const errorCode = message.errorCode
  if (errorCode === '401') {
    return '令牌无效或已过期，请检查令牌配置'
  } else if (errorCode === '429') {
    return '请求频率超限，请稍后重试'
  } else if (errorCode?.includes('model')) {
    return '模型不存在或不支持，请切换其他模型'
  }
  return message.versions[0]?.content || '请求失败，请重试'
}

const hasActions = computed(() =>
  props.messages.some(m =>
    m.versions.some(v => v.content) ||
    m.status === MESSAGE_STATUS.ERROR
  )
)

function onCopyMessage(message: Message) {
  emit('copyMessage', message)
}

function onRegenerateMessage(message: Message) {
  emit('regenerateMessage', message)
}

function onEditMessage(message: Message) {
  emit('editMessage', message)
}

function onDeleteMessage(message: Message) {
  emit('deleteMessage', message)
}

function onRetryMessage(message: Message) {
  emit('retryMessage', message)
}

function cancelEdit() {
  emit('cancelEdit')
}

function applyEdit() {
  emit('saveEdit', editValue.value)
}

function applyEditAndSubmit() {
  emit('saveEditAndSubmit', editValue.value)
}
</script>

<style scoped>
.message-content {
  line-height: 1.6;
}

/* 打字动画 */
.typing-indicator {
  display: inline-flex;
  gap: 4px;
  align-items: center;
}

.typing-dot {
  width: 8px;
  height: 8px;
  background-color: #9ca3af;
  border-radius: 50%;
  animation: typing-bounce 1.4s infinite ease-in-out both;
}

.typing-dot:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing-bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}
</style>

