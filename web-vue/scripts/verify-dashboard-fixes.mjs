import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

const root = resolve(import.meta.dirname, '..')
const backendRoot = resolve(root, '..', 'new-api-yzjs-master')

function read(path) {
  return readFileSync(resolve(root, path), 'utf8')
}

function readBackend(path) {
  return readFileSync(resolve(backendRoot, path), 'utf8')
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message)
  }
}

const api = read('src/features/dashboard/api.ts')
const dashboard = read('src/features/dashboard/Dashboard.vue')
const constants = read('src/features/dashboard/constants.ts')
const overview = read('src/features/dashboard/Overview.vue')
const types = read('src/features/dashboard/types.ts')
const adminSectionTable = read('src/features/dashboard/components/admin/AdminSectionTable.vue')
const adminDetailModal = read('src/features/dashboard/components/admin/AdminDetailModal.vue')
const adminUserAnalysis = read('src/features/dashboard/AdminUserAnalysis.vue')
const adminMetricCards = read('src/features/dashboard/components/admin/AdminMetricCards.vue')
const adminOverview = read('src/features/dashboard/AdminOverview.vue')
const adminModelsAnalysis = read('src/features/dashboard/AdminModelsAnalysis.vue')
const formatUtils = read('src/utils/format.ts')
const selfMetricCards = read('src/features/dashboard/components/overview/MetricCards.vue')
const selfModelFilters = read('src/features/dashboard/components/models/ModelFilters.vue')
const selfModelsAnalysis = read('src/features/dashboard/ModelsAnalysis.vue')
const selfModelStatCards = read('src/features/dashboard/components/models/ModelStatCards.vue')
const selfModelDetailTable = read('src/features/dashboard/components/models/ModelDetailTable.vue')
const selfRecentUsage = read('src/features/dashboard/components/overview/RecentUsage.vue')
const selfSummaryCards = read('src/features/dashboard/components/users/SelfSummaryCards.vue')
const selfModelPreference = read('src/features/dashboard/components/users/ModelPreference.vue')
const selfTokenTrend = read('src/features/dashboard/components/overview/TokenTrend.vue')
const selfUserAnalysis = read('src/features/dashboard/UserAnalysis.vue')
const selfModelTrendChart = read('src/features/dashboard/components/models/ModelTrendChart.vue')
const selfActivityTrend = read('src/features/dashboard/components/users/ActivityTrend.vue')
const adminUsersAnalysis = read('src/features/dashboard/AdminUserAnalysis.vue')
const appSidebar = read('src/components/layout/AppSidebar.vue')
const tokenMapperJava = readBackend('src/main/java/com/newapi/yzjs/mapper/TokenMapper.java')
const tokenMapperXml = readBackend('src/main/resources/mapper/TokenMapper.xml')
const tokenService = readBackend('src/main/java/com/newapi/yzjs/service/ITokenService.java')
const tokenServiceImpl = readBackend('src/main/java/com/newapi/yzjs/service/impl/TokenServiceImpl.java')
const dashboardUsageStatsService = readBackend('src/main/java/com/newapi/yzjs/service/impl/DashboardUsageStatsServiceImpl.java')

assert(!api.includes('const { data } = await request.get<ApiResult<OverviewData>>'), 'overview API still destructures an already-unwrapped axios response')
assert(!api.includes('const { data } = await request.get<ApiResult<ModelsData>>'), 'models API still destructures an already-unwrapped axios response')
assert(!api.includes('const { data } = await request.get<ApiResult<UserAnalysisData>>'), 'user analysis API still destructures an already-unwrapped axios response')
assert(api.includes('startTime?: number'), 'dashboard API params should expose backend-compatible startTime')
assert(api.includes('endTime?: number'), 'dashboard API params should expose backend-compatible endTime')

assert(dashboard.includes('ModelsAnalysis'), 'Dashboard.vue should render the new ModelsAnalysis component')
assert(!dashboard.includes('LogStatCards'), 'Dashboard.vue should not render legacy model statistic cards')
assert(!dashboard.includes('ModelsChartPreferences'), 'Dashboard.vue should not show legacy chart preference controls in the page header')
assert(!dashboard.includes('ModelsFilterDialog'), 'Dashboard.vue should not show legacy filter controls in the page header')

