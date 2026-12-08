<template>
  <div class="wechat-payment-settings">
    <el-form label-width="200px" label-position="right">
      <el-form-item :label="'Native支付应用ID'">
        <el-input v-model="settings.nativeAppId" :placeholder="'请输入 Native 支付应用ID'" />
      </el-form-item>
      <el-form-item :label="'小程序支付应用ID'">
        <el-input v-model="settings.mpAppId" :placeholder="'请输入小程序支付应用ID'" />
      </el-form-item>
      <el-form-item :label="'H5支付应用ID'">
        <el-input v-model="settings.h5AppId" :placeholder="'请输入 H5 支付应用ID'" />
      </el-form-item>
      <el-form-item :label="'APP支付应用ID'">
        <el-input v-model="settings.appAppId" :placeholder="'请输入 APP 支付应用ID'" />
      </el-form-item>
      <el-form-item :label="'商户号'" required>
        <el-input v-model="settings.mchId" :placeholder="'请输入商户号'" />
      </el-form-item>
      <el-form-item :label="'APIv3密钥'" required>
        <el-input
          v-model="settings.apiKey3"
          type="password"
          show-password
          :placeholder="'请输入 APIv3 密钥'"
        />
      </el-form-item>
      <el-form-item label="apiclient_cert_p12" required>
        <el-input v-model="settings.apiclient_cert_p12" :placeholder="'请输入 p12 证书路径'" />
      </el-form-item>
      <el-form-item label="apiclient_cert_pem" required>
        <el-input v-model="settings.apiclient_cert_pem" :placeholder="'请输入 pem 证书路径'" />
      </el-form-item>
      <el-form-item label="apiclient_key" required>
        <el-input
          v-model="settings.apiclient_key"
          type="password"
          show-password
          :placeholder="'请输入私钥路径'"
        />
      </el-form-item>
      <el-form-item :label="'API证书-证书序列号'" required>
        <el-input v-model="settings.serialNumber" :placeholder="'请输入证书序列号'" />
      </el-form-item>
      <el-form-item :label="'微信支付平台公钥'">
        <el-input
          v-model="settings.platformPublicKey"
          type="textarea"
          :rows="6"
          :placeholder="'请输入平台公钥 PEM 内容（支持 BEGIN CERTIFICATE 或 BEGIN PUBLIC KEY）'"
        />
      </el-form-item>
      <el-form-item :label="'支付回调域名'">
        <el-input v-model="settings.callbackUrl" :placeholder="'请输入支付回调域名'" />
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
import type { WechatPaymentSettings as WechatPaymentSettingsType } from './types'
import { isApiSuccess } from '@/utils/axios'
const loading = ref(false)

const defaultSettings: WechatPaymentSettingsType = {
  nativeAppId: '',
  jsapiAppId: '',
  mpAppId: '',
  h5AppId: '',
  appAppId: '',
  mchId: '',
  apiclient_key: '',
  apiclient_cert_pem: '',
  apiclient_cert_p12: '',
  serialNumber: '',
  apiKey3: '',
  platformPublicKey: '',
  callbackUrl: '',
}

const settings = reactive<WechatPaymentSettingsType>({ ...defaultSettings })
let originalData: WechatPaymentSettingsType | null = null

const loadSettings = async () => {
  loading.value = true
  try {
    const res = await getSettingByKey('WECHAT_PAYMENT')
    if (isApiSuccess(res) && res.data) {
      const value = JSON.parse(res.data.settingValue)
      Object.keys(defaultSettings).forEach((key) => {
        const typedKey = key as keyof WechatPaymentSettingsType
        ;(settings[typedKey] as string) = value[typedKey] || ''
      })
      originalData = { ...settings }
    }
  } catch (error) {
    console.error('Failed to load wechat payment settings:', error)
    ElMessage.error('加载微信支付设置失败')
  } finally {
    loading.value = false
  }
}

const handleSave = async () => {
  loading.value = true
  try {
    await batchUpdateSettings([
      { key: 'WECHAT_PAYMENT', settingValue: JSON.stringify(settings) },
    ])
    originalData = { ...settings }
    ElMessage.success('微信支付设置保存成功')
  } catch (error) {
    console.error('Failed to save wechat payment settings:', error)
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
.wechat-payment-settings {
  max-width: 800px;
  padding: 0 20px;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>
