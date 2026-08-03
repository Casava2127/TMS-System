# ĐỀ TÀI: HỆ THỐNG QUẢN LÝ TRUNG TÂM ĐÀO TẠO (TMS - Training Management System)

> Đặc tả kỹ thuật Backend, mô phỏng **nguyên vẹn** kiến trúc của dự án OneBSS/ECMS hiện tại
> (Controller → Service → DbContext → Stored Procedure), chỉ thay **Oracle → MySQL 8.x**.
> Quy mô: **10 đối tượng nghiệp vụ**, mỗi đối tượng có một nhóm yêu cầu kỹ thuật khác nhau.

---

## PHẦN A. BỐI CẢNH & KIẾN TRÚC TỔNG THỂ

### A.1. Mô tả nghiệp vụ
Xây dựng backend cho một **trung tâm đào tạo tin học/ngoại ngữ**. Hệ thống quản lý học viên, giáo viên,
khóa học, lớp học, đăng ký học, học phí, điểm danh, điểm thi và cấp chứng chỉ.

### A.2. Nguyên tắc kiến trúc (BẮT BUỘC giữ giống dự án mẫu)
1. **Spring Boot** microservice, phân lớp: `Controller → Service → DbContext → MySQL`.
2. **Toàn bộ nghiệp vụ nằm trong Stored Procedure của MySQL.** Tầng Java "mỏng":
   Service chỉ build tham số và gọi SP; **không viết business logic, không dùng JPA Entity/Repository để CRUD.**
3. Mọi API trả về **một định dạng JSON thống nhất** qua lớp `ApiResult` (kế thừa `Response`).
4. Controller theo đúng khuôn:
   ```java
   ApiResult rs = new ApiResult();
   try { rs.setData(service.xxx(...)); }
   catch (AppSqlException e) { rs.setException(e); }
   return rs.getResponseEntity();
   ```
5. Service build `ArrayList<SqlParameter>` (INPUT/OUTPUT + `java.sql.Types`) rồi gọi `DbContext.executeSp...`.
6. Validate đầu vào bằng annotation trên DTO (`@Valid @RequestBody`), thông báo lỗi tiếng Việt gom ở `ModelValidation`.
7. Bảo mật OAuth2 + filter; `DbContext` chống SQL Injection cho tham số chuỗi.
8. Đăng ký Eureka, log Fluentd, lưu file MinIO (giữ như dự án gốc — tùy chọn).

### A.3. Cấu trúc package (giữ nguyên convention `vn.vnpt`)
```
vn.vnpt
 ├─ TmsApplication.java              # @SpringBootApplication, @EnableEurekaClient, @ComponentScan
 ├─ TmsContextInitializer.java       # nạp cấu hình sớm, ép TimeZone UTC
 ├─ security/                        # SecurityConfig (OAuth2) + AuthenticationFilter
 ├─ database/                        # DbContext, SqlParameter, ConnectionManager, AppSqlException,
 │                                   #   SqlInjectionValidator, DataSourceConfig...
 ├─ message/                         # ApiResult, Response, Message, ModelValidation, PaginationInput
 ├─ common/, log/, storage/, validator/, interceptor/
 └─ vnptit/tms/                      # CODE NGHIỆP VỤ
      ├─ controller/                 # 10 *Controller
      ├─ service/                    # 10 *Service
      ├─ dto/                        # *DtoIn, *SearchDto, *UpdateDto...
      └─ model/                      # *Model, *Mapper (khi cần map cursor → entity)
```

### A.4. Điểm khác biệt kỹ thuật Oracle → MySQL
| Hạng mục | Oracle (dự án cũ) | MySQL (đề tài mới) |
|----------|-------------------|--------------------|
| Đơn vị chứa SP | PACKAGE (`DEV_IT3.PKG_TEST_DUANNV.xxx`) | **Không có package** → dùng **tiền tố tên**: `sp_hocvien_create`, `sp_hocvien_search`... |
| Trả nhiều tập kết quả | `OUT SYS_REFCURSOR` | **MySQL SP trả trực tiếp result set** (một hoặc nhiều `SELECT`) — không cần OUT cursor |
| Tham số OUT | `OUT ... REF_CURSOR` | Dùng `OUT` cho biến vô hướng (vd `p_total OUT BIGINT`); result set trả tự nhiên |
| Kiểu ngày | `DATE` (map String) | `DATE`/`DATETIME` (map String `yyyy-MM-dd[ HH:mm:ss]`) |
| Kiểu nhị phân | `BLOB`/`CLOB` | `LONGBLOB`/`LONGTEXT` (Base64 hoá khi trả JSON) |
| Driver | `oracle.jdbc.OracleDriver` | `com.mysql.cj.jdbc.Driver` |
| Dialect JPA | `Oracle12cDialect` | `MySQL8Dialect` |
| Gọi SP | `{ call PKG.PROC(:p1,...) }` | `{ call proc(:p1,...) }` |
| Phân trang | `ROWNUM`/`OFFSET FETCH` | `LIMIT ?, ?` |
| Sequence/ID | `SEQUENCE` | `AUTO_INCREMENT` + `LAST_INSERT_ID()` |

