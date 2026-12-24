import { apiGet, apiPost } from './http'

export const listGiaoVien = (hoTen = '', trangThai: number | null = null) => {
  const q = new URLSearchParams()
  if (hoTen) q.set('hoTen', hoTen)
  if (trangThai !== null && trangThai !== undefined) q.set('trangThai', String(trangThai))
  const s = q.toString()
  return apiGet<any[]>(`/giao-vien${s ? '?' + s : ''}`)
}
export const createGiaoVien = (b: any) => apiPost('/giao-vien/create', b)
export const updateGiaoVien = (id: number, b: any) => apiPost(`/giao-vien/update/${id}`, b)
export const doiTrangThaiGiaoVien = (b: any) => apiPost('/giao-vien/doi-trang-thai', b)
