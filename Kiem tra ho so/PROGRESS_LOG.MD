# SỔ THEO DÕI TIẾN ĐỘ ĐỒ ÁN TỐT NGHIỆP

## 1. Thông tin chung

| Hạng mục | Nội dung |
|---|---|
| Đề tài | Xây dựng hệ thống thương mại điện tử đồ gỗ nội thất trong nhà và ngoài trời WOODFURNI |
| Chuyên ngành | Công nghệ Thông tin |
| Người thực hiện | Lý Gia Huy |
| MSSV | 22110147 |
| Giảng viên hướng dẫn (GVHD) | Th.S Nguyễn Minh Đạo|
| Giảng viên phản biện (GVPB) | ⟨…⟩ |
| Thời gian thực hiện | Từ 17/9/2026 đến 21/12/2026 (15 tuần) |
| Định kỳ báo cáo | 2 tuần / lần (8 đợt) |
| Kênh báo cáo tuần | Trang Project của Khoa (nộp hàng tuần) |

## 2. Các Actor (Vai trò) của hệ thống

| Actor | Mô tả | Cần đăng nhập |
|---|---|---|
| **Guest** | Khách vãng lai, chưa đăng nhập | Không |
| **Customer** | Khách hàng đã đăng nhập bằng Gmail | Có (qua Gmail) |
| **Admin** | Quản trị viên hệ thống | Có |
| **Sales** | Nhân viên kinh doanh | Có |
| **WarehouseStaff** | Nhân viên kho | Có |

## 3. Phân quyền theo Actor

| Chức năng | Guest | Customer | Admin | Sales | WarehouseStaff |
|---|:---:|:---:|:---:|:---:|:---:|
| **Xem chi tiết sản phẩm** | ✅ | ✅ | ✅ | ✅ | ✅ |
| **Thêm vào giỏ hàng** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Đặt hàng / Mua hàng trực tuyến** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Thanh toán đơn hàng** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Xem thông tin hồ sơ cá nhân** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Cập nhật hồ sơ cá nhân** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Đổi mật khẩu** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Đánh giá sản phẩm (gửi)** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **Sửa / xóa đánh giá đã gửi** | ❌ | ✅ | ❌ | ❌ | ❌ |
| **CRUD sản phẩm** | ❌ | ❌ | ✅ | ❌ | ❌ |
| **CRUD danh mục** | ❌ | ❌ | ✅ | ❌ | ❌ |
| **CRUD khuyến mãi** (thêm / sửa / xóa / tắt mã) | ❌ | ❌ | ✅ | ❌ | ❌ |
| **Xem tồn kho + tăng/giảm tồn** | ❌ | ❌ | ✅ | ❌ | ✅ |
| **Xem / xóa chi tiết khách hàng** | ❌ | ❌ | ✅ | ❌ | ❌ |
| **Chuẩn bị đơn hàng** | ❌ | ❌ | ✅ | ❌ | ✅ |
| **Hoàn tất đơn hàng** | ❌ | ❌ | ✅ | ❌ | ✅ |
| **Thay đổi trạng thái đơn hàng** | ❌ | ❌ | ✅ | ✅ | ❌ |
| **Xem đánh giá sản phẩm** | ❌ | ✅ | ✅ | ❌ | ❌ |
| **Xem Dashboard** | ❌ | ❌ | ✅ | ✅ | ✅ |
| **Đặt chuyến xe cho đơn hàng** | ❌ | ❌ | ✅ | ❌ | ✅ |
| **In phiếu nhập kho / giảm tồn** | ❌ | ❌ | ✅ | ❌ | ✅ |
| **In phiếu giao hàng / biên nhận thanh toán** | ❌ | ❌ | ✅ | ✅ | ✅ |
| **Quản lý lý do tăng/giảm tồn + upload minh chứng** | ❌ | ❌ | ✅ | ❌ | ✅ |

## 4. Bảng theo dõi 8 đợt

