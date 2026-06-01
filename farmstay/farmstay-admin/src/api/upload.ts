import { post } from '@/utils/request'
import type { UploadVO } from '@/types'

export function uploadImage(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return post<UploadVO>('/admin/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
