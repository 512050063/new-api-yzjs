import fs from 'node:fs'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const root = path.resolve(import.meta.dirname, '..')
const outputDir = path.join(root, 'visual-qa-report')
const baseUrl = process.env.VISUAL_QA_BASE_URL || 'http://127.0.0.1:3000'
const args = new Set(process.argv.slice(2))
const focusMode = args.has('--focus')
const fullScreenshots = args.has('--screenshots')
const maxIssuesArg = process.argv.find((arg) => arg.startsWith('--max-issues='))
const maxIssues = maxIssuesArg ? Number(maxIssuesArg.split('=')[1]) : 80
const routeArg = process.argv.find((arg) => arg.startsWith('--route='))
const themeArg = process.argv.find((arg) => arg.startsWith('--theme='))
const viewportArg = process.argv.find((arg) => arg.startsWith('--viewport='))
const screenshotLimitArg = process.argv.find((arg) => arg.startsWith('--screenshot-limit='))
const screenshotLimit = screenshotLimitArg ? Number(screenshotLimitArg.split('=')[1]) : 40
const routeFilter = routeArg
  ? routeArg
    .split('=')[1]
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
  : null
const themeFilter = themeArg
  ? themeArg
    .split('=')[1]
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
  : null
const viewportFilter = viewportArg
  ? viewportArg
    .split('=')[1]
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
  : null
let screenshotCount = 0
const chromePathCandidates = [
  process.env.CHROME_PATH,
  'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
  'C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe',
  'C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe',
  'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',
].filter(Boolean)

const publicRoutes = [
  '/',
  '/pricing',
  '/about',
  '/privacy-policy',
  '/user-agreement',
  '/sign-in',
  '/sign-up',
  '/forgot-password',
  '/2fa',
  '/reset-password',
  '/403',
  '/404',
  '/500',
  '/503',
  '/401',
]

const appRoutes = [
  '/app/dashboard',
  '/app/dashboard/models',
  '/app/dashboard/users',
  '/app/keys',
  '/app/usage-logs/common',
  '/app/usage-logs/task',
  '/app/wallet',
  '/app/profile',
  '/app/channels',
  '/app/models/metadata',
  '/app/model-pricing',
  '/app/users',
  '/app/roles',
  '/app/menus',
  '/app/redemption-codes',
  '/app/system-settings/site',
  '/app/system-settings/auth',
  '/app/system-settings/billing',
  '/app/system-settings/models',
  '/app/system-settings/content',
  '/app/system-settings/security',
  '/app/system-settings/operations',
  '/app/payment-settings/wechat',
  '/app/payment-settings/alipay',
  '/app/recharge-orders',
]

const routeInteractions = {
  '/app/keys': ['create-dialog', 'column-dropdown'],
  '/app/channels': ['create-dialog', 'filter-dropdown'],
  '/app/users': ['create-dialog', 'row-more-dropdown'],
  '/app/profile': ['profile'],
  '/app/dashboard': ['tabs'],
}

const focusRoutes = [
  '/',
  '/pricing',
  '/app/dashboard',
  '/app/dashboard/models',
  '/app/dashboard/users',
  '/app/keys',
  '/app/channels',
  '/app/users',
  '/app/profile',
  '/app/models/metadata',
  '/app/wallet',
  '/app/usage-logs/common',
]

const viewports = [
  { name: 'desktop-1920', width: 1920, height: 1080 },
  { name: 'desktop-1366', width: 1366, height: 900 },
  { name: 'mobile-390', width: 390, height: 844 },
]

const themes = ['light', 'dark']
const now = Math.floor(Date.now() / 1000)

function ensureOutputDir() {
  fs.rmSync(outputDir, { recursive: true, force: true })
  fs.mkdirSync(outputDir, { recursive: true })
}