| Đợt báo cáo | Thời gian | Nội dung đã hoàn thành | Vướng mắc gặp phải | Kế hoạch đợt tới | Ghi nhận thay đổi thiết kế | Xác nhận GVHD |
|---|---|---|---|---|---|---|
| **Đợt 1** | Tuần 1 – 2 | **Hoàn thành trang Web thương mại điện tử** với các chức năng: xem chi tiết sản phẩm, giỏ hàng, mua hàng, đặt hàng trực tuyến.<br/><br/>**Hệ thống đăng nhập qua Gmail** cho Customer (Guest không cần đăng nhập vẫn có thể xem sản phẩm).<br/><br/>**5 Actor**: Guest, Customer, Admin, Sales, WarehouseStaff.<br/><br/>**Admin** đã có các chức năng: (1) Xem báo cáo doanh thu ngày; (2) CRUD sản phẩm; (3) Hoàn tất đơn hàng; (4) CRUD danh mục; (5) Xem tồn kho + tăng/giảm tồn; (6) Chuẩn bị đơn hàng; (7) Xem / xóa chi tiết khách hàng; (8) CRUD khuyến mãi; (9) Xem đánh giá sản phẩm.<br/><br/>**Sales** đã có: (1) Xem Dashboard; (2) Thay đổi trạng thái đơn hàng.<br/><br/>**WarehouseStaff** đã có: (1) Xem Dashboard; (2) Chuẩn bị đơn hàng; (3) Xem tồn kho sản phẩm. |  | Tạo File AI LOG quá trình xây dựng hệ thống thương mại điện tử kinh doanh đồ gỗ nội thất | Phát triển thêm nhiều tính năng sau khi đã báo cáo với GVHD | ☐ |
| **Đợt 2** | Tuần 3 – 4 | • Viết file **nhật ký sử dụng AI** từ ngày **19/08/2026 – 01/10/2026** (vẫn còn một ít Prompt thiếu sót trong quá trình sử dụng, sẽ bổ sung ở đợt sau).<br/>• **Chỉnh sửa biên bản thu nhận** cho dễ nhìn hơn.<br/>• **Hoàn thành đổi mật khẩu** người dùng trong hồ sơ khách hàng.<br/>• Xem thông tin hồ sơ khách hàng.<br/>• Cập nhật thông tin hồ sơ khách hàng.<br/>• Hoàn tất **phân trang** cho sản phẩm.<br/>• **Gợi ý sản phẩm liên quan** khi xem chi tiết một sản phẩm.<br/>• **Sửa / xóa đánh giá** đã gửi.<br/>• Tạo **biểu đồ bán chạy top 10 sản phẩm**.<br/>• **Chỉnh sửa mã giảm giá** (thêm / sửa / xóa và **tắt mã khuyến mãi**).<br/>• Chỉnh sửa **Footer Website**.<br/>• Phát triển thêm: **đặt chuyến xe cho đơn hàng** (WarehouseStaff).<br/>• Phát triển thêm: **in phiếu nhập kho, giảm tồn kho và phiếu in lý do giảm tồn** (WarehouseStaff).<br/>• Phát triển: **thêm lý do tăng/giảm tồn kho + upload file minh chứng** từ các phiếu in (WarehouseStaff).<br/>• **Thêm ghi chú khi khách hàng đặt hàng**.<br/>• Hoàn tất **biểu đồ hoạt động** và trình bày nghiệp vụ của Website.<br/>• Chỉnh sửa biểu đồ cột doanh thu: trước chỉ xem được 12 tháng → **bây giờ xem được theo từng tháng và năm** (lọc theo tháng/năm cụ thể).<br/>• Phát triển tính năng **in phiếu khi bấm gửi đơn hàng qua Nhân viên kho**: phiếu giao hàng và phiếu biên nhận thanh toán. | Sau khi thêm đặt chuyến xe cho đơn hàng có một vài trường hợp thực tế khách hàng không nhận hàng hoặc chuyển ngày giao nên phải thay đổi trạn thái để phù hợp với thực tế | Chinh sửa lại các biểu đồ cột doanh thu và các sản phẩm liên quan phải trùng khớp với các đặc điểm liên quan các sản phẩm mà khách hàng đang theo dõi | Đã thay đổi thiết kế phù hợp hơn với các tran thươn mại điện tử kinh doanh hiện nay | ☐ |
| **Đợt 3** | Tuần 5 – 6 | **Báo cáo công việc tuần 5:**<br/>• Đã hoàn thành trang Web thương mại điện tử.<br/>• Có đầy đủ các chức năng xem chi tiết sản phẩm, giỏ hàng, mua hàng và đặt hàng trực tuyến.<br/>• Hệ thống đăng nhập qua gmail đã tạo đối với Customer và Guest thì không cần.<br/>• Các Actor bao gồm ( Guest, Customer, Admin, Sales, WarehouseStaff).<br/>• Admin có các chức năng như: xem báo cáo doanh thu ngày; thêm, sửa, xóa sản phẩm; hoàn tất đơn hàng; thêm, sửa, xóa danh mục; xem tồn kho sản phẩm và tăng giảm tồn kho; chuẩn bị đơn hàng; xem, xóa chi tiết khách hàng; thêm, sửa, xóa khuyến mãi; xem đánh giá sản phẩm.<br/>• Sales có các chức năng như: xem Dashboard; thay đổi trạng thái đơn hàng.<br/>• Warehouse Staff có các chức năng như: xem Dashboard; chuẩn bị đơn hàng; xem tồn kho sản phẩm.<br/>**Báo cáo công việc tuần 6:**<br/>• Phát triển thêm chức năng đặt chuyến xe cho đơn hàng.<br/>• Phát triển thêm chức năng in phiếu nhập kho, giảm tồn kho và các phiếu in lí do giảm tồn.<br/>• Phát triển chức năng thêm các lí do tăng, giảm tồn kho và upload file minh chứng từ các phiếu in.<br/>• Thêm ghi chú khi khách hàng đặt hàng.<br/>• Hoàn tất biểu đồ hoạt động và trình bày nghiệp vụ của Website.<br/>• Chỉnh sửa lại biểu đồ cột doanh thu ( trước đó chỉ xem được 12 tháng - bây giờ xem được từng tháng và năm ).<br/>• Phát triển tính năng in phiếu khi bấm gửi đơn hàng qua Nhân viên kho ( phiếu giao hàng và phiếu biên nhận thanh toán). | | | | ☐ |
| **Đợt 4** | Tuần 7 – 8 | **Báo cáo công việc tuần 7:**<br/>• Đã viết file nhật ký sử dụng AI ( từ ngày 19/8/2026 - 01/10/2026) nhưng vẫn còn một ít Prompt thiếu sót trong quá trình sử dụng.<br/>• Đã chỉnh sửa laijbieen bản thu nhận cho biên bản dễ nhìn.<br/>**Báo cáo tuần 8:**<br/>• Cập nhật thêm các lược đồ trong file SRS_SDD.MD.<br/>• Chỉnh sửa bản cam kết theo yêu cầu.<br/>• Chỉnh sửa báo cáo Word. | | | | ☐ |
| **Đợt 5** | Tuần 9 – 10 | **Báo cáo tuần 9:**<br/>• Hoàn chỉnh file SRS_SDD.MD.<br/>• Hoàn thành file Mục tiêu của đề tài.<br/>• Hoàn thành file Phạm vi thực hiện của đề tài.<br/>• Hoàn thành bảng phân công công việc theo từng thành viên.<br/>**Báo cáo tuần 10:**<br/>• Chỉnh sửa lại biểu đồ cột 12 tháng trong trang admin.<br/>• Hoàn thành file mục tiêu của đề tài.<br/>• Hoàn tất bảng cam kết sản phẩm.<br/>• Chỉnh sửa file phạm vi của đề tài. | | | | ☐ |
| **Đợt 6** | Tuần 11 – 12 | **Báo cáo tuần 11:**<br/>• Đã nộp mục phạm vi thực hiện đề tài ( Sửa lại file theo yêu cầu).<br/>**Báo cáo tuần 12:**<br/>• Chỉnh sửa lỗi ngày trong đơn hiển thị của trang khách hàng.<br/>• Chỉnh lỗi không thể tải file excel trong điều chỉnh tồn kho.<br/>• Làm các mục báo cáo và nội dung cần nộp. | | | | ☐ |
| **Đợt 7** | Tuần 13 – 14 | **Báo cáo tuần 13:**<br/>• Chỉnh sửa lại mục khách hàng ( hiện thị đúng số tiền khách hàng đã đặt).<br/>• Chỉnh sửa trạng thái đơn giao thất bại trong phần chuyến xe.<br/>• Chỉnh sửa phần hoãn giao bị lỗi hiển thị trong chuyến xe.<br/>• Chỉnh sửa lại nút Publish và Unpublish trong mục sản phẩm.<br/><br/>**Báo cáo tuần 14:**<br/>• Báo cáo trực tiếp với GVHD.<br/>• Ghi chú các chỉnh sửa theo yêu cầu của GVHD. | | | | ☐ |
| **Đợt 8** | Tuần 15 | **Báo cáo tuần 15:**<br/>• Chỉnh sửa nội dung đã báo cáo trực tiếp với GVHD bao gồm:<br/>  - Chỉnh sửa hệ thống tiếng anh thành tiếng việt.<br/>  - Bỏ ô chọn cả hai ở bộ lọc môi trường tìm kiếm sản phẩm.<br/>  - Đổi ô tick tôi đã đọc và đồng ý chính sách lên trên nút gửi mã xác nhận ở phần đăng ký.<br/>  - Bỏ chức năng không liên lạc được.<br/>  - Trong nút thanh toán thay đổi ô tick đọc và đồng ý chính sách thành tự động tick ô.<br/>  - Chỉnh sửa cột khách hàng. | | | | ☐ |

