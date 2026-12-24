# TMS Backend — Hướng dẫn chạy & API

Backend Spring Boot 2.4.5 / Java 8 / MySQL 8. Kiến trúc: **Controller → Service → DbContext → Stored Procedure**.
Toàn bộ nghiệp vụ nằm trong Stored Procedure MySQL; tầng Java chỉ build tham số và gọi SP, trả về `ApiResult` chuẩn.

## 1. Yêu cầu
- JDK 8, Maven wrapper (`mvnw.cmd`)
- MySQL 8.x đang chạy ở `localhost:3306`

## 2. Tạo CSDL + nạp Stored Procedure (chạy 1 lần)
Các script nằm ở `src/main/resources/db/`. Chạy lần lượt bằng tài khoản root:

```powershell
$mysql = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
& $mysql -u root -p < src\main\resources\db\00_init.sql          # tạo database tms_db + user tms_user/tuxa
& $mysql -u root -p tms_db < src\main\resources\db\01_schema.sql  # tạo bảng + seed danh mục, địa giới
& $mysql -u root -p tms_db < src\main\resources\db\02_procedures.sql  # tạo toàn bộ stored procedure
```

> Nếu dùng user/DB khác, override bằng biến môi trường `DB_URL`, `DB_USER`, `DB_PWD` khi chạy app.

## 3. Chạy ứng dụng
```powershell
.\mvnw.cmd spring-boot:run
```
- Cổng: **11080** · Swagger UI: `http://localhost:11080/swagger-ui/` · OpenAPI: `/v3/api-docs`
- Health: `http://localhost:11080/actuator/health`

## 4. Bảo mật khi test
Dự án là **OAuth2 Resource Server + JWT** (verify bằng public key từ Keycloak/UAA). Để test nhanh không cần JWT,
các endpoint nghiệp vụ đang được whitelist trong `security/SecurityConfig.java` (giống `/danh-muc/**`).
**Production:** gỡ các dòng whitelist nghiệp vụ để mọi request bắt buộc có Bearer JWT hợp lệ.

## 5. Danh sách API (10 đối tượng)
| Đối tượng | Base path | Endpoint chính |
|-----------|-----------|----------------|
| 1. Danh mục | `/danh-muc` | `GET /loai/{loaiDm}`, `GET /{id}`, `POST /create`, `POST /update/{id}`, `POST /delete/{id}` |
| 2. Học viên | `/hoc-vien` | `POST /search`, `GET /{id}`, `POST /create`, `POST /update/{id}`, `POST /delete/{id}`, `POST /import`, `GET /export`, `POST /{id}/avatar`, `GET /province`, `POST /district/{tinhId}`, `POST /ward/{huyenId}` |
| 3. Giáo viên | `/giao-vien` | `GET`, `GET /{id}`, `POST /create`, `POST /update/{id}`, `POST /doi-trang-thai` |
| 4. Khóa học | `/khoa-hoc` | `GET`, `GET /{id}`, `POST /create`, `POST /update/{id}`, `POST /delete/{id}` |
| 5. Lớp học | `/lop-hoc` | `POST /search`, `GET /{id}/detail`, `POST /create`, `POST /update/{id}` |
| 6. Đăng ký | `/dang-ky` | `POST /enroll`, `POST /huy/{id}`, `POST /search` |
| 7. Học phí | `/hoc-phi` | `POST /thanh-toan`, `GET /cong-no/{hocVienId}`, `POST /doanh-thu` |
| 8. Điểm danh | `/diem-danh` | `POST /batch`, `POST /buoi`, `GET /thong-ke` |
| 9. Điểm thi | `/diem-thi` | `POST /nhap`, `GET /lop/{lopId}` |
| 10. Chứng chỉ | `/chung-chi` | `POST /kiem-tra/{dangKyId}`, `POST /cap`, `GET /{id}/download`, `POST /search` |

## 6. Thử nhanh (sau khi seed)
```bash
# Danh mục trình độ (có seed sẵn)
curl http://localhost:11080/danh-muc/loai/TRINH_DO

# Tạo khóa học (mô tả được jsoup sanitize)
curl -X POST http://localhost:11080/khoa-hoc/create -H "Content-Type: application/json" \
  -d '{"tenKh":"Tiếng Anh A1","trinhDoId":1,"soBuoi":20,"hocPhi":2000000,"moTa":"<b>Khoá cơ bản</b>"}'
```

## 7. Ghi chú trung thực
- **Import Excel:** cột theo thứ tự `maHv, hoTen, gioiTinh, ngaySinh(yyyy-MM-dd), email, sdt, diaChi, xaphuongId` (dòng 1 là tiêu đề).
- **MinIO (ảnh học viên / bản sao chứng chỉ):** tuỳ chọn; nếu chưa chạy MinIO thì các API upload ảnh sẽ trả lỗi nghiệp vụ, các API khác không ảnh hưởng.
- **Multi-datasource (báo cáo doanh thu):** minh hoạ `setConnection(FINANCE)`; `ConnectionManager` hiện fallback về DEFAULT nên an toàn khi chưa cấu hình pool riêng.
- **Chống SQLi tầng HTTP (Interceptor):** `InterceptorConfig` đang comment như bản gốc; tầng SQLi đang hoạt động là `DbContext.validateSqlInjection`. Tham số JSON/Base64 dùng `Types.CLOB` để không bị quét nhầm (đã parse an toàn bằng JSON_TABLE / parameterized).
