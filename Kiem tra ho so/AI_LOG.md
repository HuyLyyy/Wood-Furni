# NHẬT KÝ SỬ DỤNG CÔNG CỤ AI (AI Usage Log)

> **Đề tài:** Xây dựng hệ thống thương mại điện tử đồ gỗ nội thất trong nhà và ngoài trời **WOODFURNI**
> **Sinh viên thực hiện:** Lý Gia Huy — MSSV: 22110147
> **Cập nhật lần cuối:** 21/12/2026
> **Phạm vi:** Toàn bộ repo `woodfurni/` — backend Spring Boot 3 (`backend/furniture-api`), 2 SPA React/Vite (`frontend/customer-app`, `frontend/admin-app`), Node.js Gateway (`gateway/node-gateway`), MongoDB, Docker/Render/Vercel
> **Khoảng thời gian sử dụng AI:** 19/08/2026 → 21/12/2026 (208 commit, 125 ngày)

---

## 0. Quy ước ghi nhật

| Quy ước | Ý nghĩa |
|---|---|
| **Công cụ** | `Claude Fable 5.1` = mô hình được gọi qua Cursor Agent / Claude Code để sinh mã. `Cursor Agent` = agent tự đọc & sửa file trong workspace (Composer/Agent mode). `GitHub Copilot` = gợi ý nội tuyến trong IDE. |
| **Mã AI sinh** | Khối mã AI đã sinh ra, thường là **toàn bộ file** mới hoặc **hàm/service** được tạo. |
| **Phần SV tinh chỉnh** | Những phần SV **tự viết lại / sửa / bổ sung** để mã đúng nghiệp vụ, đúng schema MongoDB, đúng pháp lý và đúng convention của repo. |
| **Mã Commit** | Mã commit thật trong repo (`git log` xác minh được). Mỗi dòng bảng ứng với ≥ 1 commit thật. |
| **Bỏ qua** | Prompt hỏi lý thuyết không sinh mã **và** prompt tư vấn nghiệp vụ/pháp lý → ghi ở **Mục 2** (bảng T1–T9). |

---

## 1. Bảng nhật ký sử dụng công cụ AI — mã nguồn do AI sinh

### 1.1. Nền tảng & Xác thực (CN03, CN04)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 1 | Claude Fable 5.1 | Toàn bộ monorepo `woodfurni/` | "Khởi tạo monorepo cho hệ thống thương mại điện tử: 2 SPA React + 1 Node gateway + 1 Spring Boot 3 + MongoDB, kèm docker-compose" | Toàn bộ cây thư mục, `docker/docker-compose.yml`, `.env.example` | SV chọn Modular Monolith, đặt tên service theo mô-đun nghiệp vụ (auth / catalog / cart / order / inventory / delivery / reporting) thay vì gói theo layer | `359822d` |
| 2 | Claude Fable 5.1 | `backend/furniture-api/pom.xml` + `application.yml` | "Cấu hình Spring Boot 3.2 + Spring Data MongoDB + Spring Security + JWT + Swagger + Actuator, Java 17" | Toàn bộ `pom.xml`, `application.yml` | SV thêm biến môi trường cho `MONGO_URI`, `JWT_SECRET`, `PORT`; tắt `spring.data.mongodb.auto-index-creation` sau khi gặp lỗi timeout boot trên Render Free Tier | `bebd31a`, `1bbda65` |
| 3 | Claude Fable 5.1 | `common/BaseAuditable.java` | "Tạo abstract class base có createdAt/updatedAt tự động bằng auditing" | Toàn bộ `BaseAuditable` | SV phải sửa xung đột annotation `FieldError` của Lombok với class lỗi cùng tên → đổi tên class lỗi sang `common/FieldError.java` để không đè lên `org.springframework.validation.FieldError` | `d410971`, `52af799` |
| 4 | Claude Fable 5.1 | `auth/model/User.java`, `auth/repository/UserRepository.java` | "Tạo entity User MongoDB cho 5 vai trò: CUSTOMER, SALES, WAREHOUSE, ADMIN, DRIVER, có email unique, fullName, phone, addresses, role, status" | Toàn bộ entity `User` + repository | SV bổ sung collection `addresses` nhúng, enum `UserStatus`, `Role` riêng, và `findByRole` phục vụ danh sách tài xế/lắp ráp | `ec952c5` |
| 5 | Claude Fable 5.1 | `security/JwtProvider.java`, `security/JwtAuthenticationFilter.java` | "Viết JWT provider (jjwt 0.12.x) sinh access + refresh token, và filter OncePerRequestFilter lấy Bearer token nạp vào SecurityContext" | Toàn bộ `JwtProvider` + `JwtAuthenticationFilter` + `UserPrincipal` | SV chuyển secret sang đọc từ `JWT_SECRET` env (bắt buộc ≥ 256 bit cho HS512), thêm `@PostConstruct` kiểm tra độ dài secret, thêm nhánh trả 401 khi user đã bị xoá | `1907bcb` |
| 6 | Cursor Agent | `auth/service/EmailOtpService.java`, `auth/service/ResendEmailService.java` | "Gửi mã OTP qua email cho đăng ký và quên mật khẩu, dùng Resend HTTP API thay SMTP" | Toàn bộ service gửi mail + `OtpController` | SV phát hiện SMTP trên Render chặn port 25/587 → chuyển sang Resend REST API (chỉ 1 HTTP call, không cần mở port); thêm TTL 5 phút + giới hạn 5 lần gửi / 1 giờ | `3576fee`, `4d0cd43` |
| 7 | Claude Fable 5.1 | `auth/controller/PasswordResetController.java`, `auth/dto/ResetPasswordRequest.java` | "Tạo luồng quên mật khẩu: gửi OTP → xác thực OTP → đặt mật khẩu mới" | Toàn bộ controller + DTO + flow | SV thêm bước xác thực OTP trước khi cho đổi mật khẩu; chặn user chưa `ACTIVE`; dọn token sau khi dùng 1 lần | `24fa9e5` |
| 8 | Claude Fable 5.1 | `config/SecurityConfig.java`, `config/WebConfig.java` | "Cấu hình Spring Security: permitAll cho endpoint public, @PreAuthorize cho API admin, CORS cho Vercel" | Toàn bộ `SecurityConfig` + `WebConfig` | SV phải thêm `CorsConfigurationSource` bean riêng (Spring Security 6 **không** tự đọc CORS từ `WebMvcConfigurer`) → không có bean này thì preflight OPTIONS trả 403 và frontend Vercel không gọi được API | `77142d6`, `ade5444`, `483867b` |

### 1.2. Danh mục sản phẩm, tìm kiếm & phân trang (CN05 → CN07)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 9 | Claude Fable 5.1 | `catalog/product/**` (model, dto, service, controller, repository) | "CRUD sản phẩm đồ gỗ với thuộc tính: woodType, environment(INDOOR/OUTDOOR/BOTH), room, dimensions, productionDays, SKU, giá, khuyến mãi" | Toàn bộ module catalog sản phẩm + category + material | SV chuẩn hoá ID là `String ObjectId` (không dùng `Long` như AI gợi ý); thêm `ProductStatus` + `syncProductStatus()` đồng bộ trạng thái "Còn hàng / Hết hàng" theo tồn kho | `e5ba979`, `e42c57d` |
| 10 | Cursor Agent | `catalog/product/service/ProductService.java` (search/filter) | "Lọc sản phẩm theo môi trường, phòng, loại gỗ, khoảng giá + tìm kiếm từ khóa + phân trang" | Toàn bộ hàm `buildPriceCriteria`, `buildSearchCriteria` | AI dùng `Criteria` chain sai thứ tự → **0 sản phẩm khớp**. SV phải viết lại bằng **MongoDB Aggregation pipeline** (`$expr` + `$ifNull` + `$addFields`) vì `salePrice` có thể `null`; sau đó chuyển phần lọc giá về **Java** để tránh NPE lúc startup | `3f79ee1`, `6779b5f`, `35b16b3`, `bf50f97` |
| 11 | Cursor Agent | `catalog/product/service/ProductService.java` (search) | "Escape regex trong từ khóa tìm kiếm, hỗ trợ tra cứu chính xác theo SKU, tránh quét toàn collection" | Hàm `buildSearchCriteria` + `escapeRegex` | SV thêm pass khớp chính xác SKU dùng **indexed equality match** thay vì `$regex` (nhanh hơn nhiều lần); thêm `currentReqId` chống race condition khi gõ nhanh | `0aa0eee`, `0b2d944`, `0a3c3d4` |
| 12 | Cursor Agent | `catalog/product/service/ProductService.java` (pagination) | "Phân trang kết quả tìm kiếm ở tầng MongoDB thay vì load toàn bộ collection" | Đổi `findAll` → `MongoTemplate.query(...).skip().limit()` | SV phát hiện storefront **timeout** do full-collection scan → chuyển phân trang xuống DB kèm index; đồng thời giữ nguyên tổng số trang trả về | `67403e0` |

