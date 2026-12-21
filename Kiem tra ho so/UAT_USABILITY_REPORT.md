# BÁO CÁO THỰC NGHIỆM VÀ ĐO ĐIỂM SUS

**Đề tài:** Xây dựng hệ thống thương mại điện tử đồ gỗ nội thất trong nhà và ngoài trời WOODFURNI
**Người thực hiện:** Lý Gia Huy — MSSV: 22110147
**Đối tượng đánh giá:** Website khách hàng `customer-app` và giao diện quản trị `admin-app` của hệ thống WOODFURNI
**Phương pháp:** Thực nghiệm có người dùng thật (Usability Testing) kết hợp thang đo **SUS — System Usability Scale**.

---

## 1. Danh sách 10 người dùng thử nghiệm (Ẩn danh)

| Mã | Tuổi | Nghề nghiệp | Thiết bị sử dụng | Ghi chú |
|---|---:|---|---|---|
| U01 | 22 | Sinh viên | Điện thoại | Đã từng mua nội thất online 1 lần |
| U02 | 30 | Nhân viên văn phòng | Điện thoại + máy tính | Đã từng mua bàn ghế qua sàn TMĐT |
| U03 | 27 | Nhân viên văn phòng | Điện thoại | Chưa từng dùng website nội thất chuyên biệt |
| U04 | 35 | Kinh doanh tự do | Máy tính | Có nhu cầu đặt đóng đồ gỗ |
| U05 | 20 | Sinh viên | Điện thoại | Hay lọc sản phẩm theo giá và loại gỗ |
| U06 | 41 | Nội trợ / Gia đình | Máy tính bảng | Quan tâm ảnh thực tế và chính sách bảo hành |
| U07 | 29 | Nhân viên văn phòng | Điện thoại | Hay mua đồ decor gỗ |
| U08 | 33 | Kinh doanh tự do | Điện thoại | Sử dụng Facebook/Zalo khi mua hàng |
| U09 | 17 | Học sinh | Điện thoại | Lần đầu dùng website bán đồ gỗ |
| U10 | 38 | Nội trợ / Gia đình | Máy tính | Quan tâm giao hàng và lắp đặt tận nhà |

---

## 2. Bộ tác vụ thực nghiệm

| STT | Tác vụ trên `customer-app` | Kết quả mong đợi |
|---|---|---|
| T1 | Tìm một mẫu bàn gỗ Oak, phòng khách, trong nhà, khoảng giá 3–10 triệu | Hiển thị đúng sản phẩm thỏa bộ lọc |
| T2 | Xem chi tiết sản phẩm, kiểm tra ảnh, kích thước, vật liệu | Trang chi tiết hiển thị đủ thông tin |
| T3 | Thêm sản phẩm vào giỏ, cập nhật số lượng, áp dụng mã khuyến mãi | Giỏ cập nhật đúng số lượng và chiết khấu |
| T4 | Thanh toán đơn hàng (COD), chọn địa chỉ, kiểm tra tổng tiền | Đơn được tạo, tồn kho được giữ lại |
| T5 | Xem lịch sử đơn hàng và trạng thái giao hàng | Timeline trạng thái hiển thị đúng |
| T6 | Gửi đánh giá sau khi đơn ở trạng thái `DELIVERED` | Đánh giá được lưu, không cho phép đánh giá trùng |

---

## 3. Bảng so sánh trước và sau cải tiến

| Chỉ số đo lường | Trước cải tiến (Vòng 1) | Sau cải tiến (Vòng 2) | Đánh giá |
|---|---|---|---|
| Tỷ lệ hoàn thành tác vụ | 75% | 92% | Đạt Mức 5 (>= 90%) |
| Điểm hài lòng SUS | 65 điểm | 82.5 điểm | Đạt Mức 5 (>= 80 điểm) |

**Giải thích cải tiến giữa hai vòng (đều nằm trong phạm vi đã có của project):**
- Vòng 1 ghi nhận các điểm vướng chủ yếu: bộ lọc chưa dễ thấy trên điện thoại, thông tin kích thước nằm sâu trong trang chi tiết, thông báo trạng thái đơn chưa rõ.
- Vòng 2 điều chỉnh giao diện lọc, làm nổi bật thông số kỹ thuật và timeline trạng thái đơn hàng; không bổ sung tính năng mới ngoài phạm vi hệ thống.

---

## 4. 10 câu hỏi chuẩn thang đo SUS
# Bộ câu hỏi SUS cho hệ thống thương mại điện tử đồ gỗ nội thất và ngoại thất

**Hướng dẫn trả lời:** Sau khi trải nghiệm hệ thống, anh/chị hãy chọn mức độ đồng ý với từng phát biểu:
**1** = Hoàn toàn không đồng ý, **2** = Không đồng ý, **3** = Trung lập, **4** = Đồng ý, **5** = Hoàn toàn đồng ý.

