import { Link } from 'react-router-dom';
import usePageTitle from '../hooks/usePageTitle.js';
import './LegalPages.css';

/**
 * ShippingPolicyPage — /chinh-sach-van-chuyen
 * Chính sách vận chuyển - giao nhận - lắp đặt. Nội dung do chủ shop cung cấp.
 */
export default function ShippingPolicyPage() {
    usePageTitle('Chính sách vận chuyển');

    return (
        <div className="legal-page">
            <p className="legal-page__breadcrumb">
                <Link to="/">Trang chủ</Link> / Chính sách vận chuyển
            </p>
            <h1 className="legal-page__title">Chính sách vận chuyển – Giao nhận – Lắp đặt</h1>
            <p className="legal-page__updated">Hiệu lực từ ngày: [.../.../2026]</p>

            <div className="legal-page__intro">
                Đây là phần quan trọng nhất với đồ gỗ cồng kềnh. Vui lòng đọc kỹ trước
                khi xác nhận đặt hàng.
            </div>

            <section className="legal-page__section">
                <h2>1. Phạm vi và hình thức</h2>
                <ul>
                    <li><strong>Nội thành TP.HCM:</strong> xe nhà Woodfurni (Van nhỏ / Tải nhẹ / Tải trung), kiểm tra tải 3 chiều kg – m³ – cm trước khi tạo chuyến.</li>
                    <li><strong>Tỉnh/thành khác:</strong> thuê đối tác, tháo rời + đóng kiện gỗ, không bao gồm lắp ráp miễn phí.</li>
                    <li>Miễn phí xem trước phí ship theo quận-phường + km ở trang thanh toán.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>2. Phí và thời gian</h2>
                <p>
                    Phí = phí theo km (bảng khoảng cách quận) + phụ phí cồng kềnh
                    (dài &gt; 2m / phải dùng tải trung) + phí lầu (không thang máy) + phí lắp ráp
                    ngoại thành (nếu có). Miễn phí giao hàng theo mã giảm giá/sự kiện sẽ trừ trực tiếp.
                </p>
                <ul>
                    <li>Thời gian chuẩn bị 1-3 ngày (CONFIRMED → PROCESSING → SHIPPING).</li>
                    <li>Giao TP.HCM 1-2 ngày sau khi xe lăn bánh, tỉnh 3-7 ngày.</li>
                    <li>Tiến trình xem tại <Link to="/orders">Theo dõi đơn hàng</Link>: Đã lấy hàng → Đang vận chuyển → Đang giao.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>3. Giao nhận và đồng kiểm — BẮT BUỘC với đồ gỗ</h2>
                <ul>
                    <li>Khách / người nhận vui lòng đồng kiểm với tài xế + thợ: số lượng, móp méo, nứt, thiếu phụ kiện.</li>
                    <li>Ký phiếu giao hàng + biên nhận thu tiền (nếu COD).</li>
                    <li>Nếu phát hiện lỗi, ghi chú vào biên bản và chụp ảnh, không cần thanh toán nốt phần COD cho SP lỗi.</li>
                </ul>
                <div className="legal-page__note">
                    Sau khi ký nhận nguyên vẹn, khiếu nại trầy xước vận chuyển sau 48h sẽ chuyển
                    sang bảo hành, không đổi mới.
                </div>
            </section>

            <section className="legal-page__section">
                <h2>4. Giao lại / giao thất bại</h2>
                <ul>
                    <li>Nếu không liên lạc được: chuyến chuyển RESCHEDULED, chúng tôi hẹn giao lại 1 lần miễn phí trong 1-7 ngày với 1 trong 6 lý do (khách bận, sai địa chỉ, đường cấm tải...).</li>
                    <li>Hẹn lần 2 thu thêm phí chuyến.</li>
                    <li>Trường hợp RETURNED (từ chối nhận vô lý, địa chỉ không tồn tại): hàng về kho, bạn chịu 2 chiều xe + phí kiểm tra, chúng tôi hoàn phần còn lại.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>5. Lắp ráp</h2>
                <ul>
                    <li>Xe nội thành có tối đa 2 thợ lắp ráp nội thất đi kèm.</li>
                    <li>Thợ chỉ lắp SP của Woodfurni, không khoan tường/đi điện âm.</li>
                    <li>Dọn bao bì gọn, không mang rác cồng kềnh đi nếu chung cư cấm.</li>
                </ul>
            </section>

            <Link to="/" className="legal-page__back">← Về trang chủ</Link>
        </div>
    );
}
