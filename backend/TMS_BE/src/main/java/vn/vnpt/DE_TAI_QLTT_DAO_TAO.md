# ĐỀ TÀI: HỆ THỐNG QUẢN LÝ TRUNG TÂM ĐÀO TẠO (TMS – Training Management System)

> **Đặc tả kỹ thuật Backend**, mô phỏng **nguyên vẹn** kiến trúc & công nghệ của dự án OneBSS/ECMS hiện tại
> (Spring Boot: Controller → Service → DbContext → Stored Procedure, response chuẩn `ApiResult`),
> **chỉ thay CSDL Oracle → MySQL 8.x**. Quy mô: **10 đối tượng nghiệp vụ**, mỗi đối tượng gắn một
> nhóm yêu cầu kỹ thuật khác nhau (không trùng lặp).

---

## MỤC LỤC
- **Phần A.** Bối cảnh, kiến trúc, công nghệ & hạ tầng dùng chung
- **Phần B.** Đặc tả 10 đối tượng nghiệp vụ
- **Phần C.** Bảng tổng hợp yêu cầu kỹ thuật theo đối tượng
- **Phần D.** Luồng xử lý một request
- **Phần E.** Tiêu chí nghiệm thu (checklist chấm điểm)

---

# PHẦN A. BỐI CẢNH, KIẾN TRÚC & CÔNG NGHỆ

## A.1. Mô tả nghiệp vụ
Xây dựng backend cho một **trung tâm đào tạo tin học/ngoại ngữ**, quản lý: danh mục dùng chung, học viên,
giáo viên, khóa học, lớp học, đăng ký học, học phí/thanh toán, điểm danh, điểm thi và cấp chứng chỉ.

## A.2. Nguyên tắc kiến trúc (BẮT BUỘC – giống dự án mẫu)
1. **Spring Boot** microservice, phân lớp: `Controller → Service → DbContext → MySQL`.
2. **Toàn bộ nghiệp vụ nằm trong Stored Procedure của MySQL.** Tầng Java "mỏng": Service chỉ build tham số và
   gọi SP; **không viết business logic ở Java, không dùng JPA Entity/Repository để CRUD.**
3. Mọi API trả về **một định dạng JSON thống nhất** qua lớp `ApiResult` (kế thừa `Response`).
4. Controller theo đúng khuôn mẫu:
   ```java
   @Operation(summary = "...")
   @RequestMapping(value = "/create", method = RequestMethod.POST)
   public ResponseEntity<ApiResult> create(@Valid @RequestBody XxxDtoIn dto) {
       ApiResult rs = new ApiResult();
       try { rs.setData(service.create(dto)); }
       catch (AppSqlException e) { rs.setException(e); }
       return rs.getResponseEntity();
   }
   ```
5. Service build `ArrayList<SqlParameter>` (INPUT/OUTPUT + `java.sql.Types`) rồi gọi `DbContext.executeSp...`.
6. Validate đầu vào bằng annotation trên DTO (`@Valid @RequestBody`); message lỗi tiếng Việt gom ở `ModelValidation`.
7. Bảo mật **OAuth2 Resource Server + JWT**; chống SQL Injection **2 tầng** (Interceptor HTTP + `DbContext`).
8. Đăng ký **Eureka**, tài liệu **Swagger/OpenAPI**, log tập trung **Fluentd**, lưu file **MinIO**, cache **Redis** (prod).

## A.3. Cấu trúc package (giữ nguyên convention `vn.vnpt`)
```
vn.vnpt
 ├─ TmsApplication.java              # @SpringBootApplication, @EnableEurekaClient, @ComponentScan
 ├─ TmsContextInitializer.java       # nạp cấu hình sớm, ép TimeZone UTC
 ├─ security/                        # SecurityConfig (OAuth2), AuthenticationFilter
 ├─ authentication/                  # ResourceServerConfiguration, OAuth2JwtAccessTokenConverter,
 │                                   #   AuthExceptionEntryPoint, RestAuthenticationFailureHandler
 ├─ interceptor/                     # SqlInjectInterceptor, CachedBodyHttpServletRequest,
 │                                   #   SQLInjectionSafeValidator, SqlInjectionException, InterceptorConfig
 ├─ context/                         # AppRequestContext(Filter/Holder), AppResponseExceptionHandler(@ControllerAdvice)
 ├─ database/                        # DbContext, SqlParameter, ConnectionManager, AppSqlException,
 │                                   #   SqlInjectionValidator, DataSourceConfig, DbHelper
 ├─ message/                         # ApiResult, Response, Message, ModelValidation, PaginationInput, ErrorCode
 ├─ validator/                       # StringDateValidator + @StringDateTimeConstraint (custom validator)
 ├─ log/                             # AppLogger, LoggingManaged (AOP logging → Fluentd)
 ├─ storage/                         # MinioStorage, StorageMessage
 ├─ Utils/                           # BSSCrypto (mã hoá credential), ConstantString
 ├─ common/, redis/config/
 └─ vnptit/tms/                      # CODE NGHIỆP VỤ
      ├─ controller/                 # 10 *Controller
      ├─ service/                    # 10 *Service
      ├─ dto/                        # *DtoIn, *SearchDto, *UpdateDto, *BatchDtoIn
      └─ model/                      # *Model, *Mapper (khi map result set → entity)
```

