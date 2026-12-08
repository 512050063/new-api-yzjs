
<template>
  <el-dialog
    v-model="dialogVisible"
    title="获取模型"
    width="800px"
    :close-on-click-modal="false"
    destroy-on-close
    @closed="handleClose"
  >
    <div v-if="!channel" class="text-center py-8 text-gray-500">
      未选择渠道
    </div>
    <div v-else-if="isFetching" class="flex items-center justify-center py-8">
      <el-icon class="animate-spin mr-2" :size="32">
        <Loading />
      </el-icon>
      <span>正在获取模型...</span>
    </div>
    <div v-else-if="fetchedModels.length === 0 && removedModels.length === 0" class="text-center py-8">
      <p class="text-gray-500 mb-4">尚未获取到模型。</p>
      <el-button type="primary" @click="handleFetchModels" :loading="isFetching">
        获取模型
      </el-button>
    </div>
    <template v-else>
      <div class="space-y-4">
        <div class="relative">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索模型..."
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <el-tabs v-model="activeTab" class="model-tabs">
          <el-tab-pane
            v-if="newModels.length > 0"
            :label="`新模型 (${newModels.length})`"
            name="new"
          >
            <div class="max-h-96 overflow-y-auto space-y-2">
              <el-collapse v-model="expandedCategories" accordion>
                <el-collapse-item
                  v-for="[category, models] in sortedNewModels"
                  :key="category"
                  :name="category"
                >
                  <template #title>
                    <div class="flex items-center justify-between w-full">
                      <span>{{ category }} ({{ models.length }})</span>
                      <el-checkbox
                        :model-value="isCategorySelected(category, models)"
                        @change="(checked) => toggleCategory(category, models, checked)"
                        @click.stop
                      >
                        {{ getSelectedCountInCategory(models) }} / {{ models.length }} 已选择
                      </el-checkbox>
                    </div>
                  </template>
                  <div class="grid grid-cols-2 gap-2">
                    <div
                      v-for="model in models"
                      :key="model"
                      class="flex items-center space-x-2"
                    >
                      <el-checkbox
                        v-model="selectedModelSet[model]"
                        @change="toggleModel(model)"
                      >
                        {{ model }}
                      </el-checkbox>
                    </div>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </el-tab-pane>

          <el-tab-pane
            v-if="existingFilteredModels.length > 0"
            :label="`现有模型 (${existingFilteredModels.length})`"
            name="existing"
          >
            <div class="max-h-96 overflow-y-auto space-y-2">
              <el-collapse v-model="expandedCategories" accordion>
                <el-collapse-item
                  v-for="[category, models] in sortedExistingModels"
                  :key="category"
                  :name="category"
                >
                  <template #title>
                    <div class="flex items-center justify-between w-full">
                      <span>{{ category }} ({{ models.length }})</span>
                      <el-checkbox
                        :model-value="isCategorySelected(category, models)"
                        @change="(checked) => toggleCategory(category, models, checked)"
                        @click.stop
                      >
                        {{ getSelectedCountInCategory(models) }} / {{ models.length }} 已选择
                      </el-checkbox>
                    </div>
                  </template>
                  <div class="grid grid-cols-2 gap-2">
                    <div
                      v-for="model in models"
                      :key="model"
                      class="flex items-center space-x-2"
                    >
                      <el-checkbox
                        v-model="selectedModelSet[model]"
                        @change="toggleModel(model)"
                      >
                        {{ model }}
                      </el-checkbox>
                    </div>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </el-tab-pane>

          <el-tab-pane
            v-if="removedModels.length > 0"
            :label="`已移除模型 (${removedModels.length})`"
            name="removed"
          >
            <div class="max-h-96 overflow-y-auto space-y-2">
              <p class="text-xs text-gray-500 mb-2">
                这些模型仍在您的选择中，但上游列表未返回它们。在保存前可以进行调整。
              </p>
              <div class="grid grid-cols-2 gap-2">
                <div
                  v-for="model in removedModels"
                  :key="model"
                  class="flex items-center space-x-2"
                >
                  <el-checkbox
                    v-model="selectedModelSet[model]"
                    @change="toggleModel(model)"
                  >
                    {{ model }}
                  </el-checkbox>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>

        <div class="bg-gray-50 rounded-lg border p-3 text-sm">
          已选择 {{ selectedModels.length }} 个模型
        </div>
      </div>
    </template>

    <template #footer>
      <el-button @click="handleClose" :disabled="isSaving">
        取消
      </el-button>
      <el-button type="primary" @click="handleSave" :loading="isSaving">
        保存模型
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Loading, Search } from '@element-plus/icons-vue'
import { fetchUpstreamModels, updateChannel } from '../api'

