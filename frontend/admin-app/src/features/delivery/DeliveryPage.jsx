import { useCallback, useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import usePageTitle from '../../hooks/usePageTitle.js';
import { deliveryApi } from '../../services/apiDelivery.js';
import { formatDateTime, formatNumber } from '../../utils/format.js';
import { Button } from '../../components/index.js';
import CreateTripModal from './CreateTripModal.jsx';
import TripDetailModal from './TripDetailModal.jsx';
import './DeliveryPage.css';

const STATUS_LABELS = {
    PLANNING:    { label: 'Lên kế hoạch', cls: 'status--planning' },
    SHIPPING:    { label: 'Đang giao',    cls: 'status--shipping'  },
    ARRIVED:     { label: 'Đã đến nơi',   cls: 'status--arrived'   },
    RESCHEDULED: { label: 'Hoãn giao',    cls: 'status--rescheduled' },
    FAILED:      { label: 'Giao thất bại', cls: 'status--failed' },
    COMPLETED:   { label: 'Hoàn thành',   cls: 'status--completed' },
    CANCELLED:   { label: 'Đã hủy',       cls: 'status--cancelled' },
};

const TABS = [
    { key: 'all', label: 'Tất cả' },
    { key: 'PLANNING', label: 'Lên kế hoạch' },
    { key: 'SHIPPING', label: 'Đang giao' },
    { key: 'ARRIVED', label: 'Đã đến nơi' },
    { key: 'RESCHEDULED', label: 'Hoãn giao' },
    // Một tab duy nhất: lọc theo đơn FAILED (hasFailed=true) để phủ cả dữ
    // liệu cũ (status=COMPLETED/RESCHEDULED) lẫn chuyến đã chuẩn hóa FAILED.
    { key: 'FAILED', label: 'Giao thất bại' },
    { key: 'COMPLETED', label: 'Hoàn thành' },
];

function StatusBadge({ status, failedCount }) {
    // Dữ liệu cũ có thể vẫn lưu COMPLETED dù có đơn fail — hiển thị thất bại
    // để admin không nhầm rằng chuyến đã xử lý xong.
    const effective = Number(failedCount) > 0 ? 'FAILED' : status;
    const info = STATUS_LABELS[effective] || { label: effective, cls: '' };
    return <span className={`trip-status-badge ${info.cls}`}>{info.label}</span>;
}

export default function DeliveryPage() {
    usePageTitle('Chuyến xe');
    const [tab, setTab] = useState('all');
    const [search, setSearch] = useState('');
    const [trips, setTrips] = useState([]);
    const [pagination, setPagination] = useState({ page: 0, totalPages: 0, totalElements: 0 });
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showCreate, setShowCreate] = useState(false);
    const [selectedIds, setSelectedIds] = useState([]);
    const [bulkLoading, setBulkLoading] = useState(false);
    const [showCancelModal, setShowCancelModal] = useState(false);
    const [cancelReason, setCancelReason] = useState('');
    const [detailTripId, setDetailTripId] = useState(null);

    const loadPage = useCallback(async (page) => {
        setLoading(true);
        setError(null);
        try {
            const params = { page, size: 20 };
            if (search.trim()) params.search = search.trim();
            // Tab "Giao thất bại": lọc theo đơn có deliveryState=FAILED
            // (không phải status chuyến) để luôn xem được đơn giao thất bại.
            if (tab === 'FAILED') params.hasFailed = true;
            else if (tab !== 'all') params.status = tab;
            const data = await deliveryApi.listTrips(params);
            setTrips(data.items || []);
            setPagination({
                page: data.page ?? page,
                totalPages: data.totalPages ?? 0,
                totalElements: data.totalElements ?? 0,
            });
            // Reset selection khi load lại
            setSelectedIds([]);
        } catch (err) {
            setError(err?.message || 'Không thể tải danh sách chuyến xe');
        } finally {
            setLoading(false);
        }
    }, [tab, search]);

    useEffect(() => { loadPage(0); }, [loadPage]);

    const columns = useMemo(() => [
        {
            key: '_select', header: '', width: 50,
            render: (r) => {
                if (r.status !== 'PLANNING') {
                    return <span className="text-muted">—</span>;
                }
                const checked = selectedIds.includes(r.id);
                return (
                    <input
                        type="checkbox"
                        checked={checked}
                        onChange={() => toggleSelect(r.id)}
                        aria-label={`Chọn chuyến ${r.tripNumber}`}
                    />
                );
            },
        },
        {
            key: 'tripNumber', header: 'Số chuyến', width: 160,
            render: (r) => <strong>{r.tripNumber}</strong>,
        },
        {
            key: '_actions', header: 'Hành động', width: 320,
            render: (r) => {
                // Nút "Hoàn thành" đã bỏ — trip tự động chuyển sang HOÀN THÀNH
                // khi TẤT CẢ đơn trong chuyến đã DELIVERED (xem finalizeTripAfterAction).
                // Chỉ nhân viên kho bắt đầu giao/hủy chuyến; không hoàn thành thủ công.
                return (
                    <div className="row-actions">
                        {/* Luôn có nút xem chi tiết — áp dụng cho MỌI trạng thái */}
                        <button
                            type="button"
                            className="btn-row btn-row--secondary"
                            onClick={() => setDetailTripId(r.id)}
                        >Chi tiết</button>

                        {r.status === 'RESCHEDULED' && (
                            <span className="row-hint" title="Chuyến đang chờ giao lại theo khung giờ đã hẹn. Hoàn thành sau khi tạo và xử lý xong chuyến giao lại.">
                                ⏳ Hoãn giao — chờ khung giờ giao lại
                            </span>
                        )}

                        {r.status === 'PLANNING' && (
                            <>
                                <button
                                    type="button"
                                    className="btn-row btn-row--primary"
                                    disabled={bulkLoading}
                                    onClick={async () => {
                                        try {
                                            await deliveryApi.startShipping(r.id);
                                            toast.success(`Đã bắt đầu giao ${r.tripNumber}`);
                                            loadPage(pagination.page);
                                        } catch (e) {
                                            toast.error(e?.message || 'Thất bại');
                                        }
                                    }}
                                >Xác nhận giao</button>
                                <button
                                    type="button"
                                    className="btn-row btn-row--danger"
                                    disabled={bulkLoading}
                                    onClick={async () => {
                                        if (!window.confirm(`Hủy chuyến ${r.tripNumber}?`)) return;
                                        try {
                                            await deliveryApi.cancelTrip(r.id, '');
                                            toast.success(`Đã hủy ${r.tripNumber}`);
                                            loadPage(pagination.page);
                                        } catch (e) {
                                            toast.error(e?.message || 'Thất bại');
                                        }
                                    }}
                                >Hủy chuyến</button>
                            </>
                        )}

                        {r.status === 'SHIPPING' && (
                            <span className="row-hint" title="Chuyến xe tự hoàn thành khi tất cả đơn đã giao thành công.">
                                🚚 Đang giao — tự hoàn thành khi giao xong
                            </span>
                        )}

                        {r.status === 'ARRIVED' && (
                            <span className="row-hint" title="Tài xế đang xử lý đơn cuối. Chuyến xe tự hoàn thành khi giao xong.">
                                📍 Đã đến nơi — tự hoàn thành khi giao xong
                            </span>
                        )}
                    </div>
                );
            },
        },
        {
            key: 'status', header: 'Trạng thái', width: 200,
            render: (r) => (
                <div>
                    <StatusBadge status={r.status} failedCount={r.failedCount} />
                    {r.rescheduleCount > 0 && (
                        <div style={{ fontSize: 11, color: '#b45309', marginTop: 4 }}>
                            ⚠ Hoãn {r.rescheduleCount} lần
                        </div>
                    )}
                </div>
            ),
        },
        {
            key: 'vehicleTypeName', header: 'Loại xe', width: 140,
            render: (r) => r.vehicle?.displayName || r.vehicleTypeName || '—',
        },
        {
            key: 'driverName', header: 'Tài xế', width: 150,
            render: (r) => r.driverName
                ? <span>{r.driverName}<br /><small className="text-muted">{r.driverPhone || ''}</small></span>
                : '—',
        },
        {
            key: 'totalOrders', header: 'Số đơn', width: 110, align: 'right',
            render: (r) => (
                <div>
                    <span>{formatNumber(r.totalOrders)}</span>
                    {r.failedCount > 0 && (
                        <div style={{ fontSize: 11, color: '#b91c1c', marginTop: 2 }}>
                            ✗ {r.failedCount} thất bại
                        </div>
                    )}
                    {r.rescheduledCount > 0 && (
                        <div style={{ fontSize: 11, color: '#b45309', marginTop: 2 }}>
                            ⏳ {r.rescheduledCount} hoãn
                        </div>
                    )}
                </div>
            ),
        },
        {
            key: 'totalWeightKg', header: 'Tải trọng (kg)', width: 110, align: 'right',
            render: (r) => r.totalWeightKg > 0 ? `${r.totalWeightKg.toFixed(1)} kg` : '—',
        },
        {
            key: 'totalVolumeM3', header: 'Thể tích (m³)', width: 110, align: 'right',
            render: (r) => r.totalVolumeM3 > 0 ? `${r.totalVolumeM3.toFixed(2)} m³` : '—',
        },
        {
            key: 'createdAt', header: 'Ngày tạo', width: 140,
            render: (r) => formatDateTime(r.createdAt),
        },
    ], [selectedIds, bulkLoading, pagination.page, loadPage, tab, search]);

    const handleSearch = (e) => {
        e.preventDefault();
        loadPage(0);
    };

    // Chỉ các chuyến PLANNING mới cho phép chọn để bulk action
    const selectableIds = useMemo(
        () => trips.filter((t) => t.status === 'PLANNING').map((t) => t.id),
        [trips]
    );

    const toggleSelect = (id) => {
        setSelectedIds((prev) =>
            prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
        );
    };

    const toggleSelectAll = () => {
        if (selectedIds.length === selectableIds.length) {
            setSelectedIds([]);
        } else {
            setSelectedIds([...selectableIds]);
        }
    };

    const handleBulkStart = async () => {
        if (selectedIds.length === 0) return;
        setBulkLoading(true);
        try {
            const res = await deliveryApi.bulkStartShipping(selectedIds);
            toast.success(
                `Đã bắt đầu giao ${res.successCount ?? selectedIds.length} chuyến` +
                (res.failureCount > 0 ? `, ${res.failureCount} thất bại` : '')
            );
            if (res.errors?.length > 0) {
                console.warn('Bulk start errors:', res.errors);
            }
            setSelectedIds([]);
            loadPage(pagination.page);
        } catch (err) {
            toast.error(err?.message || 'Không thể bắt đầu giao hàng');
        } finally {
            setBulkLoading(false);
        }
    };

    const handleBulkCancel = async () => {
        if (selectedIds.length === 0) return;
        setBulkLoading(true);
        try {
            const res = await deliveryApi.bulkCancelTrips(selectedIds, cancelReason);
            toast.success(
                `Đã hủy ${res.successCount ?? selectedIds.length} chuyến` +
                (res.failureCount > 0 ? `, ${res.failureCount} thất bại` : '')
            );
            setShowCancelModal(false);
            setCancelReason('');
            setSelectedIds([]);
            loadPage(pagination.page);
        } catch (err) {
            toast.error(err?.message || 'Không thể hủy chuyến xe');
        } finally {
            setBulkLoading(false);
        }
    };

    return (
        <div className="admin-page delivery-page">
            <header className="admin-page__header">
                <div>
                    <h1>Chuyến xe</h1>
                    <p className="admin-page__sub">{pagination.totalElements} chuyến xe</p>
                </div>
                <Button variant="primary" size="md" onClick={() => setShowCreate(true)}>
                    + Tạo chuyến xe
                </Button>
            </header>

            <div className="delivery-tabs">
                {TABS.map((t) => (
                    <button
                        key={t.key}
                        type="button"
                        className={`inv-tab ${tab === t.key ? 'is-active' : ''}`}
                        onClick={() => setTab(t.key)}
                    >
                        {t.label}
                    </button>
                ))}
            </div>

            <form className="delivery-search" onSubmit={handleSearch}>
                <input
                    type="text"
                    placeholder="Tìm số chuyến (phân cách bằng dấu phẩy hoặc khoảng trắng nếu nhập nhiều)..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                />
                <button type="submit" className="btn-search">Tìm</button>
            </form>

            {error && (
                <div className="inventory-page__error">
                    <strong>Lỗi.</strong> {error}
                    <button type="button" onClick={() => loadPage(pagination.page)}>Thử lại</button>
                </div>
            )}

            {!loading && !error && trips.length === 0 && (
                <div className="delivery-empty">
                    <p>Chưa có chuyến xe nào.</p>
                    <Button variant="outline" size="sm" onClick={() => setShowCreate(true)}>
                        Tạo chuyến xe đầu tiên
                    </Button>
                </div>
            )}

            {selectedIds.length > 0 && (
                <div className="bulk-action-bar">
                    <span className="bulk-action-bar__count">
                        Đã chọn <strong>{selectedIds.length}</strong> chuyến xe
                    </span>
                    <div className="bulk-action-bar__buttons">
                        <Button
                            variant="primary"
                            size="sm"
                            disabled={bulkLoading}
                            onClick={handleBulkStart}
                        >
                            {bulkLoading ? 'Đang xử lý…' : `Bắt đầu giao ${selectedIds.length} chuyến`}
                        </Button>
                        <Button
                            variant="danger"
                            size="sm"
                            disabled={bulkLoading}
                            onClick={() => setShowCancelModal(true)}
                        >
                            Hủy {selectedIds.length} chuyến
                        </Button>
                        <Button
                            variant="outline"
                            size="sm"
                            onClick={() => setSelectedIds([])}
                        >
                            Bỏ chọn
                        </Button>
                    </div>
                </div>
            )}

            {!loading && !error && trips.length > 0 && (
                <div className="delivery-table-wrap">
                    <table className="delivery-table">
                        <thead>
                            <tr>
                                {columns.map((c) => (
                                    <th key={c.key} style={{ width: c.width, textAlign: c.align || 'left' }}>
                                        {c.key === '_select' && selectableIds.length > 0 ? (
                                            <input
                                                type="checkbox"
                                                checked={selectedIds.length === selectableIds.length && selectableIds.length > 0}
                                                onChange={toggleSelectAll}
                                                aria-label="Chọn tất cả"
                                            />
                                        ) : c.header}
                                    </th>
                                ))}
                            </tr>
                        </thead>
                        <tbody>
                            {trips.map((t) => (
                                <tr key={t.id}>
                                    {columns.map((c) => (
                                        <td key={c.key} style={{ textAlign: c.align || 'left' }}>
                                            {c.render(t)}
                                        </td>
                                    ))}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}

            {loading && <p className="delivery-loading">Đang tải…</p>}

            {pagination.totalPages > 1 && (
                <div className="delivery-pagination">
                    <button
                        type="button"
                        className="inv-tab"
                        disabled={pagination.page === 0}
                        onClick={() => loadPage(pagination.page - 1)}
                    >← Trang trước</button>
                    <span>Trang {pagination.page + 1} / {pagination.totalPages} ({pagination.totalElements} chuyến)</span>
                    <button
                        type="button"
                        className="inv-tab"
                        disabled={pagination.page >= pagination.totalPages - 1}
                        onClick={() => loadPage(pagination.page + 1)}
                    >Trang sau →</button>
                </div>
            )}

            {showCreate && (
                <CreateTripModal
                    onClose={() => setShowCreate(false)}
                    onDone={() => { setShowCreate(false); loadPage(0); }}
                />
            )}

            {detailTripId && (
                <TripDetailModal
                    tripId={detailTripId}
                    onClose={() => setDetailTripId(null)}
                    onChange={() => loadPage(pagination.page)}
                />
            )}

            {showCancelModal && (
                <div className="modal-overlay" onClick={() => setShowCancelModal(false)}>
                    <div className="modal-card" onClick={(e) => e.stopPropagation()}>
                        <h3>Hủy {selectedIds.length} chuyến xe</h3>
                        <p className="text-muted">
                            Các chuyến xe đã chọn sẽ chuyển sang trạng thái <strong>Đã hủy</strong>.
                        </p>
                        <label className="modal-label">
                            Lý do hủy (tuỳ chọn)
                            <textarea
                                value={cancelReason}
                                onChange={(e) => setCancelReason(e.target.value)}
                                placeholder="Nhập lý do hủy..."
                                rows={3}
                                style={{ width: '100%', marginTop: 6 }}
                            />
                        </label>
                        <div className="modal-actions">
                            <Button
                                variant="outline"
                                size="sm"
                                onClick={() => { setShowCancelModal(false); setCancelReason(''); }}
                            >Đóng</Button>
                            <Button
                                variant="danger"
                                size="sm"
                                disabled={bulkLoading}
                                onClick={handleBulkCancel}
                            >{bulkLoading ? 'Đang xử lý…' : 'Xác nhận hủy'}</Button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
