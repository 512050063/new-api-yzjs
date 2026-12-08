import fs from 'node:fs'
import path from 'node:path'

const root = process.cwd()

function read(file) {
  return fs.readFileSync(path.join(root, file), 'utf8')
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message)
  }
}

const packageJson = JSON.parse(read('package.json'))
const mainTs = read('src/main.ts')
const appVue = read('src/App.vue')
const localeStore = read('src/stores/locale.ts')
const localeIndex = read('src/locales/index.ts')
const languageCard = read('src/features/profile/components/LanguagePreferencesCard.vue')

const profileApi = read('src/features/profile/api.ts')
const zh = read('src/locales/zh-CN.ts')
const en = read('src/locales/en-US.ts')
const dashboard = read('src/features/dashboard/Dashboard.vue')
const adminOverview = read('src/features/dashboard/AdminOverview.vue')
const adminModels = read('src/features/dashboard/AdminModelsAnalysis.vue')
const adminUsers = read('src/features/dashboard/AdminUserAnalysis.vue')
const adminMetricCards = read('src/features/dashboard/components/admin/AdminMetricCards.vue')
const adminModelMetricCards = read('src/features/dashboard/components/admin/AdminModelMetricCards.vue')
const adminUserMetricCards = read('src/features/dashboard/components/admin/AdminUserMetricCards.vue')
const adminSectionTable = read('src/features/dashboard/components/admin/AdminSectionTable.vue')
const adminDetailModal = read('src/features/dashboard/components/admin/AdminDetailModal.vue')
const overview = read('src/features/dashboard/Overview.vue')
const modelsAnalysis = read('src/features/dashboard/ModelsAnalysis.vue')
const userAnalysis = read('src/features/dashboard/UserAnalysis.vue')
const selfMetricCards = read('src/features/dashboard/components/overview/MetricCards.vue')
const selfModelDistribution = read('src/features/dashboard/components/overview/ModelDistribution.vue')
const selfTokenTrend = read('src/features/dashboard/components/overview/TokenTrend.vue')
const selfRecentUsage = read('src/features/dashboard/components/overview/RecentUsage.vue')
const selfQuickActions = read('src/features/dashboard/components/overview/QuickActions.vue')
const modelFilters = read('src/features/dashboard/components/models/ModelFilters.vue')
const modelStatCards = read('src/features/dashboard/components/models/ModelStatCards.vue')
const modelTrendChart = read('src/features/dashboard/components/models/ModelTrendChart.vue')
const modelDistributionChart = read('src/features/dashboard/components/models/ModelDistributionChart.vue')
const modelDetailTable = read('src/features/dashboard/components/models/ModelDetailTable.vue')
const selfSummaryCards = read('src/features/dashboard/components/users/SelfSummaryCards.vue')
const activityTrend = read('src/features/dashboard/components/users/ActivityTrend.vue')
const modelPreference = read('src/features/dashboard/components/users/ModelPreference.vue')
const usageInsights = read('src/features/dashboard/components/users/UsageInsights.vue')
const keys = read('src/features/keys/Keys.vue')
const commonLogs = read('src/features/usage-logs/Common.vue')
const taskLogs = read('src/features/usage-logs/Task.vue')
const publicHeader = read('src/components/layout/PublicHeader.vue')
const usersPage = read('src/features/users/Users.vue')
const twoFA = read('src/features/auth/TwoFA.vue')
const resetPasswordConfirm = read('src/features/auth/ResetPasswordConfirm.vue')
const home = read('src/features/home/Home.vue')
const heroSection = read('src/features/home/components/HeroSection.vue')
const heroEndpointBar = read('src/features/home/components/HeroEndpointBar.vue')
const privacyPolicy = read('src/features/legal/PrivacyPolicy.vue')
const userAgreement = read('src/features/legal/UserAgreement.vue')
const pricingPage = read('src/features/pricing/Pricing.vue')
const pricingSearchBar = read('src/features/pricing/components/SearchBar.vue')
const pricingSidebar = read('src/features/pricing/components/PricingSidebar.vue')
const pricingToolbar = read('src/features/pricing/components/PricingToolbar.vue')
const pricingModelCard = read('src/features/pricing/components/ModelCard.vue')
const pricingModelCardGrid = read('src/features/pricing/components/ModelCardGrid.vue')
const pricingTable = read('src/features/pricing/components/PricingTable.vue')
const pricingEmptyState = read('src/features/pricing/components/EmptyState.vue')
const pricingModelDetails = read('src/features/pricing/components/ModelDetails.vue')
const pricingModelDetailsAutoGroupChain = read('src/features/pricing/components/ModelDetailsAutoGroupChain.vue')
const paymentSettings = read('src/features/payment-settings/PaymentSettings.vue')
const wechatConnectSettings = read('src/features/payment-settings/WechatConnectSettings.vue')
const alipayPaymentSettings = read('src/features/payment-settings/AlipayPaymentSettings.vue')
const wechatPaymentSettings = read('src/features/payment-settings/WechatPaymentSettings.vue')
const modelPricing = read('src/features/model-pricing/ModelPricing.vue')
const redemptionCodes = read('src/features/redemption-codes/RedemptionCodes.vue')
const channelsPage = read('src/features/channels/Channels.vue')
const modelsManagementPage = read('src/features/models/Models.vue')
const walletDialogFiles = [
  ['PaymentConfirmDialog.vue', read('src/features/wallet/components/dialogs/PaymentConfirmDialog.vue')],
  ['TransferDialog.vue', read('src/features/wallet/components/dialogs/TransferDialog.vue')],
  ['CreemConfirmDialog.vue', read('src/features/wallet/components/dialogs/CreemConfirmDialog.vue')],
  ['PaymentQrDialog.vue', read('src/features/wallet/components/dialogs/PaymentQrDialog.vue')],
  ['BillingHistoryDialog.vue', read('src/features/wallet/components/dialogs/BillingHistoryDialog.vue')],
]