async function loadPlaywright() {
  const candidates = [
    path.join(root, 'node_modules', 'playwright', 'index.mjs'),
    path.join(
      process.env.USERPROFILE || '',
      '.cache',
      'codex-runtimes',
      'codex-primary-runtime',
      'dependencies',
      'node',
      'node_modules',
      '.pnpm',
      'playwright@1.61.0',
      'node_modules',
      'playwright',
      'index.mjs'
    ),
  ]

  for (const candidate of candidates) {
    if (fs.existsSync(candidate)) {
      return import(pathToFileURL(candidate).href)
    }
  }

  return import('playwright')
}

function getChromePath() {
  return chromePathCandidates.find((candidate) => fs.existsSync(candidate))
}

function pageResult(records) {
  return {
    code: 200,
    success: true,
    message: 'success',
    data: {
      records,
      total: records.length,
      size: records.length,
      current: 1,
      pages: 1,
    },
  }
}

function ok(data) {
  return { code: 200, success: true, message: 'success', data }
}

function emptyPage() {
  return pageResult([])
}

const longModelList = [
  'seedance-sd2-fast-9img',
  'seedance-sd2-pro-9img',
  'seedance-sd2-pro-9img-1080p',
  'qwen3-vl:8b-instruct',
  'deepseek-r1:32b',
].join(',')

const tokenRecords = [
  {
    id: 1,
    name: 'seedance2.0',
    key: 'sk-visual-test-token-ending-t1fSKEc5',
    status: 1,
    remainQuota: 190,
    usedQuota: 0,
    unlimitedQuota: false,
    expiredTime: -1,
    createdTime: now - 86400 * 7,
    accessedTime: now - 2000,
    group: 'default',
    crossGroupRetry: false,
    modelLimitsEnabled: false,
    modelLimits: '',
    allowIps: '',
  },
  {
    id: 2,
    name: '余秋敏-长名称用于表格压力测试',
    key: 'sk-visual-test-token-ending-uy0652Ih',
    status: 1,
    remainQuota: -1,
    usedQuota: 0,
    unlimitedQuota: true,
    expiredTime: -1,
    createdTime: now - 3600,
    accessedTime: 0,
    group: 'default',
    crossGroupRetry: false,
    modelLimitsEnabled: true,
    modelLimits: longModelList,
    allowIps: '192.168.0.0/16,10.0.0.0/8,172.16.0.0/12',
  },
]

const channelRecords = [
  {
    id: 6,
    name: 'Seedance 视频',
    type: 58,
    status: 1,
    tag: '',
    models: longModelList,
    group: 'default',
    balance: 0,
    responseTime: 320,
    key: 'sk-channel',
    priority: 0,
    weight: 0,
    remark: '',
  },
  {
    id: 5,
    name: '有道',
    type: 58,
    status: 1,
    tag: '',
    models: 'qwen3.7-max',
    group: 'default',
    balance: 0,
    responseTime: 210,
    key: 'sk-channel',
    priority: 0,
    weight: 0,
    remark: '',
  },
  {
    id: 4,
    name: 'ollama公司',
    type: 6,
    status: 1,
    tag: '',
    models: 'olmo-3:7b-think,qwen3-vl:8b-instruct,deepseek-r1:32b',
    group: 'default',
    balance: 0,
    responseTime: 95,
    key: 'sk-channel',
    priority: 0,
    weight: 0,
    remark: '',
  },
]

