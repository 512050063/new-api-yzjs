// ============================================================================
// 阶梯定价类型定义
// ============================================================================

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

// ============================================================================
// 阶梯明细
// ============================================================================

export interface TieredPricingTierVo {
  id?: number;
  pricingId?: number;
  tierType?: string;
  minTokens?: number;
  maxTokens?: number;
  unitPrice?: number;
  cacheWritePrice?: number;
  cacheReadPrice?: number;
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
  cacheWritePrice?: number;
  cacheReadPrice?: number;
  isClosed?: number;
  sortOrder?: number;
}

// ============================================================================
// 分辨率档位
// ============================================================================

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

// ============================================================================
// 时长档位
// ============================================================================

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

// ============================================================================
// 历史版本
// ============================================================================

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

// ============================================================================
// 阶梯定价主表
// ============================================================================

export interface TieredPricingVo {
  id?: number;
  modelName?: string;
  modelId?: string;
  modelCategory?: string;
  modelVersion?: string;
  businessScenario?: string;
  supplier?: string;
  supplierName?: string;
  pricingScope?: number;
  officialRefId?: number;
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
  forwardStrategy?: string;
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

export interface TieredPricingDto {
  id?: number;
  modelName?: string;
  modelId?: string;
  modelCategory?: string;
  modelVersion?: string;
  businessScenario?: string;
  supplier?: string;
  supplierName?: string;
  pricingScope?: number;
  officialRefId?: number;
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
  forwardStrategy?: string;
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

// ============================================================================
// 分页请求参数
// ============================================================================

export interface TieredPricingQuery {
  pageNum?: number;
  pageSize?: number;
  modelName?: string;
  modelCategory?: string;
  pricingStatus?: number;
  pricingMode?: string;
  keyword?: string;
  sortField?: string;
  sortOrder?: 'asc' | 'desc';
}

export interface GetTieredPricingListParams {
  page?: number;
  pageSize?: number;
  modelName?: string;
  modelCategory?: string;
  pricingStatus?: number;
  pricingMode?: string;
  pricingScope?: number;
}

// ============================================================================
// API 响应类型
// ============================================================================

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
