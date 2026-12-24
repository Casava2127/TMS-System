// Khung response chuẩn của backend (ApiResult / Response).
export interface ApiResult<T = any> {
  error: string
  error_code: string
  message: string
  message_detail: string | null
  request_id: string
  data: T
}

// Kết quả phân trang (PageResult của backend).
export interface PageResult<T = any> {
  items: T[]
  totalElement: number
  pageNumber: number
  pageSize: number
}

export const SUCCESS_CODE = 'BSS-00000000'