## A.4. Phiên bản & thư viện bắt buộc (khớp `pom.xml` dự án gốc, chỉ đổi driver DB)
| Thành phần | Dự án gốc | Đề tài (MySQL) |
|-----------|-----------|----------------|
| Spring Boot | 2.4.5 | **2.4.5** |
| Java | 1.8 | **1.8** |
| Spring Cloud (Eureka) | 2020.0.2 | 2020.0.2 |
| Truy vấn CSDL | `jdbi3-core` 3.20 | giữ nguyên |
| **Driver DB** | `ojdbc8` | **`mysql-connector-j`** |
| Pool kết nối | HikariCP | HikariCP |
| Bảo mật | `spring-boot-starter-oauth2-client` + `spring-security-oauth2-autoconfigure` | giữ nguyên |
| API docs | `springfox` 3.0 (OpenAPI/Swagger) | giữ nguyên |
| Excel import/export | `poi-ooxml` 5.0 | giữ nguyên |
| Kiểm tra MIME file | `tika-core` 1.26 | giữ nguyên |
| Sanitize HTML/XSS | `jsoup` 1.17 | giữ nguyên |
| Lưu file object | `minio` 8.2 | giữ nguyên |
| Log tập trung | `fluent-logger` 0.3.4 | giữ nguyên |
| Actuator / Health | spring-boot-starter-actuator | giữ nguyên |
| Cache (prod) | Redis (lettuce) | giữ nguyên |
| Tiện ích | `commons-lang3`, `commons-validator`, `commons-collections`, `gson`, `org.json` | giữ nguyên |

## A.5. Khác biệt kỹ thuật Oracle → MySQL
| Hạng mục | Oracle (dự án cũ) | MySQL (đề tài mới) |
|----------|-------------------|--------------------|
| Đơn vị chứa SP | PACKAGE (`DEV_IT3.PKG_TEST_DUANNV.xxx`) | **Không có package** → dùng **tiền tố tên** `sp_<doituong>_<hanhdong>` |
| Trả tập kết quả | `OUT SYS_REFCURSOR` | SP **trả trực tiếp result set** (một/nhiều `SELECT`), không cần OUT cursor |
| Tham số OUT | `OUT ... REF_CURSOR` | `OUT` cho biến vô hướng (vd `p_total OUT BIGINT`) |
| Gọi SP | `{ call PKG.PROC(:p1,...) }` | `{ call proc(:p1,...) }` |
| Phân trang | `ROWNUM` / `OFFSET FETCH` | `LIMIT ?, ?` |
| ID tự tăng | `SEQUENCE` | `AUTO_INCREMENT` + `LAST_INSERT_ID()` |
| Ngày | `DATE` | `DATE`/`DATETIME` (map String `yyyy-MM-dd[ HH:mm:ss]`) |
| Nhị phân/text lớn | `BLOB`/`CLOB` | `LONGBLOB`/`LONGTEXT` (Base64 hoá khi trả JSON) |
| Báo lỗi nghiệp vụ | `RAISE_APPLICATION_ERROR` | `SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '...'` |
| Upsert | `MERGE` | `INSERT ... ON DUPLICATE KEY UPDATE` |
| Parse mảng JSON | (thủ công) | `JSON_TABLE(...)` |
| Driver / Dialect | `oracle.jdbc.OracleDriver` / `Oracle12cDialect` | `com.mysql.cj.jdbc.Driver` / `MySQL8Dialect` |

## A.6. Hạ tầng dùng chung (mô tả kỹ thuật chi tiết)

**A.6.1. `DbContext` (@Component) — lõi truy vấn**
- Bọc **JDBI** trên `HikariDataSource`. Nhóm hàm chuẩn (điều chỉnh cho MySQL result set):
  - `executeSpToListMap(name, params)` → `List<Map<String,Object>>` (1 result set — list/search).
  - `executeSpToMap(name, params)` → `Map<String,Object>` (dòng đầu — getById).
  - `executeSpToEntity/Entities(name, params, Class<T>|RowMapper<T>)` → map sang model.
  - `executeSpMultiResult(name, params)` → `Map<String, List<Map>>` khi SP trả **nhiều `SELECT`** (master-detail).
  - `executeNonQuery(name, params)` → số bản ghi ảnh hưởng (+ đọc `OUT` vô hướng như `p_total`, `p_new_id`).
- **Bắt buộc** `validateSqlInjection(params)` cho mọi tham số chuỗi hướng INPUT → vi phạm ném
  `AppSqlException("Tham số đầu vào không đúng định dạng.")`.
