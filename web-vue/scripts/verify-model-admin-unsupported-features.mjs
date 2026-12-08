import { readFileSync } from 'node:fs'
import { dirname, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = dirname(fileURLToPath(import.meta.url))
const modelsPagePath = resolve(__dirname, '../src/features/models/Models.vue')
const modelsApiPath = resolve(__dirname, '../src/features/models/api.ts')
const zhLocalePath = resolve(__dirname, '../src/locales/zh-CN.ts')
const enLocalePath = resolve(__dirname, '../src/locales/en-US.ts')

const modelsPage = readFileSync(modelsPagePath, 'utf8')
const modelsApi = readFileSync(modelsApiPath, 'utf8')
const zhLocale = readFileSync(zhLocalePath, 'utf8')
const enLocale = readFileSync(enLocalePath, 'utf8')

const checks = [
  {
    name: 'model page does not import deprecated deployment or sync APIs',
    pass:
      !modelsPage.includes('previewUpstreamDiff,') &&
      !modelsPage.includes('syncUpstream,') &&
      !modelsPage.includes('listDeployments,'),
  },
  {
    name: 'model page does not call deprecated deployment or sync APIs',
    pass:
      !modelsPage.includes('previewUpstreamDiff()') &&
      !modelsPage.includes('syncUpstream()') &&
      !modelsPage.includes('listDeployments('),
  },
  {
    name: 'deployment tab shows unsupported copy instead of fetch failure toast',
    pass:
      modelsPage.includes("modelsPage.unsupported.deploymentTitle") &&
      modelsPage.includes("modelsPage.unsupported.deploymentDescription") &&
      !modelsPage.includes("ElMessage.error(t('modelsPage.messages.fetchDeploymentsFailed'))") &&
      modelsPage.includes('deployments-actions') &&
      modelsPage.includes("el-table-column prop=\"name\" :label=\"t('modelsPage.columns.deploymentName')\"") &&
      modelsPage.includes("el-table-column prop=\"container_name\" :label=\"t('modelsPage.columns.containerName')\""),
  },
  {
    name: 'sync button shows unsupported copy instead of opening the old sync wizard',
    pass:
      modelsPage.includes("modelsPage.unsupported.syncTitle") &&
      modelsPage.includes("modelsPage.unsupported.syncDescription") &&
      !modelsPage.includes('syncDialogVisible.value = true'),
  },
  {
    name: 'locales include unsupported feature copy',
    pass:
      zhLocale.includes('unsupported:') &&
      zhLocale.includes('当前版本未接入部署管理后端接口') &&
      enLocale.includes('unsupported:') &&
      enLocale.includes('Deployment management backend APIs are not connected'),
  },
  {
    name: 'deprecated API module still documents unavailable backend contracts',
    pass:
      modelsApi.includes('listDeployments API is deprecated') &&
      modelsApi.includes('previewUpstreamDiff API is deprecated'),
  },
]

const failed = checks.filter((check) => !check.pass)

if (failed.length > 0) {
  console.error('Model admin unsupported-feature verification failed:')
  for (const check of failed) {
    console.error(`- ${check.name}`)
  }
  process.exit(1)
}

console.log('Model admin unsupported-feature verification passed.')
