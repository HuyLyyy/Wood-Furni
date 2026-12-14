package com.woodfurni.delivery.dto;

import com.woodfurni.delivery.enums.DeliveryTripStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Response chi tiết chuyến xe + danh sách đơn gán vào.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTripResponse {
    private String id;
    private String tripNumber;
    private DeliveryTripStatus status;
    private VehicleTypeResponse vehicle;
    private String driverId;
    private String driverName;
    private String driverPhone;
    private List<String> assemblerIds;
    private List<String> assemblerNames;
    private int totalOrders;
    private double totalWeightKg;
    private double totalVolumeM3;
    private double maxLengthCm;
    private double maxWidthCm;
    private double maxHeightCm;
    private String note;
    private String createdBy;
    private Instant createdAt;
    private Instant shippedAt;
    private Instant completedAt;
    private Instant cancelledAt;
    private String cancelledBy;
    private String cancelReason;

    // ─── Reschedule fields (luồng hoãn giao) ────────────────────────
    private Instant arrivedAt;
    private int rescheduleCount;
    private String lastRescheduleReason;
    private Instant nextDeliveryDate;
    private Instant lastRescheduleAt;

    /** Per-trip counters cho UI (tính nhanh, không cần join). */
    private int deliveredCount;
    private int rescheduledCount;
    private int failedCount;
    private int pendingCount;
    private int unreachableCount;

    /** Danh sách đơn thuộc chuyến (rỗng trong list ngắn, đầy đủ trong detail). */
    @Builder.Default
    private List<TripOrderResponse> orders = new ArrayList<>();
}
