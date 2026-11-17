import { useCallback, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
    ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip,
    CartesianGrid, BarChart, Bar, PieChart, Pie, Cell, Legend,
} from 'recharts';
import toast from 'react-hot-toast';
import usePageTitle from '../../hooks/usePageTitle.js';
import useDashboard from '../../hooks/useDashboard.js';
import { useRealtimeEvent } from '../../hooks/useRealtime.js';
import { useAuth } from '../../contexts/AuthContext.jsx';
import { formatCurrency, formatNumber, formatMonth, formatMonthShort, formatCompactCurrency } from '../../utils/format.js';
import { statusLabel } from '../../utils/orderMeta.js';
import './DashboardPage.css';

// Chiều cao chung cho MỌI biểu đồ trên dashboard. Khiến các khung chart-card
// có chiều cao bằng nhau (trước đây biểu đồ cột Top 10 cao hơn ~60px nên
// không khớp với biểu đồ tròn). PHẢI đồng bộ với .dashboard__chart-skeleton
// và .dashboard__chart-empty trong DashboardPage.css.
const CHART_HEIGHT = 340;

/**
 * DashboardPage — 4 KPI cards + 3 charts.
 *
 * Panels:
 *   1. Revenue Today      → GET /admin/dashboard/summary.revenueToday
 *   2. Orders Today       → GET /admin/dashboard/summary.ordersToday
 *   3. New Customers      → GET /admin/dashboard/summary.newCustomersToday
 *   4. Low-stock Products → GET /admin/dashboard/summary.lowStockCount
 *
 * Charts:
 *   A. Revenue by Month (LineChart)         ← /admin/dashboard/revenue
 *   B. Orders by Status (PieChart)          ← /admin/dashboard/orders-by-status
 *   C. Top 10 Products (BarChart horizontal  ← /admin/dashboard/top-products
 *
 * Realtime:
 *   - On `order.created` → toast "Có đơn hàng mới #ORD-xxx" and refresh
 *     the dashboard so "Orders Today" increments.
 */
