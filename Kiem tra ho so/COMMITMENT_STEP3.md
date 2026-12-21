**TRƯỜNG ĐẠI HỌC SƯ PHẠM KỸ THUẬT TPHCM**

**KHOA CÔNG NGHỆ THÔNG TIN**

**BỘ MÔN CÔNG NGHỆ PHẦN MỀM**

**-------------**

**LÝ GIA HUY: 22110147**

ĐỀ TÀI:

**XÂY DỰNG HỆ THỐNG THƯƠNG MẠI ĐIỆN TỬ KINH DOANH ĐỒ GỖ NỘI THẤT TRONG NHÀ VÀ NGOÀI TRỜI**

**BẢN CAM KẾT SẢN PHẨM CUỐI CÙNG VÀ BỘ METRIC ĐÁNH GIÁ**

**GIÁO VIÊN HƯỚNG DẪN**

**ThS. NGUYỄN MINH ĐẠO**

**KHÓA 2022 – 2026**

**1. Thông tin chung**

Tên đề tài chính thức: Xây dựng hệ thống thương mại điện tử kinh doanh đồ gỗ nội thất trong nhà và ngoài trời

Giảng viên hướng dẫn: ThS. Nguyễn Minh Đạo

Sinh viên: Lý Gia Huy    

MSSV: 22110147

**2. Danh sách chức năng cốt lõi cam kết hoàn thành**

**Chức năng 1:** Xác thực, tài khoản và phân quyền

- Luồng: Khách tự đăng ký tài khoản -> hệ thống gửi mã xác nhận dùng một lần (OTP) qua Gmail -> khách nhập mã đúng thì mới tạo được tài khoản khách mua hàng (CUSTOMER). Quên mật khẩu thì cũng gửi mã xác nhận dùng một lần (OTP) -> xác minh đúng -> cho đặt lại mật khẩu mới. Người dùng tự đổi được mật khẩu, sửa được họ tên số điện thoại, lưu được nhiều địa chỉ giao hàng và chọn 1 địa chỉ mặc định. Hệ thống chia 4 loại tài khoản: khách mua hàng (CUSTOMER), nhân viên bán hàng (SALES), nhân viên kho (WAREHOUSE), quản trị viên (ADMIN).

- Đầu ra: Nhập sai mật khẩu thì báo sai và không cho vào; lấy tài khoản khách mua hàng (CUSTOMER) dán link trang quản trị (Admin Portal) vào thì bị chặn ở cả giao diện (FE) và máy chủ (BE); mã xác nhận dùng một lần (OTP) quá 5 phút là hết hiệu lực.

**Chức năng 2:** Quản lý danh mục sản phẩm

- Luồng: Quản trị viên (ADMIN) đăng nhập -> tạo, sửa, xóa Sản phẩm gồm: mã hàng (SKU), tên, đường dẫn đẹp (slug), mã loại (categoryId), mã vật liệu (materialIds), môi trường để đồ (environment) là trong nhà (INDOOR), ngoài trời (OUTDOOR) hay cả hai (BOTH), phòng (room), kích thước rộng/cao/sâu (w/h/d) tính bằng cm, cân nặng tính bằng kg, giá bán, giá khuyến mãi (KM), ảnh, số tồn ban đầu, trạng thái -> tải ảnh lên (upload) -> tạo, sửa, xóa Loại (Category) xếp kiểu cây cha con (mã loại cha (parentId)) + Vật liệu (Material) gồm gỗ sồi (Oak), gỗ óc chó (Walnut), gỗ thông (Pine), gỗ keo (Acacia), gỗ tếch (Teak). Riêng việc xóa Loại và xóa Sản phẩm (Category/Product) thì chỉ quản trị viên (ADMIN) mới được xóa.

- Đầu ra: Muốn xóa 1 loại (category) mà trong đó còn sản phẩm thì hệ thống chặn không cho xóa; ảnh tải lên hiện đúng trên web.

**Chức năng 3:** Tìm kiếm, lọc, xem chi tiết và gợi ý sản phẩm

