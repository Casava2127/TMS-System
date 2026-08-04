Bối cảnh kiến trúc OAuth2 trong microservice
Một hệ thống microservice dùng OAuth2 thường có 3 nhân vật chính:

Authorization Server (máy chủ cấp phép, ví dụ UAA, Keycloak)
Nơi phát hành token, quản lý user/client, cung cấp public key để xác minh token.

Resource Server (chính là microservice của bạn)
Nhận request từ phía người dùng, kiểm tra token trong request có hợp lệ không trước khi xử lý.

Client (cũng có thể chính là microservice của bạn khi nó đi gọi sang dịch vụ khác)
Phải có clientId / secret để xin token từ Authorization Server.

Như vậy, một microservice thường đóng cả hai vai:

Vai Resource Server: kiểm tra token từ request gửi đến.

Vai Client: tự mình đi lấy token (bằng client credentials) để gọi các service khác.

File OAuth2Properties.java đóng vai trò gì?
Đây là một class chứa tham số cấu hình (properties holder) – nó không thực thi logic nghiệp vụ, mà chỉ lưu trữ các giá trị cần thiết cho quá trình OAuth2.
Nó được đánh dấu @Component để Spring tự động khởi tạo thành một Bean, sau đó có thể tiêm (inject) vào bất kỳ nơi nào cần dùng.

Toàn bộ cấu hình được gom vào hai nhóm rõ ràng tương ứng với hai vai trò trên:

a) WebClientConfiguration – Phục vụ vai Client
java
String clientId;       // lấy từ application.yml: oauth2.oauth.clientId
String secret;         // lấy từ application.yml: oauth2.oauth.secret
int sessionTimeoutInSeconds = 1800;
String cookieDomain;
Công dụng: Khi microservice cần tự xưng danh với Authorization Server (ví dụ gọi API nội bộ bằng client credentials), nó sẽ dùng clientId và secret này.

sessionTimeoutInSeconds và cookieDomain liên quan đến phiên làm việc của người dùng khi microservice đóng vai trò trung gian (dùng session cookie), giúp quản lý thời gian hết hạn và phạm vi cookie.

b) SignatureVerification – Phục vụ vai Resource Server
java
String publicKeyEndpointUri;  // lấy từ oauth2.oauth.publicKeyEndpointUri
long publicKeyRefreshRateLimit = 10_000L; // 10 giây
long ttl = 86_400_000L;       // 24 giờ
Công dụng: Khi nhận được một request kèm token JWT, Resource Server cần xác minh chữ ký token đó. Để làm vậy, nó phải biết public key của Authorization Server.

