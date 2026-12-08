import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

const root = resolve(import.meta.dirname, '..')

function read(relativePath) {
  return readFileSync(resolve(root, relativePath), 'utf8')
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message)
  }
}

const globalCss = read('src/style.css')
const billingDialog = read('src/features/wallet/components/dialogs/BillingHistoryDialog.vue')

const darkBlock = globalCss.match(/\.dark\s*\{[\s\S]*?\n\}/)?.[0] ?? ''

assert(
  /--el-fill-color-lighter:\s*rgba\(148,\s*163,\s*195,\s*0\.04\);/.test(darkBlock),
  'dark theme should override --el-fill-color-lighter to a dark translucent fill',
)

assert(
  /--el-fill-color-extra-light:\s*rgba\(148,\s*163,\s*195,\s*0\.03\);/.test(darkBlock),
  'dark theme should override --el-fill-color-extra-light to avoid light Element Plus fallback surfaces',
)

assert(
  /background:\s*var\(--panel-muted\);/.test(billingDialog),
  'billing history record cards should use project dark-aware panel tokens',
)

assert(
  !/background-color:\s*var\(--el-fill-color-lighter\);/.test(billingDialog),
  'billing history record cards should not use --el-fill-color-lighter directly',
)

console.log('wallet billing dark theme verification passed')
