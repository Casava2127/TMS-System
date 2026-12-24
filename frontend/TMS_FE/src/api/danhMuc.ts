import { apiGet, apiPost } from './http'

export interface DanhMuc {
  id: number
  loai_dm: string
  ma: string
  ten: string
  thu_tu: number
  trang_thai: number
}

export const LOAI_DM_OPTIONS = [
  { value: 'TRINH_DO', label: 'Trình độ' },
  { value: 'CA_HOC', label: 'Ca học' },
  { value: 'PHONG_HOC', label: 'Phòng học' },
  { value: 'HINH_THUC_TT', label: 'Hình thức thanh toán' },
]

export const listByLoai = (loai: string) => apiGet<DanhMuc[]>(`/danh-muc/loai/${loai}`)
export const createDanhMuc = (body: any) => apiPost('/danh-muc/create', body)
export const updateDanhMuc = (id: number, body: any) => apiPost(`/danh-muc/update/${id}`, body)
export const deleteDanhMuc = (id: number) => apiPost(`/danh-muc/delete/${id}`)