- Luồng: Khách vãng lai (GUEST) và khách hàng (CUSTOMER) xem danh sách chia trang (phân trang) + sắp xếp (xếp theo giá, mới nhất) -> gõ từ khóa (keyword) tìm tên + lọc nhiều điều kiện một lúc (loại (category), môi trường để đồ (environment), phòng (room), loại gỗ (woodType), khoảng giá nhỏ nhất-lớn nhất (min-max)) -> bấm vào xem chi tiết từng món theo mã (ID) hoặc đường dẫn (slug) -> kéo xuống xem mục sản phẩm liên quan do máy tự gợi ý theo quy tắc gồm mã loại (categoryId) + loại gỗ (woodType) + môi trường để đồ (environment) + khoảng giá (priceRange).

- Đầu ra: Ví dụ lọc gỗ tếch (Teak) để ngoài trời (outdoor) giá 5-10 triệu thì hiện kết quả dưới 1 giây (<1s) nhờ có chỉ mục tìm nhanh ghép; món gợi ý bên dưới luôn cùng môi trường với món đang xem.

**Chức năng 4:** Giỏ hàng

- Luồng: Khách mua hàng (CUSTOMER) bấm thêm sản phẩm vào giỏ -> hệ thống kiểm tra tồn khả dụng (số còn bán được) -> khách tự tăng giảm số lượng (đặt số 0 là xóa luôn) -> xóa từng món hàng/xóa cả giỏ -> mở giỏ ra xem (giá làm mới theo danh mục (catalog) hiện tại, không lưu giá cũ).

- Đầu ra: Thêm nhiều hơn số tồn thì máy chặn và báo còn đúng X sản phẩm; giỏ lưu trong cơ sở dữ liệu (DB) nên thoát ra đăng nhập lại vẫn còn; chưa thanh toán (checkout) thì chưa trừ tồn trong kho.

**Chức năng 5:** Quản lý và áp dụng khuyến mãi

- Luồng: Quản trị viên (ADMIN) đăng nhập -> tạo, sửa, khóa mã giảm giá (voucher) gồm: mã, loại là phần trăm (PERCENTAGE) hay tiền cố định (FIXED_AMOUNT), giá trị giảm, đơn tối thiểu, giới hạn lượt dùng, thời hạn. Khách mua hàng (CUSTOMER) nhập mã ở giỏ hoặc lúc thanh toán (checkout) -> hệ thống kiểm tra (validate) -> xem trước (preview) số tiền được giảm.

- Đầu ra: Mã hết hạn, hết lượt dùng, đơn chưa đủ tiền tối thiểu thì báo lỗi đúng; mã giảm giá (voucher) WELCOME10 giảm 10% tối đa 2 triệu, mã SUMMER2TR giảm thẳng 2 triệu cho đơn từ 20 triệu.

**Chức năng 6:** Checkout - Đặt hàng - Thanh toán

- Luồng: Khách mua hàng (CUSTOMER) chọn địa chỉ nhận + số điện thoại -> chọn cách trả là tiền mặt khi nhận hàng (COD), thẻ mô phỏng (SANDBOX_CARD) hay ví mô phỏng (SANDBOX_WALLET) -> xem trước phí vận chuyển (ship) theo quận -> bấm xác nhận thanh toán (checkout). Hệ thống làm trong 1 giao dịch (transaction) liền mạch: kiểm tra tồn -> kiểm tra mã giảm giá (voucher) và trừ lượt dùng -> chụp lại (snapshot) giá và chụp lại (snapshot) địa chỉ vào món trong đơn (OrderItem) -> tạo thanh toán (Payment) -> xóa sạch giỏ. Nếu bước nào lỗi thì hoàn tác (rollback) + nhả (release) tồn + hoàn lại mã giảm giá (voucher).

- Đầu ra: Tạo được đơn có mã đơn hàng, trạng thái thanh toán là chưa trả hoặc đã trả, làm xong 1 đơn dưới 2 phút; giỏ trống sau khi thanh toán (checkout).

**Chức năng 7:** Quản lý vòng đời đơn hàng, tracking và in ấn