## 5. Bảng chỉ số theo dõi tổng hợp (KPI đồ án)

| Chỉ số | Mục tiêu | Đạt được đến Đợt 2 | Còn lại |
|---|---:|---:|---:|
| Số Actor đã đặc tả | 5 | 5 | 0 |
| Số chức năng Admin | 9 | 9 | 0 |
| Số chức năng Sales | 2 | 2 | 0 |
| Số chức năng WarehouseStaff | ≥ 7 (gồm mở rộng đợt 2) | 7 | 0 |
| Chức năng đặt chuyến xe | 1 | 1 | 0 |
| Chức năng in phiếu (nhập kho / giảm tồn / giao hàng / biên nhận) | 4 | 4 | 0 |
| Số loại phiếu in | ≥ 4 | 4 | 0 |
| Chức năng quản lý lý do tăng/giảm tồn | 1 | 1 | 0 |
| Số file nhật ký AI | 1 | 1 (còn thiếu 1 ít prompt) | Bổ sung ở đợt sau |
| Phân trang sản phẩm | Có | ✅ | 0 |
| Gợi ý sản phẩm liên quan | Có | ✅ | 0 |
| Sửa / xóa đánh giá | Có | ✅ | 0 |
| Biểu đồ bán chạy top 10 | Có | ✅ | 0 |
| Biểu đồ cột doanh thu theo tháng + năm | Có | ✅ (nâng cấp từ 12 tháng) | 0 |

