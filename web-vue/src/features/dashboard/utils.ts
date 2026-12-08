import { dataScheme as vchartDefaultDataScheme } from '@visactor/vchart/esm/theme/color-scheme/builtin/default'
import type { QuotaDataItem, ProcessedChartData, TimeGranularity, DashboardChartPreferences, DashboardFilters, ProcessedUserChartData } from './types'
import {
  DEFAULT_DASHBOARD_CHART_PREFERENCES,
  DASHBOARD_CHART_PREFERENCES_STORAGE_KEY,
  TIME_RANGE_BY_GRANULARITY,
  TIME_GRANULARITY_OPTIONS,
  EMPTY_DASHBOARD_FILTERS,
} from './constants'

type TooltipLineItem = {
  key: string
  value: string | number
  datum?: Record<string, unknown>
  hasShape?: boolean
  shapeType?: string
  shapeFill?: string
  shapeStroke?: string
  shapeSize?: number
}

export const VCHART_OPTION = {
  mode: 'desktop-browser' as const
}

export const MAX_CHART_TREND_POINTS = 7

export const MODEL_ANALYTICS_CHART_OPTIONS = [
  { value: 'trend' as const, label: '趋势' },
  { value: 'proportion' as const, label: '占比' },
  { value: 'top' as const, label: '模型排行' },
]

// ============================================================
// 小数/金额 显示格式化工具（显示层用，不改动原始 series.data 数值）
// ============================================================
function toFiniteNumber(value: unknown): number {
  if (value == null) return 0
  const n = typeof value === 'number' ? value : Number(value)
  if (!Number.isFinite(n)) return 0
  return n
}

