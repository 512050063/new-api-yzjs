import request from '@/utils/axios'
import type { ApiResponse } from '@/utils/axios'

export interface EnumItem {
  code: number
  label: string
}

export interface EnumMap {
  [key: string]: EnumItem[]
}

/**
 * 获取所有枚举类型
 */
export async function getAllEnums(): Promise<ApiResponse<EnumMap>> {
  const res = await request.get('/api/enum/list')
  return res
}

/**
 * 获取指定枚举类型
 * @param type 枚举类型名称，如 'ApiType', 'ChannelStatus' 等
 */
export async function getEnumByType(type: string): Promise<ApiResponse<EnumItem[]>> {
  const res = await request.get(`/api/enum/${type}`)
  return res
}