export default function DashboardPage() {
    usePageTitle('Dashboard');

    const { isAuthenticated } = useAuth();
    const navigate = useNavigate();
    const {
        summary, revenue, byStatus, topProducts, environmentRevenue,
        revenuePeriod, loading, error, refresh, setRevenuePeriod,
    } = useDashboard();

    // Year/month options for the chart period picker.
    // - 12 most recent years (current year back to current-11).
    // - 12 months.
    const now = new Date();
    const yearOptions = useMemo(() => {
        const cy = now.getFullYear();
        const arr = [];
        for (let y = cy; y >= cy - 11; y--) arr.push(y);
        return arr;
    }, []);
    const monthOptions = useMemo(() => {
        const arr = [];
        for (let m = 1; m <= 12; m++) {
            arr.push({ value: m, label: `Tháng ${m}` });
        }
        return arr;
    }, []);

    const selectedYear = revenuePeriod?.year ?? now.getFullYear();
    const selectedMonth = revenuePeriod?.month ?? (now.getMonth() + 1);
    const isDailyView = revenuePeriod !== null;

    const totalInPeriod = useMemo(
        () => revenue.reduce((s, r) => s + (Number(r.revenue) || 0), 0),
        [revenue]
    );

    // Re-fetch on order.created so the Orders Today counter ticks up
    const handleOrderCreated = useCallback(
        (payload) => {
            const num = payload?.orderNumber || payload?.id || '';
            toast.success(`Có đơn hàng mới #${num}`);
            refresh();
        },
        [refresh]
    );
    useRealtimeEvent('order.created', handleOrderCreated, isAuthenticated);

    return (
        <div className="dashboard">
            <header className="dashboard__header">
                <div>
                    <h1>Dashboard</h1>
                    <p className="dashboard__sub">
                        Tổng quan kinh doanh — hôm nay, {new Date().toLocaleDateString('vi-VN')}
                    </p>
                </div>
                <button
                    type="button"
                    className="dashboard__refresh"
                    onClick={refresh}
                    disabled={loading}
                >
                    {loading ? 'Đang tải...' : '↻ Làm mới'}
                </button>
            </header>

            {error && !loading && (
                <div className="dashboard__error">
                    <strong>Không thể tải dữ liệu.</strong> {error}
                    <button type="button" onClick={refresh}>Thử lại</button>
                </div>
            )}

            {/* ===== KPI cards ===== */}
            <section className="dashboard__stats">
                <StatCard
                    icon="💰"
                    label="Doanh thu hôm nay"
                    value={summary ? formatCurrency(summary.revenueToday) : '—'}
                    tone="primary"
                    loading={loading}
                />
                <StatCard
                    icon="🧾"
                    label="Đơn hàng hôm nay"
                    value={summary ? formatNumber(summary.ordersToday) : '—'}
                    tone="info"
                    loading={loading}
                />
                <StatCard
                    icon="👥"
                    label="Khách mới hôm nay"
                    value={summary ? formatNumber(summary.newCustomersToday) : '—'}
                    tone="success"
                    loading={loading}
                />
                <StatCard
                    icon="⚠️"
                    label="Sản phẩm sắp hết hàng"
                    value={summary ? formatNumber(summary.lowStockCount) : '—'}
                    tone="warning"
                    loading={loading}
                    // Click → jump to /inventory?tab=low-stock so the admin
                    // lands directly on the Low Stock list.
                    onClick={() => navigate('/inventory?tab=low-stock')}
                    title="Xem danh sách sản phẩm sắp hết hàng"
                />
            </section>

            {/* ===== Charts row ===== */}
            <section className="dashboard__charts">
                <div className="dashboard__chart-card dashboard__chart-card--wide">
                    <header className="dashboard__chart-head dashboard__chart-head--row">
                        <div>
                            <h2>Doanh thu {isDailyView ? `tháng ${selectedMonth}/${selectedYear}` : 'theo tháng'}</h2>
                            <span className="dashboard__chart-sub">
                                {isDailyView
                                    ? `Tổng: ${formatCurrency(totalInPeriod)} — ${revenue.length} ngày`
                                    : '12 tháng gần nhất'}
                            </span>
                        </div>
                        <div className="dashboard__period-picker">
                            <select
                                className="dashboard__period-select"
                                aria-label="Chọn tháng"
                                value={selectedMonth}
                                onChange={(e) => setRevenuePeriod({
                                    year: selectedYear,
                                    month: Number(e.target.value),
                                })}
                                disabled={loading}
                            >
                                {monthOptions.map((m) => (
                                    <option key={m.value} value={m.value}>{m.label}</option>
                                ))}
                            </select>
                            <select
                                className="dashboard__period-select"
                                aria-label="Chọn năm"
                                value={selectedYear}
                                onChange={(e) => setRevenuePeriod({
                                    year: Number(e.target.value),
                                    month: selectedMonth,
                                })}
                                disabled={loading}
                            >
                                {yearOptions.map((y) => (
                                    <option key={y} value={y}>{y}</option>
                                ))}
                            </select>
                            {isDailyView && (
                                <button
                                    type="button"
                                    className="dashboard__period-reset"
                                    onClick={() => setRevenuePeriod(null)}
                                    disabled={loading}
                                    title="Quay lại 12 tháng gần nhất"
                                >
                                    12 tháng
                                </button>
                            )}
                        </div>
                    </header>
                    <div className="dashboard__chart-body">
                        {loading ? (
                            <ChartSkeleton />
                        ) : revenue.length === 0 ? (
                            <ChartEmpty text="Chưa có dữ liệu doanh thu" />
                        ) : isDailyView ? (
                            // ── Daily bar chart for the selected month ──
                            <ResponsiveContainer width="100%" height={CHART_HEIGHT}>
                                <BarChart
                                    data={revenue.map((r) => ({
                                        ...r,
                                        // "2026-09-15" → "15" for x-axis label.
                                        label: String(Number(String(r.date).split('-')[2])),
                                        revenue: Number(r.revenue) || 0,
                                    }))}
                                    margin={{ top: 10, right: 16, bottom: 0, left: 0 }}
                                >
                                    <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                                    <XAxis
                                        dataKey="label"
                                        tick={{ fontSize: 11 }}
                                        interval={0}
                                        angle={-45}
                                        textAnchor="end"
                                        height={50}
                                    />
                                    <YAxis
                                        tick={{ fontSize: 12 }}
                                        tickFormatter={(v) => formatCompactCurrency(v)}
                                        width={78}
                                        orientation="left"
                                    />
                                    <Tooltip
                                        formatter={(v) => formatCurrency(v)}
                                        labelFormatter={(label) => `Ngày ${label}/${selectedMonth}/${selectedYear}`}
                                        contentStyle={{ borderRadius: 8, fontSize: 13 }}
                                    />
                                    <Bar
                                        dataKey="revenue"
                                        name="Doanh thu"
                                        fill="#6b4f2a"
                                        radius={[4, 4, 0, 0]}
                                    />
                                </BarChart>
                            </ResponsiveContainer>
                        ) : (
                            // ── Monthly line chart (default, last 12 months) ──
                            <ResponsiveContainer width="100%" height={CHART_HEIGHT}>
                                <LineChart data={revenue.map((r) => ({
                                    ...r,
                                    // Nhãn rút gọn "01/26" để 12 tháng hiện đủ
                                    // trên trục ngang (nhãn dài sẽ bị recharts ẩn bớt).
                                    label: formatMonthShort(r.month),
                                    revenue: Number(r.revenue) || 0,
                                }))} margin={{ top: 10, right: 16, bottom: 0, left: 0 }}>
                                    <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                                    <XAxis
                                        dataKey="label"
                                        tick={{ fontSize: 12 }}
                                        interval={0}
                                        minTickGap={0}
                                        height={30}
                                    />
                                    <YAxis
                                        tick={{ fontSize: 12 }}
                                        // Rút gọn số tiền để KHÔNG bị cắt/mất ở trục dọc.
                                        tickFormatter={(v) => formatCompactCurrency(v)}
                                        width={78}
                                        orientation="left"
                                    />
                                    <Tooltip
                                        formatter={(v) => formatCurrency(v)}
                                        labelFormatter={(label, payload) => {
                                            const m = payload?.[0]?.payload?.month;
                                            return m ? `Tháng ${formatMonth(m)}` : label;
                                        }}
                                        contentStyle={{ borderRadius: 8, fontSize: 13 }}
                                    />
                                    <Line
                                        type="monotone"
                                        dataKey="revenue"
                                        name="Doanh thu"
                                        stroke="#6b4f2a"
                                        strokeWidth={2.5}
                                        dot={{ r: 4 }}
                                        activeDot={{ r: 6 }}
                                    />
                                </LineChart>
                            </ResponsiveContainer>
                        )}
                    </div>
                </div>

                <div className="dashboard__chart-card dashboard__chart-card--wide">
                    <header className="dashboard__chart-head">
                        <h2>Đơn hàng theo trạng thái</h2>
                    </header>
                    <div className="dashboard__chart-body">
                        {loading ? (
                            <ChartSkeleton />
                        ) : byStatus.length === 0 ? (
                            <ChartEmpty text="Chưa có đơn hàng" />
                        ) : (
                            <ResponsiveContainer width="100%" height={CHART_HEIGHT}>
                                <PieChart>
                                    <Pie
                                        data={byStatus}
                                        dataKey="count"
                                        nameKey="status"
                                        cx="50%" cy="50%"
                                        outerRadius={115}
                                        innerRadius={62}
                                        paddingAngle={2}
                                    >
                                        {byStatus.map((entry, i) => (
                                            <Cell key={i} fill={STATUS_COLORS[entry.status] || PIE_FALLBACK[i % PIE_FALLBACK.length]} />
                                        ))}
                                    </Pie>
                                    <Tooltip
                                        formatter={(value, name) => [value, statusLabel(name)]}
                                        contentStyle={{ borderRadius: 8, fontSize: 13 }}
                                    />
                                    <Legend
                                        formatter={(value) => statusLabel(value)}
                                        iconSize={10}
                                        wrapperStyle={{ fontSize: 12 }}
                                    />
                                </PieChart>
                            </ResponsiveContainer>
                        )}
                    </div>
                </div>

                <div className="dashboard__chart-card dashboard__chart-card--wide">
                    <header className="dashboard__chart-head">
                        <h2>Top 10 sản phẩm bán chạy</h2>
                        <span className="dashboard__chart-sub">Số lượng bán ra</span>
                    </header>
                    <div className="dashboard__chart-body">
                        {loading ? (
                            <ChartSkeleton />
                        ) : topProducts.length === 0 ? (
                            <ChartEmpty text="Chưa có dữ liệu bán hàng" />
                        ) : (
                            <ResponsiveContainer width="100%" height={CHART_HEIGHT}>
                                <BarChart
                                    data={topProducts.map((p) => ({
                                        // Defense-in-depth: backend now always returns
                                        // a non-null productName, but if a future code
                                        // path ever leaks null we still want a readable
                                        // label on the chart.
                                        name: truncate(p.productName || formatProductIdFallback(p.productId), 28),
                                        value: Number(p.totalQuantitySold) || 0,
                                    }))}
                                    layout="vertical"
                                    margin={{ top: 8, right: 24, bottom: 8, left: 12 }}
                                >
                                    <CartesianGrid strokeDasharray="3 3" stroke="#e5e7eb" />
                                    <XAxis type="number" tick={{ fontSize: 12 }} tickFormatter={(v) => formatNumber(v)} />
                                    <YAxis type="category" dataKey="name" tick={{ fontSize: 12 }} width={180} />
                                    <Tooltip
                                        formatter={(v) => formatNumber(v)}
                                        contentStyle={{ borderRadius: 8, fontSize: 13 }}
                                    />
                                    <Bar dataKey="value" name="Số lượng" fill="#c79a4d" radius={[0, 4, 4, 0]} />
                                </BarChart>
                            </ResponsiveContainer>
                        )}
                    </div>
                </div>

                {/* ── Environment (Indoor / Outdoor) Pie Chart ── */}
                <div className="dashboard__chart-card dashboard__chart-card--wide">
                    <header className="dashboard__chart-head">
                        <h2>Nội thất trong nhà vs ngoài trời</h2>
                        <span className="dashboard__chart-sub">Tỷ trọng doanh số</span>
                    </header>
                    <div className="dashboard__chart-body">
                        {loading ? (
                            <ChartSkeleton />
                        ) : environmentRevenue.length === 0 ? (
                            <ChartEmpty text="Chưa có dữ liệu sản phẩm" />
                        ) : (
                            <ResponsiveContainer width="100%" height={CHART_HEIGHT}>
                                <PieChart>
                                    <Pie
                                        data={environmentRevenue.map((r) => ({
                                            name: r.label,
                                            value: Number(r.revenue) || 0,
                                        }))}
                                        cx="50%" cy="50%"
                                        outerRadius={115}
                                        innerRadius={62}
                                        paddingAngle={2}
                                        dataKey="value"
                                        nameKey="name"
                                        label={({ name, percent }) =>
                                            `${name}\n${(percent * 100).toFixed(1)}%`
                                        }
                                        labelLine={false}
                                    >
                                        {environmentRevenue.map((_, i) => (
                                            <Cell
                                                key={i}
                                                fill={ENV_CHART_COLORS[i % ENV_CHART_COLORS.length]}
                                            />
                                        ))}
                                    </Pie>
                                    <Tooltip
                                        formatter={(v) => formatCurrency(v)}
                                        contentStyle={{ borderRadius: 8, fontSize: 13 }}
                                    />
                                    <Legend
                                        formatter={(value) => value}
                                        iconSize={10}
                                        wrapperStyle={{ fontSize: 12 }}
                                    />
                                </PieChart>
                            </ResponsiveContainer>
                        )}
                    </div>
                </div>
            </section>
        </div>
    );
}

