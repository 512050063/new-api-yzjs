
<template>
  <div class="users-container">
    <div class="content-header">
      <h1 class="page-title">{{ '用户管理' }}</h1>
      <div class="header-right">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            :placeholder="'支持搜索用户名、ID、显示名称'"
            prefix-icon="Search"
            clearable
            style="width: 300px"
          />
          <el-button type="primary" @click="fetchUsers">{{ '查询' }}</el-button>
          <el-button @click="resetFilters">{{ '重置' }}</el-button>
        </div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '添加用户' }}
        </el-button>
      </div>
    </div>

    <div class="table-section">
      <el-table
        :data="users"
        v-loading="loading"
        style="width: 100%"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" :label="'用户名'" min-width="140" />
        <el-table-column prop="status" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="getUserStatusTagType(row.status)" size="small">
              {{ getUserStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'已用额度/总额度'" width="160">
          <template #default="{ row }">
            <div class="quota-display">
              <el-tooltip :content="getQuotaTooltip(row)" placement="top" effect="dark">
                <span class="quota-text quota-text--hint" :title="getQuotaTooltip(row)" :aria-label="getQuotaTooltip(row)">
                  {{ formatCurrency(row.usedQuota || 0) }} / {{ formatCurrency(row.quota || 0) }}
                </span>
              </el-tooltip>
              <el-progress
                :percentage="getQuotaPercentage(row)"
                :color="getQuotaColor(row)"
                :stroke-width="6"
                :show-text="false"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="group" :label="'分组'" width="100" />
        <el-table-column prop="role" :label="'用户类型'" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)" size="small">
              {{ getRoleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="'邀请信息'" width="180">
          <template #default="{ row }">
            <div class="invite-info">
              <span>邀请: {{ row.inviteCount ?? '-' }}</span>
              <span>收益: {{ row.inviteReward ?? '-' }}</span>
              <span>邀请人: {{ row.inviterName ?? '-' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createdTime" :label="'创建时间'" width="190" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatTimestamp(row.createdTime || row.createdAt || 0) }}
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" :label="'最后登录'" width="190" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.lastLoginAt ? formatTimestamp(row.lastLoginAt) : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="'操作'" width="190" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button type="primary" link size="small" @click="handleView(row)">{{ '查看' }}</el-button>
              <el-button type="primary" link size="small" @click="handleEdit(row)">{{ '编辑' }}</el-button>
              <el-dropdown trigger="click" @command="(cmd) => handleMore(cmd, row)">
                <el-button link size="small" class="more-action-button">
                  <el-icon><More /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="assignRoles">{{ '分配角色' }}</el-dropdown-item>
                    <el-dropdown-item command="promote" v-if="row.role < USER_ROLE.ADMIN">{{ '升级' }}</el-dropdown-item>
                    <el-dropdown-item command="enable" v-if="row.status === 2">{{ '启用' }}</el-dropdown-item>
                    <el-dropdown-item command="disable" v-if="row.status === 1">{{ '禁用' }}</el-dropdown-item>
                    <el-dropdown-item command="delete" divided>{{ '删除' }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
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
      :title="isEdit ? '编辑用户' : '创建新用户'"
      width="700px"
      :close-on-click-modal="false"
    >
      <div class="dialog-content">
        <el-card class="section-card" shadow="never">
          <div class="section-header">
            <div class="section-icon blue">
              <el-icon><UserIcon /></el-icon>
            </div>
            <div class="section-title">
              <div class="section-title-main">{{ '用户信息' }}</div>
              <div class="section-title-sub">{{ '创建新用户账户' }}</div>
            </div>
          </div>
          <el-form :model="formData" label-width="100px">
            <el-form-item :label="'用户名'" required>
              <el-input v-model="formData.username" :placeholder="'请输入用户名'" />
            </el-form-item>
            <el-form-item :label="'显示名称'">
              <el-input v-model="formData.displayName" :placeholder="'请输入显示名称'" />
            </el-form-item>
            <el-form-item :label="'密码'" required v-if="!isEdit">
              <el-input v-model="formData.password" type="password" :placeholder="'请输入密码'" />
            </el-form-item>
            <el-form-item :label="'邮箱'">
              <el-input v-model="formData.email" :placeholder="'请输入邮箱地址'" />
            </el-form-item>
            <el-form-item :label="'用户类型'">
              <el-select v-model="formData.role" :placeholder="'请选择用户类型'" style="width: 100%">
                <el-option :label="'普通用户'" :value="USER_ROLE.USER" />
                <el-option
                  v-if="canCreateAdminUser"
                  :label="'管理员'"
                  :value="USER_ROLE.ADMIN"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="'状态'">
              <el-select v-model="formData.status" :placeholder="'请选择状态'" style="width: 100%">
                <el-option :label="'启用'" :value="1" />
                <el-option :label="'禁用'" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item :label="'分组'">
              <el-input v-model="formData.group" :placeholder="'默认 default'" />
            </el-form-item>
            <el-form-item :label="'初始额度'">
              <el-input-number
                v-model="formData.quota"
                :min="0"
                :precision="2"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item :label="'备注'">
              <el-input v-model="formData.remark" type="textarea" :placeholder="'请输入备注（仅管理员可见）'" />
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

    <el-dialog
      v-model="roleDialogVisible"
      :title="'分配角色'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form label-width="100px">
        <el-form-item :label="'选择角色'">
          <el-checkbox-group v-model="selectedRoleIds">
            <el-checkbox v-for="role in allRoles" :key="role.id" :label="role.id">
              {{ role.name }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">{{ '取消' }}</el-button>
        <el-button type="primary" @click="handleSaveRoles">{{ '保存' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  User as UserIcon,
  More,
  Document,
  Close,
} from '@element-plus/icons-vue'
import {
  getUsers,
  createUser,
  updateUser,
  deleteUser,
  manageUserStatus,
  type User,
} from './api'
import { isApiSuccess, type ApiResponse } from '@/utils/axios'
import { USER_ROLE } from './types'
import { getAllRoles } from '../roles/api'
import { assignRolesToUser, getRoleIdsByUserId } from './user-role-api'
import type { Role } from '../roles/types'
import { useAuthStore } from '@/stores/auth'
import { formatRawYuanAmount, formatYuanAmount } from '@/utils/format'
function getUserStatusLabel(status: number): string {
  if (status === 1) return '已启用'
  if (status === 2) return '已禁用'
  return '未知'
}

function getRoleLabel(role: number): string {
  if (role === USER_ROLE.USER) return '普通用户'
  if (role === USER_ROLE.ADMIN) return '管理员'
  if (role === USER_ROLE.ROOT) return '超级管理员'
  return '未知'
}

const getUserStatusTagType = (status: number): string => {
  if (status === 1) return 'success'
  return 'info'
}

const loading = ref(false)
const authStore = useAuthStore()
const users = ref<User[]>([])
const selectedRows = ref<User[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentId = ref<number | null>(null)
const roleDialogVisible = ref(false)
const allRoles = ref<Role[]>([])
const selectedRoleIds = ref<number[]>([])
const currentUserId = ref<number | null>(null)

const searchKeyword = ref('')
const filterRole = ref<number | null>(null)
const filterStatus = ref<number | null>(null)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
})

const formData = reactive({
  username: '',
  displayName: '',
  password: '',
  email: '',
  role: USER_ROLE.USER,
  status: 1,
  quota: 0,
  group: 'default',
  remark: '',
})

const canCreateAdminUser = computed(() => authStore.user?.role === USER_ROLE.ROOT)

const fetchRoles = async () => {
  try {
    const res = await getAllRoles()
    if (res.data) {
      allRoles.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取角色列表失败')
  }
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      pageSize: pagination.pageSize,
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }

    const res = await getUsers(params)
    if (res.code === 200 && res.data) {
      let filteredUsers = res.data.records

      if (filterRole.value) {
        filteredUsers = filteredUsers.filter(u => u.role === filterRole.value)
      }
      if (filterStatus.value) {
        filteredUsers = filteredUsers.filter(u => u.status === filterStatus.value)
      }

      users.value = filteredUsers
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('获取用户列表失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleAssignRoles = async (row: User) => {
  currentUserId.value = row.id
  selectedRoleIds.value = []
  try {
    const res = await getRoleIdsByUserId(row.id)
    if (res.data) {
      selectedRoleIds.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取用户角色失败')
  }
  roleDialogVisible.value = true
}

const handleSaveRoles = async () => {
  if (!currentUserId.value) return
  try {
    const res = await assignRolesToUser(currentUserId.value, selectedRoleIds.value)
    if (isApiSuccess(res)) {
      ElMessage.success('角色分配成功')
      roleDialogVisible.value = false
    } else {
      ElMessage.error(res.message || '角色分配失败')
    }
  } catch (error) {
    ElMessage.error('角色分配失败')
  }
}

const resetFilters = () => {
  searchKeyword.value = ''
  filterRole.value = null
  filterStatus.value = null
  pagination.page = 1
  fetchUsers()
}

const handleAdd = () => {
  isEdit.value = false
  currentId.value = null
  formData.username = ''
  formData.displayName = ''
  formData.password = ''
  formData.email = ''
  formData.role = USER_ROLE.USER
  formData.status = 1
  formData.quota = 0
  formData.group = 'default'
  formData.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row: User) => {
  isEdit.value = true
  currentId.value = row.id
  formData.username = row.username
  formData.displayName = row.displayName || row.display_name || ''
  formData.email = row.email || ''
  formData.role = row.role
  formData.status = row.status
  formData.quota = row.quota
  formData.group = row.group || 'default'
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

const handleView = (row: User) => {
  ElMessageBox.alert(`
    <div style="line-height: 2">
      <p><strong>ID:</strong> ${row.id}</p>
      <p><strong>${'用户名'}:</strong> ${row.username}</p>
      <p><strong>${'显示名称'}:</strong> ${row.displayName || row.display_name || '-'}</p>
      <p><strong>${'状态'}:</strong> ${getUserStatusLabel(row.status)}</p>
      <p><strong>${'用户类型'}:</strong> ${getRoleLabel(row.role)}</p>
      <p><strong>${'配额'}:</strong> ${formatCurrency(row.quota || 0)}</p>
      <p><strong>${'已使用'}:</strong> ${formatCurrency(row.usedQuota || 0)}</p>
      <p><strong>${'分组'}:</strong> ${row.group || '-'}</p>
      <p><strong>${'创建时间'}:</strong> ${formatTimestamp(row.createdTime || row.createdAt || 0)}</p>
      ${row.lastLoginAt ? `<p><strong>${'最后登录'}:</strong> ${formatTimestamp(row.lastLoginAt)}</p>` : ''}
    </div>
  `, '用户详情', {
    dangerouslyUseHTMLString: true
  })
}

const handleSubmit = async () => {
  try {
    let res: ApiResponse
    if (isEdit.value && currentId.value) {
      res = await updateUser({
        id: currentId.value,
        username: formData.username,
        displayName: formData.displayName,
        role: formData.role,
        status: formData.status,
        quota: formData.quota,
        email: formData.email,
        group: formData.group || 'default',
        remark: formData.remark,
      })
    } else {
      res = await createUser({
        username: formData.username,
        displayName: formData.displayName,
        password: formData.password,
        role: formData.role,
        status: formData.status,
        email: formData.email,
        quota: formData.quota,
        group: formData.group || 'default',
        remark: formData.remark,
      })
    }
    if (!isApiSuccess(res)) {
      ElMessage.error(res.message || (isEdit.value ? '更新失败' : '创建失败'))
      return
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchUsers()
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    console.error(error)
  }
}

const handleDelete = async (row: User) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const res = await deleteUser(row.id)
    if (!isApiSuccess(res)) {
      ElMessage.error(res.message || '删除失败')
      return
    }
    ElMessage.success('删除成功')
    fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleEnable = async (row: User) => {
  try {
    const res = await manageUserStatus(row.id, 'enable')
    if (!isApiSuccess(res)) {
      ElMessage.error(res.message || '启用失败')
      return
    }
    ElMessage.success('启用成功')
    fetchUsers()
  } catch (error) {
    ElMessage.error('启用失败')
    console.error(error)
  }
}

const handleDisable = async (row: User) => {
  try {
    const res = await manageUserStatus(row.id, 'disable')
    if (!isApiSuccess(res)) {
      ElMessage.error(res.message || '禁用失败')
      return
    }
    ElMessage.success('禁用成功')
    fetchUsers()
  } catch (error) {
    ElMessage.error('禁用失败')
    console.error(error)
  }
}

const handlePromote = async (row: User) => {
  try {
    await ElMessageBox.confirm(`确定要将 ${row.username} 升级为管理员吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const res = await updateUser({
      id: row.id,
      role: USER_ROLE.ADMIN,
    })
    if (!isApiSuccess(res)) {
      ElMessage.error(res.message || '升级失败')
      return
    }
    ElMessage.success('升级成功')
    fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('升级失败')
      console.error(error)
    }
  }
}

const handleMore = async (command: string, row: User) => {
  switch (command) {
    case 'assignRoles':
      await handleAssignRoles(row)
      break
    case 'promote':
      await handlePromote(row)
      break
    case 'enable':
      await handleEnable(row)
      break
    case 'disable':
      await handleDisable(row)
      break
    case 'delete':
      await handleDelete(row)
      break
  }
}

const handleSelectionChange = (selection: User[]) => {
  selectedRows.value = selection
}

const clearSelection = () => {
  selectedRows.value = []
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.page = 1
  fetchUsers()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchUsers()
}

const getRoleTagType = (role: number) => {
  if (role === USER_ROLE.ROOT) return 'danger'
  if (role === USER_ROLE.ADMIN) return 'warning'
  return 'info'
}

const formatCurrency = (value: number) => {
  return formatYuanAmount(Number(value || 0))
}

const formatRawCurrency = (value: number) => {
  return formatRawYuanAmount(Number(value || 0))
}

const getQuotaTooltip = (row: User) => {
  return `${'已使用'}: ${formatRawCurrency(row.usedQuota || 0)} / ${'配额'}: ${formatRawCurrency(row.quota || 0)}`
}

const getQuotaPercentage = (row: User) => {
  const used = row.usedQuota || 0
  const total = row.quota
  if (total === 0) return 0
  return Math.min((used / total) * 100, 100)
}

const getQuotaColor = (row: User) => {
  const percentage = getQuotaPercentage(row)
  if (percentage > 90) return '#f56c6c'
  if (percentage > 70) return '#e6a23c'
  return '#67c23a'
}

const formatTimestamp = (timestamp: string) => {
  if (!timestamp) return '-'
  return new Date(timestamp).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

onMounted(() => {
  fetchUsers()
  fetchRoles()
})
</script>

<style scoped>
.users-container {
  padding: 20px;
  background: var(--panel-surface);
  border: 1px solid var(--panel-border);
  border-radius: 8px;
  min-height: 100%;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.search-box {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.table-section {
  margin-bottom: 20px;
  min-width: 0;
}

.table-section :deep(.el-table) {
  width: 100%;
}

.quota-display {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.quota-text {
  font-size: 13px;
}

.quota-text--hint {
  cursor: help;
}

.invite-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-info {
  font-size: 14px;
  color: var(--el-text-color-secondary);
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
  border: 1px solid var(--panel-border);
  background: var(--panel-surface);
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
  color: var(--el-text-color-primary);
}

.section-title-sub {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  border-color: var(--panel-border);
  color: var(--el-text-color-regular);
}

.cancel-btn:hover {
  border-color: var(--el-color-primary);
  color: var(--el-color-primary);
}

.submit-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border: none;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.table-actions .el-button + .el-button {
  margin-left: 0;
}

.more-action-button {
  padding-inline: 4px;
}

@media (max-width: 768px) {
  .users-container {
    padding: 16px;
  }

  .content-header,
  .header-right,
  .search-box,
  .pagination-container {
    align-items: flex-start;
    flex-direction: column;
  }

  .search-box,
  .search-box :deep(.el-input),
  .header-right > .el-button {
    width: 100%;
  }

  .pagination-container {
    gap: 12px;
  }
}
</style>