### A.5. Hạ tầng dùng chung (mô tả kỹ thuật)

**A.5.1. `DbContext` (@Component) — lõi truy vấn**
- Bọc **JDBI** (hoặc `JdbcTemplate`) trên `HikariDataSource`.
- Nhóm hàm chuẩn (tương đương dự án gốc, đã điều chỉnh cho MySQL result set):
  - `executeSpToListMap(name, params)` → `List<Map<String,Object>>` (1 result set — cho list/search).
  - `executeSpToMap(name, params)` → `Map<String,Object>` (dòng đầu — cho getById).
  - `executeSpToEntity(name, params, Class<T>)` / `executeSpToEntities(...)` → map sang model.
  - `executeSpMultiResult(name, params)` → `Map<String, List<Map>>` khi SP trả **nhiều `SELECT`** (master-detail).
  - `executeNonQuery(name, params)` → số bản ghi ảnh hưởng (create/update/delete không trả set).
  - Đọc `OUT` vô hướng (vd `p_total`, `p_new_id`) qua `registerOutParameter`.
- **Bắt buộc**: `validateSqlInjection(params)` cho mọi tham số `VARCHAR/NVARCHAR/TEXT` hướng INPUT
  (dùng `SqlInjectionValidator`); vi phạm → ném `AppSqlException("Tham số đầu vào không đúng định dạng.")`.
- Tự chuyển đổi: `DATE/DATETIME → String`, `LONGBLOB → Base64`, `LONGTEXT → String`.
- Mọi `SQLException` → bọc thành `AppSqlException` (bóc mã lỗi nghiệp vụ theo dấu `:` do SP `SIGNAL` raise).

**A.5.2. `SqlParameter` (POJO)** — giữ nguyên: `name, value, direction(INPUT/OUTPUT), sqlType(java.sql.Types), outName, mapper, outItemType`.

**A.5.3. `ApiResult extends Response`** — JSON chuẩn:
```json
{
  "error": "200",
  "error_code": "BSS-00000000",
  "message": "Thành công",
  "message_detail": null,
  "data": { ... },
  "request_id": "uuid"
}
```
- Thành công → `error_code=BSS-00000000`, HTTP 200.
- `setException(AppSqlException)` → `message_detail` = message SP raise, `error_code=BSS-00009491`, HTTP 400.

**A.5.4. `ModelValidation`** — kho message tiếng Việt: `NOT_NULL, NOT_EMPTY, POSITIVE, MIN, MAX, YYYYMMDD_INVALID, LENGTH_MAX...`

**A.5.5. `PaginationInput`** — base cho các Search DTO: `pageNumber`, `pageSize`, `sortBy`, `sortDir`.

**A.5.6. Convention đặt tên SP (MySQL)**
`sp_<doituong>_<hanhdong>` — ví dụ: `sp_hocvien_search`, `sp_hocvien_create`, `sp_lophoc_get_detail`,
`sp_dangky_enroll`, `sp_hocphi_thongke`. Tham số INPUT tiền tố `p_`, OUTPUT tiền tố `p_out_`/`p_total`.

**A.5.7. `application.yml` (khác biệt cấu hình)**
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/tms_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC}
    username: ${DB_USER:tms_user}
    password: ${DB_PWD:******}          # mã hoá, giải mã bằng crypto_key như dự án gốc
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari: { maximum-pool-size: 10, minimum-idle: 2, connection-timeout: 30000 }
  jpa:
    database-platform: org.hibernate.dialect.MySQL8Dialect
