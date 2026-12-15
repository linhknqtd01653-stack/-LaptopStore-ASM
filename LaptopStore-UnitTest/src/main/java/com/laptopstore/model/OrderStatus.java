package com.laptopstore.model;

/**
 * Trạng thái xử lý và giao hàng của đơn hàng.
 */
public enum OrderStatus {
    PENDING_CONFIRMATION,
    PROCESSING,
    SHIPPING,
    COMPLETED,
    CANCELLED
}
