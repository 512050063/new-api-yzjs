<template>
  <div class="media-preview">
    <!-- 图片预览 -->
    <template v-if="type === 'image'">
      <div class="image-container" @click="openImageModal">
        <img :src="url" :alt="alt" class="preview-image" />
        <div class="image-overlay">
          <el-icon><ZoomIn /></el-icon>
        </div>
      </div>

      <!-- 图片弹窗 -->
      <el-dialog
        v-model="imageModalVisible"
        :show-close="true"
        :close-on-click-modal="true"
        class="image-modal"
        width="90%"
      >
        <div class="modal-content">
          <img :src="url" :alt="alt" class="modal-image" />
          <div class="modal-actions">
            <el-button @click="zoomIn">
              <el-icon><ZoomIn /></el-icon>
              放大
            </el-button>
            <el-button @click="zoomOut">
              <el-icon><ZoomOut /></el-icon>
              缩小
            </el-button>
            <el-button @click="resetZoom">
              <el-icon><RefreshRight /></el-icon>
              重置
            </el-button>
            <el-button type="primary" @click="downloadImage">
              <el-icon><Download /></el-icon>
              下载
            </el-button>
          </div>
        </div>
      </el-dialog>
    </template>

    <!-- 视频预览 -->
    <template v-else-if="type === 'video'">
      <div class="video-container">
        <video
          ref="videoRef"
          :src="url"
          controls
          preload="metadata"
          class="preview-video"
          @error="handleVideoError"
        >
          您的浏览器不支持视频播放
        </video>
        <div v-if="videoError" class="video-error">
          <el-icon><Warning /></el-icon>
          <span>视频加载失败</span>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ZoomIn, ZoomOut, RefreshRight, Download, Warning } from '@element-plus/icons-vue'

interface Props {
  type: 'image' | 'video'
  url: string
  alt?: string
}

const props = withDefaults(defineProps<Props>(), {
  alt: '媒体文件'
})

const imageModalVisible = ref(false)
const imageScale = ref(1)
const videoError = ref(false)

function openImageModal() {
  imageModalVisible.value = true
  imageScale.value = 1
}

function zoomIn() {
  imageScale.value = Math.min(imageScale.value + 0.2, 3)
}

function zoomOut() {
  imageScale.value = Math.max(imageScale.value - 0.2, 0.5)
}

function resetZoom() {
  imageScale.value = 1
}

function downloadImage() {
  const link = document.createElement('a')
  link.href = props.url
  link.download = props.alt || 'image'
  link.click()
  ElMessage.success('开始下载')
}

function handleVideoError() {
  videoError.value = true
  ElMessage.error('视频加载失败')
}
</script>

<style scoped>
.media-preview {
  margin: 0.5em 0;
}

.image-container {
  position: relative;
  display: inline-block;
  cursor: pointer;
  max-width: 100%;
}

.preview-image {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
  display: block;
  transition: transform 0.2s;
}

.image-container:hover .preview-image {
  transform: scale(1.02);
}

.image-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.5);
  color: white;
  padding: 1em;
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.2s;
}

.image-container:hover .image-overlay {
  opacity: 1;
}

.image-modal :deep(.el-dialog__body) {
  padding: 0;
}

.modal-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1em;
  padding: 1em;
}

.modal-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
  transition: transform 0.3s;
}

.modal-actions {
  display: flex;
  gap: 0.5em;
  flex-wrap: wrap;
  justify-content: center;
}

.video-container {
  position: relative;
  max-width: 100%;
}

.preview-video {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
  display: block;
  background: #000;
}

.video-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 1em 2em;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 0.5em;
}
</style>