// =============================================================
// Sub-components
// =============================================================

function StatCard({ icon, label, value, tone, loading, onClick, title }) {
    const interactive = typeof onClick === 'function';
    const className = [
        'stat-card',
        `stat-card--${tone}`,
        interactive ? 'stat-card--clickable' : '',
    ].filter(Boolean).join(' ');

    const handleKeyDown = (e) => {
        if (!interactive) return;
        if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            onClick(e);
        }
    };

    return (
        <div
            className={className}
            onClick={onClick}
            onKeyDown={handleKeyDown}
            role={interactive ? 'button' : undefined}
            tabIndex={interactive ? 0 : undefined}
            title={title}
            aria-label={interactive ? title || label : undefined}
            style={interactive ? { cursor: 'pointer' } : undefined}
        >
            <div className="stat-card__icon">{icon}</div>
            <div className="stat-card__body">
                <p className="stat-card__label">{label}</p>
                <p className={`stat-card__value ${loading ? 'is-loading' : ''}`}>{value}</p>
                {interactive && (
                    <span className="stat-card__cta" aria-hidden="true">Xem chi tiết →</span>
                )}
            </div>
        </div>
    );
}

function ChartSkeleton() {
    return <div className="dashboard__chart-skeleton" />;
}

function ChartEmpty({ text }) {
    return <div className="dashboard__chart-empty">{text}</div>;
}

