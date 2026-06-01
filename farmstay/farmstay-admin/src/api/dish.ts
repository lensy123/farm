import { get, post, put, del } from '@/utils/request'
import type { PageResult, DishVO, DishSaveDTO, BatchStatusDTO } from '@/types'

export function getDishList(params: {
  page?: number
  pageSize?: number
  categoryId?: number
  keyword?: string
  status?: number
}) {
  return get<PageResult<DishVO>>('/admin/dishes', params)
}

export function getDishDetail(id: number) {
  return get<DishVO>(`/admin/dishes/${id}`)
}

export function createDish(data: DishSaveDTO) {
  return post<DishVO>('/admin/dishes', data)
}

export function updateDish(id: number, data: DishSaveDTO) {
  return put<DishVO>(`/admin/dishes/${id}`, data)
}

export function deleteDish(id: number) {
  return del(`/admin/dishes/${id}`)
}

export function updateDishStatus(id: number, status: number) {
  return put(`/admin/dishes/${id}/status`, { status })
}

export function batchUpdateStatus(data: BatchStatusDTO) {
  return put('/admin/dishes/batch-status', data)
}
