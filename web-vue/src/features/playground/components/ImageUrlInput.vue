
<template>
  <div class="space-y-3">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-2">
        <el-icon><Picture /></el-icon>
        <span class="font-medium text-sm">图片链接</span>
      </div>
      <el-switch v-model="localEnabled" @change="handleEnabledChange" size="small" />
    </div>

    <div v-if="localEnabled" class="space-y-2">
      <div v-for="(url, index) in localUrls" :key="index" class="flex gap-2">
        <el-input
          v-model="localUrls[index]"
          placeholder="输入图片URL"
          size="small"
          class="flex-1"
        />
        <el-button
          size="small"
          type="danger"
          circle
          @click="removeUrl(index)"
        >
          <el-icon><Delete /></el-icon>
        </el-button>
      </div>

      <el-button
        size="small"
        type="primary"
        plain
        class="w-full"
        @click="addUrl"
      >
        <el-icon><Plus /></el-icon>
        添加图片链接
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { Picture, Delete, Plus } from '@element-plus/icons-vue'

interface Props {
  imageUrls: string[]
  imageEnabled: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
  'update:imageUrls': [urls: string[]]
  'update:imageEnabled': [enabled: boolean]
}>()

const localEnabled = ref(props.imageEnabled)
const localUrls = ref([...props.imageUrls])

// 防止 props → local → emit → props 的无限循环
let isSyncingFromProps = false

watch(
  () => props.imageEnabled,
  (newVal) => {
    if (newVal !== localEnabled.value) {
      localEnabled.value = newVal
    }
  }
)

watch(
  () => props.imageUrls,
  (newVal) => {
    // 比较数组内容判断是否需要同步
    const needsSync = 
      newVal.length !== localUrls.value.length ||
      newVal.some((url, index) => url !== localUrls.value[index])
    
    if (needsSync) {
      isSyncingFromProps = true
      localUrls.value = [...newVal]
      isSyncingFromProps = false
    }
  },
  { deep: true }
)

function handleEnabledChange(val: boolean) {
  emit('update:imageEnabled', val)
}

function addUrl() {
  localUrls.value.push('')
  emit('update:imageUrls', [...localUrls.value])
}

function removeUrl(index: number) {
  localUrls.value.splice(index, 1)
  emit('update:imageUrls', [...localUrls.value])
}

watch(localUrls, (newVal) => {
  if (isSyncingFromProps) return
  emit('update:imageUrls', [...newVal])
}, { deep: true })
</script>

