import { get, post, put, del } from '@/utils/request'
import type { PageResult, BannerVO, BannerSaveDTO } from '@/types'

export function getBannerList() {
  return get<BannerVO[]>('/admin/banners')
}

export function getBannerDetail(id: number) {
  return get<BannerVO>(`/admin/banners/${id}`)
}

export function createBanner(data: BannerSaveDTO) {
  return post<BannerVO>('/admin/banners', data)
}

export function updateBanner(id: number, data: BannerSaveDTO) {
  return put<BannerVO>(`/admin/banners/${id}`, data)
}

export function deleteBanner(id: number) {
  return del(`/admin/banners/${id}`)
}
