import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const __dirname = dirname(fileURLToPath(import.meta.url))
const componentPath = resolve(__dirname, '../src/features/wallet/components/WalletStatsCard.vue')
const source = readFileSync(componentPath, 'utf8')

const checks = [
  {
    name: 'wallet stats imports the shared CNY amount formatter',
    pass: source.includes("import { formatYuanAmount } from '@/utils/format'")
  },
  {
    name: 'wallet stats does not use compact K/M quota formatter',
    pass: !source.includes('const formatQuota =')
  },
  {
    name: 'current balance uses full CNY amount display',
    pass: source.includes('formatYuanAmount(props.user?.quota ?? 0)')
  },
  {
    name: 'total usage uses full CNY amount display',
    pass: source.includes('formatYuanAmount(props.user?.usedQuota ?? 0)')
  }
]

const failed = checks.filter(check => !check.pass)

if (failed.length > 0) {
  console.error('Wallet amount format verification failed:')
  for (const check of failed) {
    console.error(`- ${check.name}`)
  }
  process.exit(1)
}

console.log('Wallet amount format verification passed.')
