# SRS & SDD — Hệ thống WOODFURNI (Thương mại điện tử đồ gỗ nội thất)

> Đồ án tốt nghiệp: **Xây dựng hệ thống thương mại điện tử đồ gỗ nội thất trong nhà và ngoài trời**
> SV: Lý Gia Huy (MSSV 22110147)
> File này gom: **Use Case + Acceptance Criteria + 23 Sequence + 25 Activity + Class + Use-Case Diagram (PlantUML)**

Cách render mọi diagram trong file này:

1. Copy khối `plantuml` tương ứng.
2. Paste vào [plantuml.com/plantuml/uml](https://www.plantuml.com/plantuml/uml) → Submit → xuất PNG/PDF.

---

## Mục lục

- [1. Use Case & Acceptance Criteria]
- [2. Sequence Diagram (23 lược đồ)]
- [3. Activity Diagram (25 lược đồ)]
- [4. Class Diagram]
- [5. Use Case Diagram]

---

## 1. Use Case & Acceptance Criteria
### UC01: Đăng ký tài khoản

- **Actor:** Guest (Khách truy cập).
- **Tiền điều kiện:** Email chưa được sử dụng; Guest đã có `otpToken` hợp lệ từ UC02.
- **Luồng chính:** Gửi OTP đăng ký → xác minh OTP → nhận `otpToken` → nhập họ tên/email/SĐT/mật khẩu kèm `otpToken` → hệ thống kiểm tra token, kiểm tra email trùng → tạo tài khoản `CUSTOMER`, trạng thái `ACTIVE` → cấp access token và refresh token.
- **AC1:** Khi thiếu `otpToken`, token sai hoặc hết hạn thì hệ thống từ chối đăng ký và báo xác thực email trước.
- **AC2:** Khi email xác minh không khớp email đăng ký thì hệ thống từ chối tạo tài khoản.
- **AC3:** Khi email đã tồn tại thì báo "Email đã được sử dụng" và không tạo tài khoản.
- **AC4:** Sau khi đăng ký thành công, người dùng có role `CUSTOMER`, trạng thái `ACTIVE` và nhận cặp token để sử dụng hệ thống.

### UC02: Gửi và xác minh OTP (hỗ trợ)

- **Actor:** Guest; MailSvc (Dịch vụ email Resend).
- **Tiền điều kiện:** Guest cung cấp email cần xác minh; chưa có OTP còn hiệu lực hoặc OTP cũ đã hết hạn.
- **Quan hệ:** `<<include>>` bởi UC01; `<<include>>` MailSvc để gửi email.
- **Luồng chính:** Guest yêu cầu gửi mã → hệ thống sinh OTP 6 số → MailSvc gửi email chứa mã → Guest nhập mã → hệ thống đối chiếu hash của OTP → nếu đúng, đánh dấu đã dùng và cấp `otpToken` dùng một lần cho UC01.
- **AC1:** OTP có thời hạn 5 phút; quá hạn thì không xác minh được và phải gửi lại mã.
- **AC2:** Khi gửi lại OTP trước thời gian chờ (`cooldown`) thì hệ thống trả thông tin thời gian chờ, không sinh mã mới.
- **AC3:** Khi nhập sai mã quá số lần cho phép hoặc mã đã dùng thì từ chối xác minh.
- **AC4:** `otpToken` chỉ dùng được một lần và có hạn ngắn; nếu hết hạn thì phải xác minh lại OTP.

### UC03: Đăng nhập

- **Actor:** Guest (sau khi đăng nhập trở thành người dùng tương ứng).
- **Tiền điều kiện:** Tài khoản đã tồn tại trong hệ thống.
- **Luồng chính:** Nhập email và mật khẩu → hệ thống tìm tài khoản → kiểm tra trạng thái `DISABLED` → so khớp hash mật khẩu → tạo access token và refresh token → lưu refresh token vào tài khoản → trả thông tin người dùng kèm role.
- **AC1:** Khi email không tồn tại hoặc mật khẩu sai thì báo chung "Email hoặc mật khẩu không đúng".
- **AC2:** Khi tài khoản ở trạng thái `DISABLED` thì từ chối đăng nhập và báo "Tài khoản đã bị vô hiệu hóa".
- **AC3:** Sau khi đăng nhập thành công, hệ thống trả `role` và `status` của người dùng cùng cặp token.

### UC04: Đăng xuất

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đang có phiên/refresh token hợp lệ.
- **Luồng chính:** Gửi yêu cầu đăng xuất → hệ thống xóa `currentRefreshToken` của người dùng → trả kết quả đăng xuất thành công.
- **AC1:** Sau khi đăng xuất, refresh token cũ không còn dùng để làm mới token được.
- **AC2:** Trường hợp không có refresh token trong tài khoản thì hệ thống vẫn trả kết quả đăng xuất thành công.

### UC05: Cập nhật hồ sơ cá nhân

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đã đăng nhập.
- **Luồng chính:** Mở hồ sơ → hệ thống hiển thị thông tin hiện tại → người dùng sửa họ tên/số điện thoại → gửi cập nhật → hệ thống kiểm tra và lưu.
- **AC1:** Khi chưa đăng nhập thì không cập nhật được hồ sơ.
- **AC2:** Khi dữ liệu không hợp lệ thì hệ thống từ chối lưu và báo lỗi.
- **AC3:** Sau khi lưu, thông tin hồ sơ của người dùng được cập nhật.

### UC06: Đổi mật khẩu

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đã đăng nhập và nhớ mật khẩu hiện tại.
- **Luồng chính:** Nhập mật khẩu hiện tại và mật khẩu mới → hệ thống kiểm tra mật khẩu hiện tại → hash mật khẩu mới → cập nhật và lưu.
- **AC1:** Khi mật khẩu hiện tại không đúng thì từ chối đổi mật khẩu.
- **AC2:** Khi mật khẩu mới không đúng yêu cầu thì không lưu.
- **AC3:** Sau khi đổi thành công, mật khẩu mới có hiệu lực cho các lần đăng nhập sau.

### UC07: Xem danh sách sản phẩm

- **Actor:** Guest.
- **Tiền điều kiện:** Không yêu cầu đăng nhập.
- **Luồng chính:** Mở trang danh sách sản phẩm → hệ thống truy vấn sản phẩm theo phân trang/sắp xếp → hiển thị danh sách.
- **AC1:** API xem danh sách sản phẩm là public; Guest xem được mà không cần token.
- **AC2:** Khi không có sản phẩm thỏa điều kiện thì hiển thị danh sách rỗng.
- **AC3:** Kết quả được phân trang theo yêu cầu của trang danh sách.

### UC08: Tìm kiếm và lọc sản phẩm

- **Actor:** Guest.
- **Tiền điều kiện:** Không yêu cầu đăng nhập.
- **Luồng chính:** Nhập từ khóa và/hoặc chọn bộ lọc (danh mục, môi trường, phòng, loại gỗ, khoảng giá) → hệ thống chuẩn hóa điều kiện → truy vấn và hiển thị kết quả.
- **AC1:** Khi không nhập điều kiện thì hiển thị toàn bộ sản phẩm đang bán.
- **AC2:** Khi có điều kiện thì chỉ trả sản phẩm thỏa điều kiện đã chọn.
- **AC3:** Khi không tìm thấy kết quả thì hiển thị thông báo không có sản phẩm phù hợp.

### UC09: Xem chi tiết sản phẩm

- **Actor:** Guest.
- **Tiền điều kiện:** Sản phẩm tồn tại và đang hiển thị.
- **Luồng chính:** Chọn sản phẩm trong danh sách → hệ thống tải thông tin theo `id` hoặc `slug` → hiển thị ảnh, giá, thông số, vật liệu, kích thước và điểm đánh giá.
- **AC1:** Khi sản phẩm không tồn tại hoặc đã ẩn thì không hiển thị trang chi tiết.
- **AC2:** Trang chi tiết hiển thị đúng thông tin sản phẩm và các sản phẩm liên quan.
- **AC3:** API xem chi tiết là public; Guest xem được mà không cần token.

### UC10: Tạo / Sửa / Xoá sản phẩm

- **Actor:** Admin.
- **Tiền điều kiện:** Người dùng đã đăng nhập với quyền Admin; dữ liệu sản phẩm hợp lệ.
- **Luồng chính:** Mở quản lý sản phẩm → chọn Thêm/Sửa/Xoá → nhập hoặc chỉnh thông tin → hệ thống validate → lưu thay đổi hoặc xóa sản phẩm.
- **AC1:** Khi thiếu thông tin bắt buộc hoặc dữ liệu không hợp lệ thì từ chối lưu.
- **AC2:** Khi sai quyền thì hệ thống từ chối thao tác.
- **AC3:** Sau khi thêm/sửa/xóa thành công, dữ liệu sản phẩm được cập nhật trong hệ thống.

### UC11: Đổi trạng thái sản phẩm

- **Actor:** Admin.
- **Tiền điều kiện:** Sản phẩm tồn tại; Admin đã đăng nhập.
- **Luồng chính:** Chọn sản phẩm → chọn trạng thái mới (ví dụ `DRAFT`/`ACTIVE`, ẩn/hiện) → gửi cập nhật → hệ thống kiểm tra quyền và lưu trạng thái.
- **AC1:** Khi sai quyền thì từ chối đổi trạng thái.
- **AC2:** Khi trạng thái gửi lên không hợp lệ thì hệ thống từ chối.
- **AC3:** Sau khi đổi, sản phẩm hiển thị hoặc ẩn theo trạng thái mới.

### UC12: Tạo / Sửa / Xoá danh mục

- **Actor:** Admin.
- **Tiền điều kiện:** Admin đã đăng nhập; dữ liệu danh mục hợp lệ.
- **Luồng chính:** Mở quản lý danh mục → chọn Thêm/Sửa/Xoá → nhập thông tin danh mục → hệ thống validate → lưu hoặc xóa.
- **AC1:** Tạo và sửa danh mục yêu cầu thông tin hợp lệ; sai thông tin thì từ chối lưu.
- **AC2:** Chức năng xóa danh mục chỉ dành cho Admin.
- **AC3:** Khi sai quyền thì hệ thống từ chối thao tác.

### UC13: Upload ảnh sản phẩm

- **Actor:** Admin.
- **Tiền điều kiện:** Admin đang thêm/sửa sản phẩm; có file ảnh cần upload.
- **Luồng chính:** Chọn file ảnh → gửi upload → hệ thống lưu file → gắn ảnh vào sản phẩm.
- **AC1:** Khi file không đúng định dạng hoặc dung lượng cho phép thì từ chối upload.
- **AC2:** Sau khi upload thành công, ảnh được lưu và hiển thị cùng sản phẩm.

### UC14: Xem giỏ hàng

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đã đăng nhập.
- **Luồng chính:** Mở giỏ hàng → hệ thống lấy giỏ của người dùng → làm mới giá theo catalog hiện tại → hiển thị các dòng giỏ.
- **AC1:** Khi chưa đăng nhập thì không xem được giỏ hàng.
- **AC2:** Khi giỏ rỗng thì hiển thị giỏ rỗng.
- **AC3:** Giá hiển thị trong giỏ được làm mới theo giá sản phẩm hiện hành.

### UC15: Thêm sản phẩm vào giỏ

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đã đăng nhập; sản phẩm tồn tại và đang `ACTIVE`.
- **Luồng chính:** Chọn sản phẩm và số lượng → gửi thêm vào giỏ → hệ thống kiểm tra sản phẩm, kiểm tra tồn khả dụng (UC18) → nếu sản phẩm đã có trong giỏ thì cộng dồn số lượng → cập nhật giỏ.
- **AC1:** Khi sản phẩm không `ACTIVE` hoặc hết tồn khả dụng thì từ chối thêm.
- **AC2:** Khi sản phẩm đã có trong giỏ thì cộng dồn số lượng, không tạo dòng mới.
- **AC3:** Việc kiểm tra tồn ở bước thêm vào giỏ chỉ mang tính tham chiếu, chưa giữ chỗ tồn kho.

### UC16: Cập nhật số lượng trong giỏ

- **Actor:** Customer.
- **Tiền điều kiện:** Dòng sản phẩm cần cập nhật có trong giỏ.
- **Luồng chính:** Chọn dòng giỏ → thay đổi số lượng → gửi cập nhật → hệ thống kiểm tra tồn khả dụng (UC18) → lưu số lượng mới.
- **AC1:** Khi số lượng vượt tồn khả dụng thì từ chối cập nhật.
- **AC2:** Khi đặt số lượng bằng 0 thì dòng đó được xóa khỏi giỏ.
- **AC3:** Sau khi cập nhật, tổng tiền giỏ được tính lại.

### UC17: Xoá sản phẩm khỏi giỏ

- **Actor:** Customer.
- **Tiền điều kiện:** Dòng sản phẩm cần xóa có trong giỏ.
- **Luồng chính:** Chọn dòng cần xóa → gửi yêu cầu xóa → hệ thống xóa dòng và trả giỏ cập nhật.
- **AC1:** Khi dòng không tồn tại thì hệ thống báo lỗi.
- **AC2:** Sau khi xóa, tổng tiền giỏ được tính lại.

### UC18: Kiểm tra tồn kho khả dụng (hỗ trợ)

- **Actor:** Hệ thống; được gọi bởi UC15, UC16, UC22; `<<extend>>` UC33 khi cảnh báo tồn thấp.
- **Tiền điều kiện:** Có sản phẩm và số lượng cần kiểm tra.
- **Luồng chính:** Nhận sản phẩm và số lượng → tính tồn khả dụng = tồn thực tế − tồn đã giữ → trả kết quả cho use case gọi. Khi checkout thì thực hiện reserve; khi hủy đơn/hủy chuyến thì release; khi đơn `DELIVERED` thì commit.
- **AC1:** Khi tồn khả dụng không đủ thì use case chính từ chối thao tác.
- **AC2:** Khi tồn sau biến động chạm ngưỡng thấp thì mở rộng UC33 để cảnh báo.
- **AC3:** Thao tác kiểm tra ở giỏ hàng chỉ đọc; thao tác giữ chỗ chỉ xảy ra trong checkout.

### UC19: Xoá toàn bộ giỏ hàng

- **Actor:** Customer; `<<include>>` bởi UC22 (xoá giỏ sau khi đặt hàng).
- **Tiền điều kiện:** Giỏ của người dùng tồn tại (có thể đang rỗng).
- **Luồng chính:** Gửi yêu cầu xóa toàn bộ giỏ, hoặc được UC22 gọi sau khi checkout → hệ thống xóa tất cả dòng trong giỏ → trả giỏ rỗng.
- **AC1:** Khi giỏ đã rỗng thì kết quả vẫn là giỏ rỗng.
- **AC2:** Sau khi checkout thành công, giỏ hàng được xóa theo include của UC22.

### UC20: Quản lý mã khuyến mãi

- **Actor:** Admin.
- **Tiền điều kiện:** Admin đã đăng nhập.
- **Luồng chính:** Mở quản lý mã khuyến mãi → tạo/sửa/xóa hoặc đổi trạng thái mã → nhập loại mã, giá trị, đơn tối thiểu, trần giảm giá, giới hạn lượt dùng → hệ thống validate và lưu.
- **AC1:** Chỉ Admin được truy cập các chức năng quản lý mã.
- **AC2:** Mã khuyến mãi gồm hai loại: `PERCENTAGE` và `FIXED_AMOUNT`.
- **AC3:** Khi dữ liệu mã không hợp lệ thì hệ thống từ chối lưu.

### UC21: Tính chiết khấu và kiểm tra mã (hỗ trợ)

- **Actor:** Hệ thống; `<<include>>` bởi UC22.
- **Tiền điều kiện:** Có mã khuyến mãi và tổng tiền đơn hàng.
- **Luồng chính:** Nhận mã và tổng tiền → kiểm tra trạng thái `ACTIVE`, thời hạn, đơn tối thiểu và lượt dùng → tính chiết khấu theo loại mã → trả kết quả cho UC22.
- **AC1:** Mã không `ACTIVE`, hết hạn, chưa đạt đơn tối thiểu hoặc đã vượt giới hạn lượt dùng thì không áp dụng.
- **AC2:** Với `PERCENTAGE`, chiết khấu được giới hạn bởi trần giảm giá nếu có.
- **AC3:** Với `FIXED_AMOUNT`, chiết khấu không vượt quá tổng tiền đơn.
- **AC4:** Thao tác này chỉ đọc; lượt dùng mã chỉ được tăng trong UC22 khi checkout thành công.

### UC22: Thanh toán (Checkout)

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đã đăng nhập; giỏ có sản phẩm; tồn khả dụng đủ.
- **Quan hệ:** `<<include>>` UC18, UC21, UC23, UC19.
- **Luồng chính:** Lấy giỏ đã chọn → giữ chỗ tồn từng sản phẩm (UC18) → kiểm tra/tính khuyến mãi nếu có (UC21) → tạo đơn ở trạng thái `PENDING` → tạo giao dịch thanh toán (UC23) → tăng lượt dùng mã khuyến mãi → xóa giỏ (UC19) → gửi thông báo realtime cho Admin/Sales.
- **AC1:** Khi reserve tồn kho của một sản phẩm thất bại thì hệ thống release tất cả các sản phẩm đã reserve trước đó và không tạo đơn.
- **AC2:** Khi mã khuyến mãi không hợp lệ thì hệ thống release tồn đã giữ và dừng checkout.
- **AC3:** Thanh toán COD tạo bản ghi thanh toán `PENDING`; thanh toán sandbox có thể trả `SUCCESS`, nhưng trạng thái đơn vẫn là `PENDING` cho đến khi được xác nhận.
- **AC4:** Sau khi checkout thành công, đơn ở `PENDING`, giỏ được xóa và hệ thống phát thông báo đơn mới.

### UC23: Tạo giao dịch thanh toán (hỗ trợ)

- **Actor:** Hệ thống; PayGateway (Cổng thanh toán sandbox).
- **Tiền điều kiện:** UC22 đã có thông tin đơn và phương thức thanh toán.
- **Quan hệ:** `<<include>>` bởi UC22; `<<include>>` PayGateway.
- **Luồng chính:** Nhận yêu cầu từ UC22 → gửi yêu cầu tạo giao dịch tới cổng thanh toán sandbox → nhận kết quả và trả cho UC22.
- **AC1:** Phương thức COD tạo bản ghi thanh toán ở trạng thái chờ thanh toán.
- **AC2:** Phương thức sandbox trả về trạng thái theo kết quả mô phỏng của cổng.
- **AC3:** Khi tạo giao dịch thất bại thì UC22 dừng và release tồn đã giữ.

### UC24: Xem danh sách đơn hàng của tôi

- **Actor:** Customer.
- **Tiền điều kiện:** Người dùng đã đăng nhập.
- **Luồng chính:** Mở "Đơn hàng của tôi" → hệ thống lấy các đơn của chính người dùng → lọc theo trạng thái/ngày nếu có → phân trang và hiển thị.
- **AC1:** Danh sách chỉ chứa đơn của người dùng hiện tại.
- **AC2:** Khi có điều kiện lọc thì danh sách trả đúng điều kiện.
- **AC3:** Khi chưa đăng nhập thì không truy cập được use case này.

### UC25: Xem chi tiết đơn hàng của tôi

- **Actor:** Customer.
- **Tiền điều kiện:** Đơn tồn tại và thuộc về người dùng hiện tại.
- **Luồng chính:** Chọn một đơn trong danh sách → hệ thống tải chi tiết đơn, lịch sử trạng thái và thông tin vận chuyển → hiển thị.
- **AC1:** Khi đơn không thuộc về người dùng thì từ chối xem.
- **AC2:** Chi tiết hiển thị đúng sản phẩm, số lượng, giá, địa chỉ giao hàng và lịch sử trạng thái.

### UC26: Hủy đơn hàng

- **Actor:** Customer, Admin.
- **Tiền điều kiện:** Đơn ở trạng thái cho phép hủy (`PENDING`/`CONFIRMED` với Customer; Admin có thể hủy đơn đang giao có khuyến mãi).
- **Quan hệ:** `<<extend>>` UC27.
- **Luồng chính:** Chọn đơn cần hủy → nhập lý do hủy → xác nhận → hệ thống chuyển đơn sang `CANCELLED` → mở rộng UC27 để hoàn tồn và hoàn lượt dùng voucher → ghi lịch sử trạng thái.
- **AC1:** Customer chỉ hủy được đơn ở `PENDING` hoặc `CONFIRMED`.
- **AC2:** Admin có thể hủy đơn đang giao khi có khuyến mãi đi kèm.
- **AC3:** Khi đơn không đủ điều kiện thì từ chối hủy.

### UC27: Hoàn trả tồn kho và lượt dùng voucher (hỗ trợ)

- **Actor:** Hệ thống; `<<extend>>` bởi UC26 và UC44.
- **Tiền điều kiện:** Đơn/chuyến trước đó đã giữ tồn hoặc đã dùng mã khuyến mãi.
- **Luồng chính:** Nhận yêu cầu từ UC26 hoặc UC44 → release tồn kho đã giữ cho từng sản phẩm → giảm lượt dùng của mã khuyến mãi nếu có.
- **AC1:** Lượt dùng mã chỉ giảm nếu giá trị hiện tại lớn hơn 0, không để số âm.
- **AC2:** Khi UC44 hủy chuyến xe thì đơn liên quan được trả về trạng thái `PROCESSING`.

### UC28: Xem và lọc toàn bộ đơn hàng

- **Actor:** Admin, Sales.
- **Tiền điều kiện:** Người dùng đã đăng nhập với quyền Admin hoặc Sales.
- **Luồng chính:** Mở danh sách toàn bộ đơn hàng → chọn điều kiện lọc theo trạng thái/ngày → hệ thống truy vấn → hiển thị kết quả.
- **AC1:** Theo sơ đồ UC đã cập nhật, WarehouseStaff không phải actor của use case này.
- **AC2:** Khi có điều kiện lọc thì danh sách chỉ chứa đơn thỏa điều kiện.
- **AC3:** Khi sai quyền thì hệ thống từ chối truy cập.

### UC29: Xác nhận đơn (PENDING sang CONFIRMED)

- **Actor:** Sales, Admin.
- **Tiền điều kiện:** Đơn ở trạng thái `PENDING`.
- **Luồng chính:** Chọn đơn `PENDING` → xác nhận đơn → hệ thống chuyển sang `CONFIRMED`, ghi lịch sử trạng thái và gửi thông báo cập nhật cho khách.
- **AC1:** Khi đơn không ở `PENDING` thì từ chối xác nhận.
- **AC2:** Khi sai quyền thì từ chối thao tác.
- **AC3:** Sau khi xác nhận, trạng thái đơn và lịch sử trạng thái được cập nhật.

### UC30: Gửi đơn xuống kho (CONFIRMED sang PROCESSING)

- **Actor:** Sales, Admin.
- **Tiền điều kiện:** Đơn ở trạng thái `CONFIRMED`.
- **Luồng chính:** Chọn đơn `CONFIRMED` → gửi xuống kho → hệ thống chuyển sang `PROCESSING`, ghi lịch sử trạng thái và phát thông báo realtime cho kho.
- **AC1:** Khi đơn không ở `CONFIRMED` thì từ chối gửi xuống kho.
- **AC2:** Nhân viên kho nhận thông báo đơn sẵn sàng chuẩn bị.

### UC31: Đánh dấu đã chuẩn bị xong (PROCESSING sang SHIPPING)

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Đơn ở trạng thái `PROCESSING`.
- **Quan hệ:** `<<extend>>` UC18 (trừ tồn kho khi xuất kho).
- **Luồng chính:** Chọn đơn `PROCESSING` → đánh dấu đã chuẩn bị/đóng gói xong → hệ thống chuyển sang `SHIPPING`, ghi lịch sử trạng thái và xử lý tồn kho theo UC18.
- **AC1:** Khi đơn không ở `PROCESSING` thì từ chối.
- **AC2:** Khi sai quyền thì từ chối thao tác.
- **AC3:** Sau khi chuyển trạng thái, khách nhận thông báo cập nhật đơn.

### UC32: Nhận lại hàng từ NV giao hàng (SHIPPING sang DELIVERED hoặc CANCELLED)

- **Actor:** Sales, Admin.
- **Tiền điều kiện:** Đơn ở trạng thái `SHIPPING`; nhân viên giao hàng đã báo kết quả.
- **Luồng chính:** Nhận kết quả giao hàng → nếu giao thành công thì chuyển đơn sang `DELIVERED` và commit tồn kho; nếu hủy thì chuyển sang `CANCELLED` và release tồn → ghi lịch sử trạng thái → gửi thông báo cho khách.
- **AC1:** Khi đơn không ở `SHIPPING` thì từ chối cập nhật.
- **AC2:** Kết quả `DELIVERED` được ghi nhận kèm lịch sử trạng thái.
- **AC3:** Kết quả `CANCELLED` phải release tồn kho đã giữ cho các sản phẩm trong đơn.

### UC33: Xem tồn kho

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Người dùng có quyền kho hoặc Admin.
- **Luồng chính:** Mở quản lý tồn kho → hệ thống truy vấn tồn theo sản phẩm → hiển thị ba lượng: thực tế, đã giữ, khả dụng.
- **AC1:** Khi sai quyền thì từ chối truy cập.
- **AC2:** Thông tin tồn kho được hiển thị theo mô hình 3 lượng của hệ thống.

### UC34: Xem sản phẩm sắp hết hàng

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Có sản phẩm có tồn thực tế không vượt ngưỡng cảnh báo.
- **Luồng chính:** Mở danh sách sản phẩm sắp hết hàng → hệ thống lọc các sản phẩm có `quantityOnHand <= lowStockThreshold` → hiển thị cảnh báo và phát thông báo realtime.
- **AC1:** Ngưỡng mặc định là 5; có thể cấu hình theo từng sản phẩm.
- **AC2:** Khi sai quyền thì từ chối truy cập.
- **AC3:** Cảnh báo tồn thấp được gửi tới nhóm warehouse qua cơ chế realtime.

### UC35: Điều chỉnh tồn kho

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Người dùng có quyền kho hoặc Admin; đã chuẩn bị file minh chứng Excel.
- **Quan hệ:** `<<include>>` UC36 và UC37.
- **Luồng chính:** Chọn sản phẩm → nhập số lượng thay đổi → chọn lý do điều chỉnh (UC36) → upload file minh chứng Excel (UC37) → xác nhận → hệ thống kiểm tra delta và tồn → cập nhật tồn → ghi `InventoryHistory` → nếu tồn chạm ngưỡng thấp thì phát cảnh báo.
- **AC1:** `reasonCode` phải thuộc danh sách lý do hợp lệ của hệ thống: `MUA_HANG_TAI_CUA_HANG`, `NHAP_KHO_HANG_BAN`, `DAMAGE_STOCK`, `LOSS_THEFT`, `CUSTOMER_RETURN`, `STOCKTAKE_VARIANCE`, `LIQUIDATION`.
- **AC2:** File minh chứng Excel (`.xlsx`/`.xls`, tối đa 10MB) là bắt buộc; thiếu file thì từ chối điều chỉnh.
- **AC3:** Delta phải đúng chiều với lý do đã chọn và không được làm tồn thực tế xuống dưới 0.
- **AC4:** Sau khi điều chỉnh, lịch sử lưu tồn trước/sau, lý do, file đính kèm và người thực hiện.

### UC36: Chọn lý do điều chỉnh (hỗ trợ)

- **Actor:** Admin, WarehouseStaff; `<<include>>` bởi UC35.
- **Tiền điều kiện:** Đang thực hiện điều chỉnh tồn kho.
- **Luồng chính:** Hiển thị danh sách lý do theo checklist → người dùng chọn đúng một lý do → lý do được gửi cùng yêu cầu điều chỉnh.
- **AC1:** Khi chưa chọn lý do thì UC35 không tiếp tục.
- **AC2:** Giá trị lý do nằm ngoài danh sách hợp lệ thì backend từ chối.

### UC37: Upload file minh chứng Excel (hỗ trợ)

- **Actor:** Admin, WarehouseStaff; `<<include>>` bởi UC35.
- **Tiền điều kiện:** Đang thực hiện điều chỉnh tồn kho; có file Excel minh chứng.
- **Luồng chính:** Chọn file Excel → upload → hệ thống lưu file vào GridFS → gắn file vào bản ghi điều chỉnh.
- **AC1:** Khi không có file hoặc file không đúng định dạng/dung lượng thì UC35 từ chối.
- **AC2:** File sau khi lưu có thể tải lại qua UC39.

### UC38: Xem lịch sử biến động tồn kho

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Người dùng có quyền kho hoặc Admin; sản phẩm đã có lịch sử điều chỉnh.
- **Luồng chính:** Chọn sản phẩm hoặc mở lịch sử tồn kho → hệ thống tải các bản ghi `InventoryHistory` → hiển thị tồn trước/sau, delta, lý do, người thực hiện và file minh chứng.
- **AC1:** Khi sai quyền thì từ chối truy cập.
- **AC2:** Lịch sử được hiển thị theo thứ tự biến động của sản phẩm.

### UC39: Tải file minh chứng điều chỉnh

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Bản ghi điều chỉnh có file minh chứng được lưu trong GridFS.
- **Luồng chính:** Chọn bản ghi điều chỉnh → yêu cầu tải file → hệ thống trả file theo id lưu trữ hoặc đường dẫn cũ → người dùng tải về.
- **AC1:** Khi bản ghi không có file thì báo không tìm thấy file minh chứng.
- **AC2:** Khi sai quyền thì từ chối tải.

### UC40: Tải mẫu phiếu in

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Người dùng có quyền kho hoặc Admin.
- **Luồng chính:** Chọn loại phiếu in cần tải → hệ thống sinh file Excel mẫu theo loại phiếu → người dùng tải về.
- **AC1:** Loại phiếu phải nằm trong danh sách mẫu hệ thống cung cấp.
- **AC2:** File mẫu gồm tiêu đề phiếu, dòng dữ liệu trống và các dòng chữ ký; người dùng điền tay rồi upload lại làm minh chứng ở UC37.
- **AC3:** Khi sai quyền thì từ chối tải.

### UC41: Tạo chuyến xe giao hàng

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Có đơn ở trạng thái `PROCESSING` hoặc `SHIPPING` chưa gán vào chuyến xe; đã chọn loại xe.
- **Quan hệ:** `<<include>>` UC42.
- **Luồng chính:** Xem danh sách đơn đủ điều kiện → chọn đơn và loại xe → hệ thống kiểm tra sức chứa (UC42) → tạo chuyến xe ở trạng thái `PLANNING` → gán đơn vào chuyến theo thứ tự → lưu thông tin tải trọng và thể tích.
- **AC1:** Đơn không đủ điều kiện hoặc đã thuộc chuyến khác thì không được chọn tạo chuyến.
- **AC2:** Khi kiểm tra sức chứa không đạt thì từ chối tạo chuyến.
- **AC3:** Sau khi tạo, chuyến xe ở trạng thái `PLANNING` và có danh sách đơn kèm thứ tự giao.

### UC42: Kiểm tra sức chứa xe (hỗ trợ)

- **Actor:** Hệ thống; `<<include>>` bởi UC41 và UC46.
- **Tiền điều kiện:** Có loại xe và danh sách đơn cần xếp lên xe.
- **Luồng chính:** Nhận loại xe và danh sách đơn → tính tổng tải trọng kg, thể tích m³ và kích thước lớn nhất cm → so với thông số thùng xe → trả kết quả cho UC41/UC46.
- **AC1:** Tổng tải trọng vượt tải trọng tối đa của xe thì từ chối xếp đơn.
- **AC2:** Chiều dài/rộng/cao của kiện vượt kích thước thùng thì từ chối.
- **AC3:** Khi tải trọng thấp hơn mức tối thiểu của loại xe thì hệ thống đưa ra cảnh báo xe chưa tận dụng hết.

### UC43: Xem danh sách và chi tiết chuyến xe

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Chuyến xe tồn tại trong hệ thống.
- **Luồng chính:** Mở danh sách chuyến xe → tìm kiếm theo số chuyến (`tripNumber`) → chọn một chuyến → hệ thống hiển thị chi tiết gồm trạng thái chuyến, loại xe, tài xế và danh sách đơn.
- **AC1:** Theo sơ đồ UC đã cập nhật, Sales không phải actor của use case này.
- **AC2:** Khi không tìm thấy chuyến phù hợp thì không hiển thị chi tiết.
- **AC3:** Khi sai quyền thì từ chối truy cập.

### UC44: Huỷ chuyến xe

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Chuyến xe đang ở trạng thái `PLANNING`.
- **Quan hệ:** `<<extend>>` UC27.
- **Luồng chính:** Chọn chuyến xe → xác nhận hủy → hệ thống hủy chuyến → trả các đơn về `PROCESSING` → mở rộng UC27 để hoàn tồn/voucher nếu đã giữ hoặc đã dùng.
- **AC1:** Chuyến không ở trạng thái `PLANNING` thì từ chối hủy.
- **AC2:** Sau khi hủy, đơn không còn liên kết active với chuyến đó và về lại `PROCESSING`.
- **AC3:** Khi có tồn đã giữ hoặc voucher đã dùng thì thực hiện hoàn trả tương ứng.

### UC45: Xác nhận giao thất bại (về trạng thái RETURNED)

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Đơn đang trong chuyến giao và ở trạng thái cho phép xử lý giao hàng.
- **Luồng chính:** Chọn đơn giao thất bại → xác nhận thất bại → hệ thống chuyển đơn sang `RETURNED`, ghi trạng thái giao hàng của đơn trong chuyến → cập nhật lại trạng thái chung của chuyến.
- **AC1:** Khi đơn không ở trạng thái giao hàng hợp lệ thì từ chối xác nhận.
- **AC2:** Đơn `RETURNED` kết thúc luồng giao, không tự động tạo chuyến giao lại; muốn giao lại phải đi qua UC46 với đơn `RESCHEDULED`.

### UC46: Tạo chuyến xe giao lại

- **Actor:** Admin, WarehouseStaff.
- **Tiền điều kiện:** Có đơn ở trạng thái `RESCHEDULED` với liên kết hoãn giao trong chuyến cũ.
- **Quan hệ:** `<<include>>` UC41.
- **Luồng chính:** Chọn các đơn `RESCHEDULED` → hệ thống gọi UC41 để tạo chuyến mới → kiểm tra sức chứa → tạo chuyến `PLANNING` → bỏ liên kết hoãn của đơn ở chuyến cũ → chuyển đơn sang `SHIPPING` trong chuyến mới.
- **AC1:** Đơn không ở `RESCHEDULED` hoặc không tìm thấy liên kết hoãn thì từ chối.
- **AC2:** Liên kết đã giao thành công/thất bại ở chuyến cũ được giữ lại để làm lịch sử.
- **AC3:** Khi sức chứa không đạt thì không tạo chuyến giao lại.

### UC47: Xem đánh giá của sản phẩm

- **Actor:** Guest.
- **Tiền điều kiện:** Sản phẩm tồn tại.
- **Luồng chính:** Mở trang sản phẩm → hệ thống lấy các đánh giá đang hiển thị → tính số lượt và điểm trung bình → hiển thị cùng sản phẩm.
- **AC1:** API xem đánh giá là public; Guest không cần đăng nhập.
- **AC2:** Chỉ đánh giá có trạng thái hiển thị (`PUBLISHED`) được đưa vào danh sách và thống kê.
- **AC3:** Khi sản phẩm chưa có đánh giá thì hiển thị không có đánh giá và điểm trung bình tương ứng.

### UC48: Viết đánh giá sản phẩm

- **Actor:** Customer.
- **Tiền điều kiện:** Customer đã đăng nhập; có đơn `DELIVERED` chứa sản phẩm cần đánh giá; chưa đánh giá sản phẩm đó cho đơn này.
- **Quan hệ:** `<<include>>` UC49.
- **Luồng chính:** Mở form đánh giá → hệ thống kiểm tra đơn `DELIVERED` (UC49) → Customer nhập điểm 1–5 và nội dung → gửi đánh giá → hệ thống lưu `PUBLISHED` → tính lại điểm trung bình và số lượt đánh giá của sản phẩm.
- **AC1:** Khi không có đơn `DELIVERED` chứa sản phẩm thì từ chối viết đánh giá.
- **AC2:** Mỗi Customer chỉ đánh giá một sản phẩm một lần cho mỗi đơn (`userId + productId + orderId` là duy nhất).
- **AC3:** Điểm đánh giá phải nằm trong khoảng 1–5.
- **AC4:** Sau khi lưu, điểm trung bình và số lượt đánh giá của sản phẩm được tính lại từ các đánh giá đang hiển thị.

### UC49: Kiểm tra đơn hàng DELIVERED (hỗ trợ)

- **Actor:** Hệ thống; `<<include>>` bởi UC48.
- **Tiền điều kiện:** Có Customer, sản phẩm và đơn hàng tương ứng.
- **Luồng chính:** Nhận thông tin người dùng và sản phẩm → kiểm tra tồn tại đơn có chứa sản phẩm và có trạng thái `DELIVERED` → trả kết quả cho UC48.
- **AC1:** Khi đơn không ở `DELIVERED` thì từ chối quyền viết đánh giá.
- **AC2:** Khi đơn không chứa sản phẩm cần đánh giá thì từ chối.

### UC50: Sửa / Xoá đánh giá của tôi

- **Actor:** Customer.
- **Tiền điều kiện:** Đánh giá tồn tại và thuộc về Customer hiện tại (hoặc người dùng có quyền Admin theo luồng quản trị).
- **Luồng chính:** Chọn đánh giá của mình → chọn Sửa hoặc Xoá → nếu Sửa thì cập nhật điểm/nội dung → nếu Xoá thì xóa đánh giá → hệ thống tính lại điểm trung bình của sản phẩm.
- **AC1:** Khi đánh giá không thuộc về người dùng thì từ chối thao tác.
- **AC2:** Điểm sau khi sửa phải nằm trong khoảng 1–5.
- **AC3:** Sau khi sửa/xóa, thông tin rating của sản phẩm được cập nhật lại.

### UC51: Xem danh sách khách hàng

- **Actor:** Admin, Sales.
- **Tiền điều kiện:** Người dùng đã đăng nhập với quyền Admin hoặc Sales.
- **Luồng chính:** Mở danh sách khách hàng quản trị → hệ thống tải danh sách khách kèm chỉ số đơn hàng → hiển thị.
- **AC1:** Khi sai quyền thì từ chối truy cập.
- **AC2:** Danh sách hiển thị thông tin khách hàng và các chỉ số liên quan đến đơn hàng.

### UC52: Xoá tài khoản khách hàng

- **Actor:** Admin.
- **Tiền điều kiện:** Admin đã đăng nhập; tài khoản khách hàng cần xóa tồn tại.
- **Luồng chính:** Chọn tài khoản khách hàng → xác nhận xóa → hệ thống xóa tài khoản.
- **AC1:** Chức năng này chỉ dành cho Admin.
- **AC2:** Khi tài khoản không tồn tại thì báo lỗi.
- **AC3:** Khi sai quyền thì từ chối thao tác.

### UC53: Xem dashboard và báo cáo

- **Actor:** Admin, Sales, WarehouseStaff.
- **Tiền điều kiện:** Người dùng thuộc một trong các vai trò trên.
- **Luồng chính:** Mở dashboard → hệ thống lấy dữ liệu tổng quan, doanh thu theo ngày/tháng, đơn theo trạng thái, sản phẩm bán chạy, cơ cấu danh mục và doanh thu theo môi trường → hiển thị.
- **AC1:** Khi sai quyền thì từ chối truy cập dashboard.
- **AC2:** Dashboard hiển thị đủ các nhóm chỉ số: tổng quan, doanh thu, đơn hàng theo trạng thái, top sản phẩm, danh mục và môi trường.
- **AC3:** Doanh thu được ghi nhận theo sự kiện đổi trạng thái đơn và múi giờ `Asia/Ho_Chi_Minh`.

### UC54: In phiếu giao hàng

- **Actor:** Admin, Sales, WarehouseStaff.
- **Tiền điều kiện:** Có đơn/chuyến giao hàng cần in phiếu.
- **Luồng chính:** Chọn đơn hoặc chuyến cần in → hệ thống tạo nội dung phiếu giao hàng theo thứ tự đơn trong chuyến → hiển thị/cho phép in.
- **AC1:** Khi không có đơn/chuyến phù hợp thì không in được phiếu.
- **AC2:** Khi sai quyền thì từ chối thao tác.

### UC55: In biên nhận thu tiền

- **Actor:** Admin, Sales, WarehouseStaff.
- **Tiền điều kiện:** Có thông tin thu tiền cần lập biên nhận.
- **Luồng chính:** Chọn thông tin thu tiền → hệ thống tạo biên nhận gồm số tiền bằng chữ, mã QR và các dòng chữ ký → hiển thị/cho phép in.
- **AC1:** Biên nhận phải thể hiện đúng số tiền cần thu và thông tin đơn liên quan.
- **AC2:** Khi sai quyền thì từ chối thao tác.

---

## 2. Sequence Diagram (23 lược đồ)
### 2.1 SD-01 — Đăng ký tài khoản (xác nhận email)

```plantuml
@startuml SD_01_dang_ky
title Đăng ký tài khoản (xác nhận email)
autonumber
actor "Guest" as KH
participant "Trang đăng ký" as View
participant "Bộ điều khiển xác thực" as Auth
participant "CSDL người dùng" as DB
participant "Dịch vụ email" as Mail

KH -> View : Nhập họ tên, email, SĐT, mật khẩu, nhập lại + captcha
View -> Auth : Gửi thông tin đăng ký
Auth -> Auth : Kiểm tra định dạng, mật khẩu >= 6 ký tự, khớp 2 lần, captcha
alt Thông tin sai
  Auth --> View : Báo lỗi từng ô
else Hợp lệ
  Auth -> DB : Email đã tồn tại chưa?
  alt Email đã có
    Auth --> View : Báo "Email đã được sử dụng"
  else Email mới
    Auth -> DB : Tạo tài khoản (CHỜ XÁC NHẬN) + mã xác nhận có hạn
    Auth -> Mail : Gửi email kèm liên kết xác nhận
    Mail --> KH : Nhận email
    KH -> View : Nhập liên kết xác nhận
    View -> Auth : Kiểm tra mã
    alt Mã sai / hết hạn
      Auth --> View : Báo hết hạn, cho gửi lại
    else Mã đúng
      Auth -> DB : Chuyển trạng thái ĐÃ XÁC NHẬN
      Auth --> View : Chuyển sang đăng nhập
    end
  end
end
@enduml
```

### 2.2 SD-02 — Đăng nhập

```plantuml
@startuml SD_02_dang_nhap
title Đăng nhập
actor "Người dùng" as User
participant "Trang đăng nhập" as View
participant "Bộ điều khiển xác thực" as Auth
participant "CSDL người dùng" as DB
participant "Quản lý phiên" as Session

User -> View : 1. Nhập email, mật khẩu
View -> Auth : 2. Gửi yêu cầu đăng nhập
Auth -> DB : 3. Tìm tài khoản theo email
DB --> Auth : 4. Trả về tài khoản (hoặc không có)
alt Bước 5 - Kiểm tra mật khẩu
  Auth -> Auth : 5. So sánh mật khẩu đã nhập với mật khẩu đã lưu
  alt Sai tài khoản / mật khẩu
    Auth --> View : 6. Báo "Tài khoản hoặc mật khẩu không đúng"
  else Đúng mật khẩu
    Auth -> Session : 7. Tạo phiên đăng nhập và token
    Session -> DB : 8. Lưu refresh token vào tài khoản
    Auth --> View : 9. Chuyển đến trang chủ
    View --> User : 10. Hiện thông báo đăng nhập thành công
  end
end
@enduml
```

### 2.3 SD-03 — Quên mật khẩu / Đặt lại (OTP) 

```plantuml
@startuml SD_03_quen_mat_khau
title Quên mật khẩu — đặt lại bằng OTP
autonumber
actor "Người dùng" as User
participant "Trang quên mật khẩu" as View
participant "Bộ điều khiển xác thực" as Auth
participant "CSDL" as DB
participant "Dịch vụ email" as Mail

User -> View : Nhập email, bấm gửi mã
View -> Auth : Yêu cầu đặt lại mật khẩu
Auth -> DB : Email có tồn tại?
alt Chưa đăng ký
  Auth --> View : Báo "Email chưa đăng ký"
else Hợp lệ
  Auth -> DB : Tạo OTP 6 số, hạn 5 phút
  Auth -> Mail : Gửi mã OTP
  Mail --> User : Nhận email
  User -> View : Nhập OTP + mật khẩu mới 2 lần
  View -> Auth : Gửi mã + mật khẩu mới
  Auth -> DB : OTP đúng, còn hạn, chưa dùng?
  alt OTP sai / hết hạn
    Auth --> View : Báo lỗi, cho gửi lại mã
  else OTP đúng
    Auth -> Auth : Kiểm tra mật khẩu mới khớp và đủ 6 ký tự
    Auth -> DB : Cập nhật mật khẩu, đánh dấu OTP đã dùng
    Auth -> Mail : Gửi email báo đổi mật khẩu
    Auth --> View : Chuyển sang đăng nhập
  end
end
@enduml
```

### 2.4 SD-04 — Tìm kiếm và lọc sản phẩm

```plantuml
@startuml SD_04_tim_kiem_loc
title Tìm kiếm và lọc sản phẩm
autonumber
actor "Customer" as KH
participant "Trang sản phẩm" as View
participant "Bộ điều khiển sản phẩm" as SP
participant "CSDL" as DB

KH -> View : Nhập từ khóa, chọn danh mục / giá / chất liệu gỗ
View -> SP : Gửi yêu cầu tìm kiếm
SP -> DB : Truy vấn sản phẩm theo điều kiện
DB --> SP : Danh sách sản phẩm
alt Có sản phẩm
  SP --> View : Hiện lưới sản phẩm + phân trang
  opt Đổi bộ lọc / sang trang
    KH -> View : Chọn tiêu chí khác
    View -> SP : Tìm lại
    SP -> DB : Truy vấn lại
    DB --> SP : Kết quả mới
    SP --> View : Cập nhật không tải lại trang
  end
else Không có kết quả
  SP --> View : Báo "Không tìm thấy sản phẩm phù hợp"
end
@enduml
```

### 2.5 SD-05 — Xem chi tiết sản phẩm

```plantuml
@startuml SD_05_chi_tiet_san_pham
title Xem chi tiết sản phẩm
actor "Customer" as KH
participant "Trang chi tiết" as View
participant "Bộ điều khiển sản phẩm" as SP
participant "CSDL" as DB

KH -> View : 1. Nhấn vào một sản phẩm
View -> SP : 2. Xem chi tiết sản phẩm
SP -> DB : 3. Lấy thông tin sản phẩm
DB --> SP : 4. Thông tin sản phẩm
alt Sản phẩm không tồn tại hoặc đã ẩn
  SP --> View : 5. Báo "Không tìm thấy sản phẩm"
else Có sản phẩm
  SP -> DB : 6. Lấy hình ảnh
  DB --> SP : 7. Danh sách ảnh
  SP -> DB : 8. Lấy tồn kho
  DB --> SP : 9. Số lượng tồn
  SP -> DB : 10. Lấy điểm đánh giá trung bình
  DB --> SP : 11. Điểm + số lượt
  SP -> DB : 12. Lấy sản phẩm liên quan
  DB --> SP : 13. Sản phẩm gợi ý
  SP --> View : 14. Gửi đủ dữ liệu
  View --> KH : 15. Hiện ảnh, giá, chất liệu, tồn kho + nút mua
end
@enduml
```

### 2.6 SD-06 — Thêm sản phẩm vào giỏ hàng

```plantuml
@startuml
title Thêm sản phẩm vào giỏ hàng
actor "Customer" as KH
participant "Trang sản phẩm" as View
participant "Bộ điều khiển giỏ hàng" as GH
participant "CSDL" as DB

KH -> View : 1. Chọn số lượng, bấm thêm vào giỏ
View -> GH : 2. Thêm sản phẩm vào giỏ
GH -> DB : 3. Lấy bản ghi tồn kho của sản phẩm
alt Sản phẩm có bản ghi tồn kho
  GH -> GH : 4. Tính tồn khả dụng = thực tế - đã giữ
  alt Số lượng yêu cầu vượt tồn khả dụng
    GH --> View : 5. Báo "Không đủ hàng trong kho"
  else Đủ hàng
    GH -> GH : 6. Tìm dòng giỏ của sản phẩm này
    alt Sản phẩm đã có trong giỏ
      GH -> GH : 7. Cộng dồn số lượng, kiểm tra lại tổng so với tồn khả dụng
      alt Tổng số lượng vượt tồn khả dụng
        GH --> View : 8. Báo "Tổng số lượng vượt hàng tồn"
      else Tổng hợp lệ
        GH -> DB : 9. Cập nhật dòng giỏ (số l человекиng, giá, tên, ảnh, thành tiền)
      end
    else Sản phẩm chưa có trong giỏ
      GH -> DB : 10. Tạo dòng giỏ mới (mã sản phẩm, tên, giá, số lượng, thành tiền)
    end
    GH -> DB : 11. Tính lại tổng tiền giỏ và lưu giỏ
    GH -> DB : 12. Lấy lại giá và thông tin sản phẩm mới nhất
    GH --> View : 13. Trả về giỏ hàng kèm tổng tiền
    View --> KH : 14. Hiện popup xác nhận + nút xem giỏ / thanh toán
  end
end
@enduml
```

### 2.7 SD-07 — Cập nhật giỏ

```plantuml
@startuml SD_07_cap_nhat_gio
title Cập nhật giỏ hàng
autonumber
actor "Customer" as KH
participant "Trang giỏ hàng" as View
participant "Bộ điều khiển giỏ hàng" as GH
participant "CSDL" as DB

KH -> View : Mở giỏ hàng
View -> GH : Lấy giỏ hàng
GH -> DB : Đọc sản phẩm trong giỏ + tồn kho
DB --> GH : Danh sách sản phẩm
GH --> View : Hiện giỏ (tên, giá, số lượng, thành tiền)
alt Tăng / giảm số lượng
  KH -> View : Bấm + hoặc -
  View -> GH : Cập nhật số lượng
  GH -> DB : So sánh với tồn kho
  alt Vượt tồn kho
    GH --> View : Giữ số lượng cũ, báo không đủ hàng
  else Hợp lệ
    GH -> DB : Lưu số lượng mới, tính lại tổng tiền
  end
else Xóa sản phẩm / xóa toàn giỏ
  KH -> View : Bấm xóa, xác nhận
  View -> GH : Xóa sản phẩm
  GH -> DB : Xóa dòng giỏ, tính lại tổng tiền
else Chọn sản phẩm để thanh toán
  KH -> View : Tick chọn các dòng
  View -> GH : Đánh dấu dòng được chọn
  GH --> View : Chỉ tính tổng tiền các dòng đã chọn
end
GH --> View : Cập nhật giỏ
@enduml
```

### 2.8 SD-08 — Xem lịch sử và theo dõi đơn hàng

```plantuml
@startuml
title Xem lịch sử và theo dõi đơn hàng
actor "Customer" as KH
participant "Trang đơn hàng của tôi" as View
participant "Bộ điều khiển đơn hàng" as Don
participant "CSDL" as DB

KH -> View : 1. Mở "Đơn hàng của tôi"
View -> Don : 2. Lấy danh sách đơn (lọc trạng thái, phân trang)
Don -> DB : 3. Truy vấn đơn theo tài khoản khách, sắp xếp mới nhất trước
DB --> Don : 4. Danh sách đơn của khách
Don --> View : 5. Hiện danh sách (mã đơn, ngày, tổng tiền, trạng thái)
KH -> View : 6. Nhấn vào một đơn
View -> Don : 7. Xem chi tiết đơn
Don -> DB : 8. Lấy sản phẩm, địa chỉ giao hàng, lịch sử trạng thái
DB --> Don : 9. Dữ liệu chi tiết đơn
Don --> View : 10. Hiện chi tiết + dòng thời gian trạng thái
View -> Don : 11. Lấy dòng thời gian vận chuyển
Don -> DB : 12. Lấy các cập nhật vận chuyển của đơn
DB --> Don : 13. Danh sách cập nhật (trạng thái, vị trí, ghi chú, thời gian)
Don --> View : 14. Hiện tiến trình giao hàng
alt Đơn ở trạng thái chờ xác nhận hoặc đã xác nhận
  KH -> View : 15. Bấm "Hủy đơn", nhập lý do
  View -> Don : 16. Hủy đơn
  Don -> DB : 17. Chuyển đơn sang ĐÃ HỦY, ghi lý do và thời gian hủy
  Don --> View : 18. Báo "Đã hủy đơn"
else Đơn đã giao thành công
  KH -> View : 19. Có thể "Đánh giá" sản phẩm trong đơn
  View --> KH : 20. Mở form đánh giá sản phẩm
end
@enduml
```

### 2.9 SD-09 — Điều chỉnh tồn kho

```plantuml
@startuml SD_26B_dieu_chinh_ton_kho
title Điều chỉnh tồn kho kèm file minh chứng
autonumber
actor "Nhân viên kho / Quản trị viên" as NV
participant "Trang quản lý tồn kho" as View
participant "Bộ điều khiển kho" as Kho
participant "Dịch vụ tồn kho" as IS
participant "CSDL" as DB
participant "Kho lưu trữ file minh chứng" as GridFS
participant "Kênh thông báo realtime" as Realtime

NV -> View : 1. Chọn một sản phẩm, bấm "Điều chỉnh tồn kho"
View --> NV : 2. Mở hộp thoại điều chỉnh, chọn lý do, nhập lượng thay đổi và ghi chú
NV -> View : 3. Chọn file minh chứng Excel và bấm lưu
View -> Kho : 4. Gửi yêu cầu điều chỉnh tồn kho kèm file minh chứng
Kho -> Kho : 5. Kiểm tra lý do hợp lệ, lượng thay đổi khác 0 và file minh chứng bắt buộc

alt Lý do không hợp lệ với chiều thay đổi
  Kho --> View : 6a. Báo lỗi lý do, ví dụ lý do nhập kho chỉ được tăng tồn
  View --> NV : 6b. Hiện lỗi, yêu cầu nhập lại
else Hợp lệ
  Kho -> GridFS : 7. Lưu file minh chứng vào kho lưu trữ
  GridFS --> Kho : 8. Mã định danh và đường dẫn của file
  Kho -> IS : 9. Điều chỉnh tồn kho theo lý do và lượng thay đổi
  IS -> DB : 10. Cập nhật số lượng tồn, không cho xuống dưới 0
  DB --> IS : 11. Số tồn sau cập nhật
  IS -> DB : 12. Ghi lịch sử điều chỉnh kèm lý do và file minh chứng
  IS -> DB : 13. Cập nhật trạng thái hiển thị của sản phẩm theo tồn kho mới
  alt Tồn kho đã hết
    IS -> DB : 14. Chuyển sản phẩm sang trạng thái hết hàng
  else Vẫn còn hàng
    IS -> DB : 15. Chuyển sản phẩm sang trạng thái đang bán
  end
  opt Tồn kho mới đã xuống dưới ngưỡng cảnh báo
    IS -> Realtime : 16. Gửi thông báo tồn kho sắp hết
  end
  IS --> Kho : 17. Trả về thông tin tồn kho sau cập nhật
  Kho --> View : 18. Gửi kết quả điều chỉnh
  View --> NV : 19. Hiện thông báo điều chỉnh thành công
end
@enduml
```

### 2.10 SD-10 — Đánh giá và bình luận

```plantuml
@startuml
title Đánh giá sản phẩm
actor "Customer" as KH
participant "Trang chi tiết đơn hàng" as View
participant "Bộ điều khiển đánh giá" as DG
participant "CSDL" as DB

KH -> View : 1. Mở đơn hàng đã giao thành công
View -> DG : 2. Lấy đơn và các sản phẩm trong đơn
DG -> DB : 3. Truy vấn đơn hàng
DB --> DG : 4. Đơn hàng và danh sách sản phẩm
DG --> View : 5. Hiện sản phẩm kèm nút "Đánh giá" cho sản phẩm chưa đánh giá
KH -> View : 6. Chọn số sao, viết nhận xét, bấm gửi
View -> DG : 7. Gửi đánh giá kèm mã đơn hàng
DG -> DG : 8. Kiểm tra số sao từ 1 đến 5, nhận xét tối đa 2000 ký tự
DG -> DB : 9. Kiểm tra đơn hàng có tồn tại, có thuộc khách đang đăng nhập, đã giao thành công và chứa sản phẩm này
DG -> DB : 10. Kiểm tra đã đánh giá sản phẩm này cho đơn này chưa
DG -> DB : 11. Lưu đánh giá với trạng thái hiển thị, lấy mã khách từ phiên đăng nhập
DG -> DB : 12. Tính lại điểm trung bình và số lượt đánh giá của sản phẩm
DG --> View : 13. Báo "Gửi đánh giá thành công"
View --> KH : 14. Hiện đánh giá mới cùng nút Sửa và Xóa

KH -> View : 15. Bấm "Sửa", đổi số sao hoặc nhận xét
View -> DG : 16. Cập nhật đánh giá (số sao, nhận xét)
DG -> DB : 17. Tìm đánh giá theo mã, kiểm tra có thuộc khách đang đăng nhập không
DG -> DB : 18. Cập nhật số sao, nhận xét và tính lại điểm trung bình sản phẩm
DG --> View : 19. Báo "Cập nhật đánh giá thành công"

KH -> View : 20. Bấm "Xóa", xác nhận
View -> DG : 21. Xóa đánh giá
DG -> DB : 22. Tìm đánh giá theo mã, kiểm tra có thuộc khách đang đăng nhập không
DG -> DB : 23. Xóa đánh giá và tính lại điểm trung bình sản phẩm
DG --> View : 24. Báo "Xóa đánh giá thành công"
@enduml
```

### 2.11 SD-11 — Quản lý thông tin cá nhân

```plantuml
@startuml
title Quản lý thông tin cá nhân
actor "Customer" as KH
participant "Trang tài khoản" as View
participant "Bộ điều khiển xác thực" as Auth
participant "Bộ điều khiển người dùng" as User
participant "CSDL" as DB

KH -> View : 1. Mở "Tài khoản của tôi"
View -> Auth : 2. Lấy thông tin cá nhân
Auth -> DB : 3. Đọc hồ sơ theo người dùng đang đăng nhập
DB --> Auth : 4. Hồ sơ gồm họ tên, email, số điện thoại, mã khách, vai trò, trạng thái
Auth --> View : 5. Hiện thông tin hồ sơ
View -> User : 6. Lấy sổ địa chỉ
User -> DB : 7. Đọc danh sách địa chỉ trong hồ sơ
DB --> User : 8. Danh sách địa chỉ kèm cờ địa chỉ mặc định
User --> View : 9. Hiện sổ địa chỉ

alt Sửa họ tên và số điện thoại
  KH -> View : 10. Nhập họ tên, số điện thoại mới, bấm lưu
  View -> Auth : 11. Cập nhật hồ sơ
  Auth -> DB : 12. Lưu họ tên và số điện thoại
  Auth --> View : 13. Báo "Cập nhật thông tin thành công"
else Đổi mật khẩu
  KH -> View : 14. Nhập mật khẩu hiện tại, mật khẩu mới và xác nhận mật khẩu mới
  View -> Auth : 15. Đổi mật khẩu
  Auth -> Auth : 16. Kiểm tra mật khẩu mới đủ 6 ký tự và khớp với xác nhận
  Auth -> DB : 17. Kiểm tra mật khẩu hiện tại có đúng không
  alt Mật khẩu hiện tại không đúng
    Auth --> View : 18. Báo "Mật khẩu hiện tại không đúng"
  else Mật khẩu hiện tại đúng
    Auth -> DB : 19. Mã hóa và lưu mật khẩu mới
    Auth --> View : 20. Báo "Đổi mật khẩu thành công"
  end
end
@enduml
```

### 2.12 SD-12 — Nhân viên xử lý đơn

```plantuml
@startuml
title Nhân viên xử lý đơn hàng
actor "Nhân viên bán hàng" as NV
participant "Trang đơn hàng" as View
participant "Bộ điều khiển đơn hàng" as Don
participant "CSDL" as DB
participant "Kênh thông báo realtime" as Realtime

NV -> View : 1. Mở danh sách đơn chờ xử lý
View -> Don : 2. Lấy danh sách đơn theo trạng thái
Don -> DB : 3. Truy vấn đơn theo trạng thái, sắp xếp mới nhất trước
DB --> Don : 4. Danh sách đơn hàng
Don --> View : 5. Hiện danh sách đơn
NV -> View : 6. Chọn một đơn xem chi tiết
View -> Don : 7. Lấy chi tiết đơn
Don -> DB : 8. Lấy sản phẩm, địa chỉ giao hàng, thanh toán, lịch sử trạng thái
DB --> Don : 9. Dữ liệu chi tiết đơn
Don --> View : 10. Hiện chi tiết cho nhân viên kiểm tra

alt Duyệt đơn
  NV -> View : 11. Bấm duyệt, chuyển sang ĐÃ XÁC NHẬN
  View -> Don : 12. Cập nhật trạng thái đơn
  Don -> DB : 13. Kiểm tra trạng thái hiện tại và quyền của nhân viên theo máy trạng thái
  Don -> DB : 14. Chuyển đơn sang ĐÃ XÁC NHẬN, ghi lịch sử trạng thái
  Don -> Realtime : 15. Thông báo trạng thái đơn mới cho khách
  Don --> View : 16. Báo cập nhật thành công
else Gửi đơn qua kho
  NV -> View : 17. Bấm gửi đơn qua kho, chuyển sang ĐANG XỬ LÝ
  View -> Don : 18. Gửi đơn qua kho
  Don -> DB : 19. Kiểm tra đơn đang ở trạng thái ĐÃ XÁC NHẬN
  Don -> DB : 20. Chuyển đơn sang ĐANG XỬ LÝ, ghi lịch sử trạng thái
  Don -> Realtime : 21. Thông báo trạng thái đơn mới cho khách
  Don -> Realtime : 22. Thông báo kho có đơn mới cần chuẩn bị
  Don --> View : 23. Báo cập nhật thành công
else Quản trị viên hủy đơn
  actor "Quản trị viên" as Admin
  Admin -> View : 24. Bấm hủy đơn, nhập lý do
  View -> Don : 25. Hủy đơn
  Don -> DB : 26. Kiểm tra quyền hủy theo vai trò và trạng thái đơn
  Don -> DB : 27. Hoàn lại số lượng đã giữ chỗ cho từng sản phẩm trong đơn
  Don -> DB : 28. Chuyển đơn sang ĐÃ HỦY
  Don -> Realtime : 29. Thông báo trạng thái đơn mới cho khách
  Don --> View : 30. Báo cập nhật thành công
end
@enduml
```

### 2.13 SD-13 — Cập nhật trạng thái vận chuyển

```plantuml
@startuml SD_13_Cap_Nhat_Van_Chuyen
title Sequence Diagram SD-13 - Cap nhat trang thai van chuyen (Nhan vien)
autonumber
actor "Nhan vien" as NV
participant ":View\n(ShippingPage)" as View
participant ":ShippingController" as SHC
participant ":ShippingModel" as SHM
participant ":OrderModel" as OM
database "CSDL\n(VanChuyen, DonHang)" as DB
participant ":EmailService" as Mail

NV -> View : 1. Dang nhap + mo don DA_XAC_NHAN
View -> SHC : 2. getReadyToShip()
activate SHC
SHC -> OM : 3. getByStatus('DA_XAC_NHAN')
OM -> DB : 4. SELECT * FROM DonHang WHERE TrangThai=?
DB --> OM : 5. Danh sach don san sang giao
OM --> SHC : 6. orders
SHC --> View : 7. Danh sach
View --> NV : 8. Hien thi
NV -> View : 9. Chon don + nhap ma van don + DVVC + "Xac nhan giao"
View -> SHC : 10. startShipping(MaDH, maVanDon, DVVC)
SHC -> OM : 11. updateStatus(MaDH, 'DANG_GIAO')
OM -> DB : 12. UPDATE DonHang SET TrangThai='DANG_GIAO'
SHC -> SHM : 13. createShipment(MaDH, maVanDon, DVVC)
SHM -> DB : 14. INSERT INTO VanChuyen(MaDH, MaVanDon,\nDVVC, NgayGui)
DB --> SHM : 15. OK
SHC -> Mail : 16. sendShipping(emailKH, maVanDon)
Mail --> NV : 17. (da gui KH)
SHC --> View : 18. "Don dang duoc giao"
View --> NV : 19. Hien thi trang thai moi
opt Don giao thanh cong (shipper bao ve / KH xac nhan)
  NV -> View : 20. Chon don DANG_GIAO + "Hoan thanh"
  View -> SHC : 21. complete(MaDH)
  SHC -> OM : 22. kiemTraDaGiao(MaDH)
  OM -> DB : 23. SELECT TrangThai van chuyen
  DB --> OM : 24. trangThaiVC
  alt Chua giao xong
    OM --> SHC : 25a. false
    SHC --> View : 26a. Bao "Don chua giao xong"
    View --> NV : 26b. Cho them
  else Da giao xong
    SHC -> OM : 27. updateStatus(MaDH, 'HOAN_THANH')
    OM -> DB : 28. UPDATE DonHang SET TrangThai='HOAN_THANH',\nNgayHoanThanh=NOW()
    SHC -> SHM : 29. closeShipment(MaDH)
    SHM -> DB : 30. UPDATE VanChuyen SET NgayNhan=NOW()
    par Cam on + Moi danh gia + Doanh thu
      SHC -> Mail : 31. sendThanks(emailKH, MaDH)
      Mail --> NV : 32. (da gui KH)
    else Cong don vao bao cao doanh thu
      SHC -> DB : 33. UPDATE BaoCaoDoanhThu (cong don)
    else Ghi nhat ky hoan thanh don
      SHC -> DB : 34. INSERT NhatKy('HoanThanhDon')
    end
    SHC --> View : 35. "Hoan thanh don"
    View --> NV : 36. Cap nhat danh sach
  end
end
deactivate SHC
@enduml
```
### 2.14 SD-14 — Quản trị quản lý sản phẩm

```plantuml
@startuml
title Quản trị viên quản lý sản phẩm
actor "Quản trị viên" as Admin
participant "Trang sản phẩm" as View
participant "Bộ điều khiển sản phẩm" as SP
participant "CSDL" as DB
participant "Lưu trữ ảnh" as Store

Admin -> View : 1. Mở quản lý sản phẩm
View -> SP : 2. Lấy danh sách sản phẩm
SP -> DB : 3. Truy vấn sản phẩm + danh mục + vật liệu, kèm số tồn kho
DB --> SP : 4. Danh sách sản phẩm
SP --> View : 5. Hiện danh sách

alt Thêm sản phẩm
  Admin -> View : 6. Nhập SKU, tên, danh mục, chất liệu, môi trường, kích thước, trọng lượng, giá + chọn ảnh
  View -> SP : 7. Gửi thông tin
  SP -> SP : 8. Kiểm tra SKU, tên từ 3 đến 200 ký tự, giá lớn hơn 0, trọng lượng lớn hơn 0
  SP -> Store : 9. Tải ảnh lên
  SP -> DB : 10. Tạo sản phẩm với trạng thái bản nháp, lưu ảnh, khởi tạo tồn kho
  SP --> View : 11. Báo tạo sản phẩm thành công
else Sửa sản phẩm
  Admin -> View : 12. Chọn sản phẩm, chỉnh sửa thông tin
  View -> SP : 13. Gửi thông tin cập nhật
  SP -> DB : 14. Kiểm tra SKU, tên từ 3 đến 200 ký tự, giá lớn hơn 0, trọng lượng lớn hơn 0
  SP -> DB : 15. Cập nhật sản phẩm và ảnh
  SP --> View : 16. Báo cập nhật thành công
else Đổi trạng thái sản phẩm
  Admin -> View : 17. Chọn sản phẩm, bấm phát hành hoặc ẩn
  View -> SP : 18. Đổi trạng thái sản phẩm
  SP -> DB : 19. Kiểm tra phát hành cần có ít nhất 1 ảnh
  alt Chuyển sang đang bán
    SP -> DB : 20. Kiểm tra số tồn kho thực tế
    alt Tồn kho bằng 0
      SP -> DB : 21. Tự chuyển sang hết hàng thay vì đang bán
    else Còn hàng
      SP -> DB : 22. Chuyển sang đang bán
    end
  else Chuyển sang bản nháp hoặc ngừng kinh doanh
    SP -> DB : 23. Lưu trạng thái mới
  end
  SP --> View : 24. Báo cập nhật thành công
else Xóa sản phẩm
  Admin -> View : 25. Chọn sản phẩm, bấm xóa
  View -> SP : 26. Xóa sản phẩm
  SP -> DB : 27. Kiểm tra sản phẩm có tồn tại không
  alt Sản phẩm không tồn tại
    SP --> View : 28. Báo "Không tìm thấy sản phẩm"
  else Sản phẩm tồn tại
    SP -> DB : 29. Xóa sản phẩm khỏi danh mục
    SP --> View : 30. Báo xóa thành công
  end
end
@enduml
```
### 2.15 SD-15 — Quản lý đơn hàng + Thống kê doanh thu

```plantuml
@startuml SD_15_thong_ke
title Quản lý đơn hàng và thống kê doanh thu
autonumber
actor "Quản trị viên" as Admin
participant "Trang thống kê" as View
participant "Bộ điều khiển báo cáo" as BC
participant "Dịch vụ báo cáo" as BS
participant "CSDL" as DB
participant "Dịch vụ biểu đồ" as Chart
participant "Kênh thông báo realtime" as Realtime

Admin -> View : 1. Mở trang thống kê
View -> BC : 2. Yêu cầu dữ liệu báo cáo
activate BC
BC -> BS : 3. Gọi song song 5 nhóm truy vấn thống kê
par Tổng hợp chỉ số
  BS -> DB : 4. Doanh thu hôm nay, số đơn hôm nay, khách mới hôm nay, số sản phẩm sắp hết
  DB --> BS : 5. Số liệu tổng hợp
else Doanh thu theo kỳ
  BS -> DB : 6. Doanh thu 12 tháng gần nhất, hoặc theo từng ngày nếu chọn một tháng
  DB --> BS : 7. Chuỗi số liệu doanh thu
else Số đơn theo trạng thái
  BS -> DB : 8. Đếm số đơn theo từng trạng thái
  DB --> BS : 9. Danh sách trạng thái kèm số đơn
else Sản phẩm bán chạy
  BS -> DB : 10. Tổng số lượng bán của các sản phẩm bán chạy nhất
  DB --> BS : 11. Danh sách sản phẩm kèm số lượng bán
else Doanh thu theo môi trường
  BS -> DB : 12. Tách doanh thu theo môi trường trong nhà và ngoài trời
  DB --> BS : 13. Doanh thu của hai nhóm môi trường
end
BS --> BC : 14. Trả về đầy đủ kết quả 5 nhóm
deactivate BC
BC -> Chart : 15. Đưa số liệu vào biểu đồ đường, cột và tròn
Chart --> BC : 16. Dữ liệu biểu đồ
BC --> View : 17. Trả về thẻ số liệu và dữ liệu các biểu đồ
View --> Admin : 18. Hiện dashboard thống kê

opt Chọn một tháng để xem doanh thu theo ngày
  Admin -> View : 19. Chọn tháng cần xem
  View -> BC : 20. Yêu cầu doanh thu theo ngày trong tháng
  BC -> BS : 21. Truy vấn doanh thu theo từng ngày trong tháng
  BS -> DB : 22. Gộp doanh thu theo ngày
  DB --> BS : 23. Chuỗi số liệu doanh thu theo ngày
  BS --> BC : 24. Kết quả doanh thu theo ngày
  BC --> View : 25. Trả về dữ liệu biểu đồ cột
  View --> Admin : 26. Hiện biểu đồ cột doanh thu theo ngày
end

opt Có đơn hàng mới
  Realtime -> View : 27. Thông báo có đơn hàng mới
  View -> BC : 28. Yêu cầu làm mới toàn bộ số liệu
  BC -> BS : 29. Truy vấn lại 5 nhóm báo cáo
  BS --> BC : 30. Số liệu cập nhật
  BC --> View : 31. Trả về số liệu mới
  View --> Admin : 32. Cập nhật dashboard
end
@enduml
```

### 2.16 SD-16 — Đăng xuất

```plantuml
@startuml SD_16_dang_xuat
title Đăng xuất (thu hồi phiên đăng nhập)
autonumber
actor "Người dùng" as User
participant "Trang web" as View
participant "Bộ điều khiển xác thực" as Auth
participant "CSDL" as DB
participant "Quản lý phiên" as Session

User -> View : Bấm "Đăng xuất"
View -> Auth : Gửi yêu cầu đăng xuất
Auth -> Session : Lấy refresh token trong cookie
Auth -> DB : Thu hồi refresh token
Auth -> Session : Hủy phiên đăng nhập + xóa cookie nhớ đăng nhập
Auth -> DB : Ghi nhật ký đăng xuất
Auth --> View : Chuyển về trang đăng nhập
@enduml
```
### 2.17 SD-17 — Áp mã khuyến mãi lúc checkout

```plantuml
@startuml SD_17_ap_voucher
title Áp mã khuyến mãi lúc thanh toán
autonumber
actor "Khách hàng" as KH
participant "Trang thanh toán" as View
participant "Bộ điều khiển khuyến mãi" as KM
participant "CSDL" as DB

KH -> View : Nhập mã khuyến mãi, bấm áp dụng
View -> KM : Kiểm tra mã + tổng giá trị đơn
KM -> DB : Tìm mã trong CSDL
alt Mã không tồn tại / đang tắt
  KM --> View : Báo "Mã không hợp lệ"
else Có mã
  KM -> KM : Còn hạn, chưa hết lượt dùng, đạt đơn tối thiểu?
  alt Không đạt điều kiện
    KM --> View : Báo lý do không áp được
  else Đạt điều kiện
    alt Loại phần trăm
      KM -> KM : Giảm theo %, không vượt trần
    else Loại số tiền cố định
      KM -> KM : Giảm số tiền cố định, không vượt tổng đơn
    end
    KM -> DB : Lưu mã đã áp vào đơn nháp
    KM --> View : Hiện tổng tiền sau giảm
  end
end
@enduml
```

### 2.18 SD-18 — Admin quản lý mã khuyến mãi

```plantuml
@startuml SD_18_quan_ly_khuyen_mai
title Admin quản lý mã khuyến mãi
autonumber
actor "Quản trị viên" as Admin
participant "Trang khuyến mãi" as View
participant "Bộ điều khiển khuyến mãi" as KM
participant "CSDL" as DB
participant "Bộ điều khiển đơn hàng" as Don

Admin -> View : Mở quản lý khuyến mãi
View -> KM : Lấy danh sách mã
KM -> DB : Truy vấn mã
KM --> View : Hiện danh sách
alt Thêm / sửa mã
  Admin -> View : Nhập mã, loại, giá trị, hạn, đơn tối thiểu, trần, lượt dùng
  View -> KM : Lưu mã
  KM -> KM : Kiểm tra trùng mã, giá trị > 0, ngày hợp lệ
  KM -> DB : Tạo / cập nhật mã
else Bật / tắt mã
  Admin -> View : Bấm bật hoặc tắt
  View -> KM : Đổi trạng thái
  KM -> DB : Cập nhật trạng thái mã
else Xóa mã
  Admin -> View : Chọn mã, bấm xóa
  View -> KM : Xóa mã
  KM -> Don : Mã đã được dùng trong đơn nào chưa?
  Don -> DB : Kiểm tra đơn dùng mã
  alt Đã có đơn dùng
    KM --> View : Không cho xóa, đề xuất tắt mã
  else Chưa có
    KM -> DB : Xóa mã
  end
end
@enduml
```

### 2.19 SD-19 — Xem tồn kho, cảnh báo tồn thấp

```plantuml
@startuml
title Xem danh sách tồn kho và cảnh báo tồn thấp
autonumber
actor "Nhân viên kho / Quản trị viên" as NV
participant "Trang quản lý tồn kho" as View
participant "Bộ điều khiển kho" as Kho
participant "Dịch vụ tồn kho" as IS
participant "CSDL" as DB

NV -> View : 1. Mở trang quản lý tồn kho
View -> Kho : 2. Yêu cầu danh sách tồn kho
Kho -> IS : 3. Lấy danh sách sản phẩm kèm số lượng tồn
IS -> IS : 4. Dọn các bản ghi tồn kho bị trùng sản phẩm
IS -> DB : 5. Truy vấn bản ghi tồn kho theo từng trang
DB --> IS : 6. Danh sách tồn kho kèm số trang
IS --> Kho : 7. Trả về tồn thực tế, số đã giữ, số khả dụng và ngưỡng cảnh báo
Kho --> View : 8. Gửi dữ liệu bảng tồn kho
View --> NV : 9. Hiện bảng tồn kho kèm phân trang

NV -> View : 10. Chuyển sang danh sách sắp hết hàng
View -> Kho : 11. Yêu cầu danh sách sản phẩm sắp hết
Kho -> IS : 12. Lấy sản phẩm có tồn thực tế không vượt quá ngưỡng cảnh báo
IS -> DB : 13. Truy vấn các sản phẩm sắp hết hàng
DB --> IS : 14. Danh sách sản phẩm sắp hết
IS --> Kho : 15. Trả về kèm cờ đánh dấu sắp hết
Kho --> View : 16. Gửi dữ liệu danh sách cảnh báo
View --> NV : 17. Hiện danh sách sản phẩm sắp hết hàng

NV -> View : 18. Chọn một sản phẩm, bấm "Chi tiết sản phẩm"
View -> Kho : 19. Yêu cầu thông tin tồn kho của sản phẩm
Kho -> IS : 20. Lấy bản ghi tồn kho của sản phẩm
IS -> DB : 21. Truy vấn bản ghi tồn kho theo sản phẩm
DB --> IS : 22. Bản ghi tồn kho
IS --> Kho : 23. Trả về thông tin tồn của sản phẩm
Kho --> View : 24. Gửi dữ liệu chi tiết tồn kho
View --> NV : 25. Hiện tồn thực tế, số đã giữ, số khả dụng và ngưỡng cảnh báo
@enduml
```


### 2.20 SD-20 — Xem lịch sử thay đổi tồn kho và tải file minh chứng

```plantuml
@startuml SD_20_lich_su_minh_chung
title Xem lịch sử thay đổi tồn kho và tải file minh chứng
autonumber
actor "Nhân viên kho / Quản trị viên" as NV
participant "Trang quản lý tồn kho" as View
participant "Bộ điều khiển kho" as Kho
participant "Dịch vụ tồn kho" as IS
participant "CSDL" as DB
participant "Kho lưu trữ file minh chứng" as GridFS

NV -> View : 1. Chọn một sản phẩm, bấm "Lịch sử thay đổi"
View -> Kho : 2. Yêu cầu lịch sử thay đổi tồn kho của sản phẩm
Kho -> IS : 3. Lấy lịch sử biến động tồn kho của sản phẩm
IS -> DB : 4. Truy vấn lịch sử theo sản phẩm, mới nhất trước
DB --> IS : 5. Danh sách lịch sử kèm lý do và file minh chứng
IS --> Kho : 6. Trả về lịch sử
Kho --> View : 7. Gửi dữ liệu bảng lịch sử
View --> NV : 8. Hiện thời gian, người thực hiện, loại thao tác, lý do, tồn trước và sau

NV -> View : 9. Sang trang lịch sử tiếp theo
View -> Kho : 10. Yêu cầu lịch sử trang tiếp theo
Kho -> IS : 11. Lấy lịch sử trang kế tiếp
IS --> Kho : 12. Trả về lịch sử trang kế tiếp
Kho --> View : 13. Gửi dữ liệu lịch sử trang kế tiếp
View --> NV : 14. Hiện lịch sử trang kế tiếp

opt Dòng lịch sử có đính kèm file minh chứng
  NV -> View : 15. Bấm nút tải minh chứng ở dòng lịch sử
  View -> Kho : 16. Yêu cầu tải file minh chứng
  Kho -> GridFS : 17. Đọc file Excel theo mã định danh
  GridFS --> Kho : 18. Nội dung file và tên gốc
  Kho --> View : 19. Trả file xuống kèm tên file gốc
  View --> NV : 20. Trình duyệt tải file minh chứng
end
@enduml
```

### 2.21 SD-21 — Tạo chuyến xe giao hàng

```plantuml
@startuml SD_21_tao_chuyen_xe
title Tạo chuyến xe giao hàng
autonumber
actor "Nhân viên kho / Admin" as NV
participant "Trang giao hàng" as View
participant "Bộ điều khiển giao hàng" as GH
participant "CSDL" as DB

NV -> View : Mở trang chuyến xe, bấm tạo chuyến
View -> GH : Lấy đơn đủ điều kiện theo khu vực
GH -> DB : Truy vấn đơn trạng thái PROCESSING
GH --> View : Hiện danh sách đơn + xem trước sức chứa
NV -> View : Tick đơn, chọn tài xế, tối đa 2 nhân viên lắp ráp
View -> GH : Kiểm tra sức chứa
GH -> GH : Tính tổng kg, tổng m3, kích thước lớn nhất
alt Vượt sức chứa xe
  GH --> View : Báo chiều vượt (kg / m3 / cm), yêu cầu bớt đơn
else Đủ chứa
  NV -> View : Bấm xác nhận tạo chuyến
  View -> GH : Tạo chuyến xe
  GH -> DB : Tạo chuyến (PLANNING) + gán đơn, tài xế
  GH --> View : Hiện mã chuyến xe
end
@enduml
```

### 2.22 SD-22 — Giao từng đơn và hoàn thành chuyến

```plantuml
@startuml SD_22_giao_tung_don
title Giao từng đơn và hoàn thành chuyến
autonumber
actor "Nhân viên kho / Tài xế" as NV
participant "Trang chi tiết chuyến" as View
participant "Bộ điều khiển giao hàng" as GH
participant "CSDL" as DB

NV -> View : Bấm bắt đầu giao
View -> GH : Chuyến sang ĐANG GIAO
GH -> DB : Cập nhật chuyến + các đơn sang SHIPPING
NV -> View : Chọn từng đơn, cập nhật kết quả
alt Đã đến nơi
  GH -> DB : Ghi nhận thời gian đến
else Giao thành công
  GH -> DB : Chuyển đơn sang ĐÃ GIAO
else Không liên lạc được
  GH -> DB : Ghi nhận chờ xác nhận cuối
else Hoãn giao
  NV -> View : Chọn 1 trong 6 lý do + ngày giao lại 1-7 ngày
  GH -> DB : Chuyển đơn sang HOÃN GIAO + lưu ngày hẹn
else Giao thất bại
  GH -> DB : Chuyển đơn sang TRẢ HÀNG, không giao lại
end
GH -> DB : Còn đơn chưa xử lý trong chuyến?
alt Còn đơn
  GH --> View : Chờ xử lý đơn tiếp theo
else Hết đơn
  GH -> DB : Chuyến sang HOÀN THÀNH + cộng doanh thu
  GH --> View : Hiện tổng kết chuyến xe
end
@enduml
```
### 2.23 SD-23 — In phiếu giao hàng / biên nhận thu tiền

```plantuml
@startuml SD_23_in_phieu
title In phiếu giao hàng và biên nhận thu tiền
autonumber
actor "Nhân viên bán hàng / Nhân viên kho / Quản trị viên" as NV
participant "Trang chi tiết đơn hàng" as View
participant "Thành phần dựng phiếu" as Doc
participant "Hộp thoại xem trước" as Modal
participant "Trình duyệt" as Browser

NV -> View : 1. Mở chi tiết đơn hàng
View -> View : 2. Lấy thông tin đơn hàng kèm sản phẩm, địa chỉ giao hàng và thông tin thanh toán
View --> NV : 3. Hiện thông tin đơn hàng cùng các nút thao tác

NV -> View : 4. Bấm "In phiếu giao hàng"
View -> Modal : 5. Mở hộp thoại xem trước phiếu giao hàng
Modal -> Doc : 6. Dựng nội dung phiếu giao hàng
Doc -> Doc : 7. Lấy mã đơn, ngày đặt, ngày in, trạng thái đơn và trạng thái thanh toán
Doc -> Doc : 8. Lấy tên khách hàng, số điện thoại và địa chỉ giao hàng
Doc -> Doc : 9. Lập bảng sản phẩm gồm mã, tên, mã kho, số lượng, đơn giá và thành tiền
Doc -> Doc : 10. Tính tổng tiền hàng, tiền giảm giá và tổng thanh toán
Doc -> Doc : 11. Vẽ hai ô chữ ký người giao hàng và người nhận hàng
Doc --> Modal : 12. Trả về nội dung phiếu giao hàng
Modal --> NV : 13. Hiện bản xem trước cùng nút "In phiếu giao hàng"

NV -> Modal : 14. Bấm nút in
Modal -> Browser : 15. Yêu cầu trình duyệt in nội dung phiếu giao hàng
Browser --> NV : 16. Mở hộp thoại in của trình duyệt để chọn máy in
NV -> Modal : 17. Bấm "Đóng"
Modal --> View : 18. Đóng hộp thoại xem trước

NV -> View : 19. Bấm "In biên nhận thu tiền"
View -> Modal : 20. Mở hộp thoại xem trước biên nhận thu tiền
Modal -> Doc : 21. Dựng nội dung biên nhận thu tiền
Doc -> Doc : 22. Lấy mã đơn, ngày đơn, tên khách hàng và địa chỉ giao hàng
Doc -> Doc : 23. Lập bảng sản phẩm gồm số thứ tự, tên, mã kho, số lượng và thành tiền
Doc -> Doc : 24. Tính tổng số lượng sản phẩm và tổng tiền hàng
Doc -> Doc : 25. Đánh dấu hình thức thanh toán đã chọn
Doc -> Doc : 26. Đổi tổng tiền sang chữ tiếng Việt
Doc -> Doc : 27. Chèn mã QR chuyển khoản và ba ô chữ ký khách hàng, nhân viên giao hàng và kế toán
Doc --> Modal : 28. Trả về nội dung biên nhận thu tiền
Modal --> NV : 29. Hiện bản xem trước cùng nút "In biên nhận"

NV -> Modal : 30. Bấm nút in
Modal -> Browser : 31. Yêu cầu trình duyệt in nội dung biên nhận thu tiền
Browser --> NV : 32. Mở hộp thoại in của trình duyệt để chọn máy in
NV -> Modal : 33. Bấm "Đóng"
Modal --> View : 34. Đóng hộp thoại xem trước
@enduml
```
---

## 3. Activity Diagram (33 lược đồ)
### 3.1 AD-01 — Đăng ký tài khoản

```plantuml
@startuml AD_01_Dang_Ky_Tai_Khoan
title Activity Diagram 01 - Đăng ký tài khoản (Khách hàng)

|Khách hàng|
start
:Truy cập trang Đăng ký;
:Nhập họ tên, email,\nsố điện thoại và mật khẩu;
:Nhập lại mật khẩu để xác nhận;
:Tick đồng ý Chính sách bảo mật\nvà Điều khoản sử dụng;
:Nhấn nút "Gửi mã xác nhận";

|Hệ thống|
:Tiếp nhận yêu cầu gửi mã xác nhận;

repeat
  :Kiểm tra tính hợp lệ:\n- Email có đúng định dạng không\n- Mật khẩu tối thiểu 8 ký tự\n- 2 mật khẩu có khớp không\n- Họ tên tối thiểu 2 ký tự\n- Số điện thoại đúng định dạng;
  if (Dữ liệu có hợp lệ?) then (Không)
    :Gán lỗi tương ứng cho từng trường\nvà trả về cho người dùng;
    |Khách hàng|
    :Xem thông báo lỗi;
    :Chỉnh sửa lại thông tin;
    |Hệ thống|
  else (Có)
  endif
repeat while (Dữ liệu còn bị lỗi?) is (Có) not (Không)

if (Đã đồng ý chính sách?) then (Không)
  :Thông báo "Bạn cần đồng ý\nChính sách bảo mật để tiếp tục";
  |Khách hàng|
  :Xem thông báo;
  :Tick đồng ý chính sách;
  |Hệ thống|
  -> [Kiểm tra lại];
  stop
else (Có)
endif

:Kiểm tra email đã tồn tại trong CSDL;
if (Email đã tồn tại?) then (Có)
  :Thông báo "Email đã được sử dụng";
  |Khách hàng|
  :Xem thông báo;
  :Nhập lại email khác;
  |Hệ thống|
  -> [Kiểm tra lại];
  stop
else (Không)
endif

:Tạo mã xác nhận 6 số ngẫu nhiên\nvới thời hạn 5 phút;
:Lưu mã xác nhận vào CSDL;
:Gửi email chứa mã xác nhận\ntới người dùng;

|Khách hàng|
:Mở hộp thư;
:Nhận và nhập mã xác nhận;
:Nhấn nút "Xác nhận";

|Hệ thống|
:Kiểm tra mã xác nhận\nđúng, còn hạn và chưa vượt 5 lần thử;
if (Mã xác nhận hợp lệ?) then (Không)
  :Thông báo mã sai hoặc đã hết hạn,\ncho phép nhập lại;
  |Khách hàng|
  :Xem thông báo lỗi;
  :Nhập lại mã xác nhận;
  |Hệ thống|
  -> [Kiểm tra lại];
  stop
else (Có)
endif

:Cấp mã xác nhận dùng một lần\ncho bước đăng ký;
:Tạo tài khoản mới trong CSDL\nvới vai trò = KHÁCH HÀNG\nvà trạng thái = ĐANG HOẠT ĐỘNG;
:Mã hóa mật khẩu trước khi lưu;
:Cấp token đăng nhập cho khách;

|Khách hàng|
:Thông báo đăng ký thành công;
:Đăng nhập vào hệ thống;
stop
@enduml
```

### 3.2 AD-02 — Đăng nhập (Khách hàng)

```plantuml
@startuml AD_02_Dang_Nhap
title Activity Diagram 02 - Đăng nhập (Khách hàng)

|Khách hàng|
start
:Truy cập trang Đăng nhập;
:Nhập email và mật khẩu;
:Nhấn nút "Đăng nhập";

|Hệ thống|
:Kiểm tra định dạng email\nvà mật khẩu tối thiểu 8 ký tự;
if (Dữ liệu hợp lệ?) then (Không)
  :Báo lỗi từng trường\nvà yêu cầu nhập lại;
  |Khách hàng|
  :Xem thông báo lỗi;
  :Nhập lại thông tin;
  stop
else (Có)
endif

:Tìm tài khoản theo email trong CSDL;
if (Tìm thấy tài khoản?) then (Không)
  :Thông báo "Email hoặc mật khẩu không đúng";
  |Khách hàng|
  :Xem thông báo lỗi;
  :Nhập lại thông tin;
  stop
else (Có)
endif

:Lấy mật khẩu đã mã hóa\nvà so sánh với mật khẩu người dùng nhập;
if (Mật khẩu đúng?) then (Không)
  :Thông báo "Email hoặc mật khẩu không đúng";
  |Khách hàng|
  :Xem thông báo lỗi;
  :Nhập lại thông tin;
  stop
else (Có)
endif

:Tạo token truy cập và token làm mới;
:Lưu token làm mới vào tài khoản\nđể có thể thu hồi;
:Lưu token và thông tin người dùng\nvào bộ nhớ đệm trình duyệt;
:Ghi nhận đăng nhập thành công vào log hệ thống;

|Khách hàng|
:Chuyển tới trang chủ\nhoặc trang đang truy cập trước đó;
:Thấy thông báo đăng nhập thành công;

|Tiến trình nền|
:Tự động làm mới token khi hết hạn\nbằng token làm mới;

|Khách hàng|
:Tiếp tục sử dụng hệ thống;
stop
@enduml
```

### 3.3 AD-03 — Quên mật khẩu

```plantuml
@startuml
title Activity Diagram 03 - Quên mật khẩu / Đặt lại mật khẩu

|Đối tượng đăng nhập|
start
:Truy cập trang Quên mật khẩu;
:Nhập email đã đăng ký;
:Nhấn nút "Gửi mã xác thực";

|Hệ thống|
:Kiểm tra email có tồn tại\ntrong CSDL không?;
if (Email tồn tại?) then (Không)
  :Thông báo "Email không tồn tại\nhoặc chưa đăng ký";
  |Đối tượng đăng nhập|
  :Nhập lại email khác;
  stop
else (Có)
endif

:Tạo mã OTP ngẫu nhiên\n(thời hạn 5 phút);
:Lưu mã OTP vào CSDL\nkèm thời gian hết hạn;
:Gửi email chứa mã OTP;
:Thông báo "Đã gửi mã xác nhận đến email của bạn";

|Đối tượng đăng nhập|
:Mở hộp thư;
:Nhập mã OTP;
:Nhấn "Xác nhận";

|Hệ thống|
:Kiểm tra OTP có tồn tại,\nchưa hết hạn và chưa dùng?;
if (OTP hợp lệ?) then (Không)
  :Thông báo "Mã không đúng\nhoặc đã hết hạn";
  |Đối tượng đăng nhập|
  :Yêu cầu gửi lại mã;
  stop
else (Có)
endif

:Xóa mã OTP đã sử dụng;
:Chuyển sang bước đặt mật khẩu mới;

|Đối tượng đăng nhập|
:Nhập mật khẩu mới;
:Nhập lại mật khẩu mới;
:Nhấn "Lưu";

|Hệ thống|
:Kiểm tra mật khẩu mới\nđủ mạnh và 2 lần nhập\ncó khớp nhau?;

if (Mật khẩu hợp lệ?) then (Không)
  :Thông báo lỗi;
  |Đối tượng đăng nhập|
  :Nhập lại mật khẩu;
  |Hệ thống|
  :Kiểm tra lại;
  stop
else (Có)
endif

:Cập nhật mật khẩu mới\n(mã hóa trước khi lưu);
:Ghi log bảo mật;
:Thông báo "Đổi mật khẩu thành công";

|Đối tượng đăng nhập|
:Đăng nhập với mật khẩu mới;
stop
@enduml
```

### 3.4 AD-04 — Tìm kiếm và lọc sản phẩm

```plantuml
@startuml
title Activity Diagram 04 - Tìm kiếm và lọc sản phẩm (Khách hàng)

|Khách hàng|
start
:Truy cập trang Danh sách sản phẩm (Tất cả sản phẩm);
:Nhập từ khóa tìm kiếm\n(tên sản phẩm, mô tả hoặc mã sản phẩm);
:Chọn các tiêu chí lọc:\n- Danh mục\n- Môi trường sử dụng\n- Phòng hoặc khu vực\n- Khoảng giá\n- Loại chất liệu gỗ;
:Chọn cách sắp xếp kết quả;
:Tiêu chí lọc được lưu vào địa chỉ trang;
:Nhấn nút "Áp dụng";

|Hệ thống|
:Tiếp nhận các tiêu chí lọc\nvà trang hiện tại;
:Chỉ lấy sản phẩm đang bán\nvà khớp từ khóa\ntrên tên, mô tả, mã sản phẩm;
:Áp dụng bộ lọc danh mục,\nmôi trường, phòng và loại gỗ;
:Truy vấn CSDL collection sản phẩm;
:Kiểm tra khoảng giá theo giá\nthực tế sau khi áp dụng khuyến mãi;
:Sắp xếp kết quả theo tiêu chí đã chọn;
:Chia kết quả theo trang\n(mỗi trang 10 sản phẩm);
:Tính tổng số trang và tổng số kết quả;

if (Có kết quả?) then (Không)
  :Hiển thị thông báo\n"Không có sản phẩm nào phù hợp\nvới bộ lọc hiện tại";
  |Khách hàng|
  :Xem thông báo;
  :Nới lỏng tiêu chí lọc\nhoặc xóa bộ lọc;
  |Hệ thống|
  -> [Tiếp nhận các tiêu chí lọc];
  stop
else (Có)
endif

:Hiển thị lưới sản phẩm kết quả\nkèm số trang và tổng số kết quả;

|Khách hàng|
:Xem danh sách kết quả;
if (Cần thao tác tiếp theo?) then (Có)
  :Chọn thao tác:\n- Đổi bộ lọc\n- Chuyển trang\n- Xem chi tiết sản phẩm;
  |Hệ thống|
  :Thực hiện lại truy vấn\nhoặc tải trang tương ứng;
  -> [Hiển thị lưới sản phẩm kết quả];
  |Khách hàng|
  :Xem kết quả mới;
else (Không)
  :Tiếp tục duyệt danh sách;
endif
stop
@enduml
```

### 3.5 AD-05 — Xem chi tiết sản phẩm

```plantuml
@startuml
title Activity Diagram 05 - Xem chi tiết sản phẩm (Khách hàng)

|Khách hàng|
start
:Truy cập trang danh sách\nhoặc nhận link sản phẩm;
:Nhấn vào một sản phẩm\nmuốn xem;

|Hệ thống|
:Lấy mã sản phẩm từ địa chỉ trang;
:Truy vấn CSDL collection sản phẩm;
if (Tìm thấy sản phẩm?) then (Không)
  :Hiển thị trang lỗi\n"Không tìm thấy sản phẩm";
  |Khách hàng|
  :Quay lại trang danh sách;
  stop
else (Có)
endif

|Hệ thống|
:Lấy thông tin sản phẩm:\n- Tên, mã sản phẩm\n- Giá bán và giá sau khuyến mãi\n- Mô tả chi tiết\n- Danh mục thuộc về\n- Loại chất liệu gỗ\n- Kích thước, khối lượng\n- Màu sắc, hoàn thiện\n- Thời gian bảo hành\n- Danh sách hình ảnh;
:Lấy số lượng tồn kho\nvà xác định trạng thái\n(còn hàng hoặc hết hàng);
:Truy vấn danh sách đánh giá\nvà bình luận của sản phẩm;
:Truy vấn danh sách sản phẩm liên quan\n(cùng danh mục hoặc cùng chất liệu);

:Hiển thị trang chi tiết sản phẩm:\nSlide hình ảnh + thông tin\n+ nút "Thêm vào giỏ hàng" và "Mua ngay";
:Hiển thị phần đánh giá,\nbình luận và sản phẩm liên quan;

|Khách hàng|
:Xem thông tin, hình ảnh\nvà bình luận của sản phẩm;

if (Muốn thực hiện thao tác nào?) then (Thêm vào giỏ hàng)
  :Chọn số lượng;
  -> [Thêm vào giỏ hàng];
elseif (Đặt hàng ngay) then (Mua ngay)
  :Chọn số lượng;
  -> [Thực hiện đặt hàng];
elseif (Viết đánh giá) then (Viết nhận xét)
  -> [Đánh giá & bình luận];
else (Chỉ xem)
  :Tiếp tục duyệt sản phẩm khác;
endif
stop
@enduml
```

### 3.6 AD-06 — Thêm sản phẩm vào giỏ hàng

```plantuml
@startuml
title Activity Diagram 06 - Thêm sản phẩm vào giỏ hàng (Khách hàng)

|Khách hàng|
start
:Chọn sản phẩm muốn mua\n(từ trang chi tiết sản phẩm);
:Chọn số lượng cần mua\n(tối thiểu 1 sản phẩm);
:Nhấn nút "Thêm vào giỏ hàng";

|Hệ thống|
if (Đã đăng nhập?) then (Không)
  :Thông báo "Vui lòng đăng nhập\nđể thêm vào giỏ hàng";
  :Chuyển khách tới trang đăng nhập;
  stop
else (Có)
endif

if (Số lượng yêu cầu\nhợp lệ?) then (Không)
  :Thông báo "Số lượng phải\nlớn hơn 0";
  stop
else (Có)
endif

:Truy vấn thông tin sản phẩm\nvà kiểm tra đang được bán;

if (Sản phẩm tồn tại và\nđang được bán?) then (Không)
  :Thông báo "Sản phẩm không\nkhả dụng để mua";
  stop
else (Có)
endif

:Truy vấn tồn kho và tính\nsố lượng còn có thể bán\n= tồn kho - số lượng đã đặt trước;

if (Số lượng khách chọn\nvượt quá tồn kho?) then (Có)
  :Thông báo "Số lượng yêu cầu\nvượt quá số lượng còn trong kho";
  stop
else (Không)
endif

:Tìm dòng giỏ hàng của\nsản phẩm trong giỏ tài khoản;

if (Sản phẩm đã có\ntrong giỏ hàng?) then (Có)
  :Cộng dồn số lượng vào\ndòng giỏ hàng đã có;
else (Không)
  :Tạo dòng giỏ hàng mới gồm:\nmã sản phẩm, tên, ảnh,\nđơn giá, số lượng;
endif

:Lấy đơn giá hiện tại\n(giá khuyến mãi nếu có,\nngược lại giá bán);
:Tính thành tiền của dòng\n= số lượng x đơn giá;
:Tính lại tổng tiền toàn giỏ hàng;
:Lưu giỏ hàng vào CSDL;
:Cập nhật số lượng trên\nbiểu tượng giỏ hàng;
:Hiển thị thông báo\n"Đã thêm vào giỏ hàng thành công";

|Khách hàng|
:Xem thông báo và\nbiểu tượng giỏ hàng;

if (Đi tiếp thanh toán?) then (Có)
  :Nhấn nút "Xem giỏ hàng"\nhoặc "Thanh toán";
else (Không)
  :Tiếp tục duyệt sản phẩm;
endif
stop
@enduml
```

### 3.7 AD-07 — Cập nhật giỏ hàng

```plantuml
@startuml
title Activity Diagram 07 - Cập nhật giỏ hàng (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Mở trang "Giỏ hàng";

|Hệ thống|
:Kiểm tra người dùng đã đăng nhập chưa?;
if (Đã đăng nhập?) then (Không)
  :Chuyển tới trang Đăng nhập;
  stop
else (Có)
endif

:Truy vấn giỏ hàng của tài khoản\n(tự tạo nếu chưa có);
:Làm mới giá từng dòng giỏ hàng\ntheo danh mục sản phẩm hiện tại;
:Tính lại thành tiền từng dòng\nvà tổng tiền toàn giỏ;
:Hiển thị danh sách sản phẩm trong giỏ:\n- Hình ảnh, tên sản phẩm\n- Đơn giá, số lượng, thành tiền\n- Tổng số lượng hàng;

|Khách hàng|
:Xem giỏ hàng;
:Chọn thao tác muốn thực hiện;

|Hệ thống|
if (Thao tác là gì?) then (Tăng số lượng)
  :Tăng số lượng của dòng lên 1;
  :Kiểm tra số lượng mới có vượt\nsố lượng còn có thể bán không?;
  if (Vượt số lượng còn có?) then (Có)
    :Thông báo "Số lượng yêu cầu vượt quá\nsố lượng còn có trong kho";
    stop
  else (Không)
    :Ghi nhận số lượng mới\nvà tính lại thành tiền;
  endif
elseif (Giảm số lượng) then (Giảm số lượng)
  :Giảm số lượng của dòng;
  if (Số lượng còn lại bằng 0?) then (Có)
    :Xóa dòng sản phẩm khỏi giỏ hàng;
    :Tính lại tổng tiền toàn giỏ;
    :Thông báo "Đã xóa sản phẩm khỏi giỏ hàng";
  else (Không)
    :Ghi nhận số lượng mới\nvà tính lại thành tiền;
  endif
elseif (Xóa sản phẩm) then (Xóa sản phẩm)
  :Xóa dòng giỏ hàng khỏi CSDL;
  :Tính lại tổng tiền toàn giỏ;
  :Thông báo "Đã xóa sản phẩm khỏi giỏ hàng";
elseif (Chọn để thanh toán) then (Chọn để thanh toán)
  :Đánh dấu các dòng được khách chọn\nđể thanh toán;
else (Xóa toàn bộ giỏ hàng)
  :Xóa toàn bộ dòng sản phẩm\ntrong giỏ hàng;
  :Đặt tổng tiền giỏ hàng về 0;
endif

|Hệ thống|
:Lưu thay đổi vào CSDL;
:Cập nhật giao diện giỏ hàng\nkhông tải lại trang;

|Khách hàng|
:Xem giỏ hàng đã cập nhật;
if (Muốn đặt hàng?) then (Có)
  :Nhấn nút "Tiến hành thanh toán";
  -> [Đặt hàng và thanh toán];
else (Không)
  :Tiếp tục mua sắm;
endif
stop
@enduml
```

### 3.8 AD-08 — Đặt hàng và thanh toán

```plantuml
@startuml
title Activity Diagram 08 - Đặt hàng và thanh toán (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Mở giỏ hàng và tick chọn\ncác sản phẩm muốn mua;
:Nhấn nút "Tiến hành Checkout";

|Hệ thống|
:Truy vấn giỏ hàng của khách;
if (Giỏ hàng có sản phẩm?) then (Không)
  :Thông báo "Giỏ hàng đang trống";
  stop
else (Có)
endif

|Khách hàng|
:Chọn địa chỉ giao hàng\n(địa chỉ đã lưu hoặc nhập địa chỉ mới);
:Chọn phương thức thanh toán:
- COD - thanh toán khi nhận hàng
- Sandbox Card - thẻ (mô phỏng)
- Sandbox Wallet - ví điện tử (mô phỏng);
:Nhập ghi chú cho đơn hàng (nếu có);
:Tick đồng ý Chính sách bảo mật\nvà Chính sách vận chuyển;
if (Đã đồng ý?) then (Không)
  :Thông báo "Bạn cần đồng ý\nChính sách bảo mật để đặt hàng";
  -> [Tick đồng ý chính sách];
else (Có)
endif
:Nhấn nút "Đặt hàng";

|Hệ thống|
:Kiểm tra địa chỉ giao hàng\ncó thuộc hồ sơ khách hàng không;
if (Địa chỉ hợp lệ?) then (Không)
  :Thông báo "Không tìm thấy địa chỉ\ngiao hàng trong hồ sơ";
  stop
else (Có)
endif

:Tính phí vận chuyển theo khoảng cách\ntừ địa chỉ giao hàng;
if (Khu vực được hỗ trợ?) then (Không)
  :Thông báo "Khu vực chưa được hỗ trợ\ntính phí ship";
  stop
else (Có)
endif

if (Có mã khuyến mãi?) then (Có)
  :Kiểm tra mã khuyến mãi:
- Tồn tại và đang hoạt động
- Còn hiệu lực theo thời gian
- Đạt đơn hàng tối thiểu
- Chưa vượt giới hạn lượt dùng;
  if (Mã hợp lệ?) then (Không)
    :Thông báo "Mã khuyến mãi không hợp lệ";
    stop
  else (Có)
  endif
  :Tính chiết khấu theo loại mã:
- Phần trăm: tổng x % (có trần)
- Số tiền cố định (không vượt tổng đơn);
else (Không)
endif

:Giữ chỗ tồn kho (reserve)\ncho từng sản phẩm trong đơn;
if (Giữ chỗ tồn kho thành công?) then (Không)
  :Hoàn trả lại các lượt đã giữ chỗ\n(compensating rollback);
  :Thông báo "Không đủ hàng trong kho";
  stop
else (Có)
endif

:Sinh mã đơn hàng theo định dạng\nORD-ngày-thứ tự;
:Tạo bản ghi đơn hàng với:
- Danh sách sản phẩm và giá tại thời điểm đặt
- Địa chỉ giao hàng
- Tổng tiền, phí vận chuyển, chiết khấu
- Trạng thái = PENDING
- Lịch sử trạng thái đầu tiên;
:Tạo bản ghi thanh toán:
- COD: chờ thanh toán
- Sandbox: thành công ngay;
:Cập nhật trạng thái thanh toán của đơn;
:Tăng số lượt đã dùng của mã khuyến mãi;
:Xóa các sản phẩm đã đặt\nkhỏi giỏ hàng;
:Gửi thông báo realtime cho Sales và Admin\ncó đơn hàng mới;
:Trả về thông tin đơn hàng\ncho khách hàng;

|Khách hàng|
:Xem mã đơn hàng và trạng thái\n"Chờ xác nhận";
:Tiếp tục mua sắm hoặc về trang chủ;
stop
@enduml
```

### 3.9 AD-09 — Lịch sử & theo dõi đơn hàng

```plantuml
@startuml
title Activity Diagram 09 - Xem lịch sử và theo dõi trạng thái đơn hàng (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Đăng nhập vào hệ thống;
:Điều hướng tới trang\n"Đơn hàng của tôi";

|Hệ thống|
:Truy vấn danh sách đơn hàng\ncủa khách hàng;
:Sắp xếp đơn hàng mới nhất lên đầu;
:Phân trang danh sách đơn hàng;
:Hiển thị danh sách đơn hàng:
- Mã đơn, ngày đặt
- Tên sản phẩm, tổng tiền
- Trạng thái đơn hàng;

|Khách hàng|
:Xem danh sách đơn hàng;
if (Muốn lọc đơn hàng?) then (Có)
  :Chọn trạng thái đơn hàng;
  |Hệ thống|
  :Truy vấn lại theo trạng thái đã chọn;
  :Hiển thị kết quả lọc;
  |Khách hàng|
  :Xem kết quả lọc;
endif

:Nhấn vào một đơn hàng\nđể xem chi tiết;

|Hệ thống|
:Truy vấn chi tiết đơn hàng:
- Danh sách sản phẩm, số lượng, đơn giá
- Địa chỉ giao hàng
- Phương thức và trạng thái thanh toán
- Mã khuyến mãi và chiết khấu;
:Truy vấn lịch sử trạng thái đơn hàng\nvà các cập nhật vận chuyển;
:Hiển thị dòng thời gian\ntrạng thái đơn hàng;

|Khách hàng|
:Xem chi tiết đơn hàng và\ntiến trình vận chuyển;
if (Đơn ở trạng thái\n"Chờ xác nhận" hoặc\n"Đã xác nhận"?) then (Có)
  :Nhấn nút "Huỷ đơn hàng";
  :Chọn lý do huỷ;
  :Xác nhận huỷ;
  |Hệ thống|
  :Chuyển đơn hàng sang trạng thái\n"Đã huỷ";
  :Hoàn trả tồn kho và hoàn tiền\n(nếu có mã khuyến mãi thì trừ lượt dùng);
  :Gửi thông báo realtime\ncho khách hàng;
  |Khách hàng|
  :Xem kết quả huỷ đơn;
else (Không)
  :Theo dõi trạng thái và\ntiến trình vận chuyển;
endif

|Hệ thống|
:Cập nhật trạng thái đơn hàng tự động\nqua thông báo realtime;

|Khách hàng|
:Nhận thông báo khi trạng thái\nđơn hàng thay đổi;
stop
@enduml
```

### 3.10 AD-10 — Sản phẩm liên quan

```plantuml
@startuml AD_10_San_Pham_Lien_Quan
title Activity Diagram 10 - Xem sản phẩm liên quan (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Mở trang chi tiết một sản phẩm;

|Hệ thống|
:Truy vấn thông tin sản phẩm
và trạng thái tồn kho;
:Truy vấn danh sách sản phẩm liên quan:
- Cùng danh mục, ưu tiên cùng môi trường
và phòng, rồi cùng chất liệu
- Chỉ lấy sản phẩm đang bán
- Không lấy chính sản phẩm đang xem;
:Sắp xếp kết quả theo mức độ liên quan\nrồi theo điểm đánh giá;
:Hiển thị lưới tối đa 8 sản phẩm liên quan;

|Khách hàng|
:Xem các sản phẩm liên quan;
if (Chọn một sản phẩm liên quan?) then (Có)
  :Nhấn vào sản phẩm liên quan;
  -> [Xem chi tiết sản phẩm];
else (Không)
  :Tiếp tục duyệt trang hiện tại;
endif
stop
@enduml
```

### 3.11 AD-11 — Quản lý sản phẩm

```plantuml
@startuml AD_11_Quan_Ly_San_Pham
title Activity Diagram 11 - Quản lý sản phẩm (Quản trị viên nội dung)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Quản trị viên nội dung|
start
:Đăng nhập hệ thống bằng\ntài khoản quản trị;
:Truy cập Trang quản trị;
:Chọn menu "Sản phẩm";

|Hệ thống|
:Kiểm tra quyền quản lý sản phẩm;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

:Truy vấn CSDL collection sản phẩm
kèm thông tin danh mục và chất liệu;
:Hiển thị danh sách sản phẩm kèm phân trang;

|Quản trị viên nội dung|
:Xem danh sách sản phẩm;
:Chọn thao tác cần thực hiện;

if (Thao tác là gì?) then (Thêm sản phẩm mới)
  |Quản trị viên nội dung|
  :Nhấn nút "Thêm sản phẩm";
  :Nhập thông tin sản phẩm:
- Tên, mã sản phẩm, danh mục
- Giá bán, giá khuyến mãi
- Mô tả chi tiết
- Chất liệu gỗ, kích thước, khối lượng
- Màu sắc, hoàn thiện
- Môi trường, phòng
- Thời gian bảo hành;
  :Chọn và tải lên nhiều hình ảnh;
  :Nhấn nút "Lưu";
  |Hệ thống|
  -> [Kiểm tra dữ liệu sản phẩm];
elseif (Sửa sản phẩm) then (Cập nhật)
  |Quản trị viên nội dung|
  :Chọn sản phẩm cần sửa;
  :Nhấn nút "Sửa";
  |Hệ thống|
  :Tải dữ liệu sản phẩm lên form;
  |Quản trị viên nội dung|
  :Chỉnh sửa thông tin cần thay đổi;
  :Thêm hoặc xóa hình ảnh;
  :Nhấn nút "Lưu thay đổi";
  |Hệ thống|
  -> [Kiểm tra dữ liệu sản phẩm];
elseif (Đổi trạng thái) then (Đổi trạng thái)
  |Quản trị viên nội dung|
  :Chọn sản phẩm;
  :Chọn trạng thái mới;
  |Hệ thống|
  :Kiểm tra điều kiện chuyển trạng thái;
  if (Đủ điều kiện?) then (Không)
    :Thông báo lỗi\n(ví dụ phải có ít nhất 1 hình ảnh\nđể chuyển sang đang bán);
    stop
  else (Có)
    :Cập nhật trạng thái sản phẩm
trong CSDL;
    :Thông báo cập nhật thành công;
  endif
else (Xóa sản phẩm)
  |Quản trị viên nội dung|
  :Chọn sản phẩm cần xóa;
  :Nhấn nút "Xóa";
  :Xác nhận xóa;
  |Hệ thống|
  -> [Kiểm tra điều kiện xóa];
endif

|Hệ thống|
:Kiểm tra dữ liệu sản phẩm:
- Tên không rỗng
- Giá bán lớn hơn 0
- Thuộc danh mục hợp lệ;
if (Dữ liệu hợp lệ?) then (Không)
  :Thông báo lỗi từng trường;
  stop
else (Có)
endif

if (Thao tác là xóa?) then (Xóa)
  :Kiểm tra sản phẩm có đang\nnằm trong đơn hàng nào không?;
  if (Có đơn hàng liên quan?) then (Có)
    :Thông báo "Không thể xóa, sản phẩm đang\ncó trong đơn hàng";
    stop
  else (Không)
    :Xóa sản phẩm khỏi CSDL;
  endif
else (Thêm / Sửa)
  :Thêm hoặc cập nhật bản ghi sản phẩm;
  :Khởi tạo bản ghi tồn kho\ncho sản phẩm mới (tồn bắt đầu = 0);
endif

:Thông báo "Cập nhật sản phẩm thành công";
:Hiển thị lại danh sách sản phẩm;

|Quản trị viên nội dung|
:Xem kết quả;
if (Cần quản lý danh mục?) then (Có)
  -> [Quản lý danh mục];
else (Không)
  :Tiếp tục quản lý hoặc đăng xuất;
endif
stop
@enduml
```

### 3.12 AD-12 — Quản lý danh mục

```plantuml
@startuml AD_12_Quan_Ly_Danh_Muc
title Activity Diagram 12 - Quản lý danh mục sản phẩm (Quản trị viên nội dung)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Quản trị viên nội dung|
start
:Đăng nhập hệ thống;
:Truy cập Trang quản trị;
:Chọn menu "Danh mục";

|Hệ thống|
:Kiểm tra quyền quản lý danh mục;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

:Truy vấn CSDL collection danh mục;
:Hiển thị cây danh mục
(danh mục cha và danh mục con);

|Quản trị viên nội dung|
:Xem cây danh mục;
:Chọn thao tác cần thực hiện;

if (Thao tác là gì?) then (Thêm danh mục)
  |Quản trị viên nội dung|
  :Nhấn nút "Thêm danh mục";
  :Nhập tên danh mục;
  :Chọn danh mục cha\n(nếu là danh mục con);
  :Nhập mô tả danh mục;
  :Nhấn nút "Lưu";
  |Hệ thống|
  -> [Kiểm tra danh mục];
elseif (Sửa danh mục) then (Cập nhật)
  |Quản trị viên nội dung|
  :Chọn danh mục cần sửa;
  :Nhấn nút "Sửa";
  |Hệ thống|
  :Tải dữ liệu danh mục lên form;
  |Quản trị viên nội dung|
  :Chỉnh sửa tên, mô tả\nhoặc danh mục cha;
  :Nhấn nút "Lưu thay đổi";
  |Hệ thống|
  -> [Kiểm tra danh mục];
else (Xóa danh mục)
  |Quản trị viên nội dung|
  :Chọn danh mục cần xóa;
  :Nhấn nút "Xóa";
  :Xác nhận xóa;
  |Hệ thống|
  :Kiểm tra danh mục có còn\ndanh mục con không?;
  if (Còn danh mục con?) then (Có)
    :Thông báo "Danh mục còn danh mục con,\nkhông thể xóa";
    stop
  else (Không)
    :Kiểm tra danh mục có đang chứa\nsản phẩm nào không;
    if (Còn sản phẩm?) then (Có)
      :Thông báo "Danh mục đang chứa sản phẩm,\nkhông thể xóa";
      stop
    else (Không)
      :Xóa danh mục khỏi CSDL;
      :Thông báo xóa thành công;
    endif
  endif
endif

|Hệ thống|
:Kiểm tra tính hợp lệ:
- Tên danh mục không rỗng
- Tên không bị trùng
- Danh mục cha không tạo vòng lặp;
if (Dữ liệu hợp lệ?) then (Không)
  :Thông báo lỗi;
  stop
else (Có)
endif

:Lưu hoặc cập nhật danh mục vào CSDL;
:Thông báo "Cập nhật danh mục thành công";
:Hiển thị lại cây danh mục;

|Quản trị viên nội dung|
:Xem danh mục đã cập nhật;
if (Cần quản lý sản phẩm\nthuộc danh mục?) then (Có)
  -> [Quản lý sản phẩm];
else (Không)
  :Tiếp tục quản lý hoặc đăng xuất;
endif
stop
@enduml
```

### 3.13 AD-13 — Quản lý tài khoản Khách hàng

```plantuml
@startuml AD_13_Quan_Ly_Tai_Khoan_Khach_Hang
title Activity Diagram 13 - Xem và xóa tài khoản khách hàng (Sales / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Sales / Admin|
start
:Đăng nhập hệ thống;
:Truy cập Trang quản trị;
:Chọn menu "Quản lý khách hàng";

|Hệ thống|
:Kiểm tra quyền xem khách hàng;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

:Truy vấy CSDL collection người dùng\nlọc theo vai trò khách hàng;
:Tính chỉ số cho từng khách:
- Số đơn hàng đã đặt
- Tổng chi tiêu (chỉ tính đơn đã thanh toán);
:Hiển thị danh sách khách hàng kèm phân trang;

|Sales / Admin|
:Xem danh sách khách hàng;
:Chọn một khách hàng\nđể xem chi tiết;

|Hệ thống|
:Truy vấn hồ sơ khách hàng
và lịch sử đơn hàng;

|Sales / Admin|
:Xem hồ sơ và lịch sử đơn hàng;
if (Cần xóa khách hàng này?) then (Có)
  :Nhấn nút "Xóa";
  :Xác nhận xóa;
  |Hệ thống|
  :Kiểm tra người dùng có đúng\nlà khách hàng không;
  if (Đúng là khách hàng?) then (Không)
    :Thông báo "Không thể xóa\ntài khoản không phải khách hàng";
    stop
  else (Có)
  endif
  :Ẩn danh thông tin cá nhân\ntrong các đơn hàng của khách
(xóa mã khách và thông tin người nhận,\ngiữ lại mã đơn và giá trị đơn
để thống kê doanh thu);
  :Xóa tài khoản khách hàng khỏi CSDL;
  :Thông báo "Đã xóa khách hàng";
else (Không)
  :Quay lại danh sách;
endif
stop
@enduml
```

### 3.14 AD-14 — Quản lý đơn hàng & Thống kê

```plantuml
@startuml AD_14_Quan_Ly_Don_Hang_Thong_Ke
title Activity Diagram 14 - Quản lý đơn hàng và Thống kê doanh thu (Sales / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Sales / Admin|
start
:Đăng nhập hệ thống;
:Truy cập Trang quản trị;

|Hệ thống|
:Kiểm tra quyền xem báo cáo;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

if (Chọn chức năng nào?) then (Quản lý đơn hàng)
  |Sales / Admin|
  :Chọn trạng thái đơn cần xem;
  :Chọn khách hàng hoặc nhập mã đơn\nđể tìm kiếm;
  |Hệ thống|
  :Truy vấn CSDL collection đơn hàng
với điều kiện lọc;
  :Phân trang danh sách đơn hàng;
  :Hiển thị danh sách đơn hàng;
  |Sales / Admin|
  :Chọn một đơn cần xử lý;
  -> [Xử lý đơn hàng];
else (Thống kê doanh thu)
  |Sales / Admin|
  :Mở trang Thống kê;
  :Chọn khoảng thời gian
(tháng và năm cần xem);
  |Hệ thống|
  :Truy vấn CSDL bằng pipeline tổng hợp
theo sự kiện đổi trạng thái đơn hàng
(múi giờ Asia/Ho_Chi_Minh);
  :Tính doanh thu theo từng ngày\ntrong tháng đã chọn;
  :Tính tổng số đơn theo từng trạng thái;
  :Tính danh sách sản phẩm bán chạy nhất;
  :Tính doanh thu theo môi trường sử dụng
(trong nhà và ngoài trời);
  :Tính doanh thu theo danh mục sản phẩm;
  :Hiển thị biểu đồ và số liệu thống kê;
  |Sales / Admin|
  :Xem biểu đồ và số liệu;
  if (Cần xem chi tiết hơn?) then (Có)
    :Chọn một biểu đồ để xem chi tiết;
    |Hệ thống|
    :Truy vấn và trả về dữ liệu chi tiết;
    |Sales / Admin|
    :Xem dữ liệu chi tiết;
  else (Không)
    :Tiếp tục xem thống kê;
  endif
endif

|Sales / Admin|
:Thống kê đã đáp ứng nhu cầu quản lý;
if (Cần thao tác khác?) then (Có)
  -> [Quản lý đơn hàng];
else (Không)
  :Đăng xuất khỏi hệ thống;
endif
stop
@enduml
```

### 3.15 AD-15 — Đăng xuất (thu hồi refresh token)

```plantuml
@startuml AD_15_Dang_Xuat
title Activity Diagram 15 - Đăng xuất (Tất cả vai trò)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Người dùng|
start
:Nhấn nút "Đăng xuất";

|Hệ thống|
:Tiếp nhận yêu cầu đăng xuất;
:Xác thực người dùng đang đăng nhập;
if (Đang đăng nhập?) then (Không)
  :Thông báo phiên đăng nhập\nkhông còn hiệu lực;
  stop
else (Có)
endif

:Thu hồi refresh token\nbằng cách xóa trường token\ntrong hồ sơ người dùng;

|Người dùng|
:Xóa access token và refresh token\nkhỏi bộ nhớ trình duyệt;
:Được chuyển tới trang Đăng nhập\nkèm thông báo "Đăng xuất thành công";
stop
@enduml
```

### 3.16 AD-16 — Quản lý thông tin cá nhân

```plantuml
@startuml AD_16_Quan_Ly_Ca_Nhan
title Activity Diagram 16 - Quản lý thông tin cá nhân (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Đăng nhập hệ thống;
:Mở mục "Tài khoản của tôi";

|Hệ thống|
:Hiển thị thông tin cá nhân:
- Họ tên
- Số điện thoại
- Email (không thể thay đổi)
- Địa chỉ giao hàng mặc định;

|Khách hàng|
:Chọn nhánh chức năng;

if (Nhánh nào?) then (Có)
elseif (Cập nhật hồ sơ) then (Cập nhật hồ sơ)
  |Khách hàng|
  :Nhấn "Chỉnh sửa";
  :Sửa họ tên và số điện thoại;
  :Nhấn nút "Lưu thay đổi";
  |Hệ thống|
  :Kiểm tra họ tên không rỗng\nvà không vượt quá 120 ký tự;
  :Kiểm tra số điện thoại\nkhông vượt quá 20 ký tự;
  if (Dữ liệu hợp lệ?) then (Không)
    :Thông báo lỗi;
  else (Có)
    :Cập nhật hồ sơ người dùng vào CSDL;
    :Thông báo "Cập nhật thông tin thành công";
  endif
elseif (Sổ địa chỉ) then (Sổ địa chỉ)
  |Hệ thống|
  :Truy vấn danh sách địa chỉ giao hàng;
  if (Có địa chỉ nào?) then (Không)
    :Thông báo "Chưa có địa chỉ giao hàng nào";
  else (Có)
    :Hiển thị danh sách địa chỉ\n(kèm đánh dấu mặc định);
  endif
elseif (Đổi mật khẩu) then (Đổi mật khẩu)
  |Khách hàng|
  :Nhập mật khẩu hiện tại,\nmật khẩu mới và xác nhận;
  |Hệ thống|
  :Kiểm tra mật khẩu mới có từ 6 đến 100 ký tự;
  :Kiểm tra mật khẩu mới khớp với xác nhận;
  :Kiểm tra mật khẩu mới khác mật khẩu hiện tại;
  if (Dữ liệu hợp lệ?) then (Không)
    :Thông báo lỗi;
  else (Có)
    :Kiểm tra mật khẩu hiện tại có đúng không;
    if (Mật khẩu hiện tại đúng?) then (Không)
      :Thông báo "Mật khẩu hiện tại không đúng";
    else (Có)
      :Cập nhật mật khẩu mới vào CSDL;
      :Thông báo "Đổi mật khẩu thành công";
    endif
  endif
else (Chỉ xem)
  :Xem lại thông tin đơn hàng;
endif

|Khách hàng|
:Xem hồ sơ mới;
stop
@enduml
```

### 3.17 AD-17 — Áp mã khuyến mãi lúc checkout

```plantuml
@startuml AD_17_Ap_Voucher
title Activity Diagram 17 - Áp mã khuyến mãi lúc thanh toán (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Ở trang thanh toán;
:Nhập mã khuyến mãi;
:Nhấn nút "Áp dụng";

|Hệ thống|
:Tìm mã khuyến mãi trong CSDL
(so khớp không phân biệt hoa thường);
if (Mã tồn tại?) then (Không)
  :Thông báo "Mã khuyến mãi không tồn tại";
  stop
else (Có)
endif

:Kiểm tra trạng thái mã có đang hoạt động không;
if (Mã đang bật?) then (Không)
  :Thông báo "Mã khuyến mãi đã bị vô hiệu hóa";
  stop
else (Có)
endif

:Kiểm tra thời gian hiệu lực của mã;
if (Đã có hiệu lực?) then (Không)
  :Thông báo "Mã khuyến mãi chưa có hiệu lực\nhoặc đã hết hạn";
  stop
else (Có)
endif

:Kiểm tra tổng tiền đơn hàng\ncó đạt mức tối thiểu không;
if (Đạt đơn tối thiểu?) then (Không)
  :Thông báo "Đơn hàng tối thiểu ...\nđể áp dụng mã này";
  stop
else (Có)
endif

:Kiểm tra số lượt đã dùng\ncó vượt giới hạn không;
if (Còn lượt dùng?) then (Không)
  :Thông báo "Mã khuyến mãi đã hết lượt sử dụng";
  stop
else (Có)
endif

if (Loại mã khuyến mãi?) then (Phần trăm)
  :Chiết khấu = tổng tiền đơn x tỷ lệ %\n(làm tròn 2 chữ số thập phân);
  if (Có trần chiết khấu?) then (Có)
    :Giới hạn chiết khấu không vượt quá trần;
  else (Không)
  endif
else (Số tiền cố định)
  :Chiết khấu = số tiền cố định;
  if (Chiết khấu vượt tổng đơn?) then (Có)
    :Giới hạn chiết khấu bằng tổng tiền đơn;
  else (Không)
  endif
endif

:Trả về số tiền được giảm\n(không tăng số lượt đã dùng);

|Khách hàng|
:Xem tổng tiền sau khi giảm;
:Nhấn nút "Xác nhận đặt hàng";
-> [Đặt hàng và thanh toán];
stop
@enduml
```

### 3.18 AD-18 — Admin quản lý mã khuyến mãi

```plantuml
@startuml AD_18_Quan_Ly_Khuyen_Mai
title Activity Diagram 18 - Quản lý mã khuyến mãi (Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Quản trị viên|
start
:Đăng nhập hệ thống bằng tài khoản Admin;
:Mở mục "Quản lý khuyến mãi";

|Hệ thống|
:Kiểm tra quyền quản lý khuyến mãi;
if (Có quyền Admin?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

:Truy vấn CSDL collection khuyến mãi;
:Hiển thị danh sách mã khuyến mãi
kèm loại, giá trị, thời gian hiệu lực\nvà số lượt đã dùng;

|Quản trị viên|
:Xem danh sách mã khuyến mãi;
:Chọn thao tác (Thêm / Sửa / Xóa);

if (Thao tác là gì?) then (Thêm mã khuyến mãi)
  |Quản trị viên|
  :Nhập mã khuyến mãi;
  :Chọn loại: phần trăm\nhoặc số tiền cố định;
  :Nhập giá trị, đơn tối thiểu,
trần chiết khấu, ngày bắt đầu,
ngày kết thúc và giới hạn lượt dùng;
  :Nhấn nút "Lưu";
  |Hệ thống|
  :Kiểm tra tính hợp lệ:
- Mã không bị trùng
- Giá trị lớn hơn 0
- Loại phần trăm không vượt quá 100
- Ngày bắt đầu trước ngày kết thúc;
  if (Dữ liệu hợp lệ?) then (Không)
    :Thông báo lỗi từng trường;
    stop
  else (Có)
    :Lưu mã khuyến mãi vào CSDL
với trạng thái hoạt động
và số lượt đã dùng bằng 0;
  endif
elseif (Sửa mã khuyến mãi) then (Cập nhật)
  |Quản trị viên|
  :Chọn mã khuyến mãi cần sửa;
  :Chỉnh sửa thông tin mã;
  :Nhấn nút "Lưu thay đổi";
  |Hệ thống|
  :Kiểm tra tính hợp lệ
(giống khi thêm mới);
  if (Dữ liệu hợp lệ?) then (Không)
    :Thông báo lỗi từng trường;
    stop
  else (Có)
    :Cập nhật mã khuyến mãi trong CSDL;
  endif
else (Xóa mã khuyến mãi)
  |Quản trị viên|
  :Chọn mã khuyến mãi cần xóa;
  :Xác nhận xóa;
  |Hệ thống|
  :Kiểm tra mã khuyến mãi tồn tại;
  if (Tồn tại?) then (Không)
    :Thông báo "Không tìm thấy mã khuyến mãi";
    stop
  else (Có)
    :Xóa mã khuyến mãi khỏi CSDL;
    :Thông báo "Đã xóa mã khuyến mãi";
  endif
endif

|Quản trị viên|
:Xem danh sách mã khuyến mãi mới;
stop
@enduml
```

### 3.19 AD-19 — Khách hủy đơn

```plantuml
@startuml AD_19_Khach_Huy_Don
title Activity Diagram 19 - Khách hủy đơn hàng (Khách hàng)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Khách hàng|
start
:Đăng nhập hệ thống;
:Mở trang "Đơn hàng của tôi";
:Chọn đơn hàng cần hủy;
:Nhập lý do hủy (nếu muốn);
:Xác nhận hủy đơn;

|Hệ thống|
:Kiểm tra trạng thái đơn hàng;
if (Đang chờ xác nhận hoặc đã xác nhận?) then (Không)
  :Thông báo "Chỉ đơn ở trạng thái
chờ xác nhận hoặc đã xác nhận
mới có thể hủy";
  stop
else (Có)
endif

:Chuyển trạng thái đơn hàng sang "Đã huỷ";
:Ghi lại lý do hủy và thời điểm hủy;
:Ghi vào lịch sử trạng thái;
:Hoàn trả tồn kho đã giữ chỗ
cho các sản phẩm trong đơn;
:Đánh dấu thanh toán đã hoàn tiền;
if (Đơn có dùng mã khuyến mãi?) then (Có)
  :Giảm lại số lượt đã dùng
của mã khuyến mãi;
else (Không)
endif

:Gửi thông báo trực tiếp cho khách hàng
về việc đơn hàng đã huỷ;

|Khách hàng|
:Xem đơn hàng đã ở trạng thái huỷ;
stop
@enduml
```

### 3.20 AD-20 — Điều chỉnh tồn kho

```plantuml
@startuml AD_20_Dieu_Chinh_Ton_Kho
title Activity Diagram 20 - Điều chỉnh tồn kho (Nhân viên kho / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|NV Kho / Admin|
start
:Đăng nhập đúng vai trò kho;
:Mở mục "Quản lý kho";
:Chọn sản phẩm cần điều chỉnh;
:Chọn một lý do điều chỉnh trong danh sách:
- Mua hàng tại cửa hàng
- Nhập kho hàng bán
- Hư hỏng trong kho
- Mất mát hoặc thất thoát
- Hàng khách trả lại
- Chênh lệch kiểm kê
- Thanh lý hàng tồn kho;
:Nhập số lượng thay đổi (tăng hoặc giảm)
và ghi chú (nếu có);
:Tải lên file Excel minh chứng (bắt buộc);
:Xác nhận điều chỉnh;

|Hệ thống|
:Kiểm tra quyền điều chỉnh tồn kho;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

:Kiểm tra số lượng thay đổi khác 0;
if (Số lượng hợp lệ?) then (Không)
  :Thông báo "Số lượng thay đổi không được bằng 0";
  stop
else (Có)
endif

:Kiểm tra lý do điều chỉnh\ncó hợp lệ không;
if (Lý do bị bỏ trống?) then (Có)
  :Thông báo "Vui lòng chọn lý do điều chỉnh";
  stop
else (Không)
  if (Lý do hợp lệ?) then (Không)
    :Thông báo "Lý do điều chỉnh không hợp lệ";
    stop
  else (Có)
  endif
endif

:Kiểm tra file minh chứng
(định dạng .xlsx hoặc .xls,
dung lượng tối đa 10 MB);
if (File hợp lệ?) then (Không)
  :Thông báo "File minh chứng không hợp lệ";
  stop
else (Có)
endif

:Kiểm tra dấu của số lượng có đúng\nvới lý do đã chọn không;
if (Dấu hợp lệ?) then (Không)
  :Thông báo "Lý do này chỉ được dùng\nvới số lượng tăng (hoặc giảm)";
  stop
else (Có)
endif

:Lưu file Excel minh chứng vào CSDL;
:Cập nhật tồn kho theo số lượng thay đổi;
if (Số lượng thay đổi là số âm?) then (Có)
  :Kiểm tra tồn kho còn đủ để trừ không;
  if (Không đủ tồn kho?) then (Có)
    :Thông báo "Không đủ hàng trong kho";
    stop
  else (Không)
  endif
else (Không)
endif

:Ghi vào lịch sử điều chỉnh tồn kho:
- Tồn kho trước và sau
- Người thực hiện
- Lý do và ghi chú
- Đường dẫn file minh chứng;
:Đồng bộ trạng thái hiển thị
của sản phẩm theo tồn kho thực tế;
if (Tồn kho thấp hơn ngưỡng?) then (Có)
  :Gửi thông báo trực tiếp cảnh báo
tồn kho thấp cho bộ phận kho;
else (Không)
endif

|NV Kho / Admin|
:Xem tồn kho mới
và lịch sử điều chỉnh;
stop
@enduml
```

### 3.21 AD-21 — Xem tồn kho, cảnh báo tồn thấp, lịch sử biến động

```plantuml
@startuml AD_21_Xem_Ton_Kho
title Activity Diagram 21 - Xem tồn kho, cảnh báo tồn thấp và lịch sử biến động (NV Kho / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|NV Kho / Admin|
start
:Đăng nhập đúng vai trò;
:Mở mục "Quản lý kho";
:Chọn tab cần xem;

|Hệ thống|
:Kiểm tra quyền xem tồn kho;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

if (Tab nào?) then (Danh sách tồn kho)
  :Truy vấn CSDL collection tồn kho;
  :Tính số lượng khả dụng\n= tồn thực tế - số lượng đã giữ chỗ;
  :Hiển thị bảng tồn kho kèm phân trang;
elseif (Sắp hết hàng) then (Cảnh báo tồn thấp)
  :Lọc các sản phẩm có\ntồn thực tế không vượt quá ngưỡng;
  :Đánh dấu sản phẩm sắp hết hàng;
  :Gửi thông báo realtime cảnh báo\ntồn thấp cho bộ phận kho;
else (Lịch sử biến động)
  :Truy vấn CSDL lịch sử điều chỉnh
theo sản phẩm hoặc khoảng ngày;
  :Hiển thị tồn kho trước và sau,
người thực hiện, lý do và ghi chú;
endif

|NV Kho / Admin|
:Xem kết quả;
if (Cần xem file minh chứng?) then (Có)
  :Nhấn nút "Tải file minh chứng";
  |Hệ thống|
  :Lấy file minh chứng từ CSDL\nvà trả về trình duyệt;
  |NV Kho / Admin|
  :Tải và mở file minh chứng;
else (Không)
endif
stop
@enduml
```

### 3.22 AD-22 — Tạo chuyến xe giao hàng

```plantuml
@startuml
title Activity Diagram 22 - Tạo chuyến xe giao hàng (NV Kho / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|NV Kho / Admin|
start
:Đăng nhập đúng vai trò kho;
:Mở mục "Giao hàng - Chuyến xe";

|Hệ thống|
:Truy vấn danh sách đơn hàng đủ điều kiện
(đã chuẩn bị xong và chưa gán vào chuyến nào);
:Hiển thị danh sách đơn hàng đủ điều kiện
kèm chỉ số tải trọng, thể tích và kích thước;

|NV Kho / Admin|
:Tick chọn các đơn hàng đưa vào chuyến;
:Chọn loại xe vận chuyển;
:Chọn tài xế;
:Nhấn nút "Xem trước sức chứa";

|Hệ thống|
:Tính tổng các chỉ số của đơn hàng đã chọn:
- Tổng tải trọng
- Tổng thể tích
- Kích thước lớn nhất của kiện;
:So sánh với giới hạn của loại xe:
- Tải trọng tối đa
- Thể tích chứa tối đa
- Chiều dài, chiều rộng, chiều cao
giới hạn của thùng xe;
if (Vượt giới hạn nào?) then (Có)
  :Thông báo chi tiết chiều vượt
và yêu cầu bớt đơn khỏi chuyến;
  stop
else (Không)
  :Hiển thị kết quả xem trước
(kèm cảnh báo nếu tải trọng thấp hơn mức tối thiểu);
endif

|NV Kho / Admin|
:Nhấn nút "Tạo chuyến xe";

|Hệ thống|
:Kiểm tra lại sức chứa trước khi ghi;
if (Vẫn vượt giới hạn?) then (Có)
  :Thông báo "Không thể tạo chuyến" kèm các lý do;
  stop
else (Không)
endif

:Tạo chuyến xe với trạng thái "Đang lên kế hoạch"
và mã chuyến định dạng chuỗi số;
:Lưu thông tin tài xế;
:Tạo liên kết chuyến xe với từng đơn hàng
với trạng thái chưa giao;
:Ghi nhận người tạo chuyến và ghi chú;

|NV Kho / Admin|
:Xem chuyến xe mới tạo
và mã chuyến;
stop
@enduml
```

### 3.23 AD-23 — Giao từng đơn và hoàn thành chuyến

```plantuml
@startuml AD_23_Giao_Tung_Don
title Activity Diagram 23 - Giao từng đơn và hoàn thành chuyến xe (Tài xế / NV Kho)
skinparam shadowing false
skinparam ArrowColor #33506B
skinparam ActivityBackgroundColor #F7F9FC
skinparam ActivityBorderColor #33506B
skinparam ActivityFontColor #16202B
skinparam ActivityDiamondBackgroundColor #FFF3E0
skinparam ActivityDiamondBorderColor #D98F2B
skinparam ActivityDiamondFontColor #16202B
skinparam swimlaneBorderColor #33506B
skinparam swimlaneTitleFontColor #16202B

|Tài xế / NV Kho|
start
:Đăng nhập;
:Mở chi tiết chuyến xe;
:Nhấn nút "Bắt đầu giao";

|Hệ thống|
:Chuyển chuyến xe sang trạng thái đang giao;

|NV Kho|
while (Còn đơn chưa xử lý?) is (Có)
  :Đến từng điểm giao,\nchọn đơn hàng cần xử lý;
  :Chọn kết quả giao hàng;

  switch (Kết quả là gì?)
  case (Đã đến nơi)
    |Tài xế / NV Kho|
    :Nhấn nút "Đã đến nơi";
    |Hệ thống|
    :Chuyển chuyến xe sang trạng thái đã đến nơi;
    :Ghi nhận thời điểm đến;

  case (Giao thành công)
    |Tài xế / NV Kho|
    :Nhấn nút "Đã giao thành công";
    :Ghi chú và ảnh chứng minh (nếu có);
    |Hệ thống|
    :Chuyển đơn hàng sang đã giao;
    :Ghi vào lịch sử trạng thái và dòng thời gian vận chuyển;

  case (Không liên lạc được)
    |Tài xế / NV Kho|
    :Nhấn nút "Không liên lạc được";
    :Ghi chú và ảnh chứng minh (nếu có);
    |Hệ thống|
    :Chuyển trạng thái giao của đơn sang không liên lạc được;
    :Giữ nguyên trạng thái đơn, chờ tài xế xử lý tiếp;

  case (Hoãn giao)
    |Tài xế / NV Kho|
    :Chọn một trong các lý do hoãn:\n- Khách có việc bận\n- Khách chưa chuẩn bị\n- Khách yêu cầu giờ khác\n- Địa chỉ không tiếp cận được\n- Không liên lạc được\n- Lý do khác (bắt buộc ghi chú);
    :Chọn ngày giao lại;
    |Hệ thống|
    :Chuyển đơn hàng sang trạng thái chờ giao lại;
    :Ghi lịch sử trạng thái và số lần hoãn;
    :Gửi thông báo trực tiếp cho khách hàng;

  case (Giao thất bại)
    |Tài xế / NV Kho|
    :Nhấn nút "Giao thất bại";
    :Ghi lý do thất bại;
    |Hệ thống|
    :Chuyển đơn hàng sang trạng thái đã trả;
    :Kết thúc không giao lại đơn này;
  endswitch

  |Tài xế / NV Kho|
endwhile (Hết đơn)

|Hệ thống|
:Tính lại trạng thái chuyến\ntừ kết quả của từng đơn;
if (Mọi đơn đã giao?) then (Có)
  :Chuyển chuyến xe sang hoàn thành;
  :Ghi thời điểm hoàn thành chuyến;
else (Còn đơn hoãn hoặc thất bại)
  :Giữ chuyến đang giao lại\nhoặc chuyển sang hoãn giao;
endif

|Tài xế / NV Kho|
:Xem kết quả chuyến xe;
stop
@enduml
```

### 3.24 AD-24 — Duyệt / ẩn đánh giá

```plantuml
@startuml AD_24_Duyet_Danh_Gia
title Activity Diagram 24 - Duyệt hoặc ẩn đánh giá (NV Nội dung / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Admin|
start
:Đăng nhập đúng vai trò;
:Mở mục "Quản lý đánh giá";
:Lọc danh sách đánh giá;

|Hệ thống|
:Kiểm tra quyền quản lý đánh giá;
if (Có quyền?) then (Không)
  :Từ chối truy cập;
  stop
else (Có)
endif

:Truy vấn CSDL collection đánh giá;
:Hiển thị danh sách đánh giá kèm
sản phẩm, khách hàng, số sao và nội dung;

|NV Nội dung / Admin|
:Chọn một đánh giá;
:Đọc nội dung đánh giá;

if (Quyết định là gì?) then (Hiện đánh giá)
  |NV Nội dung / Admin|
  :Nhấn nút "Hiện đánh giá";
  |Hệ thống|
  :Cập nhật trạng thái đánh giá
sang đang hiển thị (PUBLISHED);
  :Tính lại điểm trung bình và
tổng số lượt đánh giá của sản phẩm
(chỉ tính các đánh giá đang hiển thị);
  :Thông báo cập nhật thành công;
else (Ẩn đánh giá)
  |NV Nội dung / Admin|
  :Nhấn nút "Ẩn đánh giá";
  |Hệ thống|
  :Cập nhật trạng thái đánh giá sang bị ẩn (HIDDEN);
  :Tính lại điểm trung bình và
tổng số lượt đánh giá của sản phẩm;
  :Thông báo cập nhật thành công;
endif

|NV Nội dung / Admin|
:Xem danh sách đánh giá đã cập nhật;
stop
@enduml
```

### 3.25 AD-25 — In phiếu giao hàng / biên nhận

```plantuml
@startuml AD_25_In_Phieu
title Activity Diagram 25 - In phiếu giao hàng và biên nhận thu tiền (Sales / Kho / Admin)
skinparam shadowing false
skinparam activity {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
}
skinparam activity {
  DiamondBackgroundColor #FFF3E0
  DiamondBorderColor #D98F2B
}
skinparam activity {
  ArrowColor #33506B
}
skinparam condition {
  FontColor #16202B
}
skinparam swimlane {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontColor #16202B
}
skinparam activityPadding 12
skinparam conditionPadding 8

|Sales / Kho / Admin|
start
:Đăng nhập hệ thống;
:Mở chi tiết đơn hàng;
:Nhấn nút "In phiếu giao hàng"
hoặc "In biên nhận thu tiền";

|Hệ thống|
:Kiểm tra trạng thái đơn hàng
(đã có địa chỉ giao hàng xác nhận);
if (Đủ điều kiện in?) then (Không)
  :Không hiển thị nút in;
  stop
else (Có)
endif

if (Loại phiếu nào?) then (Phiếu giao hàng)
  :Lấy thông tin đơn hàng:
- Mã đơn, ngày đặt
- Danh sách sản phẩm, số lượng, giá
- Địa chỉ và số điện thoại người nhận
- Phương thức thanh toán
- Tổng tiền, phí vận chuyển, chiết khấu;
  :Hiển thị mẫu phiếu giao hàng
trên màn hình;
else (Biên nhận thu tiền)
  :Lấy thông tin đơn hàng:
- Mã đơn, ngày
- Tổng tiền phải thu
- Phương thức thanh toán
- Họ tên người nhận;
  :Đổi số tiền sang chữ;
  :Hiển thị mẫu biên nhận thu tiền
với 3 chỗ ký
(khách hàng, nhân viên, quản lý);
endif

|Hệ thống|
:Kích hoạt chức năng in
của trình duyệt;

|Sales / Kho / Admin|
:Xem và in phiếu;
stop
@enduml
```
---

## 4. Class Diagram

> Nguồn: `woodfurni/docs/uml/class-diagram.puml` — **25 entity + 19 enum trong 10 package** (`common, auth, catalog, cart, promotion, order, inventory, delivery, shipping, review`).
> CSDL: MongoDB (mỗi entity = 1 collection) — Backend: Spring Boot 3.
> Quy ước: trắng viền xanh = `@Document`; vàng = Embedded; xanh nhạt = `BaseAuditable`; tím = Enum. `--|>` kế thừa, `*--` composition, `-->` association qua ID, `..>` dependency.

```plantuml
@startuml WOODFURNI_Class
title WOODFURNI - Lược đồ lớp\n(16 tài liệu MongoDB + 7 lớp nhúng + 5 lớp chung, 19 kiểu liệt kê, 10 gói nghiệp vụ)

top to bottom direction
hide stereotype
skinparam shadowing false
skinparam packageStyle rectangle
skinparam classAttributeIconSize 0

skinparam class {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
  FontSize 12
  ArrowColor #33506B
}
skinparam class<<Mongo>> {
  BackgroundColor #FFFFFF
  BorderColor #33506B
}
skinparam class<<Embedded>> {
  BackgroundColor #FBF4E6
  BorderColor #B8860B
}
skinparam class<<Base>> {
  BackgroundColor #EAF1F8
  BorderColor #1F3A52
}
skinparam class<<Common>> {
  BackgroundColor #FDF0F0
  BorderColor #A64B4B
}
skinparam class<<Enum>> {
  BackgroundColor #F3F0FA
  BorderColor #5B4B8A
  FontStyle bold
}
skinparam package {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontStyle bold
  FontSize 13
}

package "common" {
  abstract class BaseAuditable <<Base>> {
    +String id
    +Instant createdAt
    +Instant updatedAt
  }
  class ApiResponse~T~ <<Common>> {
    +boolean success
    +String message
    +T data
    +Object errors
    +String timestamp
    +{static} success(T data)
    +{static} success(String message, T data)
    +{static} success(String message)
    +{static} error(String message)
    +{static} error(String message, Object errors)
  }
  class PageResponse~T~ <<Common>> {
    +List~T~ items
    +int page
    +int size
    +long totalElements
    +int totalPages
    +{static} from(Page~T~ page)
  }
  class FieldError <<Common>> {
    +String field
    +String message
  }
  class EntityNotFoundException <<Common>> {
    +String message
    +String entityName
    +String fieldName
    +Object fieldValue
  }
  ApiResponse ..> FieldError : errors
  ApiResponse ..> PageResponse : data
}

package "auth (M01)" {
  class User <<Mongo>> {
    +String email
    +String passwordHash
    +String fullName
    +String phone
    +String customerCode
    +Role role
    +List~Address~ addresses
    +UserStatus status
    +String currentRefreshToken
  }
  class Address <<Embedded>> {
    +String id
    +String label
    +String line1
    +String ward
    +String district
    +String city
    +String phone
    +boolean isDefault
  }
  class EmailOtp <<Mongo>> {
    +String id
    +String email
    +String purpose
    +String otpHash
    +int attempts
    +Instant createdAt
    +Instant expiresAt
    +Instant verifiedAt
  }
  class EmailOtpVerifiedToken <<Mongo>> {
    +String id
    +String token
    +String email
    +String purpose
    +Instant verifiedAt
    +Instant expiresAt
  }
  enum Role <<Enum>> {
    CUSTOMER
    SALES
    WAREHOUSE
    CONTENT
    ADMIN
    DRIVER
    ASSEMBLER
  }
  enum UserStatus <<Enum>> {
    ACTIVE
    DISABLED
  }
  User --|> BaseAuditable
  User *-- "0..*" Address : addresses
  User --> Role : role
  User --> UserStatus : status
  EmailOtp ..> EmailOtpVerifiedToken : sinh ra khi xác minh
}

package "catalog (M02-M04)" {
  package "product" {
    class Product <<Mongo>> {
      +String id
      +String sku
      +String slug
      +String name
      +String categoryId
      +List~String~ materialIds
      +ProductEnvironment environment
      +ProductRoom room
      +Dimensions dimensions
      +BigDecimal weight
      +String color
      +String finish
      +BigDecimal price
      +BigDecimal salePrice
      +List~String~ images
      +String description
      +String warranty
      +ProductStatus status
      +Double ratingAverage
      +Integer ratingCount
      +Instant createdAt
      +Instant updatedAt
    }
    class Dimensions <<Embedded>> {
      +BigDecimal width
      +BigDecimal height
      +BigDecimal depth
    }
    enum ProductStatus <<Enum>> {
      DRAFT
      ACTIVE
      OUT_OF_STOCK
      DISCONTINUED
    }
    enum ProductEnvironment <<Enum>> {
      INDOOR
      OUTDOOR
      BOTH
    }
    enum ProductRoom <<Enum>> {
      LIVING_ROOM
      BEDROOM
      DINING_ROOM
      OFFICE
      GARDEN
      BALCONY
      PATIO
    }
    Product *-- "1" Dimensions : dimensions
    Product --> ProductStatus : status
    Product --> ProductEnvironment : environment
    Product --> ProductRoom : room
  }
  package "category" {
    class Category <<Mongo>> {
      +String id
      +String name
      +String slug
      +CategoryEnvironment environment
      +String parentId
      +Integer order
      +CategoryStatus status
      +Instant createdAt
      +Instant updatedAt
    }
    enum CategoryEnvironment <<Enum>> {
      INDOOR
      OUTDOOR
      BOTH
    }
    enum CategoryStatus <<Enum>> {
      ACTIVE
      HIDDEN
    }
    Category --> CategoryEnvironment : environment
    Category --> CategoryStatus : status
    Category --> "0..1" Category : parentId\n(cây danh mục)
  }
  package "material" {
    class Material <<Mongo>> {
      +String id
      +String name
      +String code
      +String description
      +Instant createdAt
      +Instant updatedAt
    }
  }
  Product --> "0..1" Category : categoryId
  Product --> "0..*" Material : materialIds
}

package "cart (M05)" {
  class Cart <<Mongo>> {
    +String id
    +String userId
    +List~CartItem~ items
    +BigDecimal totalAmount
    +Instant updatedAt
    +calculateTotalAmount()
  }
  class CartItem <<Embedded>> {
    +String productId
    +String productName
    +String productSlug
    +String productImage
    +BigDecimal unitPrice
    +Integer quantity
    +BigDecimal subtotal
    +calculateSubtotal()
  }
  Cart *-- "0..*" CartItem : items
  Cart --> "1" User : userId
  CartItem --> "1" Product : productId
}

package "promotion (M08)" {
  class Promotion <<Mongo>> {
    +String id
    +String code
    +PromotionType type
    +BigDecimal value
    +BigDecimal minOrderAmount
    +BigDecimal maxDiscountAmount
    +Instant startDate
    +Instant endDate
    +Integer usageLimit
    +Integer usedCount
    +PromotionStatus status
  }
  enum PromotionType <<Enum>> {
    PERCENTAGE
    FIXED_AMOUNT
  }
  enum PromotionStatus <<Enum>> {
    ACTIVE
    EXPIRED
    DISABLED
  }
  Promotion --> PromotionType : type
  Promotion --> PromotionStatus : status
}

package "order (M06 + M11)" {
  class Order <<Mongo>> {
    +String id
    +String orderNumber
    +String customerId
    +List~OrderItem~ items
    +ShippingAddress shippingAddress
    +String promotionCode
    +BigDecimal discountAmount
    +BigDecimal shippingFee
    +BigDecimal subtotalAmount
    +BigDecimal totalAmount
    +OrderStatus status
    +PaymentStatus paymentStatus
    +List~StatusHistoryEntry~ statusHistory
    +List~TrackingUpdate~ trackingUpdates
    +String cancelReason
    +Instant cancelledAt
    +String customerNote
    +int rescheduleCount
    +Instant nextDeliveryDate
    +Instant createdAt
    +Instant updatedAt
    +addStatusHistory(String, String)
    +addStatusHistory(String, String, String)
    +addTrackingUpdate(TrackingUpdate)
    +calculateAmounts()
  }
  class OrderItem <<Embedded>> {
    +String productId
    +String productName
    +String sku
    +BigDecimal unitPrice
    +Integer quantity
    +Integer receivedQuantity
    +BigDecimal subtotal
  }
  class ShippingAddress <<Embedded>> {
    +String label
    +String line1
    +String ward
    +String district
    +String city
    +String phone
  }
  class StatusHistoryEntry <<Embedded>> {
    +String status
    +Instant changedAt
    +String changedBy
    +String note
  }
  class TrackingUpdate <<Embedded>> {
    +String status
    +String location
    +String note
    +Instant updatedAt
    +String updatedBy
  }
  class Payment <<Mongo>> {
    +String id
    +String orderId
    +PaymentMethod method
    +BigDecimal amount
    +PaymentStatus status
    +String transactionRef
    +Instant paidAt
    +Instant createdAt
  }
  enum OrderStatus <<Enum>> {
    PENDING
    CONFIRMED
    PROCESSING
    SHIPPING
    DELIVERED
    RESCHEDULED
    CANCELLED
    RETURNED
  }
  enum PaymentStatus <<Enum>> {
    UNPAID
    PENDING
    PAID
    SUCCESS
    FAILED
    REFUNDED
  }
  enum PaymentMethod <<Enum>> {
    COD
    SANDBOX_CARD
    SANDBOX_WALLET
  }
  Order *-- "1..*" OrderItem : items
  Order *-- "1" ShippingAddress : shippingAddress\n(ảnh chụp)
  Order *-- "0..*" StatusHistoryEntry : statusHistory
  Order *-- "0..*" TrackingUpdate : trackingUpdates
  Order --> "1" User : customerId
  Order --> "0..1" Promotion : promotionCode
  Order --> OrderStatus : status
  Order --> PaymentStatus : paymentStatus
  OrderItem --> "1" Product : productId
  Payment --> "1" Order : orderId
  Payment --> PaymentMethod : method
  Payment --> PaymentStatus : status
}

package "inventory (M07)" {
  class Inventory <<Mongo>> {
    +String id
    +String productId
    +Integer quantityOnHand
    +Integer quantityReserved
    +Integer lowStockThreshold
    +Instant updatedAt
  }
  class InventoryHistory <<Mongo>> {
    +String id
    +String inventoryId
    +String productId
    +int delta
    +int previousQuantity
    +int newQuantity
    +String actorName
    +String actorUserId
    +String reason
    +String reasonCode
    +String evidenceOriginalName
    +String evidenceFileName
    +String evidenceUrl
    +Long evidenceSize
    +String operationType
    +Instant createdAt
  }
  enum AdjustmentReason <<Enum>> {
    MUA_HANG_TAI_CUA_HANG
    NHAP_KHO_HANG_BAN
    DAMAGE_STOCK
    LOSS_THEFT
    CUSTOMER_RETURN
    STOCKTAKE_VARIANCE
    LIQUIDATION
  }
  enum PrintSlipType <<Enum>> {
    MUA_TAI_CUA_HANG
    NHAP_KHO
    XUAT_KHO
    HU_HONG
    MAT_MAT
    TRA_LAI
    CHENH_LECH_KIEM_KE
    THANH_LY
    +displayName
    +fileNamePrefix
  }
  Inventory --> "1" Product : productId
  Inventory "1" --> "0..*" InventoryHistory : inventoryId
  InventoryHistory --> AdjustmentReason : reasonCode
}

package "delivery (M18)" {
  class DeliveryTrip <<Mongo>> {
    +String id
    +String tripNumber
    +DeliveryTripStatus status
    +String vehicleTypeCode
    +String vehicleTypeName
    +String driverId
    +String driverName
    +String driverPhone
    +List~String~ assemblerIds
    +List~String~ assemblerNames
    +int totalOrders
    +double totalWeightKg
    +double totalVolumeM3
    +double maxLengthCm
    +double maxWidthCm
    +double maxHeightCm
    +String note
    +String createdBy
    +Instant createdAt
    +Instant shippedAt
    +Instant completedAt
    +Instant cancelledAt
    +String cancelledBy
    +String cancelReason
    +Instant arrivedAt
    +int rescheduleCount
    +String lastRescheduleReason
    +Instant nextDeliveryDate
    +Instant lastRescheduleAt
  }
  class DeliveryTripOrder <<Mongo>> {
    +String id
    +String tripId
    +String orderId
    +int sequence
    +double weightKg
    +double volumeM3
    +double lengthCm
    +double widthCm
    +double heightCm
    +Instant addedAt
    +OrderDeliveryState deliveryState
    +Instant deliveredAt
    +RescheduleReason rescheduleReason
    +String deliveryNote
    +String proofPhotoUrl
    +int rescheduleCount
    +Instant nextDeliveryDate
  }
  enum DeliveryTripStatus <<Enum>> {
    PLANNING
    SHIPPING
    ARRIVED
    RESCHEDULED
    COMPLETED
    CANCELLED
  }
  enum OrderDeliveryState <<Enum>> {
    PENDING
    DELIVERED
    RESCHEDULED
    FAILED
    UNREACHABLE
  }
  enum RescheduleReason <<Enum>> {
    BUSY
    NOT_READY
    REQUEST_TIME
    INACCESSIBLE
    UNREACHABLE
    OTHER
  }
  enum VehicleType <<Enum>> {
    VAN_SMALL
    TRUCK_LIGHT
    TRUCK_MEDIUM
    +displayName
    +minWeightKg
    +maxWeightKg
    +maxVolumeM3
    +maxLengthCm
    +maxWidthCm
    +maxHeightCm
  }
  DeliveryTrip "1" --> "1..*" DeliveryTripOrder : tripId
  DeliveryTripOrder --> "1" Order : orderId
  DeliveryTripOrder --> OrderDeliveryState : deliveryState
  DeliveryTripOrder --> RescheduleReason : rescheduleReason
  DeliveryTrip --> DeliveryTripStatus : status
  DeliveryTrip --> VehicleType : vehicleTypeCode
  DeliveryTrip --> "0..1" User : driverId\n(tài xế)
  DeliveryTrip --> "0..2" User : assemblerIds\n(nhân viên lắp ráp)
}

package "shipping" {
  class ShippingDistance <<Mongo>> {
    +String id
    +String city
    +String district
    +BigDecimal distanceKm
  }
}

package "review (M09)" {
  class Review <<Mongo>> {
    +String id
    +String productId
    +String userId
    +String orderId
    +Integer rating
    +String comment
    +ReviewStatus status
    +Instant createdAt
  }
  enum ReviewStatus <<Enum>> {
    PUBLISHED
    HIDDEN
  }
  Review --> "1" Product : productId
  Review --> "1" User : userId
  Review --> "1" Order : orderId\n(chỉ đơn đã giao)
  Review --> ReviewStatus : status
}
@enduml
```

---

## 5. Use Case Diagram (code)

> Nguồn: `woodfurni/docs/uml/use-case-diagram.puml` — đã render OK (plantuml.com + kroki.io).
> Actors: Guest, Customer, Sales, Admin, Warehouse + external: Payment sandbox, Resend Email (OTP).
> Quan hệ: `<<include>>` bắt buộc, `<<extend>>` điều kiện, `--|>` tổng quát hóa (Admin kế thừa Sales + Warehouse).
> Mã UC được đánh số liên tục UC01–UC55 theo mục 1; UC xem loại xe và tải trọng capacity đã được bỏ; UC43 chỉ dành cho Admin và Warehouse; UC28 chỉ dành cho Admin và Sales.

```plantuml
@startuml WOODFURNI_UseCase
title WOODFURNI - Use Case Diagram\n(He thong thuong mai dien tu do go noi that)
left to right direction
skinparam actorStyle awesome
skinparam packageStyle rectangle
skinparam shadowing false
skinparam usecase {
  BackgroundColor #F7F9FC
  BorderColor #33506B
  FontColor #16202B
  FontSize 12
}
skinparam package {
  BackgroundColor #FFFFFF
  BorderColor #33506B
  FontStyle bold
  FontSize 13
}
skinparam actor {
  BorderColor #1F3A52
  BackgroundColor #FFFFFF
}
actor "Guest\n(Khách truy cập)" as Guest
actor "Customer\n(Khách hàng)" as Customer
actor "Sales\n(NV Bán hàng)" as Sales
actor "Admin\n(Quản trị viên)" as Admin
actor "WarehouseStaff\n(NV Kho)" as Warehouse
actor "Cổng thanh toán\n(sandbox)" as PayGateway
actor "Dịch vụ email\n(Resend - OTP)" as MailSvc
package "Xác thực và Tài khoản (M01)" {
  usecase "Đăng ký tài khoản" as UC01
  usecase "Gửi và xác minh OTP\n(hỗ trợ)" as UC02
  usecase "Đăng nhập" as UC03
  usecase "Đăng xuất" as UC04
  usecase "Cập nhật hồ sơ cá nhân" as UC05
  usecase "Đổi mật khẩu" as UC06
}
package "Danh mục sản phẩm (M02-M04)" {
  usecase "Xem danh sách sản phẩm" as UC07
  usecase "Tìm kiếm và lọc sản phẩm" as UC08
  usecase "Xem chi tiết sản phẩm" as UC09
  usecase "Tạo / Sửa / Xoá sản phẩm" as UC10
  usecase "Đổi trạng thái sản phẩm" as UC11
  usecase "Tạo / Sửa / Xoá danh mục" as UC12
  usecase "Upload ảnh sản phẩm" as UC13
}
package "Giỏ hàng (M05)" {
  usecase "Xem giỏ hàng" as UC14
  usecase "Thêm sản phẩm vào giỏ" as UC15
  usecase "Cập nhật số lượng trong giỏ" as UC16
  usecase "Xoá sản phẩm khỏi giỏ" as UC17
  usecase "Kiểm tra tồn kho khả dụng\n(hỗ trợ)" as UC18
  usecase "Xoá toàn bộ giỏ hàng" as UC19
}
package "Khuyến mãi (M08)" {
  usecase "Quản lý mã khuyến mãi" as UC20
  usecase "Tính chiết khấu và kiểm tra mã\n(hỗ trợ)" as UC21
}
package "Đơn hàng và Thanh toán (M06)" {
  usecase "Thanh toán (Checkout)" as UC22
  usecase "Tạo giao dịch thanh toán\n(hỗ trợ)" as UC23
  usecase "Xem danh sách đơn hàng của tôi" as UC24
  usecase "Xem chi tiết đơn hàng của tôi" as UC25
  usecase "Hủy đơn hàng" as UC26
  usecase "Hoàn trả tồn kho và lượt dùng voucher\n(hỗ trợ)" as UC27
  usecase "Xem và lọc toàn bộ đơn hàng" as UC28
  usecase "Xác nhận đơn\n(PENDING sang CONFIRMED)" as UC29
  usecase "Gửi đơn xuống kho\n(CONFIRMED sang PROCESSING)" as UC30
  usecase "Đánh dấu đã chuẩn bị xong\n(PROCESSING sang SHIPPING)" as UC31
  usecase "Nhận lại hàng từ NV giao hàng\n(SHIPPING sang DELIVERED hoặc CANCELLED)" as UC32
}
package "Tồn kho (M07)" {
  usecase "Xem tồn kho" as UC33
  usecase "Xem sản phẩm sắp hết hàng" as UC34
  usecase "Điều chỉnh tồn kho" as UC35
  usecase "Chọn lý do điều chỉnh\n(hỗ trợ)" as UC36
  usecase "Upload file minh chứng Excel\n(hỗ trợ)" as UC37
  usecase "Xem lịch sử biến động tồn kho" as UC38
  usecase "Tải file minh chứng điều chỉnh" as UC39
  usecase "Tải mẫu phiếu in" as UC40
}
package "Giao hàng và Chuyến xe (M18)" {
  usecase "Tạo chuyến xe giao hàng" as UC41
  usecase "Kiểm tra sức chứa xe\n(hỗ trợ)" as UC42
  usecase "Xem danh sách và chi tiết chuyến xe" as UC43
  usecase "Huỷ chuyến xe" as UC44
  usecase "Xác nhận giao thất bại\n(ve trang thai RETURNED)" as UC45
  usecase "Tạo chuyến xe giao lại" as UC46
}
package "Đánh giá sản phẩm (M09)" {
  usecase "Xem đánh giá của sản phẩm" as UC47
  usecase "Viết đánh giá sản phẩm" as UC48
  usecase "Kiểm tra đơn hàng DELIVERED\n(hỗ trợ)" as UC49
  usecase "Sửa / Xoá đánh giá của tôi" as UC50
}
package "Quản trị khách hàng và Báo cáo (M10)" {
  usecase "Xem danh sách khách hàng" as UC51
  usecase "Xoá tài khoản khách hàng" as UC52
  usecase "Xem dashboard và báo cáo" as UC53
  usecase "In phiếu giao hàng" as UC54
  usecase "In biên nhận thu tiền" as UC55
}
Guest --> UC01
Guest --> UC02
Guest --> UC03
Guest --> UC07
Guest --> UC08
Guest --> UC09
Guest --> UC47
Customer --> UC04
Customer --> UC05
Customer --> UC06
Customer --> UC14
Customer --> UC15
Customer --> UC16
Customer --> UC17
Customer --> UC19
Customer --> UC22
Customer --> UC24
Customer --> UC25
Customer --> UC26
Customer --> UC48
Customer --> UC50
Sales --> UC28
Sales --> UC29
Sales --> UC30
Sales --> UC32
Sales --> UC51
Sales --> UC53
Sales --> UC54
Sales --> UC55
Admin --> UC10
Admin --> UC11
Admin --> UC12
Admin --> UC13
Admin --> UC20
Admin --> UC26
Admin --> UC28
Admin --> UC29
Admin --> UC30
Admin --> UC31
Admin --> UC32
Admin --> UC33
Admin --> UC34
Admin --> UC35
Admin --> UC38
Admin --> UC39
Admin --> UC40
Admin --> UC41
Admin --> UC43
Admin --> UC44
Admin --> UC45
Admin --> UC46
Admin --> UC51
Admin --> UC52
Admin --> UC53
Admin --> UC54
Admin --> UC55
Warehouse --> UC31
Warehouse --> UC33
Warehouse --> UC34
Warehouse --> UC35
Warehouse --> UC38
Warehouse --> UC39
Warehouse --> UC40
Warehouse --> UC41
Warehouse --> UC43
Warehouse --> UC44
Warehouse --> UC45
Warehouse --> UC46
Warehouse --> UC53
Warehouse --> UC54
Warehouse --> UC55
UC01 ..> UC02 : <<include>>\nGửi và xác minh OTP
UC02 ..> MailSvc : <<include>>\nGửi email chứa mã OTP
UC22 ..> UC18 : <<include>>\nKiểm tra và giữ chỗ tồn kho
UC22 ..> UC21 : <<include>>\nTính chiết khấu khuyến mãi
UC22 ..> UC23 : <<include>>\nTạo giao dịch thanh toán
UC22 ..> UC19 : <<include>>\nXoá giỏ sau khi đặt hàng
UC23 ..> PayGateway : <<include>>\nGửi yêu cầu thanh toán
UC35 ..> UC36 : <<include>>\nChọn lý do điều chỉnh
UC35 ..> UC37 : <<include>>\nBắt buộc file minh chứng Excel
UC41 ..> UC42 : <<include>>\nKiểm tra sức chứa kg m3 cm
UC46 ..> UC41 : <<include>>\nTạo chuyến mới từ đơn hoãn
UC48 ..> UC49 : <<include>>\nYêu cầu đơn hàng DELIVERED
UC15 ..> UC18 : <<extend>>\nKiểm tra tồn khả dụng
UC16 ..> UC18 : <<extend>>\nKiểm tra tồn khả dụng
UC26 ..> UC27 : <<extend>>\nHoàn tồn kho và hoàn lượt voucher
UC44 ..> UC27 : <<extend>>\nĐơn trả về trạng thái PROCESSING
UC31 ..> UC18 : <<extend>>\nTrừ tồn kho khi xuất kho
UC18 ..> UC33 : <<extend>>\nCảnh báo tồn kho thấp
Admin --|> Sales : kế thừa quyền
Admin --|> Warehouse : kế thừa quyền
@enduml
```
