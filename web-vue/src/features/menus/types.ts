export interface Menu {
  id: number
  pid: number
  name: string
  url?: string
  authority?: string
  type?: number
  openStyle?: number
  icon?: string
  sort?: number
  createdAt?: number
  updatedAt?: number
  deleted?: number
  children?: Menu[]
}

export interface ApiResponse<T = unknown> {
  code?: number
  success?: boolean
  message?: string
  data?: T
}