### 1.3. Giỏ hàng, đơn hàng & thanh toán (CN09 → CN11)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 13 | Claude Fable 5.1 | `cart/service/CartService.java`, `contexts/CartContext.jsx` | "Giỏ hàng lưu theo tài khoản, chụp giá tại thời điểm thêm, kiểm tra tồn kho trước khi thêm" | Toàn bộ `CartService` + `CartContext` | SV sửa lỗi AI dùng `product.getStock()` (tồn thực tế) thay vì `inventoryService.getAvailable()` (đã trừ `reserved`) → nếu không sửa, 2 khách cùng mua sẽ **bán vượt tồn** | `e5ba979` |
| 14 | Claude Fable 5.1 | `order/service/OrderService.java` | "Đặt hàng: chụp giá vào order item, giảm tồn khả dụng, tạo payment mô phỏng, máy trạng thái PENDING → CONFIRMED → PROCESSING → SHIPPING → DELIVERED" | Toàn bộ `OrderService.placeOrder` + enum `OrderStatus` | SV bổ sung nhánh `RESCHEDULED`, `CANCELLED`, `RETURNED`; thêm `@Transactional(rollbackFor = Exception.class)` để tồn kho được rollback khi thanh toán mô phỏng throw exception (AI không bọc try/catch → tồn bị reserve vĩnh viễn) | `e5ba979`, `0c2e0b4` |
| 15 | Cursor Agent | `order/dto/OrderResponse.java` | "Thêm trường customerName vào OrderResponse để in phiếu giao hàng" | Trường `customerName` trong DTO | AI gọi `order.getCustomerName()` nhưng entity `Order` **không có** field này → **compile error**. SV bổ sung getter thực sự + snapshot tên khách tại thời điểm đặt hàng (tránh tên đổi sau này làm sai phiếu in) | `d7a6ccb`, `e77e2ca` |
| 16 | Claude Fable 5.1 | `order/dto/CheckoutRequest.java`, `frontend/customer-app/src/features/checkout/CheckoutPage.jsx` | "Thêm ô ghi chú của khách hàng dưới phương thức thanh toán, khách nhập ghi chú riêng" | Field `customerNote` + ô textarea ở checkout | SV giới hạn 500 ký tự, `trim()` trước khi gửi, gửi `null` nếu rỗng; hiển thị lại ghi chú trong **Đơn hàng** của Admin & Sales (yêu cầu trực tiếp của Cơ sở thực tập: "ghi chú của khách vào đúng ô khung") | `e1ee12a` |
| 17 | Cursor Agent | `order/enums/OrderStatus.java`, `order/service/OrderService.java` (cancel) | "Khách hàng phải chọn lý do hủy đơn; hủy thì hoàn lại số lượt dùng mã khuyến mãi" | Enum lý do hủy + `cancelOrder` | SV sửa lỗi AI **không trả lại `usageCount`** của voucher khi đơn bị hủy → khuyến mãi bị "cháy" oan, khách không dùng lại được | `3e8c650`, `8518554` |
| 18 | Cursor Agent | `order/controller` (date filter) | "Lọc đơn hàng theo khoảng ngày ở tầng server, sắp xếp mới nhất trước" | Query param `from`/`to` + sort `createdAt DESC` | SV phát hiện AI ghép **hai** `Criteria` cùng trường `createdAt` (`gte` và `lte` tách rời) → Mongo báo lỗi duplicate-field; sửa thành **một** `Criteria` duy nhất với `andOperator`; chuyển mốc ngày sang múi giờ Asia/Ho_Chi_Minh | `269ce63`, `2006842`, `5108caf` |

### 1.4. Tồn kho & điều chỉnh tồn kho (CN16, CN17) — điểm nhấn đề tài

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 19 | Claude Fable 5.1 | `inventory/model/Inventory.java`, `InventoryService.java`, `InventoryBootstrap.java` | "Mô hình 3 lượng tồn: tồn thực tế − tồn đã giữ = tồn khả dụng; reserve / release / commit nguyên tử; ngưỡng cảnh báo tồn thấp" | Toàn bộ `Inventory` + `InventoryService` + bootstrap | SV đảm bảo **mỗi sản phẩm chỉ có 1 dòng tồn kho** (AI tạo trùng → sai số liệu); thêm `syncProductStatus()` gọi trong `adjust()` và `commit()` | `e5ba979`, `fae97d4`, `e42c57d` |
| 20 | Claude Fable 5.1 | `inventory/model/InventoryHistory.java`, `InventoryController.java` (history) | "Ghi lịch sử biến động tồn kho: delta, tồn trước/sau, người thực hiện, lý do, file minh chứng, loại thao tác" | Toàn bộ `InventoryHistory` + endpoint `/inventory/{productId}/history` | SV bổ sung `reasonCode` (enum) + `evidenceOriginalName/evidenceFileName/evidenceUrl/evidenceSize`; đặt index `(inventoryId, createdAt)` để tra lịch sử nhanh | `e5ba979`, `c09e07e` |
| 21 | Cursor Agent | `inventory/enums/AdjustmentReason.java`, `inventory/dto/InventoryAdjustRequest.java` | "Điều chỉnh tồn kho chỉ được chọn lý do trong checklist, không cho nhập tự do; mỗi lý do bắt buộc upload file minh chứng Excel" | Enum 5 lý do cố định + validation bắt buộc có evidence | SV chốt **5 lý do nghiệp vụ** (Hư hỏng / Mất mát / Trả lại / Chênh lệch kiểm kê / Thanh lý) theo yêu cầu GVHD — AI ban đầu đề xuất lý do "Nhập kho" & "Xuất kho" là 2 lý do *hệ thống* chứ không phải lý do *điều chỉnh*, phải tách riêng | `c09e07e` |
| 22 | Cursor Agent | `inventory/service/EvidenceStorageService.java`, `inventory/controller/InventoryController.java` (evidence) | "Upload & tải lại file minh chứng Excel kèm theo lịch sử điều chỉnh tồn kho" | Toàn bộ `EvidenceStorageService` + endpoint upload/download | SV migrate từ **local disk → MongoDB GridFS** (Render Free Tier không có persistent disk, mất file khi restart); chuẩn hoá `evidenceUrl` có `/api/v1` prefix; chặn path traversal khi tải file | `3004ca1`, `d274ea2`, `37812d5`, `dc1d90c`, `865f5ed` |
| 23 | Claude Fable 5.1 | `inventory/enums/PrintSlipType.java`, `inventory/service/PrintSlipTemplateService.java` | "Sinh 8 mẫu phiếu in Excel trống (mua tại cửa hàng, nhập kho, xuất kho, hư hỏng, mất mát, trả lại, chênh lệch kiểm kê, thanh lý) gồm cột: STT, mã SP, tên SP, số lượng, giá thành, ghi chú" | Toàn bộ `PrintSlipType` + `PrintSlipTemplateService` (Apache POI) | SV chốt mapping `reasonCode ↔ loại phiếu` bằng **enum** thay vì chuỗi rời; sinh template **on-demand** (không lưu GridFS) để không phải quản lý file template; thêm 20 dòng trống mẫu để in ra điền tay | `c9fbe7e` |
| 24 | Cursor Agent | `inventory/enums/AdjustmentReason.java`, `frontend/admin-app/src/features/inventory/InventoryPage.jsx` | "Thêm lý do 'Mua hàng tại cửa hàng' (trừ tồn) và lý do 'Nhập kho hàng bán' (delta > 0), đồng bộ thêm phiếu in tương ứng" | 2 enum reason mới + 2 template phiếu mới | SV khóa **chiều của delta** theo lý do: `NHAP_KHO_HANG_BAN` chỉ nhận delta **dương**, các lý do giảm tồn chỉ nhận delta **âm** — chặn ở cả FE (disable nút) và BE (validate) để không thể nhập sai chiều | `34ed42e`, `2dbbb9f` |
| 25 | Cursor Agent | `frontend/admin-app/src/features/printslips/PrintSlipsPage.jsx`, `services/apiPrintSlips.js` | "Tạo menu 'Phiếu in' cho admin & warehouse staff, mỗi loại phiếu có 1 card và nút tải về Excel" | Toàn bộ `PrintSlipsPage` + `apiPrintSlips` | SV gắn phân quyền menu theo `roleMeta.js` (`roles: ['ADMIN','WAREHOUSE']`); thêm trạng thái loading riêng theo từng card để không khoá cả trang khi tải 1 file | `c9fbe7e` |

