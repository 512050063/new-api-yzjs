import fs from 'node:fs'
import path from 'node:path'
import url from 'node:url'

const root = path.resolve(path.dirname(url.fileURLToPath(import.meta.url)), '..')

const read = (file) => fs.readFileSync(path.join(root, file), 'utf8')

const checks = [
  {
    name: 'home design config includes rotating gateway endpoints',
    file: 'src/features/home/home-design.ts',
    patterns: [
      'homeEndpointOptions',
      '/v1/chat/completions',
      '/v1/responses',
      '/v1/embeddings',
      '/v1/models',
      'endpointSwitchIntervalMs',
      'endpointScrollDurationMs',
      'https://opc.xiangpiaotianxia.cn:8475/token-api',
    ],
  },
  {
    name: 'theme mode menu exposes light dark and system modes',
    file: 'src/components/layout/ThemeModeMenu.vue',
    patterns: [
      'layout.theme.light',
      'layout.theme.dark',
      'layout.theme.system',
      'layout.theme.currentSystem',
      "setTheme('light')",
      "setTheme('dark')",
      "setTheme('system')",
      'resolvedTheme',
    ],
  },
  {
    name: 'hero renders centered gateway with shine endpoint wheel and providers',
    file: 'src/features/home/components/HeroSection.vue',
    patterns: [
      '统一的',
      'AI API 中转网关',
      'shine-text',
      'HeroEndpointBar',
      'provider-logo-wall',
      'prefers-reduced-motion',
      '获取密钥',
      '查看文档',
    ],
  },
  {
    name: 'endpoint bar renders fixed base url and animated suffix wheel',
    file: 'src/features/home/components/HeroEndpointBar.vue',
    patterns: [
      'homeEndpointOptions',
      'endpoint-wheel',
      'endpoint-wheel-item',
      'setInterval',
      'document.visibilityState',
      'prefers-reduced-motion',
      'copyEndpoint',
    ],
  },
  {
    name: 'public header uses glass navigation and shared theme menu',
    file: 'src/components/layout/PublicHeader.vue',
    patterns: [
      'ThemeModeMenu',
      'public-header-glass',
      'backdrop-filter: blur(16px)',
      '中转站 API',
      '模型广场',
      '控制台',
    ],
  },
  {
    name: 'app header uses shared theme menu',
    file: 'src/components/layout/AppHeader.vue',
    patterns: [
      'ThemeModeMenu',
      'app-header-glass',
      'backdrop-filter: blur(16px)',
    ],
  },
  {
    name: 'console shell uses compact lcodex-style sidebar and card surface',
    file: 'src/components/layout/AppSidebar.vue',
    patterns: [
      'width: 180px',
      'border-radius: 8px',
      '--panel-surface',
      '--panel-border',
    ],
  },
  {
    name: 'global tokens include lcodex-style theme variables',
    file: 'src/style.css',
    patterns: [
      '--glass-bg',
      '--glass-blur',
      '--radius-panel',
      '--radius-pill',
      '--brand-orange',
      '--panel-surface',
      '--panel-border',
      '--home-bg',
      '--home-text',
      '--home-muted',
      '--home-shine-highlight',
    ],
  },
  {
    name: 'theme store syncs html class and native color scheme',
    file: 'src/stores/theme.ts',
    patterns: [
      "root.classList.add(theme)",
      "root.style.colorScheme = theme",
    ],
  },
  {
    name: 'public style preview exposes console shell for review',
    file: 'src/router/index.ts',
    patterns: [
      '/style-preview/console',
      '@/features/style-preview/ConsoleStylePreview.vue',
      'requiresAuth: false',
    ],
  },
  {
    name: 'console style preview demonstrates lcodex console rhythm',
    file: 'src/features/style-preview/ConsoleStylePreview.vue',
    patterns: [
      'preview-shell',
      'preview-sidebar',
      'preview-header',
      'preview-content',
      'ThemeModeMenu',
      'width: 180px',
      'padding: 24px',
      'border-radius: var(--radius-panel)',
      'backdrop-filter: blur(16px)',
    ],
  },
]

const failures = []

for (const check of checks) {
  const fullPath = path.join(root, check.file)
  if (!fs.existsSync(fullPath)) {
    failures.push(`${check.name}: missing ${check.file}`)
    continue
  }

  const content = read(check.file)
  for (const pattern of check.patterns) {
    if (!content.includes(pattern)) {
      failures.push(`${check.name}: missing "${pattern}" in ${check.file}`)
    }
  }
}

if (failures.length > 0) {
  console.error('Home design verification failed:')
  for (const failure of failures) console.error(`- ${failure}`)
  process.exit(1)
}

console.log('Home design verification passed')
