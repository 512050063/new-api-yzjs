<template>
  <div class="legal-consent" v-if="hasLegalContent">
    <el-checkbox v-model="checked" @change="handleChange">
      <span class="consent-text">
        {{ '我已阅读并同意' }}
        <a v-if="hasUserAgreement" href="/user-agreement" target="_blank" rel="noopener noreferrer" class="link">
          {{ '用户协议' }}
        </a>
        <span v-if="hasUserAgreement && hasPrivacyPolicy"> {{ '和' }} </span>
        <a v-if="hasPrivacyPolicy" href="/privacy-policy" target="_blank" rel="noopener noreferrer" class="link">
          {{ '隐私政策' }}
        </a>
        {{ '。' }}
      </span>
    </el-checkbox>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { SystemStatus } from '../types'

const props = defineProps<{
  status: SystemStatus | null
  modelValue: boolean
}>()

const emit = defineEmits(['update:modelValue'])
const checked = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value),
})

// Always show the legal consent checkbox, independent of backend configuration
const hasUserAgreement = computed(() => true)
const hasPrivacyPolicy = computed(() => true)
const hasLegalContent = computed(() => true)

function handleChange(value: boolean | string | number) {
  emit('update:modelValue', !!value)
}
</script>

<style scoped>
.legal-consent {
  padding: 12px;
  background: var(--el-bg-color-page);
  border: 1px solid var(--el-border-color);
  border-radius: 6px;
}

.consent-text {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.6;
}

.link {
  color: var(--el-color-primary);
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}
</style>
