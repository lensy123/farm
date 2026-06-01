import { get, put } from '@/utils/request'
import type { SystemConfigVO, SystemConfigUpdateDTO } from '@/types'

export function getConfigList() {
  return get<SystemConfigVO[]>('/admin/config')
}

export function batchUpdateConfig(data: SystemConfigUpdateDTO) {
  return put('/admin/config', data)
}
