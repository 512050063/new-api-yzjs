<template>
  <template v-for="item in items" :key="item.id">
    <!-- Leaf node -->
    <el-menu-item
      v-if="!item.children || item.children.length === 0"
      :index="item.slug || item.id"
      @click="handleLeafClick(item)"
    >
      <div class="menu-item-content">
        <span class="item-label">{{ item.label }}</span>
        <span
          v-if="item.slug && getMethodForSlug(item.slug)"
          class="method-badge"
          :class="'method-' + getMethodForSlug(item.slug)!.toLowerCase()"
        >
          {{ getMethodForSlug(item.slug) }}
        </span>
      </div>
    </el-menu-item>
    <!-- Parent node: recurse -->
    <el-sub-menu v-else :index="item.id">
      <template #title>
        <span>{{ item.label }}</span>
      </template>
      <sidebar-tree-items
        :items="item.children"
        :current-slug="currentSlug"
        @navigate="(slug: string) => emit('navigate', slug)"
      />
    </el-sub-menu>
  </template>
</template>

<script setup lang="ts">
import type { SidebarItem } from './sidebar-data'
import { docsData } from './docs-data'

defineOptions({
  name: 'SidebarTreeItems',
})

interface Props {
  items: SidebarItem[]
  currentSlug: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
  navigate: [slug: string]
}>()

function getMethodForSlug(slug: string): string | null {
  return docsData[slug]?.method ?? null
}

function handleLeafClick(item: SidebarItem) {
  if (item.slug) {
    emit('navigate', item.slug)
  }
}
</script>

<style scoped>
.menu-item-content {
  display: flex;
  align-items: center;
  gap: 6px;
  width: 100%;
  overflow: hidden;
}

.item-label {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.method-badge {
  display: inline-block;
  padding: 0 5px;
  font-size: 10px;
  font-weight: 600;
  line-height: 18px;
  border-radius: 3px;
  text-transform: uppercase;
  flex-shrink: 0;
}

.method-get {
  background-color: #e1f3d8;
  color: #67c23a;
}

.method-post {
  background-color: #d9ecff;
  color: #409eff;
}

.method-delete {
  background-color: #fde2e2;
  color: #f56c6c;
}

.method-put {
  background-color: #faecd8;
  color: #e6a23c;
}
</style>
