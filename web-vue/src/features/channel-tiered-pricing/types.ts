export enum TierType {
  TEXT_INPUT = 'text_input',
  TEXT_OUTPUT = 'text_output',
  VIDEO_INPUT = 'video_input',
  VOICE_OUTPUT = 'voice_output',
  IMAGE_INPUT = 'image_input',
  IMAGE_OUTPUT = 'image_output',
  VIDEO_OUTPUT = 'video_output',
  EMBEDDING_INPUT = 'embedding_input',
  EMBEDDING_OUTPUT = 'embedding_output',
}

export enum ModelCategory {
  TEXT = 'text',
  VOICE = 'voice',
  VISION = 'vision',
  EMBEDDING = 'embedding',
}

export enum PricingMode {
  SINGLE = 'single',
  TIERED = 'tiered',
  PER_CALL = 'per_call',
}

export enum BillingMode {
  PROGRESSIVE = 'progressive',
  FLAT = 'flat',
}

export enum ResolutionType {
  IMAGE_OUTPUT = 'image_output',
  VIDEO_INPUT = 'video_input',
  VIDEO_OUTPUT = 'video_output',
}

export enum DurationType {
  VIDEO_INPUT = 'video_input',
  VIDEO_OUTPUT = 'video_output',
}

export enum RateRuleType {
  TIME_SLOT = 'time_slot',
  DATE_PRIORITY = 'date_priority',
  DATE_REGULAR = 'date_regular',
}

