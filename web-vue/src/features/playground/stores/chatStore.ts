import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { ChatSession, Message } from '../types'
import { DEFAULT_CONFIG } from '../constants'

const STORAGE_KEY = 'playground_sessions'

function generateSessionId(): string {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

function loadSessionsFromStorage(): ChatSession[] {
  try {
    const stored = localStorage.getItem(STORAGE_KEY)
    if (stored) {
      return JSON.parse(stored)
    }
  } catch (e) {
    console.error('Failed to load sessions from storage:', e)
  }
  return []
}

function saveSessionsToStorage(sessions: ChatSession[]): void {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(sessions))
  } catch (e) {
    console.error('Failed to save sessions to storage:', e)
  }
}

export const useChatStore = defineStore('chat', () => {
  const sessions = ref<ChatSession[]>(loadSessionsFromStorage())
  const currentSessionId = ref<string | null>(
    sessions.value.length > 0 ? sessions.value[0].sessionId : null
  )
  const isGenerating = ref(false)

  const currentSession = computed(() => {
    return sessions.value.find(s => s.sessionId === currentSessionId.value) || null
  })

  const currentMessages = computed(() => {
    return currentSession.value?.messages || []
  })

  function createSession(): ChatSession {
    const newSession: ChatSession = {
      sessionId: generateSessionId(),
      title: '新对话',
      messages: [],
      model: DEFAULT_CONFIG.model,
      temperature: DEFAULT_CONFIG.temperature,
      systemPrompt: DEFAULT_CONFIG.systemPrompt,
      maxContextLength: DEFAULT_CONFIG.maxContextLength,
      createdAt: Date.now(),
      updatedAt: Date.now(),
    }
    sessions.value.unshift(newSession)
    currentSessionId.value = newSession.sessionId
    saveSessionsToStorage(sessions.value)
    return newSession
  }

  function deleteSession(sessionId: string): void {
    const index = sessions.value.findIndex(s => s.sessionId === sessionId)
    if (index === -1) return

    sessions.value.splice(index, 1)
    saveSessionsToStorage(sessions.value)

    if (currentSessionId.value === sessionId) {
      currentSessionId.value = sessions.value.length > 0 ? sessions.value[0].sessionId : null
    }
  }

  function renameSession(sessionId: string, newTitle: string): void {
    const session = sessions.value.find(s => s.sessionId === sessionId)
    if (session) {
      session.title = newTitle
      session.updatedAt = Date.now()
      saveSessionsToStorage(sessions.value)
    }
  }

  function switchSession(sessionId: string): void {
    currentSessionId.value = sessionId
  }

  function updateSessionMessages(sessionId: string, messages: Message[]): void {
    const session = sessions.value.find(s => s.sessionId === sessionId)
    if (session) {
      session.messages = messages
      session.updatedAt = Date.now()

      // Auto-generate title from first user message
      if (session.title === '新对话' && messages.length > 0) {
        const firstUserMessage = messages.find(m => m.from === 'user')
        if (firstUserMessage) {
          const content = firstUserMessage.versions[0]?.content || ''
          session.title = content.slice(0, 20) + (content.length > 20 ? '...' : '')
        }
      }

      saveSessionsToStorage(sessions.value)
    }
  }

  function updateSessionConfig(sessionId: string, config: Partial<Pick<ChatSession, 'model' | 'temperature' | 'systemPrompt' | 'maxContextLength'>>): void {
    const session = sessions.value.find(s => s.sessionId === sessionId)
    if (session) {
      Object.assign(session, config)
      session.updatedAt = Date.now()
      saveSessionsToStorage(sessions.value)
    }
  }

  function setIsGenerating(value: boolean): void {
    isGenerating.value = value
  }

  // Initialize with a default session if none exists
  if (sessions.value.length === 0) {
    createSession()
  }

  return {
    sessions,
    currentSessionId,
    currentSession,
    currentMessages,
    isGenerating,
    createSession,
    deleteSession,
    renameSession,
    switchSession,
    updateSessionMessages,
    updateSessionConfig,
    setIsGenerating,
  }
})
