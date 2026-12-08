<template>
  <div class="keys-container">
    <div class="content-header">
      <h1 class="page-title">{{ 'API Key 管理' }}</h1>
      <div class="header-actions">
        <el-button @click="showColumnSettings = true">
          <el-icon><Setting /></el-icon>
          {{ '列设置' }}
        </el-button>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '创建 API Key' }}
        </el-button>
      </div>
    </div>

    <div class="filter-section">
      <el-input
        v-model="searchKeyword"
        :placeholder="'按名称或 Key 搜索...'"
        prefix-icon="Search"
        clearable
        style="width: 300px; margin-right: 12px;"
        @clear="handleFilter"
        @keyup.enter="handleFilter"
      />
      <el-select
        v-model="statusFilter"
        :placeholder="'选择状态'"
        clearable
        style="width: 150px; margin-right: 12px;"
        @clear="handleFilter"
        @change="handleFilter"
      >
        <el-option
          v-for="status in keyStatusOptions"
          :key="status.code"
          :label="getLocalizedStatusLabel(status.code)"
          :value="status.code"
        />
      </el-select>
      <el-select
        v-model="groupFilter"
        :placeholder="'选择分组'"
        clearable
        style="width: 150px;"
        @clear="handleFilter"
        @change="handleFilter"
      >
        <el-option
          v-for="group in uniqueGroups"
          :key="group"
          :label="group"
          :value="group"
        />
      </el-select>
    </div>

    <div v-if="selectedKeys.length > 0" class="bulk-actions">
      <span>已选择 {{ selectedKeys.length }} 项</span>
      <el-button type="primary" size="small" @click="handleBatchCopy" :loading="batchCopyLoading">
        <el-icon><DocumentCopy /></el-icon>
        {{ '批量复制 Key' }}
      </el-button>
      <el-button type="danger" size="small" @click="handleBatchDelete">
        <el-icon><Delete /></el-icon>
        {{ '批量删除' }}
      </el-button>
      <el-button size="small" @click="clearSelection">{{ '取消选择' }}</el-button>
    </div>

    <div class="table-section">
      <el-table
        :data="filteredKeys"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
        @selection-change="handleSelectionChange"
        :row-class-name="tableRowClassName"
      >
        <el-table-column type="selection" width="55" v-if="columnSettings.selection" />
        <el-table-column prop="id" :label="'ID'" width="80" v-if="columnSettings.id" />
        <el-table-column prop="name" :label="'名称'" min-width="150" v-if="columnSettings.name" />
        <el-table-column prop="key" :label="'Key'" min-width="220" v-if="columnSettings.key">
          <template #default="{ row }">
            <div class="key-cell">
              <span v-if="!showKeys[row.id]" class="masked-key">sk-...{{ row.key.slice(-8) }}</span>
              <span v-else-if="resolvedKeys[row.id]" class="full-key">{{ resolvedKeys[row.id] }}</span>
              <span v-else class="masked-key">sk-...{{ row.key.slice(-8) }}</span>

              <div class="key-actions">
                <el-button
                  type="text"
                  size="small"
                  @click="toggleKeyVisibility(row)"
                  :loading="loadingKeys[row.id]"
                >
                  <el-icon><component :is="showKeys[row.id] ? 'View' : 'Hide'" /></el-icon>
                </el-button>
                <el-tooltip :content="copiedKeyId === row.id ? '已复制!' : '复制 Key'" placement="top">
                  <el-button
                    type="text"
                    size="small"
                    @click="copyKey(row)"
                    :loading="loadingKeys[row.id]"
                  >
                    <el-icon v-if="copiedKeyId === row.id"><Check /></el-icon>
                    <el-icon v-else><DocumentCopy /></el-icon>
                  </el-button>
                </el-tooltip>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" :label="'状态'" width="100" v-if="columnSettings.status">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">
              {{ getLocalizedStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'配额'" width="180" v-if="columnSettings.quota">
          <template #default="{ row }">
            <div v-if="isUnlimitedQuota(row)">
              <el-tag type="info">{{ '无限' }}</el-tag>
            </div>
            <div v-else class="quota-cell">
              <div class="quota-text">
                <span>{{ formatQuotaValue(getRemainQuota(row)) }}</span>
                <span class="quota-divider">/</span>
                <span class="quota-total">{{ formatQuotaValue(getTotalQuota(row)) }}</span>
              </div>
              <el-progress
                :percentage="getQuotaPercentage(row)"
                :color="getQuotaProgressColor(getQuotaPercentage(row))"
                :stroke-width="6"
                :show-text="false"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="group" :label="'分组'" width="120" v-if="columnSettings.group">
          <template #default="{ row }">
            <el-tag v-if="row.group === 'auto'" type="warning">
              auto
            </el-tag>
            <el-tag v-else type="info">
              {{ row.group }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'模型限制'" width="150" v-if="columnSettings.modelLimits">
          <template #default="{ row }">
            <div v-if="getModelLimits(row)" class="model-limits-cell">
              <el-tooltip :content="getModelLimits(row)" placement="top">
                <span class="model-limits-text">{{ truncateText(getModelLimits(row), 20) }}</span>
              </el-tooltip>
            </div>
            <el-tag v-else type="info" size="small">{{ '无限制' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'IP限制'" width="150" v-if="columnSettings.allowIps">
          <template #default="{ row }">
            <div v-if="getAllowIps(row)" class="ip-cell">
              <el-tooltip :content="getAllowIps(row)" placement="top">
                <span class="ip-text">{{ truncateText(getAllowIps(row), 20) }}</span>
              </el-tooltip>
            </div>
            <el-tag v-else type="info" size="small">{{ '无限制' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'创建时间'" width="180" v-if="columnSettings.createdTime">
          <template #default="{ row }">
            {{ formatDate(getCreatedTime(row)) }}
          </template>
        </el-table-column>
        <el-table-column :label="'最后使用'" width="180" v-if="columnSettings.accessedTime">
          <template #default="{ row }">
            {{ getAccessedTime(row) ? formatDate(getAccessedTime(row)) : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="'过期时间'" width="180" v-if="columnSettings.expiredTime">
          <template #default="{ row }">
            <span v-if="isNeverExpire(getExpiredTime(row))">
              <el-tag type="info">{{ '永不过期' }}</el-tag>
            </span>
            <span v-else :class="{ 'text-red-500': isExpired(row) }">
              {{ formatDate(getExpiredTime(row)) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column :label="'操作'" width="250" fixed="right" v-if="columnSettings.actions">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button
                type="primary"
                size="small"
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button type="primary" size="small" @click="handleEdit(row)">
                {{ '编辑' }}
              </el-button>
              <el-dropdown trigger="click" @command="(command) => handleRowMore(command as string, row)">
                <el-button size="small" class="more-action-button">
                  {{ '更多' }}
                  <el-icon class="el-icon--right"><arrow-down /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="increase">{{ '增加配额' }}</el-dropdown-item>
                    <el-dropdown-item command="decrease">{{ '减少配额' }}</el-dropdown-item>
                    <el-dropdown-item command="override">{{ '覆盖配额' }}</el-dropdown-item>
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
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '更新令牌信息' : '创建 API Key'"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" ref="formRef" label-position="top" class="key-dialog-form">
        <el-form-item :label="'名称'" required>
          <el-input v-model="formData.name" :placeholder="'请输入名称'" />
        </el-form-item>
        <el-form-item :label="'令牌分组'">
          <el-select v-model="formData.group" :placeholder="'请选择分组'" style="width: 100%;">
            <el-option
              v-for="group in groupOptions"
              :key="group.value"
              :label="group.label"
              :value="group.value"
            />
          </el-select>
        </el-form-item>
        <div class="key-dialog-expiry-grid">
          <el-form-item :label="'过期时间'">
            <el-date-picker
              v-model="formData.expiredTime"
              type="datetime"
              :placeholder="formData.neverExpires ? '永不过期' : '选择日期时间'"
              style="width: 100%;"
              format="YYYY-MM-DD HH:mm:ss"
              :disabled="formData.neverExpires"
              @change="handleExpiryDateChange"
            />
          </el-form-item>
          <el-form-item :label="'过期时间快捷设置'">
            <div class="quick-buttons">
              <el-button size="small" @click="setExpiry(0, 0, 0)" :type="formData.neverExpires ? 'primary' : 'default'">{{ '永不过期' }}</el-button>
              <el-button size="small" @click="setExpiry(1, 0, 0)">{{ '一个月' }}</el-button>
              <el-button size="small" @click="setExpiry(0, 1, 0)">{{ '一天' }}</el-button>
              <el-button size="small" @click="setExpiry(0, 0, 1)">{{ '一小时' }}</el-button>
            </div>
          </el-form-item>
        </div>

        <el-divider content-position="left">{{ '访问控制' }}</el-divider>
        <el-form-item label-width="0" class="access-control-form-item">
          <div class="access-control-field">
            <div class="access-control-field__label">{{ '模型限制' }}</div>
            <el-select
              v-model="formData.modelLimits"
              multiple
              filterable
              :placeholder="'选择允许的模型，不选择则无限制'"
              style="width: 100%;"
            >
              <el-option
                v-for="model in availableModels"
                :key="model"
                :label="model"
                :value="model"
              />
            </el-select>
            <div class="access-control-field__hint">
              <span>{{ '选择该令牌支持的模型，留空支持所有模型' }}</span>
              <span>{{ '非必要，不建议启用模型限制' }}</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label-width="0" class="access-control-form-item">
          <div class="access-control-field">
            <div class="access-control-field__label">{{ 'IP 白名单' }}</div>
            <el-input
              v-model="formData.allowIps"
              type="textarea"
              :rows="3"
              :placeholder="'允许的IP，一行一个，不填写则不限制'"
            />
            <div class="access-control-field__hint">
              <span>{{ 'IP白名单(支持CIDR表达式)' }}</span>
              <span>{{ '请勿过度信任此功能，IP可能被伪造，请配合 nginx 和 CDN 等网关使用' }}</span>
            </div>
          </div>
        </el-form-item>

        <!-- 配额设置 -->
        <el-divider content-position="left">{{ '额度设置' }}</el-divider>
        <div class="key-dialog-quota-grid">
        <el-form-item v-if="!isEdit" :label="'创建数量'">
          <el-input-number v-model="formData.tokenCount" :min="1" :max="100" style="width: 100%;" />
        </el-form-item>
        <el-form-item :label="'无限配额'" class="key-dialog-switch-item">
          <el-switch v-model="formData.unlimitedQuota" />
        </el-form-item>
        <el-form-item v-if="!formData.unlimitedQuota" :label="'配额数量'">
          <el-input-number v-model="formData.remainQuotaDollars" :min="0" :precision="2" :step="0.01" style="width: 100%;" />
        </el-form-item>
        <el-form-item v-if="formData.group === 'auto'" :label="'跨组重试'" class="key-dialog-switch-item key-dialog-quota-grid__full">
          <el-switch v-model="formData.crossGroupRetry" />
          <span class="key-dialog-switch-hint">
            {{ '启用后，如果当前分组失败时会尝试下一个分组' }}
          </span>
        </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ '取消' }}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          {{ '提交' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showColumnSettings"
      :title="'列设置'"
      width="400px"
    >
      <div class="column-settings">
        <el-checkbox-group v-model="selectedColumns">
          <div class="column-item" v-for="column in columnOptions" :key="column.key">
            <el-checkbox :label="column.key">{{ column.label }}</el-checkbox>
          </div>
        </el-checkbox-group>
      </div>
      <template #footer>
        <el-button @click="resetColumnSettings">{{ '重置' }}</el-button>
        <el-button type="primary" @click="saveColumnSettings">{{ '确认' }}</el-button>
      </template>
    </el-dialog>

    <!-- 配额调整对话框 -->
    <el-dialog
      v-model="quotaDialogVisible"
      :title="getQuotaDialogTitle()"
      width="500px"
    >
      <div v-if="currentQuotaToken" class="quota-info">
        <p><strong>{{ '令牌名称：' }}</strong>{{ currentQuotaToken.name }}</p>
        <p><strong>{{ '当前剩余配额：' }}</strong>{{ isUnlimitedQuota(currentQuotaToken) ? '无限' : formatQuotaValue(getRemainQuota(currentQuotaToken)) }}</p>
        <p><strong>{{ '已使用配额：' }}</strong>{{ formatQuotaValue(getUsedQuota(currentQuotaToken)) }}</p>
      </div>
      <el-form label-width="100px">
        <el-form-item :label="getQuotaOperationLabel()">
          <el-input-number
            v-model="quotaAdjustmentAmount"
            :min="quotaOperationType === 'override' ? 0 : 0.01"
            :precision="2"
            :step="0.01"
            style="width: 100%;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="quotaDialogVisible = false">{{ '取消' }}</el-button>
        <el-button
          type="primary"
          @click="handleQuotaAdjustment"
          :loading="quotaAdjustmentLoading"
        >
          {{ '确认' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  DocumentCopy,
  View,
  Hide,
  Delete,
  Check,
  Setting,
  ArrowDown,
} from '@element-plus/icons-vue'
import {
  getApiKeys,
  getApiKey,
  createApiKey,
  updateApiKey,
  deleteApiKey,
  batchDeleteApiKeys,
  fetchTokenKey,
  fetchTokenKeysBatch,
  getUserModels,
  getUserGroups,
  updateApiKeyStatus,
  increaseTokenQuota,
  decreaseTokenQuota,
  overrideTokenQuota,
} from './api'
import {
  DEFAULT_GROUP,
  type ApiKey,
  type ApiKeyFormValues,
  type ApiKeyGroupOption,
  type AddTokenRequest,
  type UpdateTokenRequest,
} from './types'
import { useEnum } from '@/services/useEnum'
import {
  transformFormDataToPayload,
  transformApiKeyToFormDefaults,
  getApiKeyFormDefaultValues,
  formatTimestampToDate,
  setExpiryTime,
  getApiKeyValue,
  getQuotaProgressColor,
  formatQuota,
  isNeverExpire,
} from './utils'
const { items: keyStatusOptions } = useEnum('KeyStatus')

const getLocalizedStatusLabel = (status: number): string => {
  const statusMap: Record<number, string> = {
    1: '已启用',
    2: '已禁用',
    3: '已过期',
    4: '已耗尽',
  }
  return statusMap[status] || '未知状态'
}

const getStatusTagType = (status: number): string => {
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  if (status === 3) return 'warning'
  if (status === 4) return 'danger'
  return 'info'
}

const loading = ref(false)
const keys = ref<ApiKey[]>([])
const selectedKeys = ref<ApiKey[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)
const formRef = ref()
const submitLoading = ref(false)
const batchCopyLoading = ref(false)
const showColumnSettings = ref(false)

// Quota adjustment dialog
const quotaDialogVisible = ref(false)
const currentQuotaToken = ref<ApiKey | null>(null)
const quotaOperationType = ref<'increase' | 'decrease' | 'override'>('increase')
const quotaAdjustmentAmount = ref(0)
const quotaAdjustmentLoading = ref(false)

const searchKeyword = ref('')
const statusFilter = ref<number | null>(null)
const groupFilter = ref<string | null>(null)

const showKeys = ref<Record<number, boolean>>({})
const resolvedKeys = ref<Record<number, string>>({})
const loadingKeys = ref<Record<number, boolean>>({})
const copiedKeyId = ref<number | null>(null)

const availableModels = ref<string[]>([])
const groupOptions = ref<ApiKeyGroupOption[]>([])

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0,
})

const formData = reactive<ApiKeyFormValues>(getApiKeyFormDefaultValues())

const defaultColumnSettings = {
  selection: true,
  id: false,
  name: true,
  key: true,
  status: true,
  quota: true,
  group: true,
  modelLimits: true,
  allowIps: true,
  createdTime: true,
  accessedTime: true,
  expiredTime: true,
  actions: true,
}

const columnSettings = reactive<Record<string, boolean>>({ ...defaultColumnSettings })

const columnOptions = computed(() => [
  { key: 'selection', label: '选择' },
  { key: 'id', label: 'ID' },
  { key: 'name', label: '名称' },
  { key: 'key', label: 'Key' },
  { key: 'status', label: '状态' },
  { key: 'quota', label: '配额' },
  { key: 'group', label: '分组' },
  { key: 'modelLimits', label: '模型限制' },
  { key: 'allowIps', label: 'IP限制' },
  { key: 'createdTime', label: '创建时间' },
  { key: 'accessedTime', label: '最后使用' },
  { key: 'expiredTime', label: '过期时间' },
  { key: 'actions', label: '操作' },
])

const selectedColumns = computed({
  get: () => Object.keys(columnSettings).filter(key => columnSettings[key]),
  set: (val) => {
    Object.keys(columnSettings).forEach(key => {
      columnSettings[key] = val.includes(key)
    })
  },
})

const uniqueGroups = computed(() => {
  const groups = new Set<string>()
  keys.value.forEach(key => {
    if (key.group) groups.add(key.group)
  })
  return Array.from(groups)
})

const filteredKeys = computed(() => {
  let filtered = [...keys.value]

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(key =>
      key.name.toLowerCase().includes(keyword) ||
      key.key.toLowerCase().includes(keyword)
    )
  }

  if (statusFilter.value !== null) {
    filtered = filtered.filter(key => key.status === statusFilter.value)
  }

  if (groupFilter.value) {
    filtered = filtered.filter(key => key.group === groupFilter.value)
  }

  return filtered
})

const fetchKeys = async () => {
  loading.value = true
  try {
    const res = await getApiKeys({
      page: pagination.page,
      pageSize: pagination.pageSize,
    })
    if (res.code === 200 && res.data) {
      keys.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('获取 API Key 列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchUserModelsAndGroups = async () => {
  try {
    const [modelsRes, groupsRes] = await Promise.all([getUserModels(), getUserGroups()])
    if (modelsRes.code === 200 && modelsRes.data) {
      availableModels.value = modelsRes.data
    }

    if (groupsRes.code === 200 && groupsRes.data) {
      groupOptions.value = Object.entries(groupsRes.data).map(([key, info]) => ({
        value: key,
        label: key,
        desc: info.desc || key,
        ratio: info.ratio,
      }))

      if (!groupOptions.value.some(g => g.value === 'auto')) {
        groupOptions.value.unshift({
          value: 'auto',
          label: 'auto',
        desc: '选择分组',
        })
      }
    }
  } catch (error) {
    console.error('获取用户模型和分组失败:', error)
  }
}

const loadColumnSettings = () => {
  try {
    const saved = localStorage.getItem('api-key-column-settings')
    if (saved) {
      Object.assign(columnSettings, JSON.parse(saved))
    }
  } catch (e) {
    console.error('加载列设置失败:', e)
  }
}

const saveColumnSettings = () => {
  try {
    localStorage.setItem('api-key-column-settings', JSON.stringify(columnSettings))
    showColumnSettings.value = false
    ElMessage.success('列设置已保存')
  } catch (e) {
    ElMessage.error('保存列设置失败')
  }
}

const resetColumnSettings = () => {
  Object.assign(columnSettings, defaultColumnSettings)
}

const handleFilter = () => {
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(formData, getApiKeyFormDefaultValues())
  dialogVisible.value = true
}

const handleEdit = async (row: ApiKey) => {
  isEdit.value = true
  currentId.value = row.id
  try {
    const res = await getApiKey(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(formData, transformApiKeyToFormDefaults(res.data))
    } else {
      Object.assign(formData, transformApiKeyToFormDefaults(row))
    }
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取 API Key 详情失败')
  }
}

const handleSubmit = async () => {
  if (!formData.name.trim()) {
    ElMessage.warning('请输入名称')
    return
  }
  submitLoading.value = true
  try {
    if (isEdit.value && currentId.value) {
      const payload: UpdateTokenRequest = {
        id: currentId.value,
        ...transformFormDataToPayload(formData),
      }
      await updateApiKey(payload)
      ElMessage.success('更新成功')
    } else {
      const basePayload = transformFormDataToPayload(formData)
      const count = formData.tokenCount || 1
      let successCount = 0

      for (let i = 0; i < count; i++) {
        const createPayload: AddTokenRequest = {
          ...basePayload,
          name:
            i === 0 && formData.name
              ? formData.name
              : `${formData.name || 'default'}-${Math.random().toString(36).slice(2, 8)}`,
        }
        await createApiKey(createPayload)
        successCount++
      }

      if (successCount > 0) {
        ElMessage.success(`成功创建 ${successCount} 个 API Key`)
      }
    }
    dialogVisible.value = false
    fetchKeys()
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

const handleToggleStatus = async (row: ApiKey) => {
  try {
    const newStatus =
      row.status === 1
        ? 2
        : 1
    await updateApiKeyStatus(row.id, newStatus)
    ElMessage.success('状态更新成功')
    fetchKeys()
  } catch (error) {
    ElMessage.error('状态更新失败')
    console.error(error)
  }
}

const handleDelete = async (row: ApiKey) => {
  try {
    await ElMessageBox.confirm('确定要删除这个 API Key 吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await deleteApiKey(row.id)
    ElMessage.success('删除')
    fetchKeys()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchKeys()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchKeys()
}

const formatDate = (value: string | Date | null | undefined) => {
  return formatTimestampToDate(value)
}

const handleSelectionChange = (selection: ApiKey[]) => {
  selectedKeys.value = selection
}

const clearSelection = () => {
  selectedKeys.value = []
}

const toggleKeyVisibility = async (row: ApiKey) => {
  if (!showKeys.value[row.id]) {
    if (!resolvedKeys.value[row.id]) {
      loadingKeys.value[row.id] = true
      try {
        const res = await fetchTokenKey(row.id)
        if (res.code === 200 && res.data) {
          resolvedKeys.value[row.id] = res.data.key
        }
      } catch (error) {
        ElMessage.error('获取 Key 失败')
      } finally {
        loadingKeys.value[row.id] = false
      }
    }
    showKeys.value[row.id] = true
  } else {
    showKeys.value[row.id] = false
  }
}

const copyKey = async (row: ApiKey) => {
  try {
    let keyToCopy = resolvedKeys.value[row.id]
    if (!keyToCopy) {
      loadingKeys.value[row.id] = true
      const res = await fetchTokenKey(row.id)
      if (res.code === 200 && res.data) {
        keyToCopy = res.data.key
        resolvedKeys.value[row.id] = keyToCopy
      }
    }

    if (keyToCopy) {
      await navigator.clipboard.writeText(keyToCopy)
      copiedKeyId.value = row.id
      ElMessage.success('Key 已复制到剪贴板')
      setTimeout(() => {
        copiedKeyId.value = null
      }, 2000)
    }
  } catch (error) {
    ElMessage.error('复制失败')
    console.error(error)
  } finally {
    loadingKeys.value[row.id] = false
  }
}

const handleBatchCopy = async () => {
  if (selectedKeys.value.length === 0) return

  batchCopyLoading.value = true
  try {
    const ids = selectedKeys.value.map(row => row.id)
    const res = await fetchTokenKeysBatch(ids)

    if (res.code === 200 && res.data) {
      const keysMap = res.data.keys
      const lines: string[] = []

      for (const row of selectedKeys.value) {
        const realKey = keysMap[row.id]
        if (realKey) {
          lines.push(`${row.name}\t${realKey}`)
        }
      }

      if (lines.length > 0) {
        await navigator.clipboard.writeText(lines.join('\n'))
        ElMessage.success(`已复制 ${lines.length} 个 Key`)
      }
    }
  } catch (error) {
    ElMessage.error('批量复制失败')
    console.error(error)
  } finally {
    batchCopyLoading.value = false
  }
}

const handleBatchDelete = async () => {
  if (selectedKeys.value.length === 0) return

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedKeys.value.length} 个 API Key 吗？`,
      '批量删除确认',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )

    const ids = selectedKeys.value.map(row => row.id)
    await batchDeleteApiKeys(ids)
    ElMessage.success('批量删除成功')
    clearSelection()
    fetchKeys()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
      console.error(error)
    }
  }
}

const setExpiry = (months: number, days: number, hours: number) => {
  const result = setExpiryTime(months, days, hours)
  formData.expiredTime = result.date
  formData.neverExpires = result.neverExpires
}

const handleExpiryDateChange = (val: Date | null) => {
  if (val) {
    formData.neverExpires = false
  } else {
    formData.neverExpires = true
  }
}

const tableRowClassName = ({ row }: { row: ApiKey }) => {
  if (row.status !== 1) {
    return 'disabled-row'
  }
  return ''
}

const isUnlimitedQuota = (row: ApiKey): boolean => {
  return getApiKeyValue(row, 'unlimitedQuota', 'unlimited_quota')
}

const getRemainQuota = (row: ApiKey): number => {
  return getApiKeyValue(row, 'remainQuota', 'remain_quota') || 0
}

const getUsedQuota = (row: ApiKey): number => {
  return getApiKeyValue(row, 'usedQuota', 'used_quota') || 0
}

const getTotalQuota = (row: ApiKey): number => {
  return getUsedQuota(row) + getRemainQuota(row)
}

const getQuotaPercentage = (row: ApiKey): number => {
  const total = getTotalQuota(row)
  if (total <= 0) return 0
  return Math.round((getRemainQuota(row) / total) * 100)
}

const getCreatedTime = (row: ApiKey): string | Date => {
  return getApiKeyValue(row, 'createdTime', 'created_time') || ''
}

const getAccessedTime = (row: ApiKey): string | Date => {
  return getApiKeyValue(row, 'accessedTime', 'accessed_time') || ''
}

const getExpiredTime = (row: ApiKey): string | Date => {
  return getApiKeyValue(row, 'expiredTime', 'expired_time') || ''
}

const getModelLimits = (row: ApiKey): string => {
  return getApiKeyValue(row, 'modelLimits', 'model_limits') || ''
}

const getAllowIps = (row: ApiKey): string => {
  return getApiKeyValue(row, 'allowIps', 'allow_ips') || ''
}

const isExpired = (row: ApiKey): boolean => {
  const expiredTime = getExpiredTime(row)
  if (!expiredTime || isNeverExpire(expiredTime)) return false
  const expiredDate = new Date(expiredTime)
  return !isNaN(expiredDate.getTime()) && expiredDate.getTime() < Date.now()
}

const formatQuotaValue = (quota: number): string => {
  return formatQuota(quota)
}

const truncateText = (text: string, maxLength: number): string => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.slice(0, maxLength) + '...'
}

// Open quota adjustment dialog
const openQuotaDialog = (token: ApiKey, operation: 'increase' | 'decrease' | 'override') => {
  currentQuotaToken.value = token
  quotaOperationType.value = operation
  if (operation === 'override') {
    const remain = isUnlimitedQuota(token) ? 0 : getRemainQuota(token)
    quotaAdjustmentAmount.value = Number(Number(remain).toFixed(2))
  } else {
    quotaAdjustmentAmount.value = 1
  }
  quotaDialogVisible.value = true
}

const handleRowMore = (command: string, row: ApiKey) => {
  if (command === 'delete') {
    handleDelete(row)
    return
  }

  if (command === 'increase' || command === 'decrease' || command === 'override') {
    openQuotaDialog(row, command)
  }
}

// Get quota dialog title
const getQuotaDialogTitle = (): string => {
  switch (quotaOperationType.value) {
    case 'increase':
      return '增加配额'
    case 'decrease':
      return '减少配额'
    case 'override':
      return '覆盖配额'
    default:
      return '调整配额'
  }
}

// Get quota operation label
const getQuotaOperationLabel = (): string => {
  switch (quotaOperationType.value) {
    case 'increase':
      return '增加数量'
    case 'decrease':
      return '减少数量'
    case 'override':
      return '新配额'
    default:
      return '数量'
  }
}

// Perform quota adjustment
const handleQuotaAdjustment = async () => {
  const isValid =
    currentQuotaToken.value &&
    quotaAdjustmentAmount.value != null &&
    !isNaN(Number(quotaAdjustmentAmount.value)) &&
    (quotaOperationType.value === 'override'
      ? Number(quotaAdjustmentAmount.value) >= 0
      : Number(quotaAdjustmentAmount.value) >= 0.01)
  if (!isValid) {
    ElMessage.warning('请输入有效的配额数量')
    return
  }

  // 规范化为 2 位小数
  const normalizedAmount = Number(Number(quotaAdjustmentAmount.value).toFixed(2))

  quotaAdjustmentLoading.value = true
  try {
    let res
    switch (quotaOperationType.value) {
      case 'increase':
        res = await increaseTokenQuota(currentQuotaToken.value.id, normalizedAmount)
        break
      case 'decrease':
        res = await decreaseTokenQuota(currentQuotaToken.value.id, normalizedAmount)
        break
      case 'override':
        res = await overrideTokenQuota(currentQuotaToken.value.id, normalizedAmount)
        break
    }

    if (res.code === 200) {
      ElMessage.success('配额调整成功')
      quotaDialogVisible.value = false
      fetchKeys()
    }
  } catch (error) {
    ElMessage.error('配额调整失败')
    console.error(error)
  } finally {
    quotaAdjustmentLoading.value = false
  }
}

onMounted(() => {
  loadColumnSettings()
  fetchKeys()
  fetchUserModelsAndGroups()
})
</script>

<style scoped>
.keys-container {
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
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.bulk-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: var(--panel-muted);
  border: 1px solid var(--panel-border);
  border-radius: 4px;
  margin-bottom: 16px;
}

.key-cell {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.masked-key,
.full-key {
  font-family: monospace;
  font-size: 13px;
}

.full-key {
  word-break: break-all;
}

.key-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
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

.expiry-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.expiry-buttons {
  display: flex;
  gap: 8px;
}

.quick-buttons {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-buttons .el-button + .el-button {
  margin-left: 0;
}

.quota-cell {
  width: 100%;
}

.quota-text {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 4px;
}

.quota-divider {
  color: #909399;
}

.quota-total {
  color: #909399;
}

.column-item {
  padding: 8px 0;
}

.model-limits-cell,
.ip-cell {
  max-width: 150px;
  overflow: hidden;
}

.model-limits-text,
.ip-text {
  display: inline-block;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.disabled-row) {
  background-color: var(--panel-muted);
  color: var(--el-text-color-secondary);
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.table-actions .el-button + .el-button {
  margin-left: 0;
}

.more-action-button {
  padding-inline: 10px;
}

.key-dialog-form :deep(.el-form-item) {
  margin-bottom: 16px;
}

.key-dialog-form :deep(.el-form-item__label) {
  height: auto;
  margin-bottom: 8px;
  padding: 0;
  color: var(--el-text-color-regular);
  font-size: 14px;
  font-weight: 500;
  line-height: 1.4;
  white-space: nowrap;
}

.key-dialog-form :deep(.el-form-item__content) {
  min-width: 0;
  line-height: normal;
}

.key-dialog-expiry-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(260px, auto);
  gap: 16px;
  align-items: start;
}

.key-dialog-expiry-grid :deep(.el-form-item),
.key-dialog-quota-grid :deep(.el-form-item) {
  margin-bottom: 0;
}

.key-dialog-quota-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(160px, 220px);
  gap: 16px;
  align-items: end;
}

.key-dialog-quota-grid__full {
  grid-column: 1 / -1;
}

.key-dialog-switch-item :deep(.el-form-item__content) {
  min-height: 32px;
  display: flex;
  align-items: center;
}

.key-dialog-switch-hint {
  margin-left: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 1.5;
}

.access-control-form-item :deep(.el-form-item__content) {
  margin-left: 0 !important;
  width: 100%;
}

.access-control-field {
  width: 100%;
}

.access-control-field__label {
  margin-bottom: 8px;
  color: var(--el-text-color-primary);
  font-size: 14px;
  font-weight: 500;
  line-height: 1.4;
}

.access-control-field__hint {
  display: flex;
  flex-direction: column;
  gap: 2px;
  margin-top: 6px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 768px) {
  .keys-container {
    padding: 16px;
  }

  .content-header {
    align-items: flex-start;
    flex-direction: column;
    gap: 12px;
  }

  .filter-section :deep(.el-input),
  .filter-section :deep(.el-select) {
    width: 100% !important;
    margin-right: 0 !important;
  }

  .pagination-container {
    justify-content: flex-start;
    overflow-x: auto;
  }

  .key-dialog-expiry-grid,
  .key-dialog-quota-grid {
    grid-template-columns: 1fr;
  }
}
</style>