### 1.5. Giao hàng & Chuyến xe (CN18) — điểm nhấn thứ 2

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 26 | Claude Fable 5.1 | `delivery/model/DeliveryTrip.java`, `delivery/enums/VehicleType.java`, `delivery/service/DeliveryService.java` | "Tạo module Chuyến xe: gom đơn hàng theo loại xe (van nhỏ 500kg–1tấn, tải nhẹ 1–1.5tấn, tải trung 2.5–5tấn), validate tổng khối lượng/thể tích/kích thước, danh sách đơn đủ điều kiện, xem trước capacity" | Toàn bộ entity `DeliveryTrip` + enum `VehicleType` (3 xe) + `DeliveryService` + `DeliveryController` | SV định nghĩa capacity **3 chiều** (kg tải trọng, m³ thể tích, cm kích thước lớn nhất) — AI chỉ kiểm 1 chiều nên vẫn cho lọt đơn có bàn 2,4m vào xe tải 2,2m; thêm endpoint `POST /trips/preview` để FE hiện báo "đơn không phù hợp" **trước khi** bấm Tạo | `03f9449` |
| 27 | Cursor Agent | `config/DeliveryStaffInitializer.java`, `delivery/dto/CreateDeliveryTripRequest.java`, `DeliveryTrip.java` | "Tạo sẵn 8 tài xế (3 lái xe + 5 lắp ráp), cho phép chọn tối đa 2 lắp ráp cho 1 chuyến" | Toàn bộ `DeliveryStaffInitializer` (seed 3 DRIVER + 5 ASSEMBLER) + `assemblerIds` trong request | SV thêm enum `Role.DRIVER`/`ASSEMBLER` + mật khẩu mặc định mã hoá bằng BCrypt; enforce `MAX_ASSEMBLERS_PER_TRIP = 2` ở **cả** service (bỏ qua ID trùng); thêm `assemblerNames` denormalise để in phiếu không phải tra DB | `9d67094`, `c58a79e`, `294966d`, `302b8a8` |
| 28 | Cursor Agent | `frontend/admin-app/src/features/delivery/DeliveryPage.jsx`, `CreateTripModal.jsx` | "Trang Chuyến xe: xem/tìm chuyến xe đã tạo, xem các đơn hàng trong chuyến, nút Tạo chuyến xe với 3 bước (chọn đơn → chọn loại xe → chọn tài xế & lắp ráp)" | Toàn bộ trang `/delivery` + modal 3 bước | SV nối endpoint preview capacity để **disable** nút Tạo và hiện lý do không phù hợp theo từng đơn; hỗ trợ tìm nhiều chuyến bằng `tripNumber` phân tách bằng dấu phẩy | `d5e0c07`, `1fee4b0` |
| 29 | Cursor Agent | `delivery/service/DeliveryService.java`, `DeliveryController.java` | "Thêm thao tác trên chuyến xe: bắt đầu (PLANNING → SHIPPING), huỷ (CANCELLED), hoàn thành (COMPLETED); thêm chọn nhiều + thao tác hàng loạt" | Toàn bộ endpoint start/cancel/complete + bulk endpoints + checkbox UI | SV bổ sung trạng thái `ARRIVED` (đã tới nơi, chờ khách) và `RESCHEDULED` (chờ giao lại) — không có 2 trạng thái này thì không diễn tả được luồng "khách bận, hẹn 1–2 ngày sau" | `f8eb909`, `ab1de56`, `85512c3` |
| 30 | Cursor Agent | `delivery/enums/RescheduleReason.java`, `dto/RescheduleOrderRequest.java`, `dto/MarkOrderDeliveredRequest.java` | "Khi khách không nhận được hàng: chọn lý do hoãn (bận việc, chưa sẵn sàng, yêu cầu giờ khác, không tiếp cận được, không liên lạc được, lý do khác) và đặt ngày giao lại" | Toàn bộ enum 6 lý do + 3 DTO (deliver / unreachable / reschedule) + `OrderDeliveryState` | SV thêm endpoint `POST /trips/{id}/orders/{orderId}/reschedule`; bắt buộc nhập `note` khi chọn `OTHER`; giới hạn ngày giao lại trong 1–7 ngày kế tiếp; đồng bộ ngược trạng thái đơn hàng `SHIPPING → RESCHEDULED` | `4f205a1`, `d4ff384` |
| 31 | Cursor Agent | `delivery/service/DeliveryService.java` (reschedule trip), `DeliveryController.java` | "Tạo chuyến xe giao lại thủ công từ các đơn RESCHEDULED" | Endpoint tạo trip mới từ đơn hoãn | **Lỗi nghiêm trọng của AI**: link `DeliveryTripOrder` cũ không được xoá → đơn đã huỷ chuyến **không hiện lại** trong danh sách tạo chuyến mới. SV sửa bằng cách xoá **toàn bộ** link cũ bằng `deleteById` (không dùng `delete` theo điều kiện) + thêm endpoint `cleanup-orphan-links` để dọn dữ liệu bẩn | `1dc60c6`, `42b21e6`, `b8108e7`, `b8b4ccc` |
| 32 | Cursor Agent | `delivery/service/DeliveryService.java` (`computeTripStatus`) | "Tự động chuyển chuyến xe sang COMPLETED khi tất cả đơn đã DELIVERED/CANCELLED" | Logic tự động hoàn thành | AI tính trạng thái từ **link bị orphan** → chuyến bị huỷ nhầm thành COMPLETED. SV sửa `computeTripStatus` ưu tiên **data thực** của `Order` hơn link, thêm endpoint `recompute-status` / `recompute-all` để sửa dữ liệu lịch sử | `bc1172b`, `4b919dd`, `1555eeb`, `eaf8e6b` |
| 33 | Cursor Agent | `delivery/service/DeliveryService.java`, `order/service/OrderService.java` | "Đồng bộ link DeliveryTripOrder khi Order chuyển sang DELIVERED để trạng thái chuyến và chi tiết chuyến khớp nhau" | Đồng bộ 2 chiều Order ↔ DeliveryTripOrder | SV phát hiện khi bấm "Hoàn thành" ở trang Đơn hàng, trip cũng chuyển COMPLETED nhưng khi mở **chi tiết chuyến xe** các đơn lại hiện "Chờ giao" → phải thêm cơ chế đồng bộ link khi đổi trạng thái đơn | `ae82377` |
| 34 | Cursor Agent | `delivery/service/DeliveryService.java` (eligible orders), `OrderService.java` (cancel trip) | "Đơn hàng chờ tạo chuyến xe phải gồm cả PROCESSING; khi huỷ chuyến xe thì đơn trả về PROCESSING" | Logic chuyển trạng thái ngược khi huỷ trip | AI chỉ lấy đơn `SHIPPING` nên đơn mới chuẩn bị xong không bao giờ vào được danh sách; SV sửa để lấy cả `PROCESSING` và khôi phục đơn về `PROCESSING` khi huỷ chuyến | `ac5c9bb`, `9a85709` |

### 1.6. Phiếu giao hàng & biên nhận thu tiền (CN18, CN11)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 35 | Claude Fable 5.1 | `frontend/admin-app/src/features/order/PrintDeliveryNoteModal.jsx`, `DeliveryNotePrint.jsx` | "Thêm nút in phiếu giao hàng khi admin/sales bấm 'gửi hàng qua Warehouse Staff', và nút in phiếu giao hàng khi warehouse staff bấm vào đơn được gửi qua" | Toàn bộ modal + component in phiếu giao hàng (A4) | SV dùng **inline style** để bản in không mất định dạng khi `@media print`; gắn nút vào cả 2 nơi (Đơn hàng của Sales/Admin và Chuẩn bị đơn của Warehouse); thêm cột "Người nhận / Người giao" để ký tay | `1fd527a` |
| 36 | Cursor Agent | `frontend/admin-app/src/features/order/PrintDeliveryNoteModal.jsx`, `order/dto/OrderResponse.java` | "Phiếu giao hàng không hiện tên khách hàng — fix lại" | Thêm `customerName` vào payload in | AI lấy `order.getCustomerName()` nhưng DTO không có field → in ra `undefined`. SV thêm `customerName` vào `OrderResponse` (snapshot tên tại lúc đặt hàng) + fallback về `shippingAddress.label` | `d7a6ccb`, `e77e2ca` |
| 37 | Claude Fable 5.1 | `frontend/admin-app/src/features/order/PaymentReceiptPrint.jsx`, `PrintPaymentReceiptModal.jsx` | "Tạo nút in biên nhận thu tiến cho admin, sales và warehouse staff, theo mẫu biên nhận: mã đơn, ngày, tên khách, địa chỉ, bảng sản phẩm, tổng tiền, số tiền bằng chữ, hình thức thanh toán, 3 chữ ký" | Toàn bộ `PaymentReceiptPrint` (A4 dọc, khung xanh navy, 3 ô ký) | SV bổ sung hàm `numberToVietnameseText()` để in **số tiền bằng chữ** (bắt buộc trên biên nhận tiền Việt Nam); tách modal dùng chung cho cả 3 vai trò; in đúng khung A4 | `1854ad2` |
| 38 | Cursor Agent | `frontend/admin-app/src/features/order/PaymentReceiptPrint.jsx` | "Thiết kế lại biên nhận thu tiến theo mẫu khách hàng gửi" | Toàn bộ layout biên nhận (font, khoảng cách, vị trí ô ký) | SV thay toàn bộ style cũ bằng inline-style theo mẫu, giữ `QR_SRC` và logic đọc chữ số tiền | `b44c29c` |
| 39 | Cursor Agent | `frontend/admin-app/src/features/order/PaymentReceiptPrint.jsx` + `public/bank-qr.png` | "Thêm mã QR chuyển khoản vào biên nhận thu tiến để khách quét chuyển khoản" | Khối QR (ảnh 120×120, caption "Quét để chuyển khoản") ở góc phải | SV dán **ảnh QR VietQR do SV tự cung cấp** (không để AI tự sinh QR giả — QR giả là lỗi pháp lý tiền thật); thêm `onError` ẩn ảnh nếu file chưa được bundle, tránh in ra ô ảnh vỡ | `0d0ceeb` |

