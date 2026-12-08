
<template>
  <div
    :class="[
      'flex items-center gap-1 transition-opacity',
      alwaysVisible ? 'opacity-100' : 'opacity-0 group-hover:opacity-100 max-md:opacity-100',
      $attrs.class
    ]"
  >
    <el-tooltip v-if="hasContent" :content="isCopied ? '已复制' : '复制'">
      <el-button
        :text="true"
        :type="isCopied ? 'success' : ''"
        @click="handleCopy"
      >
        <el-icon><component :is="isCopied ? Check : DocumentCopy" /></el-icon>
      </el-button>
    </el-tooltip>

    <el-tooltip
      v-if="isAssistant && !isLoading && $attrs.onRegenerate"
      content="重新生成"
    >
      <el-button
        :text="true"
        :disabled="isGenerating"
        @click="handleRegenerate"
      >
        <el-icon><Refresh /></el-icon>
      </el-button>
    </el-tooltip>

    <el-tooltip v-if="hasContent && $attrs.onEdit" content="编辑">
      <el-button
        :text="true"
        :disabled="isGenerating"
        @click="handleEdit"
      >
        <el-icon><Edit /></el-icon>
      </el-button>
    </el-tooltip>

    <el-tooltip v-if="$attrs.onDelete" content="删除">
      <el-button
        :text="true"
        type="danger"
        :disabled="isGenerating"
        @click="handleDelete"
      >
        <el-icon><Delete /></el-icon>
      </el-button>
    </el-tooltip>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  DocumentCopy,
  Check,
  Refresh,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import { MESSAGE_ACTION_LABELS, MESSAGE_STATUS } from '../constants'
import { useMessageActionGuard } from '../hooks'
import type { Message } from '../types'

interface Props {
  message: Message
  isGenerating?: boolean
  alwaysVisible?: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<{
  copy: [message: Message]
  regenerate: [message: Message]
  edit: [message: Message]
  delete: [message: Message]
}>()

const copiedText = ref('')
const isCopied = computed(() => copiedText.value === content)
const { guardAction } = useMessageActionGuard(props.isGenerating || false)

const isAssistant = computed(() => props.message.from === 'assistant')
const hasContent = computed(() => props.message.versions.some(v => v.content))
const isLoading = computed(() =>
  props.message.status === MESSAGE_STATUS.LOADING ||
  props.message.status === MESSAGE_STATUS.STREAMING
)
const content = computed(() => props.message.versions[0]?.content || '')

function handleCopy() {
  if (!content.value) {
    ElMessage.warning(MESSAGE_ACTION_LABELS.NO_CONTENT)
    return
  }
  navigator.clipboard.writeText(content.value)
    .then(() => {
      copiedText.value = content.value
      setTimeout(() => {
        copiedText.value = ''
      }, 2000)
    })
  emit('copy', props.message)
}

const handleRegenerate = guardAction(() => {
  emit('regenerate', props.message)
})

const handleEdit = guardAction(() => {
  emit('edit', props.message)
})

const handleDelete = guardAction(() => {
  emit('delete', props.message)
})
</script>

