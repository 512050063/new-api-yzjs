<template>
  <div class="api-docs-content">
    <div v-if="!page" class="empty-state">
      <el-empty description="请选择一个 API 接口查看文档" />
    </div>
    <div v-else class="content-wrapper">
      <div class="content-header">
        <h1>{{ page.title }}</h1>
        <div v-if="page.method" class="method-endpoint">
          <span class="method-badge" :class="'method-' + page.method.toLowerCase()">{{ page.method }}</span>
          <code class="endpoint-url">{{ page.endpoint }}</code>
        </div>
      </div>
      <div class="content-body" v-html="page.htmlContent"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { DocPage } from './docs-data'

interface Props {
  page: DocPage | null
}

defineProps<Props>()
</script>

<style scoped>
.api-docs-content {
  flex: 1;
  overflow-y: auto;
  padding: 40px;
  background: var(--el-bg-color-page);
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 400px;
}

.content-wrapper {
  max-width: 900px;
  margin: 0 auto;
}

.content-header {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.content-header h1 {
  margin: 0 0 16px 0;
  font-size: 32px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  line-height: 1.3;
}

.method-endpoint {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.method-badge {
  display: inline-block;
  padding: 4px 12px;
  font-size: 13px;
  font-weight: 600;
  border-radius: 4px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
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

.endpoint-url {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  color: var(--el-text-color-regular);
  background: var(--el-fill-color-light);
  padding: 6px 12px;
  border-radius: 4px;
  flex: 1;
  min-width: 0;
  overflow-x: auto;
  white-space: nowrap;
}

.content-body {
  font-size: 15px;
  line-height: 1.7;
  color: var(--el-text-color-primary);
}

:deep(.content-body h1) {
  font-size: 28px;
  font-weight: 600;
  margin: 32px 0 16px;
  color: var(--el-text-color-primary);
}

:deep(.content-body h2) {
  font-size: 22px;
  font-weight: 600;
  margin: 28px 0 14px;
  color: var(--el-text-color-primary);
  padding-bottom: 8px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

:deep(.content-body h3) {
  font-size: 18px;
  font-weight: 600;
  margin: 24px 0 12px;
  color: var(--el-text-color-primary);
}

:deep(.content-body p) {
  margin: 12px 0;
  color: var(--el-text-color-regular);
}

:deep(.content-body a) {
  color: var(--el-color-primary);
  text-decoration: none;
}

:deep(.content-body a:hover) {
  text-decoration: underline;
}

:deep(.content-body code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  background: var(--el-fill-color-light);
  padding: 2px 6px;
  border-radius: 3px;
  color: var(--el-color-danger);
}

:deep(.content-body pre) {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 16px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 16px 0;
  line-height: 1.5;
}

:deep(.content-body pre code) {
  background: transparent;
  padding: 0;
  color: #d4d4d4;
  font-size: 13px;
}

:deep(.content-body table) {
  width: 100%;
  border-collapse: collapse;
  margin: 16px 0;
  font-size: 14px;
}

:deep(.content-body table th) {
  background: var(--el-fill-color-light);
  font-weight: 600;
  text-align: left;
  padding: 10px 12px;
  border: 1px solid var(--el-border-color-lighter);
  color: var(--el-text-color-primary);
}

:deep(.content-body table td) {
  padding: 10px 12px;
  border: 1px solid var(--el-border-color-lighter);
  color: var(--el-text-color-regular);
}

:deep(.content-body table tr:nth-child(even)) {
  background: var(--el-fill-color-lighter);
}

:deep(.content-body ul),
:deep(.content-body ol) {
  margin: 12px 0;
  padding-left: 24px;
}

:deep(.content-body li) {
  margin: 6px 0;
  color: var(--el-text-color-regular);
}

:deep(.content-body .api-endpoint) {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 16px 0;
  flex-wrap: wrap;
}

:deep(.content-body .description) {
  font-size: 15px;
  color: var(--el-text-color-regular);
  margin: 12px 0;
}

:deep(.content-body .placeholder-note) {
  background: var(--el-color-info-light-9);
  border-left: 4px solid var(--el-color-info);
  padding: 12px 16px;
  margin: 16px 0;
  border-radius: 4px;
}

:deep(.content-body .placeholder-note p) {
  margin: 0;
  color: var(--el-text-color-secondary);
}

@media (max-width: 768px) {
  .api-docs-content {
    padding: 20px;
  }

  .content-header h1 {
    font-size: 24px;
  }

  .method-endpoint {
    flex-direction: column;
    align-items: flex-start;
  }

  .endpoint-url {
    width: 100%;
  }
}
</style>