- Tự chuyển đổi khi đọc: `DATE/DATETIME → String`, `LONGBLOB → Base64`, `LONGTEXT → String`.
- Mọi `SQLException` → bọc `AppSqlException`, bóc mã lỗi nghiệp vụ theo dấu `:` từ message `SIGNAL`.

**A.6.2. `SqlParameter` (POJO)** — giữ nguyên: `name, value, direction(INPUT/OUTPUT), sqlType(java.sql.Types),
outName, mapper, outItemType` với đầy đủ constructor tiện dụng.

**A.6.3. `ApiResult extends Response`** — JSON chuẩn toàn hệ thống:
```json
{
  "error": "200",
  "error_code": "BSS-00000000",
  "message": "Thành công",
  "message_detail": null,
  "data": { },
  "request_id": "uuid"
}
```
- Thành công → `error_code = BSS-00000000`, HTTP 200.
- `setException(AppSqlException)` → `message_detail` = message SP raise, `error_code = BSS-00009491`, HTTP 400.

**A.6.4. `ModelValidation`** — kho message tiếng Việt: `NOT_NULL, NOT_EMPTY, POSITIVE, MIN, MAX,
YYYYMMDD_INVALID, YYYYMMDDHHMMSS_INVALID, LENGTH_MIN, LENGTH_MAX...`

**A.6.5. `PaginationInput`** — base cho Search DTO: `pageNumber, pageSize, sortBy, sortDir`.

**A.6.6. Bảo mật OAuth2 Resource Server + JWT** (package `authentication/`, `security/`)
- `ResourceServerConfiguration` + `OAuth2JwtAccessTokenConverter`: giải mã **JWT** bằng public key lấy từ
  `oauth2.oauth.publicKeyEndpointUri`.
- `SecurityConfig`: whitelist swagger/actuator/login, bật CORS, tắt CSRF, `.anyRequest().authenticated()`.
- `AuthExceptionEntryPoint` / `RestAuthenticationFailureHandler`: token sai/hết hạn → trả `ApiResult` 401/403.

**A.6.7. Chống SQL Injection 2 TẦNG** (package `interceptor/` + `database/`)
- **Tầng HTTP**: `SqlInjectInterceptor` + `CachedBodyHttpServletRequest`/`CachedBodyServletInputStream`
  (cache body để đọc lại) + `SQLInjectionSafeValidator` → quét body/param, phát hiện pattern nguy hiểm →
  ném `SqlInjectionException`. `InterceptorConfig` đăng ký interceptor.
- **Tầng DB**: `DbContext.validateSqlInjection(params)`.

**A.6.8. Xử lý ngoại lệ toàn cục** (`context/AppResponseExceptionHandler` — `@ControllerAdvice`)
- Bắt: `MethodArgumentNotValidException` (lỗi `@Valid` → gom message từ `ModelValidation`),
  `SqlInjectionException`, `AppSqlException`, `Exception` chung → **luôn trả về format `ApiResult`**
  (không lộ stacktrace).

**A.6.9. Request Context** (`context/AppRequestContext*`)
- `AppRequestContextFilter` + `AppRequestContextHolder` (ThreadLocal) trích **thông tin người dùng từ JWT**
  (userId, username, đơn vị) phục vụ audit (`nguoi_tao`, `nguoi_cap_nhat`) và sinh `request_id`.

**A.6.10. Custom Validator** (`validator/`)
- Annotation `@StringDate`/`@StringDateTime` + `StringDateValidator` kiểm tra chuỗi ngày
  `yyyy-MM-dd[ HH:mm:ss]`, message `ModelValidation.YYYYMMDD_INVALID`.

**A.6.11. Import/Export Excel + kiểm tra MIME** (`Apache POI` + `Tika`)
- Đọc `.xlsx` bằng POI `XSSFWorkbook` → validate từng dòng → gọi SP ghi hàng loạt (JSON/batch);
  export danh sách ra Excel để tải về. **Tika** xác định MIME thật của file upload (chặn file giả đuôi).

**A.6.12. Sanitize/XSS** (`jsoup`) — làm sạch trường text tự do (mô tả, ghi chú) bằng `Jsoup.clean(...)` trước khi lưu.

**A.6.13. Lưu file & mã hoá**
- `MinioStorage`: upload/presigned URL (ảnh học viên, file chứng chỉ).
- `BSSCrypto`: **mã hoá username/password datasource** trong `application.yml`, giải mã bằng `crypto_key`.

**A.6.14. Logging tập trung (AOP + Fluentd)** (`log/`)
- Annotation `@LoggingManaged` + Aspect ghi log request/response/thời gian xử lý → đẩy về **Fluentd**.

**A.6.15. API Documentation** — Swagger/OpenAPI (springfox 3.0): mọi endpoint gắn `@Operation(summary=...)`;
expose `/swagger-ui`, `/v3/api-docs`.