## 6. Bảng theo dõi thay đổi thiết kế (Change Log)

| Phiên bản | Ngày | Đợt | Mô tả thay đổi | Lý do | Người yêu cầu | Trạng thái |
|---|---|---|---|---|---|---|
| v0.1 | ⟨…⟩ | Đợt 1 | **Mô hình đăng nhập**: chỉ Customer đăng nhập qua Gmail; Guest không cần | Đơn giản hóa quy trình mua hàng | GVHD | Đã duyệt |
| v0.2 | ⟨…⟩ | Đợt 1 | **Danh sách Actor**: Guest, Customer, Admin, Sales, WarehouseStaff (5 vai trò) | | GVHD | Đã duyệt |
| v0.3 | ⟨…⟩ | Đợt 1 | Phân tách rõ chức năng giữa Admin / Sales / WarehouseStaff (Admin CRUD, Sales thay đổi trạng thái, WarehouseStaff chuẩn bị đơn + tồn kho) | Tránh xung đột quyền | GVHD | Đã duyệt |
| v0.4 | ⟨…⟩ | Đợt 2 | **Mở rộng chức năng WarehouseStaff**: đặt chuyến xe, in phiếu (nhập kho / giảm tồn / giao hàng / biên nhận), quản lý lý do tăng/giảm tồn, upload minh chứng từ phiếu in | Phản ánh đúng quy trình kho thực tế | GVHD + Cơ sở thực tập | Đã duyệt |
| v0.5 | ⟨…⟩ | Đợt 2 | Biểu đồ cột doanh thu: nâng cấp từ 12 tháng cố định → **lọc theo tháng + năm** | Yêu cầu xem dữ liệu nhiều năm | GVHD | Đã duyệt |
| v0.6 | ⟨…⟩ | Đợt 2 | Cho phép **sửa / xóa đánh giá** của chính Customer | Khách hàng có nhu cầu chỉnh sửa sau khi đăng | Tự đề xuất | Đã duyệt |
| v0.7 | ⟨…⟩ | Đợt 2 | **Tắt mã khuyến mãi** (deactivate) thay vì xóa cứng | Giữ lịch sử đã phát hành | Tự đề xuất | Đã duyệt |
| v0.8 | ⟨…⟩ | Đợt 2 | **Ghi chú đơn hàng** (note) từ phía Customer | Giúp nhân viên chuẩn bị đơn chính xác | Tự đề xuất | Đã duyệt |
| v0.9 | ⟨…⟩ | Đợt 2 | **In phiếu giao hàng + biên nhận thanh toán** tự động khi bấm "Gửi đơn cho nhân viên kho" | Số hóa quy trình nghiệp vụ kho | Tự đề xuất | Đã duyệt |

