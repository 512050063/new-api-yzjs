<template>
  <div v-if="hasProviders" class="space-y-3">
    <div class="relative">
      <div class="absolute inset-0 flex items-center">
        <span class="w-full border-t" />
      </div>
      <div class="relative flex justify-center text-xs uppercase">
        <span class="bg-background text-muted-foreground px-2">
          {{ '或者使用其他方式登录' }}
        </span>
      </div>
    </div>

    <div class="flex flex-col gap-2">
      <!-- WeChat -->
      <button
        v-if="status?.wechat_login"
        type="button"
        class="h-11 w-full justify-center gap-2 inline-flex items-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 border border-input bg-background hover:bg-accent hover:text-accent-foreground rounded-lg"
        :disabled="disabled || isWeChatLoading"
        @click="$emit('wechat-login')"
      >
        <svg
          xmlns="http://www.w3.org/2000/svg"
          width="16"
          height="16"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
          stroke-linejoin="round"
          class="h-4 w-4"
        >
          <path d="M4.885 15.744a8.454 8.454 0 0 1-1.033-3.745c0-1.43.368-2.78 1.018-3.95a8.322 8.322 0 0 1 2.768-2.861 8.64 8.64 0 0 1 6.714-.87c1.553.446 2.946 1.274 4.012 2.374a8.34 8.34 0 0 1 2.687 6.432 8.454 8.454 0 0 1-.693 3.594 8.64 8.64 0 0 1-.718 1.218c-.31.466-.69.885-1.127 1.246-.437.362-.92.665-1.432.903-.512.238-1.054.413-1.614.521a8.244 8.244 0 0 1-1.223.178 8.454 8.454 0 0 1-1.047-.083l-.24-.034a7.267 7.267 0 0 0-.473-.094c-.335-.058-.664-.14-.983-.24-.32-.1-.627-.22-.919-.355-.293-.136-.568-.292-.823-.466-.256-.174-.492-.368-.705-.579l-.052-.052-.014-.013a.39.39 0 0 0-.052-.059l-.123-.136a1.692 1.692 0 0 0-.22-.298l-.033-.042a1.791 1.791 0 0 0-.258-.247l-.047-.034a1.903 1.903 0 0 0-.292-.162l-.056-.027a2.017 2.017 0 0 0-.323-.124l-.064-.02a2.135 2.135 0 0 0-.348-.077l-.072-.011a2.243 2.243 0 0 0-.367-.03l-.074-.002h-.002a2.266 2.266 0 0 0-.372.031l-.073.012a2.247 2.247 0 0 0-.348.078l-.064.02a2.216 2.216 0 0 0-.322.125l-.056.027a2.007 2.007 0 0 0-.292.161l-.047.034a1.894 1.894 0 0 0-.258.248l-.033.042a1.783 1.783 0 0 0-.22.298l-.123.136a.388.388 0 0 0-.052.059l-.014.013-.052.052c-.213.21-.45.405-.705.578-.255.174-.53.33-.822.466-.293.135-.6.255-.92.356-.32.1-.65.182-.985.24l-.472.094-.24.034z" />
          <path d="M8.5 12a1 1 0 1 0 0-2 1 1 0 0 0 0 2z" />
          <path d="M15.5 12a1 1 0 1 0 0-2 1 1 0 0 0 0 2z" />
        </svg>
        {{ '微信登录' }}
      </button>

      <!-- GitHub -->
      <button
        v-if="status?.github_oauth"
        type="button"
        class="h-11 w-full justify-center gap-2 inline-flex items-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 border border-input bg-background hover:bg-accent hover:text-accent-foreground rounded-lg"
        :disabled="disabled"
        @click="handleGitHubLogin"
      >
        <svg
          xmlns="http://www.w3.org/2000/svg"
          width="16"
          height="16"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
          stroke-linejoin="round"
          class="h-4 w-4"
        >
          <path d="M15 22v-4a4.8 4.8 0 0 0-1-3.5c3 0 6-2 6-5.5.08-1.25-.27-2.48-1-3.5.28-1.15.28-2.35 0-3.5 0 0-1 0-3 1.5-2.64-.5-5.36-.5-8 0C6 2 5 2 5 2c-.3 1.15-.3 2.35 0 3.5A5.403 5.403 0 0 0 4 9c0 3.5 3 5.5 6 5.5-.39.49-.68 1.05-.85 1.65-.17.6-.22 1.23-.15 1.85v4" />
          <path d="M9 18c-4.51 2-5-2-7-2" />
        </svg>
        {{ 'GitHub 登录' }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
interface Props {
  status?: any
  disabled?: boolean
  isWeChatLoading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false,
  isWeChatLoading: false,
})

const emit = defineEmits<{
  (e: 'wechat-login'): void
}>()
const hasProviders = computed(() => {
  return props.status?.wechat_login || props.status?.github_oauth
})

function handleGitHubLogin() {
  // 跳转到 GitHub OAuth 页面
  window.location.href = '/api/auth/github'
}
</script>
