import { post } from '@/utils/request'
import type { AdminLoginVO } from '@/types'

export function login(username: string, password: string) {
  return post<AdminLoginVO>('/admin/login', { username, password })
}
