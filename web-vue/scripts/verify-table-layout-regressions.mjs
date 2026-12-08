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

function cssRuleBodies(source, selector) {
  const bodies = []
  let offset = 0

  while (offset < source.length) {
    const selectorStart = source.indexOf(selector, offset)
    if (selectorStart === -1) break

    const bodyStart = source.indexOf('{', selectorStart)
    if (bodyStart === -1) break

    let depth = 0
    let bodyEnd = -1
    for (let i = bodyStart; i < source.length; i += 1) {
      const char = source[i]
      if (char === '{') depth += 1
      if (char === '}') depth -= 1
      if (depth === 0) {
        bodyEnd = i
        break
      }
    }

    if (bodyEnd === -1) break

    bodies.push(source.slice(bodyStart + 1, bodyEnd))
    offset = bodyEnd + 1
  }

  return bodies
}

function assertTableSectionUsesElementScroll(relativePath) {
  const source = read(relativePath)
  const tableSectionBodies = cssRuleBodies(source, '.table-section')
  assert(tableSectionBodies.length > 0, `${relativePath} should define a table-section layout rule`)

  for (const body of tableSectionBodies) {
    assert(
      !/overflow-x\s*:\s*auto\s*;/.test(body),
      `${relativePath} must not put horizontal scrolling on .table-section because it breaks Element Plus fixed columns`
    )
  }

  assert(
    source.includes('.table-section :deep(.el-table)') &&
      source.includes('width: 100%;'),
    `${relativePath} should leave horizontal scrolling to Element Plus' table internals`
  )
}

for (const relativePath of [
  'src/features/keys/Keys.vue',
  'src/features/channels/Channels.vue',
  'src/features/users/Users.vue',
]) {
  assertTableSectionUsesElementScroll(relativePath)
}

const dashboard = read('src/features/dashboard/Dashboard.vue')
const globalStyles = read('src/style.css')
assert(
  cssRuleBodies(dashboard, '.dashboard-tabs :deep(.el-tabs__header)').some((body) =>
    /padding-left\s*:\s*(1[26]|2[04])px\s*;/.test(body)
  ),
  'Dashboard tabs header should reserve left breathing room so the active state is not clipped'
)
assert(
  cssRuleBodies(dashboard, '.dashboard-tabs :deep(.el-tabs__nav-wrap)').some((body) =>
    /overflow\s*:\s*visible\s*;/.test(body)
  ),
  'Dashboard tabs nav-wrap should allow the active tab styling to render fully'
)
assert(
  cssRuleBodies(dashboard, '.dashboard-tabs :deep(.el-tabs__nav-scroll)').some((body) =>
    /overflow\s*:\s*visible\s*;/.test(body)
  ),
  'Dashboard tabs nav-scroll should allow the active tab styling to render fully'
)

const keys = read('src/features/keys/Keys.vue')
const zh = read('src/locales/zh-CN.ts')
const en = read('src/locales/en-US.ts')
assert(!keys.includes('鏇村'), 'Keys more-action button should not render mojibake text')
assert(keys.includes("t('keys.actions.more')"), 'Keys more-action button should use the localized more label')
assert(/keys:\s*\{[\s\S]*?actions:\s*\{[\s\S]*?more:\s*'更多'/.test(zh), 'zh-CN should define keys.actions.more')
assert(/keys:\s*\{[\s\S]*?actions:\s*\{[\s\S]*?more:\s*'More'/.test(en), 'en-US should define keys.actions.more')
assert(globalStyles.includes('--table-fixed-cell-bg'), 'global styles should define an opaque fixed-column body background token')
assert(globalStyles.includes('--table-fixed-header-bg'), 'global styles should define an opaque fixed-column header background token')
assert(globalStyles.includes('--table-fixed-striped-bg'), 'global styles should define an opaque fixed-column striped-row background token')
assert(
  globalStyles.includes('.el-table-fixed-column--right') &&
    globalStyles.includes('background: var(--table-fixed-cell-bg) !important'),
  'fixed table columns should use an opaque body background so scrolled data cannot show through'
)
assert(
  globalStyles.includes('background: var(--table-fixed-header-bg) !important') &&
    globalStyles.includes('background: var(--table-fixed-striped-bg) !important'),
  'fixed table column headers and striped rows should also use opaque backgrounds'
)
assert(
  globalStyles.includes('.dark #app .el-table :is(.el-table-fixed-column--right, .el-table-fixed-column--left)') &&
    globalStyles.includes('.dark #app .el-table th:is(.el-table-fixed-column--right, .el-table-fixed-column--left)'),
  'dark mode fixed table column backgrounds need dark-specific selectors to beat global dark table overrides'
)
assert(
  globalStyles.includes('html.dark body #app .el-table.el-table--border .el-table__header-wrapper tr th.el-table__cell.el-table-fixed-column--right') &&
    globalStyles.includes('html.dark body #app .el-table.el-table--border .el-table__body-wrapper tr.el-table__row td.el-table__cell.el-table-fixed-column--right'),
  'dark mode fixed table column backgrounds need high-specificity selectors to beat the broad .dark #app :is(...) table override'
)

console.log('table layout regression checks passed')
