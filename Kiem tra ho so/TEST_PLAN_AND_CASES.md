# KIỂM THỬ THỰC TẾ — WOODFURNI
## I. KẾT QUẢ KIỂM THỬ THỰC TẾ THEO PROJECT

### 1. Phạm vi và cách chạy

| Hạng mục | Nội dung |
|---|---|
| Backend unit | `cd woodfurni/backend/furniture-api && mvn test -Dtest='*Test' -DexcludedGroups=integration` (JUnit 5 + Mockito, không cần Mongo) |
| Backend integration | `mvn test -Dtest='*IntegrationTest'` (`@SpringBootTest` + `@AutoConfigureMockMvc` + embedded MongoDB) |
| Frontend | `cd woodfurni/frontend/customer-app && npm test`; tương tự với `admin-app` (Vitest + React Testing Library + MSW) |
| Bằng chứng log | `woodfurni/backend/test-output.txt` (log cũ); lệnh `mvn test` và `npm test -- --run` chạy lại ngày 15/12/2026 |
| Tài liệu kế hoạch | `woodfurni/docs/testing/backend-test-plan.md`, `woodfurni/docs/testing/frontend-test-plan.md` |

### 2. Bảng kiểm thử thực tế

| Mã TC | Thuộc AC | Tầng | Tên kịch bản | Dữ liệu kiểm thử | Kết quả mong đợi | Tự động hóa | Trạng thái |
|---|---|---|---|---|---|---|---|
| TC-AUTH-03 | UC03 / AC2 | Unit | Login sai password | User tồn tại, `passwordEncoder.matches()` trả `false` | `ApiResponse.success = false`, message `"Email hoặc mật khẩu không đúng"`, không sinh token | JUnit 5 + Mockito — `AuthServiceTest#login_WrongPassword_ReturnsError` | Pass (log: `AuthServiceTest 6/6`) |
| TC-PROD-01 | UC11 / AC1 | Unit | Publish sản phẩm thiếu ảnh | Product `images = []`, đổi sang `ACTIVE` | Throw message chứa `"image"`, `productRepository.save()` không được gọi | JUnit 5 + Mockito — `ProductServiceTest#changeStatus_ActiveWithoutImages_Rejected` | Pass (log: `ProductServiceTest 5/5`) |
| TC-INV-01 | UC22 / AC1 | Unit | Reserve tồn khả dụng | `onHand = 10, reserved = 0`, qty = 2 | `findAndModify` tăng `quantityReserved` lên 2, không exception | JUnit 5 + Mockito — `InventoryServiceTest#reserve_AvailableStock_Succeeds` | Pass (log: `InventoryServiceTest 9/9`) |
| TC-INV-02 | UC22 / AC1 | Unit | Reserve vượt tồn kho | `available = 1`, qty = 3 | Throw `InsufficientStockException`, **không** gọi `findAndModify` (không sửa DB) | JUnit 5 + Mockito — `InventoryServiceTest#reserve_ExceedsAvailable_ThrowsAndNoModification` | Pass (cùng class trên) |
| TC-INV-03 | UC27 / AC1 | Unit | Release đúng số lượng | `reserved = 5`, qty = 2 | Update giảm `quantityReserved` đúng 2 | JUnit 5 + Mockito — `InventoryServiceTest#release_ValidAmount_Succeeds` | Pass (cùng class trên) |
| TC-PROMO-01 | UC21 / AC1 | Unit | Voucher hết hạn | `endDate < now` | `valid = false`, `discountAmount = 0`, message chứa `"hết hạn"` | JUnit 5 + Mockito — `PromotionServiceTest#validate_ExpiredVoucher_ReturnsInvalid` | Pass (log: `PromotionServiceTest 11/11`) |
| TC-PROMO-02 | UC21 / AC2 | Unit | Giảm % bị chặn bởi trần | PERCENTAGE 10%, `maxDiscount = 500k`, cart 10M | `discountAmount = 500.000đ` (không phải 1M) | JUnit 5 + Mockito — `PromotionServiceTest#validate_PercentageWithCap_RespectsMaxDiscount` | Pass (cùng class trên) |
| TC-ORDER-04 | UC26 / AC1 | Unit | Huỷ đơn CONFIRMED → release tồn | Đơn có 2 item (prod-A qty 2, prod-B qty 1) | Gọi `release(A,2)`, `release(B,1)`; **không** commit; lưu `CANCELLED`, `REFUNDED`, có statusHistory | JUnit 5 + Mockito — `OrderServiceUpdateStatusTest#updateStatus_ConfirmedToCancelled_ReleasesInventory` | Pass (log: `OrderServiceUpdateStatusTest 7/7`) |
| TC-ORDER-05 | UC32 / AC1 | Unit | Giao thành công → commit tồn | Đơn `SHIPPING` có item | Gọi `commit()` đúng qty từng item, **không** release | JUnit 5 + Mockito — `OrderServiceUpdateStatusTest#updateStatus_ShippingToDelivered_CommitsInventory` | Pass (cùng class trên) |
| TC-ORDER-CHECKOUT-06 | UC22 / AC1 | Unit | Giỏ rỗng khi checkout | `Cart.items = []`, `totalAmount = 0` | Throw `"Cart is empty. Add items before checkout."`, không gọi shipping/inventory | JUnit 5 + Mockito — `OrderServiceCheckoutTest#checkout_EmptyCart_ThrowsImmediately` | Pass |
| TC-ORDER-01 | UC22 / AC1 | Integration | Checkout sandbox card end-to-end | User CUSTOMER + address `addr-001`, product ACTIVE 500k, `onHand=10`, cart qty 2 | HTTP 200, `success=true`, status `CONFIRMED`, `PAID`; `reserved=2`, `onHand` vẫn 10; cart rỗng | MockMvc + embedded Mongo — `CheckoutFlowIntegrationTest#checkout_SandboxCard_Succeeds` | Pass |
| TC-ORDER-02 | UC22 / AC1 | Integration | Hết tồn kho khi checkout | `onHand=1`, cart qty 3 | HTTP 4xx; không có order; `onHand=1`, `reserved=0` (rollback) | MockMvc + embedded Mongo — `CheckoutFlowIntegrationTest#checkout_InsufficientStock_Rejected` | Pass |
| TC-RBAC-01 | — / AC1 | Integration | CUSTOMER vào dashboard | Role `CUSTOMER`, `GET /api/v1/admin/dashboard/summary` | HTTP 403 Forbidden | MockMvc + `@WithMockUser` — `RbacIntegrationTest#customer_DashboardEndpoint_Forbidden` | Pass |
| TC-RBAC-05 | — / AC2 | Integration | Anonymous vào endpoint bảo vệ | Không có authentication | HTTP 401 Unauthorized | MockMvc — `RbacIntegrationTest#anonymous_ProtectedEndpoint_Unauthorized` | Pass |
| TC-FE-FILTER-01a…h | UC08 / AC2 | Component | Lọc sản phẩm (category, environment, room, woodType, keyword, price, reset) | Chọn từng option theo bảng trong `frontend-test-plan.md` mục 3.2 | `onChange` trả payload đúng schema; reset gọi đúng 1 lần | Vitest + RTL + user-event — `FilterSidebar.test.jsx` | Pass — `npm test -- --run` customer-app 14/14 |
| TC-FE-CART-01 | UC15 / AC1 | Context | Thêm vào giỏ, state lấy từ server | MSW trả cart 1 item `p-100`, qty 2 | State khớp response, không tự tính giá ở FE | Vitest + MSW — `CartContext.test.jsx` | Pass — `npm test -- --run` customer-app 14/14 |
| TC-FE-AUTH-02b | UC04 / AC2 | Context | CUSTOMER bị chặn vào Admin Console | Backend trả 200 nhưng role CUSTOMER | Throw lỗi "không có quyền truy cập Admin Console", không lưu token | Vitest + MSW — `admin-app/.../AuthContext.test.jsx` | Pass — `npm test -- --run` admin-app 12/12 |
| TC-FE-ORDER-01.PENDING | — / AC1 | Page | Nút hành động theo state machine | Order status `PENDING` | Hiện "→ Đã xác nhận", "→ Đã huỷ" | Vitest + MSW + MemoryRouter — `OrderDetailPage.test.jsx` | Pass — `npm test -- --run` admin-app 12/12 |

