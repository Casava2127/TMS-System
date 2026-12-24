import { apiPost } from './http'
import type { PageResult } from '../types/api'

export const searchDangKy = (b: any) => apiPost<PageResult>('/dang-ky/search', b)
export const enroll = (b: any) => apiPost('/dang-ky/enroll', b)
export const huyDangKy = (id: number) => apiPost(`/dang-ky/huy/${id}`)
