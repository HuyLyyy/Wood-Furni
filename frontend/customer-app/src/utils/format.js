/**
 * BUSINESS_TIMEZONE — Vietnam (UTC+7).
 *
 * Mọi ngày/giờ trong hệ thống được hiểu theo giờ Việt Nam, KHÔNG phụ thuộc
 * timezone của máy khách hàng. Nếu không ghim timezone, khách ở nước khác sẽ
 * thấy ngày lệch ±1 ngày so với thực tế.
 */
export const BUSINESS_TIMEZONE = 'Asia/Ho_Chi_Minh';

export const formatCurrency = (amount, currency = 'VND') => {
    if (amount == null) return '—';
    const number = Number(amount);
    if (Number.isNaN(number)) return '—';
    return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency,
        maximumFractionDigits: 0,
    }).format(number);
};

/**
 * Parse a datetime value that may come in any of these forms:
 *   1. ISO 8601 string with offset: "2026-10-16T11:00:00+07:00"
 *   2. ISO 8601 string UTC:       "2026-10-16T04:00:00.000Z"
 *   3. Plain ISO:                 "2026-10-16T04:00:00"
 *   4. Unix seconds (number):     1792094400          ← backend Spring serialize Instant thành float seconds
 *   5. Unix milliseconds (number):1792094400000
 *   6. Unix seconds as string:    "1792094400"
 *   7. Unix ms as string:         "1792094400000"
 *
 * ROOT CAUSE của lỗi "ngày hiển thị sai trong đơn hàng":
 * Backend (Spring Boot) serialize `Instant` thành Unix SECONDS dạng số
 * (ví dụ 1785481710.023). `new Date(1785481710.023)` trong JavaScript hiểu
 * số là MILLISECONDS → ra "01/01/1970". Đây chính là lý do đơn hàng hiện
 * ngày sai so với thời gian thực tế đã đặt.
 *
 * Heuristic phân biệt seconds vs milliseconds:
 *   - Nếu number < 1e12 (~ 33658-09-27) → coi là SECONDS, *1000
 *   - Nếu number >= 1e12 → coi là MILLISECONDS, giữ nguyên
 */
function parseInstant(value) {
    if (value == null) return null;
    if (value instanceof Date) return Number.isNaN(value.getTime()) ? null : value;

    // Nếu là chuỗi số (backend đôi khi trả về number dưới dạng string)
    if (typeof value === 'string' && /^\d+(\.\d+)?$/.test(value.trim())) {
        value = Number(value.trim());
    }

    if (typeof value === 'number') {
        // Phân biệt seconds vs milliseconds
        const ms = value < 1e12 ? value * 1000 : value;
        const d = new Date(ms);
        return Number.isNaN(d.getTime()) ? null : d;
    }

    // String ISO bình thường — new Date() xử lý đúng
    const d = new Date(value);
    return Number.isNaN(d.getTime()) ? null : d;
}

/**
 * Convert any backend datetime value to a Unix timestamp (ms).
 * Dùng khi cần SO SÁNH thời gian (sort, filter) thay vì hiển thị.
 *
 * Quan trọng: `new Date(value)` không dùng được cho giá trị Unix seconds của
 * backend — phải qua parseInstant để nhân 1000 khi cần.
 */
export const toTimestamp = (value) => {
    const d = parseInstant(value);
    return d ? d.getTime() : 0;
};

/**
 * Format an instant as a calendar day in {@link BUSINESS_TIMEZONE}.
 * "2026-12-01T02:48:25Z" (UTC) → "01/12/2026" (giờ VN).
 */
export const formatDate = (iso) => {
    if (!iso) return '—';
    try {
        const d = parseInstant(iso);
        if (!d) return '—';
        return d.toLocaleDateString('vi-VN', {
            day: '2-digit', month: '2-digit', year: 'numeric',
            timeZone: BUSINESS_TIMEZONE,
        });
    } catch {
        return '—';
    }
};

/**
 * Format an instant as a date-time in {@link BUSINESS_TIMEZONE}.
 * "2026-12-01T02:48:25Z" (UTC) → "01/12/2026, 09:48" (giờ VN).
 */
export const formatDateTime = (iso) => {
    if (!iso) return '—';
    try {
        const d = parseInstant(iso);
        if (!d) return '—';
        return d.toLocaleString('vi-VN', {
            day: '2-digit', month: '2-digit', year: 'numeric',
            hour: '2-digit', minute: '2-digit',
            timeZone: BUSINESS_TIMEZONE,
        });
    } catch {
        return '—';
    }
};

/**
 * Relative time from now, e.g. "2 giờ trước" / "3 ngày trước".
 * Dùng cho các mục "đặt lúc ..." để người dùng dễ đối chiếu với thực tế.
 */
export const formatRelativeTime = (iso) => {
    if (!iso) return '—';
    try {
        const d = parseInstant(iso);
        if (!d) return '—';
        const diffMs = Date.now() - d.getTime();
        if (diffMs < 0) return formatDateTime(iso);
        const minutes = Math.floor(diffMs / 60000);
        if (minutes < 1) return 'vừa xong';
        if (minutes < 60) return `${minutes} phút trước`;
        const hours = Math.floor(minutes / 60);
        if (hours < 24) return `${hours} giờ trước`;
        const days = Math.floor(hours / 24);
        if (days < 30) return `${days} ngày trước`;
        return formatDate(iso);
    } catch {
        return '—';
    }
};

/**
 * Convert a `<input type="datetime-local">` value (yyyy-MM-ddTHH:mm, treated as
 * a VN wall-clock value) to an ISO-8601 instant with an explicit +07:00 offset
 * so the backend deserialises it correctly regardless of the server's JVM TZ.
 *
 * Vietnam has no daylight savings → offset cố định -7h.
 */
export function toIsoVnDateTimeLocal(dtLocal) {
    if (!dtLocal) return null;
    const [datePart, timePart] = dtLocal.split('T');
    const [y, mo, d] = datePart.split('-').map(Number);
    const [h, mi] = (timePart || '00:00').split(':').map(Number);
    const VN_OFFSET_MS = 7 * 60 * 60 * 1000;
    const localAsUtcMs = Date.UTC(y, mo - 1, d, h, mi, 0, 0) - VN_OFFSET_MS;
    return new Date(localAsUtcMs).toISOString();
}

/**
 * Convert an ISO-8601 datetime string (with explicit offset, e.g.
 * "2026-10-10T17:00:00+07:00") to a datetime-local "yyyy-MM-ddTHH:mm" value
 * in {@link BUSINESS_TIMEZONE}.
 */
export function toDateTimeLocalValue(iso) {
    if (!iso) return '';
    try {
        const d = parseInstant(iso);
        if (!d) return '';
        const pad = (n) => String(n).padStart(2, '0');
        const parts = new Intl.DateTimeFormat('en-CA', {
            timeZone: BUSINESS_TIMEZONE,
            year: 'numeric', month: '2-digit', day: '2-digit',
            hour: '2-digit', minute: '2-digit', hour12: false,
        }).formatToParts(d);
        const get = (type) => parts.find((p) => p.type === type)?.value || '00';
        // en-CA đôi khi trả hour = 24 thay vì 00 cho 00:00.
        let hour = get('hour');
        if (hour === '24') hour = '00';
        return `${get('year')}-${get('month')}-${get('day')}T${hour}:${get('minute')}`;
    } catch {
        return '';
    }
}
