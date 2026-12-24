# TMS — Hệ thống Quản lý Trung tâm Đào tạo

Full-stack: **Vue 3 + Element Plus** (FE) · **Spring Boot 2.4.5 / Java 8** (BE, nghiệp vụ nằm trong **Stored Procedure MySQL**) · **MySQL 8** · **MinIO** (file). Đóng gói **Docker Compose** + **CI/CD GitHub Actions**.

## Cấu trúc repo
```
TMS-System/
├─ backend/TMS_BE/           # Spring Boot (Controller→Service→DbContext→SP)
│  ├─ src/main/resources/db/ # 00_init.sql, 01_schema.sql, 02_procedures.sql (45 SP)
│  ├─ Dockerfile · README_RUN.md
├─ frontend/TMS_FE/          # Vue 3 + Vite + Element Plus (TypeScript)
│  ├─ src/{api,views,layout,router,stores,types}
│  ├─ Dockerfile · nginx.conf
├─ docker-compose.yml        # MySQL + Backend + Frontend + MinIO
├─ .env.example              # mật khẩu cho compose
└─ .github/workflows/ci.yml  # CI/CD
```

## Chạy nhanh bằng Docker (khuyến nghị)
Yêu cầu: Docker + Docker Compose.
```bash
cp .env.example .env            # chỉnh mật khẩu nếu muốn
docker compose up -d --build
```
- Frontend: http://localhost:8080
- Backend/Swagger: http://localhost:11080/swagger-ui/
- MinIO console: http://localhost:9001 (minioadmin/minioadmin)

MySQL tự nạp `00_init → 01_schema → 02_procedures` ở lần khởi tạo đầu (seed sẵn danh mục + địa giới).

## Chạy dev (không Docker)
**DB:** tạo DB + nạp SP (xem `backend/TMS_BE/README_RUN.md`).
**Backend:**
```bash
cd backend/TMS_BE && ./mvnw.cmd spring-boot:run     # cổng 11080
```
**Frontend:**
```bash
cd frontend/TMS_FE && npm install && npm run dev     # cổng 5173, proxy /api → 11080
```

## Trạng thái
| Phần | Trạng thái |
|------|-----------|
| Backend — 10 đối tượng (Controller+Service+SP) | ✅ Hoàn thiện, đã test end-to-end trên MySQL |
| Frontend — nền tảng (layout, router, API client, auth) | ✅ |
| Frontend — module Danh mục, Học viên | ✅ Có UID đầy đủ |
| Frontend — 8 module còn lại | ⏳ Placeholder, nhân theo khuôn 2 module trên |

## CI/CD (GitHub Actions — `.github/workflows/ci.yml`)
- **PR/push:** build Backend (Maven) + Frontend (vue-tsc/Vite).
- **Push `main`:** build & push Docker image lên **GHCR** (`ghcr.io/<owner>/tms-system-backend|frontend`).
- **Deploy (opt-in):** đặt biến repo `DEPLOY_ENABLED=true` + secrets `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_SSH_KEY`, `DEPLOY_PATH`.
  Job SSH vào server chạy `git pull && docker compose up -d --build`.

### Chuẩn bị server (một lần)
```bash
# Trên server: cài Docker, clone repo
git clone https://github.com/Casava2127/TMS-System.git && cd TMS-System
cp .env.example .env            # đổi mật khẩu production
docker compose up -d --build
```

## Bảo mật
Backend là **OAuth2 Resource Server + JWT**. Khi test, endpoint nghiệp vụ đang whitelist trong
`SecurityConfig` để khỏi cần token. **Production:** gỡ whitelist nghiệp vụ và cấu hình
`oauth2.oauth.publicKeyEndpointUri` trỏ tới Keycloak/UAA thật.