assert(packageJson.dependencies?.['vue-i18n'], 'package.json must include vue-i18n')
assert(mainTs.includes("import { i18n } from '@/locales'"), 'main.ts must import i18n')
assert(mainTs.includes('app.use(i18n)'), 'main.ts must install i18n')
assert(appVue.includes('<el-config-provider :locale="localeStore.elementLocale">'), 'App.vue must provide reactive Element Plus locale')
assert(localeStore.includes("const STORAGE_KEY = 'app-locale'"), 'locale store must use app-locale storage key')
assert(localeStore.includes('toBackendLanguage'), 'locale store must expose backend language mapping')
assert(localeIndex.includes('createI18n'), 'locales/index.ts must create i18n instance')
assert(languageCard.includes('useLocaleStore'), 'LanguagePreferencesCard must use global locale store')
assert(languageCard.includes('toBackendLanguage'), 'LanguagePreferencesCard must save backend-compatible language value')
assert(!languageCard.includes('LOCAL_LANGUAGE_KEY'), 'LanguagePreferencesCard must not use old local-only profile-language key')
assert(profileApi.includes('{ timeout: 60000 }'), 'sendEmailVerification must use a 60000ms timeout')
assert(profileSettings.includes("t('profile.notifications.saved')"), 'notification settings success copy must use notification preference wording')
assert(profileSettings.includes("t('profile.emailDialog.sendTimeout')"), 'email send timeout must have a specific message')
assert(zh.includes('通知偏好已保存'), 'Chinese locale must describe saved notification preferences')
assert(en.includes('Notification preferences saved'), 'English locale must describe saved notification preferences')
assert(!zh.includes('通知已启用并会自动发送'), 'Chinese locale must not promise real notification delivery')
assert(!en.includes('notifications enabled and will be sent'), 'English locale must not promise real notification delivery')

assert(zh.includes('dashboard:'), 'Chinese locale must include dashboard messages')
assert(en.includes('dashboard:'), 'English locale must include dashboard messages')
assert(dashboard.includes('useI18n'), 'Dashboard page must use vue-i18n')
assert(!dashboard.includes('label="概览"'), 'Dashboard tabs must not hard-code Chinese labels')
assert(!dashboard.includes("aria-label=\"数据范围\""), 'Dashboard scope segmented control must not hard-code Chinese aria label')

const adminDashboardFiles = [
  ['AdminOverview.vue', adminOverview],
  ['AdminModelsAnalysis.vue', adminModels],
  ['AdminUserAnalysis.vue', adminUsers],
  ['AdminMetricCards.vue', adminMetricCards],
  ['AdminModelMetricCards.vue', adminModelMetricCards],
  ['AdminUserMetricCards.vue', adminUserMetricCards],
  ['AdminSectionTable.vue', adminSectionTable],
  ['AdminDetailModal.vue', adminDetailModal],
]
const adminHardCodedCopies = [
  '刷新',
  '暂无数据',
  '暂无更多数据',
  '更多',
  '开始日期',
  '结束日期',
  '近 7 天',
  '近 30 天',
  '请求数（次）',
  '消耗金额（元）',
  '平台趋势',
  '模型消耗分布',
  '最近调用',
  '模型排行',
  '用户排行',
  '模型调用趋势',
  '模型占比',
  '模型明细表',
  '活跃用户趋势',
  '用户消耗分布',
  '用户排行表',
]

