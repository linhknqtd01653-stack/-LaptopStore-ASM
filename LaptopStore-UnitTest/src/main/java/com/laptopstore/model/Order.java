package com.laptopstore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thực thể đơn hàng độc lập với giỏ hàng (hỗ trợ THANH TOÁN DEMO tự động).
 */
public class Order {
    private final String id;
    private final String idempotencyKey;
    private final String userId;
    private final String customerName;
    private final String customerPhone;
    private final String shippingAddress;
    private final List<OrderItem> items;
    private final double totalAmount;
    private final PaymentMethod paymentMethod;
    private final LocalDateTime createdAt;

    private String demoQrToken;
    private String demoTransactionId;
    private LocalDateTime paidAt;
    private PaymentStatus paymentStatus;
    private OrderStatus orderStatus;
    private String paymentVerificationNote;
    private boolean stockDeducted;
    private boolean stockRestored;
    private boolean cartCleared;

    public Order(String id, String idempotencyKey, String userId, String customerName,
                 String customerPhone, String shippingAddress, List<OrderItem> items,
                 double totalAmount, PaymentMethod paymentMethod, LocalDateTime createdAt,
                 String demoQrToken) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.userId = userId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.shippingAddress = shippingAddress;
        this.items = new ArrayList<>(items);
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.createdAt = createdAt;
        this.demoQrToken = demoQrToken;
        this.paymentStatus = PaymentStatus.PENDING;
        this.orderStatus = OrderStatus.PENDING_CONFIRMATION;
    }

    public String getId() {
        return id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getUserId() {
        return userId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getDemoQrToken() {
        return demoQrToken;
    }

    public void setDemoQrToken(String demoQrToken) {
        this.demoQrToken = demoQrToken;
    }

    public String getDemoTransactionId() {
        return demoTransactionId;
    }

    public void setDemoTransactionId(String demoTransactionId) {
        this.demoTransactionId = demoTransactionId;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentVerificationNote() {
        return paymentVerificationNote;
    }

    public void setPaymentVerificationNote(String paymentVerificationNote) {
        this.paymentVerificationNote = paymentVerificationNote;
    }

    public boolean isStockDeducted() {
        return stockDeducted;
    }

    public void setStockDeducted(boolean stockDeducted) {
        this.stockDeducted = stockDeducted;
    }

    public boolean isStockRestored() {
        return stockRestored;
    }

    public void setStockRestored(boolean stockRestored) {
        this.stockRestored = stockRestored;
    }

    public boolean isCartCleared() {
        return cartCleared;
    }

    public void setCartCleared(boolean cartCleared) {
        this.cartCleared = cartCleared;
    }
}