**A.6.16. Đa nguồn dữ liệu** — `ConnectionManager` enum `Connections{DEFAULT, HRM, FINANCE}` +
`DbContext.setConnection(...)` cho phép một số nghiệp vụ (báo cáo) đọc từ DB khác.

**A.6.17. Convention SP (MySQL)** — `sp_<doituong>_<hanhdong>` (vd `sp_hocvien_search`, `sp_dangky_enroll`).
Tham số INPUT tiền tố `p_`, OUTPUT tiền tố `p_out_`/`p_total`.

**A.6.18. `application.yml` (khác biệt cấu hình)**
```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/tms_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC}
    username: ${DB_USER:tms_user}          # mã hoá bằng BSSCrypto
    password: ${DB_PWD:******}             # giải mã bằng crypto_key
    crypto_key: ${crypto_key:TMS_DEV}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari: { maximum-pool-size: 10, minimum-idle: 2, connection-timeout: 30000 }
  jpa:
    database-platform: org.hibernate.dialect.MySQL8Dialect
server: { port: ${PORT:11080} }
oauth2:
  oauth:
    publicKeyEndpointUri: ${AUTH_URL:https://.../oauth/token_key}
    url-permit-all: /actuator/**,/v3/api-docs,/swagger-ui/**,/login
object-storage:
  url: ${obj_url:https://minio...}; access-key: ...; secret-key: ...; bucket: tms
logging:
  fluentd: { host: ${fluentd_host:...}, port: 24224, tag: TMS.APP }
```

---

# PHẦN B. ĐẶC TẢ 10 ĐỐI TƯỢNG

> Mỗi đối tượng nêu: **bảng MySQL**, **DTO/Model**, **Stored Procedure**, **endpoint Controller**,
> **hàm DbContext dùng**, và **yêu cầu kỹ thuật đặc thù** cần chứng minh. Không đối tượng nào trùng nhóm kỹ thuật.

---

## ĐỐI TƯỢNG 1 — `DanhMuc` (Danh mục dùng chung) — *CRUD cơ bản + master reference*
**Kỹ thuật trọng tâm:** CRUD chuẩn; đối tượng tra cứu (dropdown) cho các đối tượng khác.
- **Bảng:** `danh_muc(id PK AI, loai_dm VARCHAR(50), ma VARCHAR(50), ten NVARCHAR(200), thu_tu INT, trang_thai TINYINT,
  UNIQUE(loai_dm, ma))` — loai_dm: `TRINH_DO, CA_HOC, PHONG_HOC, HINH_THUC_TT…`
- **DTO:** `DanhMucDtoIn { @NotNull loaiDm; @NotEmpty ma; @NotEmpty ten; Integer thuTu; }`
- **SP:** `sp_danhmuc_list_by_loai(p_loai_dm)`, `sp_danhmuc_get(p_id)`, `sp_danhmuc_create(...)`,
  `sp_danhmuc_update(p_id,...)`, `sp_danhmuc_delete(p_id)`
- **Controller** `@RequestMapping("/danh-muc")`: `GET /loai/{loaiDm}`, `GET /{id}`, `POST /create`, `POST /update/{id}`, `POST /delete/{id}`
- **DbContext:** `executeSpToListMap`, `executeSpToMap`, `executeNonQuery`
- **Đặc thù:** SP kiểm tra trùng `(loai_dm, ma)` → `SIGNAL '45000'` message tiếng Việt; chặn xoá khi đang được tham chiếu.

---

## ĐỐI TƯỢNG 2 — `HocVien` (Học viên) — *Search nâng cao + phân trang + Import Excel + upload ảnh*
**Kỹ thuật trọng tâm:** tìm kiếm nhiều tiêu chí, phân trang, cascading dropdown địa giới, **import danh sách từ Excel (POI+Tika)**, upload avatar (MinIO), custom `@StringDate`.
- **Bảng:** `hoc_vien(id, ma_hv, ho_ten, gioi_tinh, ngay_sinh DATE, email, sdt, dia_chi, xaphuong_id,
  anh_url VARCHAR(500), ngay_tao DATETIME, nguoi_tao)`
- **DTO:**
  - `HocVienDtoIn`: `@NotEmpty hoTen; @Pattern(regexp="\\d{10}") sdt; @Email email; @NotNull ngaySinh; @NotNull xaphuongId;`
  - `HocVienSearchDto extends PaginationInput`: `hoTen, sdt, gioiTinh, ngaySinhMin, ngaySinhMax, tinhId, quanHuyenId, xaPhuongId`
- **SP:** `sp_hocvien_search(...p_page, p_size, OUT p_total)`, `sp_hocvien_get`, `sp_hocvien_create`,
  `sp_hocvien_update`, `sp_hocvien_delete`, `sp_hocvien_import_batch(p_json LONGTEXT, OUT p_so_dong)`,
  `sp_diachi_tinh()`, `sp_diachi_quanhuyen(p_tinh_id)`, `sp_diachi_xaphuong(p_quanhuyen_id)`
