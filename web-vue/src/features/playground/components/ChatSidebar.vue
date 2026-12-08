<template>
  <div class="chat-sidebar">
    <div class="sidebar-header">
      <h3>会话列表</h3>
      <el-button type="primary" size="small" @click="handleCreateSession">
        <el-icon><Plus /></el-icon>
        新建对话
      </el-button>
    </div>

    <div class="session-list">
      <div
        v-for="session in sessions"
        :key="session.sessionId"
        :class="['session-item', { active: session.sessionId === currentSessionId }]"
        @click="handleSwitchSession(session.sessionId)"
      >
        <div class="session-info">
          <div class="session-title" v-if="editingSessionId !== session.sessionId">
            {{ session.title }}
          </div>
          <el-input
            v-else
            v-model="editingTitle"
            size="small"
            @keyup.enter="handleRenameSession"
            @blur="handleRenameSession"
            @click.stop
          />
          <div class="session-time">
            {{ formatTime(session.updatedAt) }}
          </div>
        </div>
        <div class="session-actions" v-if="editingSessionId !== session.sessionId">
          <el-button
            size="small"
            text
            @click.stop="startRename(session)"
          >
            <el-icon><Edit /></el-icon>
          </el-button>
          <el-button
            size="small"
            text
            type="danger"
            @click.stop="handleDeleteSession(session.sessionId)"
          >
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
      </div>

      <div v-if="sessions.length === 0" class="empty-state">
        <el-empty description="暂无会话" :image-size="80" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import type { ChatSession } from '../types'

interface Props {
  sessions: ChatSession[]
  currentSessionId: string | null
}

const props = defineProps<Props>()

const emit = defineEmits<{
  createSession: []
  switchSession: [sessionId: string]
  deleteSession: [sessionId: string]
  renameSession: [sessionId: string, title: string]
}>()

const editingSessionId = ref<string | null>(null)
const editingTitle = ref('')

function formatTime(timestamp: number): string {
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (days === 1) {
    return '昨天'
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

function handleCreateSession() {
  emit('createSession')
}

function handleSwitchSession(sessionId: string) {
  emit('switchSession', sessionId)
}

async function handleDeleteSession(sessionId: string) {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个会话吗？此操作不可恢复。',
      '删除确认',
      {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    emit('deleteSession', sessionId)
    ElMessage.success('会话已删除')
  } catch {
    // 用户取消
  }
}

function startRename(session: ChatSession) {
  editingSessionId.value = session.sessionId
  editingTitle.value = session.title
}

function handleRenameSession() {
  if (editingSessionId.value && editingTitle.value.trim()) {
    emit('renameSession', editingSessionId.value, editingTitle.value.trim())
    ElMessage.success('会话已重命名')
  }
  editingSessionId.value = null
  editingTitle.value = ''
}
</script>

<style scoped>
.chat-sidebar {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: var(--el-bg-color);
  border-right: 1px solid var(--el-border-color-light);
}

.sidebar-header {
  padding: 1rem;
  border-bottom: 1px solid var(--el-border-color-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 1rem;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
}

.session-item {
  padding: 0.75rem;
  margin-bottom: 0.5rem;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.session-item:hover {
  background: var(--el-fill-color-light);
  border-color: var(--el-border-color);
}

.session-item.active {
  background: var(--el-color-primary-light-9);
  border-color: var(--el-color-primary);
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-title {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--el-text-color-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 0.25rem;
}

.session-time {
  font-size: 0.75rem;
  color: var(--el-text-color-secondary);
}

.session-actions {
  display: flex;
  gap: 0.25rem;
  opacity: 0;
  transition: opacity 0.2s;
}

.session-item:hover .session-actions {
  opacity: 1;
}

.empty-state {
  padding: 2rem 1rem;
  text-align: center;
  color: var(--el-text-color-secondary);
}
</style>
