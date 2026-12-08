import type { TieredPricingVo, TieredPricingTierVo, TieredPricingResolutionVo, TieredPricingDurationVo } from '@/features/tiered-pricing/types';

export * from '@/features/tiered-pricing/types';

export type Modality = 'text' | 'image' | 'audio' | 'video' | 'file';
export type CapabilityKey =
  | 'function_calling'
  | 'streaming'
  | 'vision'
  | 'json_mode'
  | 'reasoning'
  | 'long_context'
  | 'high_precision'
  | 'ocr'
  | 'translation'
  | 'code'
  | 'embedding'
  | 'fine_tuning'
  | 'search_plugin'
  | 'custom';

export type PlazaCardModel = TieredPricingVo & {
  tiers?: TieredPricingTierVo[];
  resolutions?: TieredPricingResolutionVo[];
  durations?: TieredPricingDurationVo[];
  official?: TieredPricingVo | null;
  linkedExplicitly?: boolean;
};

export interface ModelSquareCompareVo {
  platform?: TieredPricingVo | null;
  official?: TieredPricingVo | null;
  linkedExplicitly?: boolean;
}
