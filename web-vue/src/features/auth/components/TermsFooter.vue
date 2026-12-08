<template>
  <p v-if="shouldShow" :class="['text-muted-foreground text-center text-xs', className]">
    {{ text }}
    <template v-if="firstLink">
      <a
        :href="firstLink.href"
        class="hover:text-primary underline underline-offset-4"
        target="_blank"
      >
        {{ firstLink.label }}
      </a>
    </template>
    <template v-if="secondLink">
      {{ ' and ' }}
      <a
        :href="secondLink.href"
        class="hover:text-primary underline underline-offset-4"
        target="_blank"
      >
        {{ secondLink.label }}
      </a>
    </template>
    .
  </p>
</template>

<script setup lang="ts">
import { computed } from 'vue'

type TermsFooterVariant = 'sign-in' | 'sign-up'

interface Props {
  variant?: TermsFooterVariant
  className?: string
  status?: any
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'sign-in',
  className: '',
})

const text = computed(() => {
  return props.variant === 'sign-in'
    ? 'By clicking sign in, you agree to our '
    : 'By creating an account, you agree to our '
})

const hasUserAgreement = computed(() => {
  return !!props.status?.user_agreement_enabled
})

const hasPrivacyPolicy = computed(() => {
  return !!props.status?.privacy_policy_enabled
})

const shouldShow = computed(() => {
  return hasUserAgreement.value || hasPrivacyPolicy.value
})

const firstLink = computed(() => {
  if (hasUserAgreement.value) {
    return { label: 'User Agreement', href: '/user-agreement' }
  }
  if (hasPrivacyPolicy.value) {
    return { label: 'Privacy Policy', href: '/privacy-policy' }
  }
  return null
})

const secondLink = computed(() => {
  if (hasUserAgreement.value && hasPrivacyPolicy.value) {
    return { label: 'Privacy Policy', href: '/privacy-policy' }
  }
  return null
})
</script>