assert(zh.includes('adminOverview:'), 'Chinese locale must include admin overview messages')
assert(en.includes('adminOverview:'), 'English locale must include admin overview messages')
assert(zh.includes('adminModels:'), 'Chinese locale must include admin model analysis messages')
assert(en.includes('adminModels:'), 'English locale must include admin model analysis messages')
assert(zh.includes('adminUsers:'), 'Chinese locale must include admin user analysis messages')
assert(en.includes('adminUsers:'), 'English locale must include admin user analysis messages')
for (const [name, content] of adminDashboardFiles) {
  assert(content.includes('useI18n'), `${name} must use vue-i18n`)
  for (const copy of adminHardCodedCopies) {
    assert(!content.includes(copy), `${name} must not hard-code "${copy}"`)
  }
}

const selfDashboardFiles = [
  ['Overview.vue', overview],
  ['ModelsAnalysis.vue', modelsAnalysis],
  ['UserAnalysis.vue', userAnalysis],
  ['overview/MetricCards.vue', selfMetricCards],
  ['overview/ModelDistribution.vue', selfModelDistribution],
  ['overview/TokenTrend.vue', selfTokenTrend],
  ['overview/RecentUsage.vue', selfRecentUsage],
  ['overview/QuickActions.vue', selfQuickActions],
  ['models/ModelFilters.vue', modelFilters],
  ['models/ModelStatCards.vue', modelStatCards],
  ['models/ModelTrendChart.vue', modelTrendChart],
  ['models/ModelDistributionChart.vue', modelDistributionChart],
  ['models/ModelDetailTable.vue', modelDetailTable],
  ['users/SelfSummaryCards.vue', selfSummaryCards],
  ['users/ActivityTrend.vue', activityTrend],
  ['users/ModelPreference.vue', modelPreference],
  ['users/UsageInsights.vue', usageInsights],
]
const selfHardCodedCopies = [
  '刷新',
  '查看更多',
  '导出 CSV',
  '开始日期',
  '结束日期',
  '近 7 天',
  '近 30 天',
  '请求次数',
  '消费额度',
  '消费金额',
  '当前余额',
  '累计已用额度',
  '筛选期请求',
  '筛选期消费金额',
  '筛选期 Token',
  '模型分布',
  'Token 趋势',
  '最近使用记录',
  '快捷操作',
  '模型调用趋势',
  '模型消费占比',
  '调用明细',
  '活跃趋势',
  '模型偏好',
  '行为摘要',
  '暂无数据',
  '暂无使用数据',
  '暂无趋势数据',
  '暂无分布数据',
  '暂无调用记录',
  '暂无明细数据',
  '暂无活跃数据',
  '暂无模型偏好数据',
]

assert(zh.includes('selfOverview:'), 'Chinese locale must include self overview messages')
assert(en.includes('selfOverview:'), 'English locale must include self overview messages')
assert(zh.includes('selfModels:'), 'Chinese locale must include self model analysis messages')
assert(en.includes('selfModels:'), 'English locale must include self model analysis messages')
assert(zh.includes('selfUsers:'), 'Chinese locale must include self user analysis messages')
assert(en.includes('selfUsers:'), 'English locale must include self user analysis messages')
for (const [name, content] of selfDashboardFiles) {
  assert(content.includes('useI18n'), `${name} must use vue-i18n`)
  for (const copy of selfHardCodedCopies) {
    assert(!content.includes(copy), `${name} must not hard-code "${copy}"`)
  }
}

assert(zh.includes('keys:'), 'Chinese locale must include API key management messages')
assert(en.includes('keys:'), 'English locale must include API key management messages')
assert(keys.includes('useI18n'), 'API key page must use vue-i18n')
assert(!keys.includes('API Key 管理'), 'API key page title must not be hard-coded')
assert(!keys.includes('列设置'), 'API key column settings label must not be hard-coded')

assert(zh.includes('usageLogs:'), 'Chinese locale must include usage log messages')
assert(en.includes('usageLogs:'), 'English locale must include usage log messages')
assert(commonLogs.includes('useI18n'), 'Common usage logs page must use vue-i18n')
assert(taskLogs.includes('useI18n'), 'Task usage logs page must use vue-i18n')
assert(!commonLogs.includes('使用日志</h1>'), 'Common usage logs page title must not be hard-coded')
assert(!taskLogs.includes('任务日志详情'), 'Task logs detail dialog title must not be hard-coded')

