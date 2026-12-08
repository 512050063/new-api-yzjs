
<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2">
      <el-icon><Setting /></el-icon>
      <span class="font-medium text-sm">参数设置</span>
    </div>

    <div class="space-y-4">
      <!-- Temperature -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-switch v-model="localEnabled.temperature" size="small" />
            <span class="text-sm font-medium">Temperature</span>
          </div>
          <span class="text-sm text-gray-500">{{ localConfig.temperature.toFixed(2) }}</span>
        </div>
        <el-slider
          v-model="localConfig.temperature"
          :min="0"
          :max="2"
          :step="0.01"
          :disabled="!localEnabled.temperature"
          size="small"
        />
      </div>

      <!-- Top P -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-switch v-model="localEnabled.topP" size="small" />
            <span class="text-sm font-medium">Top P</span>
          </div>
          <span class="text-sm text-gray-500">{{ localConfig.topP.toFixed(2) }}</span>
        </div>
        <el-slider
          v-model="localConfig.topP"
          :min="0"
          :max="1"
          :step="0.01"
          :disabled="!localEnabled.topP"
          size="small"
        />
      </div>

      <!-- Max Tokens -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-switch v-model="localEnabled.max_tokens" size="small" />
            <span class="text-sm font-medium">Max Tokens</span>
          </div>
          <span class="text-sm text-gray-500">{{ localConfig.max_tokens }}</span>
        </div>
        <el-input-number
          v-model="localConfig.max_tokens"
          :min="1"
          :max="32768"
          :step="128"
          :disabled="!localEnabled.max_tokens"
          size="small"
          class="w-full"
        />
      </div>

      <!-- Frequency Penalty -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-switch v-model="localEnabled.frequencyPenalty" size="small" />
            <span class="text-sm font-medium">Frequency Penalty</span>
          </div>
          <span class="text-sm text-gray-500">{{ localConfig.frequencyPenalty.toFixed(2) }}</span>
        </div>
        <el-slider
          v-model="localConfig.frequencyPenalty"
          :min="-2"
          :max="2"
          :step="0.01"
          :disabled="!localEnabled.frequencyPenalty"
          size="small"
        />
      </div>

      <!-- Presence Penalty -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-switch v-model="localEnabled.presencePenalty" size="small" />
            <span class="text-sm font-medium">Presence Penalty</span>
          </div>
          <span class="text-sm text-gray-500">{{ localConfig.presencePenalty.toFixed(2) }}</span>
        </div>
        <el-slider
          v-model="localConfig.presencePenalty"
          :min="-2"
          :max="2"
          :step="0.01"
          :disabled="!localEnabled.presencePenalty"
          size="small"
        />
      </div>

      <!-- Seed -->
      <div class="space-y-2">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-2">
            <el-switch v-model="localEnabled.seed" size="small" />
            <span class="text-sm font-medium">Seed</span>
          </div>
        </div>
        <el-input-number
          v-model="localConfig.seed"
          :min="0"
          :step="1"
          :disabled="!localEnabled.seed"
          size="small"
          class="w-full"
          :controls-position="right"
          placeholder="随机"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Setting } from '@element-plus/icons-vue'
import type { PlaygroundConfig, ParameterEnabled } from '../types'

interface Props {
  config: PlaygroundConfig
  parameterEnabled: ParameterEnabled
}

const props = defineProps<Props>()

const emit = defineEmits<{
  'update:config': [config: PlaygroundConfig]
  'update:parameterEnabled': [enabled: ParameterEnabled]
}>()

const localConfig = ref<PlaygroundConfig>({ ...props.config })
const localEnabled = ref<ParameterEnabled>({ ...props.parameterEnabled })

// 防止 props → local → emit → props 的无限循环
let isSyncingFromProps = false

watch(
  () => props.config,
  (newVal) => {
    // 比较关键字段判断是否需要同步
    const needsSync = 
      newVal.temperature !== localConfig.value.temperature ||
      newVal.topP !== localConfig.value.topP ||
      newVal.max_tokens !== localConfig.value.max_tokens ||
      newVal.frequencyPenalty !== localConfig.value.frequencyPenalty ||
      newVal.presencePenalty !== localConfig.value.presencePenalty ||
      newVal.seed !== localConfig.value.seed
    
    if (needsSync) {
      isSyncingFromProps = true
      localConfig.value = { ...newVal }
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

watch(localConfig, (newVal) => {
  if (isSyncingFromProps) return
  emit('update:config', { ...newVal })
}, { deep: true })

watch(localEnabled, (newVal) => {
  emit('update:parameterEnabled', { ...newVal })
}, { deep: true })
</script>

