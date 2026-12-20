package com.woodfurni.promotion.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.woodfurni.common.FlexibleInstantDeserializer;
import com.woodfurni.common.VietnamInstantSerializer;
import com.woodfurni.promotion.enums.PromotionType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionRequest {

    @NotBlank(message = "Mã là bắt buộc")
    @Size(min = 3, max = 50, message = "Mã phải từ 3 đến 50 ký tự")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "Mã chỉ được chứa chữ in hoa, số, gạch dưới và gạch ngang")
    private String code;

    @NotNull(message = "Loại là bắt buộc")
    private PromotionType type;

    @NotNull(message = "Giá trị là bắt buộc")
    @Positive(message = "Giá trị phải lớn hơn 0")
    private BigDecimal value;

    @PositiveOrZero(message = "Giá trị đơn tối thiểu không được âm")
    private BigDecimal minOrderAmount;

    @Positive(message = "Mức giảm tối đa phải lớn hơn 0")
    private BigDecimal maxDiscountAmount;

    /**
     * Parsed from multiple input formats:
     * <ul>
     *   <li>"2026-10-01T08:49:00.000Z" — browser JSON (ISO UTC)</li>
     *   <li>"2026-10-01T08:49:00Z" — ISO without millis</li>
     *   <li>"2026-10-01T08:49:00+07:00" — ISO with VN offset</li>
     *   <li>"2026-10-01T08:49" — HTML datetime-local (VN wall-clock)</li>
     * </ul>
     * Stored in DB as {@code Instant} (UTC).
     */
    @NotNull(message = "Ngày bắt đầu là bắt buộc")
    @JsonDeserialize(using = FlexibleInstantDeserializer.class)
    @JsonSerialize(using = VietnamInstantSerializer.class)
    private Instant startDate;

    /**
     * Same flexible parsing as {@link #startDate}.
     * Stored in DB as {@code Instant} (UTC).
     */
    @NotNull(message = "Ngày kết thúc là bắt buộc")
    @JsonDeserialize(using = FlexibleInstantDeserializer.class)
    @JsonSerialize(using = VietnamInstantSerializer.class)
    private Instant endDate;

    @PositiveOrZero(message = "Giới hạn lượt dùng không được âm")
    private Integer usageLimit;

    private String status;
}
