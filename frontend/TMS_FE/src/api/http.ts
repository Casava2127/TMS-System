import axios, { type AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { SUCCESS_CODE } from '../types/api'

/**
 * Axios instance dùng chung:
 *  - Gắn JWT (nếu có) vào header Authorization.
 *  - Bóc vỏ ApiResult: thành công -> trả thẳng `data`; lỗi nghiệp vụ -> ElMessage + reject.
 *  - Endpoint nhị phân (export/download) dùng responseType 'blob' -> bỏ qua bóc vỏ.
 */
const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 30000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('tms_token')
  if (token && config.headers) {
    ;(config.headers as any).Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (resp) => {
    const d: any = resp.data
    // Blob (export/download) hoặc dữ liệu không phải ApiResult -> trả nguyên trạng.
    if (resp.config.responseType === 'blob') return resp
    if (d && typeof d === 'object' && 'error_code' in d) {
      if (d.error_code !== SUCCESS_CODE) {
        ElMessage.error(d.message_detail || d.message || 'Có lỗi xảy ra')
        return Promise.reject(d)
      }
      return d.data
    }
    return d
  },
  (err) => {
    const d = err?.response?.data
    ElMessage.error(d?.message_detail || d?.message || err.message || 'Lỗi kết nối máy chủ')
    return Promise.reject(err)
  },
)

// Helper giữ kiểu trả về đã bóc vỏ.
export const apiGet = <T = any>(url: string, config?: AxiosRequestConfig) =>
  http.get(url, config) as unknown as Promise<T>
export const apiPost = <T = any>(url: string, body?: any, config?: AxiosRequestConfig) =>
  http.post(url, body, config) as unknown as Promise<T>

export default http
