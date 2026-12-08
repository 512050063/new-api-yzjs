import request from '@/utils/axios';
import type {
  ChannelTieredPricingVo,
  ChannelTieredPricingDto,
  TieredPricingHistoryVo,
  GetChannelTieredPricingListParams,
  ApiResponse,
  PageResult,
  CompareQo,
  CompareSummaryVo,
  CompareDetailVo,
} from './types';

export function isApiSuccess(response: ApiResponse): boolean {
  return (
    response.code === 200 ||
    response.success === true ||
    response.message === 'success' ||
    response.message === 'Success'
  );
}

const serializeModalities = (arr?: string[]): string | undefined => {
  if (!arr || arr.length === 0) return undefined;
  return arr.join(',');
};

const deserializeModalities = (str?: string): string[] => {
  if (!str) return [];
  return str.split(',').filter(Boolean);
};

const serializeFormData = (data: ChannelTieredPricingDto): ChannelTieredPricingDto => {
  return {
    ...data,
    inputModalities: serializeModalities(data.inputModalities) as unknown as string[],
    outputModalities: serializeModalities(data.outputModalities) as unknown as string[],
    capabilities: serializeModalities(data.capabilities) as unknown as string[],
  };
};

const deserializeVo = (vo: ChannelTieredPricingVo): ChannelTieredPricingVo => {
  if (!vo) return vo;
  return {
    ...vo,
    inputModalities: deserializeModalities(vo.inputModalities as unknown as string),
    outputModalities: deserializeModalities(vo.outputModalities as unknown as string),
    capabilities: deserializeModalities(vo.capabilities as unknown as string),
    resolutions: vo.resolutions?.map((r) => ({
      ...r,
      fixedPrice: r.fixedPrice ?? undefined,
      pricePerImage: r.pricePerImage ?? undefined,
      priceMultiplier: r.priceMultiplier ?? undefined,
    })),
  };
};

export async function getChannelTieredPricingList(
  params: GetChannelTieredPricingListParams = {}
): Promise<ApiResponse<PageResult<ChannelTieredPricingVo>>> {
  const page = params.page || 1;
  const pageSize = params.pageSize || 20;
  const channelId = params.channelId;
  const modelId = params.modelId;
  const modelName = params.modelName;
  const modelCategory = params.modelCategory;
  const pricingStatus = params.pricingStatus;
  const pricingMode = params.pricingMode;

  const res = await request.post('/api/channel-tiered-pricing/list', {
    pageNum: page,
    pageSize,
    entity: {
      channelId,
      modelId,
      modelName,
      modelCategory,
      pricingStatus,
      pricingMode,
    },
  });
  if (res?.data?.records) {
    res.data.records = res.data.records.map((vo: ChannelTieredPricingVo) => deserializeVo(vo));
  }
  return res;
}

export async function getChannelTieredPricingDetail(
  id: number
): Promise<ApiResponse<ChannelTieredPricingVo>> {
  const res = await request.get(`/api/channel-tiered-pricing/${id}`);
  if (res?.data) {
    res.data = deserializeVo(res.data);
  }
  return res;
}

export async function createChannelTieredPricing(
  data: ChannelTieredPricingDto
): Promise<ApiResponse<ChannelTieredPricingVo>> {
  const payload = serializeFormData(data);
  const res = await request.post('/api/channel-tiered-pricing', payload);
  if (res?.data) {
    res.data = deserializeVo(res.data);
  }
  return res;
}

export async function updateChannelTieredPricing(
  id: number,
  data: ChannelTieredPricingDto
): Promise<ApiResponse<ChannelTieredPricingVo>> {
  const payload = serializeFormData(data);
  const res = await request.put(`/api/channel-tiered-pricing/${id}`, payload);
  if (res?.data) {
    res.data = deserializeVo(res.data);
  }
  return res;
}

export async function deleteChannelTieredPricing(
  id: number
): Promise<ApiResponse<boolean>> {
  const res = await request.delete(`/api/channel-tiered-pricing/${id}`);
  return res;
}

export async function toggleChannelPricingStatus(
  id: number,
  status: number
): Promise<ApiResponse<ChannelTieredPricingVo>> {
  const res = await request.put(`/api/channel-tiered-pricing/${id}/status?status=${status}`);
  return res;
}

export async function getChannelPricingHistory(
  id: number
): Promise<ApiResponse<TieredPricingHistoryVo[]>> {
  const res = await request.get(`/api/channel-tiered-pricing/${id}/history`);
  return res;
}

export async function getSupplierNameList(): Promise<string[]> {
  try {
    const res = await request.get('/api/supplier/list');
    return res?.data || [];
  } catch (error) {
    console.error('Failed to fetch supplier list:', error);
    return [];
  }
}

/** 全局阶梯 vs 渠道阶梯 - 分页对比汇总 + 6 胶囊统计 */
export async function compareTieredPricing(qo: CompareQo): Promise<ApiResponse<CompareSummaryVo>> {
  const payload = {
    channelIds: (qo.channelIds?.length ? qo.channelIds : undefined),
    modelCategory: (qo.modelCategory && qo.modelCategory.trim() !== '') ? qo.modelCategory.trim() : undefined,
    pricingMode: (qo.pricingMode && qo.pricingMode.trim() !== '') ? qo.pricingMode.trim() : undefined,
    keyword: (qo.keyword && qo.keyword.trim() !== '') ? qo.keyword.trim() : undefined,
    statusList: (qo.statusList?.length ? qo.statusList : undefined),
    priceMoreThanGlobal: qo.priceMoreThanGlobal ? true : undefined,
    priceLessThanGlobal: qo.priceLessThanGlobal ? true : undefined,
    pageNo: qo.pageNo ?? 1,
    pageSize: qo.pageSize ?? 20,
  }
  const res = await request.post('/api/channel-tiered-pricing/compare/list', payload)
  return res
}

/** 全局阶梯 vs 渠道阶梯 - 单模型 × 单渠道明细三栏 Diff */
export async function getCompareDetail(modelId: string, channelId: number): Promise<ApiResponse<CompareDetailVo>> {
  const res = await request.get('/api/channel-tiered-pricing/compare/detail', { params: { modelId, channelId } })
  return res
}