const userRecords = [
  {
    id: 6,
    username: 'lifangchao',
    displayName: 'lifangchao',
    status: 1,
    usedQuota: 0,
    quota: 0,
    group: 'default',
    role: 1,
    requestCount: 0,
    affQuota: 0,
    inviterId: 0,
    createdTime: now - 86400 * 3,
    lastLoginAt: now - 1000,
  },
  {
    id: 5,
    username: '1042205018@qq.com',
    displayName: '1042205018@qq.com',
    status: 1,
    usedQuota: 0,
    quota: 0,
    group: 'default',
    role: 1,
    requestCount: 0,
    affQuota: 0,
    inviterId: 0,
    createdTime: now - 86400 * 4,
    lastLoginAt: now - 5000,
  },
  {
    id: 3,
    username: 'yqm',
    displayName: 'yqm',
    status: 1,
    usedQuota: 3832,
    quota: 9,
    group: 'default',
    role: 1,
    requestCount: 1,
    affQuota: 0,
    inviterId: 1,
    createdTime: now - 86400 * 40,
    lastLoginAt: now - 8800,
  },
  {
    id: 2,
    username: 'laoyu',
    displayName: 'laoyu',
    status: 1,
    usedQuota: 445,
    quota: 249555,
    group: 'default',
    role: 1,
    requestCount: 1,
    affQuota: 0,
    inviterId: 0,
    createdTime: now - 86400 * 40,
    lastLoginAt: now - 20000,
  },
  {
    id: 1,
    username: 'root',
    displayName: 'Root User',
    status: 1,
    usedQuota: 5432,
    quota: 99985107,
    group: 'default',
    role: 100,
    requestCount: 2,
    affQuota: 0,
    inviterId: 0,
    createdTime: now - 86400 * 40,
    lastLoginAt: now - 300,
  },
]

function apiResponseFor(rawUrl) {
  const url = new URL(rawUrl)
  const pathname = url.pathname.replace('/token-api', '')

  if (pathname === '/api/token/list' || pathname === '/api/token/search') return pageResult(tokenRecords)
  if (pathname === '/api/token/1' || pathname === '/api/token/2') return ok(tokenRecords.find((item) => pathname.endsWith(String(item.id))))
  if (pathname.endsWith('/key')) return ok({ key: 'sk-full-visual-test-key-long-value' })
  if (pathname === '/api/user/models') return ok(longModelList.split(','))
  if (pathname === '/api/user/self/groups') return ok({ default: { desc: 'default', ratio: 1 }, auto: { desc: 'auto', ratio: 1 } })
  if (pathname === '/api/system/options') return ok([])

  if (pathname === '/api/channel/list') return pageResult(channelRecords)
  if (pathname === '/api/channel/search') return ok(channelRecords)
  if (pathname === '/api/channel/models') return ok(longModelList.split(','))
  if (pathname === '/api/channel/all_groups') return ok(['default'])
  if (pathname.startsWith('/api/channel/test')) return ok(120)
  if (pathname.startsWith('/api/channel/fetch')) return ok(longModelList.split(','))
  if (pathname === '/api/channel/multi_key/manage') {
    return ok({
      total: 3,
      enabled_count: 2,
      manual_disabled_count: 1,
      auto_disabled_count: 0,
      keys: [
        { key_preview: 'sk-...1111', status: 1, index: 0 },
        { key_preview: 'sk-...2222', status: 2, index: 1, reason: 'manual' },
      ],
    })
  }

  if (pathname === '/api/user/list') return pageResult(userRecords)
  if (pathname === '/api/user/current') {
    return ok({
      id: 1,
      username: 'root',
      displayName: 'Root User',
      role: 100,
      group: 'default',
      quota: 99985107,
      usedQuota: 5432,
      requestCount: 2,
      email: '',
      setting: '{}',
    })
  }
  if (pathname === '/api/user/settings') return ok({ language: 'zh' })
  if (pathname.startsWith('/api/user-role/user/')) return ok([])
  if (pathname === '/api/role/list') return ok([{ id: 1, name: '普通用户' }, { id: 2, name: '管理员' }])

  if (pathname === '/api/checkin/status') {
    return ok({
      enabled: true,
      min_quota: 10,
      max_quota: 50,
      stats: {
        checked_today: false,
        checkin_count: 1,
        total_quota: 36,
        days_in_month: 30,
        checked_dates: ['2026-06-01'],
      },
    })
  }

  if (pathname === '/api/enum/list') {
    return ok({
      ApiType: [{ code: 6, value: 6, label: 'Ollama' }, { code: 58, value: 58, label: '58' }],
      ChannelStatus: [{ code: 1, value: 1, label: '已启用' }, { code: 0, value: 0, label: '已禁用' }],
      KeyStatus: [{ code: 1, value: 1, label: '已启用' }, { code: 2, value: 2, label: '已禁用' }],
      UserStatus: [{ code: 1, value: 1, label: '已启用' }, { code: 2, value: 2, label: '已禁用' }],
    })
  }
  if (pathname.startsWith('/api/enum/')) return ok([])

  if (pathname.startsWith('/api/dashboard/admin/overview')) {
    return ok({
      summary: {
        totalQuota: 0,
        amountEstimate: 9709,
        totalBalance: 100234671,
        totalRequests: 1,
        totalTokens: 150,
        activeUsers: 1,
        totalUsers: 5,
        enabledApiKeys: 4,
        totalApiKeys: 5,
        enabledChannels: 4,
        avgResponseTime: 0,
      },
      platformTrend: [],
      modelDistribution: [],
      recentCalls: [],
      topModels: [],
      topUsers: [],
    })
  }
  if (pathname.startsWith('/api/dashboard/admin/models')) {
    return ok({ summary: { totalRequests: 1, totalQuota: 0, totalTokens: 150 }, trend: [], distribution: [], details: [], total: 0 })
  }
  if (pathname.startsWith('/api/dashboard/admin/users')) {
    return ok({ summary: { totalUsers: 5, activeUsers: 1, totalRequests: 1, totalQuota: 0, totalTokens: 150 }, activityTrend: [], distribution: [], ranking: [] })
  }
  if (pathname.startsWith('/api/dashboard/self/')) {
    return ok({
      balance: 99985107,
      usedQuota: 5432,
      totalQuota: 0,
      totalRequests: 1,
      totalTokens: 150,
      enabledTokenCount: 4,
      tokenCount: 5,
      tokenTrend: [],
      recentUsage: [],
      summary: { totalRequests: 1, totalQuota: 0, totalTokens: 150 },
      trend: [],
      distribution: [],
      details: [],
      total: 0,
    })
  }

  if (pathname.includes('/api/log')) return emptyPage()
  if (pathname.includes('/api/topup')) return emptyPage()
  if (pathname.includes('/api/model')) return emptyPage()
  if (pathname.includes('/api/vendor')) return emptyPage()
  if (pathname.includes('/api/pricing')) return ok([])
  if (pathname.includes('/api/menu')) return ok([])
  if (pathname.includes('/api/redemption')) return emptyPage()
  if (pathname.includes('/api/option')) return ok([])
  if (pathname.includes('/api/setting')) return ok([])
  if (pathname.includes('/api/payment')) return ok({})

  return ok({})
}