export interface TieredPricingTierVo {
  id?: number;
  pricingId?: number;
  tierType?: string;
  minTokens?: number;
  maxTokens?: number;
  unitPrice?: number;
  isClosed?: number;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface TieredPricingTierDto {
  id?: number;
  tierType?: string;
  minTokens?: number;
  maxTokens?: number;
  unitPrice?: number;
  isClosed?: number;
  sortOrder?: number;
}

export interface TieredPricingResolutionVo {
  id?: number;
  pricingId?: number;
  resolutionType?: string;
  tierName?: string;
  resolutionLabel?: string;
  width?: number;
  height?: number;
  priceMultiplier?: number;
  fixedPrice?: number;
  pricePerImage?: number;
  isUpcharge?: number | boolean;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface TieredPricingResolutionDto {
  id?: number;
  resolutionType?: string;
  tierName?: string;
  width?: number;
  height?: number;
  priceMultiplier?: number;
  fixedPrice?: number;
  pricePerImage?: number;
  sortOrder?: number;
}

export interface TieredPricingDurationVo {
  id?: number;
  pricingId?: number;
  durationType?: string;
  durationUnit?: string;
  durationLabel?: string;
  minSeconds?: number;
  maxSeconds?: number;
  priceMultiplier?: number;
  pricePerUnit?: number;
  sortOrder?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface TieredPricingDurationDto {
  id?: number;
  durationType?: string;
  minSeconds?: number;
  maxSeconds?: number;
  priceMultiplier?: number;
  sortOrder?: number;
}

// ============================================================================
// 费率规则
// ============================================================================

export interface TieredPricingRateRuleVo {
  id?: number;
  pricingId?: number;
  ruleType?: string;
  ruleName?: string;
  startTime?: string;
  endTime?: string;
  startDate?: string;
  endDate?: string;
  rateMultiplier?: number;
  priority?: number;
  status?: number;
  sortOrder?: number;
  remark?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface TieredPricingRateRuleDto {
  id?: number;
  pricingId?: number;
  ruleType: RateRuleType;
  ruleName?: string;
  startTime?: string;
  endTime?: string;
  startDate?: string;
  endDate?: string;
  rateMultiplier?: number;
  priority?: number;
  status?: number;
  sortOrder?: number;
  remark?: string;
}

export interface TieredPricingHistoryVo {
  id?: number;
  pricingId?: number;
  version?: string;
  snapshotData?: string;
  changeSummary?: string;
  operatorId?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface ChannelTieredPricingVo {
  id?: number;
  channelId?: number;
  channelName?: string;
  modelName?: string;
  modelId?: string;
  modelCategory?: string;
  modelVersion?: string;
  businessScenario?: string;
  supplier?: string;
  supplierName?: string;
  pricingStatus?: number;
  pricingMode?: string;
  billingMode?: string;
  perCallPrice?: number;
  pricePerCall?: number;
  effectiveTime?: string;
  expireTime?: string;
  remark?: string;
  modelIcon?: string;
  contextLength?: number;
  inputModalities?: string[];
  outputModalities?: string[];
  capabilities?: string[];
  batchLimit?: number;
  createTime?: string;
  createdAt?: string;
  updatedAt?: string;
  isNewProduct?: boolean | number;
  hasFreeQuota?: boolean | number;
  freeQuotaDaily?: number;
  freeQuotaTotal?: number;
  discountActive?: boolean | number;
  discountPercentage?: number;
  discountAmount?: number;
  discountStartTime?: string;
  discountEndTime?: string;
  enterpriseOnly?: boolean | number;
  inputPricePer1k?: number;
  outputPricePer1k?: number;
  standardPricePerImage?: number;
  pricePerMinute?: number;
  pricePerCharacter?: number;
  tiers?: TieredPricingTierVo[];
  resolutions?: TieredPricingResolutionVo[];
  durations?: TieredPricingDurationVo[];
  rateRules?: TieredPricingRateRuleVo[];
}

export interface ChannelTieredPricingDto {
  id?: number;
  channelId?: number;
  channelName?: string;
  modelName?: string;
  modelId?: string;
  modelCategory?: string;
  modelVersion?: string;
  businessScenario?: string;
  supplier?: string;
  supplierName?: string;
  pricingStatus?: number;
  pricingMode?: string;
  billingMode?: string;
  perCallPrice?: number;
  pricePerCall?: number;
  effectiveTime?: string;
  expireTime?: string;
  remark?: string;
  modelIcon?: string;
  contextLength?: number;
  inputModalities?: string[];
  outputModalities?: string[];
  capabilities?: string[];
  batchLimit?: number;
  isNewProduct?: boolean | number;
  hasFreeQuota?: boolean | number;
  freeQuotaDaily?: number;
  freeQuotaTotal?: number;
  discountActive?: boolean | number;
  discountPercentage?: number;
  discountAmount?: number;
  discountStartTime?: string;
  discountEndTime?: string;
  enterpriseOnly?: boolean | number;
  inputPricePer1k?: number;
  outputPricePer1k?: number;
  standardPricePerImage?: number;
  pricePerMinute?: number;
  pricePerCharacter?: number;
  tiers?: TieredPricingTierDto[];
  resolutions?: TieredPricingResolutionDto[];
  durations?: TieredPricingDurationDto[];
  rateRules?: TieredPricingRateRuleDto[];
}

export interface ChannelTieredPricingQo {
  pageNum?: number;
  pageSize?: number;
  channelId?: number;
  modelName?: string;
  modelCategory?: string;
  pricingStatus?: number;
  pricingMode?: string;
  keyword?: string;
  sortField?: string;
  sortOrder?: 'asc' | 'desc';
}

export interface GetChannelTieredPricingListParams {
  page?: number;
  pageSize?: number;
  channelId?: number;
  modelId?: string;
  modelName?: string;
  modelCategory?: string;
  pricingStatus?: number;
  pricingMode?: string;
}

export interface ApiResponse<T = unknown> {
  code?: number;
  success?: boolean;
  message?: string;
  data?: T;
}

export interface PageResult<T> {
  records: T[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

// ---------- Compare 阶梯定价对比 ----------
export type DiffStatusEnum =
  | 'IDENTICAL'
  | 'PARTIAL_DIFF'
  | 'CHANNEL_MISSING'
  | 'CHANNEL_PRIVATE'
  | 'GLOBAL_MISSING'

export interface CompareQo {
  channelIds?: number[]
  modelCategory?: string
  pricingMode?: string
  keyword?: string
  statusList?: DiffStatusEnum[]
  priceMoreThanGlobal?: boolean
  priceLessThanGlobal?: boolean
  pageNo?: number
  pageSize?: number
}

export interface CompareRowVo {
  channelId: number
  channelName: string
  rowKey: string
  modelId: string
  modelName: string
  modelCategory?: string
  supplierName?: string
  modelVersion?: string
  globalPricingId?: number
  globalPricingMode?: string
  globalPerCallPrice?: string | number | null
  globalBillingMode?: string
  globalStatus?: string
  globalTierCount?: number
  globalResolutionCount?: number
  globalDurationCount?: number
  globalRateRuleCount?: number
  channelPricingId?: number
  channelPricingMode?: string
  channelPerCallPrice?: string | number | null
  channelBillingMode?: string
  channelStatus?: string
  channelTierCount?: number
  channelResolutionCount?: number
  channelDurationCount?: number
  channelRateRuleCount?: number
  priceDiff?: string | number | null
  priceDiffPct?: string | number | null
  diffStatus: DiffStatusEnum
  diffSummary?: string
  diffTags?: string[]
}

export interface CompareSummaryVo {
  identical: number
  partialDiff: number
  channelMissing: number
  channelPrivate: number
  globalMissing: number
  totalRows: number
  globalBenchmarkCount: number
  involvedChannelCount: number
  rows: CompareRowVo[]
}

export interface MainFieldDiff {
  field: string
  fieldLabel: string
  globalVal?: string
  channelVal?: string
  diffFlag: '=' | '≠' | 'LEFT' | 'RIGHT'
  priceDeltaPct?: string
}
export interface TierDiff {
  tierKey: string
  minTokens?: number | null
  maxTokens?: number | null
  globalUnitPrice?: string
  channelUnitPrice?: string
  diffFlag: '=' | '≠' | 'LEFT' | 'RIGHT'
  deltaPct?: string
  globalIsClosed?: string
  channelIsClosed?: string
}
export interface TierGroupDiff {
  tierType: string
  tierTypeLabel: string
  rows: TierDiff[]
}
export interface ResolutionDiff {
  resKey: string
  tierName?: string
  width?: number | null
  height?: number | null
  globalPrice?: string
  channelPrice?: string
  diffFlag: '=' | '≠' | 'LEFT' | 'RIGHT'
  deltaPct?: string
}
export interface DurationDiff {
  durKey: string
  minSeconds?: number | null
  maxSeconds?: number | null
  globalMultiplier?: string
  channelMultiplier?: string
  diffFlag: '=' | '≠' | 'LEFT' | 'RIGHT'
  deltaPct?: string
}
export interface RateRuleDiff {
  ruleKey: string
  ruleType?: string
  ruleTypeLabel?: string
  ruleName?: string
  spec?: string
  globalMultiplier?: string
  channelMultiplier?: string
  globalPriority?: number | null
  channelPriority?: number | null
  globalStatus?: string
  channelStatus?: string
  diffFlag: '=' | '≠' | 'LEFT' | 'RIGHT'
  deltaPct?: string
}
export interface CompareDetailVo {
  channelId: number
  channelName: string
  modelId: string
  modelName: string
  diffStatus: DiffStatusEnum
  diffSummary?: string
  mainFields: MainFieldDiff[]
  tierGroups: TierGroupDiff[]
  resolutions: ResolutionDiff[]
  durations: DurationDiff[]
  rateRules: RateRuleDiff[]
}
