import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const __filename = fileURLToPath(import.meta.url)
const __dirname = dirname(__filename)

const heroSource = readFileSync(
  resolve(__dirname, '../src/features/home/components/HeroSection.vue'),
  'utf8',
)
const headerSource = readFileSync(
  resolve(__dirname, '../src/components/layout/PublicHeader.vue'),
  'utf8',
)

function assertContains(source, needle, message) {
  if (!source.includes(needle)) {
    throw new Error(message)
  }
}

function assertNotContains(source, needle, message) {
  if (source.includes(needle)) {
    throw new Error(message)
  }
}

assertContains(heroSource, "router.push('/api-docs')", '首页“查看文档”按钮应跳转到 /api-docs')
assertNotContains(heroSource, "router.push('/pricing')", '首页“查看文档”按钮不能跳转到模型广场 /pricing')
assertContains(headerSource, "router.push('/api-docs')", '公共头部文档图标按钮应跳转到 /api-docs')