function slug(value) {
  return value.replace(/[^a-zA-Z0-9_-]+/g, '-').replace(/^-|-$/g, '').slice(0, 90) || 'root'
}

async function waitForReady(page) {
  await page.waitForLoadState('domcontentloaded', { timeout: 15000 }).catch(() => {})
  await page.waitForTimeout(250)
}

async function setupContext(browser, viewport, theme) {
  const context = await browser.newContext({
    viewport: { width: viewport.width, height: viewport.height },
    deviceScaleFactor: 1,
    colorScheme: theme,
  })

  await context.addInitScript(({ selectedTheme }) => {
    localStorage.setItem('token', 'visual-qa-token')
    localStorage.setItem('uid', '1')
    localStorage.setItem('user', JSON.stringify({ id: 1, username: 'root', role: 100, group: 'default', status: 1 }))
    localStorage.setItem('vite-ui-theme', selectedTheme)
    localStorage.setItem('app-locale', 'zh-CN')
    localStorage.setItem('api-key-column-settings', JSON.stringify({
      selection: true,
      id: true,
      name: true,
      key: true,
      status: true,
      quota: true,
      group: true,
      modelLimits: true,
      allowIps: true,
      createdTime: true,
      accessedTime: true,
      expiredTime: true,
      actions: true,
    }))
  }, { selectedTheme: theme })

  await context.route('**/token-api/**', async (route) => {
    await route.fulfill({
      status: 200,
      contentType: 'application/json',
      body: JSON.stringify(apiResponseFor(route.request().url())),
    })
  })

  return context
}

