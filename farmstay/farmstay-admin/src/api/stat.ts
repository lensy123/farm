import { get } from '@/utils/request'
import type { StatOverviewVO, StatTrendVO, HotDishVO, OrderStatusStatVO } from '@/types'

export function getTodayOverview() {
  return get<StatOverviewVO>('/admin/dashboard/today')
}

/** period: 7 | 30 | 12；也可传入 startDate/endDate 按日期范围查询 */
export function getTrend(params: { period?: number; startDate?: string; endDate?: string }) {
  return get<StatTrendVO[]>('/admin/dashboard/trend', params)
}

export function getDishRanking(params?: { startDate?: string; endDate?: string }) {
  return get<HotDishVO[]>('/admin/dashboard/dish-ranking', params || {})
}

export function getOrderStatusStat() {
  return get<OrderStatusStatVO[]>('/admin/stat/order-status')
}

export function exportStat(params: { startDate: string; endDate: string }) {
  return get('/admin/stat/export', params)
}
