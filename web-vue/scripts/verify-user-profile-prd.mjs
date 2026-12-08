import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = resolve(fileURLToPath(new URL('..', import.meta.url)))

function read(relativePath) {
  return readFileSync(resolve(root, relativePath), 'utf8')
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message)
  }
}

function functionBody(source, functionName) {
  const start = source.indexOf(`export async function ${functionName}`)
  if (start === -1) return ''
  const next = source.indexOf('\nexport async function ', start + 1)
  return source.slice(start, next === -1 ? source.length : next)
}

function interfaceBody(source, interfaceName) {
  const start = source.indexOf(`export interface ${interfaceName}`)
  if (start === -1) return ''
  const bodyStart = source.indexOf('{', start)
  if (bodyStart === -1) return ''
  const bodyEnd = source.indexOf('\n}', bodyStart)
  return source.slice(bodyStart, bodyEnd === -1 ? source.length : bodyEnd)
}

const usersApi = read('src/features/users/api.ts')
const usersVue = read('src/features/users/Users.vue')
const usersTypes = read('src/features/users/types.ts')
const profileApi = read('src/features/profile/api.ts')
const profileTypes = read('src/features/profile/types.ts')
const profileHeader = read('src/features/profile/components/ProfileHeader.vue')
const profileSecurity = read('src/features/profile/components/ProfileSecurityCard.vue')
const checkinCard = read('src/features/profile/components/CheckinCalendarCard.vue')

const languageCard = read('src/features/profile/components/LanguagePreferencesCard.vue')
const passkeyCard = read('src/features/profile/components/PasskeyCard.vue')
const twoFACard = read('src/features/profile/components/TwoFACard.vue')
const zhLocale = read('src/locales/zh-CN.ts')
const enLocale = read('src/locales/en-US.ts')