async function performInteraction(page, interaction) {
  if (interaction === 'create-dialog') {
    const buttons = await page.locator('.content-header .el-button').all().catch(() => [])
    if (buttons.length > 0) {
      await buttons[buttons.length - 1].click({ timeout: 1200 }).catch(() => {})
      await page.waitForTimeout(150)
    }
  }

  if (interaction === 'column-dropdown') {
    const locator = page.locator('.content-header .el-button').first()
    if (await locator.count().catch(() => 0)) {
      await locator.click({ timeout: 1200 }).catch(() => {})
      await page.waitForTimeout(150)
    }
  }

  if (interaction === 'filter-dropdown') {
    const locator = page.locator('.filter-section .el-select').first()
    if (await locator.count().catch(() => 0)) {
      await locator.click({ timeout: 1200 }).catch(() => {})
      await page.waitForTimeout(150)
    }
  }

  if (interaction === 'row-more-dropdown') {
    const locator = page.locator('.el-table__fixed-right .el-dropdown .el-button').first()
    if (await locator.count().catch(() => 0)) {
      await locator.click({ timeout: 1200 }).catch(() => {})
      await page.waitForTimeout(150)
    }
  }

  if (interaction === 'tabs') {
    const tabs = page.locator('.dashboard-tabs .el-tabs__item')
    if ((await tabs.count().catch(() => 0)) > 1) {
      await tabs.nth(1).click({ timeout: 1200 }).catch(() => {})
      await page.waitForTimeout(150)
    }
  }
}

