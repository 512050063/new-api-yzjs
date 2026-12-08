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

function functionBody(source, name) {
  const start = source.indexOf(`function ${name}`)
  assert(start >= 0, `Cannot find function ${name}`)
  const paramsStart = source.indexOf('(', start)
  let parenDepth = 0
  let paramsEnd = -1
  for (let i = paramsStart; i < source.length; i += 1) {
    const ch = source[i]
    if (ch === '(') parenDepth += 1
    if (ch === ')') {
      parenDepth -= 1
      if (parenDepth === 0) {
        paramsEnd = i
        break
      }
    }
  }
  assert(paramsEnd >= 0, `Cannot parse function params for ${name}`)
  const bodyStart = source.indexOf('{', paramsEnd)
  let depth = 0
  for (let i = bodyStart; i < source.length; i += 1) {
    const ch = source[i]
    if (ch === '{') depth += 1
    if (ch === '}') {
      depth -= 1
      if (depth === 0) return source.slice(bodyStart, i + 1)
    }
  }
  throw new Error(`Cannot read function body for ${name}`)
}

const api = read('src/features/usage-logs/api.ts')
const common = read('src/features/usage-logs/Common.vue')
const task = read('src/features/usage-logs/Task.vue')

for (const name of ['getUserLogs', 'getAllLogs', 'getUserLogStats', 'getLogStats']) {
  const body = functionBody(api, name)
  assert(body.includes('normalizeLogParams(params)'), `${name} should normalize all filter params`)
  assert(body.includes('toLogEntity(normalized)'), `${name} should send normalized filters in request body`)
  assert(body.includes('startTimestamp') || api.includes('startTimestamp'), `${name} should keep time filters`)
}

const exportBody = functionBody(api, 'exportLogs')
assert(exportBody.includes('normalizeLogParams(params)'), 'exportLogs should normalize all filter params')
assert(exportBody.includes('const entity = toLogEntity(normalized)'), 'exportLogs should reuse normalized entity filters')
assert(exportBody.includes('appendSearchParams(searchParams, entity)'), 'exportLogs should append normalized entity filters')
assert(!exportBody.includes('start_timestamp'), 'exportLogs should not send snake_case start_timestamp')
assert(!exportBody.includes('end_timestamp'), 'exportLogs should not send snake_case end_timestamp')
assert(exportBody.includes("/api/log/user/export"), 'user export should use the backend /api/log/user/export route')

assert(
  common.includes("import { useAuthStore } from '@/stores/auth'"),
  'Common.vue should read the logged-in user from auth store',
)
assert(
  common.includes('computed(() =>') && common.includes('authStore.user?.role') && common.includes('>= 10'),
  'Common.vue should derive admin state from the logged-in user role',
)
assert(
  common.includes('{{ formatQuota(stats.quota) }}') &&
    !common.includes("showSensitive ? formatQuota(stats.quota)"),
  'Common.vue should show aggregate usage stats directly instead of replacing usage with password dots',
)
assert(
  common.includes("t('usageLogs.quotaUsage')") &&
    common.includes("t('usageLogs.requestCount')") &&
    common.includes("t('usageLogs.tokenTotal')"),
  'Common.vue stat cards should use plain business labels instead of technical RPM/TPM abbreviations',
)
assert(
  common.includes("t('usageLogs.quotaUsageHint')") &&
    common.includes("t('usageLogs.requestCountHint')") &&
    common.includes("t('usageLogs.tokenTotalHint')"),
  'Common.vue stat cards should include short explanations for non-technical users',
)
assert(
  !common.includes('<span class="stat-label">RPM</span>') &&
    !common.includes('<span class="stat-label">TPM</span>'),
  'Common.vue should not hard-code RPM/TPM labels in the user-facing cards',
)
assert(
  !common.includes(':type="showSensitive ? \'text\' : \'password\'"'),
  'Common.vue filter inputs should not use password fields because they trigger browser autofill dots',
)
assert(
  common.includes('autocomplete="off"'),
  'Common.vue sensitive-name filter inputs should disable browser autocomplete',
)

const dateRangeBody = functionBody(common, 'handleDateRangeChange')
assert(
  dateRangeBody.includes('handleSearch()'),
  'Common.vue date range changes should immediately refresh the filtered data',
)

for (const name of ['getUserTaskLogs', 'getAllTaskLogs']) {
  const body = functionBody(api, name)
  assert(body.includes("searchParams.append('pageSize'"), `${name} should send pageSize for Spring request binding`)
  assert(body.includes("searchParams.append('taskId'"), `${name} should send taskId for Spring request binding`)
  assert(body.includes("searchParams.append('channelId'"), `${name} should send channelId for Spring request binding`)
  assert(body.includes("searchParams.append('startTimestamp'"), `${name} should send startTimestamp for Spring request binding`)
  assert(body.includes("searchParams.append('endTimestamp'"), `${name} should send endTimestamp for Spring request binding`)
  assert(!body.includes("searchParams.append('page_size'"), `${name} should not send page_size to the task log controller`)
  assert(!body.includes("searchParams.append('task_id'"), `${name} should not send task_id to the task log controller`)
  assert(!body.includes("searchParams.append('channel_id'"), `${name} should not send channel_id to the task log controller`)
  assert(!body.includes("searchParams.append('start_timestamp'"), `${name} should not send start_timestamp to the task log controller`)
  assert(!body.includes("searchParams.append('end_timestamp'"), `${name} should not send end_timestamp to the task log controller`)
  assert(body.includes('normalizeTaskLogsResponse(res)'), `${name} should normalize backend Page records into frontend items`)
}

assert(
  api.includes('function normalizeTaskLogsResponse') &&
    api.includes('records: rawItems') &&
    api.includes('submit_time: log.submit_time ?? log.startTimestamp ?? log.createdAt') &&
    api.includes('task_id: log.task_id ?? log.taskId'),
  'Task log API should normalize camelCase backend rows to the existing snake_case table model',
)

assert(
  task.includes("import { useAuthStore } from '@/stores/auth'") &&
    task.includes('computed(() => (authStore.user?.role ?? 0) >= 10)'),
  'Task.vue should derive admin state from the logged-in user role',
)

for (const [name, source] of [['Common.vue', common], ['Task.vue', task]]) {
  assert(
    source.includes('return [new Date(start), new Date(now)]'),
    `${name} date shortcuts should return Date objects so Element Plus does not clear the range`,
  )
  assert(
    source.includes('value-format="x"') && !source.includes('value-format="timestamp"'),
    `${name} should use Element Plus millisecond timestamp value-format x`,
  )
  assert(
    source.includes('function toUnixSeconds') &&
      source.includes('Number.isFinite(numericValue)') &&
      source.includes('new Date(value).getTime()'),
    `${name} should convert date range values from number, Date, or string before querying`,
  )
  assert(
    !source.includes('Math.floor(dateRange.value[0] / 1000)') &&
      !source.includes('Math.floor(dateRange.value[1] / 1000)'),
    `${name} should not divide raw date picker values directly`,
  )
}

console.log('usage log filter verification passed')