/** 通用：强制 2 位小数 + 千分位；用于图表 tooltip / 坐标轴的金额类展示 */
export function formatDecimal2(value: unknown): string {
  const n = toFiniteNumber(value)
  return n.toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

/** 整数（次数/Token/人数）：保留 0 位小数 + 千分位 */
export function formatInt0(value: unknown): string {
  const n = toFiniteNumber(value)
  return n.toLocaleString(undefined, {
    maximumFractionDigits: 0,
  })
}

/**
 * VChart y 轴 label formatter：
 * - quotaUsed / quota / amount / balance / usage 这类金额指标 → 2 位小数
 * - requestCount / tokenUsed / count / tokens / people → 整数
 */
export function buildYAxisLabelFormat(metric: string) {
  const isAmountLike = /(quota|amount|balance|usage)/i.test(metric)
  return (value: unknown) => (isAmountLike ? formatDecimal2(value) : formatInt0(value))
}

/**
 * VChart tooltip content value formatter：
 * 与 buildYAxisLabelFormat 一致，保证 tooltip / axis / table 口径统一。
 */
export function buildTooltipValueFormat(metric: string) {
  const isAmountLike = /(quota|amount|balance|usage)/i.test(metric)
  return (value: unknown) => (isAmountLike ? formatDecimal2(value) : formatInt0(value))
}

function getVChartDefaultColors(domainLength: number) {
  const scheme =
    vchartDefaultDataScheme.find(
      (item) => !item.maxDomainLength || domainLength <= item.maxDomainLength
    ) ?? vchartDefaultDataScheme[vchartDefaultDataScheme.length - 1]

  return scheme.scheme
}

function renderQuotaCompat(rawQuota: number, digits = 2): string {
  // 金额/配额类：统一 2 位小数 + 千分位；digits 形参保留兼容但实际固定 2 位
  return Number(rawQuota ?? 0).toLocaleString(undefined, {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

function formatChartTime(dateStr: string, granularity: TimeGranularity): string {
  const date = new Date(dateStr)
  if (granularity === 'hour') {
    return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:00`
  } else if (granularity === 'week') {
    const start = new Date(date)
    start.setDate(date.getDate() - date.getDay())
    return `${start.getMonth() + 1}/${start.getDate()}`
  } else {
    return `${date.getMonth() + 1}/${date.getDate()}`
  }
}

export function processChartData(
  data: QuotaDataItem[],
  timeGranularity: TimeGranularity = 'day'
): ProcessedChartData {
  const otherLabel = '其他'

  const formatInt = (value: number) =>
    Intl.NumberFormat(undefined, { maximumFractionDigits: 0 }).format(value)
  const formatQuotaValue = (value: number) => renderQuotaCompat(value, 4)
  const formatQuotaTotal = (value: number) => renderQuotaCompat(value, 2)

  const MAX_AREA_MODELS = 15
  const MAX_TREND_MODELS = 20
  const MAX_RANK_MODELS = 20

  const isOtherTooltipKey = (key: string) => key === 'Other' || key === otherLabel

  const makeTooltipDimensionUpdateContent = (options?: {
    collapseOverflow?: boolean
  }) => {
    const collapseOverflow = options?.collapseOverflow ?? true

    return (array: TooltipLineItem[]) => {
      const modelItems = array.filter((item) => !isOtherTooltipKey(item.key))
      const otherItems = array.filter((item) => isOtherTooltipKey(item.key))
      modelItems.sort((a, b) => (Number(b.value) || 0) - (Number(a.value) || 0))
      array = [...modelItems, ...otherItems]

      let sum = 0
      for (let i = 0; i < array.length; i++) {
        const v = Number(array[i].value) || 0
        if (
          array[i].datum &&
          (array[i].datum as Record<string, unknown>)?.TimeSum
        ) {
          sum =
            Number((array[i].datum as Record<string, unknown>)?.TimeSum) || sum
        }
        array[i].value = formatQuotaValue(v)
      }

      array.unshift({
        key: 'Total:',
        value: formatQuotaValue(sum),
      })
      return array
    }
  }

  if (!data || data.length === 0) {
    return {
      spec_pie: {
        type: 'pie',
        data: [{ id: 'id0', values: [] }],
        outerRadius: 0.8,
        innerRadius: 0.5,
        padAngle: 0.6,
        valueField: 'value',
        categoryField: 'type',
        title: {
          visible: true,
          text: '调用次数分布',
          subtext: '暂无数据',
        },
        legends: { visible: false },
        label: { visible: false },
        tooltip: {
          mark: {
            content: [],
          },
        },
      },
      spec_line: {
        type: 'bar',
        data: [{ id: 'barData', values: [] }],
        xField: 'Time',
        yField: 'Usage',
        seriesField: 'Model',
        stack: true,
        legends: { visible: true, selectMode: 'single' },
      },
      spec_area: {
        type: 'area',
        data: [{ id: 'areaData', values: [] }],
        xField: 'Time',
        yField: 'Usage',
        seriesField: 'Model',
        stack: true,
        legends: { visible: true, selectMode: 'single' },
      },
      spec_model_line: {
        type: 'line',
        data: [{ id: 'lineData', values: [] }],
        xField: 'Time',
        yField: 'Count',
        seriesField: 'Model',
        legends: { visible: true, selectMode: 'single' },
        title: {
          visible: true,
          text: '调用趋势',
        },
      },
      spec_rank_bar: {
        type: 'bar',
        data: [{ id: 'rankData', values: [] }],
        xField: 'Model',
        yField: 'Count',
        seriesField: 'Model',
        legends: { visible: true, selectMode: 'single' },
        title: {
          visible: true,
          text: '调用次数排行',
        },
      },
      totalQuotaDisplay: formatQuotaTotal(0),
      totalCountDisplay: formatInt(0),
    }
  }

  const timeModelMap = new Map<
    string,
    Map<string, { quota: number; count: number; tokens: number }>
  >()
  const modelTotalsMap = new Map<
    string,
    { quota: number; count: number; tokens: number }
  >()

  data.forEach((item) => {
    const timestamp = Number(item.created_at)
    const timeKey = formatChartTime(timestamp, timeGranularity)
    const model = item.model_name || 'Unknown'
    const quota = Number(item.quota) || 0
    const count = Number(item.count) || 0
    const tokens = Number(item.token_used) || 0

    if (!timeModelMap.has(timeKey)) {
      timeModelMap.set(timeKey, new Map())
    }
    const modelMap = timeModelMap.get(timeKey)!
    const existing = modelMap.get(model) || { quota: 0, count: 0, tokens: 0 }
    modelMap.set(model, {
      quota: existing.quota + quota,
      count: existing.count + count,
      tokens: existing.tokens + tokens,
    })

    const totalExisting = modelTotalsMap.get(model) || {
      quota: 0,
      count: 0,
      tokens: 0,
    }
    modelTotalsMap.set(model, {
      quota: totalExisting.quota + quota,
      count: totalExisting.count + count,
      tokens: totalExisting.tokens + tokens,
    })
  })

  const allModels = Array.from(modelTotalsMap.keys())
  const sortedTimes = Array.from(timeModelMap.keys()).sort()
  const sortedModels = [...allModels].sort()
  const modelColorDomain = Array.from(new Set([...sortedModels, otherLabel]))
  const modelColorRange = getVChartDefaultColors(modelColorDomain.length)
  const otherColor = modelColorRange[modelColorDomain.indexOf(otherLabel)]
  const otherTooltipColor =
    typeof otherColor === 'string' ? otherColor : '#FF8A00'
  const modelColor = {
    type: 'ordinal',
    domain: modelColorDomain,
    range: modelColorRange,
  }

  const fillTimePoints = (times: string[]) => {
    if (times.length >= MAX_CHART_TREND_POINTS) return times
    const lastTime = Math.max(
      ...data.map((item) => Number(item.created_at) || 0)
    )
    const intervalSec =
      timeGranularity === 'week'
        ? 604800
        : timeGranularity === 'day'
          ? 86400
          : 3600
    const padded = Array.from({ length: MAX_CHART_TREND_POINTS }, (_, i) =>
      formatChartTime(
        lastTime - (MAX_CHART_TREND_POINTS - 1 - i) * intervalSec,
        timeGranularity
      )
    )
    return padded
  }
  const chartTimes = fillTimePoints(sortedTimes)

  const totalTimes = Array.from(modelTotalsMap.values()).reduce(
    (sum, x) => sum + (Number(x.count) || 0),
    0
  )
  const totalQuotaRaw = Array.from(modelTotalsMap.values()).reduce(
    (sum, x) => sum + (Number(x.quota) || 0),
    0
  )

  const pieValues = Array.from(modelTotalsMap.entries())
    .map(([model, stats]) => ({
      type: model,
      value: Number(stats.count) || 0,
    }))
    .sort((a, b) => b.value - a.value)

  const lineValues: Array<{
    Time: string
    Model: string
    rawQuota: number
    Usage: number
    TimeSum: number
  }> = []

  chartTimes.forEach((time) => {
    let timeData = sortedModels.map((model) => {
      const stats = timeModelMap.get(time)?.get(model)
      const rawQuota = Number(stats?.quota) || 0
      const usage = rawQuota
      return {
        Time: time,
        Model: model,
        rawQuota,
        Usage: usage,
        TimeSum: 0,
      }
    })

    const timeSum = timeData.reduce((sum, item) => sum + item.rawQuota, 0)
    timeData.sort((a, b) => b.rawQuota - a.rawQuota)
    timeData = timeData.map((item) => ({ ...item, TimeSum: timeSum }))
    lineValues.push(...timeData)
  })
  lineValues.sort((a, b) => a.Time.localeCompare(b.Time))

  const rankedQuotaModels = Array.from(modelTotalsMap.entries())
    .map(([model, stats]) => ({
      Model: model,
      Quota: Number(stats.quota) || 0,
    }))
    .sort((a, b) => b.Quota - a.Quota)
  const topAreaModels = new Set(
    rankedQuotaModels.slice(0, MAX_AREA_MODELS).map((m) => m.Model)
  )

  const areaValues: typeof lineValues = []
  chartTimes.forEach((time) => {
    const buckets = new Map<string, { rawQuota: number; usage: number }>()
    const modelMap = timeModelMap.get(time)
    let timeSum = 0
    sortedModels.forEach((model) => {
      const stats = modelMap?.get(model)
      const rawQuota = Number(stats?.quota) || 0
      const usage = rawQuota
      timeSum += rawQuota
      const key = topAreaModels.has(model) ? model : otherLabel
      const prev = buckets.get(key) || { rawQuota: 0, usage: 0 }
      buckets.set(key, {
        rawQuota: prev.rawQuota + rawQuota,
        usage: Number((prev.usage + usage).toFixed(4)),
      })
    })
    for (const [model, vals] of buckets) {
      areaValues.push({
        Time: time,
        Model: model,
        rawQuota: vals.rawQuota,
        Usage: vals.usage,
        TimeSum: timeSum,
      })
    }
  })
  areaValues.sort((a, b) => a.Time.localeCompare(b.Time))

  const rankedTrendModels = Array.from(modelTotalsMap.entries())
    .map(([model, stats]) => ({
      Model: model,
      Count: Number(stats.count) || 0,
    }))
    .sort((a, b) => b.Count - a.Count)
  const topTrendModels = rankedTrendModels
    .slice(0, MAX_TREND_MODELS)
    .map((item) => item.Model)

  const modelLineValues: Array<{
    Time: string
    Model: string
    Count: number
  }> = []
  chartTimes.forEach((time) => {
    const timeData = topTrendModels.map((model) => {
      const stats = timeModelMap.get(time)?.get(model)
      return {
        Time: time,
        Model: model,
        Count: Number(stats?.count) || 0,
      }
    })
    modelLineValues.push(...timeData)
  })
  modelLineValues.sort((a, b) => a.Time.localeCompare(b.Time))

  const allRankValues = Array.from(modelTotalsMap.entries())
    .map(([model, stats]) => ({
      Model: model,
      Count: Number(stats.count) || 0,
    }))
    .sort((a, b) => b.Count - a.Count)

  let rankValues: typeof allRankValues
  if (allRankValues.length > MAX_RANK_MODELS) {
    const topModels = allRankValues.slice(0, MAX_RANK_MODELS)
    const otherCount = allRankValues
      .slice(MAX_RANK_MODELS)
      .reduce((sum, item) => sum + item.Count, 0)
    rankValues = [...topModels, { Model: otherLabel, Count: otherCount }]
  } else {
    rankValues = allRankValues
  }

  return {
    spec_pie: {
      type: 'pie',
      data: [{ id: 'id0', values: pieValues }],
      outerRadius: 0.8,
      innerRadius: 0.5,
      padAngle: 0.6,
      valueField: 'value',
      categoryField: 'type',
      pie: {
        style: { cornerRadius: 10 },
        state: {
          hover: { outerRadius: 0.85, stroke: '#000', lineWidth: 1 },
          selected: { outerRadius: 0.85, stroke: '#000', lineWidth: 1 },
        },
      },
      title: {
        visible: true,
          text: '调用次数分布',
      },
      legends: { visible: true, orient: 'left' },
      label: { visible: true },
      color: modelColor,
      tooltip: {
        mark: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.type as string,
              value: (datum: Record<string, unknown>) =>
                formatInt(Number(datum?.value) || 0),
            },
          ],
        },
      },
      background: { fill: 'transparent' },
      animation: true,
    },
    spec_line: {
      type: 'bar',
      data: [{ id: 'barData', values: lineValues }],
      xField: 'Time',
      yField: 'Usage',
      seriesField: 'Model',
      stack: true,
      legends: { visible: true, selectMode: 'single' },
      color: modelColor,
      bar: {
        state: {
          hover: { stroke: '#000', lineWidth: 1 },
        },
      },
      tooltip: {
        mark: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                formatQuotaValue(Number(datum?.rawQuota) || 0),
            },
          ],
        },
        dimension: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                Number(datum?.rawQuota) || 0,
            },
          ],
          updateContent: makeTooltipDimensionUpdateContent(),
        },
      },
      background: { fill: 'transparent' },
      animation: true,
    },
    spec_area: {
      type: 'area',
      data: [{ id: 'areaData', values: areaValues }],
      xField: 'Time',
      yField: 'Usage',
      seriesField: 'Model',
      stack: false,
      legends: { visible: true, selectMode: 'single' },
      color: modelColor,
      tooltip: {
        mark: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                formatQuotaValue(Number(datum?.rawQuota) || 0),
            },
          ],
        },
        dimension: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                Number(datum?.rawQuota) || 0,
            },
          ],
          updateContent: makeTooltipDimensionUpdateContent({
            collapseOverflow: false,
          }),
        },
      },
      area: {
        style: {
          fillOpacity: 0.08,
          curveType: 'monotone',
        },
      },
      line: {
        style: {
          lineWidth: 2,
          curveType: 'monotone',
        },
      },
      point: { visible: false },
      background: { fill: 'transparent' },
      animation: true,
    },
    spec_model_line: {
      type: 'area',
      data: [{ id: 'lineData', values: modelLineValues }],
      xField: 'Time',
      yField: 'Count',
      seriesField: 'Model',
      stack: false,
      legends: { visible: true, selectMode: 'single' },
      color: modelColor,
      title: {
        visible: true,
        text: '调用趋势',
      },
      tooltip: {
        mark: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                formatInt(Number(datum?.Count) || 0),
            },
          ],
        },
        dimension: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                Number(datum?.Count) || 0,
            },
          ],
          updateContent: (
            array: Array<{
              key: string
              value: string | number
            }>
          ) => {
            const modelItems = array.filter(
              (item) => !isOtherTooltipKey(item.key)
            )
            const otherItems = array.filter((item) =>
              isOtherTooltipKey(item.key)
            )
            modelItems.sort(
              (a, b) => (Number(b.value) || 0) - (Number(a.value) || 0)
            )
            array = [...modelItems, ...otherItems]

            let sum = 0
            for (let i = 0; i < array.length; i++) {
              const v = Number(array[i].value) || 0
              sum += v
              array[i].value = formatInt(v)
            }
            array.unshift({
              key: 'Total:',
              value: formatInt(sum),
            })
            return array
          },
        },
      },
      area: {
        style: {
          fillOpacity: 0.08,
          curveType: 'monotone',
        },
      },
      line: {
        style: {
          lineWidth: 2,
          curveType: 'monotone',
        },
      },
      point: { visible: false },
      background: { fill: 'transparent' },
      animation: true,
    },
    spec_rank_bar: {
      type: 'bar',
      data: [{ id: 'rankData', values: rankValues }],
      xField: 'Model',
      yField: 'Count',
      seriesField: 'Model',
      legends: { visible: true, selectMode: 'single' },
      color: modelColor,
      title: {
        visible: true,
        text: '调用次数排行',
      },
      bar: {
        state: {
          hover: { stroke: '#000', lineWidth: 1 },
        },
      },
      tooltip: {
        mark: {
          content: [
            {
              key: (datum: Record<string, unknown>) => datum?.Model as string,
              value: (datum: Record<string, unknown>) =>
                formatInt(Number(datum?.Count) || 0),
            },
          ],
        },
      },
      background: { fill: 'transparent' },
      animation: true,
    },
    totalQuotaDisplay: formatQuotaTotal(totalQuotaRaw),
    totalCountDisplay: formatInt(totalTimes),
  }
}

export function processUserChartData(
  data: QuotaDataItem[],
  timeGranularity: TimeGranularity = 'day'
): ProcessedUserChartData {
  const formatInt = (value: number) =>
    Intl.NumberFormat(undefined, { maximumFractionDigits: 0 }).format(value)

  if (!data || data.length === 0) {
    return {
      spec_user_rank: {
        type: 'bar',
        data: [{ id: 'rankData', values: [] }],
        xField: 'User',
        yField: 'Count',
        seriesField: 'User',
        title: {
          visible: true,
          text: '用户调用排行',
        },
      },
      spec_user_trend: {
        type: 'line',
        data: [{ id: 'trendData', values: [] }],
        xField: 'Time',
        yField: 'Count',
        seriesField: 'User',
        title: {
          visible: true,
          text: '用户活跃趋势',
        },
      },
    }
  }

  const userTotals = new Map<string, { count: number; quota: number }>()
  const userTimeMap = new Map<string, Map<string, { count: number; quota: number }>>()

  data.forEach((item) => {
    const user = item.username || 'Unknown'
    const timeKey = formatChartTime(item.created_at, timeGranularity)
    const count = Number(item.count) || 0
    const quota = Number(item.quota) || 0

    const totalExisting = userTotals.get(user) || { count: 0, quota: 0 }
    userTotals.set(user, {
      count: totalExisting.count + count,
      quota: totalExisting.quota + quota,
    })

    if (!userTimeMap.has(timeKey)) {
      userTimeMap.set(timeKey, new Map())
    }
    const timeMap = userTimeMap.get(timeKey)!
    const timeExisting = timeMap.get(user) || { count: 0, quota: 0 }
    timeMap.set(user, {
      count: timeExisting.count + count,
      quota: timeExisting.quota + quota,
    })
  })

  const sortedUsers = Array.from(userTotals.entries())
    .map(([user, stats]) => ({
      User: user,
      Count: stats.count,
      Quota: stats.quota,
    }))
    .sort((a, b) => b.Count - a.Count)
    .slice(0, 10)

  const topUsers = new Set(sortedUsers.map((u) => u.User))
  const sortedTimes = Array.from(userTimeMap.keys()).sort()

  const trendValues: Array<{ Time: string; User: string; Count: number }> = []
  sortedTimes.forEach((time) => {
    const timeMap = userTimeMap.get(time)!
    topUsers.forEach((user) => {
      const stats = timeMap.get(user) || { count: 0, quota: 0 }
      trendValues.push({
        Time: time,
        User: user,
        Count: stats.count,
      })
    })
  })

  const modelColorDomain = Array.from(topUsers)
  const modelColorRange = getVChartDefaultColors(modelColorDomain.length)
  const userColor = {
    type: 'ordinal',
    domain: modelColorDomain,
    range: modelColorRange,
  }

  return {
    spec_user_rank: {
      type: 'bar',
      data: [{ id: 'rankData', values: sortedUsers }],
      xField: 'User',
      yField: 'Count',
      seriesField: 'User',
      color: userColor,
      title: {
        visible: true,
        text: '用户调用排行',
      },
      tooltip: {
        mark: {
          content: [
            {
              key: '用户',
              value: (datum: Record<string, unknown>) => datum?.User as string,
            },
            {
              key: '调用次数',
              value: (datum: Record<string, unknown>) => formatInt(Number(datum?.Count) || 0),
            },
          ],
        },
      },
      background: { fill: 'transparent' },
      animation: true,
    },
    spec_user_trend: {
      type: 'line',
      data: [{ id: 'trendData', values: trendValues }],
      xField: 'Time',
      yField: 'Count',
      seriesField: 'User',
      color: userColor,
      title: {
        visible: true,
        text: '用户活跃趋势',
      },
      legends: { visible: true, selectMode: 'single' },
      tooltip: {
        mark: {
          content: [
            {
              key: '用户',
              value: (datum: Record<string, unknown>) => datum?.User as string,
            },
            {
              key: '调用次数',
              value: (datum: Record<string, unknown>) => formatInt(Number(datum?.Count) || 0),
            },
          ],
        },
      },
      background: { fill: 'transparent' },
      animation: true,
    },
  }
}

export function getSavedChartPreferences(): DashboardChartPreferences {
  try {
    if (typeof window !== 'undefined') {
      const saved = window.localStorage.getItem(DASHBOARD_CHART_PREFERENCES_STORAGE_KEY)
      if (saved) {
        const parsed = JSON.parse(saved)
        return {
          ...DEFAULT_DASHBOARD_CHART_PREFERENCES,
          ...parsed,
        }
      }
    }
  } catch {
    // ignore
  }
  return DEFAULT_DASHBOARD_CHART_PREFERENCES
}

export function saveChartPreferences(preferences: DashboardChartPreferences) {
  try {
    if (typeof window !== 'undefined') {
      window.localStorage.setItem(
        DASHBOARD_CHART_PREFERENCES_STORAGE_KEY,
        JSON.stringify(preferences)
      )
    }
  } catch {
    // ignore
  }
}

export function buildDefaultDashboardFilters(preferences: DashboardChartPreferences): DashboardFilters {
  const now = Math.floor(Date.now() / 1000)
  const days = TIME_RANGE_BY_GRANULARITY[preferences.defaultTimeGranularity] || 1
  const startTimestamp = now - days * 24 * 60 * 60

  return {
    ...EMPTY_DASHBOARD_FILTERS,
    time_granularity: preferences.defaultTimeGranularity,
    start_timestamp: new Date(startTimestamp * 1000),
    end_timestamp: new Date(now * 1000),
  }
}

export function isAdmin(role?: number): boolean {
  return role !== undefined && role >= 10
}