publicKeyEndpointUri chính là URL để tải public key về (thường là endpoint dạng https://uaa.example.com/token_keys).

publicKeyRefreshRateLimit và ttl giúp microservice không gọi lên Authorization Server quá thường xuyên, tránh quá tải, mà vẫn đảm bảo khóa luôn mới.

[User] --> request + token --> [Microservice (Resource Server)]
|
| kiểm tra token bằng public key
| lấy từ publicKeyEndpointUri
v
[Authorization Server]

[Microservice (Client)] --> xin token (dùng clientId+secret) --> [Authorization Server]
|                                                             |
| token mới được cấp                                          |
v                                                             |
[Microservice khác] <-- gọi API với token <--------------------

OAuth2Properties chính là “cuốn sổ tay” chứa:

Danh tính (clientId, secret) để microservice đi xin token.

Địa chỉ lấy chìa khóa (publicKeyEndpointUri) và quy tắc làm mới khóa để kiểm tra token từ bên ngoài gửi vào



OAuth2 trong Microservice: Hiểu Kiến Trúc, Vai Trò và Luồng Hoạt Động

1. Bức tranh tổng quan

Khi làm việc với hệ thống Microservice có xác thực OAuth2, thường sẽ có 3 thành phần chính:

1     +----------------------+

2     | Authorization Server |

3     | (Keycloak, UAA, ...) |

4     +----------------------+

5                ^

6                |

7           cấp token

8                |

9                v

10

11     +--------+      +----------------+      +----------------+

12     |  User  | ---> | Order Service  | ---> | Payment Service|

13     +--------+      +----------------+      +----------------+

Các vai trò

1. Authorization Server

Ví dụ: Keycloak, UAA, Auth0,...

Nhiệm vụ:

Xác thực người dùng hoặc client.

Cấp Access Token.

Quản lý user, role, client.

Cung cấp public key để các service xác thực token.



2. Resource Server

Chính là các Microservice trong hệ thống.

Ví dụ:

Order Service

Payment Service

Inventory Service

Nhiệm vụ:

Nhận request.

Kiểm tra token.

Kiểm tra quyền truy cập.

Chỉ xử lý nghiệp vụ khi token hợp lệ.



3. OAuth Client

Là bất kỳ thành phần nào đi xin token từ Authorization Server.

Có thể là:

Web App

Mobile App

Frontend

Hoặc chính một Microservice



2. Luồng cơ bản

Giả sử hệ thống:

1     User

2      |

3      v

4     Order Service

5      |

6      v

7     Payment Service

Bước 1: User gọi Order Service

User gửi yêu cầu tạo đơn hàng:

1     User

2      |

3      | "Tạo đơn hàng"

4      |

5      v

6     Order Service

Nhưng Order Service không thể tin tất cả request gửi đến.

Nó cần biết:

"Người gửi là ai?"



Bước 2: User Login vào Keycloak

1     User

2      |

3      | username/password

4      v

5     Keycloak

6      |

7      | access_token

8      v

9     User

Keycloak trả về token:

1     abc.xyz.123



Bước 3: User gọi Order Service kèm token

1     POST /orders

2     Authorization: Bearer abc.xyz.123

Luồng:

1     User

2      |

3      | Bearer Token

4      v

5     Order Service

Order Service:

Xác thực token.

Kiểm tra token có hết hạn không.

Kiểm tra role/scope.

Nếu hợp lệ:

1     => Cho phép tạo đơn hàng

Lúc này:

1     Order Service = Resource Server

Vì nó đang bảo vệ API của chính mình.



3. Kịch bản khó hiểu nhất: Service gọi Service

Sau khi nhận yêu cầu tạo đơn hàng:

1     User

2      |

3      v

4     Order Service

Order Service cần gọi tiếp:

1     Payment Service

để thanh toán.

Vấn đề là:

Payment Service dựa vào đâu để tin request từ Order Service là hợp lệ?

Có hai cách thường gặp.



Cách 1: Chuyển tiếp token của User

1     User

2      |

3      | User Token

4      v

5     Order Service

6      |

7      | User Token

8      v

9     Payment Service

Trong code:

1     String token = lấy_từ_request();

2

3     callPaymentService(token);

Payment Service sẽ xác thực lại token của User.

Ý nghĩa

Chủ thể thực sự:

1     User

Order Service chỉ đóng vai trò trung gian.

Ưu điểm

Đơn giản.

Dễ truy vết người dùng cuối.

Nhược điểm

Token user phải truyền qua nhiều service.

Phụ thuộc vào context của user.



Cách 2: Service tự dùng danh tính riêng

Đây là nơi khái niệm OAuth Client xuất hiện.

Ví dụ thực tế

Có một batch job chạy lúc 0h mỗi ngày:

1     Night Batch Job

2           |

3           v

4     Order Service

Lúc này:

Không có User.

Không có User Token.

Nhưng Order Service vẫn phải gọi:

1     Payment Service

để:

Thu phí tự động.

Hoàn tiền.

Đối soát giao dịch.



Order Service phải tự chứng minh danh tính

Nó cần nói với Keycloak:

"Tôi là Order Service."

Thông qua:

1     client_id

2     client_secret

Luồng:

1     Order Service

2           |

3           | client_id

4           | client_secret

5           v

6     Keycloak

Ví dụ:

1     client_id=order-service

2     client_secret=123456

Keycloak kiểm tra:

1     Đúng rồi

2     Đây là Order Service

và cấp token:

1     service-token



Sau đó gọi Payment Service

1     Order Service

2           |

3           | service-token

4           v

5     Payment Service

Payment Service kiểm tra token:

1     {

2       "sub": "order-service"

3     }

Nó biết:

Request này được gửi bởi Order Service.



4. Tại sao gọi là OAuth Client?

Trong OAuth2:

1     Ai đi xin token

2     =

3     Client

Ví dụ:

1     Order Service

2           |

3           | xin token

4           v

5     Keycloak

Thì:

1     Order Service = OAuth Client

Vì nó đang yêu cầu Authorization Server cấp token.



5. Một Microservice thường đóng cả hai vai

Đây là điểm quan trọng nhất.

Ví dụ:

1     User

2      |

3      | User Token

4      v

5     Order Service

Vai 1: Resource Server

Order Service nhận request:

1     User -> Order Service

Nó kiểm tra token.

⇒ Resource Server.



Vai 2: OAuth Client

Sau đó cần gọi Payment Service:

1     Order Service

2           |

3           | client_id + secret

4           v

5     Keycloak

Xin token.

⇒ OAuth Client.



Rồi tiếp tục:

1     Order Service

2           |

3           | Service Token

4           v

5     Payment Service



6. Góc nhìn thực tế dễ nhớ

Hãy tưởng tượng:

1     Keycloak        = Phòng cấp thẻ nhân viên

2     Order Service   = Phòng Kinh doanh

3     Payment Service = Phòng Kế toán

Khi User vào phòng Kinh doanh

1     User -> Order Service

User đưa thẻ.

Order Service kiểm tra:

"Thẻ này có hợp lệ không?"

Lúc này:

1     Order Service = Resource Server



Khi Kinh doanh làm việc với Kế toán

1     Order Service -> Payment Service

Order Service phải xuất trình thẻ nhân viên của chính mình.

Thẻ đó do:

1     Keycloak

cấp.

Lúc này:

1     Order Service = OAuth Client



Kết luận ngắn gọn

1     Authorization Server

2         = Cấp token

3

4     Resource Server

5         = Nhận request và kiểm tra token

6

7     OAuth Client

8         = Đi xin token

Một microservice thường đóng đồng thời cả hai vai:

1     Nhận request

2         -> Resource Server

3

4     Gọi service khác

5         -> OAuth Client

Đây là lý do trong các hệ thống Microservice hiện đại, mỗi service thường vừa có cấu hình:

1     spring.security.oauth2.resourceserver

để xác thực token,

vừa có:

1     spring.security.oauth2.client

để xin token và gọi các service khác. 


Nếu muốn hiểu OAuth2Properties.java trong bức tranh kiến trúc, đừng nhìn nó như một class Java. Hãy nhìn nó như "file giữ thông tin định danh và xác thực của microservice".

Kiến trúc tổng thể
+----------------------+
|      Keycloak        |
| Authorization Server |
+----------------------+
^
|
(1) lấy public key
|
|
+--------+     token      +----------------+
| User   | -------------> | Order Service  |
+--------+                +----------------+
|
|
| (2) clientId/secret
| xin token
v
+----------------------+
|      Keycloak        |
+----------------------+
|
| access token
v
+----------------+
| Payment Service|
+----------------+


Trong sơ đồ này:

Keycloak = nơi cấp token.
Order Service = service của bạn.
Payment Service = service khác.
Khi Order Service đóng vai Resource Server

User gửi request:

User
|
| Bearer Token
v
Order Service


Order Service phải trả lời được câu hỏi:

Token này có phải do Keycloak cấp không?

Để trả lời, nó cần public key của Keycloak.

Luồng:

User
|
| Token
v
Order Service
|
| tải Public Key
v
Keycloak


Chính vì vậy trong OAuth2Properties có phần:

SignatureVerification


Ví dụ:

publicKeyEndpointUri


chứa:

https://keycloak/company/protocol/openid-connect/certs


hoặc

https://uaa/oauth/token_key


Nhiệm vụ của nhóm cấu hình này:

Order Service
|
| lấy public key
v
Keycloak


để xác minh chữ ký token.

Mapping với code
SignatureVerification


↓

publicKeyEndpointUri


↓

URL lấy Public Key từ Keycloak


Ngoài ra còn:

ttl
publicKeyRefreshRateLimit


để cache public key.

Order Service
|
| lưu public key
|
+---- 24h mới lấy lại


tránh gọi Keycloak liên tục.

Khi Order Service đóng vai OAuth Client

Bây giờ Order Service cần gọi:

Payment Service


Ví dụ:

Order Service
|
| tạo đơn hàng
|
+----> Payment Service


Payment Service cũng được bảo vệ bằng OAuth2.

Nó sẽ hỏi:

Anh là ai mà gọi tôi?

Lúc đó Order Service phải tự chứng minh danh tính.

Luồng:

Order Service
|
| clientId
| secret
v
Keycloak


Keycloak xác thực:

Đúng là order-service


và cấp token:

service-token


sau đó:

Order Service
|
| Bearer service-token
v
Payment Service


Đây chính là lý do tồn tại nhóm cấu hình:

WebClientConfiguration

Mapping với code
WebClientConfiguration


↓

clientId
secret


↓

Danh tính của Order Service


dùng khi xin token.

Luồng tương ứng:

Order Service
|
| clientId + secret
v
Keycloak
|
| access_token
v
Order Service
|
| Bearer token
v
Payment Service

Toàn bộ OAuth2Properties nhìn dưới góc độ kiến trúc
OAuth2Properties
│
├── WebClientConfiguration
│     │
│     ├── clientId
│     └── secret
│
│     Dùng khi:
│     Order Service --> Keycloak
│     xin token
│
└── SignatureVerification
│
├── publicKeyEndpointUri
├── ttl
└── refreshRate


Dùng khi:

User --> Order Service


Order Service cần xác minh token.

Tóm tắt 1 câu dễ nhớ

OAuth2Properties.java là nơi lưu toàn bộ thông tin OAuth2 của microservice:

clientId + secret
↓
Dùng khi service đi xin token
(Vai Client)

publicKeyEndpointUri
↓
Dùng khi service kiểm tra token
(Vai Resource Server)


Hay vẽ ngắn gọn:

                 OAuth2Properties
                        |
        +---------------+---------------+
        |                               |
        v                               v

Vai OAuth Client              Vai Resource Server
|                               |
clientId/secret                publicKeyEndpointUri
|                               |
xin token từ Keycloak         xác thực token User
|                               |
Order -> Payment             User -> Order


=> Đây chính là lý do một microservice thường vừa có cấu hình Client (để đi xin token), vừa có cấu hình Resource Server (để kiểm tra token nhận được).

Bạn đang hiểu gần đúng rồi, nhưng có một chỗ bị nhầm giữa "xác thực token" và "xin token mới".

Hãy đi theo luồng thực tế:

Trường hợp 1: User → Order Service
User
|
| Bearer User Token
v
Order Service


Order Service nhận request.

Bước 1: Kiểm tra có token không
Authorization: Bearer xxx.yyy.zzz


Nếu không có token:

401 Unauthorized

Bước 2: Xác thực token

Order Service cần biết:

Token này có thực sự do Keycloak cấp không?

Nó sẽ lấy Public Key của Keycloak (hoặc dùng public key đã cache trước đó):

Order Service
|
| lấy public key
v
Keycloak


Sau đó dùng public key để verify chữ ký JWT.

User Token
+
Public Key
↓
Verify Signature


Nếu hợp lệ:

=> Cho phép xử lý request


Lúc này:

Order Service = Resource Server

Sau khi vào được Order Service

Giả sử Order Service cần gọi:

Payment Service


Lúc này có 2 lựa chọn.

Cách 1: Chuyển tiếp token user
User
|
| User Token
v
Order Service
|
| User Token
v
Payment Service


Order Service KHÔNG xin token mới.

Nó chỉ gửi tiếp token cũ.

Payment Service sẽ tự verify token bằng public key giống hệt Order Service.

Payment Service
|
| verify token
v
Keycloak Public Key

Cách 2: Xin token mới bằng Client Credentials

Đây chính là đoạn bạn đang hỏi.

Order Service không dùng token của User nữa.

Nó tự xin token riêng:

Order Service
|
| clientId + secret
v
Keycloak


Ví dụ:

clientId=order-service
secret=123456


Keycloak kiểm tra:

Đúng là Order Service


rồi cấp:

Service Token


Sau đó:

Order Service
|
| Bearer Service Token
v
Payment Service


Payment Service lại verify token bằng public key như bình thường.

Chỗ bạn đang nhầm

Bạn viết:

"tại đây cũng làm tương tự nhưng thay vì đi xin mới thì nó gửi clientid và secret"

Thực tế phải là:

Nhận request
↓
Kiểm tra token
↓
Xử lý nghiệp vụ
↓
Nếu cần gọi service khác


Lúc đó có 2 khả năng:

Khả năng 1
Dùng lại token của User


Không cần clientId/secret.

Khả năng 2
Xin token mới


thì mới dùng:

clientId
secret


để gọi Keycloak.

Order Service
|
| clientId + secret
v
Keycloak
|
| access_token
v
Order Service

Sơ đồ đầy đủ
+-----------+
| Keycloak  |
+-----------+
^
|
Public Key
|
|
User Token            |
|                 |
v                 |
+---------------+     |
| Order Service |-----+
| ResourceSrv   |
+---------------+
|
| (A) Forward User Token
v
+----------------+
| PaymentService |
+----------------+

HOẶC

+---------------+
| Order Service |
+---------------+
|
| clientId + secret
v
+-----------+
| Keycloak  |
+-----------+
|
| Service Token
v
+----------------+
| PaymentService |
+----------------+


Tóm tắt ngắn nhất:

public key dùng để kiểm tra token.
clientId + secret dùng để xin token mới.
Resource Server = nhận request và verify token.
OAuth Client = dùng clientId/secret để xin token từ Keycloak.








Dưới đây là sơ đồ tổng quát mô tả tất cả các trường hợp xử lý token trong kiến trúc microservice OAuth2 mà bạn quan tâm. Sơ đồ sẽ thể hiện cả hai vai trò của một service: **Resource Server** (xác minh token đến) và **Client** (tự xin token mới).

---

## 🔷 Sơ đồ toàn cảnh (kèm chú thích)

```
                       ┌─────────────────────────────────────────────────┐
                       │          AUTHORIZATION SERVER (UAA)             │
                       │                                                 │
                       │  ┌───────────────┐   ┌───────────────────────┐  │
                       │  │ Token Endpoint│   │ Public Key Endpoint   │  │
                       │  │ (cấp token)   │   │ (phân phối public key)│  │
                       │  └───────┬───────┘   └───────────┬───────────┘  │
                       └──────────┼───────────────────────┼──────────────┘
                                  │                       │
         ┌────────────────────────┼───────────────────────┼───────────────────────┐
         │                        │ (3) Xin token mới      │ (1) Lấy public key   │
         │                        │     bằng clientId      │                      │
         │                        │     + secret            │                     │
         │                        │                        │                       │
         │                 ┌──────▼─────────┐              │                       │
         │                 │  OrderService  │              │                       │
         │                 │  (Resource     │◄─────────────┘                       │
         │                 │   Server       │                                      │
         │                 │   & Client)    │                                      │
         │                 └──────┬─────────┘                                      │
         │                        │                                                │
         │                        │ (2) Forward user token                         │
         │                        │     hoặc service token                         │
         │                        ▼                                                │
         │                 ┌──────────────────┐                                    │
         │                 │ InventoryService │◄───────────────────────────────────┘
         │                 │ (Resource Server)│   (1) Lấy public key để verify
         │                 └──────────────────┘
         │
         │
         ▼
┌────────────────────┐
│  Client (User/App) │
│  (Có sẵn token)    │
└────────┬───────────┘
         │ Gửi request + token
         ▼
┌──────────────────────────────┐
│  Gateway (Resource Server)   │◄─── (1) Lấy public key để verify
│  - Xác minh token            │
│  - Forward request + token   │
└──────────────┬───────────────┘
               │
               │ Gửi request + token
               ▼
         (Đến OrderService)
```

> **Chú thích các mũi tên số (1), (2), (3):**
> - **(1) Lấy public key**: Tất cả Resource Server (Gateway, OrderService, InventoryService) định kỳ tải public key từ Authorization Server để xác minh chữ ký của token JWT. Cấu hình từ `SignatureVerification` (publicKeyEndpointUri, ttl, refreshRateLimit).
> - **(2) Forward token**: OrderService có thể chuyển tiếp **nguyên token của user** (nhận từ Gateway) sang InventoryService. Cách này không cần clientId/secret.
> - **(3) Xin token mới**: OrderService **tự dùng clientId/secret** (từ `WebClientConfiguration`) để gọi Token Endpoint, lấy một **Service Account Token** riêng, rồi gửi token đó sang InventoryService.

---

## 🔷 Giải thích chi tiết từng trường hợp theo sơ đồ

### 🧩 1. Client (người dùng/mobile app) gửi request đến Gateway
- Client đã có sẵn access token (lấy từ Authorization Server trước đó thông qua login).
- Request kèm token được gửi đến **Gateway**, đóng vai trò Resource Server.
- Gateway sử dụng **public key** tải từ `publicKeyEndpointUri` để xác minh token:
    - Token hợp lệ → Gateway chuyển tiếp request + token xuống **OrderService**.

### 🧩 2. OrderService nhận request từ Gateway
- OrderService cũng là một Resource Server, phải kiểm tra token đến:
    - Lấy public key (có thể cache, tuân theo `ttl` và `publicKeyRefreshRateLimit`) để verify.
    - Token OK → thực thi logic nghiệp vụ (ví dụ: tạo đơn hàng).

### 🧩 3. OrderService cần gọi sang InventoryService
Có **hai cách** để xác thực khi gọi internal API:

#### 🔸 Cách A: Forward (truyền tiếp) token của user
- OrderService giữ nguyên token JWT của user và gán vào request gửi đến InventoryService.
- **Không cần dùng `clientId` hay `secret`** của OrderService.
- InventoryService (Resource Server) sẽ dùng public key để verify token đó, biết được user gốc là ai.
- Thường dùng khi cần duy trì ngữ cảnh người dùng xuyên suốt các service.

#### 🔸 Cách B: OrderService tự xin token cho chính mình (service-to-service)
- OrderService sử dụng thông tin **clientId** và **secret** (được cấu hình trong `WebClientConfiguration`) để gọi đến Token Endpoint của Authorization Server (client credentials grant).
- Authorization Server xác thực OrderService và trả về một **access token mới** – token này đại diện cho **chính OrderService**, không mang danh tính user.
- OrderService gửi token này sang InventoryService.
- InventoryService cũng verify token này bằng public key.
- Cách này phù hợp khi:
    - Hành động không cần biết user là ai (ví dụ: kiểm tra tồn kho nội bộ).
    - Muốn giới hạn quyền của OrderService khác với quyền của user.

### 🧩 4. InventoryService xử lý
- Dù nhận token từ cách A hay cách B, InventoryService luôn đóng vai trò **Resource Server**, chỉ cần public key để xác minh token.
- Không cần biết đến `clientId/secret` của OrderService hay của user.
- Sau khi verify thành công, InventoryService thực thi logic và trả kết quả.

---

## 🔷 Liên hệ với file `OAuth2Properties.java`

Cấu trúc của file này hoàn toàn phục vụ cho hai vai trò trên trong **cùng một service** (ví dụ OrderService):

| Phần cấu hình              | Vai trò                  | Sử dụng trong luồng             |
|----------------------------|--------------------------|----------------------------------|
| `SignatureVerification`    | **Resource Server**      | (1) Xác minh token đến (dùng public key endpoint, ttl, refresh rate). |
| `WebClientConfiguration`   | **Client**               | (3) Cách B – Khi service cần tự xin token mới (clientId, secret, session timeout, cookie domain). |

---

## ✅ Tổng kết

- **Resource Server luôn dùng public key để verify token** (Gateway, OrderService, InventoryService).
- **Client dùng clientId + secret để xin token** – áp dụng khi một service muốn gọi service khác với danh tính của chính mình (Cách B).
- Một service có thể vừa là Resource Server (nhận và verify token), vừa là Client (tự xin token) – toàn bộ cấu hình được quản lý tập trung trong `OAuth2Properties`.

Hy vọng sơ đồ và giải thích trên đã giúp bạn có cái nhìn toàn diện. Nếu cần làm rõ thêm bất kỳ nhánh nào, bạn cứ hỏi nhé!