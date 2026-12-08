<template>
  <div ref="containerRef" class="markdown-content" v-html="renderedContent"></div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { renderMarkdown, initCodeCopy } from '../lib/markdown'

interface Props {
  content: string
}

const props = defineProps<Props>()

const containerRef = ref<HTMLElement | null>(null)
let cleanupCopy: (() => void) | null = null

const renderedContent = computed(() => renderMarkdown(props.content))

onMounted(() => {
  if (containerRef.value) {
    cleanupCopy = initCodeCopy(containerRef.value)
  }
})

onUnmounted(() => {
  if (cleanupCopy) {
    cleanupCopy()
  }
})

watch(renderedContent, () => {
  // 内容更新后重新初始化复制功能
  if (cleanupCopy) {
    cleanupCopy()
  }
  if (containerRef.value) {
    cleanupCopy = initCodeCopy(containerRef.value)
  }
})
</script>

<style scoped>
.markdown-content {
  line-height: 1.6;
  word-wrap: break-word;
  overflow-wrap: break-word;
}

.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3),
.markdown-content :deep(h4),
.markdown-content :deep(h5),
.markdown-content :deep(h6) {
  margin-top: 1.5em;
  margin-bottom: 0.5em;
  font-weight: 600;
}

.markdown-content :deep(h1) { font-size: 2em; }
.markdown-content :deep(h2) { font-size: 1.5em; }
.markdown-content :deep(h3) { font-size: 1.25em; }
.markdown-content :deep(h4) { font-size: 1em; }

.markdown-content :deep(p) {
  margin: 0.8em 0;
}

.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  margin: 0.8em 0;
  padding-left: 2em;
}

.markdown-content :deep(li) {
  margin: 0.3em 0;
}

.markdown-content :deep(blockquote) {
  margin: 1em 0;
  padding: 0.5em 1em;
  border-left: 4px solid #ddd;
  background-color: #f9f9f9;
  color: #666;
}

.dark .markdown-content :deep(blockquote) {
  border-left-color: #555;
  background-color: #2a2a2a;
  color: #aaa;
}

.markdown-content :deep(code) {
  padding: 0.2em 0.4em;
  margin: 0;
  font-size: 85%;
  background-color: rgba(175, 184, 193, 0.2);
  border-radius: 3px;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
}

.markdown-content :deep(.code-block-wrapper) {
  margin: 1em 0;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #e1e4e8;
}

.dark .markdown-content :deep(.code-block-wrapper) {
  border-color: #444;
}

.markdown-content :deep(.code-block-header) {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5em 1em;
  background-color: #f6f8fa;
  border-bottom: 1px solid #e1e4e8;
}

.dark .markdown-content :deep(.code-block-header) {
  background-color: #2d2d2d;
  border-bottom-color: #444;
}

.markdown-content :deep(.code-lang) {
  font-size: 0.85em;
  color: #6a737d;
  text-transform: lowercase;
}

.dark .markdown-content :deep(.code-lang) {
  color: #8b949e;
}

.markdown-content :deep(.copy-code-btn) {
  display: flex;
  align-items: center;
  gap: 0.3em;
  padding: 0.3em 0.6em;
  font-size: 0.85em;
  color: #6a737d;
  background: transparent;
  border: 1px solid #d0d7de;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.markdown-content :deep(.copy-code-btn:hover) {
  color: #24292f;
  background-color: #f3f4f6;
  border-color: #8b949e;
}

.dark .markdown-content :deep(.copy-code-btn) {
  color: #8b949e;
  border-color: #484f58;
}

.dark .markdown-content :deep(.copy-code-btn:hover) {
  color: #c9d1d9;
  background-color: #3d3d3d;
  border-color: #6e7681;
}

.markdown-content :deep(.copy-code-btn svg) {
  width: 14px;
  height: 14px;
}

.markdown-content :deep(.code-block) {
  margin: 0;
  padding: 1em;
  overflow-x: auto;
  background-color: #f6f8fa;
  font-size: 0.9em;
  line-height: 1.5;
}

.dark .markdown-content :deep(.code-block) {
  background-color: #1e1e1e;
}

.markdown-content :deep(.code-block code) {
  padding: 0;
  background-color: transparent;
  font-size: 1em;
}

.markdown-content :deep(.table-wrapper) {
  overflow-x: auto;
  margin: 1em 0;
}

.markdown-content :deep(.markdown-table) {
  border-collapse: collapse;
  width: 100%;
}

.markdown-content :deep(.markdown-table th),
.markdown-content :deep(.markdown-table td) {
  padding: 0.6em 1em;
  border: 1px solid #d0d7de;
}

.dark .markdown-content :deep(.markdown-table th),
.dark .markdown-content :deep(.markdown-table td) {
  border-color: #484f58;
}

.markdown-content :deep(.markdown-table th) {
  background-color: #f6f8fa;
  font-weight: 600;
}

.dark .markdown-content :deep(.markdown-table th) {
  background-color: #2d2d2d;
}

.markdown-content :deep(a) {
  color: #0366d6;
  text-decoration: none;
}

.markdown-content :deep(a:hover) {
  text-decoration: underline;
}

.dark .markdown-content :deep(a) {
  color: #58a6ff;
}

.markdown-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 4px;
}

.markdown-content :deep(hr) {
  margin: 2em 0;
  border: none;
  border-top: 1px solid #d0d7de;
}

.dark .markdown-content :deep(hr) {
  border-top-color: #484f58;
}
</style>