async function collectIssues(page, meta) {
  return page.evaluate((meta) => {
    const issues = []
    const root = document.documentElement
    const viewport = { width: window.innerWidth, height: window.innerHeight }
    const isDark = root.classList.contains('dark')
    const visible = (el) => {
      const rect = el.getBoundingClientRect()
      const style = getComputedStyle(el)
      return rect.width > 1 && rect.height > 1 && style.display !== 'none' && style.visibility !== 'hidden' && rect.bottom > 0 && rect.top < window.innerHeight
    }
    const box = (el) => {
      const rect = el.getBoundingClientRect()
      return {
        x: Math.round(rect.x),
        y: Math.round(rect.y),
        width: Math.round(rect.width),
        height: Math.round(rect.height),
        right: Math.round(rect.right),
        bottom: Math.round(rect.bottom),
      }
    }
    const add = (issue) => {
      issues.push({
        ...issue,
        route: meta.route,
        theme: meta.theme,
        viewport: meta.viewport,
        state: meta.state || 'default',
      })
    }
    const rgb = (value) => {
      const match = value.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)(?:,\s*([0-9.]+))?/)
      if (!match) return null
      return {
        r: Number(match[1]),
        g: Number(match[2]),
        b: Number(match[3]),
        a: match[4] == null ? 1 : Number(match[4]),
      }
    }

    if (document.body.scrollWidth > viewport.width + 4) {
      add({
        type: 'horizontal-overflow',
        severity: meta.viewport.startsWith('mobile') ? 'high' : 'medium',
        description: '页面出现横向溢出，移动端或窄桌面会需要横向拖动。',
        evidence: { bodyScrollWidth: document.body.scrollWidth, viewportWidth: viewport.width },
        likelyCause: '固定宽度表格、工具栏或分页未做响应式收敛。',
        recommendation: '为页面容器设置 min-width: 0；表格外层保留横向滚动；移动端将筛选区和分页改成纵向。'
      })
    }

    if (isDark) {
      const largeLightBlocks = [...document.querySelectorAll('body *')]
        .filter(visible)
        .map((el) => {
          const rect = el.getBoundingClientRect()
          const area = rect.width * rect.height
          if (area < 36000) return null
          const color = rgb(getComputedStyle(el).backgroundColor)
          if (!color || color.a < 0.9) return null
          if (String(el.className).includes('el-loading-mask')) return null
          if (color.r > 220 && color.g > 220 && color.b > 220) {
            return {
              selector: el.className ? `.${String(el.className).trim().split(/\s+/).join('.')}` : el.tagName.toLowerCase(),
              background: getComputedStyle(el).backgroundColor,
              area: Math.round(area),
              box: box(el),
            }
          }
          return null
        })
        .filter(Boolean)
        .slice(0, 8)
      for (const block of largeLightBlocks) {
        add({
          type: 'dark-light-block',
          severity: block.area > 200000 ? 'high' : 'medium',
          description: '暗色主题下存在大面积浅色模块或浅色边缘。',
          evidence: block,
          likelyCause: '组件 scoped 样式写死 #fff/#f5f7fa 或渐变浅色背景。',
          recommendation: '改用 var(--panel-surface)、var(--panel-muted)、var(--panel-border) 等主题变量。'
        })
      }
    }

    const tables = [...document.querySelectorAll('.el-table')].filter(visible)
    for (const table of tables) {
      const tableBox = box(table)
      const fixedRight = table.querySelector('.el-table__fixed-right')
      if (fixedRight && visible(fixedRight)) {
        const actionCells = [...fixedRight.querySelectorAll('.el-table__body .cell')].filter(visible)
        for (const cell of actionCells) {
          const controls = [...cell.querySelectorAll('.el-button, .el-dropdown')].filter(visible)
          if (controls.length >= 3) {
            const rows = new Set(controls.map((control) => Math.round(control.getBoundingClientRect().top)))
            if (rows.size > 1) {
              add({
                type: 'action-buttons-wrap',
                severity: 'high',
                description: '表格操作列按钮换行或竖向堆叠。',
                evidence: { text: cell.innerText.trim().slice(0, 120), controlCount: controls.length, box: box(cell) },
                likelyCause: '固定操作列宽度不足，且一次展示过多文字按钮。',
                recommendation: '保留 1-2 个主操作，把低频操作收进更多菜单；操作列设置稳定宽度并禁止按钮换行。'
              })
            } else if (controls.length > 3) {
              add({
                type: 'action-density',
                severity: 'medium',
                description: '琛ㄦ牸鎿嶄綔鍒椾竴娆″睍绀鸿繃澶氭搷浣滐紝瑙嗚鑺傚鍋忔嫢鎸ゃ€?',
                evidence: { text: cell.innerText.trim().slice(0, 120), controlCount: controls.length, box: box(cell) },
                likelyCause: '楂橀鎿嶄綔鍜屼綆棰戠鐞嗘搷浣滄贩鍦ㄥ悓涓€鍥哄畾鍒椾腑銆?',
                recommendation: '淇濈暀 1-2 涓富鎿嶄綔锛屽皢鍒嗛厤銆佹彁鍗囥€佸垹闄ゃ€佽皟棰濈瓑浣庨鎿嶄綔鏀惰繘鏇村鑿滃崟銆?'
              })
            }
          }
        }
      }

      const cells = [...table.querySelectorAll('.el-table__body td .cell, .el-table__header th .cell')].filter(visible)
      for (const cell of cells) {
        if (cell.scrollWidth > cell.clientWidth + 6) {
          add({
            type: 'table-cell-overflow',
            severity: 'medium',
            description: '表格单元格内容超出可视宽度，存在截断或重叠风险。',
            evidence: { text: cell.innerText.trim().slice(0, 120), clientWidth: cell.clientWidth, scrollWidth: cell.scrollWidth, box: box(cell) },
            likelyCause: '列宽不足、长文本未配置 tooltip/ellipsis，或固定列与主表宽度竞争。',
            recommendation: '为长文本列设置 show-overflow-tooltip 或 ellipsis；增大关键列 min-width；操作列收敛。'
          })
        }
      }

      if (meta.viewport.startsWith('mobile') && tableBox.width > viewport.width - 8) {
        add({
          type: 'mobile-wide-table',
          severity: 'medium',
          description: '移动端表格宽度接近或超过视口。',
          evidence: { table: tableBox, viewport },
          likelyCause: '桌面表格直接复用到移动端。',
          recommendation: '移动端保留表格横向滚动容器，筛选/分页纵向排列，避免页面整体横向滚动。'
        })
      }
    }

    const labels = [...document.querySelectorAll('.el-form-item__label')].filter(visible)
    for (const label of labels) {
      const text = label.innerText.trim()
      if (text.length >= 8 && label.getBoundingClientRect().height > 34) {
        add({
          type: 'form-label-wrap',
          severity: 'high',
          description: '弹窗或表单 label 发生多行换行。',
          evidence: { text, box: box(label) },
          likelyCause: 'label-width 固定过窄，长中文说明直接放在 label 中。',
          recommendation: '增加弹窗 label-width；把补充说明移到表单项 hint；label 保持短词。'
        })
      }
    }

    const buttons = [...document.querySelectorAll('.el-button')].filter(visible)
    for (const button of buttons) {
      if (button.scrollWidth > button.clientWidth + 4 || button.getBoundingClientRect().height > 42) {
        add({
          type: 'button-content-pressure',
          severity: 'medium',
          description: '按钮内容挤压、换行或高度异常。',
          evidence: { text: button.innerText.trim(), clientWidth: button.clientWidth, scrollWidth: button.scrollWidth, box: box(button) },
          likelyCause: '按钮文字过长或容器宽度不足。',
          recommendation: '使用图标按钮/更多菜单/短文案；为按钮组设置 flex-wrap: nowrap。'
        })
      }
    }

    const headings = [...document.querySelectorAll('h1, .page-title')].filter(visible)
    for (const heading of headings) {
      const inConsole = meta.route.startsWith('/app/')
      const size = Number.parseFloat(getComputedStyle(heading).fontSize)
      if (inConsole && !meta.viewport.startsWith('mobile') && (size < 20 || size > 36)) {
        add({
          type: 'heading-scale',
          severity: 'low',
          description: '页面标题字号偏离控制台信息层级。',
          evidence: { text: heading.innerText.trim(), fontSize: size, box: box(heading) },
          likelyCause: '各页面局部样式未统一 page-title 尺寸。',
          recommendation: '统一控制台页面标题为 24-28px，卡片标题为 16-18px。'
        })
      }
      if (inConsole && meta.viewport.startsWith('mobile') && size > 30) {
        add({
          type: 'mobile-heading-too-large',
          severity: 'low',
          description: '移动端标题过大。',
          evidence: { text: heading.innerText.trim(), fontSize: size, box: box(heading) },
          likelyCause: '标题未设置移动端尺寸。',
          recommendation: '移动端将页面标题收敛到 22-26px。'
        })
      }
    }

    return issues
  }, meta)
}

