import { get, put, del } from '@/utils/request'
import type { PageResult, ReviewVO, DishRatingVO } from '@/types'

export function getReviewList(params: {
  page?: number
  pageSize?: number
  dishId?: number
  status?: number
}) {
  return get<PageResult<ReviewVO>>('/admin/reviews', params)
}

export function updateReviewStatus(id: number, status: number) {
  return put(`/admin/reviews/${id}/status`, { status })
}

export function deleteReview(id: number) {
  return del(`/admin/reviews/${id}`)
}

export function getDishRating(dishId?: number) {
  return get<DishRatingVO[]>(`/admin/reviews/dish-rating`, dishId ? { dishId } : undefined)
}
