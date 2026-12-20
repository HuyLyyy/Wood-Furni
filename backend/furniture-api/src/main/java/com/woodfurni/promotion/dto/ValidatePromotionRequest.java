package com.woodfurni.promotion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for customer-facing promotion validation.
 * Called by: POST /api/v1/promotions/validate
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidatePromotionRequest {

    @NotBlank(message = "Mã là bắt buộc")
    private String code;

    @NotNull(message = "Tổng giá trị giỏ hàng là bắt buộc")
    @PositiveOrZero(message = "Tổng giá trị giỏ hàng không được âm")
    private BigDecimal cartTotal;
}