- **Controller** `@RequestMapping("/hoc-vien")`: `POST /search`, `GET /{id}`, `POST /create`, `POST /update/{id}`,
  `POST /delete/{id}`, `POST /import` (upload `.xlsx`), `GET /export`, `POST /{id}/avatar`,
  `GET /province`, `POST /district/{tinhId}`, `POST /ward/{huyenId}`
- **DbContext:** `executeSpToListMap` + đọc OUT `p_total` → `{ items, totalElement, pageNumber, pageSize }`
- **Đặc thù:** phân trang `LIMIT ?,?`; **POI đọc Excel + Tika kiểm MIME**; MinIO lưu ảnh; dropdown 3 cấp Tỉnh/Huyện/Xã.

---

## ĐỐI TƯỢNG 3 — `GiaoVien` (Giáo viên) — *Trạng thái + ràng buộc nghiệp vụ*
**Kỹ thuật trọng tâm:** quản lý trạng thái công tác, ràng buộc điều kiện trong SP.
- **Bảng:** `giao_vien(id, ma_gv, ho_ten, chuyen_mon, trinh_do_id, so_nam_kn INT, trang_thai TINYINT, ngay_vao_lam DATE)`
- **DTO:** `GiaoVienDtoIn`; `GiaoVienDoiTrangThaiDtoIn { @NotNull id; @NotNull trangThai; lyDo; }`
- **SP:** `sp_giaovien_list`, `sp_giaovien_get`, `sp_giaovien_create`, `sp_giaovien_update`,
  `sp_giaovien_doi_trangthai(p_id, p_trang_thai, p_ly_do)`
- **Controller** `@RequestMapping("/giao-vien")`: CRUD + `POST /doi-trang-thai`
- **DbContext:** `executeNonQuery`
- **Đặc thù:** chuyển sang "Nghỉ" khi còn lớp "Đang học" → `SIGNAL` báo lỗi (logic điều kiện trong SP).

---

## ĐỐI TƯỢNG 4 — `KhoaHoc` (Khóa học) — *Map result set → Entity (RowMapper) + sanitize XSS*
**Kỹ thuật trọng tâm:** dùng `executeSpToEntities` với `Class<T>`/`RowMapper` (khác các đối tượng dùng Map); jsoup sanitize mô tả.
- **Bảng:** `khoa_hoc(id, ma_kh, ten_kh, trinh_do_id, so_buoi INT, hoc_phi DECIMAL(12,0), mo_ta LONGTEXT, trang_thai)`
- **Model:** `KhoaHocModel` (POJO khớp cột) + `KhoaHocMapper implements RowMapper<KhoaHocModel>`
- **DTO:** `KhoaHocDtoIn { @NotEmpty tenKh; @NotNull trinhDoId; @Positive soBuoi; @PositiveOrZero hocPhi; moTa; }`
- **SP:** `sp_khoahoc_list`, `sp_khoahoc_get`, `sp_khoahoc_create`, `sp_khoahoc_update`, `sp_khoahoc_delete`
- **DbContext:** `executeSpToEntities("sp_khoahoc_list", params, KhoaHocModel.class)` → `List<KhoaHocModel>`
- **Đặc thù:** `hoc_phi` kiểu `DECIMAL` (map `BigDecimal`); `mo_ta` `LONGTEXT` được **jsoup sanitize** trước khi lưu.

---

## ĐỐI TƯỢNG 5 — `LopHoc` (Lớp học) — *Master–Detail (nhiều result set) + JSON_TABLE*
**Kỹ thuật trọng tâm:** SP trả **nhiều `SELECT`** (thông tin lớp + lịch học), lưu chi tiết qua `JSON_TABLE`.
- **Bảng:** `lop_hoc(id, ma_lop, khoa_hoc_id FK, giao_vien_id FK, phong_hoc_id, ngay_khai_giang DATE, si_so_max INT, si_so INT, trang_thai)`
  và `lop_hoc_lich(id, lop_hoc_id FK, thu, ca_hoc_id, phong_id)`
- **DTO:** `LopHocDtoIn` + `List<LichHocDtoIn> lichHoc` (nested)
- **SP:** `sp_lophoc_get_detail(p_id)` → **SELECT 1** (lớp) + **SELECT 2** (lịch);
  `sp_lophoc_create(..., p_lich_json LONGTEXT)` (parse bằng `JSON_TABLE`); `sp_lophoc_list`, `sp_lophoc_update`
- **Controller** `@RequestMapping("/lop-hoc")`: `POST /search`, `GET /{id}/detail`, `POST /create`, `POST /update/{id}`
- **DbContext:** `executeSpMultiResult` → `{ "lop": {...}, "lichHoc": [...] }`
- **Đặc thù:** minh hoạ **JSON_TABLE** + đóng gói master-detail trong 1 lần gọi.

---

