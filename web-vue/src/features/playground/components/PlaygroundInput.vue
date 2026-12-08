<template>
  <div class="grid shrink-0 gap-4 px-1 md:pb-4">
    <div class="bg-white dark:bg-gray-800 rounded-2xl shadow-sm border border-gray-200 dark:border-gray-700">
      <el-input
        v-model="inputValue"
        type="textarea"
        :rows="3"
        placeholder="输入消息... (支持 /img 生成图片, /video 生成视频)"
        :disabled="disabled"
        @keydown.enter.ctrl="handleSubmit"
        @keydown.enter.meta="handleSubmit"
        class="mb-2 px-5 md:text-base"
      />
      
      <!-- 文件预览区域 -->
      <div v-if="uploadedFiles.length > 0" class="px-5 pb-2">
        <div class="flex flex-wrap gap-2">
          <div v-for="(file, index) in uploadedFiles" :key="index" class="relative group">
            <!-- 图片文件显示缩略图 -->
            <img v-if="file.isImage" :src="file.content" class="w-16 h-16 object-cover rounded border border-gray-300 dark:border-gray-600" />
            <!-- 文档文件显示文件图标和信息 -->
            <div v-else class="w-16 h-16 flex flex-col items-center justify-center rounded border border-gray-300 dark:border-gray-600 bg-gray-50 dark:bg-gray-700 p-1">
              <el-icon class="text-2xl text-gray-500"><Document /></el-icon>
              <span class="text-xs text-gray-500 truncate w-full text-center">{{ file.name }}</span>
              <span class="text-xs text-gray-400">{{ formatFileSize(file.size) }}</span>
            </div>
            <button
              type="button"
              class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full w-5 h-5 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity"
              @click="removeFile(index)"
            >
              <el-icon><Close /></el-icon>
            </button>
          </div>
        </div>
      </div>

      <div class="flex items-center justify-between p-2.5">
        <div class="flex items-center gap-2">
          <!-- 令牌选择器 -->
          <el-select
            v-model="selectedToken"
            :disabled="disabled || tokens.length === 0"
            placeholder="选择令牌"
            size="small"
            style="width: 150px"
          >
            <el-option
              v-for="token in tokens"
              :key="token.id"
              :label="token.name"
              :value="token.id"
            />
          </el-select>

          <!-- 模型选择器 -->
          <el-select
            v-model="selectedModel"
            :disabled="isModelSelectDisabled"
            :loading="isModelLoading"
            placeholder="选择模型"
            size="small"
            style="width: 200px"
          >
            <el-option
              v-for="model in models"
              :key="model.value"
              :label="model.label"
              :value="model.value"
            />
          </el-select>

          <!-- 端点类型选择器 -->
          <el-select
            v-model="selectedEndpoint"
            :disabled="disabled"
            placeholder="端点类型"
            size="small"
            style="width: 120px"
          >
            <el-option label="默认" value="default" />
            <el-option label="Gemini" value="gemini" />
            <el-option label="Claude" value="claude" />
          </el-select>

          <!-- 图片上传按钮 -->
          <el-button
            size="small"
            @click="triggerImageUpload"
            :disabled="disabled"
          >
            <el-icon><Picture /></el-icon>
          </el-button>
          <input
            ref="fileInput"
            type="file"
            accept="image/jpeg,image/png,image/webp"
            multiple
            style="display: none"
            @change="handleImageSelect"
          />
        </div>

        <div class="flex items-center gap-1.5 md:gap-2">
          <el-button
            v-if="isGenerating"
            type="default"
            class="rounded-full font-medium"
            @click="handleStop"
          >
            <el-icon><Close /></el-icon>
            <span class="hidden sm:inline">停止</span>
          </el-button>
          <el-button
            v-else
            type="primary"
            class="rounded-full font-medium"
            :disabled="disabled || !hasInput"
            @click="handleSubmit"
          >
            <el-icon><Promotion /></el-icon>
            <span class="hidden sm:inline">发送</span>
          </el-button>
        </div>
      </div>
    </div>

    <div class="flex flex-wrap gap-2">
      <el-tag
        v-for="suggestion in suggestions"
        :key="suggestion.text"
        class="cursor-pointer hover:bg-gray-100 dark:hover:bg-gray-700 text-xs font-normal sm:text-sm"
        @click="useSuggestion(suggestion.text)"
      >
        <el-icon v-if="suggestion.icon"><component :is="suggestion.icon" /></el-icon>
        {{ suggestion.text }}
      </el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  TrendCharts,
  Box,
  Document,
  EditPen,
  Close,
  Promotion,
  Picture
} from '@element-plus/icons-vue'
import type { ModelOption, TokenOption } from '../types'
import type { UploadedFile } from '../hooks/use-file-upload'
import { useFileUpload } from '../hooks/use-file-upload'

