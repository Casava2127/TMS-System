import { apiGet, apiPost } from './http'

export const listKhoaHoc = (tenKh = '') =>
  apiGet<any[]>(`/khoa-hoc${tenKh ? '?tenKh=' + encodeURIComponent(tenKh) : ''}`)
export const getKhoaHoc = (id: number) => apiGet(`/khoa-hoc/${id}`)
export const createKhoaHoc = (b: any) => apiPost('/khoa-hoc/create', b)
export const updateKhoaHoc = (id: number, b: any) => apiPost(`/khoa-hoc/update/${id}`, b)
export const deleteKhoaHoc = (id: number) => apiPost(`/khoa-hoc/delete/${id}`)
