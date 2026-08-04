FLOW CHI TIẾT 1 API — POST /duan-test/create
Request mẫu:


POST /duan-test/create
Authorization: Bearer eyJhbGci...   (JWT do Keycloak/UAA cấp)
Content-Type: application/json
{ "hoten":"Nguyen Van A", "chieucao":1.7, "email":"a@x.com", "ngaysinh":"1990-01-01", "xaphuongId":123 }
GIAI ĐOẠN 0 — App đã khởi động sẵn (chạy 1 lần lúc start)


File	Việc làm lúc boot
OneBSSApplication.java	@SpringBootApplication + @ComponentScan({"vn.vnpt",...}) → tạo mọi bean Controller/Service/DbContext. @EnableEurekaClient. @PostConstruct init() ép TimeZone UTC.
OneBSSContextInitializer.java	Nạp cấu hình sớm (giải mã datasource bằng BSSCrypto + crypto_key).
ResourceServerConfiguration.java	@EnableResourceServer → dựng filter chain OAuth2. Tạo bean JwtAccessTokenConverter = OAuth2JwtAccessTokenConverter.
OAuth2JwtAccessTokenConverter (constructor)	Gọi tryCreateSignatureVerifier() → lấy PUBLIC KEY từ Keycloak (qua UaaSignatureVerifierClient → endpoint publicKeyEndpointUri) và cache lại.
ConnectionManager.java	Lấy HikariDataSource từ EntityManagerFactory, đưa vào map.
→ Public key được lấy & cache ngay lúc khởi động, không phải mỗi request.

GIAI ĐOẠN 1 — BẢO MẬT: Verify JWT (Resource Server)

FE ──Bearer JWT──► [Spring Security OAuth2 Filter Chain]
Bước 1.1 — Filter chain OAuth2 chặn request
ResourceServerConfiguration.configure(HttpSecurity):

