# WOODFURNI — Nền tảng TMĐT đồ gỗ nội thất

> **WOODFURNI** là hệ thống thương mại điện tử kinh doanh đồ gỗ nội thất **trong nhà & ngoài trời**, phát triển bởi *Mộc Việt Furniture* — đồ án tốt nghiệp (KLTN) chuyên ngành Công nghệ Thông tin.
>
> **Trạng thái:** hoàn thiện · commit cuối `f1c391e` (21/12/2026) · 208 commit · modify theo mô hình **Modular Monolith**.

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Công nghệ sử dụng](#2-công-nghệ-sử-dụng)
3. [Cấu trúc thư mục](#3-cấu-trúc-thư-mục)
4. [Cách chạy](#4-cách-chạy)
5. [Dữ liệu mẫu & tài khoản demo](#5-dữ-liệu-mẫu--tài-khoản-demo)
6. [API & tài liệu](#6-api--tài-liệu)
7. [Biến môi trường](#7-biến-môi-trường)
8. [Phân quyền (RBAC)](#8-phân-quyền-rbac)
9. [Phân hệ nghiệp vụ](#9-phân-hệ-nghiệp-vụ)
10. [Test](#10-test)
11. [Triển khai (Render / Vercel)](#11-triển-khai-render--vercel)
12. [Tài liệu đồ án](#12-tài-liệu-đồ-án)

---

## 1. Tổng quan

Hệ thống mô phỏng một doanh nghiệp tự sản xuất & tự bán đồ gỗ, với 4 điểm nhấn nghiệp vụ:

| Tính năng | Mô tả |
|---|---|
| **Quản lý tồn kho 3 lượng** | Tồn thực tế − tồn đã giữ = tồn khả dụng; `reserve / release / commit` nguyên tử, chống bán vượt tồn |
| **Chứng từ kho** | 8 mẫu phiếu in Excel (nhập kho, xuất kho, hư hỏng, mất mát, trả lại, chênh lệch kiểm kê, thanh lý, mua tại cửa hàng) + bắt buộc file minh chứng (GridFS) khi điều chỉnh tồn |
| **Điều phối chuyến xe** | Gom đơn theo 3 loại xe (van nhỏ / tải nhẹ / tải trung), kiểm capacity 3 chiều, chọn tài xế + tối đa 2 lắp ráp, luồng giao lại / hoãn giao / giao thất bại |
| **Báo cáo & in chứng từ** | Dashboard doanh thu theo tháng/ngày (múi giờ VN), tỷ trọng trong nhà–ngoài trời, top sản phẩm; phiếu giao hàng & biên nhận thu tiền A4 |

### Kiến trúc

```
┌─────────────────────┐        ┌────────────────────────┐
│  Customer SPA       │        │      Admin SPA         │   React 18 + Vite
│  (localhost:8082)   │        │   (localhost:8083)     │
└──────────┬──────────┘        └───────────┬────────────┘
           │  /api/v1, /socket.io (nginx proxy)
           ▼
┌────────────────────────────────────────────────────────┐
│  Node.js Gateway  (localhost:3001 / container :3000)   │
│  Express · JWT verify · Socket.IO /realtime · proxy     │
└──────────┬─────────────────────────────────────────────┘
           │  REST (internal)
           ▼
┌────────────────────────────────────────────────────────┐
│  Spring Boot 3.2 · Java 17  (localhost:8080/api/v1)    │
│  18 feature modules · Spring Security + JWT             │
└──────────┬─────────────────────────────────────────────┘
           ▼
┌────────────────────────────────────────────────────────┐
│  MongoDB 7  (localhost:27017, db: woodfurni)           │
│  13 collections + GridFS bucket `fs` (file minh chứng) │
└────────────────────────────────────────────────────────┘
```

**Nguyên tắc thiết kế:** module backend tổ chức theo **feature package** (`auth/`, `catalog/`, `delivery/`…) chứ không gộp theo layer toàn cục. Browser chỉ trust **1 origin** — mọi REST/WS đều đi qua gateway; Swagger & internal endpoints là ngoại lệ gọi thẳng backend.

---

## 2. Công nghệ sử dụng

| Công nghệ | Phiên bản / Vai trò |
|---|---|
| **Java 17 + Spring Boot 3.2** | Backend modular monolith, Controller → Service → Repository |
| **Spring Security 6 + JWT (jjwt 0.12.5)** | RBAC với `@PreAuthorize`, access/refresh token |
| **Spring Data MongoDB** | Truy vấn, aggregation pipeline (`$lookup`, `$facet`, raw `Document`) |
| **MongoDB 7** | CSDL chính; GridFS lưu file minh chứng Excel |
| **Apache POI** | Sinh 8 mẫu phiếu Excel on-demand |
| **Node.js + Express + Socket.IO** | Gateway: proxy REST, JWT verify, realtime rooms |
| **React 18 + Vite** | 2 SPA độc lập (customer / admin), React Router, Recharts |
| **Vitest + Testing Library + MSW** | Test frontend |
| **JUnit 5 + Mockito + Flapdoodle** | Test backend (unit + integration) |
| **Docker Compose** | 6 service: mongo, mongo-express(debug), backend, gateway, 2 SPA |
| **Render + Vercel** | Deploy production: `render.yaml` + 2 `vercel.json` |

---

## 3. Cấu trúc thư mục

```
woodfurni/
├── backend/furniture-api/           # Spring Boot — 18 feature modules
│   └── src/main/java/com/woodfurni/
│       ├── auth/                    # User, OTP, profile, password reset
│       ├── security/                # JwtProvider, JwtAuthenticationFilter
│       ├── catalog/                 # product · category · material
│       ├── cart/ order/ payment/    # Giỏ hàng, đơn hàng, thanh toán mô phỏng
│       ├── promotion/ review/       # Mã khuyến mãi, đánh giá
│       ├── inventory/               # 3 lượng tồn, lịch sử, minh chứng GridFS, phiếu in
│       ├── delivery/                # Chuyến xe, reschedule, giao thất bại
│       ├── shipping/                # Khu vực & phí ship TP.HCM
│       ├── reporting/               # Dashboard & aggregation pipeline
│       ├── customeradmin/           # Quản lý khách hàng, tổng chi
│       ├── notification/ storage/ common/ config/ user/
│       └── resources/application.yml
├── frontend/
│   ├── customer-app/src/features/   # auth, catalog, cart, checkout, order, review, profile
│   └── admin-app/src/features/      # dashboard, order, warehouse, inventory, printslips,
│                                    # delivery, catalog, customer, promotion, report, review
├── gateway/node-gateway/src/        # app.js, middleware/, routes/, socket/
├── database/
│   ├── sample-data/                 # seed.js (mongosh) + seed.node.js
│   ├── indexes/                     # products.indexes.js (auto-apply lần đầu)
│   └── backup/
├── docker/
│   ├── docker-compose.yml  compose.ps1  *.Dockerfile
│   ├── nginx-frontend.conf           # /api/ , /socket.io/ → gateway
│   ├── mongo-entrypoint.sh  .env.example
├── docs/                            # ai-specs, api, diagrams, requirements, testing, thesis, uml
├── postman/WOODFURNI.postman_collection.json
├── render.yaml  RENDER_DEPLOY.md
├── Dockerfile                       # Multi-stage, đặt ở root cho Render
└── .gitignore  .dockerignore  .cursorrules
```

---

## 4. Cách chạy

### 4.1. Docker Compose (khuyến nghị)

```bash
git clone <repo-url> && cd woodfurni
cd docker
cp .env.example .env
# Bắt buộc: đặt JWT_SECRET (≥ 32 ký tự) và GATEWAY_INTERNAL_SECRET
# Generate: node -e "console.log(require('crypto').randomBytes(48).toString('base64'))"
cd ..
docker compose up --build
```

> **Windows / BuildKit lỗi `EOF`:** dùng wrapper `cd docker; .\compose.ps1 build; .\compose.ps1 up -d` (tự tắt BuildKit/Bake).

| Service | URL | Ghi chú |
|---|---|---|
| Customer SPA | http://localhost:8082 | React app (nginx proxy API) |
| Admin SPA | http://localhost:8083 | Đăng nhập bằng tài khoản staff |
| Node Gateway | http://localhost:3001 | Cổng REST + WebSocket duy nhất từ browser |
| Spring Boot | http://localhost:8080/api/v1 | Internal; Swagger tại `/swagger-ui.html` |
| MongoDB | localhost:27017 | Volume `mongo_data`, DB `woodfurni` |
| Mongo Express | http://localhost:8081 | `docker compose --profile debug up` |

### 4.2. Chạy local không Docker

```bash
# 1. MongoDB (hoặc mongod/local có sẵn)
docker run -d -p 27017:27017 --name woodfurni-mongo mongo:7

# 2. Backend
cd backend/furniture-api && mvn spring-boot:run        # :8080/api/v1

# 3. Gateway
cd gateway/node-gateway && npm install && npm run dev   # :3000
#   .env: JWT_SECRET & INTERNAL_SECRET phải GIỐNG backend

# 4. Customer app
cd frontend/customer-app && npm install && npm run dev  # :5173

# 5. Admin app
cd frontend/admin-app && npm install && npm run dev    # :5174
```

File `.env.local` của 2 frontend:

```
VITE_API_BASE_URL=http://localhost:3001/api/v1
VITE_SOCKET_URL=http://localhost:3001
VITE_WS_URL=http://localhost:3001
```

> Khi chạy trong Docker, `VITE_API_BASE_URL=/api/v1` (tương đối) — nginx trong mỗi SPA proxy `/api/` và `/socket.io/` sang gateway. Vite bake env lúc build, đổi URL phải rebuild.

---

## 5. Dữ liệu mẫu & tài khoản demo

Script `database/sample-data/` tạo: **5 categories · 5 materials · 15 products · 6 users · 3 orders · 3 payments · 2 promotions · 2 reviews · 3 notifications · 15 inventories** và các index tương ứng.

```bash
# Cách 1 — mongosh
mongosh "mongodb://localhost:27017/woodfurni" database/sample-data/seed.js

# Cách 2 — Node.js
cd database/sample-data && npm install && node seed.node.js

# Cách 3 — đang chạy docker compose
docker compose exec -T mongo mongosh woodfurni < database/sample-data/seed.js
```

> ⚠️ Script **xoá collection rồi insert lại** — không chạy trên production.

| Role | Email | Password | Dùng để test |
|---|---|---|---|
| `ADMIN` | `admin@woodfurni.vn` | `Admin@123` | Dashboard, CRUD mọi đối tượng, debug |
| `SALES` | `sales@woodfurni.vn` | `Sales@123` | Xử lý đơn, in phiếu giao hàng |
| `WAREHOUSE` | `warehouse@woodfurni.vn` | `Warehouse@123` | Tồn kho, phiếu in, chuyến xe |
| `CUSTOMER` | `customer1@woodfurni.vn` | `Customer1@123` | Đã có 1 đơn DELIVERED → test review |
| `CUSTOMER` | `customer2@woodfurni.vn` | `Customer2@123` | Đơn SHIPPING → test timeline |

Nhân viên `DRIVER` (3 tài xế) và `ASSEMBLER` (5 lắp ráp) được **seed tự động** bởi `DeliveryStaffInitializer` khi backend khởi động — mật khẩu mặc định mã hoá BCrypt.

Voucher demo: `WELCOME10` (giảm 10%, tối đa 2 triệu, đơn ≥ 5 triệu) · `SUMMER2TR` (giảm 2 triệu, đơn ≥ 20 triệu).

---

## 6. API & tài liệu

| Tài nguyên | Vị trí |
|---|---|
| Swagger UI | http://localhost:8080/api/v1/swagger-ui.html |
| Postman collection | `postman/WOODFURNI.postman_collection.json` — 11 folder / 62 endpoint, tự set token sau login |
| OpenAPI/spec thiết kế | `docs/ai-specs/WOODFURNI_AI_DEV_SPEC_1.md` |
| Bản export DB local | `../Kiem tra ho so/Thu muc Database/` (13 file JSON + `export_database.js`) |

**Base URL:** `http://localhost:3001/api/v1` (qua gateway) hoặc `http://localhost:8080/api/v1` (thẳng backend).

Các nhóm endpoint chính:

| Nhóm | Ví dụ |
|---|---|
| Auth | `POST /auth/register`, `/auth/login`, `/auth/refresh`, `PUT /auth/profile`, `/auth/change-password` |
| Catalog | `GET /products?keyword=&environment=&woodType=&minPrice=&page=`, `GET /products/{id}/related` |
| Order | `POST /orders`, `PATCH /orders/{id}/status`, `POST /orders/{id}/cancel`, filter `from`/`to` |
| Inventory | `GET /inventory/{productId}/history`, `POST /inventory/adjust`, upload/download evidence, `/print-slips/*` |
| Delivery | `/delivery/trips`, `/delivery/trips/preview`, `/delivery/trips/{id}/orders/{orderId}/{deliver\|unreachable\|reschedule\|fail}`, `/delivery/reschedule-orders` |
| Reporting | `/admin/dashboard/summary`, `/admin/dashboard/revenue-by-month`, `/admin/dashboard/top-products`, `/admin/dashboard/revenue-by-environment` |

> Endpoint `_debug/*` chỉ dùng để đối chiếu số liệu khi phát triển; đã tách controller riêng và bảo vệ bằng `@PreAuthorize`.

---

## 7. Biến môi trường

Tất cả nằm trong `docker/.env.example`. Copy thành `docker/.env` rồi chỉnh.

### Backend (`application.yml`)

| Biến | Mặc định | Mô tả |
|---|---|---|
| `MONGODB_URI` | `mongodb://localhost:27017/woodfurni` | Connection string |
| `MONGODB_DATABASE` | `woodfurni` | Tên DB |
| `JWT_SECRET` | (bắt buộc) | Key ký JWT — **≥ 32 ký tự**, HS512 |
| `JWT_ACCESS_EXPIRATION` | `3600000` | TTL access token (ms) |
| `JWT_REFRESH_EXPIRATION` | `604800000` | TTL refresh token (ms) |
| `GATEWAY_BASE_URL` | `http://localhost:3000` | URL gọi ngược thông báo realtime |
| `GATEWAY_INTERNAL_SECRET` | (bắt buộc) | Shared secret `/internal/notify/*` |
| `PORT` | `8080` | Port Render inject |

### Gateway (`gateway/node-gateway/.env`)

| Biến | Mặc định | Mô tả |
|---|---|---|
| `PORT` | `3000` | Port trong container (host map `3001`) |
| `JWT_SECRET` | (bắt buộc) | **Giống backend** |
| `INTERNAL_SECRET` | (bắt buộc) | **Giống backend** |
| `BACKEND_BASE_URL` | `http://backend:8080` | URL nội bộ |
| `CORS_ORIGINS` | `http://localhost:5173,...` | Whitelist, phân cách bằng dấu phẩy |

### Frontend

| Biến | Dev | Production (Vercel) |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:3001/api/v1` | `https://wood-furni.onrender.com/api/v1` |
| `VITE_SOCKET_URL` / `VITE_WS_URL` | `http://localhost:3001` | (để trống → cùng origin) |

---

## 8. Phân quyền (RBAC)

Enforce ở **backend** qua `@PreAuthorize` — ẩn nút FE chỉ là bổ trợ. Có 7 role:

| Role | Phạm vi |
|---|---|
| `CUSTOMER` | Tự đăng ký, mua hàng, giỏ hàng, review đơn đã giao, hồ sơ cá nhân |
| `SALES` | Xem/lọc đơn, cập nhật trạng thái, in phiếu giao & biên nhận, quản lý khách hàng |
| `WAREHOUSE` | Tồn kho, điều chỉnh + file minh chứng, phiếu in, chuẩn bị đơn, tạo/chạy chuyến xe |
| `CONTENT` | CRUD product/category/material, duyệt review |
| `ADMIN` | Toàn quyền: dashboard, promotion, hard-delete, debug/audit, mọi thao tác |
| `DRIVER` | Xem chuyến được giao, cập nhật kết quả giao từng đơn |
| `ASSEMBLER` | Đi kèm chuyến (tối đa 2 người/chuyến) |

| Chức năng | CUSTOMER | SALES | WAREHOUSE | CONTENT | ADMIN | DRIVER |
|---|:-:|:-:|:-:|:-:|:-:|:-:|
| Product GET / POST-PUT / DELETE | ✓ / ✗ / ✗ | ✓ / ✗ / ✗ | ✓ / ✗ / ✗ | ✓ / ✓ / ✗ | ✓ / ✓ / ✓ | ✗ |
| Cart | ✓ | ✗ | ✗ | ✗ | ✓ | ✗ |
| Order GET own / GET all / PATCH status | ✓ / ✗ / ✗ | ✗ / ✓ / ✓ | ✗ / ✗ / ✓ | ✗ / ✗ / ✗ | ✓ / ✓ / ✓ | ✗ / ✗ / ✗ |
| Inventory GET & adjust | ✗ | ✗ | ✓ | ✗ | ✓ | ✗ |
| Chuyến xe (create / start / cancel) | ✗ | ✓ | ✓ | ✗ | ✓ | ✗ |
| Cập nhật kết quả giao trên xe | ✗ | ✗ | ✓ | ✗ | ✓ | ✓ |
| Promotion CRUD / validate | ✗ / ✓ | ✗ / ✗ | ✗ / ✗ | ✗ / ✗ | ✓ / ✓ | ✗ |
| Review POST / duyệt | ✓ / ✗ | ✗ / ✗ | ✗ / ✗ | ✗ / ✓ | ✓ / ✓ | ✗ |
| Dashboard & reporting | ✗ | ✓ | ✓ | ✗ | ✓ | ✗ |

> Chính sách bảo mật, giao hàng & đổi trả được hiển thị tại 3 route `/chinh-sach-*`; checkbox "Tôi đồng ý" bắt buộc ở đăng ký & checkout.

---

## 9. Phân hệ nghiệp vụ

| Module | Chức năng chính |
|---|---|
| **Auth & User** | Đăng ký OTP qua Resend API, login JWT, refresh, quên mật khẩu, hồ sơ, đổi mật khẩu |
| **Catalog** | Product (SKU, woodType, environment INDOOR/OUTDOOR/BOTH, kích thước, giá, khuyến mãi), category, material |
| **Search & Filter** | Keyword (regex escaped + exact SKU), environment, room, material, khoảng giá, phân trang ở tầng DB, sản phẩm liên quan theo 3 bucket |
| **Cart & Checkout** | Giữ giá tại thời điểm thêm, checkbox chọn sản phẩm, validate tồn khả dụng, ghi chú khách hàng, chọn quận/phường TP.HCM |
| **Order & Payment** | State machine `PENDING → CONFIRMED → PROCESSING → SHIPPING → DELIVERED` + `CANCELLED / RESCHEDULED / RETURNED`; hoàn voucher khi huỷ; thanh toán mô phỏng |
| **Inventory** | 3 lượng tồn, `reserve/release/commit`, lịch sử biến động, 7+ lý do điều chỉnh, file minh chứng GridFS, 8 mẫu phiếu Excel |
| **Delivery** | 3 VehicleType, capacity 3 chiều (kg / m³ / cm), chọn tài xế + 2 lắp ráp, start/arrive/deliver/unreachable/reschedule/fail, giao lại, giao thất bại, recompute status |
| **Promotion** | PERCENTAGE / FIXED_AMOUNT, min order, cap, usage limit, parse `datetime-local` đúng múi giờ VN |
| **Review** | Chỉ khi đơn DELIVERED, unique user+product+order, khách tự sửa/xoá đánh giá của mình |
| **Reporting** | KPI, doanh thu theo tháng/ngày (Asia/Ho_Chi_Minh), cơ cấu đơn, top 10 bán chạy, tỷ trọng trong nhà/ngoài trời |
| **Printing** | Phiếu giao hàng A4 + biên nhận thu tiền (số tiền bằng chữ, 3 ô ký, QR chuyển khoản) |
| **Gateway & Realtime** | Proxy `/api/v1`, JWT verify chung, Socket.IO namespace `/realtime`, notify đơn mới / đổi trạng thái / low-stock |

### 13 MongoDB collections

`users` · `products` · `categories` · `materials` · `inventories` · `inventory_histories` · `carts` · `orders` · `payments` · `promotions` · `reviews` · `shippingdistances` · `notifications` · *(plus GridFS `fs.files` / `fs.chunks`)*

---

## 10. Test

```bash
# Backend — 14 test class (JUnit 5 + Mockito + Flapdoodle embedded Mongo)
cd backend/furniture-api && mvn test

# Frontend — Vitest + Testing Library + MSW
cd frontend/customer-app && npm test
cd frontend/admin-app && npm test

# Lint
cd frontend/<app> && npm run lint
```

Test chú trọng nhánh âm tính: sai role, sai trạng thái, hủy đơn hoàn voucher, filter ngày, validate tồn. Sau mỗi lần đổi constructor/service phải cập nhật mock (đã từng làm test không compile khi thêm repository vào `OrderService`).

---

## 11. Triển khai (Render / Vercel)

| Thành phần | Nền tảng | Cấu hình |
|---|---|---|
| Backend + Gateway | Render | `render.yaml` (service `furniture-api`, `wood-furni`), Dockerfile ở root, đọc `PORT` từ env |
| Customer SPA | Vercel | `frontend/customer-app/vercel.json` — SPA fallback, env production trỏ `https://wood-furni.onrender.com/api/v1` |
| Admin SPA | Vercel | `frontend/admin-app/vercel.json` — tương tự |
| MongoDB | MongoDB Atlas | `MONGODB_URI` inject vào backend (local dùng container `woodfurni-mongo`) |

Chi tiết từng bước: [`RENDER_DEPLOY.md`](RENDER_DEPLOY.md). Lưu ý Render Free Tier ngủ sau inactivity → lần gọi đầu có thể chậm; cấu hình auto-index tắt để boot nhanh.

---

## 12. Tài liệu đồ án

| File / thư mục | Nội dung |
|---|---|
| `docs/ai-specs/` | Spec phát triển 14 phase + prompt Cursor gốc |
| `docs/requirements/`, `docs/uml/`, `docs/diagrams/` | Use case, activity/class diagram (PlantUML) |
| `docs/api/`, `docs/testing/` | Đặc tả API, kế hoạch & case test |
| `docs/thesis/` | Báo cáo KLTN, khảo sát, cam kết sản phẩm |
| `../Kiem tra ho so/AI_LOG.md` | Nhật ký sử dụng AI (208 commit · 79 prompt sinh mã · cập nhật 21/12/2026) |
| `../Kiem tra ho so/` | SRS/S-DD, Progress log, UAT, test plan, bản export DB |

> **Nguyên tắc:** AI là trợ lý, sinh viên là tác giả. Mọi mã AI sinh đều phải đọc, đối chiếu schema, chạy test và deploy thử trước khi commit — xem checklist trong `AI_LOG.md`.

---

*WOODFURNI · Mộc Việt Furniture · KLTN 2026 · MSSV 22110147 — Lý Gia Huy*