- Luồng: Đơn đi theo vòng đời đúng thứ tự: chờ duyệt (PENDING) -> đã duyệt (CONFIRMED) do nhân viên bán hàng (SALES) bấm hoặc ADMIN -> đang xử lý (PROCESSING) do nhân viên bán hàng (SALES) hoặc ADMIN gửi xuống kho -> đang giao (SHIPPING) do kho (WAREHOUSE) chuẩn bị xong -> đã giao (DELIVERED). Nhánh khác: đã hủy (CANCELLED) (khách chỉ được hủy lúc chờ duyệt (PENDING) hoặc đã duyệt (CONFIRMED) và phải ghi lý do -> hệ thống tự trừ tồn + hoàn lại mã giảm giá (voucher)), hoãn giao (RESCHEDULED) hoặc trả về (RETURNED) (từ chuyến xe). Nhân viên bán hàng, kho, quản trị viên (SALES/KHO/ADMIN) lọc đơn theo trạng thái và ngày, thêm cập nhật vận chuyển, in phiếu giao hàng + biên nhận thu tiền (có số tiền bằng chữ, mã vuông (QR), 3 chữ ký). Khách xem mục đơn của tôi + chi tiết + dòng thời gian (timeline).

- Đầu ra: Không nhảy cóc trạng thái, ví dụ chưa duyệt thì không giao được; hủy đơn thì tồn trả về kho đúng; phiếu in đúng mẫu bảng tính (Excel).

**Chức năng 8**: Quản lý tồn kho và cảnh báo thông minh

- Luồng: Kho tính theo 3 số là tồn thực, đã giữ và khả dụng tính trong tầng xử lý (service). Nhân viên kho (WAREHOUSE) mở ra xem tồn từng món, xem danh sách sắp hết hàng (dưới ngưỡng 5 cái). Khi muốn tăng hoặc giảm tồn kho thì chọn 1 trong 7 lý do bao gồm nhập, xuất, hư, mất, trả lại, kiểm kê, thanh lý -> chọn lý do nào thì hệ thống khóa chiều tăng hay giảm của số chênh lệch theo lý do đó -> bắt buộc tải tệp lí do (upload Excel) chứng minh lên chỗ chứa tệp trong kho dữ liệu thì mới cho lưu -> hệ thống ghi vào lịch sử kho gồm tồn trước, tồn sau và người làm. Hàng xuống thấp quá ngưỡng thì hệ thống đẩy thông báo trên trang dashboard. Kho được tải mẫu phiếu trống 8 loại.

- Đầu ra: Chặn 100% lỗi tồn âm và bán lố khi nhiều người thanh toán (checkout) cùng lúc; lần sửa kho nào cũng mở lịch sử ra thấy kèm tệp (file) chứng minh.

**Chức năng 9:** Quản lý chuyến xe giao hàng

- Luồng: Nhân viên kho (WAREHOUSE) lọc ra các đơn đủ điều kiện đi giao theo khu vực + trạng thái đang xử lý (PROCESSING) -> xem trước sức chứa 3 chiều gồm cân nặng (kg), thể tích (m3), cạnh dài nhất (cm) theo 3 loại xe là van nhỏ, tải nhẹ, tải trung -> tạo chuyến mới -> chọn tài xế -> điều khiển chuyến đi theo thứ tự lên kế hoạch (PLANNING) -> đang giao (SHIPPING) -> đã tới nơi (ARRIVED) -> hoàn thành (COMPLETED) -> xử lý từng đơn trong chuyến là đã giao (DELIVERED), hoãn giao (RESCHEDULED) với 6 lý do và hẹn ngày giao lại từ 1-7 ngày, thất bại trả về (RETURNED), không liên lạc được -> hỗ trợ hủy chuyến, tạo chuyến giao lại cho đơn hoãn, tự hoàn thành khi hết đơn treo.

- Đầu ra: Xếp quá tải thì hệ thống chặn không cho tạo; 1 chuyến chứa được cả đơn đã giao và đơn hoãn cùng lúc; hủy chuyến thì đơn tự chạy về trạng thái đang xử lý (PROCESSING).

**Chức năng 10:** Tính phí vận chuyển và quản lý khoảng cách (Shipping)

