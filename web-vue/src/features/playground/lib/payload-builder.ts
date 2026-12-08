
import type {
  ChatCompletionRequest,
  Message,
  PlaygroundConfig,
  ParameterEnabled,
  ContentPart,
  ChatCompletionMessage,
} from '../types'
import { formatMessageForAPI, isValidMessage, buildMessageContent, getCurrentVersion } from './message-utils'

export function buildChatCompletionPayload(
  messages: Message[],
  config: PlaygroundConfig,
  parameterEnabled: ParameterEnabled
): ChatCompletionRequest {
  let processedMessages: ChatCompletionMessage[] = messages.filter(isValidMessage).map(formatMessageForAPI)
  
  // 如果配置了系统提示词，添加到消息开头
  if (config.systemPrompt && config.systemPrompt.trim()) {
    processedMessages = [
      { role: 'system', content: config.systemPrompt },
      ...processedMessages
    ]
  }
  
  // 如果设置了上下文长度限制，截取最近的消息
  if (config.maxContextLength > 0 && processedMessages.length > config.maxContextLength) {
    // 保留系统消息（如果有）和最近的消息
    const hasSystemMessage = processedMessages[0]?.role === 'system'
    const startIndex = hasSystemMessage ? 1 : 0
    const recentMessages = processedMessages.slice(-config.maxContextLength + startIndex)
    processedMessages = hasSystemMessage 
      ? [processedMessages[0], ...recentMessages]
      : recentMessages
  }
  
  // 如果启用了图片功能且有图片URL，更新最后一条用户消息
  if (config.imageEnabled && config.imageUrls.length > 0 && processedMessages.length > 0) {
    const lastMessage = processedMessages[processedMessages.length - 1]
    if (lastMessage.role === 'user') {
      // 构建包含图片的内容
      const textContent = typeof lastMessage.content === 'string' 
        ? lastMessage.content 
        : getTextContentFromParts(lastMessage.content)
      
      const newContent = buildMessageContent(textContent, config.imageUrls)
      processedMessages = [
        ...processedMessages.slice(0, -1),
        { ...lastMessage, content: newContent }
      ]
    }
  }

  const payload: ChatCompletionRequest = {
    model: config.model,
    group: config.group,
    messages: processedMessages,
    stream: config.stream,
  }

  const parameterKeys: Array<keyof ParameterEnabled> = [
    'temperature',
    'topP',
    'max_tokens',
    'frequencyPenalty',
    'presencePenalty',
    'seed',
  ]

  parameterKeys.forEach((key) => {
    if (parameterEnabled[key]) {
      const value = config[key as keyof PlaygroundConfig]
      if (value !== undefined && value !== null) {
        ;(payload as any)[key] = value
      }
    }
  })

  return payload
}

function getTextContentFromParts(content: string | ContentPart[]): string {
  if (typeof content === 'string') {
    return content
  }
  const textPart = content.find((part) => part.type === 'text')
  return textPart?.text || ''
}