server: { port: ${PORT:11080} }
```

### A.6. Phiên bản & thư viện bắt buộc (khớp dự án gốc, chỉ đổi driver DB)
| Thành phần | Dự án gốc | Đề tài (MySQL) |
|-----------|-----------|----------------|
| Spring Boot | 2.4.5 | 2.4.5 |
| Java | 1.8 | 1.8 |
| Spring Cloud | 2020.0.2 (Eureka) | giữ nguyên |
| Truy vấn | `jdbi3-core` 3.20 | giữ nguyên |
| Driver DB | `ojdbc8` | **`mysql-connector-j`** |
| Bảo mật | `spring-boot-starter-oauth2-client` + `spring-security-oauth2-autoconfigure` | giữ nguyên |
| API docs | `springfox` 3.0 (OpenAPI) | giữ nguyên |
| Excel | `poi-ooxml` 5.0 | giữ nguyên |
| Kiểm tra MIME | `tika-core` 1.26 | giữ nguyên |
| Sanitize HTML/XSS | `jsoup` 1.17 | giữ nguyên |
| Lưu file | `minio` 8.2 | giữ nguyên |
| Log tập trung | `fluent-logger` 0.3.4 | giữ nguyên |
| Tiện ích | `commons-lang3`, `commons-validator`, `commons-collections`, `gson`, `org.json` | giữ nguyên |

### A.7. Hạ tầng dùng chung BẮT BUỘC (mô phỏng đủ các package của dự án gốc)

**A.7.1. Bảo mật OAuth2 Resource Server + JWT** (mô phỏng package `authentication/`)
- `ResourceServerConfiguration` (Resource Server) + `OAuth2JwtAccessTokenConverter` (giải mã **JWT** bằng
  public key từ `oauth2.oauth.publicKeyEndpointUri`), `AuthExceptionEntryPoint` (trả `ApiResult` 401/403 khi
  token sai/hết hạn), `RestAuthenticationFailureHandler`.
- `SecurityConfig`: whitelist swagger/actuator/login, CORS, `.anyRequest().authenticated()`.

**A.7.2. Chống SQL Injection 2 TẦNG** (mô phỏng package `interceptor/` + `database/`)
- **Tầng HTTP – Interceptor**: `SqlInjectInterceptor` + `CachedBodyHttpServletRequest`/`CachedBodyServletInputStream`
  (đọc lại body nhiều lần) + `SQLInjectionSafeValidator` → quét toàn bộ body/param, phát hiện pattern nguy hiểm
  → ném `SqlInjectionException`. `InterceptorConfig` đăng ký interceptor.
- **Tầng DB**: `DbContext.validateSqlInjection(params)` như dự án gốc.

**A.7.3. Xử lý ngoại lệ toàn cục** (mô phỏng `context/AppResponseExceptionHandler`)
- `@ControllerAdvice` bắt: `MethodArgumentNotValidException` (lỗi `@Valid` → gom message từ `ModelValidation`),
  `SqlInjectionException`, `AppSqlException`, `Exception` chung → **luôn trả về format `ApiResult`** với
  `error_code`/`message_detail` tương ứng (không để lộ stacktrace).

**A.7.4. Request Context** (mô phỏng `context/AppRequestContext*`)
- `AppRequestContextFilter` + `AppRequestContextHolder` (ThreadLocal) trích **thông tin người dùng từ JWT**
  (userId, username, đơn vị) để Service/SP dùng cho audit (`nguoi_tao`, `nguoi_cap_nhat`) và `request_id`.

**A.7.5. Custom Validator** (mô phỏng `validator/StringDateValidator`)
- Annotation `@StringDate`/`@StringDateTime` + validator kiểm tra chuỗi ngày `yyyy-MM-dd[ HH:mm:ss]`
  (dùng cho các trường ngày truyền dạng String), message lấy từ `ModelValidation.YYYYMMDD_INVALID`.

**A.7.6. Import/Export Excel** (mô phỏng dùng `Apache POI` — đúng nghiệp vụ "import" của branch hiện tại)
- Service đọc file `.xlsx` (POI `XSSFWorkbook`) → validate từng dòng → gọi SP ghi hàng loạt (JSON/batch);
  export danh sách ra Excel để tải về. **Tika** kiểm tra MIME thật của file upload (chặn file giả đuôi).

**A.7.7. Sanitize/XSS** (mô phỏng `jsoup`)
- Làm sạch các trường text tự do (ghi chú, mô tả) bằng `Jsoup.clean(...)` trước khi lưu.

**A.7.8. Lưu file & tiện ích**
- `MinioStorage` (upload/presigned URL) như dự án gốc — dùng cho ảnh học viên & file chứng chỉ.
- `BSSCrypto` (mã hoá/giải mã) để **mã hoá username/password datasource** trong `application.yml`
  (giải mã bằng `crypto_key`) — giống hệt dự án gốc.

**A.7.9. Logging tập trung (AOP + Fluentd)** (mô phỏng `log/AppLogger`, `LoggingManaged`)
- Annotation `@LoggingManaged` + Aspect ghi log request/response/thời gian xử lý đẩy về **Fluentd**.

**A.7.10. API Documentation**
- **Swagger/OpenAPI (springfox 3.0)**: mọi endpoint gắn `@Operation(summary=...)`; expose `/swagger-ui`, `/v3/api-docs`.

**A.7.11. Đa nguồn dữ liệu**
- `ConnectionManager` với enum `Connections{DEFAULT, HRM, FINANCE}` + `DbContext.setConnection(...)` cho phép
  một số nghiệp vụ (vd báo cáo doanh thu) đọc từ DB khác — mô phỏng khả năng multi-datasource của dự án gốc.

> **Ghi chú gắn công nghệ vào 10 đối tượng (để không đối tượng nào bỏ sót nhóm kỹ thuật):**
> POI/Tika → **HocVien (import danh sách) + ChungChi**; jsoup → **KhoaHoc/LopHoc (mô tả)**; custom `@StringDate`
> → **HocVien/DiemDanh**; MinIO → **HocVien (avatar) + ChungChi (PDF)**; multi-datasource → **HocPhi (báo cáo)**;
> `@LoggingManaged` → **DangKyHoc/HocPhi (nghiệp vụ tài chính cần audit)**; Request Context (audit user) → **mọi create/update**.

---

## PHẦN B. ĐẶC TẢ 10 ĐỐI TƯỢNG (mỗi đối tượng một nhóm yêu cầu kỹ thuật khác nhau)

> Mỗi đối tượng liệt kê: **bảng MySQL**, **DTO/Model**, **Stored Procedure**, **Controller endpoint**,
> **hàm DbContext dùng**, và **yêu cầu kỹ thuật đặc thù** cần chứng minh.

---

### ĐỐI TƯỢNG 1 — `DanhMuc` (Danh mục dùng chung) — *CRUD cơ bản + master reference*
**Mục tiêu kỹ thuật:** CRUD chuẩn, đối tượng tra cứu (dropdown) cho các đối tượng khác.

- **Bảng:** `danh_muc(id PK AI, loai_dm VARCHAR(50), ma VARCHAR(50), ten NVARCHAR(200), thu_tu INT, trang_thai TINYINT)`
  (loai_dm: `TRINH_DO`, `CA_HOC`, `PHONG_HOC`, `HINH_THUC_TT`…).
- **DTO:** `DanhMucDtoIn { @NotNull loaiDm; @NotEmpty ma; @NotEmpty ten; Integer thuTu; }`
- **SP:** `sp_danhmuc_list_by_loai(p_loai_dm)`, `sp_danhmuc_get(p_id)`, `sp_danhmuc_create(...)`,
  `sp_danhmuc_update(p_id,...)`, `sp_danhmuc_delete(p_id)`.
- **Controller** `@RequestMapping("/danh-muc")`: `GET /loai/{loaiDm}`, `GET /{id}`, `POST /create`, `POST /update/{id}`, `POST /delete/{id}`.
- **DbContext:** `executeSpToListMap` (list), `executeSpToMap` (get), `executeNonQuery` (create/update/delete).
- **Yêu cầu đặc thù:** kiểm tra trùng `(loai_dm, ma)` trong SP → `SIGNAL SQLSTATE '45000'` với message tiếng Việt;
  không cho xoá nếu đang được tham chiếu.

---

### ĐỐI TƯỢNG 2 — `HocVien` (Học viên) — *Tìm kiếm nâng cao + phân trang + upload ảnh*
**Mục tiêu kỹ thuật:** search nhiều tiêu chí, phân trang, cascading dropdown địa giới, upload avatar.

- **Bảng:** `hoc_vien(id, ma_hv, ho_ten, gioi_tinh, ngay_sinh DATE, email, sdt, dia_chi, xaphuong_id, anh_dai_dien LONGBLOB, ngay_tao DATETIME)`.
- **DTO:**
  - `HocVienDtoIn` (create/update): `@NotEmpty hoTen; @Pattern(regexp="\\d{10}") sdt; @Email email; @NotNull ngaySinh;`
  - `HocVienSearchDto extends PaginationInput`: `hoTen, sdt, gioiTinh, ngaySinhMin, ngaySinhMax, tinhId, quanHuyenId, xaPhuongId`.
- **SP:** `sp_hocvien_search(p_ho_ten, p_sdt, ..., p_tinh, p_quanhuyen, p_xaphuong, p_page, p_size, OUT p_total)`
  → trả 1 result set + OUT `p_total`; `sp_hocvien_get(p_id)`, `sp_hocvien_create`, `sp_hocvien_update`, `sp_hocvien_delete`,
  `sp_diachi_tinh()`, `sp_diachi_quanhuyen(p_tinh_id)`, `sp_diachi_xaphuong(p_quanhuyen_id)`.
- **Controller** `@RequestMapping("/hoc-vien")`: `POST /search`, `GET /{id}`, `POST /create`, `POST /update/{id}`,
  `POST /delete/{id}`, `POST /{id}/avatar` (upload `MultipartFile`), `GET /province`, `POST /district/{tinhId}`, `POST /ward/{huyenId}`.
- **DbContext:** `executeSpToListMap` + đọc OUT `p_total` → gói `{ items, totalElement, pageNumber, pageSize }`.
- **Yêu cầu đặc thù:** phân trang `LIMIT ?,?`; ảnh lưu `LONGBLOB` trả về Base64; dropdown 3 cấp Tỉnh/Huyện/Xã.

---

### ĐỐI TƯỢNG 3 — `GiaoVien` (Giáo viên) — *Nghiệp vụ trạng thái + ràng buộc nghiệp vụ*
**Mục tiêu kỹ thuật:** quản lý trạng thái công tác, ràng buộc không cho nghỉ khi còn lớp đang dạy.

- **Bảng:** `giao_vien(id, ma_gv, ho_ten, chuyen_mon, trinh_do, so_nam_kn INT, trang_thai TINYINT, ngay_vao_lam DATE)`.
- **DTO:** `GiaoVienDtoIn`, `GiaoVienUpdateTrangThaiDtoIn { @NotNull id; @NotNull trangThai; lyDo; }`.
- **SP:** `sp_giaovien_list`, `sp_giaovien_get`, `sp_giaovien_create`, `sp_giaovien_update`,
  `sp_giaovien_doi_trangthai(p_id, p_trang_thai, p_ly_do)`.
- **Controller** `@RequestMapping("/giao-vien")`: CRUD + `POST /doi-trang-thai`.
- **Yêu cầu đặc thù:** trong `sp_giaovien_doi_trangthai`, nếu chuyển sang "Nghỉ" mà giáo viên còn `lop_hoc`
  trạng thái "Đang học" → `SIGNAL` báo lỗi. Thể hiện logic điều kiện trong SP.

---

### ĐỐI TƯỢNG 4 — `KhoaHoc` (Khóa học) — *Map cursor → Entity (dùng RowMapper/Model)*
**Mục tiêu kỹ thuật:** dùng `executeSpToEntities` với `Class<T>`/`RowMapper` (khác các đối tượng dùng Map).

- **Bảng:** `khoa_hoc(id, ma_kh, ten_kh, trinh_do_id, so_buoi INT, hoc_phi DECIMAL(12,0), mo_ta LONGTEXT, trang_thai)`.
- **Model:** `KhoaHocModel` (POJO khớp cột) + `KhoaHocMapper implements RowMapper<KhoaHocModel>`.
- **DTO:** `KhoaHocDtoIn { @NotEmpty tenKh; @NotNull trinhDoId; @Positive soBuoi; @PositiveOrZero hocPhi; }`.
- **SP:** `sp_khoahoc_list`, `sp_khoahoc_get`, `sp_khoahoc_create`, `sp_khoahoc_update`, `sp_khoahoc_delete`.
- **DbContext:** `executeSpToEntities("sp_khoahoc_list", params, KhoaHocModel.class)` → `List<KhoaHocModel>`
  (chứng minh nhánh map entity thay vì `List<Map>`).
- **Yêu cầu đặc thù:** `hoc_phi` kiểu `DECIMAL` (map `BigDecimal`), `mo_ta` kiểu `LONGTEXT`.

---

### ĐỐI TƯỢNG 5 — `LopHoc` (Lớp học) — *Master–Detail (nhiều result set)*
**Mục tiêu kỹ thuật:** SP trả **nhiều `SELECT`** (thông tin lớp + danh sách buổi/lịch), map `executeSpMultiResult`.

- **Bảng:** `lop_hoc(id, ma_lop, khoa_hoc_id FK, giao_vien_id FK, phong_hoc_id, ngay_khai_giang DATE, si_so_max INT, trang_thai)`
  và `lop_hoc_lich(id, lop_hoc_id FK, thu, ca_hoc_id, phong_id)`.
- **DTO:** `LopHocDtoIn` + danh sách `LichHocDtoIn[]` (chi tiết lịch — nested).
- **SP:** `sp_lophoc_get_detail(p_id)` → **SELECT 1** (thông tin lớp) + **SELECT 2** (danh sách lịch);
  `sp_lophoc_create` (nhận JSON lịch qua tham số `p_lich_json LONGTEXT`, parse bằng `JSON_TABLE`),
  `sp_lophoc_list`, `sp_lophoc_update`.
- **DbContext:** `executeSpMultiResult` → `Map{ "lop": {...}, "lichHoc": [...] }`.
- **Yêu cầu đặc thù:** minh hoạ **JSON_TABLE** của MySQL để lưu chi tiết trong 1 lần gọi; đóng gói master-detail.

---

### ĐỐI TƯỢNG 6 — `DangKyHoc` (Đăng ký học) — *Transaction nhiều bảng*
**Mục tiêu kỹ thuật:** giao dịch (transaction) trong SP: ghi đăng ký + sinh học phí + tăng sĩ số, rollback khi lỗi.

- **Bảng:** `dang_ky(id, hoc_vien_id FK, lop_hoc_id FK, ngay_dk DATETIME, trang_thai)`.
- **DTO:** `DangKyDtoIn { @NotNull hocVienId; @NotNull lopHocId; }`.
- **SP:** `sp_dangky_enroll(p_hoc_vien_id, p_lop_hoc_id, OUT p_dang_ky_id, OUT p_hoc_phi_id)`:
  `START TRANSACTION` → kiểm tra sĩ số/trùng đăng ký → INSERT `dang_ky` → INSERT `hoc_phi` (công nợ) →
  `UPDATE lop_hoc SET si_so=si_so+1` → `COMMIT`; lỗi → `ROLLBACK` + `SIGNAL`.
  Thêm `sp_dangky_huy(p_id)` (giảm sĩ số, huỷ công nợ chưa thu).
- **Controller** `@RequestMapping("/dang-ky")`: `POST /enroll`, `POST /huy/{id}`, `POST /search`.
- **DbContext:** `executeNonQuery` + đọc OUT `p_dang_ky_id`, `p_hoc_phi_id`.
- **Yêu cầu đặc thù:** đảm bảo **ACID**; chặn double-enroll bằng khoá UNIQUE `(hoc_vien_id, lop_hoc_id)`.

---

### ĐỐI TƯỢNG 7 — `HocPhi` (Học phí / Thanh toán) — *Tính toán tài chính + báo cáo tổng hợp*
**Mục tiêu kỹ thuật:** cập nhật thanh toán từng phần, tổng hợp doanh thu theo thời gian (report).

- **Bảng:** `hoc_phi(id, dang_ky_id FK, so_tien_phai_thu DECIMAL, so_tien_da_thu DECIMAL, trang_thai)` và
  `phieu_thu(id, hoc_phi_id FK, so_tien DECIMAL, hinh_thuc_tt_id, ngay_thu DATETIME, nguoi_thu)`.
- **DTO:** `ThanhToanDtoIn { @NotNull hocPhiId; @Positive soTien; @NotNull hinhThucTtId; }`,
  `DoanhThuSearchDto { tuNgay, denNgay, khoaHocId }`.
- **SP:** `sp_hocphi_thanh_toan(p_hoc_phi_id, p_so_tien, ...)` (cộng dồn `so_tien_da_thu`, cập nhật trạng thái
  Chưa thu/Thu một phần/Đã thu đủ; chặn thu vượt), `sp_hocphi_congno_hocvien(p_hoc_vien_id)`,
  `sp_doanhthu_thongke(p_tu_ngay, p_den_ngay, p_khoa_hoc_id)` (GROUP BY tháng).
- **DbContext:** `executeNonQuery` (thanh toán), `executeSpToListMap` (báo cáo).
- **Yêu cầu đặc thù:** dùng `DECIMAL` cho tiền, validate không âm/không vượt; SP báo cáo có `SUM/GROUP BY`.

---

### ĐỐI TƯỢNG 8 — `DiemDanh` (Điểm danh) — *Ghi hàng loạt (batch) + upsert*
**Mục tiêu kỹ thuật:** nhận mảng điểm danh cả lớp trong 1 request, ghi/ghi đè theo (buổi, học viên).

- **Bảng:** `diem_danh(id, lop_hoc_id, buoi_so INT, hoc_vien_id, ngay DATE, trang_thai ENUM('CO_MAT','VANG','TRE'), ghi_chu)`
  với UNIQUE `(lop_hoc_id, buoi_so, hoc_vien_id)`.
- **DTO:** `DiemDanhBatchDtoIn { @NotNull lopHocId; @NotNull buoiSo; @NotEmpty List<DiemDanhItem> danhSach; }`.
- **SP:** `sp_diemdanh_batch(p_lop_hoc_id, p_buoi_so, p_ngay, p_json LONGTEXT)`:
  dùng `JSON_TABLE` + `INSERT ... ON DUPLICATE KEY UPDATE` (upsert); `sp_diemdanh_theo_buoi(p_lop, p_buoi)`,
  `sp_diemdanh_thongke_hocvien(p_hoc_vien_id, p_lop_id)` (đếm số buổi vắng).
- **Controller** `@RequestMapping("/diem-danh")`: `POST /batch`, `POST /buoi`, `GET /thong-ke`.
- **Yêu cầu đặc thù:** **upsert** hàng loạt, truyền mảng qua JSON, tính % chuyên cần.

---

### ĐỐI TƯỢNG 9 — `DiemThi` (Điểm thi / Kết quả) — *Tính toán xếp loại + validate ràng buộc miền giá trị*
**Mục tiêu kỹ thuật:** tính điểm tổng kết, xếp loại tự động, validate 0..10.

- **Bảng:** `diem_thi(id, dang_ky_id FK, diem_gk DECIMAL(4,2), diem_ck DECIMAL(4,2), diem_tk DECIMAL(4,2), xep_loai VARCHAR(20))`.
- **DTO:** `DiemThiDtoIn { @NotNull dangKyId; @DecimalMin("0") @DecimalMax("10") diemGk; @DecimalMin("0") @DecimalMax("10") diemCk; }`.
- **SP:** `sp_diemthi_nhap(p_dang_ky_id, p_diem_gk, p_diem_ck)`:
  tính `diem_tk = gk*0.4 + ck*0.6`, suy `xep_loai` (Giỏi/Khá/TB/Yếu) bằng `CASE`; `sp_diemthi_bang_diem_lop(p_lop_id)`.
- **Controller** `@RequestMapping("/diem-thi")`: `POST /nhap`, `GET /lop/{lopId}`.
- **Yêu cầu đặc thù:** validate biên ở cả DTO (`@DecimalMin/@DecimalMax`) và SP; logic `CASE` xếp loại.

---

### ĐỐI TƯỢNG 10 — `ChungChi` (Chứng chỉ) — *Sinh file + lưu nhị phân + điều kiện cấp*
**Mục tiêu kỹ thuật:** chỉ cấp khi đủ điều kiện (điểm đạt + chuyên cần), lưu file PDF, xuất báo cáo.

- **Bảng:** `chung_chi(id, ma_cc UNIQUE, dang_ky_id FK, ngay_cap DATE, xep_loai, file_pdf LONGBLOB, nguoi_ky)`.
- **DTO:** `CapChungChiDtoIn { @NotNull dangKyId; nguoiKy; }`.
- **SP:** `sp_chungchi_kiem_tra_dieu_kien(p_dang_ky_id)` (trả pass/fail + lý do),
  `sp_chungchi_cap(p_dang_ky_id, p_file_base64, p_nguoi_ky, OUT p_ma_cc)` (sinh mã CC, chặn cấp trùng),
  `sp_chungchi_get(p_id)`, `sp_chungchi_search(...)`.
- **Controller** `@RequestMapping("/chung-chi")`: `POST /kiem-tra/{dangKyId}`, `POST /cap`,
  `GET /{id}/download` (trả `application/pdf` từ `LONGBLOB`), `POST /search`.
- **DbContext:** đọc `LONGBLOB` → Base64 → trả file; `executeNonQuery` + OUT `p_ma_cc`.
- **Yêu cầu đặc thù:** kiểm tra điều kiện tổng hợp (join `diem_thi` + thống kê `diem_danh`) trong SP trước khi cấp;
  quản lý file nhị phân.

---

## PHẦN C. BẢNG TỔNG HỢP YÊU CẦU KỸ THUẬT THEO ĐỐI TƯỢNG

| # | Đối tượng | Kỹ thuật trọng tâm | Hàm DbContext chính | MySQL đặc thù |
|---|-----------|--------------------|--------------------|---------------|
| 1 | DanhMuc | CRUD + chống trùng + chặn xoá | `executeSpToListMap/Map`, `executeNonQuery` | `SIGNAL`, UNIQUE |
| 2 | HocVien | Search + phân trang + upload ảnh + cascading | `executeSpToListMap` + OUT total | `LIMIT ?,?`, `LONGBLOB` |
| 3 | GiaoVien | Trạng thái + ràng buộc nghiệp vụ | `executeNonQuery` | logic điều kiện SP |
| 4 | KhoaHoc | Map cursor → Entity (RowMapper) | `executeSpToEntities` | `DECIMAL`, `LONGTEXT` |
| 5 | LopHoc | Master–Detail nhiều result set | `executeSpMultiResult` | `JSON_TABLE` |
| 6 | DangKyHoc | Transaction đa bảng, rollback | `executeNonQuery` + OUT | `START TRANSACTION/COMMIT` |
| 7 | HocPhi | Tính tiền + báo cáo tổng hợp | `executeSpToListMap` | `SUM/GROUP BY`, `DECIMAL` |
| 8 | DiemDanh | Ghi batch + upsert | `executeNonQuery` | `INSERT...ON DUPLICATE KEY`, `JSON_TABLE` |
| 9 | DiemThi | Tính toán + xếp loại + validate miền | `executeNonQuery`, `executeSpToListMap` | `CASE`, `DECIMAL(4,2)` |
| 10 | ChungChi | Điều kiện cấp + file nhị phân + download | `executeNonQuery` + OUT, đọc BLOB | `LONGBLOB`, JOIN điều kiện |

---

## PHẦN D. LUỒNG XỬ LÝ MỘT REQUEST (giống hệt dự án gốc)

```
Client (JSON) 
  → SecurityConfig/AuthenticationFilter (OAuth2)
  → @RestController  (@Valid @RequestBody DTO; try/catch AppSqlException; ApiResult)
  → @Service         (build ArrayList<SqlParameter> INPUT/OUTPUT + java.sql.Types)
  → DbContext        (chống SQLi → { call sp_xxx(:p...) } qua JDBI/Hikari → MySQL)
  → MySQL Stored Procedure (TOÀN BỘ NGHIỆP VỤ: validate, transaction, tính toán, SIGNAL)
  → result set / OUT params → List<Map>/Entity
  → ApiResult (JSON chuẩn: error, error_code, message, message_detail, data, request_id)
  → HTTP 200 / 400 / 403
```

## PHẦN E. TIÊU CHÍ NGHIỆM THU (gợi ý chấm điểm)
1. Đủ 10 đối tượng, mỗi đối tượng đủ 4 lớp Java + SP MySQL tương ứng.
2. Mọi API trả đúng format `ApiResult`; lỗi nghiệp vụ do SP `SIGNAL` được hiển thị ở `message_detail`.
3. Chứng minh đủ các kỹ thuật đặc thù ở bảng Phần C (không đối tượng nào trùng nhóm kỹ thuật).
4. Toàn bộ nghiệp vụ nằm ở Stored Procedure; tầng Java không chứa business logic.
5. Có validate DTO (`@NotNull/@Pattern/@Email/@DecimalMin...`), chống SQL Injection, phân trang, transaction.
