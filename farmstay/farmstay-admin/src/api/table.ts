import { get, post, put, del } from '@/utils/request'
import type { TableVO, TableSaveDTO } from '@/types'

export function getTableList() {
  return get<TableVO[]>('/admin/tables')
}

export function getTableDetail(id: number) {
  return get<TableVO>(`/admin/tables/${id}`)
}

export function createTable(data: TableSaveDTO) {
  return post<TableVO>('/admin/tables', data)
}

export function updateTable(id: number, data: TableSaveDTO) {
  return put<TableVO>(`/admin/tables/${id}`, data)
}

export function deleteTable(id: number) {
  return del(`/admin/tables/${id}`)
}

export function updateTableStatus(id: number, status: number) {
  return put(`/admin/tables/${id}/status`, { status })
}

export function generateQrCode(id: number) {
  return post<{ qrCode: string }>(`/admin/tables/${id}/qrcode`)
}
