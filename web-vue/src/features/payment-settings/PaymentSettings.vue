<template>
  <div class="payment-settings-container">
    <div class="section-page-header">
      <div class="header-content">
        <h1 class="page-title">{{ '支付设置' }}</h1>
        <p class="page-description">{{ '管理微信登录、支付宝支付和微信支付相关配置' }}</p>
      </div>
    </div>

    <div class="tabs-container">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane :label="'微信设置'" name="wechat" />
        <el-tab-pane :label="'支付宝设置'" name="alipay" />
        <el-tab-pane :label="'微信支付配置'" name="wechat-payment" />
      </el-tabs>
    </div>

    <div class="content-section">
      <div v-if="activeTab === 'wechat'" class="section-content">
        <WechatConnectSettings ref="wechatRef" />
      </div>
      <div v-else-if="activeTab === 'alipay'" class="section-content">
        <AlipayPaymentSettings ref="alipayRef" />
      </div>
      <div v-else-if="activeTab === 'wechat-payment'" class="section-content">
        <WechatPaymentSettings ref="wechatPaymentRef" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import WechatConnectSettings from './WechatConnectSettings.vue'
import AlipayPaymentSettings from './AlipayPaymentSettings.vue'
import WechatPaymentSettings from './WechatPaymentSettings.vue'

const router = useRouter()
const route = useRoute()
const validTabs = ['wechat', 'alipay', 'wechat-payment']
const activeTab = ref('wechat')

const wechatRef = ref()
const alipayRef = ref()
const wechatPaymentRef = ref()

const parseTabFromRoute = () => {
  const tabFromRoute = route.params.tab as string
  if (tabFromRoute && validTabs.includes(tabFromRoute)) {
    return tabFromRoute
  }
  return 'wechat'
}

const handleTabChange = (tab: string) => {
  if (tab !== activeTab.value) {
    activeTab.value = tab
    router.push({
      path: `/app/payment-settings/${tab}`
    })
  }
}

const updateActiveTab = () => {
  const tab = parseTabFromRoute()
  if (tab !== activeTab.value) {
    activeTab.value = tab
  }
}

onMounted(() => {
  updateActiveTab()
})

watch(() => route.params.tab, () => {
  updateActiveTab()
}, { immediate: true })
</script>

<style scoped>
.payment-settings-container {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  min-height: 100%;
}

.section-page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.header-content {
  flex: 1;
  min-width: 250px;
}

.page-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-description {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.tabs-container {
  margin-bottom: 24px;
}

.content-section {
  min-height: 400px;
}

.section-content {
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