interface Props {
  modelValue: boolean
  channel?: any // 当前渠道信息
  onModelsSelected?: (models: string[]) => void // 选择模型后的回调，用于表单填充模式
  redirectModels?: string[] // 重定向模型列表
  redirectSourceModels?: string[] // 重定向源模型列表
}

const props = withDefaults(defineProps<Props>(), {
  redirectModels: () => [],
  redirectSourceModels: () => []
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const isFetching = ref(false)
const isSaving = ref(false)
const fetchedModels = ref<string[]>([])
const selectedModels = ref<string[]>([])
const searchKeyword = ref('')
const activeTab = ref('new')
const expandedCategories = ref<string[]>([])

// 辅助函数
const parseModelsString = (models: string): string[] => {
  if (!models) return []
  return models
    .split(',')
    .map((m) => m.trim())
    .filter((m) => m.length > 0)
}

const normalizeModelName = (model: string): string => {
  return model.toLowerCase().trim()
}

const normalizeModelNameList = (models: readonly string[]): string[] => {
  return Array.from(new Set(models.map((m) => normalizeModelName(m)).filter(Boolean)))
}

const formatModelsArray = (models: string[]): string => {
  return Array.from(new Set(models)).join(',')
}

// 计算属性
const channel = computed(() => props.channel)

const existingModels = computed(() => {
  if (!props.channel?.models) return []
  return parseModelsString(props.channel.models)
})

const selectedModelSet = computed<Record<string, boolean>>({
  get: () => {
    const set: Record<string, boolean> = {}
    selectedModels.value.forEach(m => { set[m] = true })
    return set
  },
  set: (val) => {
    selectedModels.value = Object.keys(val).filter(k => val[k])
  }
})

const fetchedModelSet = computed(() => {
  return new Set(normalizeModelNameList(fetchedModels.value))
})

const redirectSourceKeysSet = computed(() => {
  return new Set(normalizeModelNameList(props.redirectSourceModels))
})

// 分类模型
const categorizeModels = (models: string[]) => {
  const categories: Record<string, string[]> = {}
  models.forEach((model) => {
    let category = '其他'
    const lowerModel = model.toLowerCase()
    if (lowerModel.includes('gpt') || lowerModel.includes('o1') || lowerModel.includes('o3')) {
      category = 'OpenAI'
    } else if (lowerModel.includes('claude')) {
      category = 'Anthropic'
    } else if (lowerModel.includes('gemini')) {
      category = 'Gemini'
    } else if (lowerModel.includes('qwen')) {
      category = 'Qwen'
    } else if (lowerModel.includes('deepseek')) {
      category = 'DeepSeek'
    } else if (lowerModel.includes('glm')) {
      category = 'Zhipu'
    } else if (lowerModel.includes('llama')) {
      category = 'Meta'
    } else if (lowerModel.includes('mistral')) {
      category = 'Mistral'
    }
    if (!categories[category]) {
      categories[category] = []
    }
    categories[category].push(model)
  })
  return categories
}

const filteredModels = computed(() => {
  if (!searchKeyword.value) return fetchedModels.value
  return fetchedModels.value.filter((model) =>
    model.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const isExistingModel = (model: string) => {
  return normalizeModelNameList(existingModels.value).includes(normalizeModelName(model))
}

const newModels = computed(() => {
  return filteredModels.value.filter((m) => !isExistingModel(m))
})

const existingFilteredModels = computed(() => {
  return filteredModels.value.filter((m) => isExistingModel(m))
})

const removedModels = computed(() => {
  const kw = searchKeyword.value.toLowerCase().trim()
  return normalizeModelNameList(selectedModels.value).filter((model) => {
    if (fetchedModelSet.value.has(model)) return false
    if (redirectSourceKeysSet.value.has(model)) return false
    if (!kw) return true
    return model.toLowerCase().includes(kw)
  })
})

const newModelsByCategory = computed(() => categorizeModels(newModels.value))
const existingModelsByCategory = computed(() => categorizeModels(existingFilteredModels.value))

const sortedNewModels = computed(() => {
  return sortCategoryEntries(newModelsByCategory.value)
})

const sortedExistingModels = computed(() => {
  return sortCategoryEntries(existingModelsByCategory.value)
})

const sortCategoryEntries = (categories: Record<string, string[]>): [string, string[]][] => {
  return Object.entries(categories).sort(([a], [b]) => {
    if (a === '其他') return 1
    if (b === '其他') return -1
    return a.localeCompare(b, undefined, { sensitivity: 'base' })
  })
}

// 方法
const handleFetchModels = async () => {
  if (!props.channel?.id) return
  isFetching.value = true

  try {
    const response = await fetchUpstreamModels(props.channel.id)
    console.log(response)
    if (response.code==200) {
      const models = Array.isArray(response.data) ? response.data : []
      fetchedModels.value = models
      selectedModels.value = [...existingModels.value]
      ElMessage.success(`已获取 ${models.length} 个模型`)
    } else {
      ElMessage.error(response.message || '获取模型失败')
      fetchedModels.value = []
    }
  } catch (error) {
    ElMessage.error('获取模型失败')
    fetchedModels.value = []
  } finally {
    isFetching.value = false
  }
}

const handleSave = async () => {
  if (!props.channel?.id) return
  // 如果提供了回调函数，使用回调模式（表单填充模式）
  if (props.onModelsSelected) {
    props.onModelsSelected(selectedModels.value)
    ElMessage.success('模型已填充到表单')
    handleClose()
    return
  }
  isSaving.value = true
  try {
    const modelsString = formatModelsArray(selectedModels.value)
    const response = await updateChannel(props.channel.id, { models: modelsString })
    if (response.success) {
      ElMessage.success('模型更新成功')
      handleClose()
    } else {
      ElMessage.error(response.message || '更新模型失败')
    }
  } catch (error) {
    ElMessage.error('更新模型失败')
  } finally {
    isSaving.value = false
  }
}

const handleClose = () => {
  dialogVisible.value = false
  nextTick(() => {
    fetchedModels.value = []
    selectedModels.value = []
    searchKeyword.value = ''
    activeTab.value = 'new'
    expandedCategories.value = []
  })
}

const toggleModel = (model: string) => {
  const index = selectedModels.value.indexOf(model)
  if (index > -1) {
    selectedModels.value.splice(index, 1)
  } else {
    selectedModels.value.push(model)
  }
}

const toggleCategory = (category: string, models: string[], checked: boolean | string | number) => {
  if (checked) {
    models.forEach((model) => {
      if (!selectedModels.value.includes(model)) {
        selectedModels.value.push(model)
      }
    })
  } else {
    selectedModels.value = selectedModels.value.filter((model) => !models.includes(model))
  }
}

const isCategorySelected = (category: string, models: string[]) => {
  return models.every((m) => selectedModels.value.includes(m))
}

const getSelectedCountInCategory = (models: string[]) => {
  return models.filter((m) => selectedModels.value.includes(m)).length
}

// 监听对话框打开
watch(dialogVisible, (val) => {
  if (val && props.channel) {
    handleFetchModels()
  }
})

// 初始化标签页
watch([newModels, existingFilteredModels, removedModels], () => {
  nextTick(() => {
    if (newModels.value.length > 0) {
      activeTab.value = 'new'
    } else if (removedModels.value.length > 0) {
      activeTab.value = 'removed'
    } else if (existingFilteredModels.value.length > 0) {
      activeTab.value = 'existing'
    }
  })
}, { immediate: true })
</script>

<style scoped>
.model-tabs :deep(.el-tabs__content) {
  padding: 16px 0;
}
</style>

