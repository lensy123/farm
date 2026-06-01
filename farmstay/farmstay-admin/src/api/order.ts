import { get, put } from '@/utils/request'
import type { PageResult, OrderVO, OrderStatusUpdateDTO } from '@/types'

export function getOrderList(params: {
  page?: number
  pageSize?: number
  orderType?: string
  status?: string
  keyword?: string
}) {
  return get<PageResult<OrderVO>>('/admin/orders', params)
}

export function getOrderDetail(orderNo: string) {
  return get<OrderVO>(`/admin/orders/${orderNo}`)
}

export function updateOrderStatus(orderNo: string, data: OrderStatusUpdateDTO) {
  return put(`/admin/orders/${orderNo}/status`, data)
}

export function cancelOrder(orderNo: string, reason?: string) {
  return put(`/admin/orders/${orderNo}/cancel`, { reason })
}

export function getStatusCounts() {
  return get<Record<string, number>>('/admin/orders/count-by-status')
}
