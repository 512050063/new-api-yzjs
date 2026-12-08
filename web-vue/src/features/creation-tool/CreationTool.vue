<template>
  <main class="creation-tool-host">
    <div ref="reactHost" class="creation-tool-react-root" />
  </main>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { createElement } from 'react'
import { createRoot, type Root } from 'react-dom/client'
import CreationToolRoot from './react/CreationToolRoot'
import './react/creation-tool.css'

const reactHost = ref<HTMLElement | null>(null)
let root: Root | null = null

onMounted(() => {
  if (!reactHost.value) return
  root = createRoot(reactHost.value)
  root.render(createElement(CreationToolRoot))
})

onBeforeUnmount(() => {
  root?.unmount()
  root = null
})
</script>