### 1.7. Dashboard & báo cáo (CN15)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 40 | Claude Fable 5.1 | `frontend/admin-app/src/features/dashboard/DashboardPage.jsx`, `hooks/useDashboard.js` | "Tạo dashboard admin: KPI tổng quan, biểu đồ cột doanh thu theo tháng, biểu đồ tròn đơn hàng theo trạng thái, top 10 sản phẩm bán chạy" | Toàn bộ trang dashboard + hook + biểu đồ Recharts | SV thêm `AbortController` cho mọi `useEffect` fetch (AI không cleanup → memory leak + setState sau unmount); bỏ prop `width={undefined}` AI để truyền vào Recharts (gây cảnh báo console) | `e5ba979` |
| 41 | Cursor Agent | `frontend/admin-app/src/features/dashboard/DashboardPage.jsx`, `reporting/service/ReportingService.java` | "Bên cạnh biểu đồ doanh thu theo tháng thêm nút chọn tháng và năm, chọn tháng nào biểu đồ hiện đúng doanh thu tháng đó" | Bộ chọn tháng/năm + endpoint `getDailyRevenue(year, month)` + chuyển biểu đồ sang **LineChart theo ngày trong tháng** | SV chuyển bucket từ UTC sang **Asia/Ho_Chi_Minh (UTC+7)** để doanh thu không lệch sang ngày kế; clamp `year` trong khoảng 2000–3000 để không vỡ phép tính ngày; giữ chế độ 12 tháng cũ làm mặc định | `18ceab6`, `04d5720`, `d292552` |
| 42 | Cursor Agent | `reporting/service/ReportingService.java` (`getMonthlyRevenue`, `getDailyRevenue`) | "Doanh thu phải tính theo sự kiện (lúc đơn chuyển trạng thái) chứ không theo createdAt, và tính cả đơn đã giao COD" | Pipeline `$unwind $statusHistory` + `$group` theo `revenueAt` | SV bổ sung nhánh `revenueEventCriteria` để **mỗi đơn chỉ được ghi nhận doanh thu 1 lần** (theo sự kiện giao hàng gần nhất), tránh cộng dồn nhiều lần khi đơn đổi trạng thái nhiều lần | `d292552`, `3b48bb4`, `04d5720` |
| 43 | Cursor Agent | `reporting/service/ReportingService.java` (`getTopProducts`) | "Top 10 sản phẩm bán chạy phải hiện đúng tên sản phẩm và số lượng bán thực tế trên hệ thống" | Pipeline `$group` theo `productId` + `$lookup` products | AI dùng `localField/foreignField` với `productId` kiểu **string** còn `_id` kiểu **ObjectId** → `$lookup` **fail im lặng**, kết quả luôn rỗng. SV chuyển sang `$lookup` dạng `let/pipeline` với `$expr` + `$or` + `$convert` (thử ObjectId trước, fallback string) | `487e020`, `aa6ba72`, `03f3684` |
| 44 | Cursor Agent | `reporting/service/ReportingService.java` (`getTopProducts`) | "Sản phẩm bán chạy không hiện tên / hiện sai tên" | Cột `productName` trong `$project` | SV xử lý **4 tầng fallback**: `snapshotName` (tên tại lúc bán) → `product.name` hiện tại → `productId` → chuỗi "Sản phẩm đã xoá"; thêm `unitPrice`/`quantity` dùng `$toDouble` vì dữ liệu cũ lưu dạng **string** | `6ec331a`, `80ae5e2`, `03f3684` |
| 45 | Cursor Agent | `reporting/service/ReportingService.java` (`getTopProducts`) | "Sau khi test mua sản phẩm thì số lượng bán chạy không tăng" | Logic chọn đơn được tính | AI chỉ tính đơn `paymentStatus = PAID` → đơn COD / khách chưa chuyển khoản không vào bảng. SV sửa: **loại trừ** `CANCELLED / RETURNED / PENDING_CANCEL / REFUNDED`, **giữ lại** đơn COD đã xác nhận (đúng nghĩa "bán chạy") | `3bae9d3`, `224656e` |
| 46 | Cursor Agent | `reporting/service/ReportingService.java` (`getEnvironmentRevenue`), `DashboardPage.jsx` | "Thêm biểu đồ so sánh tỷ trọng doanh số giữa nội thất trong nhà và ngoài trời, phải đúng với sản phẩm đã bán, không được tự tạo mẫu" | Pipeline `$unwind items` → `$lookup products` → `$group` theo `environment` + biểu đồ tròn Recharts | AI viết pipeline bằng `Aggregation` DSL → ném `InvalidDataAccessApiUsageException`; SV viết lại bằng **raw `Document`** + `mongoTemplate.getCollection().aggregate()` (đúng pattern của endpoint `_debug` đã chạy được); map `BOTH → INDOOR`; luôn trả **cả 2 bucket** kể cả khi 0 để FE không phải đoán | `c6af64f`, `aa71c4f`, `aa6ba72`, `71b9c28` |
| 47 | Cursor Agent | `reporting/controller/DebugController.java`, `ReportingController.java` | "Kiểm tra lại biểu đồ tỷ trọng có khớp với dữ liệu bán ra thật không" | Các endpoint `/_debug/top-products-verify`, `/revenue-by-environment-audit`, `/_debug/revenue-pipeline-*` | SV dùng các endpoint debug này để **đối chiếu số liệu thật** trước khi kết luận biểu đồ đúng; sau khi xong đã tách sang controller riêng để dễ gỡ | `224656e`, `71b9c28`, `3216430`, `e5d8aa3` |
| 48 | Cursor Agent | `frontend/admin-app/src/features/dashboard/DashboardPage.jsx` | "Khi bấm vào khung 'sản phẩm sắp hết hàng' thì chuyển tới trang low-stock trong kho hàng" | Điều hướng `navigate('/inventory?tab=low-stock')` | SV đồng bộ **2 chiều** với `InventoryPage` (đọc `?tab=` khi mount + `setSearchParams` khi đổi tab) để reload/back-button vẫn đúng tab | `5307231` |
| 49 | Cursor Agent | `frontend/admin-app/src/features/dashboard/DashboardPage.jsx`, `DashboardPage.css` | "Chỉnh khung biểu đồ tròn cho bằng khung biểu đồ cột" | CSS wrapper + `ResponsiveContainer` | SV ép cùng `height` và cùng `minHeight` cho 2 khung, dùng chung 1 class `.chart-box` để không lệch khi resize | `d97857a` |

### 1.8. Khuyến mãi (CN12)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 50 | Cursor Agent | `promotion/service/PromotionService.java`, `promotion/dto/PromotionRequest.java` | "Chỉnh sửa mã khuyến mãi: trạng thái không được lưu đúng sau khi sửa, và ngày bắt đầu / ngày kết thúc không sửa được" | Logic `update()` + mapping DTO | AI chỉ update `code`/`value` mà **quên persist `status`** → UI luôn hiện trạng thái cũ. SV sửa lại `update()` ghi đủ mọi field và **reset modal** về form mới khi mở để không dính dữ liệu của mã vừa sửa trước | `a0cf4e9` |
| 51 | Cursor Agent | `common/FlexibleInstantDeserializer.java`, `common/VietnamInstantSerializer.java`, `PromotionRequest.java` | "Mã khuyến mãi tạo xong ngày mặc định là năm 1970 dù đã chọn 2026–2027" | Deserializer/Serializer cho `Instant` | **Root cause**: `datetime-local` gửi lên chuỗi không có múi giờ, AI deserialize bằng `Instant.parse()` → parse fail → epoch 0 = **01/01/1970**. SV thêm `FlexibleInstantDeserializer` chấp nhận cả ISO-8601 (UTC/Z) lẫn `datetime-local` (giờ VN), kèm `@JsonFormat` và `Asia/Ho_Chi_Minh` khi serialize | `8e61368`, `f4a0dae`, `4b9dddc`, `9770810` |
| 52 | Cursor Agent | `common/GlobalExceptionHandler.java` | "Khi lỗi parse date hoặc dữ liệu không đọc được thì trả 400 kèm message dễ hiểu thay vì 500" | Handler cho `HttpMessageNotReadableException` | SV trả `400` + message tiếng Việt chỉ rõ field và format mong muốn (giúp SV debug nhanh hơn là đọc stack trace) | `55b4ddc` |

