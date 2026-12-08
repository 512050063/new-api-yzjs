
<template>
  <el-alert
    :type="message.errorCode === 'model_price_error' ? 'warning' : 'error'"
    :title="message.errorCode === 'model_price_error' ? '模型价格未配置' : '错误'"
    :closable="false"
    class="mb-2"
  >
    <template #default>
      <div class="flex flex-col gap-2">
        <p>{{ errorContent }}</p>
        <el-button
          v-if="message.errorCode === 'model_price_error' && isAdmin"
          size="small"
          @click="goToSettings"
        >
          <el-icon><Tools /></el-icon>
          前往设置
        </el-button>
      </div>
    </template>
  </el-alert>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Tools } from '@element-plus/icons-vue'
import { MESSAGE_STATUS } from '../constants'
import type { Message } from '../types'

interface Props {
  message: Message
  class?: string
}

const props = defineProps<Props>()

const errorContent = computed(() => {
  return props.message.versions[0]?.content || '发生未知错误'
})

const isAdmin = computed(() => {
  try {
    const user = localStorage.getItem('user')
    if (user) {
      const parsed = JSON.parse(user)
      return parsed.role != null && parsed.role >= 10
    }
  } catch {
    // empty
  }
  return false
})

function goToSettings() {
  window.open('/app/channel-tiered-pricing', '_blank')
}
</script>

