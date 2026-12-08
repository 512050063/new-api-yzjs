
import { ElMessage } from 'element-plus'
import { Ref } from 'vue'
import { sendChatCompletion } from '../api'
import { MESSAGE_STATUS, ERROR_MESSAGES } from '../constants'
import {
  buildChatCompletionPayload,
  updateAssistantMessageWithError,
  updateLastAssistantMessage,
  processStreamingContent,
  finalizeMessage,
} from '../lib'
import type { Message, PlaygroundConfig, ParameterEnabled } from '../types'
import { useStreamRequest } from './use-stream-request'

interface UseChatHandlerOptions {
  config: Ref<PlaygroundConfig>
  parameterEnabled: Ref<ParameterEnabled>
  onMessageUpdate: (updater: (prev: Message[]) => Message[]) => void
}

export function useChatHandler({
  config,
  parameterEnabled,
  onMessageUpdate,
}: UseChatHandlerOptions) {
  const { sendStreamRequest, stopStream, isStreaming } = useStreamRequest()

  function handleStreamUpdate(type: 'reasoning' | 'content', chunk: string) {
    onMessageUpdate((prev) =>
      updateLastAssistantMessage(prev, (message) => {
        if (message.status === MESSAGE_STATUS.ERROR) return message

        if (type === 'reasoning') {
          return {
            ...message,
            reasoning: {
              content: (message.reasoning?.content || '') + chunk,
              duration: 0,
            },
            isReasoningStreaming: true,
            status: MESSAGE_STATUS.STREAMING,
          }
        }

        return {
          ...processStreamingContent(message, chunk),
          status: MESSAGE_STATUS.STREAMING,
        }
      })
    )
  }

  function handleStreamComplete() {
    onMessageUpdate((prev) =>
      updateLastAssistantMessage(prev, (message) =>
        message.status === MESSAGE_STATUS.COMPLETE ||
        message.status === MESSAGE_STATUS.ERROR
          ? message
          : { ...finalizeMessage(message), status: MESSAGE_STATUS.COMPLETE }
      )
    )
  }

  function handleStreamError(error: string, errorCode?: string) {
    ElMessage.error(error)
    onMessageUpdate((prev) =>
      updateAssistantMessageWithError(prev, error, errorCode)
    )
  }

  function sendStreamingChat(messages: Message[]) {
    const payload = buildChatCompletionPayload(
      messages,
      config.value,
      parameterEnabled.value
    )
    sendStreamRequest(
      payload,
      handleStreamUpdate,
      handleStreamComplete,
      handleStreamError,
      config.value.tokenKey
    )
  }

  async function sendNonStreamingChat(messages: Message[]) {
    const payload = buildChatCompletionPayload(
      messages,
      config.value,
      parameterEnabled.value
    )

    try {
      const response = await sendChatCompletion(payload, config.value.tokenKey)
      const choice = response.choices?.[0]
      if (!choice) return

      onMessageUpdate((prev) =>
        updateLastAssistantMessage(prev, (message) => ({
          ...finalizeMessage(
            {
              ...message,
              versions: [
                {
                  ...message.versions[0],
                  content: choice.message?.content || '',
                },
              ],
            },
            choice.message?.reasoning_content
          ),
          status: MESSAGE_STATUS.COMPLETE,
        }))
      )
    } catch (error: any) {
      handleStreamError(
        error?.response?.data?.message ||
          error?.message ||
          ERROR_MESSAGES.API_REQUEST_ERROR,
        error?.response?.data?.error?.code
      )
    }
  }

  function sendChat(messages: Message[]) {
    if (config.value.stream) {
      sendStreamingChat(messages)
    } else {
      sendNonStreamingChat(messages)
    }
  }

  function stopGeneration() {
    stopStream()
    onMessageUpdate((prev) =>
      updateLastAssistantMessage(prev, (message) =>
        message.status === MESSAGE_STATUS.LOADING ||
        message.status === MESSAGE_STATUS.STREAMING
          ? { ...finalizeMessage(message), status: MESSAGE_STATUS.COMPLETE }
          : message
      )
    )
  }

  return {
    sendChat,
    stopGeneration,
    isStreaming,
  }
}

