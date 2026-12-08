<template>
  <el-card class="profile-security-card" shadow="hover">
    <template #header>
      <div class="card-header">
        <el-icon><Tools /></el-icon>
        <span>{{ '安全' }}</span>
        <span class="header-desc">{{ '管理您的安全设置和账户访问' }}</span>
      </div>
    </template>

    <div class="security-actions">
      <div class="security-action" @click="openPasswordDialog">
        <div class="action-icon">
          <el-icon><Lock /></el-icon>
        </div>
        <div class="action-content">
          <div class="action-title">{{ '修改密码' }}</div>
          <div class="action-desc">{{ '更新您的密码以保持账户安全' }}</div>
        </div>
        <el-icon class="action-arrow"><ArrowRight /></el-icon>
      </div>

      <div
        class="security-action danger"
        :class="{ disabled: isRootAccount }"
        @click="openDeleteDialog"
      >
        <div class="action-icon">
          <el-icon><Delete /></el-icon>
        </div>
        <div class="action-content">
          <div class="action-title">{{ '删除账户' }}</div>
          <div class="action-desc">
            {{ isRootAccount ? '超级管理员账号不能在个人设置中删除' : '删除后该账户将无法继续登录，请谨慎操作' }}
          </div>
        </div>
        <el-icon class="action-arrow"><ArrowRight /></el-icon>
      </div>
    </div>
  </el-card>

  <!-- Change Password Dialog -->
  <el-dialog v-model="passwordDialogVisible" :title="'修改密码'" width="400px">
    <el-form :model="passwordForm" label-width="80px">
      <el-form-item :label="'当前密码'">
        <el-input 
          v-model="passwordForm.currentPassword" 
          type="password" 
          show-password
          :placeholder="'请输入当前密码'"
        />
      </el-form-item>
      <el-form-item :label="'新密码'">
        <el-input 
          v-model="passwordForm.newPassword" 
          type="password" 
          show-password
          :placeholder="'请输入新密码'"
        />
      </el-form-item>
      <el-form-item :label="'确认密码'">
        <el-input 
          v-model="passwordForm.confirmPassword" 
          type="password" 
          show-password
          :placeholder="'请再次输入新密码'"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="passwordDialogVisible = false">{{ '取消' }}</el-button>
      <el-button type="primary" @click="handleChangePassword" :loading="changingPassword">
        {{ '确认修改' }}
      </el-button>
    </template>
  </el-dialog>

  <!-- Delete Account Dialog -->
  <el-dialog v-model="deleteDialogVisible" :title="'删除账户'" width="440px">
    <el-alert
      type="warning"
      :title="'删除账户会使当前账号无法继续登录。请确认后输入当前密码。'"
      :closable="false"
      show-icon
      class="delete-warning"
    />
    <el-form :model="deleteForm" label-width="96px">
      <el-form-item :label="'当前密码'">
        <el-input
          v-model="deleteForm.currentPassword"
          type="password"
          show-password
          :placeholder="'请输入当前密码以确认删除'"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="deleteDialogVisible = false">{{ '取消' }}</el-button>
      <el-button type="danger" @click="handleDeleteAccount" :loading="deletingAccount">
        {{ '确认删除账户' }}
      </el-button>
    </template>
  </el-dialog>

</template>

<script setup lang="ts">
import { computed, ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Tools, Lock, Delete, ArrowRight } from '@element-plus/icons-vue'
import type { UserProfile } from '../types'
import { changePassword, deleteUserAccount } from '../api'
import { isApiSuccess } from '@/utils/axios'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

interface Props {
  profile: UserProfile | null
  loading: boolean
}

const props = defineProps<Props>()
const authStore = useAuthStore()

const passwordDialogVisible = ref(false)
const deleteDialogVisible = ref(false)
const changingPassword = ref(false)
const deletingAccount = ref(false)

const isRootAccount = computed(() => (props.profile?.role ?? 0) >= 100)

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const deleteForm = reactive({
  currentPassword: '',
})

function openPasswordDialog() {
  passwordDialogVisible.value = true
}

function openDeleteDialog() {
  if (isRootAccount.value) {
    ElMessage.info('超级管理员账号不能在个人设置中删除')
    return
  }
  deleteForm.currentPassword = ''
  deleteDialogVisible.value = true
}

async function handleChangePassword() {
  if (!passwordForm.currentPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  changingPassword.value = true
  try {
    const response = await changePassword(passwordForm.currentPassword, passwordForm.newPassword)
    if (!isApiSuccess(response)) {
      ElMessage.error(response.message || '密码修改失败')
      return
    }
    ElMessage.success('密码修改成功')
    passwordDialogVisible.value = false
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    ElMessage.error('密码修改失败')
  } finally {
    changingPassword.value = false
  }
}

async function handleDeleteAccount() {
  if (!deleteForm.currentPassword) {
    ElMessage.warning('请输入当前密码')
    return
  }
  deletingAccount.value = true
  try {
    const response = await deleteUserAccount({ password: deleteForm.currentPassword })
    if (!isApiSuccess(response)) {
      ElMessage.error(response.message || '账户删除失败')
      return
    }
    ElMessage.success('账户已删除，请重新登录')
    deleteDialogVisible.value = false
    authStore.reset()
    router.push('/sign-in')
  } catch (error: any) {
    ElMessage.error(error?.response?.data?.message || '账户删除失败')
  } finally {
    deletingAccount.value = false
  }
}

</script>

<style scoped lang="scss">
.profile-security-card {
  border-radius: 12px;

  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #e5e7eb;
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;

  .el-icon {
    color: #667eea;
  }

  .header-desc {
    margin-left: auto;
    font-size: 14px;
    font-weight: 400;
    color: #6b7280;
  }
}

.security-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.security-action {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;

  &:hover {
    background: #f9fafb;
    border-color: #e5e7eb;
  }

  &.danger {
    .action-icon {
      background: #fef2f2;
      color: #dc2626;
    }

    .action-title {
      color: #dc2626;
    }

    &:hover {
      background: #fef2f2;
      border-color: #fecaca;
    }
  }

  &.disabled {
    cursor: not-allowed;
    opacity: 0.68;

    &:hover {
      background: #f9fafb;
      border-color: transparent;
    }
  }
}

.action-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 8px;
  background: #f3f4f6;
  color: #4b5563;

  .el-icon {
    font-size: 22px;
  }
}

.action-content {
  flex: 1;
}

.action-title {
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 13px;
  color: #6b7280;
}

.action-arrow {
  color: #9ca3af;
}

.delete-warning {
  margin-bottom: 16px;
}
</style>