## 7. Bảng theo dõi báo cáo tuần (nộp trên trang Project của Khoa)

| Tuần | Ngày nộp | Nội dung báo cáo tuần | File đính kèm | GVHD phản hồi |
|---|---|---|---|---|
| 1 | ⟨…⟩ | Khởi tạo dự án, xác định 5 Actor, đăng nhập Gmail | | ☐ |
| 2 | ⟨…⟩ | Hoàn thành các chức năng Customer (xem chi tiết, giỏ, đặt, mua) + phân quyền Admin/Sales/Warehouse || ☐ |
| 3 | ⟨…⟩ | Viết nhật ký AI, chỉnh biên bản thu nhận, đổi mật khẩu, xem/cập nhật hồ sơ | | ☐ |
| 4 | ⟨…⟩ | Phân trang sản phẩm, gợi ý liên quan, sửa/xóa đánh giá, biểu đồ top 10, mã giảm giá (tắt mã), footer, đặt chuyến xe, in phiếu, lý do tăng/giảm tồn + upload minh chứng, ghi chú đơn, biểu đồ hoạt động, nâng cấp biểu đồ doanh thu theo tháng/năm, in phiếu giao hàng + biên nhận | | ☐ |
| 5 | ⟨…⟩ | Hoàn chỉnh file SRS_SDD.MD; hoàn thành các file Mục tiêu, Phạm vi thực hiện và bảng phân công công việc theo thành viên | | ☐ |
| 6 | ⟨…⟩ | Chỉnh sửa biểu đồ cột 12 tháng trong trang admin; hoàn thành mục tiêu đề tài; hoàn tất bảng cam kết sản phẩm; chỉnh sửa file phạm vi đề tài | | ☐ |
| 7 | ⟨…⟩ | Chỉnh sửa mục khách hàng (hiển thị đúng số tiền đã đặt); chỉnh sửa trạng thái đơn giao thất bại và lỗi hiển thị hoãn giao trong chuyến xe; chỉnh sửa nút Publish/Unpublish trong mục sản phẩm | Báo cáo tuần 7.pdf | ☐ |
| 8 | ⟨…⟩ | Cập nhật thêm các lược đồ trong SRS_SDD.MD; chỉnh sửa bản cam kết theo yêu cầu; chỉnh sửa báo cáo Word | | ☐ |
| 9 | ⟨…⟩ | Hoàn chỉnh file SRS_SDD.MD; hoàn thành Mục tiêu đề tài, Phạm vi thực hiện đề tài và bảng phân công công việc theo từng thành viên | | ☐ |
| 10 | ⟨…⟩ | Chỉnh sửa lại biểu đồ cột 12 tháng trong trang admin; hoàn thành mục tiêu đề tài; hoàn tất bảng cam kết sản phẩm; chỉnh sửa file phạm vi đề tài | | ☐ |
| 11 | ⟨…⟩ | Nộp mục phạm vi thực hiện đề tài (sửa lại file theo yêu cầu) | | ☐ |
| 12 | ⟨…⟩ | Chỉnh sửa lỗi ngày hiển thị trong đơn hàng trang khách hàng; sửa lỗi không tải được file Excel trong điều chỉnh tồn kho; làm các mục báo cáo và nội dung cần nộp | | ☐ |
| 13 | ⟨…⟩ | Chỉnh sửa mục khách hàng (hiển thị đúng số tiền đã đặt); chỉnh sửa trạng thái đơn giao thất bại và lỗi hiển thị hoãn giao trong chuyến xe; chỉnh sửa nút Publish/Unpublish trong mục sản phẩm | | ☐ |
| 14 | ⟨…⟩ | Báo cáo trực tiếp với GVHD; ghi chú các chỉnh sửa theo yêu cầu của GVHD | | ☐ |
| 15 | ⟨…⟩ | Chỉnh sửa theo yêu cầu GVHD: đổi hệ thống tiếng Anh sang tiếng Việt; bỏ ô chọn "Cả hai" ở bộ lọc môi trường tìm kiếm sản phẩm; di chuyển ô tick "Tôi đã đọc và đồng ý chính sách" lên trên nút gửi mã xác nhận trong đăng ký; bỏ chức năng "Không liên lạc được"; tự động tick ô đồng ý chính sách trong nút thanh toán; chỉnh sửa cột khách hàng | | ☐ |

