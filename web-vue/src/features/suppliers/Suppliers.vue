<template>
  <div class="suppliers-container">
    <div class="content-header">
      <div class="header-left">
        <h1 class="page-title">供应商管理</h1>
      </div>
      <div class="header-right">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="关键词（供应商名称）"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @keyup.enter="fetchSuppliers"
          />
          <el-button type="primary" @click="fetchSuppliers">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新建供应商
        </el-button>
      </div>
    </div>

    <div class="table-section">
      <el-table
        :data="suppliers"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
      >
        <el-table-column prop="id" label="ID" width="100" />
        <el-table-column prop="name" label="供应商名称" min-width="200" />
        <el-table-column label="创建时间" width="200">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="200">
          <template #default="{ row }">
            {{ formatDateTime(row.updatedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <div class="pagination-info">
          显示第 1 条 - 第 {{ Math.min(pagination.page * pagination.pageSize, pagination.total) }} 条，共 {{ pagination.total }} 条
        </div>
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />
        <div class="page-size-selector">
          <span>每页条数：</span>
          <el-select v-model="pagination.pageSize" @change="handleSizeChange" style="width: 100px">
            <el-option :value="10" label="10" />
            <el-option :value="20" label="20" />
            <el-option :value="50" label="50" />
          </el-select>
        </div>
      </div>
    </div>

    <!-- 新建/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑供应商' : '新建供应商'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="供应商名称" prop="name" required>
          <el-input v-model="formData.name" placeholder="请输入供应商名称" maxlength="255" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" class="cancel-btn">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting" class="submit-btn">
            提交
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getSuppliers,
  createSupplier,
  updateSupplier,
  deleteSupplier,
} from './api'
import type { ModelSupplier } from './types'

// ============================================================================
// State
// ============================================================================

const loading = ref(false)
const submitting = ref(false)
const suppliers = ref<ModelSupplier[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)
const searchKeyword = ref('')
const formRef = ref<FormInstance>()

const pagination = reactive({
  page: 1,
  pageSize: 20,
  total: 0,
})

const formData = reactive({
  name: '',
})

const formRules: FormRules = {
  name: [
    { required: true, message: '请输入供应商名称', trigger: 'blur' },
    { max: 255, message: '名称不能超过255个字符', trigger: 'blur' },
  ],
}

// ============================================================================
// Data Fetching
// ============================================================================

const fetchSuppliers = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchKeyword.value || undefined,
    }
    const result = await getSuppliers(params)
    if (result.code === 200 && result.data) {
      suppliers.value = result.data.records || []
      pagination.total = result.data.total || 0
    } else {
      ElMessage.error(result.message || '获取供应商列表失败')
    }
  } catch (error) {
    ElMessage.error('获取供应商列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  searchKeyword.value = ''
  pagination.page = 1
  fetchSuppliers()
}

// ============================================================================
// CRUD Handlers
// ============================================================================

const handleAdd = () => {
  isEdit.value = false
  currentId.value = null
  formData.name = ''
  dialogVisible.value = true
  // Reset form validation
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

const handleEdit = (row: ModelSupplier) => {
  isEdit.value = true
  currentId.value = row.id
  formData.name = row.name
  dialogVisible.value = true
  setTimeout(() => formRef.value?.clearValidate(), 0)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value && currentId.value) {
      const result = await updateSupplier({
        id: currentId.value,
        name: formData.name,
      })
      if (result.code === 200) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        fetchSuppliers()
      } else {
        ElMessage.error(result.message || '更新失败')
      }
    } else {
      const result = await createSupplier({ name: formData.name })
      if (result.code === 200) {
        ElMessage.success('创建成功')
        dialogVisible.value = false
        fetchSuppliers()
      } else {
        ElMessage.error(result.message || '创建失败')
      }
    }
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row: ModelSupplier) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除供应商「${row.name}」吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    const result = await deleteSupplier(row.id)
    if (result.code === 200) {
      ElMessage.success('删除成功')
      fetchSuppliers()
    } else {
      ElMessage.error(result.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// ============================================================================
// Pagination Handlers
// ============================================================================

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchSuppliers()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchSuppliers()
}

// ============================================================================
// Helpers
// ============================================================================

const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return '-'
  try {
    return new Date(dateStr).toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    })
  } catch {
    return dateStr
  }
}

// ============================================================================
// Lifecycle
// ============================================================================

onMounted(() => {
  fetchSuppliers()
})
</script>

<style scoped>
.suppliers-container {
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