URL trong url-permit-all (swagger, /actuator/**, /v2/api-docs) → cho qua không cần token.
URL /** còn lại → .authenticated() → bắt buộc có token hợp lệ.
Không có/sai token → AuthExceptionEntryPoint trả 401 dạng ApiResult.
Bước 1.2 — Giải mã & verify chữ ký JWT ⭐
OAuth2JwtAccessTokenConverter.decode(token) — đây là nơi verify token (khớp đúng sơ đồ bạn nêu):


1. Kiểm tra public key còn hạn? (ttl)  → hết hạn thì coi như InvalidToken
2. super.decode(token)  → dùng PUBLIC KEY verify CHỮ KÝ JWT
    - Chữ ký hợp lệ  → token thật do Keycloak cấp → giải ra claims
    - Chữ ký sai     → InvalidTokenException
3. Nếu lỗi → tryCreateSignatureVerifier() lấy LẠI public key mới (phòng key đã xoay vòng) → thử decode lần nữa
4. Vẫn sai → ném InvalidTokenException → AuthExceptionEntryPoint trả 401/403
   UaaSignatureVerifierClient (impl của OAuth2SignatureVerifierClient): đi lấy public key từ Keycloak — chỉ dùng để VERIFY, không xin token mới. OAuth2Properties: chứa publicKeyEndpointUri, ttl, publicKeyRefreshRateLimit.

Đúng như bạn chốt: ở luồng này BE = Resource Server, chỉ verify bằng public key. clientId+secret (nằm trong oauth2.oauth.*) không dùng ở đây — nó chỉ dùng khi BE cần gọi service khác và tự xin service token (Client Credentials).

Bước 1.3 — Trích thông tin user từ token
OAuth2JwtAccessTokenConverter.extractAuthentication(claims) → gắn toàn bộ claims vào OAuth2Authentication.details.

security/AppToken.java — lớp đọc claim từ JWT (dùng com.nimbusds.jwt.JWTParser). Các claim thực tế dự án đọc:



Method	Claim JWT	Ý nghĩa
getUserName()	user_name	tên đăng nhập
getNguoiDungID()	nguoidung_id	ID người dùng
getNhanVienID()	id_nhanvien_dhsx	ID nhân viên
getMaNhanVien()	ma_nv	mã nhân viên
getPhanVungID()	id_tinhthanh	phân vùng tỉnh/thành
getDonViID()	id_donvi	đơn vị
isValid()	—	hợp lệ khi các claim trên đều có
→ Service/SP dùng các giá trị này để audit (ghi nguoi_tao, lọc theo phân vùng…).

⚠️ Trung thực: security/AuthenticationFilter.java và context/AppRequestContextFilter.java hiện bị comment/không active. Việc verify token thực tế do filter chain của @EnableResourceServer đảm nhiệm. Bên dự án BE của bạn, nếu dùng Keycloak thì đây chính là phần cần dựng chuẩn.

GIAI ĐOẠN 2 — CONTROLLER + VALIDATE
Bước 2.1 — Vào Controller
controller/DuanDemoController.createUser():


@RequestMapping(value="/create", method=POST)
public ResponseEntity<ApiResult> createUser(@Valid @RequestBody DuanDemoDto user) {
ApiResult rs = new ApiResult();                    // request_id = UUID sinh tại constructor
try { rs.setData(duanDemoService.createUser(user)); }
catch (AppSqlException e) { rs.setException(e); }
return rs.getResponseEntity();
}
Bước 2.2 — Deserialize + Validate DTO
Jackson map JSON → dto/DuanDemoDto. Trước khi vào body method, @Valid chạy validate:
@NotNull hoten/chieucao/ngaysinh/xaphuongId
@Pattern(regexp="\\d+") sodienthoai
Nếu validate fail → ném MethodArgumentNotValidException → KHÔNG vào Service → nhảy sang Exception Handler (Giai đoạn 5).
Nếu JSON sai kiểu (vd chieucao:"abc") → HttpMessageNotReadableException → cũng sang Handler.
GIAI ĐOẠN 3 — SERVICE: build tham số gửi DB
service/DuanDemoService.createUser(user):


ArrayList<SqlParameter> params = new ArrayList<>();
// ─── GỬI XUỐNG DB (INPUT) ───
params.add(new SqlParameter("p_hoten",       user.getHoten(),       INPUT, Types.NVARCHAR));
params.add(new SqlParameter("p_chieucao",    user.getChieucao(),    INPUT, Types.NUMERIC));
params.add(new SqlParameter("p_email",       user.getEmail(),       INPUT, Types.VARCHAR));
params.add(new SqlParameter("p_sodienthoai", user.getSodienthoai(), INPUT, Types.VARCHAR));
params.add(new SqlParameter("p_ngaysinh",    user.getNgaysinh(),    INPUT, Types.DATE));
params.add(new SqlParameter("p_diachi",      user.getDiachi(),      INPUT, Types.NVARCHAR));
params.add(new SqlParameter("p_xaphuong_id", user.getXaphuongId(),  INPUT, Types.NUMERIC));
// ─── NHẬN VỀ (OUTPUT) ───
params.add(new SqlParameter("p_thoigian_capnhat", null, OUTPUT, Types.REF_CURSOR));
return dbContext.executeSpWithCursorToEntity("DEV_IT3.PKG_TEST_DUANNV.create_user", params);
database/SqlParameter.java: mỗi phần tử mô tả name / value / direction / sqlType. → GỬI XUỐNG DB: tên SP + danh sách tham số INPUT (đã gắn giá trị từ DTO).

GIAI ĐOẠN 4 — DbContext: THỰC THI & NHẬN KẾT QUẢ ⭐ (chi tiết nhất)
database/DbContext.executeStoredProcedure(connection, spName, params[]):

4.1 — Chống SQL Injection tầng DB (đây là lớp SQLi ĐANG hoạt động)

if (this.validateSqlInjection(params)) { ... } else throw new AppSqlException("Tham số đầu vào không đúng định dạng.");
validateSqlInjection(params): chỉ quét tham số INPUT kiểu VARCHAR/NVARCHAR → gọi SqlInjectionValidator.validate(...).

4.2 — Sinh câu gọi & bind

String sql = getSqlSpString(...)  →  "{ call DEV_IT3.PKG_TEST_DUANNV.create_user(:p_hoten, :p_chieucao, ...) }"
Handle handle = Jdbi.create(getDataSource()).open();   // lấy connection Hikari
Call call = handle.createCall(sql);
for (param : params) {
if INPUT  → call.bind(name, value)  (hoặc bindNull nếu value==null)
if OUTPUT → call.registerOutParameter(name, sqlType)
}
4.3 — Gọi SP & đọc kết quả trả về

call.invoke(outParameters -> {
for (param OUTPUT) {
if REF_CURSOR:
ResultSet rs = (ResultSet) outParameters.getObject(name);
while (rs.next()) {
// đọc từng cột, TỰ CHUYỂN KIỂU:
DATE  → String (toString)
CLOB  → đọc reader → String
BLOB  → Base64 (DatatypeConverter.printBase64Binary)
khác  → getObject
}
→ List<LinkedHashMap<String,Object>>
else:
param.setOutValue(outParameters.getObject(name));   // giá trị vô hướng
}
});
→ NHẬN VỀ: dữ liệu trong REF_CURSOR đã convert thành List<Map>; executeSpWithCursorToEntity lấy dòng đầu tiên trả về.

4.4 — Nếu SP báo lỗi nghiệp vụ
SP RAISE_APPLICATION_ERROR (MySQL: SIGNAL) → JDBC ném SQLException →


catch (Exception e) { throw new AppSqlException(e); }
database/AppSqlException.getAppMessage() bóc message sạch (tách theo dấu :, ghép dòng PLS-).

→ Ném ngược về Controller (catch (AppSqlException e) { rs.setException(e); }).

GIAI ĐOẠN 5 — ĐÓNG GÓI & TRẢ VỀ FE
5.1 — Trường hợp THÀNH CÔNG
message/ApiResult (kế thừa message/Response):

rs.setData(data) → giữ error_code = BSS-00000000.
getResponseEntity(): isResultError()==false → set error="200" → HTTP 200.

{ "error":"200","error_code":"BSS-00000000","message":"...","message_detail":null,
"data":{...}, "request_id":"<uuid>" }
5.2 — Trường hợp LỖI DB (bắt trong Controller)
ApiResult.setException(appSqlException):

message_detail = appSqlException.getAppMessage()
error_code = BSS_00009491
getResponseEntity(): isResultError()==true → HTTP 400.
5.3 — Lưới an toàn: mọi lỗi CHƯA bắt → AppResponseExceptionHandler (@ControllerAdvice, ĐANG active)
File context/AppResponseExceptionHandler.java xử lý rất chi tiết, luôn quy về ApiResult:



Exception	Xử lý	HTTP
MethodArgumentNotValidException (lỗi @Valid)	gom {field: message} từ BindingResult, đọc @JsonProperty để lấy đúng tên field → data	400 (BSS_00009490)
HttpMessageNotReadableException (JSON sai)	bóc InvalidFormatException/JsonParseException → chỉ rõ field lỗi	400
MethodArgumentTypeMismatchException	"Tham số X (giá trị) không đúng định dạng"	400
MissingServletRequestParameterException	"Không tìm thấy tham số X"	400
NoHandlerFoundException	không có endpoint	404
IllegalArgument/IllegalState	conflict	409
AppSqlException	getAppFullMessage() → message_detail	500
Exception (mọi thứ còn lại)	fallback	500
→ Không bao giờ lộ stacktrace ra FE.		
5.4 — Logging (song song)
log/AppLogger, log/LoggingManaged (AOP): ghi request/response/thời gian → đẩy Fluentd (cấu hình logging.fluentd trong yml).

SƠ ĐỒ TOÀN LUỒNG (kèm file & trạng thái active)

                          ┌── Keycloak/UAA ──┐
                          │  PUBLIC KEY       │◄─ lấy & cache lúc boot + khi key hết hạn
                          └────────▲──────────┘   (UaaSignatureVerifierClient)
FE ──Bearer JWT──►                 │
┌───────────────────────── GIAI ĐOẠN 1: BẢO MẬT ─────────────────────────┐
│ [Filter OAuth2]  ResourceServerConfiguration  (@EnableResourceServer) │
│   └─ decode+verify chữ ký:  OAuth2JwtAccessTokenConverter.decode()     │  sai→401 (AuthExceptionEntryPoint)
│   └─ trích claims → AppToken (user_name, nguoidung_id, id_donvi...)    │
└───────────────────────────────────────────────────────────────────────┘
│  (token hợp lệ)
▼
[2] DuanDemoController.createUser()   (controller/)
└─ @Valid DuanDemoDto  (dto/)  ──fail──► AppResponseExceptionHandler → 400
│ ok
▼
[3] DuanDemoService.createUser()   (service/)  → build ArrayList<SqlParameter>
│  GỬI: spName + INPUT params
▼
[4] DbContext.executeStoredProcedure()   (database/)
├─ validateSqlInjection(params)         ← lớp SQLi ĐANG hoạt động
├─ { call PKG.create_user(:p_...) }  qua JDBI + Hikari (ConnectionManager)
├─ bind INPUT / registerOutParameter OUTPUT
└─ invoke() → đọc REF_CURSOR: DATE→String, BLOB→Base64 → List<Map>
│  NHẬN: List<Map> / Entity   (lỗi SP → AppSqlException)
▼
┌─── MySQL/Oracle Stored Procedure: TOÀN BỘ NGHIỆP VỤ (validate/transaction/SIGNAL) ───┐
└───────────────────────────────────────────────────────────────────────────────────┘
│
▼
[5] ApiResult / Response  (message/)   error_code, message_detail, data, request_id
└─ lỗi chưa bắt → AppResponseExceptionHandler (context/, @ControllerAdvice)
└─ AppLogger → Fluentd  (log/)
▼
FE ◄── JSON { error, error_code, message, data, request_id }   200 / 400 / 401 / 500
⚠️ Ghi chú trung thực về trạng thái code (quan trọng khi bạn port sang BE mới)


Thành phần	Trạng thái thực tế	Hệ quả
interceptor/SqlInjectInterceptor + InterceptorConfig	InterceptorConfig bị comment → interceptor KHÔNG được đăng ký	SQLi tầng HTTP hiện không chạy; lớp SQLi thực tế là DbContext.validateSqlInjection
security/AuthenticationFilter	comment/không dùng	Verify token do filter chain @EnableResourceServer đảm nhiệm
context/AppRequestContextFilter	bị comment	Lấy user từ token qua AppToken (gọi thủ công trong service khi cần), không qua filter tự động
context/AppResponseExceptionHandler	ĐANG active	Là lưới bắt lỗi chính, rất nên giữ khi port
OAuth2JwtAccessTokenConverter + UaaSignatureVerifierClient	ĐANG active	Cơ chế verify JWT bằng public key — chuẩn để bạn tái dùng với Keycloak