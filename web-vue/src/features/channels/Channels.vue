<template>
  <div class="channels-container">
    <div class="content-header">
      <h1 class="page-title">{{ '渠道管理' }}</h1>
      <div class="header-actions">
        <el-dropdown v-if="selectedIds.length > 0" trigger="click">
          <el-button type="primary">
            {{ '批量操作' }}
            <el-icon><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="handleBatchEnable">
                <el-icon><CircleCheck /></el-icon>
                {{ '批量启用' }}
              </el-dropdown-item>
              <el-dropdown-item @click="handleBatchDisable">
                <el-icon><CircleClose /></el-icon>
                {{ '批量禁用' }}
              </el-dropdown-item>
              <el-dropdown-item @click="handleBatchDelete">
                <el-icon><Delete /></el-icon>
                {{ '批量删除' }}
              </el-dropdown-item>
              <el-dropdown-item @click="batchTagDialogVisible = true">
                <el-icon><PriceTag /></el-icon>
                {{ '批量设置标签' }}
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '添加渠道' }}
        </el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item :label="'搜索'">
          <el-input
            v-model="filters.keyword"
            :placeholder="'搜索渠道名称、ID 等'"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item :label="'状态'">
          <el-select v-model="filters.status" :placeholder="'全部'" clearable>
            <el-option :label="'启用'" value="enabled" />
            <el-option :label="'禁用'" value="disabled" />
          </el-select>
        </el-form-item>
        <el-form-item :label="'分组'">
          <el-select v-model="filters.group" :placeholder="'全部'" clearable filterable>
            <el-option
              v-for="group in groups"
              :key="group"
              :label="group"
              :value="group"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="'标签'">
          <el-select v-model="filters.tag" :placeholder="'全部'" clearable filterable>
            <el-option
              v-for="tag in tags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">{{ '搜索' }}</el-button>
          <el-button @click="handleReset">{{ '重置' }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-section">
      <el-table
        :data="channels"
        v-loading="loading"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        border
        stripe
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" sortable />
        <el-table-column prop="name" :label="'名称'" min-width="150" />
        <el-table-column prop="type" :label="'类型'" width="100">
          <template #default="{ row }">
            <el-tag>{{ getChannelTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="models" :label="'模型'" min-width="260" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="models-text">{{ row.models || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="group" :label="'分组'" width="100" />
        <el-table-column prop="balance" :label="'余额'" width="100">
          <template #default="{ row }">
            <span>${{ row.balance?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="responseTime" :label="'响应时间'" width="100">
          <template #default="{ row }">
            {{ row.responseTime }}ms
          </template>
        </el-table-column>
        <el-table-column :label="'操作'" width="220" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button type="primary" size="small" @click="handleEdit(row)">
                {{ '编辑' }}
              </el-button>
              <el-button type="success" size="small" @click="handleTest(row)">
                {{ '测试' }}
              </el-button>
              <el-dropdown trigger="click" @command="(command) => handleRowMore(command as string, row)">
                <el-button size="small" class="more-action-button">
                  {{ '更多' }}
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="multiKey">{{ '多密钥' }}</el-dropdown-item>
                    <el-dropdown-item command="balance">{{ '余额' }}</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>{{ '删除' }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑渠道' : '添加渠道'"
      width="800px"
      destroy-on-close
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="140px">
        <el-form-item :label="'名称'" prop="name">
          <el-input v-model="formData.name" :placeholder="'请输入渠道名称'" />
        </el-form-item>
        <el-form-item :label="'类型'" prop="type">
          <el-select v-model="formData.type" :placeholder="'请选择渠道类型'" style="width: 100%" @change="handleTypeChange">
            <el-option
              v-for="type in channelTypes"
              :key="type.code"
              :label="type.label"
              :value="type.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="API Key" prop="key">
          <el-input
            v-model="formData.key"
            type="textarea"
            :placeholder="'请输入 API Key，多个密钥用换行分隔'"
            :rows="3"
            show-password
          />
        </el-form-item>
        <el-form-item label="Base URL" prop="baseUrl">
          <el-input v-model="formData.baseUrl" :placeholder="getBaseUrlPlaceholder()" />
        </el-form-item>
        <el-form-item :label="'上游模型'" prop="models">
          <el-select
            v-model="selectedModels"
            multiple
            filterable
            allow-create
            default-first-option
            :placeholder="'请先获取并选择上游模型'"
            style="width: 100%"
            collapse-tags
            collapse-tags-tooltip
            clearable
            @change="handleUpstreamModelsChange"
          >
            <el-option
              v-for="model in availableUpstreamModels"
              :key="model"
              :label="modelDisplayText(model)"
              :value="model"
            />
          </el-select>
          <div class="model-action-row">
            <el-button type="primary" size="small" :loading="fetchingModels" @click="handleFetchModels">{{ '获取模型列表' }}</el-button>
            <el-tooltip :disabled="canFillFetchedModels" :content="'请先获取当前渠道的模型列表'" placement="top">
              <span class="model-action-row__tooltip-trigger">
                <el-button type="success" size="small" :disabled="!canFillFetchedModels" @click="handleFillFetchedModels">
                  {{ '填入已获取模型' }}
                </el-button>
              </span>
            </el-tooltip>
          </div>
          <div class="model-source-hint">{{ '候选项仅来自本次获取结果和该渠道已有映射。修改 URL、类型或 API Key 后请重新获取。' }}</div>
        </el-form-item>
        <el-form-item :label="'模型映射'" prop="modelMapping">
          <ModelMappingEditor
            :model-value="modelMappings"
            :upstream-models="fetchedUpstreamModels"
            @update:model-value="handleModelMappingsChange"
          />
        </el-form-item>
        <el-form-item :label="'分组'" prop="group">
          <el-select v-model="formData.group" :placeholder="'请选择分组'" style="width: 100%" allow-create filterable>
            <el-option
              v-for="group in groups"
              :key="group"
              :label="group"
              :value="group"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="'标签'" prop="tag">
          <el-select v-model="formData.tag" :placeholder="'请选择或输入标签'" style="width: 100%" allow-create filterable clearable>
            <el-option
              v-for="tag in tags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="'状态'" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">{{ '启用' }}</el-radio>
            <el-radio :label="0">{{ '禁用' }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="'备注'" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :placeholder="'请输入备注'"
            :rows="2"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">{{ '取消' }}</el-button>
          <el-button type="primary" @click="handleSubmit">{{ '确定' }}</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="testDialogVisible"
      :title="'测试渠道'"
      width="500px"
      destroy-on-close
    >
      <div v-if="testLoading" class="test-loading">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p>{{ '正在测试...' }}</p>
      </div>
      <div v-else>
        <el-alert
          v-if="testResult"
          :title="testResult.success ? '测试成功' : '测试失败'"
          :type="testResult.success ? 'success' : 'error'"
          :description="testResult.message || (testResult.success ? '渠道连接正常' : '渠道连接失败')"
          show-icon
        />
        <div v-if="testResult?.data" class="test-detail">
          <p><strong>{{ '响应时间' }}:</strong> {{ testResult.data.response_time }}ms</p>
          <p v-if="testResult.data.error"><strong>{{ '错误信息' }}:</strong> {{ testResult.data.error }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="testDialogVisible = false">{{ '关闭' }}</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="multiKeyDialogVisible"
      :title="`多密钥管理 - ${currentChannel?.name ?? ''}`"
      width="800px"
      destroy-on-close
    >
      <div class="multi-key-header">
        <span>共 {{ multiKeyData?.keys?.length ?? 0 }} 个密钥，启用 {{ multiKeyData?.keys?.filter(k => k.status === 1).length ?? 0 }} 个，禁用 {{ multiKeyData?.keys?.filter(k => k.status !== 1).length ?? 0 }} 个</span>
        <div class="multi-key-actions">
          <el-button size="small" @click="handleEnableAllKeys">{{ '全部启用' }}</el-button>
          <el-button size="small" @click="handleDisableAllKeys">{{ '全部禁用' }}</el-button>
          <el-button size="small" type="danger" @click="handleDeleteDisabledKeys">{{ '删除已禁用' }}</el-button>
        </div>
      </div>
      <el-table
        :data="multiKeyData?.keys || []"
        v-loading="multiKeyLoading"
        style="width: 100%; margin-top: 16px"
        border
        stripe
      >
        <el-table-column :label="'序号'" width="80">
          <template #default="{ $index }">
            {{ $index + 1 }}
          </template>
        </el-table-column>
        <el-table-column prop="key_preview" :label="'密钥预览'" min-width="200">
          <template #default="{ row }">
            <el-tag type="info">{{ row.key_preview }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="getKeyStatusType(row.status)">
              {{ getKeyStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'禁用时间'" width="180">
          <template #default="{ row }">
            {{ row.disabled_time ? formatDate(row.disabled_time) : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="'禁用原因'" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.reason || '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="'操作'" width="180" fixed="right">
          <template #default="{ row, $index }">
            <el-button
              v-if="row.status !== 1"
              type="success"
              size="small"
              @click="handleEnableKey($index)"
            >
              {{ '启用' }}
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              size="small"
              @click="handleDisableKey($index)"
            >
              {{ '禁用' }}
            </el-button>
            <el-button type="danger" size="small" @click="handleDeleteKey($index)">
              {{ '删除' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="multiKeyDialogVisible = false">{{ '关闭' }}</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="batchTagDialogVisible"
      :title="'批量设置标签'"
      width="400px"
      destroy-on-close
    >
      <el-form :model="batchTagForm" label-width="100px">
        <el-form-item :label="'标签'">
          <el-select v-model="batchTagForm.tag" :placeholder="'请选择或输入标签'" style="width: 100%" allow-create filterable clearable>
            <el-option
              v-for="tag in tags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
          <div style="color: #909399; font-size: 12px; margin-top: 8px;">
            {{ '清空标签可移除所有选中渠道的标签' }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="batchTagDialogVisible = false">{{ '取消' }}</el-button>
          <el-button type="primary" @click="handleBatchSetTag">{{ '确定' }}</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, ArrowDown, CircleCheck, CircleClose, Delete, PriceTag, Loading } from '@element-plus/icons-vue'
import {
  getChannels,
  createChannel,
  updateChannel,
  deleteChannel,
  testChannel,
  updateChannelBalance,
  searchChannels,
  batchDeleteChannels,
  batchSetChannelTag,
  getMultiKeyStatus,
  enableMultiKey,
  disableMultiKey,
  deleteMultiKey,
  enableAllMultiKeys,
  disableAllMultiKeys,
  deleteDisabledMultiKeys,
  fetchModels,
  getGroups,
  isApiSuccess,
  type GetChannelsParams,
  type SearchChannelsParams,
  type ChannelFormData,
  type AddChannelRequest
} from './api'
import type { ChannelTestResponse, MultiKeyStatusResponse, ChannelVo } from './types'
import ModelMappingEditor from './components/ModelMappingEditor.vue'
import {
  buildChannelModels,
  buildStoredModelMapping,
  createModelMappingRows,
  uniqueModelNames,
  type ChannelModelMappingRow
} from './model-mapping'
import { useEnum, getEnumLabel, initEnums } from '@/services/useEnum'
const loading = ref(false)
const channels = ref<ChannelVo[]>([])
const selectedIds = ref<number[]>([])
const dialogVisible = ref(false)
const testDialogVisible = ref(false)
const testLoading = ref(false)
const testResult = ref<ChannelTestResponse | null>(null)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const groups = ref<string[]>(['default'])
const tags = ref<string[]>([])
const currentChannelId = ref<number | null>(null)
const currentChannel = ref<ChannelVo | null>(null)
const multiKeyDialogVisible = ref(false)
const multiKeyLoading = ref(false)
const multiKeyData = ref<MultiKeyStatusResponse['data'] | null>(null)
const batchTagDialogVisible = ref(false)
const fetchedUpstreamModels = ref<string[]>([])
const fetchingModels = ref(false)
const selectedModels = ref<string[]>([])
const modelMappings = ref<ChannelModelMappingRow[]>([])
const fetchedUpstreamConfig = ref<string | null>(null)

const batchTagForm = reactive({
  tag: ''
})

const filters = reactive<SearchChannelsParams>({
  keyword: '',
  status: '',
  group: '',
  tag: '',
  page: 1,
  pageSize: 20
})

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0
})

const formData = reactive<ChannelFormData>({
  name: '',
  type: 1,
  baseUrl: '',
  key: '',
  models: '',
  group: 'default',
  status: 1,
  priority: 0,
  weight: 0,
  testModel: '',
  remark: '',
  tag: '',
  modelMapping: ''
})

const formRules = computed<FormRules>(() => ({
  name: [{ required: true, message: '请输入渠道名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择渠道类型', trigger: 'change' }],
  key: [{ required: true, message: '请输入 API Key', trigger: 'blur' }],
  group: [{ required: true, message: '请选择分组', trigger: 'change' }]
}))

const { items: channelTypes } = useEnum('ApiType')

const getChannelTypeName = (type: number) => {
  return getEnumLabel('ApiType', type)
}

const getStatusText = (status: number) => {
  if (status === 1) return '启用'
  if (status === 2) return '禁用'
  if (status === 3) return '自动禁用'
  return '未知'
}

const channelBaseUrlDefaults: Record<number, string> = {
  1: 'https://api.openai.com/v1',
  2: 'https://api.anthropic.com',
  3: 'https://your-resource.openai.azure.com',
  4: 'https://api.anthropic.com',
  5: 'https://generativelanguage.googleapis.com/v1beta',
  6: 'http://localhost:11434',
  8: 'https://openrouter.ai/api/v1',
  14: 'https://api.deepseek.com/v1',
  17: 'https://api.moonshot.cn/v1',
  18: 'https://api.mistral.ai/v1',
  28: 'https://hunyuan.tencentcloudapi.com',
  35: 'https://api.together.xyz/v1'
}

// 灵境等渠道的 code -> 中文展示名（获取模型时暂存，用于生成“中文名=code”映射）
const fetchedModelDisplayNames = ref<Record<string, string>>({})

const availableUpstreamModels = computed(() => uniqueModelNames([
  ...fetchedUpstreamModels.value,
  ...modelMappings.value.map((mapping) => mapping.upstreamModel)
]))

const modelDisplayText = (code: string): string => {
  const name = fetchedModelDisplayNames.value[code]
  return name ? `${name} (${code})` : code
}

const getUpstreamConfigSignature = () => JSON.stringify({
  type: formData.type,
  baseUrl: formData.baseUrl.trim(),
  key: formData.key
})

const canFillFetchedModels = computed(() => (
  fetchedUpstreamModels.value.length > 0 &&
  fetchedUpstreamConfig.value === getUpstreamConfigSignature()
))

watch(
  () => [formData.type, formData.baseUrl, formData.key],
  () => {
    if (fetchedUpstreamConfig.value && fetchedUpstreamConfig.value !== getUpstreamConfigSignature()) {
      fetchedUpstreamModels.value = []
      fetchedUpstreamConfig.value = null
    }
  }
)

const fetchChannels = async () => {
  loading.value = true
  try {
    const params: GetChannelsParams = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      status: filters.status || undefined,
      group: filters.group || undefined
    }
    const res = await getChannels(params)
    if (isApiSuccess(res) && res.data) {
      channels.value = res.data.records
      pagination.total = res.data.total
      
      const uniqueGroups = new Set<string>()
      const uniqueTags = new Set<string>()
      res.data.records.forEach(channel => {
        if (channel.group) uniqueGroups.add(channel.group)
        if (channel.tag) uniqueTags.add(channel.tag)
      })
      groups.value = Array.from(uniqueGroups)
      tags.value = Array.from(uniqueTags)
    }
  } catch (error) {
    ElMessage.error('获取渠道列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchGroups = async () => {
  try {
    const res = await getGroups()
    if (isApiSuccess(res) && res.data) {
      groups.value = res.data.length > 0 ? res.data : ['default']
    }
  } catch (error) {
    console.error('Failed to fetch groups', error)
  }
}

const handleSearch = async () => {
  if (!filters.keyword && !filters.status && !filters.group && !filters.tag) {
    pagination.page = 1
    await fetchChannels()
    return
  }

  loading.value = true
  try {
    const res = await searchChannels(filters)
    if (isApiSuccess(res) && res.data) {
      channels.value = res.data
      pagination.total = res.data.length
    }
  } catch (error) {
    ElMessage.error('搜索失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  filters.keyword = ''
  filters.status = ''
  filters.group = ''
  filters.tag = ''
  pagination.page = 1
  fetchChannels()
}

const handleSelectionChange = (selection: ChannelVo[]) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleAdd = () => {
  isEdit.value = false
  fetchedUpstreamModels.value = []
  selectedModels.value = []
  modelMappings.value = []
  fetchedUpstreamConfig.value = null
  Object.assign(formData, {
    name: '',
    type: 1,
    baseUrl: '',
    key: '',
    models: '',
    group: 'default',
    status: 1,
    remark: '',
    tag: '',
    modelMapping: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row: ChannelVo) => {
  isEdit.value = true
  currentChannelId.value = row.id
  Object.assign(formData, {
    name: row.name,
    type: row.type,
    baseUrl: row.baseUrl || '',
    key: row.key,
    models: row.models,
    group: row.group,
    status: row.status,
    remark: row.remark,
    tag: row.tag || '',
    modelMapping: row.modelMapping || ''
  })
  modelMappings.value = createModelMappingRows(row.models, row.modelMapping)
  selectedModels.value = uniqueModelNames(modelMappings.value.map((mapping) => mapping.upstreamModel))
  fetchedUpstreamModels.value = []
  fetchedUpstreamConfig.value = null
  dialogVisible.value = true
}

const handleTypeChange = (type: number) => {
  if (!formData.baseUrl && channelBaseUrlDefaults[type]) {
    formData.baseUrl = channelBaseUrlDefaults[type]
  }
}

// 拆分后端返回的 "model-xxx|中文展示名" 格式
function splitModelLabel(value: string): { code: string; displayName?: string } {
  const sep = value.indexOf('|')
  if (sep <= 0) return { code: value.trim() }
  const code = value.slice(0, sep).trim()
  const displayName = value.slice(sep + 1).trim()
  return { code, displayName: displayName || undefined }
}

const handleUpstreamModelsChange = (models: string[]) => {
  const selectedUpstreamModels = uniqueModelNames(models)
  const selectedSet = new Set(selectedUpstreamModels)

  const existingMappings = modelMappings.value.filter((mapping) => selectedSet.has(mapping.upstreamModel))
  const mappedUpstreamModels = new Set(existingMappings.map((mapping) => mapping.upstreamModel))
  const displayNames = fetchedModelDisplayNames.value

  modelMappings.value = [
    ...existingMappings,
    ...selectedUpstreamModels
      .filter((model) => !mappedUpstreamModels.has(model))
      .map((model) => ({
        upstreamModel: model,
        publicModel: displayNames[model] || model
      }))
  ]
  selectedModels.value = selectedUpstreamModels
}

const handleModelMappingsChange = (mappings: ChannelModelMappingRow[]) => {
  modelMappings.value = mappings
  selectedModels.value = uniqueModelNames(mappings.map((mapping) => mapping.upstreamModel))
}

const handleFetchModels = async () => {
  if (!formData.type || !formData.key) {
    ElMessage.warning('请先选择渠道类型并填写 API Key')
    return
  }

  fetchingModels.value = true
  try {
    const res = await fetchModels({
      baseUrl: formData.baseUrl || '',
      type: formData.type,
      key: formData.key
    })
    
    if (isApiSuccess(res) && res.data) {
      const displayNames: Record<string, string> = {}
      const models = uniqueModelNames(
        (Array.isArray(res.data) ? res.data : []).map((item) => {
          const parsed = splitModelLabel(String(item))
          if (parsed.displayName) displayNames[parsed.code] = parsed.displayName
          return parsed.code
        })
      )
      fetchedUpstreamModels.value = models
      fetchedModelDisplayNames.value = displayNames
      fetchedUpstreamConfig.value = getUpstreamConfigSignature()
      ElMessage.success(`获取到 ${models.length} 个模型`)
    } else {
      ElMessage.error(res.message || '获取模型列表失败')
    }
  } catch (error) {
    ElMessage.error('获取模型列表失败')
    console.error(error)
  } finally {
    fetchingModels.value = false
  }
}

const handleFillFetchedModels = () => {
  if (!canFillFetchedModels.value) {
    ElMessage.warning('请先获取当前渠道的模型列表')
    return
  }

  handleUpstreamModelsChange([
    ...selectedModels.value,
    ...fetchedUpstreamModels.value
  ])
  ElMessage.success(`已填入 ${fetchedUpstreamModels.value.length} 个当前上游模型`)
}

const getBaseUrlPlaceholder = () => {
  return channelBaseUrlDefaults[formData.type] || '请输入 Base URL'
}

const invalidModelNameCharacters = /[,\r\n=]|->/

const validateModelMappings = (): string | null => {
  const publicNames = new Set<string>()

  for (const mapping of modelMappings.value) {
    const upstreamModel = mapping.upstreamModel.trim()
    const publicModel = mapping.publicModel.trim()
    if (!upstreamModel || !publicModel) {
      return '上游模型名和对外模型名都不能为空'
    }
    if (invalidModelNameCharacters.test(upstreamModel) || invalidModelNameCharacters.test(publicModel)) {
      return '模型名不能包含逗号、换行、等号或 ->'
    }
    if (publicNames.has(publicModel)) {
      return `对外模型名“${publicModel}”重复`
    }
    publicNames.add(publicModel)
  }

  return null
}

const handleSubmit = async () => {
  if (!formRef.value) return

  const mappingValidationError = validateModelMappings()
  if (mappingValidationError) {
    ElMessage.warning(mappingValidationError)
    return
  }

  formData.models = buildChannelModels(modelMappings.value)
  formData.modelMapping = buildStoredModelMapping(modelMappings.value)
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      if (isEdit.value && currentChannelId.value) {
        const res = await updateChannel(currentChannelId.value, formData as Partial<Channel>)
        if (isApiSuccess(res)) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          fetchChannels()
        } else {
          ElMessage.error(res.message || '更新失败')
        }
      } else {
        const payload: AddChannelRequest = {
          mode: 'single',
          channel: formData as unknown as any
        }
        const res = await createChannel(payload)
        if (isApiSuccess(res)) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchChannels()
        } else {
          ElMessage.error(res.message || '创建失败')
        }
      }
    } catch (error) {
      ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      console.error(error)
    }
  })
}

const handleDelete = async (row: ChannelVo) => {
  try {
    await ElMessageBox.confirm(`确定要删除渠道 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteChannel(row.id)
    if (isApiSuccess(res)) {
      ElMessage.success('删除成功')
      fetchChannels()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleTest = async (row: ChannelVo) => {
  testDialogVisible.value = true
  testLoading.value = true
  testResult.value = null
  
  try {
    const res = await testChannel(row.id)
    testResult.value = res
  } catch (error) {
    testResult.value = {
      success: false,
      message: '测试异常'
    }
    console.error(error)
  } finally {
    testLoading.value = false
  }
}

const handleUpdateBalance = async (row: ChannelVo) => {
  try {
    const res = await updateChannelBalance(row.id)
    if (isApiSuccess(res)) {
      ElMessage.success('余额更新成功')
      fetchChannels()
    } else {
      ElMessage.error(res.message || '余额更新失败')
    }
  } catch (error) {
    ElMessage.error('余额更新失败')
    console.error(error)
  }
}

const handleRowMore = async (command: string, row: ChannelVo) => {
  if (command === 'multiKey') {
    await handleMultiKeyManage(row)
  } else if (command === 'balance') {
    await handleUpdateBalance(row)
  } else if (command === 'delete') {
    await handleDelete(row)
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchChannels()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchChannels()
}

const getStatusType = (status: number) => {
  if (status === 1) return 'success'
  if (status === 2) return 'warning'
  return 'info'
}

const getKeyStatusType = (status: number) => {
  if (status === 1) return 'success'
  if (status === 2) return 'warning'
  if (status === 3) return 'danger'
  return 'info'
}

const getKeyStatusText = (status: number) => {
  if (status === 1) return '启用'
  if (status === 2) return '手动禁用'
  if (status === 3) return '自动禁用'
  return '未知'
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const handleBatchEnable = async () => {
  try {
    await ElMessageBox.confirm(`确定要启用选中的 ${selectedIds.value.length} 个渠道吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    ElMessage.success('批量启用功能需要后端支持')
    fetchChannels()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleBatchDisable = async () => {
  try {
    await ElMessageBox.confirm(`确定要禁用选中的 ${selectedIds.value.length} 个渠道吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    ElMessage.success('批量禁用功能需要后端支持')
    fetchChannels()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个渠道吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await batchDeleteChannels({ ids: selectedIds.value })
    if (res.success) {
      ElMessage.success('批量删除成功')
      fetchChannels()
    } else {
      ElMessage.error(res.message || '批量删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleBatchSetTag = async () => {
  try {
    const res = await batchSetChannelTag({
      ids: selectedIds.value,
      tag: batchTagForm.tag || null
    })
    if (res.success) {
      ElMessage.success('批量设置标签成功')
      batchTagDialogVisible.value = false
      fetchChannels()
    } else {
      ElMessage.error(res.message || '批量设置标签失败')
    }
  } catch (error) {
    ElMessage.error('批量设置标签失败')
    console.error(error)
  }
}

const handleMultiKeyManage = async (row: ChannelVo) => {
  currentChannel.value = row
  multiKeyDialogVisible.value = true
  await fetchMultiKeyData(row.id)
}

const fetchMultiKeyData = async (channelId: number) => {
  multiKeyLoading.value = true
  try {
    const res = await getMultiKeyStatus(channelId)
    if (isApiSuccess(res) && res.data) {
      multiKeyData.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取多密钥状态失败')
    console.error(error)
  } finally {
    multiKeyLoading.value = false
  }
}

const handleEnableKey = async (keyIndex: number) => {
  if (!currentChannel.value) return
  try {
    const res = await enableMultiKey(currentChannel.value.id, keyIndex)
    if (res.success) {
      ElMessage.success('密钥已启用')
      await fetchMultiKeyData(currentChannel.value.id)
    } else {
      ElMessage.error(res.message || '启用密钥失败')
    }
  } catch (error) {
    ElMessage.error('启用密钥失败')
    console.error(error)
  }
}

const handleDisableKey = async (keyIndex: number) => {
  if (!currentChannel.value) return
  try {
    const res = await disableMultiKey(currentChannel.value.id, keyIndex)
    if (res.success) {
      ElMessage.success('密钥已禁用')
      await fetchMultiKeyData(currentChannel.value.id)
    } else {
      ElMessage.error(res.message || '禁用密钥失败')
    }
  } catch (error) {
    ElMessage.error('禁用密钥失败')
    console.error(error)
  }
}

const handleDeleteKey = async (keyIndex: number) => {
  if (!currentChannel.value) return
  try {
    await ElMessageBox.confirm('确定要删除这个密钥吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteMultiKey(currentChannel.value.id, keyIndex)
    if (res.success) {
      ElMessage.success('密钥已删除')
      await fetchMultiKeyData(currentChannel.value.id)
    } else {
      ElMessage.error(res.message || '删除密钥失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleEnableAllKeys = async () => {
  if (!currentChannel.value) return
  try {
    const res = await enableAllMultiKeys(currentChannel.value.id)
    if (res.success) {
      ElMessage.success('所有密钥已启用')
      await fetchMultiKeyData(currentChannel.value.id)
    } else {
      ElMessage.error(res.message || '启用所有密钥失败')
    }
  } catch (error) {
    ElMessage.error('启用所有密钥失败')
    console.error(error)
  }
}

const handleDisableAllKeys = async () => {
  if (!currentChannel.value) return
  try {
    const res = await disableAllMultiKeys(currentChannel.value.id)
    if (res.success) {
      ElMessage.success('所有密钥已禁用')
      await fetchMultiKeyData(currentChannel.value.id)
    } else {
      ElMessage.error(res.message || '禁用所有密钥失败')
    }
  } catch (error) {
    ElMessage.error('禁用所有密钥失败')
    console.error(error)
  }
}

const handleDeleteDisabledKeys = async () => {
  if (!currentChannel.value) return
  try {
    await ElMessageBox.confirm('确定要删除所有已禁用的密钥吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteDisabledMultiKeys(currentChannel.value.id)
    if (res.success) {
      ElMessage.success(`已删除 ${multiKeyData?.keys?.length ?? 0} 个密钥`)
      await fetchMultiKeyData(currentChannel.value.id)
    } else {
      ElMessage.error(res.message || '删除已禁用密钥失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

onMounted(() => {
  initEnums()
  fetchChannels()
  fetchGroups()
})
</script>

<style scoped>
.channels-container {
  padding: 20px;
  background: var(--panel-surface);
  border: 1px solid var(--panel-border);
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: var(--el-text-color-primary);
}

.header-actions {
  display: flex;
  gap: 12px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background: var(--panel-muted);
  border: 1px solid var(--panel-border);
  border-radius: 8px;
}

.filter-form {
  margin: 0;
}

.table-section {
  margin-bottom: 20px;
  min-width: 0;
}

.table-section :deep(.el-table) {
  width: 100%;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.test-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  gap: 16px;
}

.test-detail {
  margin-top: 16px;
  padding: 16px;
  background: var(--panel-muted);
  border-radius: 4px;
}

.test-detail p {
  margin: 8px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.multi-key-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.multi-key-actions {
  display: flex;
  gap: 8px;
}

.models-text {
  display: block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.model-source-hint {
  margin-top: 8px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 1.5;
}

.model-action-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.model-action-row__tooltip-trigger {
  display: inline-flex;
}

.table-actions,
.multi-key-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.table-actions .el-button + .el-button,
.multi-key-actions .el-button + .el-button {
  margin-left: 0;
}

.more-action-button {
  padding-inline: 10px;
}

@media (max-width: 768px) {
  .channels-container {
    padding: 16px;
  }

  .content-header,
  .multi-key-header {
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }

  .filter-section {
    padding: 16px;
  }

  .pagination-container {
    justify-content: flex-start;
    overflow-x: auto;
  }
}
</style>
