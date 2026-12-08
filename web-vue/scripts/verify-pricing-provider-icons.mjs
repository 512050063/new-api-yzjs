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

const filesThatRenderPricingModels = [
  'src/features/pricing/components/ModelCard.vue',
  'src/features/pricing/components/PricingTable.vue',
  'src/features/pricing/components/ModelDetails.vue',
]

for (const file of filesThatRenderPricingModels) {
  const content = read(file)
  assert(
    content.includes('ProviderMark'),
    `${file} should render provider icons through ProviderMark instead of raw vendor_icon text`,
  )
  assert(
    !content.includes('{{ vendorIcon }}') && !content.includes('{{ row.vendor_icon }}') && !content.includes('{{ model.vendor_icon }}'),
    `${file} should not render vendor_icon as visible text`,
  )
}

const resolver = read('src/features/pricing/lib/provider-icons.ts')
assert(
  resolver.includes("'deepseek.color'") && resolver.includes("'deepseek'"),
  'provider icon resolver should normalize DeepSeek.Color to the DeepSeek brand icon',
)
assert(
  resolver.includes('isImageIcon'),
  'provider icon resolver should keep URL/data icons available when backend provides official image assets',
)

console.log('pricing provider icon verification passed')