- Luồng: Khách xem trước phí ship (nhập quận -> tính theo km + khối lượng/kích thước, chưa tạo đơn).

- Đầu ra: Phí ship khớp km; đổi quận giá đổi theo.

**Chức năng 11:** Đánh giá, Dashboard báo cáo và quản trị khách hàng

- Luồng:

a) Đánh giá (Review): khách có đơn đã giao (DELIVERED) mới được viết đánh giá, mỗi đánh giá là duy nhất, tự sửa và xóa bài của mình, hệ thống tự tính lại điểm sao (rating) sản phẩm.

b) Bảng điều khiển (Dashboard): nhân viên bán hàng, kho, quản trị viên (SALES/WAREHOUSE/ADMIN) xem chỉ số đo (KPI) gồm doanh thu hôm nay, đơn hôm nay, khách mới, món sắp hết hàng, doanh thu theo tháng và ngày theo giờ Việt Nam, đơn theo trạng thái, món bán chạy nhất, tỷ trọng trong nhà và ngoài trời.

c) Nhân viên bán hàng (SALES) xem danh sách và chi tiết khách + lịch sử mua, quản trị viên (ADMIN) xóa tài khoản khách.

- Đầu ra: Đánh giá (Review) ảo không mua hàng thì bị chặn; số trên bảng điều khiển (dashboard) khớp với đơn đã duyệt.

**3. Danh mục tối thiểu 5 KPI nghiệp vụ định lượng**

**KPI 1: Đặt hàng nhanh gọn, tối ưu thời gian**

| Hạng mục | Nội dung |

| --- | --- |

| Mục tiêu | Hệ thống phải xử lý xong cả quy trình đặt 1 đơn trong dưới 3 giây |

| Chỉ số đo | Thời gian xử lý của từng bước, đo riêng từng đường dẫn giao tiếp (API): <br>(a) Gửi thêm vào giỏ<br>(b) Mở giỏ và tính tiền<br>(c) Kiểm tra mã giảm giá<br>(d) Chốt đơn |

| Giá trị hiện tại | Chưa chốt số chuẩn, chạy thử trên máy mình thấy thêm giỏ loanh quanh 200-400 mili giây (ms - một phần nghìn giây), chốt đơn 1 món loanh quanh 800-1500 mili giây vì phải ghi nhiều bảng |

| Giá trị mục tiêu | (a) Thêm giỏ dưới 500 mili giây<br>(b) Mở giỏ dưới 500 mili giây<br>(c) Kiểm tra mã dưới 500 mili giây<br>(d) Chốt đơn dưới 1500 mili giây (1,5 giây) với giỏ 1-3 món. Cộng cả 4 bước dưới 2500 mili giây (2,5 giây), không tính giờ tải ảnh. Đo 10 lần thì 8 lần phải đạt |

| Cách đo | Mở thẻ Mạng (Network tab) trong công cụ kiểm tra trình duyệt (DevTools) xem số mili giây (ms) hiện ra. Mỗi đường dẫn bấm 5 lần, bỏ 2 lần cao nhất rồi tính trung bình. Đo trên bộ máy chạy bằng hộp phần mềm (Docker) ở máy mình, giỏ để 1-3 món giống khách mua thật, không đo lúc đang tải ảnh |

| Bằng chứng | Ảnh chụp thẻ Mạng (Network tab) của 4 bước + bảng đo + nhật ký máy (log - sổ ghi chép của máy) lúc chốt đơn có hiện mã đơn dạng ORD-ngày-số |

| Người đo | Nhóm sinh viên chạy đo, giảng viên hướng dẫn xem số trực tiếp trên máy |

**KPI 2: Không bán lố hàng trong kho**

| Hạng mục | Nội dung |

| --- | --- |

| Mục tiêu | Kho còn 1 cái bàn thì chỉ bán cho 1 người, không bán cho cả 2 người |

| Chỉ số đo | Số lần hệ thống chặn đúng khi 2 người cùng mua 1 món cuối cùng / tổng số lần thử |

| Giá trị hiện tại | Làm tay dễ ghi trùng, bị âm kho (ví dụ tồn -1) |

