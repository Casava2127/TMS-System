import { apiGet, apiPost } from './http'

export const thanhToan = (b: any) => apiPost('/hoc-phi/thanh-toan', b)
export const congNo = (hocVienId: number) => apiGet<any[]>(`/hoc-phi/cong-no/${hocVienId}`)
export const doanhThu = (b: any) => apiPost<any[]>('/hoc-phi/doanh-thu', b)
