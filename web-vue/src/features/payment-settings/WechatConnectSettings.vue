<template>
  <div class="wechat-connect-settings">
    <div class="cards-container">
      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon pc-icon">
            <el-icon :size="40"><Monitor /></el-icon>
          </div>
          <span class="card-title">{{ 'PC端' }}</span>
        </div>
        <div class="card-body">
          <div class="section-divider">
            <span class="divider-text">{{ '登录设置' }}</span>
          </div>
          <el-form label-width="100px" label-position="left">
            <el-form-item label="appId">
              <el-input v-model="pcSettings.appId" :placeholder="'请输入PC端 appId'" />
            </el-form-item>
            <el-form-item label="appSecret">
              <el-input
                v-model="pcSettings.appSecret"
                type="password"
                show-password
                :placeholder="'请输入PC端 appSecret'"
              />
            </el-form-item>
          </el-form>
          <div class="card-actions">
            <el-button type="primary" :loading="pcLoading" @click="savePC">{{ '保存设置' }}</el-button>
          </div>
        </div>
      </div>

      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon mobile-icon">
            <el-icon :size="40"><Cellphone /></el-icon>
          </div>
          <span class="card-title">{{ '移动端' }}</span>
        </div>
        <div class="card-body">
          <div class="section-divider">
            <span class="divider-text">{{ '登录设置' }}</span>
          </div>
          <el-form label-width="100px" label-position="left">
            <el-form-item label="appId">
              <el-input v-model="h5Settings.appId" :placeholder="'请输入移动端 appId'" />
            </el-form-item>
            <el-form-item label="appSecret">
              <el-input
                v-model="h5Settings.appSecret"
                type="password"
                show-password
                :placeholder="'请输入移动端 appSecret'"
              />
            </el-form-item>
          </el-form>
          <div class="card-actions">
            <el-button type="primary" :loading="h5Loading" @click="saveH5">{{ '保存设置' }}</el-button>
          </div>
        </div>
      </div>

      <div class="settings-card">
        <div class="card-header">
          <div class="card-icon mp-icon">
            <el-icon :size="40"><ChatDotRound /></el-icon>
          </div>
          <span class="card-title">{{ '小程序端' }}</span>
        </div>
        <div class="card-body">
          <div class="section-divider">
            <span class="divider-text">{{ '登录设置' }}</span>
          </div>
          <el-form label-width="100px" label-position="left">
            <el-form-item label="appId">
              <el-input v-model="mpSettings.appId" :placeholder="'请输入小程序端 appId'" />
            </el-form-item>
            <el-form-item label="appSecret">
              <el-input
                v-model="mpSettings.appSecret"
                type="password"
                show-password
                :placeholder="'请输入小程序端 appSecret'"
              />
            </el-form-item>
          </el-form>
          <div class="card-actions">
            <el-button type="primary" :loading="mpLoading" @click="saveMP">{{ '保存设置' }}</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Monitor, Cellphone, ChatDotRound } from '@element-plus/icons-vue'
import { getSettingByKey, batchUpdateSettings } from './api'
import type { WechatConnectItem } from './types'
import { isApiSuccess } from '@/utils/axios'
const pcLoading = ref(false)
const h5Loading = ref(false)
const mpLoading = ref(false)

const pcSettings = reactive<WechatConnectItem>({
  clientType: 'PC',
  appId: '',
  appSecret: '',
})

const h5Settings = reactive<WechatConnectItem>({
  clientType: 'H5',
  appId: '',
  appSecret: '',
})

const mpSettings = reactive<WechatConnectItem>({
  clientType: 'WECHAT_MP',
  appId: '',
  appSecret: '',
})

const loadSettings = async () => {
  try {
    const res = await getSettingByKey('WECHAT_CONNECT')
    if (isApiSuccess(res) && res.data) {
      const value = JSON.parse(res.data.settingValue)
      if (value.wechatConnectSettingItems && Array.isArray(value.wechatConnectSettingItems)) {
        for (const item of value.wechatConnectSettingItems) {
          if (item.clientType === 'PC') {
            Object.assign(pcSettings, item)
          } else if (item.clientType === 'H5') {
            Object.assign(h5Settings, item)
          } else if (item.clientType === 'WECHAT_MP') {
            Object.assign(mpSettings, item)
          }
        }
      }
    }
  } catch (error) {
    console.error('Failed to load wechat connect settings:', error)
  }
}

const buildPayload = () => {
  return JSON.stringify({
    wechatConnectSettingItems: [pcSettings, h5Settings, mpSettings],
  })
}

const savePC = async () => {
  pcLoading.value = true
  try {
    await batchUpdateSettings([{ key: 'WECHAT_CONNECT', settingValue: buildPayload() }])
    ElMessage.success('PC端设置保存成功')
  } catch (error) {
    console.error('Failed to save PC settings:', error)
    ElMessage.error('保存失败')
  } finally {
    pcLoading.value = false
  }
}

const saveH5 = async () => {
  h5Loading.value = true
  try {
    await batchUpdateSettings([{ key: 'WECHAT_CONNECT', settingValue: buildPayload() }])
    ElMessage.success('移动端设置保存成功')
  } catch (error) {
    console.error('Failed to save H5 settings:', error)
    ElMessage.error('保存失败')
  } finally {
    h5Loading.value = false
  }
}

const saveMP = async () => {
  mpLoading.value = true
  try {
    await batchUpdateSettings([{ key: 'WECHAT_CONNECT', settingValue: buildPayload() }])
    ElMessage.success('小程序端设置保存成功')
  } catch (error) {
    console.error('Failed to save MP settings:', error)
    ElMessage.error('保存失败')
  } finally {
    mpLoading.value = false
  }
}

onMounted(() => {
  loadSettings()
})

defineExpose({ loadSettings })
</script>

<style scoped>
.wechat-connect-settings {
  padding: 0;
}

.cards-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

@media (max-width: 1200px) {
  .cards-container {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .cards-container {
    grid-template-columns: 1fr;
  }
}

.settings-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 24px;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.card-icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.pc-icon {
  background: #409eff;
  color: #fff;
}

.mobile-icon {
  background: #e6a23c;
  color: #fff;
}

.mp-icon {
  background: #67c23a;
  color: #fff;
}

.card-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.card-body {
  flex: 1;
}

.section-divider {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.section-divider::before,
.section-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #ebeef5;
}

.divider-text {
  padding: 0 16px;
  font-size: 14px;
  color: #909399;
  white-space: nowrap;
}

.card-actions {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
