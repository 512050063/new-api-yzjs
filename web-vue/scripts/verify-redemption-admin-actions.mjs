import { readFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const __filename = fileURLToPath(import.meta.url)
const __dirname = dirname(__filename)
const source = readFileSync(resolve(__dirname, '../src/features/redemption-codes/RedemptionCodes.vue'), 'utf8')

function assertContains(needle, message) {
  if (!source.includes(needle)) {
    throw new Error(message)
  }
}

assertContains('@click="showAllRedemptions"', '全部兑换码按钮应调用列表重置逻辑，而不是只改 currentTab')
assertContains('@click="copyValidRedemptions"', '复制有效兑换码按钮应绑定复制逻辑')
assertContains('@click="clearInvalidRedemptions"', '清除无效兑换码按钮应绑定清理逻辑')
assertContains('deleteInvalidRedemptions', '兑换码页面应导入并调用清除无效兑换码接口')
assertContains('status: 1', '复制有效兑换码应只获取未使用状态的兑换码')
assertContains('writeTextToClipboard(validCodes.join', '复制有效兑换码应把多个兑换码写入剪贴板')
assertContains('const writeTextToClipboard = async', '兑换码页面应提供剪贴板写入兜底函数')
assertContains("document.execCommand('copy')", '剪贴板写入失败时应回退到 textarea 复制方案')
assertContains('await deleteInvalidRedemptions()', '清除无效兑换码应调用后端删除接口')
assertContains('ElMessageBox.confirm', '清除无效兑换码前应有确认提示')
