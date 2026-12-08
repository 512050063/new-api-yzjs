import fs from 'node:fs'
import path from 'node:path'
import url from 'node:url'

const root = path.resolve(path.dirname(url.fileURLToPath(import.meta.url)), '..')

function read(relativePath) {
  return fs.readFileSync(path.join(root, relativePath), 'utf8')
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message)
  }
}

const keysVue = read('src/features/keys/Keys.vue')

assert(
  keysVue.includes('label-position="top"'),
  'API Key dialog form should use top labels so short labels do not reserve a large empty left column',
)
assert(
  !keysVue.includes('label-width="150px" class="key-dialog-form"'),
  'API Key dialog form should not use the old 150px left label column',
)
assert(
  keysVue.includes('key-dialog-expiry-grid') && keysVue.includes('key-dialog-quota-grid'),
  'API Key dialog should group expiry and quota controls with compact grid layouts',
)
assert(
  keysVue.includes('access-control-form-item'),
  'API Key dialog should render model/IP access fields as full-width stacked form items',
)
assert(
  keysVue.includes("t('keys.form.accessControl')"),
  'API Key dialog should use an access-control divider before model/IP limits instead of repeating quota settings',
)
assert(
  keysVue.includes("t('keys.form.modelLimitsTitle')") &&
    keysVue.includes("t('keys.form.allowIpsTitle')"),
  'API Key dialog should use short field labels instead of sentence-length labels',
)
assert(
  !keysVue.includes(':label="t(\'keys.form.modelLimits\')"') &&
    !keysVue.includes(':label="t(\'keys.form.allowIps\')"'),
  'API Key dialog should not put long explanatory text in the narrow label column',
)

for (const localePath of ['src/locales/zh-CN.ts', 'src/locales/en-US.ts']) {
  const locale = read(localePath)
  assert(
    locale.includes('modelLimitsTitle:') && locale.includes('allowIpsTitle:'),
    `${localePath} should define concise labels for model/IP access fields`,
  )
  assert(
    locale.includes('accessControl:'),
    `${localePath} should define an access-control section label`,
  )
}

console.log('key dialog form layout verification passed')