async function auditRoute(page, scenario) {
  const url = `${baseUrl}${scenario.route}`
  const allIssues = []

  async function auditState(state) {
    const stateScenario = { ...scenario, state }
    const issues = await collectIssues(page, stateScenario)
    let screenshotPath = null
    if ((issues.length > 0 || fullScreenshots) && screenshotCount < screenshotLimit) {
      screenshotPath = path.join(outputDir, `${slug(`${scenario.theme}-${scenario.viewport}-${scenario.route}-${state}`)}.png`)
      await page.screenshot({ path: screenshotPath, fullPage: fullScreenshots, timeout: 5000 }).catch(() => {})
      screenshotCount += 1
    }
    allIssues.push(...issues.map((issue) => ({
      ...issue,
      screenshot: screenshotPath ? path.relative(root, screenshotPath).replaceAll('\\', '/') : null,
    })))
  }

  await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 20000 })
  await waitForReady(page)
  await auditState('default')

  for (const interaction of routeInteractions[scenario.route] || []) {
    await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 20000 })
    await waitForReady(page)
    await performInteraction(page, interaction)
    await waitForReady(page)
    await auditState(interaction)
  }

  return allIssues
}

function withTimeout(promise, timeoutMs, message) {
  let timeout
  const timer = new Promise((_, reject) => {
    timeout = setTimeout(() => reject(new Error(message)), timeoutMs)
  })
  return Promise.race([promise, timer]).finally(() => {
    if (timeout) clearTimeout(timeout)
  })
}

