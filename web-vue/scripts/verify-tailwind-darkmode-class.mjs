import fs from 'node:fs'
import path from 'node:path'
import url from 'node:url'

const root = path.resolve(path.dirname(url.fileURLToPath(import.meta.url)), '..')
const tailwindConfig = fs.readFileSync(path.join(root, 'tailwind.config.js'), 'utf8')

if (!tailwindConfig.includes("darkMode: 'class'")) {
  throw new Error('Tailwind dark mode must use class strategy so theme store controls dark variants')
}

console.log('tailwind dark mode verification passed')