## ĐỐI TƯỢNG 6 — `DangKyHoc` (Đăng ký học) — *Transaction đa bảng + audit user*
**Kỹ thuật trọng tâm:** giao dịch (ACID) trong SP: ghi đăng ký + sinh học phí + tăng sĩ số, rollback khi lỗi; ghi `nguoi_tao` từ Request Context; `@LoggingManaged`.
- **Bảng:** `dang_ky(id, hoc_vien_id FK, lop_hoc_id FK, ngay_dk DATETIME, trang_thai, nguoi_tao,
  UNIQUE(hoc_vien_id, lop_hoc_id))`
- **DTO:** `DangKyDtoIn { @NotNull hocVienId; @NotNull lopHocId; }`
- **SP:** `sp_dangky_enroll(p_hoc_vien_id, p_lop_hoc_id, p_nguoi_tao, OUT p_dang_ky_id, OUT p_hoc_phi_id)`:
  `START TRANSACTION` → kiểm tra sĩ số & trùng → INSERT `dang_ky` → INSERT `hoc_phi` (công nợ) →
  `UPDATE lop_hoc SET si_so=si_so+1` → `COMMIT`; lỗi → `ROLLBACK` + `SIGNAL`. Thêm `sp_dangky_huy(p_id)`.
- **Controller** `@RequestMapping("/dang-ky")`: `POST /enroll`, `POST /huy/{id}`, `POST /search`
- **DbContext:** `executeNonQuery` + đọc OUT `p_dang_ky_id`, `p_hoc_phi_id`
- **Đặc thù:** đảm bảo **ACID**; chặn double-enroll (UNIQUE); lấy `nguoi_tao` từ `AppRequestContextHolder`.

---

## ĐỐI TƯỢNG 7 — `HocPhi` (Học phí / Thanh toán) — *Tài chính + báo cáo tổng hợp + multi-datasource*
**Kỹ thuật trọng tâm:** thanh toán từng phần, tổng hợp doanh thu (SUM/GROUP BY); báo cáo đọc từ nguồn dữ liệu khác.
- **Bảng:** `hoc_phi(id, dang_ky_id FK, so_tien_phai_thu DECIMAL, so_tien_da_thu DECIMAL, trang_thai)` và
  `phieu_thu(id, hoc_phi_id FK, so_tien DECIMAL, hinh_thuc_tt_id, ngay_thu DATETIME, nguoi_thu)`
- **DTO:** `ThanhToanDtoIn { @NotNull hocPhiId; @Positive soTien; @NotNull hinhThucTtId; }`;
  `DoanhThuSearchDto { @StringDate tuNgay; @StringDate denNgay; khoaHocId; }`
- **SP:** `sp_hocphi_thanh_toan(p_hoc_phi_id, p_so_tien, p_hinh_thuc_tt, p_nguoi_thu)` (cộng dồn, cập nhật trạng thái
  Chưa thu/Thu một phần/Đã thu đủ, chặn thu vượt); `sp_hocphi_congno_hocvien(p_hoc_vien_id)`;
  `sp_doanhthu_thongke(p_tu_ngay, p_den_ngay, p_khoa_hoc_id)` (GROUP BY tháng)
- **Controller** `@RequestMapping("/hoc-phi")`: `POST /thanh-toan`, `GET /cong-no/{hocVienId}`, `POST /doanh-thu`
- **DbContext:** `executeNonQuery` (thanh toán); `executeSpToListMap` với `setConnection(FINANCE)` (báo cáo)
- **Đặc thù:** kiểu `DECIMAL` cho tiền, validate không âm/không vượt; báo cáo `SUM/GROUP BY`; **multi-datasource**; `@LoggingManaged` audit.

---

## ĐỐI TƯỢNG 8 — `DiemDanh` (Điểm danh) — *Ghi hàng loạt (batch) + upsert*
**Kỹ thuật trọng tâm:** nhận mảng điểm danh cả lớp trong 1 request, ghi/ghi đè theo (buổi, học viên); custom `@StringDate`.
- **Bảng:** `diem_danh(id, lop_hoc_id, buoi_so INT, hoc_vien_id, ngay DATE, trang_thai ENUM('CO_MAT','VANG','TRE'),
  ghi_chu, UNIQUE(lop_hoc_id, buoi_so, hoc_vien_id))`
- **DTO:** `DiemDanhBatchDtoIn { @NotNull lopHocId; @NotNull buoiSo; @StringDate ngay; @NotEmpty List<DiemDanhItem> danhSach; }`
- **SP:** `sp_diemdanh_batch(p_lop_hoc_id, p_buoi_so, p_ngay, p_json LONGTEXT)` dùng `JSON_TABLE` +
  `INSERT ... ON DUPLICATE KEY UPDATE`; `sp_diemdanh_theo_buoi(p_lop, p_buoi)`;
  `sp_diemdanh_thongke_hocvien(p_hoc_vien_id, p_lop_id)`