assert(publicHeader.includes('useI18n'), 'PublicHeader must use vue-i18n')
assert(publicHeader.includes("t('layout.publicNav.brand')"), 'PublicHeader brand text must use vue-i18n')
assert(!publicHeader.includes('中转站 API'), 'PublicHeader must not hard-code brand text')
assert(!publicHeader.includes('登录'), 'PublicHeader must not hard-code sign-in text')

assert(usersPage.includes('useI18n'), 'Users page must use vue-i18n')
assert(zh.includes('users:'), 'Chinese locale must include users management messages')
assert(en.includes('users:'), 'English locale must include users management messages')
for (const copy of ['用户管理', '添加用户', '编辑用户', '创建新用户', '角色分配成功', '确定要删除该用户吗？']) {
  assert(!usersPage.includes(copy), `Users page must not hard-code "${copy}"`)
}

assert(twoFA.includes('useI18n'), 'TwoFA page must use vue-i18n')
assert(resetPasswordConfirm.includes('useI18n'), 'ResetPasswordConfirm page must use vue-i18n')
for (const [name, content] of [['TwoFA.vue', twoFA], ['ResetPasswordConfirm.vue', resetPasswordConfirm]]) {
  for (const copy of ['双重验证', '验证码', '登录成功', '重置密码', '无效的重置链接', '复制失败']) {
    assert(!content.includes(copy), `${name} must not hard-code "${copy}"`)
  }
}

assert(zh.includes('dialogs:'), 'Chinese locale must include wallet dialog messages')
assert(en.includes('dialogs:'), 'English locale must include wallet dialog messages')
for (const [name, content] of walletDialogFiles) {
  assert(content.includes('useI18n'), `${name} must use vue-i18n`)
}

assert(zh.includes('home:'), 'Chinese locale must include home messages')
assert(en.includes('home:'), 'English locale must include home messages')
assert(zh.includes('legal:'), 'Chinese locale must include legal messages')
assert(en.includes('legal:'), 'English locale must include legal messages')
for (const [name, content] of [
  ['Home.vue', home],
  ['HeroSection.vue', heroSection],
  ['HeroEndpointBar.vue', heroEndpointBar],
  ['PrivacyPolicy.vue', privacyPolicy],
  ['UserAgreement.vue', userAgreement],
]) {
  assert(content.includes('useI18n'), `${name} must use vue-i18n`)
}
for (const [name, content] of [
  ['HeroSection.vue', heroSection],
  ['HeroEndpointBar.vue', heroEndpointBar],
  ['PrivacyPolicy.vue', privacyPolicy],
  ['UserAgreement.vue', userAgreement],
]) {
  for (const copy of ['统一的', 'AI API 中转网关', '获取密钥', '接入地址已复制', '隐私政策', '用户协议']) {
    assert(!content.includes(copy), `${name} must not hard-code "${copy}"`)
  }
}

assert(zh.includes('pricing:'), 'Chinese locale must include public pricing page messages')
assert(en.includes('pricing:'), 'English locale must include public pricing page messages')
for (const [name, content] of [
  ['Pricing.vue', pricingPage],
  ['SearchBar.vue', pricingSearchBar],
  ['PricingSidebar.vue', pricingSidebar],
  ['PricingToolbar.vue', pricingToolbar],
  ['ModelCard.vue', pricingModelCard],
  ['ModelCardGrid.vue', pricingModelCardGrid],
  ['PricingTable.vue', pricingTable],
  ['EmptyState.vue', pricingEmptyState],
  ['ModelDetails.vue', pricingModelDetails],
  ['ModelDetailsAutoGroupChain.vue', pricingModelDetailsAutoGroupChain],
]) {
  assert(content.includes('useI18n'), `${name} must use vue-i18n`)
}
for (const [name, content] of [
  ['Pricing.vue', pricingPage],
  ['SearchBar.vue', pricingSearchBar],
  ['PricingSidebar.vue', pricingSidebar],
  ['PricingToolbar.vue', pricingToolbar],
  ['ModelCard.vue', pricingModelCard],
  ['ModelCardGrid.vue', pricingModelCardGrid],
  ['PricingTable.vue', pricingTable],
  ['EmptyState.vue', pricingEmptyState],
  ['ModelDetails.vue', pricingModelDetails],
  ['ModelDetailsAutoGroupChain.vue', pricingModelDetailsAutoGroupChain],
]) {
  for (const copy of [
    '模型目录',
    '模型广场',
    '该站点目前启用了',
    '发现精选的 AI 模型',
    '搜索模型名称',
    '筛选',
    '重置',
    '筛选已启用',
    '分组',
    '提供商',
    '标签',
    '定价类型',
    '端点类型',
    '个模型',
    '标准价格',
    '充值价格',
    '排序',
    '特殊计费表达式',
    '动态定价',
    '输入',
    '输出',
    '缓存',
    '详情',
    '复制',
    '暂无描述',
    '按Token',
    '按请求',
    '上一页',
    '下一页',
    '清除筛选条件',
    '没有找到与',
    '没有符合筛选条件的模型',
    '没有可用的模型',
    '请求价格',
    '操作',
  ]) {
    assert(!content.includes(copy), `${name} must not hard-code "${copy}"`)
  }
}

