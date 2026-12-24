import http, { apiPost } from './http'
import type { PageResult } from '../types/api'

export const searchChungChi = (b: any) => apiPost<PageResult>('/chung-chi/search', b)
export const kiemTraChungChi = (dangKyId: number) => apiPost<any>(`/chung-chi/kiem-tra/${dangKyId}`)
export const capChungChi = (dangKyId: number, nguoiKy: string, file?: File) => {
  const fd = new FormData()
  if (file) fd.append('file', file)
  const q = `dangKyId=${dangKyId}` + (nguoiKy ? `&nguoiKy=${encodeURIComponent(nguoiKy)}` : '')
  return apiPost(`/chung-chi/cap?${q}`, fd)
}
export const downloadChungChi = async (id: number): Promise<Blob> => {
  const r: any = await http.get(`/chung-chi/${id}/download`, { responseType: 'blob' })
  return r.data as Blob
}
