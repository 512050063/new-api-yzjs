<template>
  <section class="cta-section">
    <div class="cta-container">
      <div class="cta-content">
        <h2>准备开始了吗？</h2>
        <p>立即体验强大的 AI Gateway 功能</p>
        <el-button type="primary" size="large" @click="handleCTA">
          {{ isAuthenticated ? '进入控制台' : '免费注册' }}
        </el-button>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const props = defineProps<{
  isAuthenticated: boolean
}>()

const router = useRouter()
const authStore = useAuthStore()

const handleCTA = () => {
  if (props.isAuthenticated) {
    router.push('/app/dashboard')
  } else {
    router.push('/sign-up')
  }
}
</script>

<style scoped>
.cta-section {
  padding: 6rem 2rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.cta-container {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

.cta-content h2 {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 1rem;
}

.cta-content p {
  font-size: 1.25rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.cta-content .el-button {
  padding: 1rem 3rem;
  font-size: 1.125rem;
  background: white;
  color: #667eea;
  border: none;
}

.cta-content .el-button:hover {
  background: #f1f5f9;
  color: #5a67d8;
}
</style>
