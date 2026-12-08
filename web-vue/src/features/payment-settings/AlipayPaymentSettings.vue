<template>
  <div class="alipay-payment-settings">
    <el-form label-width="180px" label-position="right">
      <el-form-item label="appId" required>
        <el-input v-model="settings.appId" :placeholder="'请输入支付宝应用 appId'" />
      </el-form-item>
      <el-form-item label="certPath" required>
        <el-input v-model="settings.certPath" :placeholder="'请输入应用证书路径'" />
      </el-form-item>
      <el-form-item label="alipayPublicCertPath" required>
        <el-input v-model="settings.alipayPublicCertPath" :placeholder="'请输入支付宝公钥证书路径'" />
      </el-form-item>
      <el-form-item label="privateKey" required>
        <el-input
          v-model="settings.privateKey"
          type="password"
          show-password
          :placeholder="'请输入应用私钥'"
        />
      </el-form-item>
      <el-form-item label="rootCertPath" required>
        <el-input v-model="settings.rootCertPath" :placeholder="'请输入支付宝根证书路径'" />
      </el-form-item>
      <el-form-item label="callbackUrl">
        <el-input v-model="settings.callbackUrl" :placeholder="'请输入支付回调地址'" />
      </el-form-item>
      <div class="action-buttons">
        <el-button type="primary" :loading="loading" @click="handleSave">{{ '保存' }}</el-button>
        <el-button @click="handleReset">{{ '重置' }}</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getSettingByKey, batchUpdateSettings } from './api'
import type { AlipayPaymentSettings as AlipayPaymentSettingsType } from './types'
import { isApiSuccess } from '@/utils/axios'
const loading = ref(false)

const defaultSettings: AlipayPaymentSettingsType = {
  appId: '',
  privateKey: '',
  certPath: '',
  alipayPublicCertPath: '',
  rootCertPath: '',
  callbackUrl: '',
}

const settings = reactive<AlipayPaymentSettingsType>({ ...defaultSettings })
let originalData: AlipayPaymentSettingsType | null = null

const loadSettings = async () => {
  loading.value = true
  try {
    const res = await getSettingByKey('ALIPAY_PAYMENT')
    if (isApiSuccess(res) && res.data) {
      const value = JSON.parse(res.data.settingValue)
      Object.keys(defaultSettings).forEach((key) => {
        const typedKey = key as keyof AlipayPaymentSettingsType
        ;(settings[typedKey] as string) = value[typedKey] || ''
      })
      originalData = { ...settings }
    }
  } catch (error) {
    console.error('Failed to load alipay settings:', error)
    ElMessage.error('加载支付宝设置失败')
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  loading.value = true
  try {
    await batchUpdateSettings([
      { key: 'ALIPAY_PAYMENT', settingValue: JSON.stringify(settings) },
    ])
    originalData = { ...settings }
    ElMessage.success('支付宝设置保存成功')
  } catch (error) {
    console.error('Failed to save alipay settings:', error)
    ElMessage.error('保存失败')
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  if (originalData) {
    Object.assign(settings, originalData)
  }
}

onMounted(() => {
  loadSettings()
})

defineExpose({ loadSettings })
</script>

<style scoped>
.alipay-payment-settings {
  max-width: 800px;
  padding: 0 20px;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>