assert(
  usersApi.includes("request.post('/api/user/admin/create'") ||
    usersApi.includes('request.post("/api/user/admin/create"'),
  '用户管理创建用户必须调用 /api/user/admin/create'
)
assert(
  !/createUser[\s\S]*request\.post\(['"`]\/api\/user\/register['"`]/.test(usersApi),
  '用户管理 createUser 不能再调用普通注册接口 /api/user/register'
)
assert(usersTypes.includes('success?: boolean'), '用户管理 ApiResponse 类型需要支持 success 字段')
assert(interfaceBody(usersTypes, 'UpdateUserRequest').includes('quota?: number'), 'UpdateUserRequest 需要包含 quota 字段')
assert(interfaceBody(usersTypes, 'CreateUserRequest').includes('status?: number'), 'CreateUserRequest 需要包含 status 字段')
assert(usersVue.includes('isApiSuccess'), '用户管理页面必须使用统一业务成功判断')
assert(!/return\s+''/.test(usersVue), '用户管理角色标签不能返回空字符串')
assert(usersVue.includes('v-model="formData.email"'), '创建/编辑用户表单需要包含邮箱字段')
assert(usersVue.includes('v-model="formData.role"'), '创建/编辑用户表单需要包含用户类型字段')
assert(usersVue.includes('v-model="formData.status"'), '创建/编辑用户表单需要包含状态字段')
assert(usersVue.includes('v-model="formData.group"'), '创建/编辑用户表单需要包含分组字段')
assert(usersVue.includes('v-model="formData.quota"'), '创建/编辑用户表单需要包含额度字段')
assert(/createUser\(\{[\s\S]*role:\s*formData\.role[\s\S]*status:\s*formData\.status[\s\S]*group:\s*formData\.group/.test(usersVue), '创建用户请求需要提交 role/status/group')

assert(profileTypes.includes('displayName'), '个人设置类型需要包含 displayName')
assert(profileTypes.includes('usedQuota'), '个人设置类型需要包含 usedQuota')
assert(profileTypes.includes('requestCount'), '个人设置类型需要包含 requestCount')
assert(profileHeader.includes('displayName'), '个人设置头部需要优先读取 displayName')
assert(profileHeader.includes('usedQuota'), '个人设置头部需要优先读取 usedQuota')
assert(profileHeader.includes('requestCount'), '个人设置头部需要优先读取 requestCount')
assert(!profileHeader.includes('/ 500000'), '个人设置金额不能再按 500000 换算美元')
assert(profileHeader.includes('formatYuanAmount'), '个人设置金额必须使用统一 i18n 金额格式')
assert(!profileHeader.includes('currencyYuan'), '个人设置金额不能在组件内手动拼接单位')

assert(/generateAccessToken\s*\(\s*userId:\s*number/.test(profileApi), 'generateAccessToken 需要接收当前用户 ID')
assert(profileApi.includes('/access-token'), 'generateAccessToken 需要请求真实访问令牌接口')
assert(profileApi.includes('/api/checkin/status'), 'getCheckinStatus 需要请求真实签到状态接口')
assert(profileApi.includes('/api/checkin/perform'), 'performCheckin 需要请求真实签到接口')
assert(!functionBody(profileApi, 'getCheckinStatus').includes('API not available'), 'getCheckinStatus 不能再返回 API not available')
assert(!functionBody(profileApi, 'performCheckin').includes('API not available'), 'performCheckin 不能再返回 API not available')

assert(profileSecurity.includes('changePassword'), '安全卡片修改密码必须调用 changePassword')
assert(profileSecurity.includes('generateAccessToken(props.profile.id)'), '安全卡片生成令牌必须使用当前用户 ID')
assert(!profileSecurity.includes('updateUserProfile({\n      password'), '修改密码不能调用 updateUserProfile({ password })')
assert(!profileSecurity.includes('ElMessage.success(\'账户已删除\')'), '删除账户不能提示假成功')
assert(!profileSecurity.includes('永久删除您的账户和所有数据'), '删除账户入口不能使用真实删除能力的描述文案')
assert(profileSecurity.includes("t('profile.security.deleteAccountDesc')"), '删除账户入口需要使用 i18n 未接入说明')
assert(profileSecurity.includes("t('profile.security.unavailable')"), '删除账户点击后需要提示功能未接入')
assert(zhLocale.includes('账户删除暂未接入后端接口'), '中文词条需要明确账户删除暂未接入')
assert(enLocale.includes('Account deletion is not connected to a backend API'), '英文词条需要明确账户删除暂未接入')

assert(checkinCard.includes('getCheckinStatus'), '签到卡片必须读取真实签到状态')
assert(checkinCard.includes('performCheckin'), '签到卡片必须调用真实签到接口')
assert(!checkinCard.includes('setTimeout'), '签到卡片不能使用 setTimeout 模拟数据')
assert(!checkinCard.includes('500,000'), '签到卡片不能保留固定模拟奖励')
assert(checkinCard.includes("t('profile.checkin.monthlyCount')"), '签到卡片应使用 i18n 显示本月签到')
assert(checkinCard.includes("t('profile.checkin.monthlyQuota')"), '签到卡片应使用 i18n 显示本月获得')
assert(zhLocale.includes("monthlyCount: '本月签到'"), '中文词条应显示本月签到')
assert(enLocale.includes("monthlyCount: 'Monthly check-ins'"), '英文词条应显示 Monthly check-ins')

for (const [name, content] of [
  ['LanguagePreferencesCard.vue', languageCard],
  ['PasskeyCard.vue', passkeyCard],
  ['TwoFACard.vue', twoFACard],
]) {
  assert(!content.includes('setTimeout'), `${name} 不能使用 setTimeout 模拟成功`)
  assert(!/ElMessage\.success\(['"`].*(保存成功|已保存|绑定成功|注册成功|移除成功)/.test(content), `${name} 不能提示未接入功能假成功`)
}

assert(!languageCard.includes('会在您登录的设备间同步'), '语言偏好不能描述为已支持跨设备同步')
assert(languageCard.includes('updateUserSettings'), '语言偏好必须调用 updateUserSettings 保存')
assert(languageCard.includes("emit('update')"), '语言偏好保存后必须通知父组件刷新')
assert(!languageCard.includes('暂未接入后端接口'), '语言偏好不能再提示暂未接入后端接口')
assert(!sidebarCard.includes('@update:model-value="toggleSection'), '侧边栏个性化不能允许开关本地切换伪装可用')
assert(!sidebarCard.includes('@update:model-value="toggleModule'), '侧边栏模块开关不能允许本地切换伪装可用')
assert(sidebarCard.includes(':disabled="true"'), '侧边栏个性化开关和按钮需要禁用')
assert(profileApi.includes('/api/user/email/bind/send-code'), '邮箱绑定必须调用发送验证码接口')
assert(profileApi.includes('/api/user/email/bind/confirm'), '邮箱绑定必须调用确认绑定接口')
assert(profileApi.includes('/api/user/email/unbind'), '邮箱解绑必须调用解绑接口')
assert(profileSettings.includes('sendEmailVerification'), '邮箱绑定组件必须调用 sendEmailVerification')
assert(profileSettings.includes('bindEmail'), '邮箱绑定组件必须调用 bindEmail')
assert(profileSettings.includes('unbindEmail'), '邮箱绑定组件必须调用 unbindEmail')
assert(profileSettings.includes('updateUserSettings'), '通知设置必须调用 updateUserSettings 保存')
assert(profileSettings.includes('emailDialogVisible'), '邮箱绑定必须提供绑定弹窗')
assert(profileSettings.includes('handleSaveSettings'), '通知设置必须提供保存动作')
assert(profileSettings.includes("emit('update')"), '账户绑定和通知设置保存后必须通知父组件刷新')
assert(!profileSettings.includes('邮箱绑定暂未接入后端接口'), '邮箱绑定不能再提示暂未接入后端接口')
assert(!profileSettings.includes('通知设置暂未接入后端接口'), '通知设置不能再提示暂未接入后端接口')
assert(profileSettings.includes("t('profile.bindings.thirdPartyTooltip')"), '微信/GitHub 绑定需要通过 i18n 说明 OAuth 回调未接入')
assert(zhLocale.includes('第三方绑定待接入 OAuth 回调'), '中文词条需要说明 OAuth 回调未接入')
assert(enLocale.includes('OAuth callback integration is pending'), '英文词条需要说明 OAuth 回调未接入')
assert(passkeyCard.includes(':disabled="true"'), 'Passkey 未接入时按钮需要禁用')
assert(twoFACard.includes(':disabled="true"'), '2FA 未接入时按钮需要禁用')

console.log('用户管理与个人设置 PRD 静态验证通过')