assert(zh.includes('paymentSettings:'), 'Chinese locale must include payment settings messages')
assert(en.includes('paymentSettings:'), 'English locale must include payment settings messages')
assert(paymentSettings.includes('useI18n'), 'PaymentSettings page must use vue-i18n')
for (const copy of ['支付设置', '微信设置', '支付宝设置', '微信支付配置']) {
  assert(!paymentSettings.includes(copy), `PaymentSettings page must not hard-code "${copy}"`)
}
for (const [name, content] of [
  ['WechatConnectSettings.vue', wechatConnectSettings],
  ['AlipayPaymentSettings.vue', alipayPaymentSettings],
  ['WechatPaymentSettings.vue', wechatPaymentSettings],
]) {
  assert(content.includes('useI18n'), `${name} must use vue-i18n`)
  assert(!/[\u4e00-\u9fff]/.test(content), `${name} must not contain hard-coded Chinese copy`)
}

assert(zh.includes('modelPricing:'), 'Chinese locale must include model pricing messages')
assert(en.includes('modelPricing:'), 'English locale must include model pricing messages')
assert(modelPricing.includes('useI18n'), 'ModelPricing page must use vue-i18n')
for (const copy of ['模型定价', '新增定价', '搜索模型名称', '收费模式', '按量计费', '按次计费']) {
  assert(!modelPricing.includes(copy), `ModelPricing page must not hard-code "${copy}"`)
}

assert(zh.includes('redemptionCodes:'), 'Chinese locale must include redemption code messages')
assert(en.includes('redemptionCodes:'), 'English locale must include redemption code messages')
assert(redemptionCodes.includes('useI18n'), 'RedemptionCodes page must use vue-i18n')
assert(redemptionCodes.includes('status === 2 || status === 3'), 'RedemptionCodes must support backend used status 3 and enum used status 2')
for (const copy of ['兑换码管理', '全部兑换码', '复制有效兑换码到剪贴板', '清除无效兑换码', '自造新码']) {
  assert(!redemptionCodes.includes(copy), `RedemptionCodes page must not hard-code "${copy}"`)
}

assert(zh.includes('channelsPage:'), 'Chinese locale must include channel management page messages')
assert(en.includes('channelsPage:'), 'English locale must include channel management page messages')
assert(channelsPage.includes('useI18n'), 'Channels page must use vue-i18n')
for (const copy of [
  '渠道管理',
  '批量操作',
  '批量启用',
  '批量禁用',
  '批量删除',
  '批量设置标签',
  '添加渠道',
  '搜索渠道名称、ID 等',
  '测试渠道',
  '多密钥管理',
  '获取渠道列表失败',
  '确定要删除渠道',
]) {
  assert(!channelsPage.includes(copy), `Channels page must not hard-code "${copy}"`)
}

assert(zh.includes('modelsPage:'), 'Chinese locale must include model management page messages')
assert(en.includes('modelsPage:'), 'English locale must include model management page messages')
assert(modelsManagementPage.includes('useI18n'), 'Models management page must use vue-i18n')
for (const copy of [
  '模型管理',
  '预填充组',
  '同步模型',
  '添加模型',
  '供应商管理',
  '部署管理',
  '搜索模型名称',
  '选择供应商',
  '模型名称',
  '供应商',
  '描述',
  '状态',
  '创建时间',
  '操作',
  '编辑',
  '删除',
  '模型同步向导',
  '预览',
  '确认',
  '完成',
  '没有需要同步的模型',
  '预填充组管理',
  '添加组',
  '组名称',
  '包含项',
]) {
  assert(!modelsManagementPage.includes(copy), `Models management page must not hard-code "${copy}"`)
}

console.log('i18n/profile/email PRD verification passed')
