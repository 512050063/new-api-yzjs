
<template>
  <div class="h-full flex flex-col bg-gray-50 dark:bg-gray-900 border-r border-gray-200 dark:border-gray-700">
    <div class="p-4 border-b border-gray-200 dark:border-gray-700">
      <div class="flex items-center gap-2">
        <div class="w-8 h-8 rounded-full bg-gradient-to-r from-purple-500 to-pink-500 flex items-center justify-center">
          <el-icon class="text-white"><Setting /></el-icon>
        </div>
        <h2 class="text-lg font-semibold">模型配置</h2>
      </div>
    </div>

    <div class="flex-1 overflow-y-auto p-4 space-y-6">
      <!-- 模型选择 -->
      <div class="space-y-2">
        <div class="flex items-center gap-2">
          <el-icon><MagicStick /></el-icon>
          <span class="text-sm font-medium">模型</span>
        </div>
        <el-select
          v-model="localModel"
          placeholder="选择模型"
          class="w-full"
          size="small"
          filterable
          @change="handleModelChange"
        >
          <el-option
            v-for="model in models"
            :key="model.value"
            :label="model.label"
            :value="model.value"
          />
        </el-select>
      </div>

      <!-- 分组选择 -->
      <div class="space-y-2">
        <div class="flex items-center gap-2">
          <el-icon><User /></el-icon>
          <span class="text-sm font-medium">分组</span>
        </div>
        <el-select
          v-model="localGroup"
          placeholder="选择分组"
          class="w-full"
          size="small"
          filterable
          @change="handleGroupChange"
        >
          <el-option
            v-for="group in groups"
            :key="group.value"
            :label="group.label"
            :value="group.value"
          >
            <div class="flex items-center justify-between">
              <span>{{ group.label }}</span>
              <span v-if="group.desc" class="text-xs text-gray-400">{{ group.desc }}</span>
            </div>
          </el-option>
        </el-select>
      </div>

      <!-- 图片链接 -->
      <ImageUrlInput
        :image-urls="localUrls"
        :image-enabled="localImageEnabled"
        @update:imageUrls="handleImageUrlsChange"
        @update:imageEnabled="handleImageEnabledChange"
      />

      <!-- 参数控制 -->
      <ParameterControl
        :config="localConfig"
        :parameter-enabled="localEnabled"
        @update:config="handleConfigChange"
        @update:parameter-enabled="handleParameterEnabledChange"
      />

      <!-- 流式输出 -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-icon><VideoPlay /></el-icon>
            <span class="text-sm font-medium">流式输出</span>
          </div>
          <el-switch
            v-model="localStream"
            size="small"
            @change="handleStreamChange"
          />
        </div>
      </div>

      <!-- 系统提示词 -->
      <div class="space-y-2">
        <div class="flex items-center gap-2">
          <el-icon><Document /></el-icon>
          <span class="text-sm font-medium">系统提示词</span>
        </div>
        <el-input
          v-model="localSystemPrompt"
          type="textarea"
          :rows="4"
          placeholder="输入系统提示词..."
          size="small"
          @change="handleSystemPromptChange"
        />
      </div>

      <!-- 上下文长度 -->
      <div class="space-y-2">
        <div class="flex items-center gap-2">
          <el-icon><Histogram /></el-icon>
          <span class="text-sm font-medium">上下文长度</span>
        </div>
        <el-input-number
          v-model="localMaxContextLength"
          :min="1"
          :max="100"
          :step="1"
          size="small"
          class="w-full"
          @change="handleMaxContextLengthChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Setting, MagicStick, User, VideoPlay, Document, Histogram } from '@element-plus/icons-vue'
import ImageUrlInput from './ImageUrlInput.vue'
import ParameterControl from './ParameterControl.vue'
import type { PlaygroundConfig, ParameterEnabled, ModelOption, GroupOption } from '../types'

interface Props {
  config: PlaygroundConfig
  parameterEnabled: ParameterEnabled
  models: ModelOption[]
  groups: GroupOption[]
}

const props = defineProps<Props>()

const emit = defineEmits<{
  'update:config': [config: PlaygroundConfig]
  'update:parameterEnabled': [enabled: ParameterEnabled]
}>()

const localConfig = ref<PlaygroundConfig>({ ...props.config })
const localEnabled = ref<ParameterEnabled>({ ...props.parameterEnabled })
const localModel = ref(props.config.model)
const localGroup = ref(props.config.group)
const localStream = ref(props.config.stream)
const localUrls = ref([...props.config.imageUrls])
const localImageEnabled = ref(props.config.imageEnabled)
const localSystemPrompt = ref(props.config.systemPrompt)
const localMaxContextLength = ref(props.config.maxContextLength)

// 防止 props → local → emit → props 的无限循环
let isSyncingFromProps = false

watch(
  () => props.config,
  (newVal) => {
    // 仅当 props 值与本地值真正不同时才同步（打破循环）
    if (
      newVal.model !== localModel.value ||
      newVal.group !== localGroup.value ||
      newVal.stream !== localStream.value ||
      newVal.systemPrompt !== localSystemPrompt.value ||
      newVal.maxContextLength !== localMaxContextLength.value ||
      newVal.imageEnabled !== localImageEnabled.value
    ) {
      isSyncingFromProps = true
      localConfig.value = { ...newVal }
      localModel.value = newVal.model
      localGroup.value = newVal.group
      localStream.value = newVal.stream
      localUrls.value = [...newVal.imageUrls]
      localImageEnabled.value = newVal.imageEnabled
      localSystemPrompt.value = newVal.systemPrompt
      localMaxContextLength.value = newVal.maxContextLength
      isSyncingFromProps = false
    }
  },
  { deep: true }
)

watch(
  () => props.parameterEnabled,
  (newVal) => {
    localEnabled.value = { ...newVal }
  },
  { deep: true }
)

function handleModelChange(val: string) {
  localConfig.value.model = val
  localModel.value = val
  emitUpdate()
}

function handleGroupChange(val: string) {
  localConfig.value.group = val
  localGroup.value = val
  emitUpdate()
}

function handleStreamChange(val: boolean) {
  localConfig.value.stream = val
  localStream.value = val
  emitUpdate()
}

function handleImageUrlsChange(val: string[]) {
  localConfig.value.imageUrls = val
  localUrls.value = [...val]
  emitUpdate()
}

function handleImageEnabledChange(val: boolean) {
  localConfig.value.imageEnabled = val
  localImageEnabled.value = val
  emitUpdate()
}

function handleSystemPromptChange(val: string) {
  localConfig.value.systemPrompt = val
  localSystemPrompt.value = val
  emitUpdate()
}

function handleMaxContextLengthChange(val: number) {
  localConfig.value.maxContextLength = val
  localMaxContextLength.value = val
  emitUpdate()
}

function handleConfigChange(val: PlaygroundConfig) {
  localConfig.value = { ...val }
  emitUpdate()
}

function handleParameterEnabledChange(val: ParameterEnabled) {
  localEnabled.value = { ...val }
  emit('update:parameterEnabled', { ...val })
}

function emitUpdate() {
  if (isSyncingFromProps) return
  emit('update:config', { ...localConfig.value })
}
</script>

