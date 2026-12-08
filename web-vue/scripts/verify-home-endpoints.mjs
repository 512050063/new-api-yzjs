import fs from 'node:fs'
import path from 'node:path'
import url from 'node:url'

const frontendRoot = path.resolve(path.dirname(url.fileURLToPath(import.meta.url)), '..')
const workspaceRoot = path.resolve(frontendRoot, '..')
const homeDesignPath = path.join(frontendRoot, 'src/features/home/home-design.ts')
const relayControllerPath = path.join(
  workspaceRoot,
  'new-api-yzjs/src/main/java/com/newapi/yzjs/controller/RelayController.java',
)

const homeDesign = fs.readFileSync(homeDesignPath, 'utf8')
const relayController = fs.readFileSync(relayControllerPath, 'utf8')

const homeEndpointBlock = homeDesign.match(/homeEndpointOptions\s*=\s*\[([\s\S]*?)\]/)
if (!homeEndpointBlock) {
  console.error('Cannot find homeEndpointOptions in home-design.ts')
  process.exit(1)
}

const displayedEndpoints = [...homeEndpointBlock[1].matchAll(/'([^']+)'/g)].map((match) => match[1])
const backendEndpoints = new Set(
  [...relayController.matchAll(/@(Get|Post|Delete|Put|Patch)Mapping\("([^"]+)"\)/g)]
    .map((match) => match[2])
    .filter((route) => route.startsWith('/v1') || route.startsWith('/v1beta')),
)

const requiredDisplayedEndpoints = [
  '/v1/chat/completions',
  '/v1/completions',
  '/v1/embeddings',
  '/v1/models',
  '/v1/images/generations',
  '/v1/audio/transcriptions',
  '/v1/messages',
]

const failures = []

for (const endpoint of requiredDisplayedEndpoints) {
  if (!displayedEndpoints.includes(endpoint)) {
    failures.push(`missing displayed endpoint: ${endpoint}`)
  }
}

for (const endpoint of displayedEndpoints) {
  if (!backendEndpoints.has(endpoint)) {
    failures.push(`displayed endpoint has no backend route: ${endpoint}`)
  }
}

if (displayedEndpoints.includes('/v1/responses')) {
  failures.push('unsupported endpoint should not be displayed: /v1/responses')
}

if (failures.length > 0) {
  console.error('Home endpoint verification failed:')
  for (const failure of failures) console.error(`- ${failure}`)
  process.exit(1)
}

console.log('Home endpoint verification passed')