- **Controller** `@RequestMapping("/diem-danh")`: `POST /batch`, `POST /buoi`, `GET /thong-ke`
- **DbContext:** `executeNonQuery`, `executeSpToListMap`
- **Đặc thù:** **upsert hàng loạt** qua JSON; tính % chuyên cần.

---

## ĐỐI TƯỢNG 9 — `DiemThi` (Điểm thi / Kết quả) — *Tính toán + xếp loại + validate miền*
**Kỹ thuật trọng tâm:** tính điểm tổng kết, xếp loại tự động (`CASE`), validate biên 0..10.
- **Bảng:** `diem_thi(id, dang_ky_id FK UNIQUE, diem_gk DECIMAL(4,2), diem_ck DECIMAL(4,2), diem_tk DECIMAL(4,2), xep_loai VARCHAR(20))`
- **DTO:** `DiemThiDtoIn { @NotNull dangKyId; @DecimalMin("0") @DecimalMax("10") diemGk; @DecimalMin("0") @DecimalMax("10") diemCk; }`
- **SP:** `sp_diemthi_nhap(p_dang_ky_id, p_diem_gk, p_diem_ck)`: tính `diem_tk = gk*0.4 + ck*0.6`,
  suy `xep_loai` (Giỏi/Khá/TB/Yếu) bằng `CASE`; `sp_diemthi_bang_diem_lop(p_lop_id)`
- **Controller** `@RequestMapping("/diem-thi")`: `POST /nhap`, `GET /lop/{lopId}`
- **DbContext:** `executeNonQuery`, `executeSpToListMap`
- **Đặc thù:** validate biên ở cả DTO (`@DecimalMin/@DecimalMax`) và SP; logic `CASE` xếp loại.

---

## ĐỐI TƯỢNG 10 — `ChungChi` (Chứng chỉ) — *Điều kiện cấp + file nhị phân + download*
**Kỹ thuật trọng tâm:** chỉ cấp khi đủ điều kiện (điểm đạt + chuyên cần), lưu/tải file PDF, kiểm điều kiện tổng hợp.
- **Bảng:** `chung_chi(id, ma_cc UNIQUE, dang_ky_id FK, ngay_cap DATE, xep_loai, file_pdf LONGBLOB, nguoi_ky)`
- **DTO:** `CapChungChiDtoIn { @NotNull dangKyId; nguoiKy; }`
- **SP:** `sp_chungchi_kiem_tra_dieu_kien(p_dang_ky_id)` (pass/fail + lý do — JOIN `diem_thi` + thống kê `diem_danh`),
  `sp_chungchi_cap(p_dang_ky_id, p_file_base64, p_nguoi_ky, OUT p_ma_cc)` (sinh mã, chặn cấp trùng),
  `sp_chungchi_get(p_id)`, `sp_chungchi_search(...)`
- **Controller** `@RequestMapping("/chung-chi")`: `POST /kiem-tra/{dangKyId}`, `POST /cap`,
  `GET /{id}/download` (trả `application/pdf` từ `LONGBLOB`), `POST /search`
- **DbContext:** đọc `LONGBLOB` → Base64 → trả file; `executeNonQuery` + OUT `p_ma_cc`
- **Đặc thù:** kiểm tra điều kiện tổng hợp trong SP trước khi cấp; quản lý file nhị phân; có thể lưu bản sao lên **MinIO**.

---

# PHẦN C. BẢNG TỔNG HỢP YÊU CẦU KỸ THUẬT THEO ĐỐI TƯỢNG

| # | Đối tượng | Kỹ thuật trọng tâm | Hàm DbContext chính | MySQL / Công nghệ đặc thù |
|---|-----------|--------------------|--------------------|---------------------------|
| 1 | DanhMuc | CRUD + chống trùng + chặn xoá | `executeSpToListMap/Map`, `executeNonQuery` | `SIGNAL`, UNIQUE |
| 2 | HocVien | Search + phân trang + import Excel + upload | `executeSpToListMap` + OUT total | `LIMIT`, **POI+Tika**, **MinIO**, `@StringDate` |
| 3 | GiaoVien | Trạng thái + ràng buộc nghiệp vụ | `executeNonQuery` | logic điều kiện SP |
| 4 | KhoaHoc | Map result set → Entity + sanitize | `executeSpToEntities` | `RowMapper`, `DECIMAL`, `LONGTEXT`, **jsoup** |
| 5 | LopHoc | Master–Detail nhiều result set | `executeSpMultiResult` | **JSON_TABLE** |
| 6 | DangKyHoc | Transaction đa bảng + audit | `executeNonQuery` + OUT | `TRANSACTION/ROLLBACK`, **Request Context**, `@LoggingManaged` |
| 7 | HocPhi | Tính tiền + báo cáo + multi-DB | `executeSpToListMap`, `setConnection` | `SUM/GROUP BY`, `DECIMAL`, **multi-datasource** |
| 8 | DiemDanh | Ghi batch + upsert | `executeNonQuery` | `ON DUPLICATE KEY`, `JSON_TABLE`, `@StringDate` |
| 9 | DiemThi | Tính toán + xếp loại + validate miền | `executeNonQuery`, `executeSpToListMap` | `CASE`, `DECIMAL(4,2)`, `@DecimalMin/Max` |
| 10 | ChungChi | Điều kiện cấp + file nhị phân + download | `executeNonQuery` + OUT, đọc BLOB | `LONGBLOB`, JOIN điều kiện, **MinIO** |