assert(!constants.includes('Bar Chart'), 'chart option label should be Chinese, not "Bar Chart"')
assert(!constants.includes('Call Trend'), 'chart option label should be Chinese, not "Call Trend"')
assert(!read('src/features/dashboard/components/models/ModelsFilterDialog.vue').includes('>Filters<'), 'filter button label should be Chinese, not "Filters"')

assert(overview.includes('overviewData?.tokenTrend ?? []'), 'Overview.vue should bind tokenTrend from API data')
assert(overview.includes('overviewData?.recentUsage ?? []'), 'Overview.vue should bind recentUsage from API data')
assert(types.includes('tokenTrend: TokenTrendItem[]'), 'OverviewData should include tokenTrend')
assert(types.includes('recentUsage: RecentUsageItem[]'), 'OverviewData should include recentUsage')

assert(
  adminSectionTable.includes("if (prop === 'amountEstimate') return formatYuanAmount(value as number)") &&
    adminSectionTable.indexOf("if (prop === 'amountEstimate') return formatYuanAmount(value as number)") <
      adminSectionTable.indexOf("if (value == null || value === '') return '-'"),
  'AdminSectionTable should render null amountEstimate as -- via formatYuanAmount, not generic -'
)
assert(
  adminDetailModal.includes("if (prop === 'amountEstimate') return formatYuanAmount(value as number)") &&
    adminDetailModal.indexOf("if (prop === 'amountEstimate') return formatYuanAmount(value as number)") <
      adminDetailModal.indexOf("if (value == null || value === '') return '-'"),
  'AdminDetailModal should render null amountEstimate as -- via formatYuanAmount, not generic -'
)
assert(adminUserAnalysis.includes('const metric = ref<DashboardMetric>(\'quota\')'), 'AdminUserAnalysis should expose a metric selector state')
assert(adminUserAnalysis.includes('metric: metric.value'), 'AdminUserAnalysis should send metric to admin user APIs')
assert(adminUserAnalysis.includes('<el-option label="消耗金额（元）" value="quota" />'), 'AdminUserAnalysis metric selector should label quota as RMB consumption')
for (const expectedColumn of ['tokenUsed', 'quotaUsed', 'tokenCount', 'lastCallTime']) {
  assert(
    adminUserAnalysis.includes(`{ prop: '${expectedColumn}'`),
    `AdminUserAnalysis ranking should show ${expectedColumn} on the first screen`
  )
}
assert(
  !adminUserAnalysis.includes("{ prop: 'amountEstimate'") &&
    !adminOverview.includes("{ prop: 'amountEstimate'") &&
    !adminDetailModal.includes("{ prop: 'amountEstimate'"),
  'admin tables should not show duplicate amountEstimate columns when quota fields are RMB amounts'
)
assert(
  adminMetricCards.includes(':xs="24"') &&
    adminMetricCards.includes(':sm="12"') &&
    adminMetricCards.includes(':md="8"') &&
    adminMetricCards.includes(':lg="8"') &&
    adminMetricCards.includes(':xl="8"'),
  'AdminMetricCards should render the 9 overview cards as a desktop 3 x 3 grid'
)
assert(
  !adminMetricCards.includes("label: '金额消耗总量'") &&
    adminMetricCards.indexOf("label: '筛选期消耗金额'") < adminMetricCards.indexOf("label: '平台剩余额度'") &&
    adminMetricCards.indexOf("label: '平台剩余额度'") < adminMetricCards.indexOf("label: '总请求数'"),
  'AdminMetricCards should make period amount primary, move lifetime used amount into a note, and show platform balance second'
)
assert(
  adminMetricCards.includes('历史累计已消耗') &&
    adminMetricCards.includes('formatYuanAmount(props.summary.amountEstimate)'),
  'AdminMetricCards should show lifetime used amount as a secondary note on the period amount card'
)
assert(
  formatUtils.includes('formatRawYuanAmount') &&
    adminMetricCards.includes('原始金额') &&
    adminMetricCards.includes('历史累计原始金额') &&
    adminMetricCards.includes('el-tooltip') &&
    adminMetricCards.includes(':title="card.rawValue"') &&
    adminMetricCards.includes(':title="card.help"'),
  'AdminMetricCards should keep whole-yuan display while exposing raw RMB precision in tooltips'
)
assert(
  adminMetricCards.includes('formatYuanAmount(props.summary.totalBalance)'),
  'AdminMetricCards should show platform remaining balance from summary.totalBalance'
)
assert(
  adminMetricCards.includes("label: '全平台 API Key'") &&
    adminMetricCards.includes('启用 / 未删除总数；令牌管理页只显示当前用户自己的 API Key'),
  'AdminMetricCards should clarify that API Key counts are platform-wide'
)
assert(
  adminMetricCards.includes("label: '启用上游渠道'") &&
    adminMetricCards.includes('上游渠道指可用于转发模型请求的供应商/API 接入配置') &&
    adminMetricCards.includes('channels 表中状态为启用且未删除的渠道数量'),
  'AdminMetricCards should clarify enabled upstream channel meaning with a tooltip'
)
assert(
  adminMetricCards.includes('输入 Token + 输出 Token') &&
    adminMetricCards.includes('formatNumber(props.summary.totalTokens)} Token') &&
    !adminMetricCards.includes('formatNumber(props.summary.totalTokens)} 个'),
  'AdminMetricCards should label total token usage in Token units, not generic count units'
)
assert(
  adminModelsAnalysis.includes('当前指标单位随筛选切换：次 / Token / 元'),
  'AdminModelsAnalysis trend unit text should say Token instead of generic count units'
)
assert(
  read('src/features/dashboard/components/admin/AdminModelMetricCards.vue').includes("label: '筛选期消耗金额'") &&
    !read('src/features/dashboard/components/admin/AdminModelMetricCards.vue').includes('quota`'),
  'AdminModelMetricCards should render RMB amount directly instead of exposing quota units'
)
assert(
  adminOverview.includes('overview-bottom-grid') &&
    !adminOverview.includes('<el-row :gutter="16" class="dashboard-grid bottom'),
  'AdminOverview bottom ranking tables should use an adaptive top-aligned grid'
)
assert(
  formatUtils.includes('formatYuanAmount') &&
    formatUtils.includes('maximumFractionDigits: 0') &&
    !formatUtils.includes('formatYuanEstimate'),
  'format utils should render dashboard RMB amounts as whole yuan without estimate wording'
)
for (const source of [adminSectionTable, adminDetailModal, adminMetricCards, adminUserAnalysis, adminOverview]) {
  assert(!source.includes('金额估算'), 'admin dashboard should not call RMB quota amount an estimate')
  assert(!source.includes('元估算'), 'admin dashboard unit text should not call RMB quota amount an estimate')
  assert(!source.includes('消耗额度（quota）'), 'admin dashboard should not label RMB quota fields as quota units')
}
for (const source of [adminSectionTable, adminDetailModal, adminMetricCards, adminUserAnalysis, adminOverview, adminModelsAnalysis]) {
  assert(!source.includes('Token（个）'), 'admin dashboard should use Token as the unit label, not Token（个）')
  assert(!source.includes('Token：个'), 'admin dashboard chart units should use Token, not Token：个')
}

