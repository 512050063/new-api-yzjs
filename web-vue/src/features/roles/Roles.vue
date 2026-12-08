<template>
  <div class="roles-container">
    <div class="content-header">
      <h1 class="page-title">{{ '角色管理' }}</h1>
      <div class="header-right">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '添加角色' }}
        </el-button>
      </div>
    </div>

    <div class="table-section">
      <el-table :data="roles" v-loading="loading" style="width: 100%" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" :label="'角色名称'" min-width="150" />
        <el-table-column prop="remark" :label="'备注'" min-width="200" />
        <el-table-column prop="dataScope" :label="'数据范围'" width="120">
          <template #default="{ row }">
            <span>{{ row.dataScope || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="'操作'" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">{{ '编辑' }}</el-button>
            <el-button type="primary" link size="small" @click="handleAssignMenus(row)">{{ '分配菜单' }}</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">{{ '删除' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '添加角色'" width="500px" :close-on-click-modal="false">
      <el-form :model="formData" label-width="100px">
        <el-form-item :label="'角色名称'" required>
          <el-input v-model="formData.name" :placeholder="'请输入角色名称'" />
        </el-form-item>
        <el-form-item :label="'备注'">
          <el-input v-model="formData.remark" type="textarea" :placeholder="'请输入备注'" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ '取消' }}</el-button>
        <el-button type="primary" @click="handleSave">{{ '保存' }}</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="menuDialogVisible" :title="'分配菜单'" width="700px" :close-on-click-modal="false">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        :props="treeProps"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        check-strictly
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">{{ '取消' }}</el-button>
        <el-button type="primary" @click="handleSaveMenus">{{ '保存' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAllRoles,
  getRoleById,
  createRole,
  updateRole,
  deleteRole,
  assignMenusToRole,
  getMenuIdsByRoleId,
} from './api'
import { getAllMenus } from '@/features/menus/api'
import type { Role } from './types'
import type { Menu } from '@/features/menus/types'

const loading = ref(false)
const roles = ref<Role[]>([])
const dialogVisible = ref(false)
const menuDialogVisible = ref(false)
const isEdit = ref(false)
const currentRoleId = ref<number | null>(null)
const checkedMenuIds = ref<number[]>([])
const menuTree = ref<Menu[]>([])
const menuTreeRef = ref()

const treeProps = {
  children: 'children',
  label: 'name',
}

const formData = reactive<Partial<Role>>({
  name: '',
  remark: '',
})

function buildMenuTree(menus: Menu[]): Menu[] {
  const map: Record<number, Menu> = {}
  const tree: Menu[] = []
  menus.forEach(menu => {
    map[menu.id] = { ...menu, children: [] }
  })
  menus.forEach(menu => {
    if (menu.pid === 0) {
      tree.push(map[menu.id])
    } else if (map[menu.pid]) {
      map[menu.pid].children!.push(map[menu.id])
    }
  })
  return tree
}

async function fetchRoles() {
  loading.value = true
  try {
    const res = await getAllRoles()
    if (res.data) {
      roles.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

async function fetchMenus() {
  try {
    const res = await getAllMenus()
    if (res.data) {
      menuTree.value = buildMenuTree(res.data)
    }
  } catch (error) {
    ElMessage.error('获取菜单列表失败')
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(formData, {
    name: '',
    remark: '',
  })
  dialogVisible.value = true
}

async function handleEdit(row: Role) {
  isEdit.value = true
  currentRoleId.value = row.id
  Object.assign(formData, {
    name: row.name,
    remark: row.remark,
  })
  dialogVisible.value = true
}

async function handleSave() {
  if (!formData.name) {
    ElMessage.warning('请输入角色名称')
    return
  }
  try {
    let res
    if (isEdit.value && currentRoleId.value) {
      res = await updateRole({ ...formData, id: currentRoleId.value } as Role)
    } else {
      res = await createRole(formData)
    }
    if (res.data) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchRoles()
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

async function handleDelete(row: Role) {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const res = await deleteRole(row.id)
    if (res.data) {
      ElMessage.success('删除成功')
      fetchRoles()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

async function handleAssignMenus(row: Role) {
  currentRoleId.value = row.id
  checkedMenuIds.value = []
  await fetchMenus()
  try {
    const res = await getMenuIdsByRoleId(row.id)
    if (res.data) {
      checkedMenuIds.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取角色菜单失败')
  }
  menuDialogVisible.value = true
}

async function handleSaveMenus() {
  if (!currentRoleId.value) return
  const checkedKeys = menuTreeRef.value?.getCheckedKeys(false) || []
  const halfCheckedKeys = menuTreeRef.value?.getHalfCheckedKeys() || []
  const allMenuIds = [...checkedKeys, ...halfCheckedKeys]
  try {
    const res = await assignMenusToRole(currentRoleId.value, allMenuIds)
    if (res.data) {
      ElMessage.success('菜单分配成功')
      menuDialogVisible.value = false
    }
  } catch (error) {
    ElMessage.error('菜单分配失败')
  }
}

onMounted(() => {
  fetchRoles()
})
</script>

<style scoped>
.roles-container {
  padding: 20px;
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
  font-weight: 600;
}

.header-right {
  display: flex;
  gap: 12px;
}

.table-section {
  background: white;
  border-radius: 8px;
  padding: 16px;
}
</style>
