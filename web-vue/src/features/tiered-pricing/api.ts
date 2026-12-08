import request from '@/utils/axios';
import type {
  TieredPricingVo,
  TieredPricingDto,
  TieredPricingHistoryVo,
  GetTieredPricingListParams,
  ApiResponse,
  PageResult,
} from './types';

export function isApiSuccess(response: ApiResponse): boolean {
  return (
    response.code === 200 ||
    response.success === true ||
    response.message === 'success' ||
    response.message === 'Success'
  );
}

/**
 * scope=-1 时使用官方定价接口，否则使用阶梯定价接口
 */
const basePath = (scope?: number): string =>
  scope === -1 ? '/api/official-pricing' : '/api/tiered-pricing';

const serializeModalities = (arr?: string[]): string | undefined => {
  if (!arr || arr.length === 0) return undefined;
  return arr.join(',');
};

const deserializeModalities = (str?: string): string[] => {
  if (!str) return [];
  return str.split(',').filter(Boolean);
};

const serializeFormData = (data: TieredPricingDto): TieredPricingDto => {
  // resolutions / tiers / durations 通过 ...data 整体透传，其中已包含 resolution 的 pricePerImage 字段
  return {
    ...data,
    inputModalities: serializeModalities(data.inputModalities) as unknown as string[],
    outputModalities: serializeModalities(data.outputModalities) as unknown as string[],
    capabilities: serializeModalities(data.capabilities) as unknown as string[],
  };
};

const deserializeVo = (vo: TieredPricingVo): TieredPricingVo => {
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

/**
 * 获取阶梯定价列表（分页）
 */
export async function getTieredPricingList(
  params: GetTieredPricingListParams = {}
): Promise<ApiResponse<PageResult<TieredPricingVo>>> {
  const page = params.page || 1;
  const pageSize = params.pageSize || 20;
  const modelName = params.modelName;
  const modelCategory = params.modelCategory;
  const pricingStatus = params.pricingStatus;
  const pricingMode = params.pricingMode;
  const scope = params.pricingScope;

  const res = await request.post(`${basePath(scope)}/list`, {
    pageNum: page,
    pageSize,
    entity: {
      modelName,
      modelCategory,
      pricingStatus,
      pricingMode,
      pricingScope: scope,
    },
  });
  if (res?.data?.records) {
    res.data.records = res.data.records.map((vo: TieredPricingVo) => deserializeVo(vo));
  }
  return res;
}

/**
 * 获取阶梯定价详情
 */
export async function getTieredPricingDetail(
  id: number,
  scope?: number
): Promise<ApiResponse<TieredPricingVo>> {
  const res = await request.get(`${basePath(scope)}/${id}`);
  if (res?.data) {
    res.data = deserializeVo(res.data);
  }
  return res;
}

/**
 * 新增阶梯定价
 */
export async function createTieredPricing(
  data: TieredPricingDto,
  scope?: number
): Promise<ApiResponse<TieredPricingVo>> {
  const payload = serializeFormData(data);
  const res = await request.post(`${basePath(scope)}`, payload);
  if (res?.data) {
    res.data = deserializeVo(res.data);
  }
  return res;
}

/**
 * 更新阶梯定价
 */
export async function updateTieredPricing(
  id: number,
  data: TieredPricingDto,
  scope?: number
): Promise<ApiResponse<TieredPricingVo>> {
  const payload = serializeFormData(data);
  const res = await request.put(`${basePath(scope)}/${id}`, payload);
  if (res?.data) {
    res.data = deserializeVo(res.data);
  }
  return res;
}

/**
 * 删除阶梯定价
 */
export async function deleteTieredPricing(
  id: number,
  scope?: number
): Promise<ApiResponse<boolean>> {
  const res = await request.delete(`${basePath(scope)}/${id}`);
  return res;
}

/**
 * 切换定价状态
 */
export async function togglePricingStatus(
  id: number,
  status: number,
  scope?: number
): Promise<ApiResponse<TieredPricingVo>> {
  const res = await request.put(`${basePath(scope)}/${id}/status?status=${status}`);
  return res;
}

/**
 * 关联官方定价（记录引用模式）
 */
export async function bindOfficialPricing(
  id: number,
  officialPricingId: number
): Promise<ApiResponse<boolean>> {
  const res = await request.put(
    `/api/tiered-pricing/${id}/official-ref?officialPricingId=${officialPricingId}`
  );
  return res;
}

/**
 * 解除关联官方定价
 */
export async function unbindOfficialPricing(
  id: number
): Promise<ApiResponse<boolean>> {
  const res = await request.delete(`/api/tiered-pricing/${id}/official-ref`);
  return res;
}

/**
 * 获取历史版本列表
 */
export async function getPricingHistory(
  id: number,
  scope?: number
): Promise<ApiResponse<TieredPricingHistoryVo[]>> {
  const res = await request.get(`${basePath(scope)}/${id}/history`);
  return res;
}

/**
 * 获取供应商名称列表
 */
export async function getSupplierNameList(): Promise<string[]> {
  try {
    const res = await request.get('/api/supplier/list');
    return res?.data || [];
  } catch (error) {
    console.error('Failed to fetch supplier list:', error);
    return [];
  }
}
