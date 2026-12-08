<template>
  <div class="relative grid h-svh max-w-none">
    <router-link
      to="/"
      class="absolute top-4 left-4 z-10 flex items-center gap-2 transition-opacity hover:opacity-80 sm:top-8 sm:left-8"
    >
      <div class="relative h-8 w-8">
        <img
          v-if="config?.logo"
          :src="config.logo"
          alt="Logo"
          class="h-8 w-8 rounded-full object-cover"
        />
      </div>
      <h1 v-if="config?.system_name" class="text-xl font-medium">
        {{ config.system_name }}
      </h1>
    </router-link>
    <div class="container flex items-center pt-16 sm:pt-0">
      <div class="mx-auto flex w-full flex-col justify-center space-y-2 px-4 py-8 sm:w-[480px] sm:p-8">
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useSystemConfigStore } from '@/stores/system-config'

const { config } = useSystemConfigStore()
</script>