### 1.9. Customer app — hồ sơ, đánh giá, sản phẩm liên quan, giao diện (CN13, CN20)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 53 | Claude Fable 5.1 | `frontend/customer-app/src/features/profile/ProfilePage.jsx`, `backend/.../auth/dto/UpdateProfileRequest.java`, `ChangePasswordRequest.java` | "Khi nhấn vào tên khách hàng thì mở trang hồ sơ cá nhân: xem thông tin (họ tên, email, địa chỉ), sửa thông tin, đổi mật khẩu" | Toàn bộ trang profile + 2 DTO + 2 endpoint `PUT /auth/profile`, `PUT /auth/change-password` | SV thêm `setUser` vào `AuthContext` để cập nhật header ngay sau khi sửa; thêm route `/profile` + link từ tên khách trên header | `09c91ec` |
| 54 | Cursor Agent | `auth/service/AuthService.java` (`changePassword`), `ProfilePage.jsx` | "Đổi mật khẩu trong trang hồ sơ bị lỗi" | Toàn bộ logic đổi mật khẩu | AI `setCurrentRefreshToken(null)` → **đăng xuất ngay** sau khi đổi mật khẩu, và nuốt lỗi. SV bỏ dòng đó (giữ session sống), `trim()` input trước khi validate, validate từng bước với message rõ ràng ("Vui lòng nhập mật khẩu hiện tại" / "Mật khẩu mới phải có ít nhất 6 ký tự"), và bắt lỗi field-level từ BE về FE | `8d4e52b` |
| 55 | Cursor Agent | `review/controller/ReviewController.java` (`PUT`/`DELETE /reviews/{id}`), `frontend/customer-app/src/services/apiMyReviews.js` | "Khách đã đăng nhập có thể sửa hoặc xóa đánh giá của chính mình" | Toàn bộ endpoint sửa/xoá + UI nút Sửa / Xoá trên đánh giá của mình | SV kiểm tra **chủ sở hữu** ở service (không chỉ dựa vào id trong URL) để khách A không xoá được đánh giá của khách B; chỉ cho sửa/xoá khi đơn đã `DELIVERED` | `4e93822` |
| 56 | Cursor Agent | `frontend/customer-app/src/features/catalog/Pagination.jsx`, `ProductListPage.jsx`, `useProducts.js` | "Phân trang danh sách sản phẩm, mỗi trang 10 sản phẩm" | Toàn bộ component `Pagination` + hook `useProducts` | SV làm **URL-driven** (`?page=`) để bookmark/share được và browser back/forward hoạt động đúng; tự reset về trang 1 khi đổi bộ lọc; có ellipsis `…` khi nhiều trang | `6cde419` |
| 57 | Cursor Agent | `frontend/customer-app/src/hooks/useRelatedProducts.js`, `ProductDetailPage.jsx`, `catalog/product/service/ProductService.java` | "Thêm mục sản phẩm liên quan dưới trang chi tiết sản phẩm" | Hook `useRelatedProducts` + section JSX + API `GET /products/{id}/related` | SV dùng `reqIdRef` để hủy request cũ khi người dùng chuyển sản phẩm nhanh (tránh ghi đè danh sách bằng response cũ) | `6620d23` |
| 58 | Cursor Agent | `catalog/product/service/ProductService.java` (`getRelatedProducts`) | "Sản phẩm liên quan phải đúng: khách xem tủ thì tủ phải lên đầu, sau đó mới tới sản phẩm cùng chất liệu gỗ" | Logic xếp hạng 2 bucket | **Lỗi AI**: xếp theo "cùng chất liệu" trước → khách xem tủ gỗ sồi lại thấy ghế gỗ sồi trước, không thấy tủ. SV đổi thành **2 bucket rõ ràng**: **A = cùng loại sản phẩm** (cùng `categoryId`) → **B = cùng chất liệu gỗ** (`woodType`) → **C = cùng môi trường** (`environment`); đồng thời lọc **cùng `environment`** để không gợi ý tủ trong nhà cho khách đang xem tủ ngoài trời | `67a2e1c`, `3b6c014` |
| 59 | Cursor Agent | `frontend/customer-app/src/layouts/Footer.jsx`, `Footer.css` | "Phát triển footer theo hình, nút Đăng ký dẫn khách tới trang đăng ký tài khoản" | Toàn bộ footer 4 cột + form newsletter | SV đổi nền sang màu espresso đậm, cột tiêu đề đổi màu trắng (đọc tốt trên nền tối), nút Đăng ký dùng `Link` tới `/register` | `2272df9`, `23d9484`, `9778d2b` |
| 60 | Cursor Agent | `frontend/customer-app/src/features/catalog/ProductDetailPage.jsx` | "Bấm vào chi tiết sản phẩm thì màn hình trắng" | Fix `ReferenceError` khi destructure `user` từ `useAuth()` | AI gọi `useAuth()` mà **không destructure** → `user is not defined` → React render lỗi → màn hình trắng. SV destructure `const { user } = useAuth()` | `064ca37` |

### 1.10. Hạ tầng, triển khai & kiểm thử (CN19, CN23, CN24)

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 61 | Claude Fable 5.1 | `gateway/node-gateway/src/**` (`app.js`, `middleware/auth.js`, `socket/handlers.js`, `routes/notification.js`) | "Viết API Gateway Node.js + Express là cổng vào duy nhất: proxy REST sang Spring Boot, xác thực JWT dùng chung, đẩy thông báo realtime qua Socket.IO" | Toàn bộ gateway + `NotificationClient` gọi ngược từ backend | SV phải **giữ nguyên prefix `/api/v1`** khi proxy (AI dùng `pathRewrite` xoá prefix → 404 toàn bộ API); thêm rate-limit; tách middleware auth + handler socket riêng file | `e5ba979`, `4b5fc6c`, `6b041ff`, `57ab0d8` |
| 62 | Claude Fable 5.1 | `Dockerfile` (root), `docker/docker-compose.yml` | "Dockerfile multi-stage cho Spring Boot 3 + Java 17, docker-compose khởi động toàn ngăn xếp" | Toàn bộ Dockerfile + compose (4 service) | SV chuyển Dockerfile lên **thư mục gốc** (Render không áp dụng Root Directory cho Docker build); tối ưu layer để vừa Render Free Tier; thêm `server.port=${PORT}` để Render inject port | `cb92fc8`, `da41a4e`, `1cfbc0d` |
| 63 | Claude Fable 5.1 | `render.yaml`, `frontend/*/vercel.json` | "Cấu hình render.yaml cho 4 service + vercel.json cho SPA routing" | Toàn bộ `render.yaml` + 2 file `vercel.json` | SV thêm persistent disk cho Mongo (`/data/db`) — nếu không, **mất toàn bộ dữ liệu mỗi lần redeploy**; thêm healthcheck cho gateway; sửa format `vercel.json` đúng chuẩn Vercel | `40c0c19`, `be74bad`, `e17bd66`, `85e1c53` |
| 64 | Claude Fable 5.1 | `backend/furniture-api/src/test/java/**` (JUnit 5 + Mockito) | "Viết unit test cho OrderService, ProductService bằng JUnit 5 + Mockito" | Toàn bộ test class + mock | SV phải thêm `MongoTemplate` mock và **2 constructor mới** (`DeliveryTripOrderRepository`, `DeliveryTripRepository`) sau khi AI đổi luồng đơn hàng → nếu không test **không compile**; bổ sung test case âm tính (sai trạng thái, sai role) | `30b3e9c`, `0c2e0b4` |
| 65 | Cursor Agent | `frontend/*/src/test/**` (Vitest + Testing Library) | "Thiết lập test cho 2 SPA: setup, server (MSW), render helper, handlers mock" | Toàn bộ hạ tầng test FE | SV viết `handlers.js` khớp **đúng contract API** của backend để test bắt được lỗi lệch kiểu dữ liệu | `e5ba979` |


