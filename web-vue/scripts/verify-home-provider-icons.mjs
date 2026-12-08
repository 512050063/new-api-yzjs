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

const design = read('src/features/home/home-design.ts')
const hero = read('src/features/home/components/HeroSection.vue')

for (const key of [
  'openai',
  'anthropic',
  'gemini',
  'deepseek',
  'qwen',
  'minimax',
  'more',
]) {
  assert(design.includes(`iconKey: '${key}'`), `homeProviderLogos should include iconKey "${key}"`)
}

for (const oldMark of ["mark: 'AI'", "mark: 'C'", "mark: 'G'", "mark: 'DS'", "mark: '30+'"]) {
  assert(!design.includes(oldMark), `homeProviderLogos should not use letter badge ${oldMark}`)
}

assert(hero.includes('ProviderLogoIcon'), 'HeroSection should render the ProviderLogoIcon component')
assert(hero.includes('provider-logo-icon'), 'HeroSection should expose provider-logo-icon styling')
assert(!hero.includes('provider-logo-mark'), 'HeroSection should not render the old provider-logo-mark letter badge')

console.log('home provider icon verification passed')
