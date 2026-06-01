import { get, post, put, del } from '@/utils/request'
import type { CategoryVO, CategorySaveDTO, BatchSortDTO } from '@/types'

export function getCategoryList() {
  return get<CategoryVO[]>('/admin/categories')
}

export function saveCategory(data: CategorySaveDTO) {
  return post<CategoryVO>('/admin/categories', data)
}

export function updateCategory(id: number, data: CategorySaveDTO) {
  return put<CategoryVO>(`/admin/categories/${id}`, data)
}

export function deleteCategory(id: number) {
  return del(`/admin/categories/${id}`)
}

export function batchSort(data: BatchSortDTO[]) {
  return put('/admin/categories/batch-sort', data)
}