function truncate(s, n) {
    if (!s) return '';
    return s.length > n ? `${s.slice(0, n - 1)}…` : s;
}

/**
 * Last-resort fallback when the backend sends a row with no resolvable name
 * (orphaned productId, etc). We render the last 6 chars of the id so the
 * admin can still tell rows apart on the chart.
 */
function formatProductIdFallback(productId) {
    if (!productId) return 'Sản phẩm';
    const tail = productId.slice(-6);
    return `SP #${tail}`;
}

const STATUS_COLORS = {
    PENDING:    '#f59e0b',
    CONFIRMED:  '#2563eb',
    PROCESSING: '#6366f1',
    SHIPPING:   '#0891b2',
    DELIVERED:  '#16a34a',
    CANCELLED:  '#dc2626',
    RETURNED:   '#6b7280',
};
const PIE_FALLBACK = ['#6b4f2a', '#c79a4d', '#2563eb', '#16a34a', '#dc2626', '#6366f1', '#0891b2'];

/**
 * Two-color palette for the "Indoor vs Outdoor" pie chart.
 * Order matches the backend response: INDOOR first, OUTDOOR second.
 *   - Indoor  → warm wood-brown (matches the brand primary)
 *   - Outdoor → fresh teal (a complementary cool tone for outdoor furniture)
 */
const ENV_CHART_COLORS = ['#6b4f2a', '#0d9488'];