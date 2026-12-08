export interface ChannelModelMappingRow {
  upstreamModel: string
  publicModel: string
}

function normalizeName(value: string | null | undefined): string {
  return (value ?? '').trim()
}

export function uniqueModelNames(values: Array<string | null | undefined>): string[] {
  return Array.from(new Set(values.map(normalizeName).filter(Boolean)))
}

/**
 * Both legacy `public=upstream` values and the old UI's `public->upstream`
 * values are accepted while editing an existing channel.
 */
export function parseStoredModelMapping(value: string | null | undefined): Map<string, string> {
  const mappings = new Map<string, string>()

  for (const entry of (value ?? '').split(/[\r\n,]+/)) {
    const normalized = entry.trim()
    if (!normalized) continue

    const arrowIndex = normalized.indexOf('->')
    const equalsIndex = normalized.indexOf('=')
    const separatorIndex = arrowIndex >= 0 ? arrowIndex : equalsIndex
    const separatorLength = arrowIndex >= 0 ? 2 : 1

    if (separatorIndex <= 0) continue

    const publicModel = normalized.slice(0, separatorIndex).trim()
    const upstreamModel = normalized.slice(separatorIndex + separatorLength).trim()
    if (publicModel && upstreamModel && !mappings.has(publicModel)) {
      mappings.set(publicModel, upstreamModel)
    }
  }

  return mappings
}

export function createModelMappingRows(
  models: string | null | undefined,
  storedMapping: string | null | undefined
): ChannelModelMappingRow[] {
  const mappingByPublicModel = parseStoredModelMapping(storedMapping)

  return uniqueModelNames((models ?? '').split(',')).map((publicModel) => ({
    publicModel,
    upstreamModel: mappingByPublicModel.get(publicModel) ?? publicModel
  }))
}

export function buildChannelModels(rows: ChannelModelMappingRow[]): string {
  return uniqueModelNames(rows.map((row) => row.publicModel)).join(',')
}

export function buildStoredModelMapping(rows: ChannelModelMappingRow[]): string {
  const seenPublicModels = new Set<string>()

  return rows
    .map((row) => ({
      publicModel: normalizeName(row.publicModel),
      upstreamModel: normalizeName(row.upstreamModel)
    }))
    .filter(({ publicModel, upstreamModel }) => {
      if (!publicModel || !upstreamModel || publicModel === upstreamModel) return false
      if (seenPublicModels.has(publicModel)) return false
      seenPublicModels.add(publicModel)
      return true
    })
    .map(({ publicModel, upstreamModel }) => `${publicModel}=${upstreamModel}`)
    .join(',')
}
