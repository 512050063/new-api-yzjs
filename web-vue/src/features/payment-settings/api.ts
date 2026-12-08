import request from '@/utils/axios'
import type {
  GetSettingResponse,
  BatchUpdateSettingRequest,
  UpdateSettingResponse,
} from './types'

export async function getSettingByKey(key: string): Promise<GetSettingResponse> {
  const res = await request.get(`/api/setting/${key}`)
  return res
}

export async function batchUpdateSettings(settings: BatchUpdateSettingRequest[]): Promise<UpdateSettingResponse> {
  const res = await request.put('/api/setting/batch', settings)
  return res
}
