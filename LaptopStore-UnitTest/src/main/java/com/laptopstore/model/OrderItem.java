package com.laptopstore.model;

/**
 * Bản chụp thông tin sản phẩm tại thời điểm đặt hàng (không bị thay đổi nếu Admin sửa/xóa SP sau đó).
 */
public class OrderItem {
    private final String productId;
    private final String productName;
    private final String brand;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String productId, String productName, String brand, double unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.brand = brand;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getBrand() {
        return brand;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }
}
