package com.woodfurni.review.exception;

/**
 * Thrown when a customer attempts to submit a duplicate review
 * for the same product and the same order.
 * → HTTP 409 Conflict
 */
public class DuplicateReviewException extends RuntimeException {

    public DuplicateReviewException() {
        super("Bạn đã đánh giá sản phẩm này cho đơn hàng này rồi");
    }
}