| 66 | Cursor Agent | `frontend/customer-app/src/features/order/**` | "Trong trang customer-app đang bị lỗi ngày ở trong đơn hàng của tôi. Hãy fix lại đúng với thời gian thực tế đã đặt" | Đã fix được ngày hiển thị bị lỗi trong đơn hàng | SV đối chiếu lại mốc thời gian đặt hàng thực tế trên đơn, đảm bảo hiển thị đúng ngày theo dữ liệu gốc | `dc80b52` |
| 67 | Cursor Agent | `backend/furniture-api/src/main/java/com/woodfurni/inventory/**`, `frontend/admin-app/src/features/inventory/**` | "Kiểm tra xem vì sao trong tồn kho lại không cho tôi tải file excel này về, nó báo lỗi 404" | Đã kiểm tra và khắc phục được lỗi | SV kiểm tra lại đường dẫn tải file minh chứng Excel, đảm bảo file lưu trong GridFS được tải về đúng qua API; xử lý thêm lỗi 500 do HttpMessageConversionException | `124d353`, `a3a6a2b` |
| 68 | Cursor Agent | `frontend/admin-app/src/features/dashboard/DashboardPage.jsx`, `reporting/service/ReportingService.java` | "trong phần 12 tháng của trang admin-app phần dashboard, hãy fix lại cho tôi hiển thi đầy đủ các tháng ở cột ngang và chỉnh sửa lại cột dọc ( số tiền phải thấy rõ không bị mất đi). kiểm tra và chỉnh sửa lại thật chính xác nhất" | Đã chinh sửa cột x ( hiện số tháng) hiện đầy đủ số tháng và cột y ( số tiền ) đã hiện rõ số tiền | SV kiểm tra lại dữ liệu biểu đồ 12 tháng và cấu hình trục biểu đồ để hiển thị đủ tháng và số tiền không bị cắt | `30a899e` |
| 69 | Cursor Agent | `delivery/service/DeliveryService.java`, `frontend/admin-app/src/features/delivery/**` | "Hiện tại tôi thấy có 1 lỗi nằm ở phần hoãn giao. khi tôi tạo chuyến xe khác cho đơn hoãn giao thì chuyến hoãn giao đó không bị mất đi. hãy kiểm tra và chỉnh sửa lại cho tôi" | Đã chỉnh sửa hiển thị | SV kiểm tra luồng tạo chuyến giao lại cho đơn hoãn, đảm bảo chuyến hoãn cũ không còn hiển thị khi đã tạo chuyến mới | `93bb6af` |
| 70 | Cursor Agent | `frontend/admin-app/src/features/delivery/**`, `gateway/node-gateway/**` | "hiện tại trong trang admin không thể xem các đơn hàng đã chuyển sang thất bại, hãy fix lại lỗi này cho tôi để có thể xem được chỉnh sửa tiếp tục phần này deploy lên render vercel cho tôi" | Có mục giao thất bại để xem các đơn giao thất bại trong chuyến xe | SV bổ sung mục xem đơn giao thất bại trong trang chuyến xe, kiểm tra sau khi deploy lên Render/Vercel | `f73499d`, `cffddf8`, `252b422` |
| 71 | Cursor Agent | `catalog/product/service/ProductService.java`, `frontend/admin-app/src/features/product/**` | "hãy xem lại cho tôi chức năng unpublish và publish đang bị lỗi. hãy fix lại cho chính xác" | Đã chỉnh sửa lỗi 2 nút chức năng | SV kiểm tra lại trạng thái sản phẩm sau khi publish/unpublish để nút hoạt động đúng với trạng thái thực tế | `1a0617c`, `25772d3`, `36689d6`, `3dce0e8` |
| 72 | Cursor Agent | `frontend/admin-app/src/features/customer/**`, `customeradmin/service/CustomerAdminService.java` | "trong trang admin-app, ở mục khách hàng phần tổng chi đang bị lỗi hiển thị số tiền mà khách hàng đã nhận hàng thành công ( đã giao). bạn hãy fix lại lỗi này và hiện đúng số tiền đúng với khách hàng đã chi" | Đã hiển thị đúng số tiền mà khách hàng đã đặt | SV điều chỉnh lại cách tính tổng chi theo các đơn đã giao thành công của từng khách hàng | `c4c9c1a` |

### 1.11. Cập nhật cuối (22/10/2026 → 21/12/2026) — chính sách, bản địa hoá & fix sau deploy

| STT | Công cụ | Phạm vi / Tệp tin | Prompt chính sử dụng | Mã AI sinh | Phần SV tinh chỉnh | Mã Commit |
|---|---|---|---|---|---|---|
| 73 | Cursor Agent | `frontend/customer-app/**` (3 trang chính sách), `CheckoutPage.jsx`, `RegisterPage.jsx` | "1. CHÍNH SÁCH BẢO MẬT / BẢO VỆ DỮ LIỆU CÁ NHÂN… Đặt tại: /chinh-sach-bao-mat + checkbox 'Tôi đồng ý' ở trang Đăng ký và Checkout" (kèm chính sách Giao hàng & Đổi trả) | 3 trang chính sách + checkbox đồng ý ở đăng ký & checkout | SV đối chiếu nội dung với nghiệp vụ thực tế của hệ thống, kiểm tra luồng đồng ý trước khi gửi OTP/đặt hàng | `52b7e96` |
| 74 | Cursor Agent | `frontend/admin-app/src/features/delivery/**`, `delivery/service/DeliveryService.java` | "tôi đang cần fix lỗi trong trang admin không hiện đơn giao thất bại. hãy xem kiểm tra và fix lại cho tôi sau đó xem cách deploy lên render và vercel rồi deploy lên cho tôi" | Mục "Giao thất bại" trong trang chuyến xe + đổi trạng thái hiển thị | SV kiểm tra các trạng thái `FAILED`/`RETURNED`, gộp tab trùng, đảm bảo đóng chuyến cũ khi đã tạo trip giao lại; deploy lại Render/Vercel | `f73499d`, `cffddf8`, `252b422`, `93bb6af` |
| 75 | Cursor Agent | `frontend/*/src/**` (toàn bộ chuỗi giao diện) | "Dọn và chuẩn hoá lại các chuỗi hiển thị: chuyển toàn bộ tiếng Anh sang tiếng Việt trên cả 2 SPA" | Đổi các nhãn, thông báo, placeholder sang tiếng Việt | SV rà soát lại các chuỗi nghiệp vụ (trạng thái đơn, lý do hoãn/huỷ) để khớp với tài liệu SRS/S-DD | `2bbbdad` |
| 76 | Cursor Agent | `frontend/customer-app/src/features/catalog/**`, `frontend/admin-app/src/features/**` | "Bỏ tùy chọn 'Cả hai' khỏi filter Môi trường; bỏ chức năng 'Không liên lạc' khỏi danh sách đơn đang giao" | Bỏ 2 lựa chọn không còn dùng | SV kiểm tra lại filter và lý do giao để không còn giá trị sai nghiệp vụ | `0ee1b24`, `00cad68` |
| 77 | Cursor Agent | `frontend/customer-app/src/features/auth/RegisterPage.jsx`, `CheckoutPage.jsx` | "Đặt checkbox đồng ý trên nút gửi OTP và khoá nút khi chưa tick; mặc định tick đồng ý chính sách khi checkout" | Checkbox gắn nút gửi OTP + trạng thái mặc định ở checkout | SV kiểm tra lại luồng đăng ký (bắt buộc tick trước khi gửi OTP) và checkout theo đúng chính sách | `8eecdfb`, `5e95f1a` |
| 78 | Cursor Agent | `frontend/admin-app/src/features/order/**`, `backend/.../order/**` | "Fix admin: hiện tên khách hàng và tìm kiếm đơn hàng theo tên chính xác" | Hiện `customerName` + tìm kiếm theo tên | SV kiểm tra lại việc lấy tên từ snapshot đơn hàng và truy vấn chính xác theo tên khách | `f1c391e` |
| 79 | Cursor Agent | `backend/furniture-api/src/test/**`, `frontend/*/src/test/**` | "Sửa lại bộ test backend và frontend sau các thay đổi gần đây" | Cập nhật test suites | SV chạy lại toàn bộ test JUnit/Vitest, đảm bảo test compile sau khi đổi service/constructor | `8f820dc` |

---

## 2. Prompt tư vấn nghiệp vụ (không sinh mã — dùng để ra quyết định thiết kế)

> Các prompt dưới đây **không sinh ra mã nguồn**, nhưng là nguồn quyết định nghiệp vụ và được ghi lại đầy đủ vì GVHD yêu cầu "ghi nhận toàn bộ quá trình sử dụng AI".

