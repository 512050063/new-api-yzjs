import fs from 'node:fs'
import path from 'node:path'
import url from 'node:url'

const root = path.resolve(path.dirname(url.fileURLToPath(import.meta.url)), '..')

const read = (file) => fs.readFileSync(path.join(root, file), 'utf8')

const style = read('src/style.css')
const homeDesign = read('src/features/home/home-design.ts')
const heroSection = read('src/features/home/components/HeroSection.vue')

const requiredDarkSurfaceSelectors = [
  '.keys-container',
  '.channels-container',
  '.models-container',
  '.model-pricing-container',
  '.users-container',
  '.roles-container',
  '.menus-container',
  '.redemption-codes-container',
  '.recharge-orders-container',
  '.system-settings-container',
  '.payment-settings-container',
  '.common-logs-container',
  '.task-logs-container',
  '.filter-section',
  '.el-card',
  '.el-table',
  '.el-input__wrapper',
  '.el-select__wrapper',
  '.el-date-editor',
  '.el-dialog',
]

const requiredStylePatterns = [
  '--el-fill-color-blank',
  '--el-border-color',
  '--el-border-color-light',
  '--el-text-color-placeholder',
  '.dark #app :is(',
  '.dark .el-popper',
  '.dark .el-picker-panel',
  '.el-button .el-icon',
  '.el-menu-item .el-icon',
  '.el-sub-menu__title .el-icon',
  '.el-dropdown-menu__item .el-icon',
  '.el-icon svg',
]

const failures = []

for (const selector of requiredDarkSurfaceSelectors) {
  if (!style.includes(selector)) {
    failures.push(`dark surface override missing selector ${selector}`)
  }
}

for (const pattern of requiredStylePatterns) {
  if (!style.includes(pattern)) {
    failures.push(`global dark/icon style missing "${pattern}"`)
  }
}

if (heroSection.includes('provider-chip') || heroSection.includes('provider-dot')) {
  failures.push('homepage provider wall still uses text chips instead of icon marks')
}

for (const pattern of ['provider-logo-grid', 'provider-logo-item', 'provider-logo-mark']) {
  if (!heroSection.includes(pattern)) {
    failures.push(`homepage provider icon wall missing "${pattern}"`)
  }
}

for (const pattern of ['mark:', 'accent:', 'tone:', '30+']) {
  if (!homeDesign.includes(pattern)) {
    failures.push(`provider metadata missing "${pattern}"`)
  }
}

if (failures.length > 0) {
  console.error('Dark UI audit failed:')
  for (const failure of failures) console.error(`- ${failure}`)
  process.exit(1)
}

console.log('Dark UI audit passed')
