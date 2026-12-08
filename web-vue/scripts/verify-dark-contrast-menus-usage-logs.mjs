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

const menus = read('src/features/menus/Menus.vue')
const usageLogsCommon = read('src/features/usage-logs/Common.vue')

assert(
  menus.includes('var(--panel-surface)'),
  'menus page should use dark-aware panel surface instead of a hard-coded white tree section',
)

assert(
  menus.includes('color: var(--home-text);'),
  'menus page should use a dark-aware text color for tree labels',
)

assert(
  usageLogsCommon.includes('.time-text') && usageLogsCommon.includes('color: var(--home-text);'),
  'usage logs time column should use a dark-aware text color',
)

assert(
  usageLogsCommon.includes('.text-muted') && usageLogsCommon.includes('var(--home-muted)'),
  'usage logs muted text should use a dark-aware muted color',
)

console.log('dark contrast verification passed')
