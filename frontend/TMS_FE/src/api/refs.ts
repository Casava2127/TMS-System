import { apiGet, apiPost } from './http'
import type { PageResult } from '../types/api'

// Loader cho dropdown tham chiếu dùng chung giữa các module.
export const refKhoaHoc = () => apiGet<any[]>('/khoa-hoc')
export const refGiaoVien = () => apiGet<any[]>('/giao-vien')
export const refLopHoc = () => apiPost<PageResult>('/lop-hoc/search', { pageNumber: 1, pageSize: 500 })
export const refHocVien = () => apiPost<PageResult>('/hoc-vien/search', { pageNumber: 1, pageSize: 1000 })
export const refDanhMuc = (loai: string) => apiGet<any[]>(`/danh-muc/loai/${loai}`)
