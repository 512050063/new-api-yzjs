import request from '@/utils/axios'
import type { Role, ApiResponse } from './types'

export async function getAllRoles(): Promise<ApiResponse<Role[]>> {
  const res = await request.get('/api/role/list')
  return res
}

export async function getRolesByUserId(userId: number): Promise<ApiResponse<Role[]>> {
  const res = await request.get(`/api/role/user/${userId}`)
  return res
}

export async function getRoleById(id: number): Promise<ApiResponse<Role>> {
  const res = await request.get(`/api/role/${id}`)
  return res
}

export async function createRole(data: Partial<Role>): Promise<ApiResponse<boolean>> {
  const res = await request.post('/api/role/create', data)
  return res
}

export async function updateRole(data: Role): Promise<ApiResponse<boolean>> {
  const res = await request.put('/api/role/update', data)
  return res
}

export async function deleteRole(id: number): Promise<ApiResponse<boolean>> {
  const res = await request.delete(`/api/role/${id}`)
  return res
}

export async function assignMenusToRole(roleId: number, menuIds: number[]): Promise<ApiResponse<boolean>> {
  const res = await request.post(`/api/role/${roleId}/assign-menus`, menuIds)
  return res
}

export async function getMenuIdsByRoleId(roleId: number): Promise<ApiResponse<number[]>> {
  const res = await request.get(`/api/role/${roleId}/menu-ids`)
  return res
}