| Giá trị mục tiêu | Chặn đúng 100%, tồn kho không bao giờ âm |

| Cách đo | Để 1 sản phẩm còn đúng 1 cái, dùng 2 máy bấm mua cùng lúc 10 lần, xem người thứ 2 có bị báo hết hàng không. Nhờ cơ chế giữ chỗ tồn kho (reserve) lúc thanh toán (checkout), lỗi thì hoàn tác (rollback) lại |

| Bằng chứng | Video 2 máy bấm cùng lúc + lịch sử biến động kho (tồn trước/sau) + nhật ký lỗi |

**KPI 3: Số trên Dashboard báo cáo khớp với đơn thật**

| Hạng mục | Nội dung |

| --- | --- |

| Mục tiêu | Số tiền trên trang báo cáo phải khớp từng đồng với đơn đã bán |

| Chỉ số đo | Số tiền báo cáo chênh lệch với cộng tay từ đơn hàng |

| Giá trị hiện tại | Cộng tay bằng bảng tính (Excel) hay lệch, mất cả buổi mới ra số |

| Giá trị mục tiêu | Khớp 100%, chênh lệch 0 đồng, mở báo cáo dưới 2 giây |

| Cách đo | Lấy tổng số đơn trong 1 tháng bất kỳ, cộng tay doanh thu rồi so với số trên trang tổng quan (dashboard - bảng điều khiển) |

| Bằng chứng | Ảnh trang báo cáo + bảng cộng tay để đối chiếu + video mở trang |

| Người đo | Nhóm sinh viên đo, GVHD xác nhận |

**KPI 4: Hiệu quả tìm kiếm và gợi ý sản phẩm trong ngành đồ gỗ**

| Hạng mục | Nội dung |

| --- | --- |

| Mục tiêu | Khách chỉ cần tìm 1 lần là ra đúng bàn ghế gỗ mình cần, trang danh sách hiện ra dưới 1,5 giây |

| Chỉ số đo | (a) Thời gian chờ khi bấm tìm, lọc sản phẩm; (b) Độ đúng của mục Sản phẩm liên quan; (c) Có bao nhiêu người tìm xong thì bỏ hàng vào giỏ |

| Giá trị hiện tại | Chưa có web lọc: khách phải kéo xem hết cả danh mục, mất khoảng 3-5 phút mới tìm được 1 món (hỏi qua phỏng vấn) |

| Giá trị mục tiêu | (a) Dưới 1,5 giây (đo 10 lần thì 9 lần phải nhanh như vậy); (b) 100% món gợi ý phải giống món đang xem ít nhất 2 trên 4 điểm: cùng loại danh mục (mã loại - categoryId), cùng loại gỗ (woodType), cùng để trong nhà hay ngoài trời (environment), cùng tầm giá; (c) Cứ 10 lần tìm thì có ít nhất 5 lần khách bỏ vào giỏ |

| Cách đo | Cho khách dùng bộ lọc 6 điều kiện: môi trường để đồ (trong nhà/ngoài trời) + phòng + loại gỗ + khoảng giá + từ khóa + số trang. Mở thẻ Mạng (Network tab) trong công cụ kiểm tra của trình duyệt (DevTools) để xem giây. Đo đường dẫn lấy danh sách sản phẩm có kèm bộ lọc |

| Bằng chứng | Ảnh chụp thẻ Mạng hiện số giây thực tế + ảnh trang chi tiết có khối Sản phẩm liên quan |

| Người đo | Giảng viên hướng dẫn xem trực tiếp trên máy của sinh viên |

**KPI 5: Bấm mã giảm giá luôn tính đúng tiền**

| Hạng mục | Nội dung |

| --- | --- |

| Mục tiêu | Nhập mã là hệ thống tự trừ đúng, không tính sai, không xài được mã hết hạn |

| Chỉ số đo | Số lần tính đúng / tổng số lần thử |

| Giá trị hiện tại | Làm tay hay tính nhầm, khách dùng mã hết hạn vẫn được giảm |