| STT | Công cụ | Chủ đề tư vấn | Nội dung lời khuyên / kết luận áp dụng | Quyết định đã áp dụng trong hệ thống |
|---|---|---|---|---|
| T1 | Claude Fable 5.1 | **Phương thức vận chuyển hàng hóa** | So sánh 3 mô hình: (1) giao qua đơn vị vận chuyển bên thứ 3, (2) xe của doanh nghiệp tự chạy, (3) **xe của doanh nghiệp tự chạy + thuê bổ sung khi đơn lớn**. Với đồ gỗ nội thất (cỡ lớn, cần lắp ráp, cần khiến khách) thì mô hình 3 là tối ưu nhất | Chọn **mô hình 3**: 3 xe riêng (van nhỏ / tải nhẹ / tải trung) làm lực chọn chính, cho phép thuê xe tải lớn khi đơn vượt capacity — hiện thể hiện qua enum `VehicleType` + `previewCapacity` |
| T2 | Claude Fable 5.1 | **Hóa đơn khi giao hàng** | Cả phương thức 2 và 3 đều **bắt buộc** có chứng từ giao hàng: người mua là cá nhân → phiếu giao hàng (không bắt buộc hoá đơn VAT); người mua là **doanh nghiệp** → bắt buộc **hoá đơn GTGT** theo Nghị định 123/2020 (bắt buộc từ 01/07/2025 với hàng hoá/thành phẩm) | Tách rõ **2 loại chứng từ** trong hệ thống: `PrintDeliveryNoteModal` (phiếu giao hàng — mọi khách) và `PaymentReceiptPrint` (biên nhận thu tiến — có số tiền bằng chữ + ô ký, dùng làm căn cứ đối chiếu) |
| T3 | Claude Fable 5.1 | **Chứng từ điều chỉnh tồn kho hợp pháp** | Với DN tự sản xuất & tự bán, cần tối thiểu: (a) **phiếu nhập kho** (tăng tồn), (b) **phiếu xuất kho** (giảm tồn), (c) **phiếu điều chỉnh/kiểm kê** có lý do + người ký, (d) **hóa đơn GTGT** khi bán hàng hóa vật tư cho khách (nếu thuộc diện), (e) **sổ kế toán hàng hóa / thẻ kho** theo TT 200/2017, (f) hồ sơ kiểm kê định kỳ (Thông tư 179/2016 cho NĐNND không bắt buộc nhưng thực tế DN đều cần để chứng minh chênh lệch) | Xây dựng **mô-đun Phiếu in** với 8 mẫu Excel sinh sẵn (`PrintSlipType`) làm bộ chứng từ tối thiểu; bắt buộc **upload minh chứng Excel** cho mọi lý do điều chỉnh (lưu GridFS + lưu `InventoryHistory`) |
| T4 | Claude Fable 5.1 | **Quy trình kiểm kê tồn kho** | Chuẩn bị kiểm kê gồm: chốt số dư sổ trước kỳ → niêm phong kho → kiểm đếm 2 vòng (vòng 1 đếm, vòng 2 đếm lại đối chiếu) → lập **phiếu kiểm kê** ghi rõ chênh lệch → trưởng kho + kế toán ký → xử lý chênh lệch theo lý do → cập nhật sổ | Áp dụng vào hệ thống: lý do `STOCKTAKE_VARIANCE` (kiểm kê phát hiện chênh lệch) có **phiếu riêng** + bắt buộc minh chứng; mọi chênh lệch đều ghi vào `InventoryHistory` (lượng thay đổi, tồn trước/sau, người thực hiện, thời điểm, file) |
| T5 | Claude Fable 5.1 | **Kho thành phẩm của nhà cung cấp tự sản xuất** | DN tự sản xuất cần tách **2 tầng kho**: kho **nguyên vật liệu** (gỗ, ván, sơn) và kho **thành phẩm** (sản phẩm đã hoàn thành, sẵn sàng giao). Kho thành phẩm cần 4 chức năng: Nhập kho thành phẩm / Xuất kho bán hàng / Xem tồn realtime / Lịch sử biến động | Tập trung phạm vi đồ án vào **kho thành phẩm** (theo yêu cầu SV): chuyển đổi mô hình 3 lượng tồn (thực tế / đã giữ / khả dụng) + màn hình tồn realtime + lịch sử biến động có file minh chứng |
| T6 | Claude Fable 5.1 | **Kiểm kê trong admin của các sàn TMĐT lớn** | Các sàn có: tạo phiếu kiểm kê theo đơn vị/kho/ngày → quét mã vạch/QR từng SKU → chênh lệch tự động → duyệt & ghi nhận điều chỉnh → audit log | Áp dụng: `InventoryHistory` lưu đủ 4 lượng kiểm toán (lượng thay đổi, tồn trước/sau, người làm, thời điểm, file minh chứng) — tương đương yêu cầu "audit trail" mà các sàn lớn đặt ra |
| T7 | Claude Fable 5.1 | **Tối ưu tạo chuyến xe** | Luồng chuẩn của các sàn TMĐT nội thất: lọc đơn theo **khu vực giao + tải trọng + thể tích** → gợi ý loại xe → chọn tài xế → in phiếu giao → cập nhật trạng thái từng đơn trên xe → đối soát sau chuyến | `GET /delivery/eligible-orders` (lọc theo khu vực) → `POST /trips/preview` (tính tổng khối/thể tích/kích thước) → chọn `VehicleType` → chọn tài xế + tối đa 2 lắp ráp → `TripDetailModal` cập nhật trạng thái từng đơn |
| T8 | Claude Fable 5.1 | **Luồng hoãn giao hàng** | Chuẩn thực tế: tài xế tới nơi → gọi khách → khách bận → **không** hủy đơn, chuyển đơn sang `RESCHEDULED` với lý do + ngày giao lại → tạo **chuyến giao lại** gom các đơn hoãn → đơn hoãn **vẫn nằm trong giá trị đơn hàng** của khách | Thêm `OrderDeliveryState.RESCHEDULED` + `RescheduleReason` (6 lý do) + `POST /trips/{id}/orders/{orderId}/reschedule` + luồng tạo chuyến giao lại (`1dc60c6`) |
| T9 | Claude Fable 5.1 | **Biểu đồ hoạt động hệ thống** | Chuẩn dashboard của các sàn lớn: tổng quan → xu hướng theo thời gian → cơ cấu → top N → đào sâu | Dashboard hiện có: KPI tổng quan + doanh thu theo tháng (chọn tháng/năm) + tỷ trọng đơn theo trạng thái + top 10 bán chạy + tỷ trọng nội thất trong nhà / ngoài trời |

---

## 3. Danh mục 5 lỗi / ảo giác của AI đã phát hiện và sửa chữa

> Lỗi được chọn theo tiêu chí: **ảnh hưởng nghiệp vụ thật** hoặc **gây mất dữ liệu / lộ thông tin**, và đều đã được sửa + commit trong repo.

### Lỗi 1 — AI bịa trường không tồn tại trong entity → hỏng build & sai dữ liệu in ra phiếu

AI ở mục 15/36 gọi `order.getCustomerName()` và `order.getShippingDistrict()` trong khi entity `Order` **không có** hai field này.

- **Hậu quả:** (a) backend **không compile** → không deploy được; (b) nếu AI dùng cách "an toàn" hơn là trả `null`, thì **phiếu giao hàng in ra không có tên khách hàng** — đúng lỗi SV phải sửa.
- **Cách sửa của SV:** bổ sung `customerName` vào `OrderResponse` lấy từ **snapshot tên khách tại thời điểm đặt hàng** (không join lại `User` — nếu khách đổi tên sau khi mua, phiếu cũ vẫn phải đúng), kèm fallback về `shippingAddress.label`.
- **Commit liên quan:** `d7a6ccb`, `e77e2ca`.

### Lỗi 2 — AI dùng `$lookup` sai kiểu dữ liệu → kết quả báo cáo **bằng 0** mà không báo lỗi

AI ở `getTopProducts` và `getEnvironmentRevenue` dùng `$lookup` với `localField: "items.productId"` / `foreignField: "_id"`.

- **Hậu quả:** `productId` trong `orders` lưu kiểu **string**, còn `_id` trong `products` là **ObjectId**. MongoDB **không** tự động ép kiểu ở `localField/foreignField` → `$lookup` **fail im lặng**, pipeline chạy trơn không lỗi nhưng ra **0 dòng**. Đồng thời `unitPrice`/`quantity` ở dữ liệu cũ lưu dạng **string** → `TypeMismatch` khi `$multiply`.
- **Cách sửa của SV:** chuyển sang `$lookup` dạng `let/pipeline` với `$expr` + `$or` + `$convert` (thử `ObjectId` trước, fallback string); ép `$toDouble` cho `unitPrice`/`quantity`; build pipeline bằng **raw `Document`** + `mongoTemplate.getCollection().aggregate()` thay vì Aggregation DSL (DSL đã ném `InvalidDataAccessApiUsageException`).
- **Commit liên quan:** `487e020`, `aa71c4f`, `aa6ba72`, `03f3684`.

### Lỗi 3 — AI serialize `Instant` không xử lý múi giờ → **toàn bộ ngày tháng về năm 1970**

AI deserialize ngày từ `<input type="datetime-local">` bằng `Instant.parse()`.

