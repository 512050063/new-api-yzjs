<template>
  <div class="profile-page">
    <div class="profile-container">
      <ProfileHeader 
        :profile="profile" 
        :loading="loading"
      />
      
      <div class="profile-layout">
        <div class="profile-main">
          <ProfileSettingsCard 
            :profile="profile" 
            :loading="loading"
            @update="refreshProfile"
          />
          <ProfileSecurityCard 
            :profile="profile" 
            :loading="loading"
          />
          <SidebarModulesCard 
            v-if="canConfigureSidebar"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import ProfileHeader from './components/ProfileHeader.vue'

import ProfileSecurityCard from './components/ProfileSecurityCard.vue'
import { getUserProfile } from './api'
import type { UserProfile } from './types'

// State
const profile = ref<UserProfile | null>(null)
const loading = ref(true)
const canConfigureSidebar = ref(true)
// Load profile
async function loadProfile(silent = false) {
  try {
    if (!silent) {
      loading.value = true
    }
    const response = await getUserProfile()
    if (response.success && response.data) {
      profile.value = response.data
    }
  } catch (error) {
    if (!silent) {
      ElMessage.error('加载个人资料失败')
    }
    console.error('Failed to load profile:', error)
  } finally {
    if (!silent) {
      loading.value = false
    }
  }
}

// Refresh profile silently
async function refreshProfile() {
  await loadProfile(true)
}

// Initialize
onMounted(() => {
  loadProfile()
})
</script>

<style scoped lang="scss">
.profile-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 20% 0%, var(--panel-muted) 0, transparent 34%),
    var(--el-bg-color-page);
  padding: 24px;
}

.profile-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-layout {
  display: block;
}

.profile-main {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

@media (max-width: 768px) {
  .profile-page {
    padding: 16px;
  }
}
</style>
