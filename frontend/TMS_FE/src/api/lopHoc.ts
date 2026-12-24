import { apiGet, apiPost } from './http'
import type { PageResult } from '../types/api'

export const searchLopHoc = (b: any) => apiPost<PageResult>('/lop-hoc/search', b)
export const detailLopHoc = (id: number) => apiGet<any>(`/lop-hoc/${id}/detail`)
export const createLopHoc = (b: any) => apiPost('/lop-hoc/create', b)
export const updateLopHoc = (id: number, b: any) => apiPost(`/lop-hoc/update/${id}`, b)