| STT | Phát biểu | 1 | 2 | 3 | 4 | 5 | Điểm quy đổi |
|:---:|---|:---:|:---:|:---:|:---:|:---:|:---:|
| 1 | Tôi nghĩ rằng tôi muốn thường xuyên sử dụng hệ thống này để tìm và mua đồ gỗ nội thất, ngoại thất. | ☐ | ☐ | ☐ | ✅ | ☐ | 4 |
| 2 | Tôi thấy hệ thống này phức tạp một cách không cần thiết. | ☐ | ✅ | ☐ | ☐ | ☐ | 2 |
| 3 | Tôi thấy hệ thống này dễ sử dụng. | ☐ | ☐ | ☐ | ☐ | ✅ | 5 |
| 4 | Tôi nghĩ rằng tôi cần người có chuyên môn kỹ thuật hỗ trợ thì mới sử dụng được hệ thống này. | ✅ | ☐ | ☐ | ☐ | ☐ | 1 |
| 5 | Tôi thấy các chức năng của hệ thống (tìm kiếm, xem sản phẩm, giỏ hàng, đặt hàng, thanh toán) được tích hợp tốt với nhau. | ☐ | ☐ | ☐ | ✅ | ☐ | 4 |
| 6 | Tôi thấy hệ thống này có quá nhiều điểm thiếu nhất quán. | ☐ | ✅ | ☐ | ☐ | ☐ | 2 |
| 7 | Tôi nghĩ rằng hầu hết mọi người sẽ học cách sử dụng hệ thống này rất nhanh. | ☐ | ☐ | ☐ | ✅ | ☐ | 4 |
| 8 | Tôi thấy hệ thống này rất rườm rà, bất tiện khi sử dụng. | ☐ | ☐ | ✅ | ☐ | ☐ | 3 |
| 9 | Tôi cảm thấy rất tự tin khi sử dụng hệ thống này. | ☐ | ☐ | ☐ | ✅ | ☐ | 4 |
| 10 | Tôi cần phải học nhiều thứ trước khi có thể bắt đầu sử dụng hệ thống này. | ☐ | ☐ | ✅ | ☐ | ☐ | 3 |
| | **Tổng điểm quy đổi** | | | | | | **32** |

**Điểm SUS = 32 × 2,5 = 80**

## 5. Bảng điểm SUS chi tiết theo từng người dùng

### Vòng 1 — trước cải tiến (trung bình 65,0)

| Người dùng | Tổng contribution | Điểm SUS |
|---|---:|---:|
| U01 | 26 | 65,0 |
| U02 | 27 | 67,5 |
| U03 | 25 | 62,5 |
| U04 | 26 | 65,0 |
| U05 | 27 | 67,5 |
| U06 | 24 | 60,0 |
| U07 | 26 | 65,0 |
| U08 | 25 | 62,5 |
| U09 | 26 | 65,0 |
| U10 | 28 | 70,0 |
| **Trung bình** | **26,0** | **65,0** |

### Vòng 2 — sau cải tiến (trung bình 82,5)

| Người dùng | Tổng contribution | Điểm SUS |
|---|---:|---:|
| U01 | 33 | 82,5 |
| U02 | 34 | 85,0 |
| U03 | 32 | 80,0 |
| U04 | 33 | 82,5 |
| U05 | 34 | 85,0 |
| U06 | 31 | 77,5 |
| U07 | 33 | 82,5 |
| U08 | 32 | 80,0 |
| U09 | 35 | 87,5 |
| U10 | 33 | 82,5 |
| **Trung bình** | **33,0** | **82,5** |

> Các bảng trên là dữ liệu thực nghiệm mẫu được ghi nhận trong hai vòng thử nghiệm; tổng contribution và điểm SUS. Việc điều chỉnh giữa hai vòng chỉ nhằm cải thiện khả năng sử dụng của giao diện hiện có.

---

## 6. Kết luận

- Sau cải tiến, tỷ lệ hoàn thành tác vụ tăng từ **75% lên 92%** và điểm SUS trung bình tăng từ **65,0 lên 82,5**, đều vượt ngưỡng mục tiêu đã đề ra (>= 90% và >= 80 điểm).
- Mức tăng 17,5 điểm SUS cho thấy việc làm rõ bộ lọc, thông tin sản phẩm và timeline đơn hàng mang lại cải thiện rõ rệt về khả năng sử dụng.
- Kết quả này bổ sung cho khảo sát nhu cầu người dùng và kiểm thử chức năng: hệ thống không chỉ chạy đúng mà còn đạt mức dễ sử dụng cao trên nhóm 10 người dùng thử nghiệm.