## 8. Lịch họp GVHD định kỳ

| Buổi | Tuần tương ứng | Ngày | Nội dung họp | Ghi nhận của GVHD | Chữ ký GVHD |
|---|---|---|---|---|---|
| 1 | Tuần 1 – 2 | 17/9/2026 - 24/9/2026 | Khảo sát, chốt đề tài, 5 Actor, đăng nhập Gmail; hoàn thành trang web TMĐT (xem chi tiết, giỏ hàng, đặt/mua hàng) và phân quyền Admin/Sales/Warehouse | | ☐ |
| 2 | Tuần 3 – 4 | 1/10/2026 - 9/10/2026 | Demo trang web + 3 nhóm quyền Admin/Sales/Warehouse; nghiệm thu nhật ký AI, hồ sơ khách hàng, đổi mật khẩu, phân trang, gợi ý, sửa/xóa đánh giá, khuyến mãi, biểu đồ top 10 và doanh thu theo tháng/năm, đặt chuyến xe, in phiếu, lý do tồn kho, ghi chú đơn | | ☐ |
| 3 | Tuần 5 – 6 | 15/10/2026 - 21/10/2026 | Báo cáo tuần 5–6: hoàn chỉnh SRS_SDD.MD, mục tiêu, phạm vi thực hiện, bảng phân công; chỉnh sửa biểu đồ cột doanh thu trên trang admin; hoàn tất bảng cam kết sản phẩm | | ☐ |
| 4 | Tuần 7 – 8 | 29/10/2026 - 6/11/2026 | Báo cáo tuần 7–8: cập nhật lược đồ trong SRS_SDD.MD; chỉnh sửa bản cam kết theo yêu cầu; chỉnh sửa báo cáo Word | | ☐ |
| 5 | Tuần 9 – 10 | 12/11/2026 - 20/11/2026 | Báo cáo tuần 9–10: hoàn chỉnh SRS_SDD.MD, mục tiêu, phạm vi đề tài; chỉnh sửa biểu đồ cột 12 tháng; hoàn tất bảng cam kết sản phẩm | | ☐ |
| 6 | Tuần 11 – 12 | 30/11/26 - 4/12/26 | Báo cáo tuần 11–12: nộp lại phạm vi thực hiện đề tài theo yêu cầu; sửa lỗi ngày hiển thị trong đơn, lỗi tải file Excel điều chỉnh tồn kho; hoàn thiện các mục báo cáo và nội dung nộp | | ☐ |
| 7 | Tuần 13 – 14 | 14/12/26 - 18/12/26 | Báo cáo tuần 13–14: chỉnh sửa mục khách hàng (số tiền đã đặt), trạng thái giao thất bại và hoãn giao trong chuyến xe, nút Publish/Unpublish; báo cáo trực tiếp với GVHD và ghi chú các chỉnh sửa theo yêu cầu | | ☐ |
| 8 | Tuần 15 | 21/12/26 | Báo cáo tuần 15: chỉnh sửa theo yêu cầu GVHD (đổi hệ thống sang tiếng Việt, bỏ ô "Cả hai" ở bộ lọc môi trường, di chuyển ô tick chính sách trong đăng ký, bỏ chức năng "Không liên lạc được", tự động tick ô đồng ý khi thanh toán, chỉnh sửa cột khách hàng) | | ☐ |

## 9. Xác nhận cuối cùng

| Hạng mục | Xác nhận |
|---|---|
| Người thực hiện cam kết nộp đúng hạn | ☐ |
| GVHD xác nhận đồ án đạt yêu cầu | ☐ |
| GVPB xác nhận có thể chấm bảo vệ | ☐ |