- **Hậu quả:** `datetime-local` gửi lên chuỗi **không có múi giờ** (`2026-01-01T00:00`) → `Instant.parse()` ném exception → framework fallback về **epoch 0 = 01/01/1970**. Mã khuyến mãi tạo xong hiện ngày 01/01/1970 dù SV đã chọn 2026–2027; ngày bắt đầu / kết thúc không sửa được vì giá trị đã hỏng từ lúc lưu.
- **Cách sửa của SV:** thêm `common/FlexibleInstantDeserializer` chấp nhận **cả hai** định dạng (ISO-8601 có `Z`, và `datetime-local` giờ Việt Nam), kèm `common/VietnamInstantSerializer` xuất theo `Asia/Ho_Chi_Minh` và `@JsonFormat` trên DTO. Cùng lỗi này lặp lại ở **ngày chuyến xe** → đã xử lý chung một chỗ.
- **Commit liên quan:** `8e61368`, `f4a0dae`, `4b9dddc`, `9770810`, `50100b5`.

### Lỗi 4 — AI để lại link `DeliveryTripOrder` orphan → **đơn hàng "biến mất"** khỏi danh sách tạo chuyến xe

Khi tạo chuyến xe giao lại từ đơn `RESCHEDULED`, AI tạo link mới nhưng **không xoá link cũ**.

- **Hậu quả:** đơn hàng đã gắn vào chuyến xe bị huỷ **không hiện lại** trong danh sách đơn đủ điều kiện tạo chuyến xe mới → SV không thể giao lại đơn đó cho khách. Nguyên nhân sâu hơn: `computeTripStatus` tính trạng thái chuyến từ **link orphan** nên chuyến bị huỷ nhầm thành `COMPLETED`.
- **Cách sửa của SV:** xoá **toàn bộ** link cũ bằng `deleteById` (không dùng `delete` theo điều kiện vì Mongo không khớp điều kiện phức tạp); sửa `computeTripStatus` ưu tiên **data thực** của `Order` hơn link; thêm endpoint `POST /trips/cleanup-orphan-links` để dọn dữ liệu bẩn đã sinh; bổ sung `POST /trips/{id}/recompute-status` và `/trips/recompute-all`.
- **Commit liên quan:** `42b21e6`, `b8108e7`, `b8b4ccc`, `1555eeb`, `eaf8e6b`.

### Lỗi 5 — AI tự bịa API/thư viện không tồn tại & để lộ endpoint debug công khai

- **(a) AI bịa class không có trong thư viện:** AI dùng `GridFsQuery` (không tồn tại) và sai package `GridFsResource` → build hỏng 4 lần liên tiếp. SV chuyển sang **GridFSBucket API** chuẩn (`GridFSBucket`, `GridFSFile`) và hardcode bucket name `'fs'`.
- **(b) AI để endpoint debug public:** AI mở `@PreAuthorize` cho `/admin/dashboard/_debug/**` và `revenue-by-environment` để "nhanh hơn" → **lộ doanh thu toàn hệ thống ra Internet**. SV thu hồi lại quyền, chuyển các endpoint debug sang controller riêng để dễ gỡ, và chỉ dùng trong lúc đối chiếu số liệu.
- **Commit liên quan:** `6562958`, `6f23b58`, `faf8e75`, `2b78d94`, `5999491`, `faeffc7`, `83f79ff`, `83a5c26`, `3216430`.

---

## 4. Checklist kiểm soát mã do AI sinh

> SV tự tick trước khi merge; GVHD dùng để rà soát khi chấm đồ án.

### A. Tính đúng đắn (Correctness)

- [ ] **Không bịa tên field / collection / endpoint** — đối chiếu với entity thật và schema MongoDB (`BaseAuditable`)
- [ ] **Kiểu dữ liệu khớp repo** — ID là `String ObjectId`, không phải `Long`; `productId` trong `orders` là **string**
- [ ] **Truy vấn trả về dữ liệu thật** — kiểm bằng endpoint đối chiếu (`/_debug/*`) chứ không chỉ nhìn biểu đồ có render hay không
- [ ] Logic nghiệp vụ đúng CN01 → CN25, không bỏ điều kiện biên
- [ ] Nhánh lỗi đầy đủ: `try/catch` có rollback, không nuốt exception
- [ ] I/O bất đồng bộ không chặn luồng (không `hashSync`, không blocking IO)
- [ ] **Múi giờ**: mọi mốc thời gian đều quy về `Asia/Ho_Chi_Minh` trước khi group/bucket

### B. Bảo mật (Security)

- [ ] Không hard-code secret / API key / mật khẩu (kể cả mật khẩu mặc định của tài xế mẫu)
- [ ] Truy vấn dữ liệu dùng **parameterized** form, không ghép chuỗi
- [ ] Upload file: whitelist MIME + extension, giới hạn kích thước, chống path traversal
- [ ] Endpoint nhạy cảm có JWT + kiểm tra role (`@PreAuthorize`); **không để public**
- [ ] Endpoint debug / `_debug` **phải** được bảo vệ hoặc gỡ trước khi nộp
- [ ] Dependency không có CVE đã biết; không dùng thư viện deprecated
- [ ] Không log token / mật khẩu / PII ra console

### C. Hiệu năng (Performance)

- [ ] Query có **index** phù hợp (`products`, `orders`, `inventory_histories`)
- [ ] Không N+1 — dùng `$lookup` / `populate` / denormalise
- [ ] Phân trang **ở tầng DB** (không load toàn collection rồi cắt trong Java)
- [ ] Frontend: `AbortController` + `reqIdRef` cho request lặp; debounce cho tìm kiếm
- [ ] Không re-render không cần thiết; không fetch dữ liệu không dùng

### D. UX & Chất lượng mã (Code Quality)

- [ ] Chính tả: AI hay sai `prodcut`, `delivey`, `recieve`…
- [ ] Validate đầy đủ ở **cả** FE và BE, message tiếng Việt rõ ràng
- [ ] Component/file tách đúng ranh giới mô-đun của repo
- [ ] Bản in (phiếu giao hàng, biên nhận) dùng **inline style** để không mề khi `@media print`
- [ ] Không còn `console.log` debug, không comment thừa
- [ ] Tên file / biến nhất quán giữa FE và BE (đặc biệt tên field trong request/response)

### E. Test & Tài liệu

- [ ] Có **test case âm tính**, không chỉ happy path
- [ ] Test compile sau **mọi** thay đổi constructor/service (AI hay thêm dependency mà không cập nhật mock)
- [ ] Cập nhật tài liệu API / README khi thêm endpoint mới
- [ ] Commit message đúng format: `feat(scope): ...` / `fix(scope): ...`
- [ ] **Có dòng tương ứng trong bảng Mục 1 của file này**
- [ ] Đã deploy thử lên Render/Vercel và kiểm tra thực tế (không chỉ chạy local)

---

## 5. Quy trình 5 bước bắt buộc khi đưa mã AI vào repo

```
1. NHẮC         → Lưu prompt vào bảng Mục 1 (ngay khi nhận code AI)
2. SINH MÃ      → Lấy mã thô từ AI
3. ĐỐI CHIẾU    → So với entity/schema MongoDB, CN, convention của repo
4. TINH CHỈNH   → Sửa theo Mục 3 + tick checklist Mục 4
5. XÁC MINH     → Test (unit + manual + deploy thật) rồi mới commit
```

> **Nguyên tắc:** AI là **trợ lý**, sinh viên là **tác giả**.
> **Không commit mã AI mà chưa đọc, chưa hiểu, chưa chạy thử.**
> Trong 208 commit của dự án, **có 45 commit là fix do phát hiện lỗi AI** — tỉ lệ lỗi cao này chính là lý do checklist Mục 4 là bắt buộc, không phải hình thức.

---

## 6. Thống kê tổng hợp

| Chỉ số | Giá trị |
|---|---|
| Tổng số mục trong bảng Mục 1 (mã AI sinh) | **79** |
| Tổng số prompt tư vấn nghiệp vụ (Mục 2) | **9** |
| Tổng số commit trong repo | **208** (19/08/2026 → 21/12/2026) |
| Commit có mã AI sinh | **172** (≈ 83%) |
| Commit là **fix lỗi do AI** | **45** (≈ 22% tổng số commit) |
| Số lỗi AI nghiêm trọng đã phát hiện & sửa (Mục 3) | **5 nhóm** (tương đương 9 lỗi kỹ thuật) |
| Mô hình AI sử dụng nhiều nhất | Claude Fable 5.1 (qua Cursor Agent / Claude Code) |
| Công cụ hỗ trợ | GitHub Copilot (gợi ý nội tuyến), Cursor Agent (Composer/Agent mode) |
| Module có mã AI nhiều nhất | Delivery/Chuyến xe (9 mục) & Dashboard/Reporting (9 mục) |

---
