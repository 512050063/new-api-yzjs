import { readFileSync } from 'node:fs'
import { resolve } from 'node:path'

const file = resolve('src/features/api-docs/ApiDocsSidebar.vue')
const source = readFileSync(file, 'utf8')

const checks = [
  {
    name: 'API docs sidebar exposes a return-home action',
    pass: source.includes('返回首页'),
  },
  {
    name: 'API docs return action always routes to the home page',
    pass: source.includes("router.push('/')"),
  },
]

const failures = checks.filter((check) => !check.pass)

if (failures.length > 0) {
  console.error('API docs return-home verification failed:')
  for (const failure of failures) {
    console.error(`- ${failure.name}`)
  }
  process.exit(1)
}

console.log('API docs return-home verification passed')
