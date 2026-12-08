export interface Role {
  id: number
  name: string
  remark?: string
  dataScope?: number
  orgId?: number
  projectId?: number
  createdAt?: number
  updatedAt?: number
  deleted?: number
}

export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}
