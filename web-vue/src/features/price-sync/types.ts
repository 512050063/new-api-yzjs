export interface ApiResponse<T = unknown> {
  code: number;
  success?: boolean;
  message?: string;
  data: T;
}

export interface PriceSource {
  id?: number;
  name: string;
  type: 'preset' | 'channel' | 'custom';
  baseUrl?: string;
  endpointType: 'pricing' | 'ratio_config' | 'openrouter' | 'custom';
  enabled?: number;
  channelId?: number;
  extraConfig?: string;
}

export interface PriceItem {
  sourceName: string;
  modelRatio?: number;
  completionRatio?: number;
  cacheRatio?: number;
  modelPrice?: number;
  sameAsLocal?: boolean;
}

export interface PriceSyncPreview {
  taskId: number;
  sourceCount: number;
  successCount: number;
  modelCount: number;
  errors?: string[];
  models: Record<string, PriceItem[]>;
}

export interface PriceSyncApply {
  taskId: number;
  selections: Record<string, Record<string, number>>;
  rate?: number;
  models?: string[];
}
