import request from '@/utils/axios'

export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}

export async function assignRolesToUser(userId: number, roleIds: number[]): Promise<ApiResponse<boolean>> {
  const res = await request.post(`/api/user-role/user/${userId}/assign-roles`, roleIds)
  return res
}

export async function getRoleIdsByUserId(userId: number): Promise<ApiResponse<number[]>> {
  const res = await request.get(`/api/user-role/user/${userId}/role-ids`)
  return res
}