### 3. Kết quả chạy kiểm thử lần xác nhận (15/12/2026)

Lệnh đã chạy:

```bash
cd woodfurni/backend/furniture-api && mvn test
cd woodfurni/frontend/customer-app && npm test -- --run
cd woodfurni/frontend/admin-app && npm test -- --run
```

| Bộ test | Kết quả |
|---|---|
| Backend (`mvn test`) | `Tests run: 141, Failures: 0, Errors: 0, Skipped: 0` — `BUILD SUCCESS` |
| `customer-app` (`npm test -- --run`) | 3 file, 14 test — **14 passed** |
| `admin-app` (`npm test -- --run`) | 2 file, 12 test — **12 passed** |

Các test class từng lỗi trong log cũ giờ đều pass:

| Test class | Trạng thái hiện tại |
|---|---|
| `OrderServiceCheckoutTest` (cả nested classes) | Pass — `Failures: 0, Errors: 0` |
| `CheckoutFlowIntegrationTest` | Pass |
| `RbacIntegrationTest` | `Tests run: 6, Failures: 0, Errors: 0` |
| `UserRepositoryTest`, `HealthControllerTest` | Pass |

---

## II. CÁC ĐIỂM ĐÃ ĐƯỢC SỬA ĐỂ ĐẠT PASS

1. **Embedded MongoDB:** đã bổ sung `src/test/resources/application.yml` khai báo `de.flapdoodle.mongodb.embedded.version` (mặc định 7.0.5; trên Windows dùng profile `windows-test-mongo` ghi đè 7.0.2 do Flapdoodle 4.11.0 không có package mapping cho 7.0.5). `HealthControllerTest` và `UserRepositoryTest` đã có `@ActiveProfiles("test")`. 14 error context cũ không còn.
2. **Rollback checkout:** `OrderService.rollbackReservations()` gọi `inventoryService.release(...)`; `OrderServiceCheckoutTest$OutOfStockTests` hiện `Tests run: 2, Failures: 0, Errors: 0`.
3. **PaymentStatus trong response:** `OrderService.toResponse()` map `SUCCESS → PAID`, `PENDING → UNPAID` trước khi trả `OrderResponse`, nên assertion `PAID/UNPAID` trong `OrderServiceCheckoutTest` pass.
4. **Frontend:** cả 2 app chạy `npm test -- --run` thành công (14/14 và 12/12). Cảnh báo `act(...)` và React Router future flag chỉ là warning, không làm test fail.

---

## III. KẾT LUẬN KIỂM THỬ
**Kết quả chạy**: backend **141 test Pass** (`BUILD SUCCESS`), `customer-app` **14/14 Pass**, `admin-app` **12/12 Pass**. Các kiểm thử từng lỗi trong log cũ đã được khắc phục.