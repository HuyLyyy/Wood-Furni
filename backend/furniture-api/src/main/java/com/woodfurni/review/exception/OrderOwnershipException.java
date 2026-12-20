package com.woodfurni.review.exception;

/**
 * Thrown when the authenticated user attempts to access
 * an order that does not belong to them.
 * → HTTP 403 Forbidden
 */
public class OrderOwnershipException extends RuntimeException {

    public OrderOwnershipException() {
        super("Đơn hàng không thuộc về người dùng này");
    }

    public OrderOwnershipException(String message) {
        super(message);
    }
}
