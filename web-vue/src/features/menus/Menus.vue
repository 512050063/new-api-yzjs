<template>
  <div class="menus-container">
    <div class="content-header">
      <h1 class="page-title">{{ '菜单管理' }}</h1>
      <div class="header-right">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          {{ '添加菜单' }}
        </el-button>
      </div>
    </div>

    <div class="tree-section">
      <el-tree
        ref="treeRef"
        :data="menuTreeData"
        :props="treeProps"
        node-key="id"
        default-expand-all
        :expand-on-click-node="false"
        v-loading="loading"
      >
        <template #default="{ node, data }">
          <div class="tree-node">
            <div class="node-content">
              <el-icon v-if="data.icon" class="menu-icon">
                <component :is="getMenuIcon(data.icon)" />
              </el-icon>
              <el-icon v-else class="menu-icon">
                <Document />
              </el-icon>
              <span class="node-label">{{ node.label }}</span>
            </div>
            <div class="node-actions">
              <el-tag :type="getMenuTypeTag(data.type)" size="small" class="type-tag">
                {{ getMenuTypeName(data.type) }}
              </el-tag>
              <span class="sort-text" v-if="data.sort != null">排序: {{ data.sort }}</span>
              <el-button-group>
                <el-button type="primary" link size="small" @click="handleAddSubMenu(data)">
                  {{ '添加子菜单' }}
                </el-button>
                <el-button type="primary" link size="small" @click="handleEdit(data)">
                  {{ '编辑' }}
                </el-button>
                <el-button type="danger" link size="small" @click="handleDelete(data)">
                  {{ '删除' }}
                </el-button>
              </el-button-group>
            </div>
          </div>
        </template>
      </el-tree>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '添加菜单'" width="600px" :close-on-click-modal="false">
      <el-form :model="formData" label-width="100px">
        <el-form-item :label="'上级菜单'">
          <el-tree-select
            v-model="formData.pid"
            :data="menuTreeSelect"
            :props="treeProps"
            check-strictly
            :placeholder="'选择上级菜单'"
            clearable
            value-key="id"
          />
        </el-form-item>
        <el-form-item :label="'菜单名称'" required>
          <el-input v-model="formData.name" :placeholder="'请输入菜单名称'" />
        </el-form-item>
        <el-form-item :label="'路径'">
          <el-input v-model="formData.url" :placeholder="'请输入路径'" />
        </el-form-item>
        <el-form-item :label="'图标'">
          <el-input v-model="formData.icon" :placeholder="'请输入图标名称'" />
        </el-form-item>
        <el-form-item :label="'类型'">
          <el-select v-model="formData.type" :placeholder="'请选择类型'">
            <el-option :value="0" :label="'菜单'" />
            <el-option :value="1" :label="'按钮'" />
            <el-option :value="2" :label="'接口'" />
          </el-select>
        </el-form-item>
        <el-form-item :label="'排序'">
          <el-input-number v-model="formData.sort" :min="0" />
        </el-form-item>
        <el-form-item :label="'权限标识'">
          <el-input v-model="formData.authority" :placeholder="'请输入权限标识'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">{{ '取消' }}</el-button>
        <el-button type="primary" @click="handleSave">{{ '保存' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Document } from '@element-plus/icons-vue'
import { getAllMenus, createMenu, updateMenu, deleteMenu } from './api'
import type { Menu } from './types'
import { iconMap } from '@/components/icon-map'

const loading = ref(false)
const menus = ref<Menu[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentMenuId = ref<number | null>(null)
const treeRef = ref()

const treeProps = {
  children: 'children',
  label: 'name',
}

const formData = reactive<Partial<Menu>>({
  pid: 0,
  name: '',
  url: '',
  icon: '',
  type: 0,
  sort: 0,
  authority: '',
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

const menuTreeData = computed(() => {
  return buildMenuTree(menus.value)
})

const menuTreeSelect = computed(() => {
  const selectData = buildMenuTree(menus.value)
  const rootMenu: Menu = {
    id: 0,
    pid: 0,
    name: '顶级菜单',
    children: selectData,
  }
  return [rootMenu]
})

function getMenuIcon(iconName?: string) {
  if (!iconName) return Document
  const iconKey = iconName as keyof typeof iconMap
  return iconMap[iconKey] || Document
}

function getMenuTypeName(type?: number) {
  switch (type) {
    case 0: return '菜单'
    case 1: return '按钮'
    case 2: return '接口'
    default: return '菜单'
  }
}

function getMenuTypeTag(type?: number) {
  switch (type) {
    case 0: return ''
    case 1: return 'success'
    case 2: return 'info'
    default: return ''
  }
}

async function fetchMenus() {
  loading.value = true
  try {
    const res = await getAllMenus()
    if (res.data) {
      menus.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取菜单列表失败')
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(formData, {
    pid: 0,
    name: '',
    url: '',
    icon: '',
    type: 0,
    sort: 0,
    authority: '',
  })
  dialogVisible.value = true
}

function handleAddSubMenu(row: Menu) {
  isEdit.value = false
  Object.assign(formData, {
    pid: row.id,
    name: '',
    url: '',
    icon: '',
    type: 0,
    sort: 0,
    authority: '',
  })
  dialogVisible.value = true
}

async function handleEdit(row: Menu) {
  isEdit.value = true
  currentMenuId.value = row.id
  Object.assign(formData, {
    pid: row.pid,
    name: row.name,
    url: row.url,
    icon: row.icon,
    type: row.type,
    sort: row.sort,
    authority: row.authority,
  })
  dialogVisible.value = true
}

async function handleSave() {
  if (!formData.name) {
    ElMessage.warning('请输入菜单名称')
    return
  }
  try {
    let res
    if (isEdit.value && currentMenuId.value) {
      res = await updateMenu({ ...formData, id: currentMenuId.value } as Menu)
    } else {
      res = await createMenu(formData)
    }
    if (res.data) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      fetchMenus()
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

async function handleDelete(row: Menu) {
  try {
    await ElMessageBox.confirm('确定要删除该菜单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const res = await deleteMenu(row.id)
    if (res.data) {
      ElMessage.success('删除成功')
      fetchMenus()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  fetchMenus()
})
</script>

<style scoped>
.menus-container {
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

.tree-section {
  background: var(--panel-surface);
  border-radius: 8px;
  padding: 20px;
}

.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 4px 0;
}

.node-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.menu-icon {
  font-size: 18px;
  color: var(--home-muted);
}

.node-label {
  font-size: 14px;
  color: var(--home-text);
}

.node-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.type-tag {
  margin-right: 8px;
}

.sort-text {
  font-size: 12px;
  color: var(--home-muted);
  margin-right: 8px;
}
</style>
