
<template>
  <div class="redemption-codes-container">
    <div class="content-header">
      <div class="header-left">
        <h1 class="page-title">{{ '兑换码管理' }}</h1>
        <div class="tabs">
          <el-button :type="currentTab === 'all' ? 'primary' : 'default'" @click="showAllRedemptions" size="small">{{ '全部兑换码' }}</el-button>
          <el-button @click="copyValidRedemptions" :loading="copyingValid" size="small">{{ '复制有效兑换码到剪贴板' }}</el-button>
          <el-button type="danger" plain @click="clearInvalidRedemptions" :loading="clearingInvalid" size="small">{{ '清除无效兑换码' }}</el-button>
        </div>
      </div>
      <div class="header-right">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            :placeholder="'关键词（兑换码或名称）'"
            prefix-icon="Search"
            clearable
            style="width: 300px"
          />
          <el-button type="primary" @click="fetchRedemptions">{{ '查询' }}</el-button>
          <el-button @click="resetFilters">{{ '重置' }}</el-button>
        </div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '自造新码' }}
        </el-button>
      </div>
    </div>

    <div class="table-section">
      <el-table
        :data="redemptions"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" :label="'名称'" min-width="180" />
        <el-table-column prop="status" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="getRedemptionStatusTagType(row.status)" effect="dark">
              {{ getLocalizedRedemptionStatus(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quota" :label="'额度'" width="120">
          <template #default="{ row }">
            ${{ formatQuota(row.quota) }}
          </template>
        </el-table-column>
        <el-table-column :label="'创建时间'" width="180">
          <template #default="{ row }">
            {{ formatTimestamp(row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column :label="'过期时间'" width="180">
          <template #default="{ row }">
            {{ row.expiredTime ? formatTimestamp(row.expiredTime) : '无' }}
          </template>
        </el-table-column>
        <el-table-column :label="'兑换人 ID'" width="120">
          <template #default="{ row }">
            {{ row.usedUserId > 0 ? row.usedUserId : '无' }}
          </template>
        </el-table-column>
        <el-table-column :label="'操作'" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              {{ '查看' }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              {{ '编辑' }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              {{ '删除' }}
            </el-button>
            <el-dropdown v-if="true" trigger="click" @command="(cmd) => handleMore(cmd, row)">
              <el-button link size="small">
                <el-icon><More /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="copy">{{ '复制兑换码' }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <div class="pagination-info">显示第 1 条 - 第 {{ Math.min(pagination.page * pagination.pageSize, pagination.total) }} 条，共 {{ pagination.total }} 条</div>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />
        <div class="page-size-selector">
          <span>{{ '每页条数：' }}</span>
          <el-select v-model="pagination.pageSize" @change="handleSizeChange" style="width: 100px">
            <el-option :value="10" label="10" />
            <el-option :value="20" label="20" />
            <el-option :value="50" label="50" />
          </el-select>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑兑换码' : '创建新的兑换码'"
      width="700px"
      :close-on-click-modal="false"
    >
      <div class="dialog-content">
        <el-card class="section-card" shadow="never">
          <div class="section-header">
            <div class="section-icon blue">
              <el-icon><Present /></el-icon>
            </div>
            <div class="section-title">
              <div class="section-title-main">{{ '基本信息' }}</div>
              <div class="section-title-sub">{{ '设置兑换码的基本信息' }}</div>
            </div>
          </div>
          <el-form :model="formData" label-width="100px">
            <el-form-item :label="'名称'" required>
              <el-input v-model="formData.name" :placeholder="'请输入名称'" />
            </el-form-item>
            <el-form-item :label="'过期时间'">
              <el-date-picker
                v-model="expiredDate"
                type="datetime"
                :placeholder="'选择过期时间（可选，留空为永久）'"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="x"
              />
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="section-card" shadow="never" style="margin-top: 16px">
          <div class="section-header">
            <div class="section-icon green">
              <el-icon><Wallet /></el-icon>
            </div>
            <div class="section-title">
              <div class="section-title-main">{{ '额度设置' }}</div>
              <div class="section-title-sub">{{ '设置兑换码的额度和数量' }}</div>
            </div>
          </div>
          <el-form :model="formData" label-width="100px">
            <el-form-item :label="'金额'" required>
              <el-input-number
                v-model="formData.quota"
                :min="1"
                :precision="6"
                :step="0.01"
                style="width: 100%"
              />
            </el-form-item>
            <el-collapse style="margin-bottom: 22px">
              <el-collapse-item :title="'使用原生额度输入'" name="1">
                <el-form-item :label="'原始额度'">
                  <el-input-number
                    v-model="formData.quota"
                    :min="1"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-collapse-item>
            </el-collapse>
            <el-form-item :label="'生成数量'" required>
              <el-input-number
                v-model="formData.count"
                :min="1"
                :max="100"
                style="width: 100%"
              />
            </el-form-item>
          </el-form>
        </el-card>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" class="cancel-btn">
            <el-icon><Close /></el-icon>
            {{ '取消' }}
          </el-button>
          <el-button type="primary" @click="handleSubmit" class="submit-btn">
            <el-icon><Document /></el-icon>
            {{ '提交' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Document,
  More,
  Present,
  Wallet,
  Close
} from '@element-plus/icons-vue'
import {
  getRedemptions,
  createRedemption,
  updateRedemption,
  deleteRedemption,
  deleteInvalidRedemptions,
  type Redemption,
} from './api'
const loading = ref(false)
const redemptions = ref<Redemption[]>([])
const selectedRows = ref<Redemption[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)
const currentTab = ref('all')
const copyingValid = ref(false)
const clearingInvalid = ref(false)

const searchKeyword = ref('')
const filterStatus = ref<number | null>(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
})

const formData = reactive({
  name: '',
  quota: 1,
  key: '',
  count: 1
})

const expiredDate = ref<number | string | null>(null)

const fetchRedemptions = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      pageSize: pagination.pageSize,
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    if (filterStatus.value !== null && filterStatus.value !== undefined) {
      params.status = filterStatus.value
    }
    
    const result = await getRedemptions(params)
    if (result.code === 200 && result.data) {
      redemptions.value = result.data.records || []
      pagination.total = result.data.total || 0
    }
  } catch (error) {
    ElMessage.error('获取兑换码列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  searchKeyword.value = ''
  filterStatus.value = null
  pagination.page = 1
  fetchRedemptions()
}

const showAllRedemptions = () => {
  currentTab.value = 'all'
  searchKeyword.value = ''
  filterStatus.value = null
  pagination.page = 1
  fetchRedemptions()
}

const getAllValidRedemptions = async () => {
  const pageSize = 100
  let page = 1
  let total = 0
  const records: Redemption[] = []

  do {
    const result = await getRedemptions({ page, pageSize, status: 1 })
    if (result.code !== 200) {
      throw new Error(result.message || 'Failed to load valid redemption codes')
    }
    const pageRecords = result.data?.records || []
    records.push(...pageRecords)
    total = result.data?.total || records.length
    page += 1
    if (pageRecords.length === 0) break
  } while (records.length < total)

  return records
}

const copyValidRedemptions = async () => {
  copyingValid.value = true
  try {
    const validCodes = (await getAllValidRedemptions())
      .filter((item) => item.status === 1 && item.key)
      .map((item) => item.key)

    if (validCodes.length === 0) {
      ElMessage.warning('暂无可复制的有效兑换码')
      return
    }

    await writeTextToClipboard(validCodes.join('\n'))
    ElMessage.success(`已复制 ${validCodes.length} 个有效兑换码`)
  } catch (error) {
    ElMessage.error('复制失败')
    console.error(error)
  } finally {
    copyingValid.value = false
  }
}

const clearInvalidRedemptions = async () => {
  try {
    await ElMessageBox.confirm('确定要清除所有无效兑换码吗？此操作不可恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    clearingInvalid.value = true
    const result = await deleteInvalidRedemptions()
    if (result.code !== 200) {
      throw new Error(result.message || 'Failed to clear invalid redemption codes')
    }
    ElMessage.success(`已清除 ${result.data?.deleted_count ?? 0} 个无效兑换码`)
    fetchRedemptions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清除无效兑换码失败')
      console.error(error)
    }
  } finally {
    clearingInvalid.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  currentId.value = null
  formData.name = ''
  formData.quota = 0.2
  formData.key = ''
  formData.count = 1
  expiredDate.value = null
  dialogVisible.value = true
}

const handleEdit = (row: Redemption) => {
  isEdit.value = true
  currentId.value = row.id
  formData.name = row.name
  formData.quota = row.quota
  formData.key = row.key
  formData.count = 1
  expiredDate.value = row.expiredTime ? toEpochMilliseconds(row.expiredTime) : null
  dialogVisible.value = true
}

const handleView = (row: Redemption) => {
  ElMessageBox.alert(`
    <div style="line-height: 2">
      <p><strong>ID:</strong> ${row.id}</p>
      <p><strong>${'名称'}:</strong> ${row.name}</p>
      <p><strong>${'兑换码'}:</strong> ${row.key}</p>
      <p><strong>${'额度'}:</strong> $${row.quota.toFixed(6)}</p>
      <p><strong>${'状态'}:</strong> ${getLocalizedRedemptionStatus(row.status)}</p>
      <p><strong>${'创建时间'}:</strong> ${formatTimestamp(row.createdTime)}</p>
      ${row.expiredTime ? `<p><strong>${'过期时间'}:</strong> ${formatTimestamp(row.expiredTime)}</p>` : ''}
      ${row.redeemedTime ? `<p><strong>${'使用时间'}:</strong> ${formatTimestamp(row.redeemedTime)}</p>` : ''}
      ${row.usedUserId ? `<p><strong>${'兑换人 ID'}:</strong> ${row.usedUserId}</p>` : ''}
    </div>
  `, '兑换码详情', {
    dangerouslyUseHTMLString: true
  })
}

const handleSubmit = async () => {
  try {
    if (isEdit.value && currentId.value) {
      await updateRedemption({
        id: currentId.value,
        name: formData.name,
        quota: formData.quota,
        expiredTime: toEpochSeconds(expiredDate.value),
      })
      ElMessage.success('保存成功')
    } else {
      const data = {
        name: formData.name,
        quota: formData.quota,
        key: formData.key,
        count: formData.count,
        expiredTime: toEpochSeconds(expiredDate.value),
      }
      await createRedemption(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchRedemptions()
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    console.error(error)
  }
}

const handleDelete = async (row: Redemption) => {
  try {
    await ElMessageBox.confirm('确定要删除这个兑换码吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await deleteRedemption(row.id)
    ElMessage.success('删除成功')
    fetchRedemptions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSelectionChange = (selection: Redemption[]) => {
  selectedRows.value = selection
}

const clearSelection = () => {
  selectedRows.value = []
}

const handleMore = (command: string, row: Redemption) => {
  if (command === 'copy') {
    copyCode(row.key)
  }
}

const copyCode = async (code: string) => {
  try {
    await writeTextToClipboard(code)
    ElMessage.success('复制成功')
  } catch {
    ElMessage.error('复制失败')
  }
}

const writeTextToClipboard = async (text: string) => {
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text)
      return
    }
  } catch {
    // Fall back to a temporary textarea for browsers that reject async clipboard writes.
  }

  const textarea = document.createElement('textarea')
  textarea.value = text
  textarea.setAttribute('readonly', 'readonly')
  textarea.style.position = 'fixed'
  textarea.style.top = '-9999px'
  textarea.style.left = '-9999px'
  document.body.appendChild(textarea)
  textarea.select()
  const copied = document.execCommand('copy')
  document.body.removeChild(textarea)
  if (!copied) {
    throw new Error('Clipboard copy failed')
  }
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchRedemptions()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchRedemptions()
}

const getRedemptionStatusTagType = (status: number): string => {
  if (status === 1) return 'success'
  if (status === 2 || status === 3) return 'info'
  if (status === 0) return 'danger'
  return 'info'
}

const getLocalizedRedemptionStatus = (status: number) => {
  if (status === 1) return '未使用'
  if (status === 2 || status === 3) return '已使用'
  if (status === 0) return '已过期'
  return '未知'
}

const toEpochSeconds = (value: number | string | null) => {
  if (!value) return undefined
  const numericValue = Number(value)
  return numericValue > 10_000_000_000 ? Math.floor(numericValue / 1000) : numericValue
}

const toEpochMilliseconds = (value: string | number) => {
  if (typeof value === 'string') return new Date(value).getTime()
  return value > 10_000_000_000 ? value : value * 1000
}

const formatTimestamp = (timestamp: number) => {
  if (!timestamp) return '-'
  return new Date(toEpochMilliseconds(timestamp)).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

const formatQuota = (quota: number) => {
  return quota.toFixed(6)
}

onMounted(() => {
  fetchRedemptions()
})
</script>

<style scoped>
.redemption-codes-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.tabs {
  display: flex;
  gap: 8px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
}

.table-section {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-info {
  font-size: 14px;
  color: #6b7280;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.dialog-content {
  padding: 8px 0;
}

.section-card {
  border: 1px solid #e5e7eb;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.section-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.section-icon.blue {
  background: linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
}

.section-icon.green {
  background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
}

.section-icon .el-icon {
  font-size: 20px;
}

.section-title {
  display: flex;
  flex-direction: column;
}

.section-title-main {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.section-title-sub {
  font-size: 14px;
  color: #6b7280;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  border-color: #d1d5db;
  color: #4b5563;
}

.cancel-btn:hover {
  border-color: #9ca3af;
  color: #1f2937;
}

.submit-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border: none;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
}
</style>
