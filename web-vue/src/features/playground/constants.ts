
import type { PlaygroundConfig, ParameterEnabled } from './types'

export const MESSAGE_ROLES = {
  USER: 'user',
  ASSISTANT: 'assistant',
  SYSTEM: 'system',
} as const

export const MESSAGE_STATUS = {
  LOADING: 'loading',
  STREAMING: 'streaming',
  COMPLETE: 'complete',
  ERROR: 'error',
} as const

export const API_ENDPOINTS = {
  CHAT_COMPLETIONS: '/v1/chat/completions',
  USER_MODELS: '/api/user/models',
  USER_GROUPS: '/api/user/self/groups',
  USER_TOKENS: '/api/token/list',
  IMAGE_GENERATIONS: '/v1/images/generations',
  VIDEO_TASKS: '/v3/contents/generations/tasks',
} as const

export const ENDPOINT_TYPES = {
  DEFAULT: 'default',
  GEMINI: 'gemini',
  CLAUDE: 'claude',
} as const

export const COMMAND_PATTERNS = {
  IMAGE: /^\/img\s+(.+)/i,
  VIDEO: /^\/video\s+(.+)/i,
} as const

export const DEFAULT_GROUP = 'auto' as const

export const DEFAULT_CONFIG: PlaygroundConfig = {
  model: "deepseek-v4-flash",
  group: DEFAULT_GROUP,
  temperature: 0.7,
  topP: 1,
  max_tokens: 4096,
  frequencyPenalty: 0,
  presencePenalty: 0,
  seed: null,
  stream: true,
  imageUrls: [],
  imageEnabled: false,
  token: '',
  tokenKey: '',
  endpointType: ENDPOINT_TYPES.DEFAULT,
  systemPrompt: '',
  maxContextLength: 20,
};

export const DEFAULT_PARAMETER_ENABLED: ParameterEnabled = {
  temperature: true,
  topP: true,
  max_tokens: false,
  frequencyPenalty: true,
  presencePenalty: true,
  seed: false,
}

export const STORAGE_KEYS = {
  CONFIG: 'playground_config',
  MESSAGES: 'playground_messages',
  PARAMETER_ENABLED: 'playground_parameter_enabled',
} as const

export const ERROR_MESSAGES = {
  API_REQUEST_ERROR: 'Request error occurred',
  NETWORK_ERROR: 'Network connection failed or server not responding',
  PARSE_ERROR: 'Error parsing response data',
  STREAM_START_ERROR: 'Error establishing connection',
  CONNECTION_CLOSED: 'Connection closed',
  INTERRUPTED: 'Generation was interrupted',
} as const

export const MESSAGE_ACTION_BUTTON_STYLES = {
  BASE: 'size-7 text-muted-foreground hover:text-foreground',
  DELETE: 'size-7 text-muted-foreground hover:text-destructive',
  ICON: 'size-4',
} as const

export const MESSAGE_ACTION_LABELS = {
  COPY: 'Copy',
  COPIED: 'Copied!',
  REGENERATE: 'Regenerate',
  EDIT: 'Edit',
  DELETE: 'Delete',
  NO_CONTENT: 'No content to copy',
  WAIT_GENERATION: 'Please wait for the current generation to complete',
} as const