assert(types.includes('enabledTokenCount?: number'), 'OverviewData should include optional enabledTokenCount')
assert(
  tokenMapperJava.includes('countEnabledUserTokens') &&
    tokenMapperXml.includes('<select id="countEnabledUserTokens"') &&
    tokenMapperXml.includes('AND deleted = 0') &&
    tokenMapperXml.includes('AND status = 1') &&
    tokenService.includes('countEnabledUserTokens') &&
    tokenServiceImpl.includes('baseMapper.countEnabledUserTokens(userId)') &&
    dashboardUsageStatsService.includes('result.put("enabledTokenCount", enabledTokenCount)'),
  'backend should return enabledTokenCount for self overview using enabled, non-deleted tokens'
)
assert(
  selfMetricCards.includes('formatYuanAmount(d.balance)') &&
    selfMetricCards.includes('formatYuanAmount(d.usedQuota)') &&
    selfMetricCards.includes('formatYuanAmount(d.totalQuota)'),
  'self overview metric cards should render RMB quota fields as whole-yuan amounts'
)
assert(
  selfMetricCards.includes('累计') &&
    selfMetricCards.includes('筛选期') &&
    selfMetricCards.includes('启用 / 未删除总数'),
  'self overview metric cards should explain lifetime, filtered-period, and API Key count scope'
)
assert(
  selfMetricCards.includes('d.enabledTokenCount ?? 0') &&
    selfMetricCards.includes(' / ') &&
    !selfMetricCards.includes("label: '开始日期'") &&
    !selfMetricCards.includes("label: '结束日期'"),
  'self overview should show enabled / total API Keys and remove duplicated start/end date cards'
)
assert(
  dashboard.includes('userTabLabel') &&
    dashboard.includes("dashboardScope.value === 'admin'") &&
    dashboard.includes("'用户分析'") &&
    dashboard.includes("'个人分析'") &&
    dashboard.includes('个人活跃和消费统计'),
  'Dashboard.vue should label the third tab as personal analysis for non-admin users'
)
assert(
  !selfModelFilters.includes('granularity') &&
    !selfModelFilters.includes('粒度') &&
    !selfModelFilters.includes('小时') &&
    !selfModelFilters.includes('月'),
  'self model filters should not show unsupported granularity controls'
)
assert(
  !selfModelsAnalysis.includes('granularity') &&
    !api.includes('granularity?: string'),
  'self model analysis should not send unsupported granularity params'
)
assert(
  !selfModelFilters.includes('value-format="YYYY-MM-DD"'),
  'self model filters should keep date picker values as Date objects so the shared dateRange displays and emits consistently'
)
assert(
  selfModelFilters.includes('function refreshFilters') &&
    !selfModelFilters.includes('@change="emitFilterChange"') &&
    !selfModelFilters.includes('@click="emitFilterChange"'),
  'self model filters should not pass model names or click events into date-range filter emission'
)
assert(
  selfModelsAnalysis.includes('async function fetchData(range: [Date, Date] = props.dateRange)') &&
    selfModelsAnalysis.includes('fetchData([f.startTime, f.endTime])'),
  'self model analysis should query with the newly selected shared date range immediately'
)
for (const [name, source] of [
  ['ModelStatCards', selfModelStatCards],
  ['ModelDetailTable', selfModelDetailTable],
  ['RecentUsage', selfRecentUsage],
  ['SelfSummaryCards', selfSummaryCards],
  ['ModelPreference', selfModelPreference]
]) {
  assert(source.includes('formatYuanAmount'), `${name} should render RMB quota fields with formatYuanAmount`)
}
assert(
  selfTokenTrend.includes("type: 'bar'") &&
    selfTokenTrend.includes('bar: {') &&
    selfTokenTrend.includes('cornerRadius: [2, 2, 0, 0]') &&
    !selfTokenTrend.includes("type: 'area'") &&
    !selfTokenTrend.includes('point: {') &&
    !selfTokenTrend.includes('TOKEN_TREND_COLOR') &&
    !selfTokenTrend.includes('barWidth:') &&
    !selfTokenTrend.includes('barMinWidth:') &&
    !selfTokenTrend.includes('barMaxWidth:'),
  'TokenTrend should use the same default VChart bar styling as ActivityTrend, without hard-coded color or fixed widths'
)
assert(
  selfTokenTrend.includes('crosshair: {') &&
    selfTokenTrend.includes('xField: { visible: false }') &&
    selfTokenTrend.includes('yField: { visible: false }'),
  'TokenTrend should explicitly disable the grey crosshair/hover band'
)
assert(
  selfTokenTrend.includes("activeType: 'mark'") &&
    selfTokenTrend.includes('dimension: { visible: false }') &&
    selfTokenTrend.includes('group: { visible: false }'),
  'TokenTrend should restrict tooltip interaction to the hovered bar so the grey dimension hover band is not rendered'
)
assert(
  selfTokenTrend.indexOf('await nextTick()') >= 0 &&
    selfTokenTrend.indexOf('await nextTick()') < selfTokenTrend.indexOf('if (!chartRef.value'),
  'TokenTrend should wait for the chart container to mount before checking chartRef'
)
assert(
  selfModelTrendChart.includes("const MODEL_TREND_COLORS =") &&
    selfModelTrendChart.includes("type: 'bar'") &&
    selfModelTrendChart.includes('bar: {') &&
    selfModelTrendChart.includes('cornerRadius: [2, 2, 0, 0]') &&
    selfModelTrendChart.includes('axes: [') &&
    !selfModelTrendChart.includes("type: 'area'") &&
    !selfModelTrendChart.includes('barMinWidth:') &&
    !selfModelTrendChart.includes('barMaxWidth:') &&
    !selfModelTrendChart.includes('fillOpacity: 0.9') &&
    selfModelTrendChart.includes('crosshair: {') &&
    selfModelTrendChart.includes('xField: { visible: false }') &&
    selfModelTrendChart.includes('yField: { visible: false }'),
  'ModelTrendChart should use ActivityTrend-style bars, axes, and explicitly disabled grey crosshair bands'
)
assert(
  selfModelTrendChart.includes("activeType: 'mark'") &&
    selfModelTrendChart.includes('dimension: { visible: false }') &&
    selfModelTrendChart.includes('group: { visible: false }'),
  'ModelTrendChart should restrict tooltip interaction to the hovered bar so model trend bars stay visually clear'
)
assert(
  !selfModelTrendChart.includes('height: 100%'),
  'ModelTrendChart should not stretch to the adjacent distribution card height; it should match ActivityTrend content height'
)
for (const [name, source] of [
  ['TokenTrend', selfTokenTrend],
  ['ModelTrendChart', selfModelTrendChart],
  ['ActivityTrend', selfActivityTrend]
]) {
  assert(source.includes('height: 300px'), `${name} should use the shared 300px trend chart height`)
  assert(source.includes('min-height: 300px'), `${name} should use the shared 300px trend chart container min-height`)
}
assert(
  dashboard.includes('const dateRange = ref<[Date, Date]>') &&
    dashboard.includes(':date-range="dateRange"') &&
    dashboard.includes('@update:date-range="dateRange = $event"'),
  'Dashboard.vue should keep one shared dateRange and pass it to every dashboard tab'
)
for (const [name, source] of [
  ['Overview', overview],
  ['ModelsAnalysis', selfModelsAnalysis],
  ['UserAnalysis', selfUserAnalysis],
  ['AdminOverview', adminOverview],
  ['AdminModelsAnalysis', adminModelsAnalysis],
  ['AdminUserAnalysis', adminUsersAnalysis]
]) {
  assert(source.includes('dateRange: [Date, Date]'), `${name} should receive the shared dateRange as a prop`)
  assert(source.includes("'update:dateRange': [value: [Date, Date]]"), `${name} should emit dateRange changes to Dashboard.vue`)
  assert(!source.includes('ref<[Date, Date]>([new Date(Date.now() - 7 * 86400000), new Date()])'), `${name} should not reset dateRange on mount`)
}
for (const [name, source] of [
  ['AdminOverview', adminOverview],
  ['AdminModelsAnalysis', adminModelsAnalysis],
  ['AdminUserAnalysis', adminUsersAnalysis]
]) {
  assert(source.includes('function onDateChange'), `${name} should handle date picker changes separately from other filters`)
  assert(source.includes('function refreshData'), `${name} should refresh filters without passing non-date values into fetchData`)
  assert(!source.includes('@change="fetchData"'), `${name} should not bind filter change events directly to fetchData`)
  assert(!source.includes('@click="fetchData"'), `${name} should not bind refresh button directly to fetchData`)
  assert(!source.includes("emit('update:dateRange', range)"), `${name} fetchData should not emit arbitrary non-date filter values as dateRange`)
}
for (const [name, source] of [
  ['Overview', overview],
  ['UserAnalysis', selfUserAnalysis]
]) {
  assert(source.includes('refreshData'), `${name} should expose a no-argument refresh handler`)
  assert(!source.includes('@click="fetchData"'), `${name} should not pass click events into fetchData as a date range`)
}
assert(
  appSidebar.includes('const isAdminUser = computed(() => (authStore.user?.role ?? 0) >= 10)') &&
    appSidebar.includes('<el-menu-item-group v-if="isAdminUser" title="管理员">'),
  'AppSidebar static fallback should not expose admin menus to ordinary users while dynamic menus load'
)
assert(!appSidebar.includes('<el-menu-group'), 'AppSidebar should use Element Plus el-menu-item-group instead of unresolved el-menu-group')
assert(!appSidebar.includes('</el-menu-group>'), 'AppSidebar should not close unresolved el-menu-group tags')
assert(appSidebar.includes('const isMobile = ref(false)'), 'AppSidebar should define isMobile before using it in template class binding')

console.log('dashboard verification checks passed')
