import { Link } from 'react-router-dom';
import usePageTitle from '../hooks/usePageTitle.js';
import './LegalPages.css';

/**
 * TermsOfUsePage — /dieu-khoan-su-dung
 * Điều khoản sử dụng. Nội dung do chủ shop cung cấp, render tĩnh.
 */
export default function TermsOfUsePage() {
    usePageTitle('Điều khoản sử dụng');

    return (
        <div className="legal-page">
            <p className="legal-page__breadcrumb">
                <Link to="/">Trang chủ</Link> / Điều khoản sử dụng
            </p>
            <h1 className="legal-page__title">Điều khoản sử dụng</h1>
            <p className="legal-page__updated">Hiệu lực từ ngày: [.../.../2026]</p>

            <section className="legal-page__section">
                <h2>1. Đối tượng và tài khoản</h2>
                <ul>
                    <li>Đủ 18 tuổi hoặc có người giám hộ. Một SĐT/email một tài khoản.</li>
                    <li>Bạn chịu trách nhiệm bảo mật OTP/mật khẩu.</li>
                    <li>Woodfurni được khóa tài khoản nếu phát hiện đặt ảo, spam đánh giá, lợi dụng mã giảm giá.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>2. Sản phẩm và giá</h2>
                <ul>
                    <li>Đồ gỗ tự nhiên (Sồi, Óc chó, Tếch, Tràm, Thông) nên vân gỗ/màu sắc thực tế chênh ±5-10% so với ảnh.</li>
                    <li>Giá hiển thị đã gồm VAT, chưa gồm phí vận chuyển và chiết khấu mã giảm giá (PERCENTAGE/FIXED_AMOUNT, có đơn tối thiểu và lượt dùng).</li>
                    <li>Giá trong giỏ được refresh theo catalog, chốt giá cuối tại lúc bấm Thanh toán sau khi validate tồn khả dụng (đã trừ hàng giữ chỗ).</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>3. Đặt hàng và hợp đồng điện tử</h2>
                <ul>
                    <li>Bấm Đặt hàng = bạn gửi đề nghị giao kết. Hợp đồng phát sinh khi chúng tôi chuyển PENDING → CONFIRMED và gửi email/Socket thông báo.</li>
                    <li>Chúng tôi được hủy nếu hết hàng, sai giá hệ thống, mã giảm giá hết hạn — khi đó hoàn tồn và hoàn lượt dùng mã + hoàn tiền trong 3-7 ngày.</li>
                </ul>
                <div className="legal-page__note">
                    Bạn được hủy khi đơn ở PENDING/CONFIRMED (có lý do) tại{' '}
                    <Link to="/orders">Đơn của tôi → Hủy</Link>. Đơn đã PROCESSING/SHIPPING liên hệ
                    hotline, phí xe đã điều có thể không hoàn.
                </div>
            </section>

            <section className="legal-page__section">
                <h2>4. Thanh toán</h2>
                <ul>
                    <li>Hiện áp dụng: COD (tiền mặt/chuyển khoản khi nhận).</li>
                    <li>Thẻ/ví online đang ở chế độ sandbox thử nghiệm, sẽ thông báo khi mở chính thức.</li>
                    <li>Đơn COD &gt; [...] triệu có thể yêu cầu cọc [...]%.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>5. Đánh giá</h2>
                <ul>
                    <li>Chỉ khách đã mua và đơn DELIVERED mới được viết 1 đánh giá / sản phẩm / đơn.</li>
                    <li>Cấm từ ngữ thô tục, tiết lộ SĐT/địa chỉ.</li>
                    <li>Nhân viên nội dung/quản trị được ẩn đánh giá vi phạm và tính lại điểm đánh giá.</li>
                </ul>
            </section>

            <section className="legal-page__section">
                <h2>6. Sở hữu trí tuệ</h2>
                <p>
                    Toàn bộ ảnh, mô tả, logo Mộc Việt Furniture thuộc Woodfurni.
                    Cấm sao chép vì mục đích thương mại.
                </p>
            </section>

            <section className="legal-page__section">
                <h2>7. Giới hạn trách nhiệm</h2>
                <ul>
                    <li>Với gỗ ngoài trời, bảo hành không bao gồm bạc màu/phồng rộp do ngâm nước, để trực tiếp mưa nắng không bảo dưỡng.</li>
                    <li>Mức bồi thường tối đa không vượt giá trị đơn hàng đó.</li>
                </ul>
                <p>Giải quyết tranh chấp: thương lượng → hòa giải → TAND nơi Woodfurni đặt trụ sở theo Luật NTD 2023.</p>
            </section>

            <Link to="/" className="legal-page__back">← Về trang chủ</Link>
        </div>
    );
}
