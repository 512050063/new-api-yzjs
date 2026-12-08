
export type MessageRole = 'user' | 'assistant' | 'system'

export type MessageStatus = 'loading' | 'streaming' | 'complete' | 'error'

export interface MessageVersion {
  id: string
  content: string
}

export type MediaType = 'text' | 'image' | 'video'

export interface Message {
  key: string
  from: MessageRole
  type?: MediaType
  versions: MessageVersion[]
  sources?: { href: string; title: string }[]
  mediaUrls?: string[]
  reasoning?: {
    content: string
    duration: number
  }
  isReasoningStreaming?: boolean
  isReasoningComplete?: boolean
  isContentComplete?: boolean
  status?: MessageStatus
  errorCode?: string | null
}

export interface ChatCompletionMessage {
  role: MessageRole
  content: string | ContentPart[]
}

export interface ContentPart {
  type: 'text' | 'image_url'
  text?: string
  image_url?: {
    url: string
  }
}

export interface ChatCompletionRequest {
  model: string
  group?: string
  messages: ChatCompletionMessage[]
  stream: boolean
  temperature?: number
  topP?: number
  max_tokens?: number
  frequencyPenalty?: number
  presencePenalty?: number
  seed?: number
}

export interface ChatCompletionChunk {
  id: string
  object: string
  created: number
  model: string
  choices: Array<{
    index: number
    delta: {
      role?: MessageRole
      content?: string
      reasoning_content?: string
    }
    finish_reason: string | null
  }>
}

export interface ChatCompletionResponse {
  id: string
  object: string
  created: number
  model: string
  choices: Array<{
    index: number
    message: {
      role: MessageRole
      content: string
      reasoning_content?: string
    }
    finish_reason: string
  }>
  usage?: {
    prompt_tokens: number
    completion_tokens: number
    total_tokens: number
  }
}

export interface PlaygroundConfig {
  model: string
  group: string
  temperature: number
  topP: number
  max_tokens: number
  frequencyPenalty: number
  presencePenalty: number
  seed: number | null
  stream: boolean
  imageUrls: string[]
  imageEnabled: boolean
  token: string
  tokenKey: string
  endpointType: string
  systemPrompt: string
  maxContextLength: number
}

export interface ParameterEnabled {
  temperature: boolean
  topP: boolean
  max_tokens: boolean
  frequencyPenalty: boolean
  presencePenalty: boolean
  seed: boolean
}

export interface ModelOption {
  label: string
  value: string
}

export interface GroupOption {
  label: string
  value: string
  ratio: number
  desc?: string
}

export interface TokenOption {
  id: number
  name: string
  key: string
}

export type EndpointType = 'default' | 'gemini' | 'claude'

export interface ChatSession {
  sessionId: string
  title: string
  messages: Message[]
  model: string
  temperature: number
  systemPrompt: string
  maxContextLength: number
  createdAt: number
  updatedAt: number
}

