
<template>
  <div class="task-logs-container">
    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item :label="'时间范围'">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            :range-separator="'至'"
            :start-placeholder="'开始时间'"
            :end-placeholder="'结束时间'"
            :shortcuts="timeShortcuts"
            @change="handleSearch"
          />
        </el-form-item>
        <el-form-item :label="'任务ID'">
          <el-input
            v-model="filters.task_id"
            :placeholder="'任务ID'"
            clearable
            style="width: 200px"
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item :label="'渠道ID'" v-if="isAdmin">
          <el-input
            v-model="filters.channel_id"
            :placeholder="'渠道ID'"
            clearable
            style="width: 140px"
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">
            <el-icon><Search /></el-icon>
            {{ '搜索' }}
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            {{ '重置' }}
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 日志表格 -->
    <el-card class="table-card">
      <el-table
        :data="logs"
        v-loading="loading"
        style="width: 100%"
        stripe
      >
        <el-table-column :label="'提交时间'" width="160">
          <template #default="{ row }">
            <div class="time-cell">
              <span class="time-text">{{ formatTimestamp(row.submit_time) }}</span>
              <span v-if="row.finish_time" class="finish-time">
                {{ formatTimestamp(row.finish_time) }}
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column v-if="isAdmin" :label="'用户'" width="130">
          <template #default="{ row }">
            <div class="user-cell" v-if="row.username">
              <el-avatar :size="24" class="user-avatar">
                {{ (row.username || '?')[0]?.toUpperCase() }}
              </el-avatar>
              <span class="username">{{ row.username }}</span>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column :label="'任务ID'" min-width="200">
          <template #default="{ row }">
            <div class="task-id-cell">
              <el-tag size="small" type="info" class="task-id-tag">
                {{ row.task_id }}
              </el-tag>
              <div class="task-meta">
                <span class="platform-text">{{ getPlatformLabel(row.platform) }}</span>
                <span class="separator">·</span>
                <span class="action-text">{{ getActionLabel(row.action) }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column :label="'时长'" width="100">
          <template #default="{ row }">
            <span v-if="row.submit_time && row.finish_time" class="duration">
              {{ formatDuration(row.submit_time, row.finish_time) }}
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" :label="'状态'" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column :label="'进度'" width="120">
          <template #default="{ row }">
            <div v-if="row.progress" class="progress-cell">
              <el-progress
                :percentage="parseProgress(row.progress)"
                :color="getProgressColor(row.status)"
                :stroke-width="8"
              />
              <span v-if="row.progress_message_en" class="progress-message">
                {{ row.progress_message_en }}
              </span>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <el-table-column v-if="isAdmin" :label="'渠道'" width="80">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.channel_id }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column :label="'详情'" min-width="150">
          <template #default="{ row }">
            <div class="details-cell">
              <div v-if="hasAudioPreview(row)" class="preview-action">
                <el-button link type="primary" @click="showAudioPreview(row)" size="small">
                  <el-icon><Microphone /></el-icon>
                  {{ '音频预览' }}
                </el-button>
              </div>
              <div v-else-if="hasVideoPreview(row)" class="preview-action">
                <el-button link type="primary" @click="showVideoPreview(row)" size="small">
                  <el-icon><VideoCamera /></el-icon>
                  {{ '视频预览' }}
                </el-button>
              </div>
              <div v-else-if="row.fail_reason" class="fail-reason-action">
                <el-button link type="danger" @click="showFailReason(row)" size="small">
                  <el-icon><CircleClose /></el-icon>
                  <span class="fail-text">{{ truncateFailReason(row.fail_reason) }}</span>
                </el-button>
              </div>
              <el-button link type="info" @click="showDetailsDialog(row)" size="small">
                <el-icon><Document /></el-icon>
                {{ '详情' }}
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="pageSizeOptions"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailsDialogVisible"
      :title="'任务日志详情'"
      width="800px"
      destroy-on-close
    >
      <div v-if="selectedLog" class="details-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ selectedLog.id }}</el-descriptions-item>
          <el-descriptions-item :label="'提交时间'">{{ formatTimestamp(selectedLog.submit_time) }}</el-descriptions-item>
          <el-descriptions-item :label="'完成时间'">{{ selectedLog.finish_time ? formatTimestamp(selectedLog.finish_time) : '-' }}</el-descriptions-item>
          <el-descriptions-item :label="'平台'">{{ getPlatformLabel(selectedLog.platform) }}</el-descriptions-item>
          <el-descriptions-item :label="'操作'">{{ getActionLabel(selectedLog.action) }}</el-descriptions-item>
          <el-descriptions-item :label="'状态'">{{ getStatusLabel(selectedLog.status) }}</el-descriptions-item>
          <el-descriptions-item :label="'任务ID'" :span="2">{{ selectedLog.task_id }}</el-descriptions-item>
          <el-descriptions-item v-if="isAdmin" :label="'用户'">{{ selectedLog.username || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="isAdmin" :label="'渠道ID'">{{ selectedLog.channel_id }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div v-if="selectedLog.fail_reason" class="fail-reason-section">
          <h4>{{ '错误信息' }}</h4>
          <pre class="fail-reason-text">{{ selectedLog.fail_reason }}</pre>
        </div>

        <div class="other-data-section">
          <h4>{{ '任务数据' }}</h4>
          <pre class="other-data-json">{{ formatTaskData(selectedLog.data) }}</pre>
        </div>
      </div>
    </el-dialog>

    <!-- 音频预览对话框 -->
    <el-dialog
      v-model="audioPreviewVisible"
      :title="'音频预览'"
      width="600px"
      destroy-on-close
    >
      <div v-if="audioClips.length > 0" class="audio-preview-content">
        <div v-for="(clip, index) in audioClips" :key="index" class="audio-item">
          <p class="audio-label">音频 {{ index + 1 }}</p>
          <audio controls :src="clip.audio_url" class="audio-player" />
        </div>
      </div>
      <div v-else class="empty-preview">
        <el-empty :description="'暂无音频'" />
      </div>
    </el-dialog>

    <!-- 视频预览对话框 -->
    <el-dialog
      v-model="videoPreviewVisible"
      :title="'视频预览'"
      width="800px"
      destroy-on-close
    >
      <div v-if="videoUrl" class="video-preview-content">
        <video controls :src="videoUrl" class="video-player" />
      </div>
    </el-dialog>

    <!-- 错误信息对话框 -->
    <el-dialog
      v-model="failReasonVisible"
      :title="'错误信息'"
      width="600px"
      destroy-on-close
    >
      <div v-if="selectedFailReason" class="fail-reason-content">
        <pre class="fail-reason-text">{{ selectedFailReason }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import {
  Search,
  Refresh,
  Document,
  CircleClose,
  Microphone,
  VideoCamera,
} from '@element-plus/icons-vue'
import {
  getUserTaskLogs,
  getAllTaskLogs,
} from './api'
import {
  TASK_ACTION_MAPPINGS,
  TASK_STATUS_MAPPINGS,
  TASK_PLATFORM_MAPPINGS,
  TASK_STATUS,
  TASK_ACTIONS,
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  TIME_RANGE_PRESETS,
} from './constants'
import type { TaskLog } from './types'
import { formatDateTimeForApi } from '@/utils/format'
const authStore = useAuthStore()

// 状态管理
const loading = ref(false)
const logs = ref<TaskLog[]>([])
const isAdmin = computed(() => (authStore.user?.role ?? 0) >= 10)
const selectedLog = ref<TaskLog | null>(null)
const detailsDialogVisible = ref(false)
const audioPreviewVisible = ref(false)
const videoPreviewVisible = ref(false)
const failReasonVisible = ref(false)
const audioClips = ref<any[]>([])
const videoUrl = ref<string>('')
const selectedFailReason = ref<string>('')

// 筛选
const filters = reactive({
  task_id: '',
  channel_id: '',
})

// 日期范围
const dateRange = ref<[Date, Date] | null>(null)

// 分页
const pagination = reactive({
  page: 1,
  pageSize: DEFAULT_PAGE_SIZE,
  total: 0,
})

// 时间快捷选项
const timeShortcuts = computed(() => TIME_RANGE_PRESETS.map(preset => ({
  text: getTimePresetLabel(preset.days),
  value: () => {
    const now = Date.now()
    const start = now - preset.days * 24 * 60 * 60 * 1000
    return [new Date(start), new Date(now)]
  },
})))

// 计算属性
const pageSizeOptions = PAGE_SIZE_OPTIONS

function getTimePresetLabel(days: number): string {
  if (days === 1) return '24小时'
  if (days === 7) return '7天'
  if (days === 14) return '14天'
  if (days === 30) return '30天'
  return `${days}d`
}

// 辅助函数
function formatTimestamp(timestamp: string | undefined) {
  if (!timestamp) return '-'
  return new Date(timestamp).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

function getPlatformLabel(platform: string | undefined) {
  if (!platform) return '未知'
  const mapping = TASK_PLATFORM_MAPPINGS[platform]
  return mapping?.label || platform
}

function getPlatformColor(platform: string | undefined) {
  if (!platform) return 'info'
  const mapping = TASK_PLATFORM_MAPPINGS[platform]
  return mapping?.color || 'info'
}

const TASK_ACTION_LABEL_MAP: Record<string, string> = {
  MUSIC: '生成音乐',
  LYRICS: '生成歌词',
  generate: '图生视频',
  textGenerate: '文生视频',
  firstTailGenerate: '首尾生视频',
  referenceGenerate: '参照生视频',
  remixGenerate: '视频 Remix',
}

function getActionLabel(action: string | undefined) {
  if (!action) return '未知'
  return TASK_ACTION_LABEL_MAP[action] ?? action
}

function getActionColor(action: string | undefined) {
  if (!action) return 'info'
  const mapping = TASK_ACTION_MAPPINGS[action]
  return mapping?.color || 'info'
}

const TASK_STATUS_LABEL_MAP: Record<string, string> = {
  SUCCESS: '成功',
  NOT_START: '未启动',
  SUBMITTED: '已提交',
  IN_PROGRESS: '处理中',
  FAILURE: '失败',
  QUEUED: '排队中',
  UNKNOWN: '未知',
}

function getStatusLabel(status: string | undefined) {
  if (!status) return '未知'
  return TASK_STATUS_LABEL_MAP[status] ?? status
}

function getStatusColor(status: string | undefined) {
  if (!status) return 'info'
  const mapping = TASK_STATUS_MAPPINGS[status]
  return mapping?.color || 'info'
}

function getProgressColor(status: string | undefined) {
  const color = getStatusColor(status)
  const colorMap: Record<string, string> = {
    success: '#67c23a',
    warning: '#e6a23c',
    danger: '#f56c6c',
    info: '#909399',
    primary: '#409eff',
  }
  return colorMap[color] || '#409eff'
}

function parseProgress(progress: string | undefined): number {
  if (!progress) return 0
  const match = progress.match(/(\d+)/)
  if (match) return Math.min(100, Math.max(0, parseInt(match[1])))
  return 0
}

function formatDuration(start: number, end: number) {
  const seconds = end - start
  if (seconds < 0) return '-'
  if (seconds < 60) return `${seconds}s`
  if (seconds < 3600) {
    const mins = Math.floor(seconds / 60)
    const secs = seconds % 60
    return `${mins}m ${secs}s`
  }
  const hours = Math.floor(seconds / 3600)
  const mins = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  return `${hours}h ${mins}m ${secs}s`
}

function parseTaskData(data: string | undefined): any[] {
  if (!data) return []
  try {
    const parsed = JSON.parse(data)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function formatTaskData(data: string | undefined) {
  if (!data) return '{}'
  try {
    const parsed = JSON.parse(data)
    return JSON.stringify(parsed, null, 2)
  } catch {
    return data
  }
}

function truncateFailReason(reason: string, maxLen: number = 20) {
  if (!reason) return ''
  return reason.length > maxLen ? reason.substring(0, maxLen) + '...' : reason
}

function hasAudioPreview(log: TaskLog): boolean {
  if (log.platform !== 'suno' || log.status !== TASK_STATUS.SUCCESS) return false
  const clips = parseTaskData(log.data)
  return clips.some((clip: any) => clip?.audio_url)
}

function hasVideoPreview(log: TaskLog): boolean {
  if (log.status !== TASK_STATUS.SUCCESS) return false
  // 检查是否为视频任务
  const isVideoTask = [
    TASK_ACTIONS.GENERATE,
    TASK_ACTIONS.TEXT_GENERATE,
    TASK_ACTIONS.FIRST_TAIL_GENERATE,
    TASK_ACTIONS.REFERENCE_GENERATE,
    TASK_ACTIONS.REMIX_GENERATE,
  ].includes(log.action as any)
  // 检查 fail_reason 是否为 URL
  return isVideoTask && !!log.fail_reason?.startsWith('http')
}

// 数据获取
async function fetchLogs() {
  loading.value = true
  try {
    const params = {
      p: pagination.page,
      page_size: pagination.pageSize,
      task_id: filters.task_id || undefined,
      channel_id: filters.channel_id || undefined,
      start_timestamp: formatDateTimeForApi(dateRange.value?.[0]),
      end_timestamp: formatDateTimeForApi(dateRange.value?.[1]),
    }

    const result = isAdmin.value ? await getAllTaskLogs(params) : await getUserTaskLogs(params)
    if (result.success && result.data) {
      logs.value = result.data.items || []
      pagination.total = result.data.total || 0
    } else {
      ElMessage.error(result.message || '获取任务日志失败')
    }
  } catch (error) {
    ElMessage.error('获取任务日志失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 事件处理
function handleSearch() {
  pagination.page = 1
  fetchLogs()
}

function handleReset() {
  Object.assign(filters, {
    task_id: '',
    channel_id: '',
  })
  const now = new Date()
  const yesterday = new Date(now.getTime() - 24 * 60 * 60 * 1000)
  dateRange.value = [yesterday, now]
  pagination.page = 1
  fetchLogs()
}

function handleSizeChange(size: number) {
  pagination.pageSize = size
  pagination.page = 1
  fetchLogs()
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchLogs()
}

function showDetailsDialog(log: TaskLog) {
  selectedLog.value = log
  detailsDialogVisible.value = true
}

function showAudioPreview(log: TaskLog) {
  const clips = parseTaskData(log.data)
  audioClips.value = clips.filter((clip: any) => clip?.audio_url)
  audioPreviewVisible.value = true
}

function showVideoPreview(log: TaskLog) {
  if (log.fail_reason?.startsWith('http')) {
    // 如果 fail_reason 是 URL，直接使用它
    videoUrl.value = log.fail_reason
  } else {
    // 否则使用任务 ID 构建 URL
    videoUrl.value = `/v1/videos/${log.task_id}/content`
  }
  videoPreviewVisible.value = true
}

function showFailReason(log: TaskLog) {
  selectedFailReason.value = log.fail_reason || ''
  failReasonVisible.value = true
}

// 初始化
onMounted(() => {
  // 设置默认时间范围为过去24小时
  const now = Date.now()
  dateRange.value = [now - 24 * 60 * 60 * 1000, now]
  fetchLogs()
})
</script>

<style scoped>
.task-logs-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-card {
  padding: 20px;
}

.filter-form {
  margin: 0;
}

.table-card {
  padding: 20px;
}

.time-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.time-text {
  font-family: monospace;
  font-size: 13px;
  color: #303133;
}

.finish-time {
  font-family: monospace;
  font-size: 12px;
  color: #909399;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  background-color: #409eff;
  color: white;
}

.username {
  font-size: 14px;
}

.task-id-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.task-id-tag {
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.platform-text,
.action-text {
  font-size: 12px;
}

.separator {
  opacity: 0.5;
}

.progress-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.progress-message {
  font-size: 11px;
  color: #909399;
}

.duration {
  font-family: monospace;
  font-size: 13px;
}

.details-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-start;
}

.preview-action,
.fail-reason-action {
  width: 100%;
}

.fail-text {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: inline-block;
  vertical-align: middle;
}

.text-muted {
  color: #c0c4cc;
  font-size: 13px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.details-content {
  padding: 10px 0;
}

.fail-reason-section {
  margin-bottom: 16px;
}

.fail-reason-section h4,
.other-data-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #606266;
}

.fail-reason-text,
.other-data-json {
  background-color: #fef0f0;
  border: 1px solid #fbc4c4;
  padding: 12px;
  border-radius: 4px;
  font-size: 12px;
  max-height: 300px;
  overflow-y: auto;
  margin: 0;
  white-space: pre-wrap;
}

.other-data-json {
  background-color: #f5f7fa;
  border-color: #e4e7ed;
}

.audio-preview-content,
.video-preview-content {
  padding: 20px 0;
}

.audio-item {
  margin-bottom: 20px;
}

.audio-label {
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.audio-player,
.video-player {
  width: 100%;
}

.empty-preview {
  padding: 40px 0;
}
</style>
