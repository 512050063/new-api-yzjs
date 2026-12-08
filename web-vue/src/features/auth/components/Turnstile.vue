<template>
  <div class="turnstile-container" ref="containerRef" v-if="siteKey">
    <div :id="widgetId" class="turnstile-widget"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'

const props = withDefaults(defineProps<{
  siteKey: string
  theme?: 'light' | 'dark' | 'auto'
  language?: string
}>(), {
  theme: 'light',
  language: 'zh-CN',
})

const emit = defineEmits<{
  verify: [token: string]
  expire: []
  error: []
}>()

const containerRef = ref<HTMLElement | null>(null)
const widgetId = ref(`turnstile-${Date.now()}`)
const widgetRendered = ref(false)
let widgetIdValue: string | null = null

function loadTurnstileScript(): Promise<void> {
  return new Promise((resolve, reject) => {
    if (typeof window === 'undefined') {
      reject(new Error('Window is not defined'))
      return
    }

    if ((window as any).turnstile) {
      resolve()
      return
    }

    const script = document.createElement('script')
    script.src = 'https://challenges.cloudflare.com/turnstile/v0/api.js?render=explicit'
    script.async = true
    script.defer = true
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('Failed to load Turnstile script'))
    document.head.appendChild(script)
  })
}

function renderWidget() {
  if (!(window as any).turnstile || !containerRef.value || widgetRendered.value) {
    return
  }

  try {
    widgetIdValue = (window as any).turnstile.render(`#${widgetId.value}`, {
      sitekey: props.siteKey,
      theme: props.theme,
      language: props.language,
      callback: (token: string) => {
        emit('verify', token)
      },
      'expired-callback': () => {
        emit('expire')
      },
      'error-callback': () => {
        emit('error')
      },
    })
    widgetRendered.value = true
  } catch (error) {
    console.error('Failed to render Turnstile widget:', error)
  }
}

function resetWidget() {
  if (!(window as any).turnstile || !widgetIdValue) {
    return
  }

  try {
    (window as any).turnstile.reset(widgetIdValue)
  } catch (error) {
    console.error('Failed to reset Turnstile widget:', error)
  }
}

onMounted(async () => {
  try {
    await loadTurnstileScript()
    renderWidget()
  } catch (error) {
    console.error('Error loading Turnstile:', error)
  }
})

onBeforeUnmount(() => {
  if ((window as any).turnstile && widgetIdValue) {
    try {
      (window as any).turnstile.remove(widgetIdValue)
    } catch {
      // ignore
    }
  }
})

watch(() => props.siteKey, () => {
  if (widgetRendered.value) {
    resetWidget()
  } else {
    renderWidget()
  }
})

defineExpose({
  reset: resetWidget,
})
</script>

<style scoped>
.turnstile-container {
  display: flex;
  justify-content: center;
  width: 100%;
  margin-top: 8px;
}

.turnstile-widget {
  width: 100%;
  display: flex;
  justify-content: center;
}
</style>
