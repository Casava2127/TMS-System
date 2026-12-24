import { apiGet, apiPost } from './http'

export const nhapDiem = (b: any) => apiPost('/diem-thi/nhap', b)
export const bangDiemLop = (lopId: number) => apiGet<any[]>(`/diem-thi/lop/${lopId}`)
