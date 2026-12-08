
import { ref } from 'vue'
import { API_ENDPOINTS, ERROR_MESSAGES, ENDPOINT_TYPES } from '../constants'
import type { ChatCompletionRequest, ChatCompletionChunk } from '../types'

function getUserId() {
  try {
    if (typeof window !== 'undefined') {
      return window.localStorage.getItem('uid')
    }
  } catch {
    // empty
  }
  return null
}

function getCommonHeaders(tokenKey: string) {
  if (!tokenKey) {
    throw new Error('必须提供令牌才能发送请求')
  }

  const headers: Record<string, string> = {}
  const uid = getUserId()
  if (uid) {
    headers['New-Api-User'] = uid
  }
  // 必须使用令牌，不使用登录凭证
  headers['Authorization'] = `Bearer ${tokenKey}`
  return headers
}

class SSE {
  url: string
  options: any
  xhr: XMLHttpRequest | null = null
  private settled = false

  constructor(url: string, options: any = {}) {
    this.url = url
    this.options = options
  }

  private settle(type: 'complete' | 'error', ...args: any[]) {
    if (this.settled) return
    this.settled = true
    if (type === 'complete') {
      this.options.onComplete?.()
    } else {
      this.options.onError?.(...args)
    }
  }

  stream() {
    const xhr = new XMLHttpRequest()
    this.xhr = xhr

    const headers = this.options.headers || {}
    xhr.open(this.options.method || 'POST', this.url, true)

    Object.keys(headers).forEach((key) => {
      xhr.setRequestHeader(key, headers[key])
    })
    xhr.setRequestHeader('Content-Type', 'application/json')

    let bufferLen = 0

    xhr.onprogress = () => {
      const responseText = xhr.responseText
      // 只处理新增部分，避免每次从头解析
      const newData = responseText.substring(bufferLen)
      bufferLen = responseText.length
      this._processData(newData)
    }

    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        // 处理 onload 时可能还有残留数据未通过 onprogress 触发
        const remaining = xhr.responseText.substring(bufferLen)
        if (remaining.trim()) {
          this._processData(remaining)
        }
        this.settle('complete')
      } else {
        let errorMessage = `HTTP ${xhr.status}: ${xhr.statusText}`
        let errorCode: string | undefined
        try {
          const parsed = JSON.parse(xhr.responseText)
          if (parsed.error) {
            errorMessage = parsed.error.message || errorMessage
            errorCode = parsed.error.code
          }
        } catch {
          // ignore parse error
        }
        this.settle('error', errorMessage, errorCode)
      }
    }

    xhr.onerror = () => {
      this.settle('error', ERROR_MESSAGES.NETWORK_ERROR)
    }

    xhr.ontimeout = () => {
      this.settle('error', '请求超时')
    }

    xhr.send(this.options.payload)
  }

  _processData(data: string) {
    const lines = data.split('\n')

    for (let i = 0; i < lines.length; i++) {
      const line = lines[i].trim()

      if (line === '') continue

      if (line.startsWith('data:')) {
        const dataStr = line.substring(5).trim()

        if (dataStr === '[DONE]') {
          this.settle('complete')
          return
        }

        try {
          JSON.parse(dataStr)
          this.options.onMessage?.({ data: dataStr })
        } catch {
          // 忽略解析失败的行
        }
      }
    }
  }

  close() {
    if (this.xhr) {
      this.xhr.abort()
      this.xhr = null
    }
  }
}

export function useStreamRequest() {
  const sseSource = ref<SSE | null>(null)
  const isStreaming = ref(false)

  function sendStreamRequest(
    payload: ChatCompletionRequest,
    onUpdate: (type: 'reasoning' | 'content', chunk: string) => void,
    onComplete: () => void,
    onError: (error: string, errorCode?: string) => void,
    tokenKey: string,
    endpointType: string = ENDPOINT_TYPES.DEFAULT
  ) {
    isStreaming.value = true
    let isCompleted = false

    // 根据端点类型构建不同的 URL
    let url = API_ENDPOINTS.CHAT_COMPLETIONS
    if (endpointType === ENDPOINT_TYPES.GEMINI) {
      url = `/v1beta/models/${payload.model}:streamGenerateContent`
    } else if (endpointType === ENDPOINT_TYPES.CLAUDE) {
      url = '/v1/messages'
    }

    const handleComplete = () => {
      if (isCompleted) return
      isCompleted = true
      isStreaming.value = false
      sseSource.value = null
      onComplete()
    }

    const handleError = (errorMessage: string, errorCode?: string) => {
      if (isCompleted) return
      isCompleted = true
      isStreaming.value = false
      sseSource.value = null
      onError(errorMessage, errorCode)
    }

    try {
      const headers = getCommonHeaders(tokenKey)
      
      const source = new SSE(url, {
        headers,
        method: 'POST',
        payload: JSON.stringify(payload),
        onMessage: (event: any) => {
          if (event.data === '[DONE]') {
            return
          }

          try {
            const chunk: ChatCompletionChunk = JSON.parse(event.data)
            const delta = chunk.choices?.[0]?.delta

            if (delta) {
              if (delta.reasoning_content) {
                onUpdate('reasoning', delta.reasoning_content)
              }
              if (delta.content) {
                onUpdate('content', delta.content)
              }
            }
          } catch (error) {
            console.error('Failed to parse SSE message:', error)
          }
        },
        onComplete: handleComplete,
        onError: handleError,
      })

      sseSource.value = source
      source.stream()
    } catch (error) {
      console.error('Failed to start SSE stream:', error)
      isStreaming.value = false
      sseSource.value = null
      handleError(
        error instanceof Error ? error.message : ERROR_MESSAGES.STREAM_START_ERROR
      )
    }
  }

  function stopStream() {
    if (sseSource.value) {
      sseSource.value.close()
      sseSource.value = null
      isStreaming.value = false
    }
  }

  return {
    sendStreamRequest,
    stopStream,
    isStreaming,
  }
}

