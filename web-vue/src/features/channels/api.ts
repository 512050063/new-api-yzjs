import request from '@/utils/axios'
import type {
  AddChannelRequest,
  ChannelBatchRequest,
  ChannelTagRequest,
  CopyChannelParams,
  GetChannelsParams,
  GetChannelsResponse,
  GetChannelResponse,
  SearchChannelsParams,
  SearchChannelsResponse,
  UpdateChannelRequest,
  ApiResponse,
  ChannelTestResponse,
  ChannelKeyResponse,
  MultiKeyStatusResponse,
  PageEntity,
  ChannelQo,
  FetchModelsResponse,
  GetAllModelsResponse,
  GetGroupsResponse,
  ChannelVo
} from './types'

export function isApiSuccess(response: ApiResponse): boolean {
  return (
    response.code === 200 ||
    response.success === true ||
    response.message === 'success' ||
    response.message === 'Success'
  )
}

export async function getChannels(
  params: GetChannelsParams = {}
): Promise<GetChannelsResponse> {
  const pageNum = params.page || 1
  const pageSize = params.pageSize || 10
  const entity: ChannelQo = {}

  if (params.status !== undefined) {
    entity.status = params.status
  }
  if (params.type) {
    entity.type = params.type
  }

  const payload: PageEntity<ChannelQo> = {
    pageNum,
    pageSize,
    entity
  }

  const res = await request.post('/api/channel/list', payload)
  return res
}

export async function searchChannels(
  params: SearchChannelsParams
): Promise<SearchChannelsResponse> {
  const res = await request.post('/api/channel/search', params)
  return res
}

export async function getChannel(id: number): Promise<GetChannelResponse> {
  const res = await request.get(`/api/channel/${id}`)
  return res
}

export async function getChannelKey(id: number): Promise<ChannelKeyResponse> {
  const res = await request.post(`/api/channel/${id}/key`)
  return res
}

export async function createChannel(
  data: AddChannelRequest
): Promise<ApiResponse<ChannelVo>> {
  const res = await request.post('/api/channel/create', data.channel)
  return res
}

export async function updateChannel(
  id: number,
  data: any
): Promise<ApiResponse<ChannelVo>> {
  const res = await request.put('/api/channel/update', { id, ...data })
  return res
}

export async function deleteChannel(id: number): Promise<ApiResponse<void>> {
  const res = await request.delete(`/api/channel/${id}`)
  return res
}

export async function batchDeleteChannels(
  data: ChannelBatchRequest
): Promise<ApiResponse<void>> {
  const res = await request.delete('/api/channel/batch', { data })
  return res
}

export async function batchSetChannelTag(
  data: ChannelBatchRequest
): Promise<ApiResponse<void>> {
  const res = await request.put('/api/channel/batch/tag', data)
  return res
}

export async function enableTagChannels(
  tag: string
): Promise<ApiResponse<void>> {
  const res = await request.put(`/api/channel/tag/${tag}/enable`)
  return res
}

export async function disableTagChannels(
  tag: string
): Promise<ApiResponse<void>> {
  const res = await request.put(`/api/channel/tag/${tag}/disable`)
  return res
}

export async function editTagChannels(
  data: ChannelTagRequest
): Promise<ApiResponse<void>> {
  const res = await request.put('/api/channel/tag', data)
  return res
}

export async function getTagModels(tag: string): Promise<ApiResponse<string>> {
  const res = await request.get('/api/channel/tag/models', { params: { tag } })
  return res
}

export async function testChannel(id: number): Promise<ChannelTestResponse> {
  const res = await request.get(`/api/channel/test/${id}`)
  return res
}

export async function testAllChannels(): Promise<
  ApiResponse<Array<Record<string, unknown>>>
> {
  const res = await request.get('/api/channel/test')
  return res
}

export async function updateChannelBalance(
  id: number
): Promise<ApiResponse<void>> {
  const res = await request.post(`/api/channel/update_balance/${id}`)
  return res
}

export async function deleteDisabledChannels(): Promise<ApiResponse<void>> {
  const res = await request.delete('/api/channel/disabled')
  return res
}

export async function fetchModels(data: {
  baseUrl: string
  type: number
  key: string
}): Promise<FetchModelsResponse> {
  const res = await request.post('/api/channel/fetch_models', data)
  return res
}

export async function fetchUpstreamModels(
  id: number
): Promise<FetchModelsResponse> {
  const res = await request.get(`/api/channel/fetch_upstream_models/${id}`)
  return res
}

export async function getAllModels(): Promise<GetAllModelsResponse> {
  const res = await request.get('/api/channel/models')
  return res
}

export async function getGroups(): Promise<GetGroupsResponse> {
  const res = await request.get('/api/channel/all_groups')
  return res
}

export async function manageMultiKey(
  data: any
): Promise<MultiKeyStatusResponse | ApiResponse<void>> {
  const res = await request.post('/api/channel/multi_key/manage', data)
  return res
}

export async function getMultiKeyStatus(
  id: number,
  page?: number,
  pageSize?: number,
  status?: number
): Promise<MultiKeyStatusResponse> {
  return manageMultiKey({
    channel_id: id,
    action: 'get_key_status',
    page: page || 1,
    page_size: pageSize || 50,
    status,
  }) as Promise<MultiKeyStatusResponse>
}

export async function enableMultiKey(
  id: number,
  index: number
): Promise<ApiResponse<void>> {
  return manageMultiKey({
    channel_id: id,
    action: 'enable_key',
    key_index: index,
  }) as Promise<ApiResponse<void>>
}

export async function disableMultiKey(
  id: number,
  index: number
): Promise<ApiResponse<void>> {
  return manageMultiKey({
    channel_id: id,
    action: 'disable_key',
    key_index: index,
  }) as Promise<ApiResponse<void>>
}

export async function deleteMultiKey(
  id: number,
  index: number
): Promise<ApiResponse<void>> {
  return manageMultiKey({
    channel_id: id,
    action: 'delete_key',
    key_index: index,
  }) as Promise<ApiResponse<void>>
}

export async function enableAllMultiKeys(
  id: number
): Promise<ApiResponse<void>> {
  return manageMultiKey({
    channel_id: id,
    action: 'enable_all_keys',
  }) as Promise<ApiResponse<void>>
}

export async function disableAllMultiKeys(
  id: number
): Promise<ApiResponse<void>> {
  return manageMultiKey({
    channel_id: id,
    action: 'disable_all_keys',
  }) as Promise<ApiResponse<void>>
}

export async function deleteDisabledMultiKeys(
  id: number
): Promise<ApiResponse<void>> {
  return manageMultiKey({
    channel_id: id,
    action: 'delete_disabled_keys',
  }) as Promise<ApiResponse<void>>
}
