package com.woodfurni.delivery.enums;

/**
 * Trạng thái chuyến xe.
 *
 * PLANNING   → vừa tạo, đơn hàng đã gán nhưng tài xế chưa bắt đầu
 * SHIPPING   → tài xế đã xuất phát, đang trên đường giao
 * ARRIVED    → tài xế đã đến địa điểm giao hàng (chờ gọi khách)
 * RESCHEDULED→ còn đơn chờ giao lại (chuyến vẫn có thể tiếp tục giao các đơn khác)
 * FAILED     → có đơn giao thất bại; không được gắn "Hoàn thành" để admin
 *              còn nhìn thấy và xử lý tiếp (CSKH liên hệ khách)
 * COMPLETED  → tất cả đơn giao thành công, không có đơn thất bại/hoãn
 * CANCELLED  → chuyến xe bị hủy trước khi giao
 */
public enum DeliveryTripStatus {
    PLANNING,
    SHIPPING,
    ARRIVED,
    RESCHEDULED,
    FAILED,
    COMPLETED,
    CANCELLED
}
