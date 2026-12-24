import { apiGet, apiPost } from './http'

export const batchDiemDanh = (b: any) => apiPost('/diem-danh/batch', b)
export const theoBuoi = (lopHocId: number, buoiSo: number) =>
  apiPost<any[]>(`/diem-danh/buoi?lopHocId=${lopHocId}&buoiSo=${buoiSo}`)
export const thongKeChuyenCan = (hocVienId: number, lopId: number) =>
  apiGet<any>(`/diem-danh/thong-ke?hocVienId=${hocVienId}&lopId=${lopId}`)