interface Props {
  disabled?: boolean
  isGenerating?: boolean
  isModelLoading?: boolean
  models: ModelOption[]
  modelValue: string
  tokens: TokenOption[]
  tokenValue: number | null
  endpointValue: string
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false,
  isGenerating: false,
  isModelLoading: false,
  tokenValue: null,
  endpointValue: 'default'
})

const emit = defineEmits<{
  submit: [text: string, files?: UploadedFile[]]
  stop: []
  'update:modelValue': [value: string]
  'update:tokenValue': [value: number | null]
  'update:endpointValue': [value: string]
}>()

const inputValue = ref('')
const selectedModel = ref(props.modelValue)
const selectedToken = ref(props.tokenValue)
const selectedEndpoint = ref(props.endpointValue)
const fileInput = ref<HTMLInputElement | null>(null)

const { uploadedFiles, handleFileSelect, removeFile, formatFileSize } = useFileUpload()

const suggestions = [
  { icon: TrendCharts, text: '分析数据', color: '#76d0eb' },
  { icon: Box, text: '随机生成', color: '#76d0eb' },
  { icon: Document, text: '总结文本', color: '#ea8444' },
  { icon: EditPen, text: '写代码', color: '#6c71ff' },
  { icon: Document, text: '获取建议', color: '#76d0eb' }
]

const hasInput = computed(() => inputValue.value.trim() !== '')
const isModelSelectDisabled = computed(() =>
  props.disabled || props.isModelLoading || props.models.length === 0
)

// props 变化时同步到本地 ref（仅当值真正不同时才更新）
watch(() => props.modelValue, (newVal) => {
  if (newVal !== selectedModel.value) {
    selectedModel.value = newVal
  }
})

watch(() => props.tokenValue, (newVal) => {
  if (newVal !== selectedToken.value) {
    selectedToken.value = newVal
  }
})

watch(() => props.endpointValue, (newVal) => {
  if (newVal !== selectedEndpoint.value) {
    selectedEndpoint.value = newVal
  }
})

// 本地 ref 变化时 emit 给父组件（仅当与 props 不同时才 emit，避免循环）
watch(selectedModel, (newVal) => {
  if (newVal !== props.modelValue) {
    emit('update:modelValue', newVal)
  }
})

watch(selectedToken, (newVal) => {
  if (newVal !== props.tokenValue) {
    emit('update:tokenValue', newVal)
  }
})

watch(selectedEndpoint, (newVal) => {
  if (newVal !== props.endpointValue) {
    emit('update:endpointValue', newVal)
  }
})

function handleSubmit() {
  if (!hasInput.value || props.disabled) return
  
  const text = inputValue.value
  const files = uploadedFiles.value.length > 0 ? [...uploadedFiles.value] : undefined
  
  emit('submit', text, files)
  inputValue.value = ''
  
  // 清空文件
  uploadedFiles.value = []
}

function handleStop() {
  emit('stop')
}

function useSuggestion(text: string) {
  emit('submit', text)
}

function triggerImageUpload() {
  fileInput.value?.click()
}

async function handleImageSelect(event: Event) {
  await handleFileSelect(event)
}
</script>

