package com.woodfurni.review.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for creating a review.
 * Customer must have a delivered order containing the product.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReviewRequest {

    @NotBlank(message = "Mã đơn hàng là bắt buộc")
    private String orderId;

    @NotNull(message = "Điểm đánh giá là bắt buộc")
    @Min(value = 1, message = "Điểm đánh giá phải ít nhất là 1")
    @Max(value = 5, message = "Điểm đánh giá không được vượt quá 5")
    private Integer rating;

    @Size(max = 2000, message = "Nội dung bình luận không được vượt quá 2000 ký tự")
    private String comment;
}
