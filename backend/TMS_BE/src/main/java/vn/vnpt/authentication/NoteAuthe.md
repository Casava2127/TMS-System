Dưới đây là bức tranh kiến trúc đầy đủ nhất của các class mà bạn gửi. Hãy đọc từ trên xuống dưới như một request thực tế đi vào hệ thống.

BỨC TRANH TỔNG THỂ
+----------------------------------+
|        Keycloak / UAA            |
|    Authorization Server          |
+----------------------------------+
^
|
|
lấy Public Key    |
|
|
|
+-----------------------------+
|
|
v

+-----------------------------------------------------------------------------------+
|                             ORDER SERVICE                                         |
|                             RESOURCE SERVER                                       |
+-----------------------------------------------------------------------------------+

Request
|
|
v

+-----------------------------------------------------------------------------------+
|                    ResourceServerConfiguration                                    |
|-----------------------------------------------------------------------------------|
| - @EnableResourceServer                                                           |
| - Cấu hình Spring Security                                                        |
| - URL nào được permitAll                                                          |
| - URL nào yêu cầu Authentication                                                  |
| - Sử dụng JWTTokenStore                                                           |
| - Gắn OAuth2JwtAccessTokenConverter                                               |
| - Gắn AuthExceptionEntryPoint                                                     |
+-----------------------------------------------------------------------------------+
|
|
v

+-----------------------------------------------------------------------------------+
|                OAuth2JwtAccessTokenConverter                                      |
|-----------------------------------------------------------------------------------|
| Nhiệm vụ:                                                                         |
|                                                                                   |
| 1. Decode JWT                                                                     |
| 2. Verify chữ ký JWT                                                              |
| 3. Refresh Public Key nếu cần                                                     |
| 4. Extract Claims                                                                 |
| 5. Tạo Authentication object                                                      |
+-----------------------------------------------------------------------------------+
|
|
| cần SignatureVerifier
|
v

+-----------------------------------------------------------------------------------+
|                UaaSignatureVerifierClient                                         |
|-----------------------------------------------------------------------------------|
| Nhiệm vụ:                                                                         |
|                                                                                   |
| 1. Gọi UAA/Keycloak                                                               |
| 2. Dùng clientId + secret                                                         |
| 3. Lấy RSA Public Key                                                             |
| 4. Tạo RsaVerifier                                                                |
+-----------------------------------------------------------------------------------+
|
|
| GET publicKeyEndpointUri
|
v

+----------------------------------+
|        Keycloak / UAA            |
+----------------------------------+

                 trả về

{
"value":"-----BEGIN PUBLIC KEY-----..."
}

                                      |
                                      |
                                      v

+-----------------------------------------------------------------------------------+
|                         RsaVerifier                                               |
+-----------------------------------------------------------------------------------+
| Verify JWT Signature                                                              |
+-----------------------------------------------------------------------------------+

                                      |
                                      |
                                      v

                         Token hợp lệ ?
                         /          \
                        /            \
                      YES            NO
                       |              |
                       |              |
                       v              v

     +----------------------------------+        +--------------------------------+
     | Authentication được tạo thành    |        | AuthenticationException       |
     +----------------------------------+        +--------------------------------+
                       |                                  |
                       |                                  |
                       v                                  v

     +----------------------------------+     +--------------------------------------+
     | SecurityContextHolder            |     | AuthExceptionEntryPoint              |
     +----------------------------------+     +--------------------------------------+
                       |                |     | Trả 401 Unauthorized                 |
                       |                |     | JSON lỗi chuẩn                       |
                       |                |     +--------------------------------------+
                       |                |
                       v                |
                                         
              +----------------------------------+
              | Controller                       |
              +----------------------------------+
                              |
                              |
                              v
              +----------------------------------+
              | Service                          |
              +----------------------------------+
                              |
                              |
                              v
              +----------------------------------+
              | Database / Other Services        |
              +----------------------------------+

MỐI QUAN HỆ GIỮA CÁC CLASS
ResourceServerConfiguration
│
├── OAuth2JwtAccessTokenConverter
│         │
│         │
│         ▼
│   UaaSignatureVerifierClient
│         │
│         ▼
│   Keycloak/UAA
│
├── AuthExceptionEntryPoint
│
├── RestAuthenticationFailureHandler
│
└── OAuth2Properties

OAuth2Properties NẰM Ở ĐÂU?
OAuth2Properties
|
+------------------------+------------------------+
|                                                 |
|                                                 |
v                                                 v

clientId                                          publicKeyEndpointUri

secret                                            ttl

                                                   refreshRateLimit


Nó giống như:

File cấu hình trung tâm


Tất cả các class khác đọc dữ liệu từ đây.

LUỒNG THỰC TẾ KHI USER GỌI API
Bước 1

User login

User
|
| username/password
v
Keycloak

Bước 2

Keycloak cấp JWT

User
|
| JWT
v
User


Ví dụ:

eyJhbGciOi...

Bước 3

User gọi Order Service

GET /orders

Authorization: Bearer eyJhbGciOi...

Bước 4

Request đi vào

ResourceServerConfiguration

Bước 5

Spring Security gọi

OAuth2JwtAccessTokenConverter

Bước 6

Converter cần Public Key

Nếu chưa có:

OAuth2JwtAccessTokenConverter
|
v
UaaSignatureVerifierClient

Bước 7

UaaSignatureVerifierClient

dùng:

clientId
secret


để gọi:

publicKeyEndpointUri

Order Service
|
| clientId + secret
v
Keycloak

Bước 8

Keycloak trả:

RSA Public Key

Bước 9

Converter dùng:

JWT
+
RSA Public Key


để verify.

Nếu Token Hợp Lệ
JWT
|
v
Verified
|
v
Authentication Object
|
v
SecurityContextHolder
|
v
Controller
|
v
Business Logic
|
v
200 OK

Nếu Token KHÔNG Hợp Lệ
JWT
|
v
Verify Failed
|
v
AuthenticationException
|
v
AuthExceptionEntryPoint
|
v
401 Unauthorized


Response:

{
"status": 401,
"code": "IDG_00000401",
"message": "Invalid token"
}

VAI TRÒ TỪNG CLASS TRONG 1 CÂU
ResourceServerConfiguration
Bộ não điều phối toàn bộ OAuth2 Resource Server

OAuth2JwtAccessTokenConverter
Người kiểm tra và giải mã JWT

UaaSignatureVerifierClient
Người đi lấy Public Key từ Keycloak/UAA

OAuth2Properties
Kho chứa cấu hình OAuth2

AuthExceptionEntryPoint
Người trả lỗi 401 khi token không hợp lệ

RestAuthenticationFailureHandler
Người trả lỗi 403 Access Denied

CÁCH NHỚ ĐƠN GIẢN NHẤT
User
|
| JWT
v

ResourceServerConfiguration
|
v

OAuth2JwtAccessTokenConverter
|
v

UaaSignatureVerifierClient
|
v

Keycloak (lấy Public Key)
|
v

Verify JWT
|
+---------> Hợp lệ ---------> Controller
|
+---------> Không hợp lệ ---> AuthExceptionEntryPoint (401)


👉 Toàn bộ các class bạn gửi thực chất chỉ làm một việc duy nhất:

Biến Order Service thành OAuth2 Resource Server

để:

- Nhận JWT
- Lấy Public Key từ Keycloak
- Verify JWT
- Trích xuất thông tin User
- Cho phép hoặc từ chối truy cập API