| Giá trị mục tiêu | Đúng 100%, thử 5 mã gồm mã đúng, mã hết hạn, mã chưa đủ tiền đều báo đúng |

| Cách đo | Thử 3 loại: mã đúng WELCOME10 giảm 10%, mã hết hạn, mã đơn chưa đủ 5 triệu. Xem số tiền giảm có khớp không |

| Bằng chứng | Bảng 10 lần thử đúng/sai + ảnh chụp màn hình tiền trước và sau khi giảm |

| Người đo | Nhóm sinh viên đo |


**4. Bảng Metric kỹ thuật điều chỉnh**

| Tiêu chí kỹ thuật | Chuẩn mặc định của Rubic | Chuẩn cam kết điều chỉnh | Ghi chú lý do điều chỉnh |

| --- | --- | --- | --- |

| Độ phủ kiểm thử (TC2.5) | Từ 70% mọi dòng lệnh trở lên | Từ 60% trở lên ở tầng xử lý nghiệp vụ (Service), riêng 6 chức năng chính đạt từ 80% trở lên | Hệ thống có 205 tệp Java, nhiều tệp chỉ để đựng dữ liệu (DTO), mô tả bảng (Entity), cấu hình (Config) không có logic gì để test. Đo hết sẽ bị thấp oan. Chỉ đo tầng xử lý nghiệp vụ là chỗ chứa quy tắc mua bán thật. |

| Dây chuyền làm tự động (CI/CD - tích hợp và triển khai liên tục) (TC2.6) | 6 chặng | 5 chặng: Biên dịch (Build) -> Soát lỗi viết (Lint) -> Chạy kiểm thử (Test) -> Quét lỗ hổng (Scan) -> Đưa lên mạng (Deploy) | Đồ án 1 người, máy chủ chỉ là máy chủ thử nghiệm giá rẻ, không có hệ thống lớn (để làm đủ 6 chặng. Gộp 2 loại test làm 1 vì cùng chạy 1 lệnh. |

| Số bài kiểm thử tự động |  | Có từ 70 bài kiểm thử phía máy chủ (backend) + 25 bài phía giao diện (frontend), chạy đúng 100% | Hiện có 56 bài máy chủ + 21 bài giao diện. Cam kết viết thêm cho 2 chức năng kho và giao hàng để đủ số. |

| Thời gian hiện trang sản phẩm | Dưới 2,0 giây | Dưới 1,5 giây khi dùng bộ lọc nhiều điều kiện, đo 100 lần thì 95 lần phải nhanh vậy | Đã đánh chỉ mục tìm nhanh (index) cho sản phẩm theo môi trường, loại gỗ, giá tiền. Đo trên máy chủ thử nghiệm, không tính giờ tải ảnh. |

| Số đường dẫn giao tiếp (API) |  | Từ 60 đường dẫn trở lên, có tài liệu sống (Swagger UI) + bộ thử (Postman) tiếng Việt | Hiện có sẵn 62 đường dẫn trong Postman, tài liệu tự sinh từ code. Giúp thầy bấm thử lại trong 3 phút. |

| Kiểm tra chặn sai quyền |  | 4/4 vai trò đều có test chứng minh bị chặn đúng những đường dẫn ngoài quyền, và không bị chặn những đường dẫn trong quyền | Đã có 6 bài kiểm tra phân quyền theo chức vụ (RBAC - chia quyền theo vai trò) |

| Ngôn ngữ giao diện |  | 100% tiếng Việt, tiền là đồng Việt Nam (VND), ngày kiểu Việt Nam | Người dùng chỉ đọc tiếng Việt. Không để sót chữ tiếng Anh trên nút bấm. |

| Dễ dùng lại cho người chấm |  | Đăng nhập 1 lần là bộ thử (Postman) tự nhớ mã vào cửa (token) cho các lần sau |  |

**5. Xác nhận cam kết**

- Đại diện sinh viên ký tên: ………………………….... (Ngày: …./…../202…)

- Giảng viên hướng dẫn xác nhận: …………………….. (Ngày: …./…../202…)

- Kết luận rà soát của Bộ môn: ĐẠT    KHÔNG ĐẠT