# BẢNG PHÂN CÔNG CÔNG VIỆC VÀ DANH MỤC TÁC VỤ

**Đề tài:** Xây dựng hệ thống thương mại điện tử đồ gỗ nội thất trong nhà và ngoài trời WOODFURNI
**Ngành chuyên ngành:** Công nghệ Thông tin
**Giảng viên hướng dẫn: Th.S Nguyễn Minh Đạo
**Người thực hiện:** Lý Gia Huy — MSSV: 22110147
---

| Mã CN | Tên mô-đun / Chức năng | Mô tả công việc | Thành viên thực hiện | Trọng số | Trạng thái |
|---|---|---|---|---|---|
| **CN01** | Khảo sát & phân tích yêu cầu | Thu thập 35 phiếu khảo sát, phỏng vấn 3 bên liên quan, xác định yêu cầu chức năng và phi chức năng, xây dựng chân dung người dùng mục tiêu | Lý Gia Huy | 100% | Hoàn thành |
| **CN02** | Thiết kế cơ sở dữ liệu | Thiết kế 12 collection MongoDB (users, products, categories, materials, inventories, carts, orders, payments, promotions, reviews, notifications, inventory_histories); khai báo chỉ mục (đơn vị, phức hợp) phục vụ truy vấn lọc sản phẩm | Lý Gia Huy | 100% | Hoàn thành |
| **CN03** | Thiết kế kiến trúc & khởi tạo dự án | Chọn kiến trúc Modular Monolith; khởi tạo monorepo gồm2 SPA React (Vite), Node.js Gateway, Spring Boot 3 + MongoDB; cấu hình Maven, npm, biến môi trường | Lý Gia Huy | 100% | Hoàn thành |
| **CN04** | Mô-đun Xác thực & Phân quyền (M01) | Đăng ký, đăng nhập, xác thực OTP, quên mật khẩu; cấp JWT access/refresh token; phân quyền 4 vai trò (CUSTOMER, SALES, WAREHOUSE, ADMIN) thực thi tại tầng API | Lý Gia Huy | 100% | Hoàn thành |
| **CN05** | Mô-đun Danh mục Sản phẩm (M02) | CRUD sản phẩm với thuộc tính đặc thù ngành đồ gỗ: loại gỗ, không gian (indoor/outdoor), phòng, kích thước, thời gian sản xuất; quản lý biến thể/SKU | Lý Gia Huy | 100% | Hoàn thành |
| **CN06** | Mô-đun Danh mục & Vật liệu (M03) | Quản lý cây danh mục phân cấp (Indoor → Room) và danh mục vật liệu gỗ (Oak, Walnut, Pine, Acacia, Teak) làm thuộc tính lọc | Lý Gia Huy | 100% | Hoàn thành |
| **CN07** | Mô-đun Tìm kiếm & Lọc (M04) | Tìm kiếm theo từ khóa kết hợp bộ lọc đa tiêu chí: môi trường, phòng, loại gỗ, khoảng giá; phân trang; tối ưu truy vấn bằng chỉ mục phức hợp | Lý Gia Huy | 100% | Hoàn thành |
| **CN08** | Gợi ý sản phẩm | Gợi ý sản phẩm theo quy tắc kết hợp `categoryId + woodType + environment + priceRange`, hiển thị trên trang chi tiết sản phẩm | Lý Gia Huy | 100% | Hoàn thành |
| **CN09** | Mô-đun Giỏ hàng (M05) | Giỏ hàng lưu trữ bền vững theo tài khoản, chụp giá tại thời điểm thêm, kiểm tra tồn kho trước khi thêm; cập nhật số lượng, xóa mục, tính tổng tiền | Lý Gia Huy | 100% | Hoàn thành |
| **CN10** | Mô-đun Đơn hàng (M06) | Luồng đặt hàng với máy trạng thái `PENDING → CONFIRMED → PROCESSING → SHIPPING → DELIVERED`, nhánh phụ `RESCHEDULED` và `CANCELLED`, `RETURNED`; lưu lịch sử chuyển trạng thái; cho phép khách hủy đơn và theo dõi vận đơn | Lý Gia Huy | 100% | Hoàn thành |
| **CN11** | Mô-đun Thanh toán | Xử lý thanh toán mô phỏng, sinh biên nhận thanh toán để in, đồng bộ trạng thái thanh toán với đơn hàng | Lý Gia Huy | 100% | Hoàn thành |
| **CN12** | Mô-đun Khuyến mãi (M08) | Quản lý voucher theo tỷ lệ phần trăm hoặc số tiền cố định, có đơn tối thiểu, mức giảm trần, giới hạn số lượt dùng; kiểm tra tính hợp lệ mã giảm giá | Lý Gia Huy | 100% | Hoàn thành |
| **CN13** | Mô-đun Đánh giá sản phẩm (M09) | Cho phép đánh giá sau khi đơn giao thành công; ràng buộc duy nhất theo người dùng – sản phẩm – đơn hàng; lưu trữ điểm đánh giá dạng denormalize; phê duyệt đánh giá | Lý Gia Huy | 100% | Hoàn thành |
| **CN14** | Quản trị khách hàng | Danh sách khách hàng, xem lịch sử mua hàng và tổng chi tiêu, quản lý thông tin tài khoản | Lý Gia Huy | 100% | Hoàn thành |
| **CN15** | Mô-đun Quản trị & Báo cáo (M10) | Dashboard tổng hợp chỉ số kinh doanh; báo cáo doanh thu theo môi trường (nội thất/ngoài trời) bằng pipeline tổng hợp MongoDB; quản lý khuyến mãi | Lý Gia Huy | 100% | Hoàn thành |
| **CN16** | **Mô-đun Tồn kho (M07) — mô-đun lõi** | Quản lý ba lượng tồn (`tồn thực tế − tồn đã giữ = tồn khả dụng`); thao tác **reserve / release / commit nguyên tử** chống bán vượt số lượng thực tế khi nhiều đơn đến đồng thời; ngưỡng cảnh báo tồn thấp cấu hình theo từng sản phẩm; đồng bộ trạng thái "Còn hàng / Hết hàng" | Lý Gia Huy | 100% | Hoàn thành |
| **CN17** | Điều chỉnh tồn kho & Chứng từ kho | Bắt buộc mã lý do thuộc bộ ngữ lý tinh chỉnh (7 mã: bán tại cửa hàng, nhập kho, hư hỏng, mất mát, trả lại, chênh lệch kiểm kê, thanh lý); **bắt buộc đính kèm file minh chứng Excel**; lưu lịch sử kiểm toán (lượng thay đổi, tồn trước/sau, người thực hiện, thời điểm, tệp minh chứng); sinh mẫu phiếu in Excel trống để in – điền – tải lên | Lý Gia Huy | 100% | Hoàn thành |
| **CN18** | Mô-đun Giao hàng & Chuyến xe | Gom nhóm đơn hàng thành chuyến xe theo tuyến; trạng thái giao từng đơn `PENDING → DELIVERED / RESCHEDULED / FAILED / UNREACHABLE`; kiểm soát lý do hoãn; tự động cập nhật trạng thái đơn hàng tương ứng; in phiếu giao | Lý Gia Huy | 100% | Hoàn thành |
| **CN19** | API Gateway & Thông báo thời gian thực | Node.js + Express làm cổng vào duy nhất cho REST và WebSocket; xác thực JWT dùng chung; phòng thông báo riêng cho quản trị viên và kho; đẩy thông báo trạng thái đơn, đơn mới, cảnh báo tồn thấp qua Socket.IO; giới hạn tần suất truy cập | Lý Gia Huy | 100% | Hoàn thành |
| **CN20** | Website khách hàng (Customer App) | Trang chủ, danh sách & chi tiết sản phẩm, bộ lọc ngành gỗ, tìm kiếm; giỏ hàng, thanh toán; tra cứu đơn hàng & theo dõi vận đơn; đánh giá sản phẩm; trang hồ sơ cá nhân; giao diện tiếng Việt, thiết kế responsive cho điện thoại | Lý Gia Huy | 100% | Hoàn thành |
| **CN21** | Trang quản trị (Admin Portal) | Bảng điều khiển; quản lý sản phẩm, danh mục, vật liệu; màn hình tồn kho & lịch sử điều chỉnh; trang chuẩn bị đơn; quản lý đơn hàng & in phiếu; quản lý khuyến mãi, khách hàng, phê duyệt đánh giá; màn hình quản lý chuyến xe; ẩn/hiện menu theo vai trò đăng nhập | Lý Gia Huy | 100% | Hoàn thành |
| **CN22** | Dữ liệu mẫu & Chỉ mục MongoDB | Xây dựng tập dữ liệu mẫu (5 danh mục, 5 vật liệu, 15 sản phẩm, 4 tài khoản demo theo vai trò, 3 đơn hàng ở các trạng thái khác nhau, voucher, đánh giá); script chạy được bằng cả `mongosh` lẫn Node.js | Lý Gia Huy | 100% | Hoàn thành |
| **CN23** | Đóng gói & Triển khai | Viết Dockerfile cho 4 dịch vụ; `docker-compose.yml` khởi động toàn bộ ngăn xếp; cấu hình Nginx cho SPA; script tự tạo chỉ mục khi khởi động MongoDB lần đầu; hướng dẫn cài đặt bằng một câu lệnh | Lý Gia Huy | 100% | Hoàn thành |
| **CN24** | Kiểm thử | Kiểm thử tự động backend bằng JUnit 5 + Mockito; kiểm thử giao diện bằng Vitest + Testing Library; kiểm thử tích hợp luồng nghiệp vụ (đặt hàng → giao hàng → đánh giá), kiểm thử nguyên tử tồn kho với nhiều phiên đồng thời | Lý Gia Huy | 100% | Hoàn thành |
| **CN25** | Tài liệu & Báo cáo | Viết tài liệu yêu cầu, thiết kế (UML, kiến trúc, CSDL), tài liệu API; xây dựng bộ Postman gồm 62 endpoint; viết báo cáo đồ án | Lý Gia Huy | 100% | Hoàn thành |

