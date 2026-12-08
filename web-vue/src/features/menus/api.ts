import request from '@/utils/axios'
import type { Menu, ApiResponse } from './types'

export async function getCurrentUserMenus(): Promise<ApiResponse<Menu[]>> {
  const res = await request.get('/api/menu/user/current')
  return res
}

export async function getMenusByUserId(userId: number): Promise<ApiResponse<Menu[]>> {
  const res = await request.get(`/api/menu/user/${userId}`)
  return res
}

export async function getMenusByRoleId(roleId: number): Promise<ApiResponse<Menu[]>> {
  const res = await request.get(`/api/menu/role/${roleId}`)
  return res
}

export async function getAllMenus(): Promise<ApiResponse<Menu[]>> {
  const res = await request.get('/api/menu/list')
  return res
}

export async function getMenuTree(): Promise<ApiResponse<Menu[]>> {
  const res = await request.get('/api/menu/tree')
  return res
}

export async function getMenuById(id: number): Promise<ApiResponse<Menu>> {
  const res = await request.get(`/api/menu/${id}`)
  return res
}

export async function createMenu(data: Partial<Menu>): Promise<ApiResponse<boolean>> {
  const res = await request.post('/api/menu/create', data)
  return res
}

export async function updateMenu(data: Menu): Promise<ApiResponse<boolean>> {
  const res = await request.put('/api/menu/update', data)
  return res
}

export async function deleteMenu(id: number): Promise<ApiResponse<boolean>> {
  const res = await request.delete(`/api/menu/${id}`)
  return res
}
