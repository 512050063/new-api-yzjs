import request from '@/utils/axios';
import { getTieredPricingDetail } from '@/features/tiered-pricing/api';
import type { PlazaCardModel, ModelSquareCompareVo } from './types';
import type { TieredPricingVo, ApiResponse, PageResult } from '@/features/tiered-pricing/types';

export interface PlazaListParams {
  pageNum?: number;
  pageSize?: number;
  keyword?: string;
  modelCategory?: string;
  pricingMode?: string;
  sortField?: 'updatedAt' | 'name';
  sortOrder?: 'asc' | 'desc';
}

interface ModelSquarePayload {
  pageNum: number;
  pageSize: number;
  entity: {
    modelName?: string;
    modelCategory?: string;
    pricingMode?: string;
    pricingStatus: number;
  };
}

export type PlazaListResponse = ApiResponse<PageResult<PlazaCardModel>>;

export function enrichCard(vo: TieredPricingVo): PlazaCardModel {
  return {
    ...vo,
    tiers: vo?.tiers,
    resolutions: vo?.resolutions,
    durations: vo?.durations,
  };
}

function enrichCompare(compare: ModelSquareCompareVo): PlazaCardModel {
  const platform = compare.platform ?? ({} as TieredPricingVo);
  return {
    ...platform,
    tiers: platform.tiers,
    resolutions: platform.resolutions,
    durations: platform.durations,
    official: compare.official ?? null,
    linkedExplicitly: compare.linkedExplicitly ?? false,
  };
}

export async function getPlazaList(params: PlazaListParams): Promise<PlazaListResponse> {
  // 注意：axios.ts 响应拦截器（return response.data）已把 AxiosResponse unwrap 为原始后端 Result →
  //   res = { success, code, message, data: Page<ModelSquareCompareVo> }
  // 对齐后端 TieredPricingController#modelSquareCompare：
  //   @PostMapping("/tiered-pricing/modelSquareCompare")
  //   public Result<Page<ModelSquareCompareVo>> modelSquareCompare(@RequestBody PageEntity<TieredPricingQo> pageEntity)
  const payload: ModelSquarePayload = {
    pageNum: params.pageNum ?? 1,
    pageSize: params.pageSize ?? 24,
    entity: {
      modelName: params.keyword,
      modelCategory: params.modelCategory,
      pricingMode: params.pricingMode,
      pricingStatus: 1,
    },
  };

  try {
    // res 已是拦截器 unwrap 后的后端原始响应
    const res = (await request.post<ApiResponse<PageResult<ModelSquareCompareVo>>>(
      '/api/tiered-pricing/modelSquareCompare',
      payload
    )) as unknown as ApiResponse<PageResult<ModelSquareCompareVo>>;

    const success = res?.success;
    const code = res?.code;
    const isSuccess = success === true || code === 200 || code === undefined;

    if (!isSuccess) {
      const message = res?.message || '获取模型广场列表失败';
      console.error('[getPlazaList] API failed:', { code, success, message });
    }

    const pageData = res?.data; // Result.data = Page：{ records, total, size, current, pages }
    const rawRecords = (pageData?.records as ModelSquareCompareVo[]) ?? [];
    const records = rawRecords.map(enrichCompare);

    return {
      code,
      success: isSuccess,
      message: res?.message,
      data: {
        records,
        total: pageData?.total ?? 0,
        size: pageData?.size ?? payload.pageSize,
        current: pageData?.current ?? payload.pageNum,
        pages: pageData?.pages ?? 0,
      },
    };
  } catch (error) {
    console.error('[getPlazaList] Request error:', error);
    return {
      success: false,
      message: error instanceof Error ? error.message : '网络请求异常',
      data: {
        records: [],
        total: 0,
        size: params.pageSize ?? 24,
        current: params.pageNum ?? 1,
        pages: 0,
      },
    };
  }
}

export async function getPlazaDetail(id: number) {
  const res = await getTieredPricingDetail(id);
  return {
    ...res,
    data: enrichCard(res?.data as TieredPricingVo),
  };
}
