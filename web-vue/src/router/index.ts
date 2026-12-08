import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useWorkspaceStore } from '@/stores/workspace'
import AppLayout from '@/components/layout/AppLayout.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/features/home/Home.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/dashboard',
    redirect: '/app/dashboard',
  },
  {
    path: '/console',
    redirect: '/app/dashboard',
  },
  {
    path: '/signup',
    redirect: '/sign-up',
  },
  {
    path: '/pricing',
    name: 'Pricing',
    component: () => import('@/features/model-plaza/ModelPlaza.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/style-preview/console',
    name: 'ConsoleStylePreview',
    component: () => import('@/features/style-preview/ConsoleStylePreview.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/app',
    component: AppLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/app/dashboard',
      },
      {
        path: 'playground',
        name: 'Playground',
        component: () => import('@/features/playground/Playground.vue'),
        meta: { title: '操练场', iconName: 'Box' }
      },
      {
        path: 'creation-tool',
        name: 'CreationTool',
        component: () => import('@/features/creation-tool/CreationTool.vue'),
        meta: { title: 'AI 创作工具', iconName: 'Box' }
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/features/dashboard/Dashboard.vue'),
        meta: { title: '数据看板', iconName: 'Platform' }
      },
      {
        path: 'dashboard/overview',
        name: 'DashboardOverview',
        component: () => import('@/features/dashboard/Dashboard.vue'),
        meta: { title: '数据看板', iconName: 'Platform' }
      },
      {
        path: 'dashboard/models',
        name: 'DashboardModels',
        component: () => import('@/features/dashboard/Dashboard.vue'),
        meta: { title: '数据看板', iconName: 'Platform' }
      },
      {
        path: 'dashboard/users',
        name: 'DashboardUsers',
        component: () => import('@/features/dashboard/Dashboard.vue'),
        meta: { title: '数据看板', iconName: 'Platform' }
      },
      {
        path: 'keys',
        name: 'Keys',
        component: () => import('@/features/keys/Keys.vue'),
        meta: { title: '令牌管理', iconName: 'Key' }
      },
      {
        path: 'tokens',
        name: 'Tokens',
        redirect: '/app/keys',
      },
      {
        path: 'usage-logs',
        redirect: '/app/usage-logs/common',
      },
      {
        path: 'usage-logs/common',
        name: 'UsageLogsCommon',
        component: () => import('@/features/usage-logs/Common.vue'),
        meta: { title: '通用日志', iconName: 'Document' }
      },
      {
        path: 'usage-logs/task',
        name: 'UsageLogsTask',
        component: () => import('@/features/usage-logs/Task.vue'),
        meta: { title: '任务日志', iconName: 'List' }
      },
      {
        path: 'usage-logs/drawing',
        name: 'UsageLogsDrawing',
        redirect: '/app/usage-logs/task',
      },
      {
        path: 'wallet',
        name: 'Wallet',
        component: () => import('@/features/wallet/Wallet.vue'),
        meta: { title: '钱包管理', iconName: 'Wallet' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/features/profile/Profile.vue'),
        meta: { title: '个人设置', iconName: 'User' }
      },
      {
        path: 'channels',
        name: 'Channels',
        component: () => import('@/features/channels/Channels.vue'),
        meta: { title: '渠道管理', iconName: 'Link' }
      },
      {
        path: 'tiered-pricing',
        name: 'TieredPricing',
        component: () => import('@/features/tiered-pricing/TieredPricing.vue'),
        meta: { title: '阶梯模型定价', iconName: 'PriceTag' }
      },
      {
        path: 'official-pricing',
        name: 'OfficialPricing',
        component: () => import('@/features/official-pricing/OfficialPricing.vue'),
        meta: { title: '官方模型定价', iconName: 'PriceTag' }
      },
      {
        path: 'price-sync',
        name: 'PriceSync',
        component: () => import('@/features/price-sync/PriceSync.vue'),
        meta: { title: '上游价格同步', iconName: 'Sort' }
      },
      {
        path: 'strategy-statistics',
        name: 'StrategyStatistics',
        component: () => import('@/features/strategy-statistics/StrategyStatistics.vue'),
        meta: { title: '策略统计', iconName: 'DataLine' }
      },
      {
        path: 'channel-tiered-pricing',
        name: 'ChannelTieredPricing',
        component: () => import('@/features/channel-tiered-pricing/ChannelTieredPricing.vue'),
        meta: { title: '渠道阶梯定价', iconName: 'PriceTag' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/features/users/Users.vue'),
        meta: { title: '用户管理', iconName: 'UserFilled' }
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('@/features/roles/Roles.vue'),
        meta: { title: '角色管理', iconName: 'UserFilled' }
      },
      {
        path: 'menus',
        name: 'Menus',
        component: () => import('@/features/menus/Menus.vue'),
        meta: { title: '菜单管理', iconName: 'Menu' }
      },
      {
        path: 'suppliers',
        name: 'Suppliers',
        component: () => import('@/features/suppliers/Suppliers.vue'),
        meta: { title: '供应商管理', iconName: 'Box' }
      },
      {
        path: 'redemption-codes',
        name: 'RedemptionCodes',
        component: () => import('@/features/redemption-codes/RedemptionCodes.vue'),
        meta: { title: '兑换码管理', iconName: 'Ticket' }
      },

      {
        path: 'payment-settings',
        redirect: '/app/payment-settings/wechat',
      },
      {
        path: 'payment-settings/:tab',
        name: 'PaymentSettings',
        component: () => import('@/features/payment-settings/PaymentSettings.vue'),
        meta: { title: '支付设置', iconName: 'Money' }
      },
      {
        path: 'recharge-orders',
        name: 'RechargeOrders',
        component: () => import('@/features/recharge-orders/RechargeOrders.vue'),
        meta: { title: '充值订单', iconName: 'Money' }
      },
    ],
  },
  {
    path: '/sign-in',
    name: 'SignIn',
    component: () => import('@/features/auth/SignIn.vue'),
    meta: { guest: true },
  },
  {
    path: '/sign-up',
    name: 'SignUp',
    component: () => import('@/features/auth/SignUp.vue'),
    meta: { guest: true },
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('@/features/auth/ForgotPassword.vue'),
    meta: { guest: true },
  },
  {
    path: '/2fa',
    name: 'TwoFA',
    component: () => import('@/features/auth/TwoFA.vue'),
    meta: { guest: true },
  },
  {
    path: '/reset-password',
    name: 'ResetPasswordConfirm',
    component: () => import('@/features/auth/ResetPasswordConfirm.vue'),
    meta: { guest: true },
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/features/errors/ForbiddenError.vue'),
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/features/errors/NotFoundError.vue'),
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/features/about/About.vue'),
  },
  {
    path: '/api-docs/:pathMatch(.*)*',
    name: 'ApiDocsDocument',
    component: () => import('@/features/api-docs/ApiDocs.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/privacy-policy',
    name: 'PrivacyPolicy',
    component: () => import('@/features/legal/PrivacyPolicy.vue'),
  },
  {
    path: '/user-agreement',
    name: 'UserAgreement',
    component: () => import('@/features/legal/UserAgreement.vue'),
  },
  {
    path: '/500',
    name: 'ServerError',
    component: () => import('@/features/errors/GeneralError.vue'),
  },
  {
    path: '/503',
    name: 'Maintenance',
    component: () => import('@/features/errors/GeneralError.vue'),
  },
  {
    path: '/401',
    name: 'Unauthorized',
    component: () => import('@/features/errors/GeneralError.vue'),
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  const workspaceStore = useWorkspaceStore()
  const isAuthenticated = !!authStore.user

  console.log('Router guard:', { to: to.path, from: from.path, isAuthenticated })

  workspaceStore.updateWorkspaceByPath(to.path)

  if (to.meta.requiresAuth && !isAuthenticated) {
    console.log('Redirecting to sign-in')
    next({
      path: '/sign-in',
      query: { redirectTo: to.fullPath },
    })
  } else if (to.meta.guest && isAuthenticated) {
    console.log('Already authenticated, redirecting to dashboard')
    next('/app/dashboard')
  } else {
    console.log('Proceeding to', to.path)
    next()

  }
})

export default router
