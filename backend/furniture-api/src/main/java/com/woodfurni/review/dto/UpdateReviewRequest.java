package com.woodfurni.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for updating an existing review.
 * Only the rating and comment can be edited — orderId / productId are
 * immutable once a review is created.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReviewRequest {

    @NotNull(message = "Điểm đánh giá là bắt buộc")
    @Min(value = 1, message = "Điểm đánh giá phải ít nhất là 1")
    @Max(value = 5, message = "Điểm đánh giá không được vượt quá 5")
    private Integer rating;

    @Size(max = 2000, message = "Nội dung bình luận không được vượt quá 2000 ký tự")
    private String comment;
}