**Công nghệ hạ tầng áp dụng xuyên suốt mọi đối tượng:** OAuth2 Resource Server + JWT · chống SQLi 2 tầng
(Interceptor + DbContext) · Global Exception Handler `@ControllerAdvice` · `ApiResult` chuẩn hoá ·
validate `@Valid` + `ModelValidation` · Swagger `@Operation` · AOP Logging → Fluentd · BSSCrypto mã hoá credential · Eureka · Actuator.

---

# PHẦN D. LUỒNG XỬ LÝ MỘT REQUEST

```
Client (JSON)
  → [Interceptor] SqlInjectInterceptor  (quét body/param qua CachedBodyHttpServletRequest)
  → [Security]   OAuth2 Resource Server + JWT  (giải mã token, nạp AppRequestContext)
  → @RestController  (@Operation; @Valid @RequestBody DTO; try/catch AppSqlException; ApiResult)
  → @Service         (build ArrayList<SqlParameter> INPUT/OUTPUT + java.sql.Types)
  → DbContext        (validateSqlInjection → { call sp_xxx(:p...) } qua JDBI/Hikari → MySQL)
  → MySQL Stored Procedure  (TOÀN BỘ NGHIỆP VỤ: validate, transaction, tính toán, SIGNAL)
  → result set / OUT params → List<Map> | Entity
  → ApiResult (error, error_code, message, message_detail, data, request_id)
  → [Global Exception Handler] chuẩn hoá mọi lỗi về ApiResult
  → HTTP 200 / 400 / 401 / 403
  ⟳ AOP @LoggingManaged đẩy log request/response về Fluentd
```

---

# PHẦN E. TIÊU CHÍ NGHIỆM THU (checklist chấm điểm)

**Kiến trúc & lõi**
- [ ] Đủ 10 đối tượng, mỗi đối tượng đủ **Controller + Service + DTO/Model + Stored Procedure MySQL**.
- [ ] Toàn bộ nghiệp vụ nằm ở Stored Procedure; tầng Java không chứa business logic.
- [ ] Mọi API trả đúng format `ApiResult`; lỗi nghiệp vụ do SP `SIGNAL` hiển thị ở `message_detail`.
- [ ] Service dùng `SqlParameter` + các hàm `DbContext.executeSp...` đúng loại trả về.

**Công nghệ bắt buộc (mỗi mục có ít nhất 1 đối tượng minh hoạ)**
- [ ] Phân trang (`LIMIT ?,?` + OUT total) — HocVien.
- [ ] Map result set → Entity (RowMapper) — KhoaHoc.
- [ ] Master–Detail nhiều result set + `JSON_TABLE` — LopHoc.
- [ ] Transaction đa bảng, rollback — DangKyHoc.
- [ ] Upsert hàng loạt (`ON DUPLICATE KEY`) — DiemDanh.
- [ ] Tính toán + `CASE` xếp loại + validate miền — DiemThi.
- [ ] Báo cáo tổng hợp (`SUM/GROUP BY`) + multi-datasource — HocPhi.
- [ ] Import/Export Excel (**POI**) + kiểm MIME (**Tika**) — HocVien.
- [ ] Upload/lưu file (**MinIO**) + file nhị phân `LONGBLOB` — HocVien, ChungChi.
- [ ] Sanitize XSS (**jsoup**) — KhoaHoc/LopHoc.
- [ ] Custom validator `@StringDate` — HocVien/DiemDanh/HocPhi.
- [ ] Điều kiện nghiệp vụ tổng hợp (JOIN nhiều bảng) — ChungChi.

**Bảo mật & vận hành**
- [ ] OAuth2 Resource Server + JWT; whitelist swagger/actuator.
- [ ] Chống SQL Injection **2 tầng** (Interceptor HTTP + DbContext).
- [ ] Global Exception Handler `@ControllerAdvice` chuẩn hoá mọi lỗi về `ApiResult`.
- [ ] Request Context lấy user từ JWT ghi audit (`nguoi_tao`/`nguoi_cap_nhat`).
- [ ] Validate DTO (`@NotNull/@Pattern/@Email/@DecimalMin/@StringDate...`) + message `ModelValidation`.
- [ ] Swagger/OpenAPI (`@Operation`) đầy đủ; AOP Logging → Fluentd; BSSCrypto mã hoá credential DB.
- [ ] Đăng ký Eureka; Actuator `/health`; cấu hình Redis (profile prod).