async function safeClose(closePromise, label) {
  await withTimeout(
    closePromise.catch(() => {}),
    2000,
    `${label} close timed out`
  ).catch(() => {})
}

function writeReport(allIssues, themesToAudit, viewportsToAudit) {
  const report = {
    generatedAt: new Date().toISOString(),
    baseUrl,
    themes: themesToAudit,
    viewports: viewportsToAudit,
    focusMode,
    routes: routeFilter ? { routeFilter } : focusMode ? { focusRoutes } : { publicRoutes, appRoutes },
    issueCount: allIssues.length,
    issues: allIssues,
  }

  const reportPath = path.join(outputDir, 'visual-qa-report.json')
  fs.writeFileSync(reportPath, JSON.stringify(report, null, 2))
  return reportPath
}

async function main() {
  ensureOutputDir()
  const { chromium } = await loadPlaywright()
  const executablePath = getChromePath()
  const browser = await chromium.launch({
    headless: true,
    executablePath,
  })

  const routesToAudit = (routeFilter || (focusMode ? focusRoutes : [...publicRoutes, ...appRoutes]))
    .filter((route) => route.startsWith('/'))
  const themesToAudit = (themeFilter || themes).filter((theme) => themes.includes(theme))
  const viewportsToAudit = viewportFilter
    ? viewports.filter((viewport) => viewportFilter.includes(viewport.name))
    : viewports
  const allIssues = []
  try {
  for (const theme of themesToAudit) {
    for (const viewport of viewportsToAudit) {
      const context = await setupContext(browser, viewport, theme)
      for (const route of routesToAudit) {
        const page = await context.newPage()
        const scenario = { route, theme, viewport: viewport.name }
        try {
          const issues = await withTimeout(
            auditRoute(page, scenario),
            12000,
            `route audit timed out: ${theme} ${viewport.name} ${route}`
          )
          allIssues.push(...issues)
          fs.writeFileSync(path.join(outputDir, 'visual-qa-report.partial.json'), JSON.stringify({ issueCount: allIssues.length, issues: allIssues }, null, 2))
          console.log(`${issues.length ? 'FAIL' : 'PASS'} ${theme} ${viewport.name} ${route} (${issues.length})`)
          if (allIssues.length >= maxIssues) {
            console.log(`Stopping early after ${allIssues.length} issues. Use --max-issues=N to change the limit.`)
            break
          }
        } catch (error) {
          allIssues.push({
            route,
            theme,
            viewport: viewport.name,
            type: 'route-crash',
            severity: 'high',
            description: '页面审计过程中加载或交互失败。',
            evidence: { message: error?.message || String(error) },
            likelyCause: '路由运行时异常、mock 数据缺字段或页面加载超时。',
            recommendation: '先修复路由运行错误，再重新运行视觉审计。',
            screenshot: null,
          })
          fs.writeFileSync(path.join(outputDir, 'visual-qa-report.partial.json'), JSON.stringify({ issueCount: allIssues.length, issues: allIssues }, null, 2))
          console.log(`ERROR ${theme} ${viewport.name} ${route}`)
          if (allIssues.length >= maxIssues) {
            console.log(`Stopping early after ${allIssues.length} issues. Use --max-issues=N to change the limit.`)
            break
          }
        } finally {
          await safeClose(page.close(), 'page')
        }
      }
      await safeClose(context.close(), 'context')
      if (allIssues.length >= maxIssues) break
    }
    if (allIssues.length >= maxIssues) break
  }
  } finally {
    writeReport(allIssues, themesToAudit, viewportsToAudit)
    await safeClose(browser.close(), 'browser')
  }

  const reportPath = path.join(outputDir, 'visual-qa-report.json')

  console.log(`Visual QA issues: ${allIssues.length}`)
  console.log(`Report: ${path.relative(root, reportPath)}`)

  if (allIssues.length > 0) {
    process.exit(1)
  }
  process.exit(0)
}

main().catch((error) => {
  console.error(error)
  process.exit(1)
})
