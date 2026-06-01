import { get, put } from '@/utils/request'
import type { PageResult, OrderVO } from '@/types'

export function getReservationList(params: {
  page?: number
  pageSize?: number
  date?: string
  status?: string
  keyword?: string
}) {
  return get<PageResult<OrderVO>>('/admin/reservations', params)
}

export function getReservationDetail(orderId: number) {
  return get<OrderVO>(`/admin/reservations/${orderId}`)
}

export function confirmReservation(orderId: number) {
  return put(`/admin/reservations/${orderId}/confirm`)
}

export function arriveReservation(orderId: number) {
  return put(`/admin/reservations/${orderId}/arrive`)
}

export function cancelReservation(orderId: number, reason?: string) {
  return put(`/admin/reservations/${orderId}/cancel`, { reason })
}

export function getReservationCalendar(year: number, month: number) {
  return get<Record<string, number>>('/admin/reservations/calendar', { year, month })
}
