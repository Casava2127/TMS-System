import http, { apiGet, apiPost } from './http'
import type { PageResult } from '../types/api'

export interface DiaGioi {
  id: number
  ma: string
  ten: string
}

export const searchHocVien = (body: any) => apiPost<PageResult>('/hoc-vien/search', body)
export const getHocVien = (id: number) => apiGet(`/hoc-vien/${id}`)
export const createHocVien = (body: any) => apiPost('/hoc-vien/create', body)
export const updateHocVien = (id: number, body: any) => apiPost(`/hoc-vien/update/${id}`, body)
export const deleteHocVien = (id: number) => apiPost(`/hoc-vien/delete/${id}`)

export const provinces = () => apiGet<DiaGioi[]>('/hoc-vien/province')
export const districts = (tinhId: number) => apiPost<DiaGioi[]>(`/hoc-vien/district/${tinhId}`)
export const wards = (huyenId: number) => apiPost<DiaGioi[]>(`/hoc-vien/ward/${huyenId}`)

export const importExcel = (file: File) => {
  const fd = new FormData()
  fd.append('file', file)
  return apiPost('/hoc-vien/import', fd)
}

export const uploadAvatar = (id: number, file: File) => {
  const fd = new FormData()
  fd.append('file', file)
  return apiPost(`/hoc-vien/${id}/avatar`, fd)
}

export const exportExcel = async (): Promise<Blob> => {
  const resp: any = await http.get('/hoc-vien/export', { responseType: 'blob' })
  return resp.data as Blob
}