---

## Bảng tổng hợp khối lượng công việc

| Nhóm công việc | Các mã CN | Khối lượng |
|---|---|---|
| Khảo sát & thiết kế | CN01, CN02, CN03 | 100% |
| Phân hệ nghiệp vụ lõi | CN04 → CN15, CN18 | 100% |
| Tồn kho & chứng từ kho| CN16, CN17 | 100% |
| Hạ tầng & giao diện | CN19, CN20, CN21 | 100% |
| Kiểm thử, dữ liệu, triển khai, tài liệu | CN22, CN23, CN24, CN25 | 100% |

---

## Bảng tiến độ theo giai đoạn (bổ sung nếu trường yêu cầu)

| Giai đoạn | Nội dung | Các mã CN | Thời gian | Trạng thái |
|---|---|---|---|---|
| 1 | Khảo sát, phân tích yêu cầu, thiết kế | CN01, CN02, CN03 | 01/07/2026 đến 30/9/2026 | Hoàn thành |
| 2 | Nền tảng & xác thực | CN04, CN22 | 01/08/2026 - 17/9/2026 | Hoàn thành |
| 3 | Danh mục, tìm kiếm, giỏ hàng | CN05 → CN09 | 01/08/2026 - 17/9/2026 | Hoàn thành |
| 4 | Tồn kho & chứng từ kho | CN16, CN17 | 17/9/2026 đến 01/10/2026 | Hoàn thành |
| 5 | Đơn hàng, thanh toán, khuyến mãi, đánh giá | CN10 → CN14 | 01/08/2026 - 17/9/2026 | Hoàn thành |
| 6 | Giao hàng, gateway & thông báo thời gian thực | CN18, CN19 | 01/10/2026 đến 01/12/2026 | Hoàn thành |
| 7 | Giao diện khách hàng & trang quản trị | CN20, CN21 | 01/08/2026 đến 17/9/2026 | Hoàn thành |
| 8 | Báo cáo, triển khai, kiểm thử, tài liệu | CN15, CN23 → CN25 | 01/11/2026 đến 24/12/2026 | Hoàn thành |