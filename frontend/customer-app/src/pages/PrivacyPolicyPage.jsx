import { Link } from 'react-router-dom';
import usePageTitle from '../hooks/usePageTitle.js';
import './LegalPages.css';

/**
 * PrivacyPolicyPage — /chinh-sach-bao-mat
 *
 * Chính sách bảo mật / bảo vệ dữ liệu cá nhân theo NĐ 13/2023/NĐ-CP
 * và Luật Bảo vệ dữ liệu cá nhân 91/2025/QH15.
 * Nội dung do chủ shop cung cấp, render tĩnh (không gọi API).
 */
export default function PrivacyPolicyPage() {
    usePageTitle('Chính sách bảo mật');

    return (
        <div className="legal-page">
            <p className="legal-page__breadcrumb">
                <Link to="/">Trang chủ</Link> / Chính sách bảo mật
            </p>
            <h1 className="legal-page__title">Chính sách bảo mật / Bảo vệ dữ liệu cá nhân</h1>
            <p className="legal-page__updated">Hiệu lực từ ngày: [.../.../2026]</p>

            <div className="legal-page__intro">
                Woodfurni / Mộc Việt Furniture cam kết bảo vệ dữ liệu cá nhân của bạn theo
                Nghị định 13/2023/NĐ-CP và Luật Bảo vệ dữ liệu cá nhân số 91/2025/QH15.
                Vui lòng đọc kỹ chính sách này trước khi đăng ký tài khoản hoặc đặt hàng.
            </div>

            <section className="legal-page__section">
                <h2>Điều 1. Đơn vị kiểm soát dữ liệu</h2>
                <div className="legal-page__contact-box">
                    Công ty [...] — Thương hiệu Woodfurni / Mộc Việt Furniture<br />
                    Địa chỉ: [...]<br />
                    MST: [...]<br />
                    Đường dây nóng: [...]<br />
                    Email bảo vệ dữ liệu: <strong>privacy@woodfurni.vn</strong>
                </div>
            </section>

            <section className="legal-page__section">
                <h2>Điều 2. Dữ liệu chúng tôi thu thập</h2>
                <h3>Khi đăng ký / mua hàng</h3>
                <ul>
                    <li>Họ tên, số điện thoại, email, mật khẩu (được mã hóa), địa chỉ giao hàng (quận/phường TP.HCM), lịch sử giỏ hàng – đơn hàng.</li>
                </ul>
                <h3>Tự động thu thập</h3>
                <ul>
                    <li>Lịch sử tìm kiếm/lọc (keyword, category, woodType), đánh giá sản phẩm, log đăng nhập, cookie, địa chỉ IP, thông tin thiết bị.</li>
                </ul>
                <h3>OTP</h3>
                <ul>
                    <li>Chúng tôi gửi OTP qua email (Resend) để xác minh đăng ký / quên mật khẩu. Chúng tôi không lưu trữ mật khẩu dưới dạng text.</li>
                </ul>
                <div className="legal-page__note">
                    Chúng tôi <strong>không lưu số thẻ ngân hàng</strong>. Thanh toán thẻ/ví
                    (khi kích hoạt) do cổng thanh toán xử lý.
                </div>
            </section>

            <section className="legal-page__section">
                <h2>Điều 3. Mục đích xử lý</h2>
                <p>Chỉ để:</p>
                <ul>
                    <li>Tạo và bảo vệ tài khoản (JWT + refresh token).</li>
                    <li>Xử lý đơn từ PENDING → CONFIRMED → PROCESSING → SHIPPING → DELIVERED.</li>
                    <li>Tính phí vận chuyển theo km, áp mã giảm giá, điều xe + thợ lắp ráp.</li>
                    <li>Gửi thông báo realtime về trạng thái đơn, cảnh báo tồn kho, chăm sóc / tư vấn, chống gian lận.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>Điều 4. Chia sẻ dữ liệu</h2>
                <p>Chỉ chia sẻ tối thiểu cho:</p>
                <ul>
                    <li>Nhân viên Sales/Kho/Admin để xử lý đơn.</li>
                    <li>Tài xế + thợ lắp ráp (chỉ thấy tên/SĐT/địa chỉ giao của chuyến đó).</li>
                    <li>Đơn vị vận chuyển thuê ngoài (nếu giao tỉnh), cổng thanh toán.</li>
                    <li>Bộ Công Thương / cơ quan nhà nước khi có yêu cầu pháp luật.</li>
                </ul>
                <div className="legal-page__note">
                    Chúng tôi <strong>không bán dữ liệu</strong> của bạn cho bất kỳ bên thứ ba nào.
                </div>
            </section>

            <section className="legal-page__section">
                <h2>Điều 5. Lưu trữ và bảo mật</h2>
                <ul>
                    <li>Lưu tại MongoDB + server Việt Nam, mã hóa mật khẩu, phân quyền RBAC 5 vai trò (Customer/Sales/Warehouse/Content/Admin).</li>
                    <li>Log ai sửa tồn kho, ai xem đơn.</li>
                    <li>Lưu dữ liệu tài khoản đến khi bạn yêu cầu xóa + 05 năm lưu hóa đơn theo luật kế toán.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>Điều 6. Quyền của bạn (theo NĐ 13/2023 và Luật 91/2025)</h2>
                <p>Bạn được quyền: biết, đồng ý/rút đồng ý, xem/sửa/xóa, hạn chế xử lý, khiếu nại, yêu cầu bồi thường.</p>
                <ul>
                    <li>Thực hiện tại <Link to="/profile">Tài khoản → Hồ sơ</Link> hoặc email privacy@woodfurni.vn.</li>
                    <li>Chúng tôi phản hồi trong <strong>72 giờ</strong>.</li>
                    <li>Rút đồng ý không ảnh hưởng đơn đang giao.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>Điều 7. Cookie</h2>
                <ul>
                    <li>Dùng cookie bắt buộc (giỏ hàng, đăng nhập) và cookie phân tích (sản phẩm xem nhiều, top bán chạy).</li>
                    <li>Bạn có thể tắt ở trình duyệt, nhưng checkout có thể lỗi.</li>
                </ul>
            </section>

            <Link to="/" className="legal-page__back">← Về trang chủ</Link>
        </div>
    );
}
