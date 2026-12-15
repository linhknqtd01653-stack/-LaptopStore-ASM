package com.laptopstore.service;

import com.laptopstore.model.CartItem;
import com.laptopstore.model.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Dịch vụ quản lý giỏ hàng và kiểm tra tồn kho (BR-12).
 */
public class CartService {

    private final ProductService productService;
    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    public void addToCart(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng thêm phải lớn hơn 0.");
        }
        Product product = productService.getByIdRequired(productId);
        if (product.getStock() <= 0) {
            throw new IllegalStateException("Sản phẩm đã hết hàng.");
        }

        CartItem existing = items.get(product.getId());
        int currentQty = existing != null ? existing.getQuantity() : 0;
        int requestedQty = currentQty + quantity;

        if (requestedQty > product.getStock()) {
            throw new IllegalStateException("Số lượng vượt quá tồn kho hiện có.");
        }

        if (existing != null) {
            existing.setQuantity(requestedQty);
        } else {
            items.put(product.getId(), new CartItem(product, quantity));
        }
    }

    public void increaseQuantity(String productId) {
        CartItem item = getCartItemRequired(productId);
        updateQuantity(productId, item.getQuantity() + 1);
    }

    public void decreaseQuantity(String productId) {
        CartItem item = getCartItemRequired(productId);
        updateQuantity(productId, item.getQuantity() - 1);
    }

    public void updateQuantity(String productId, int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Số lượng không được âm.");
        }
        CartItem item = getCartItemRequired(productId);
        if (newQuantity == 0) {
            items.remove(item.getProduct().getId());
            return;
        }
        Product freshProduct = productService.getByIdRequired(productId);
        if (newQuantity > freshProduct.getStock()) {
            throw new IllegalStateException("Số lượng vượt quá tồn kho hiện có.");
        }
        item.setQuantity(newQuantity);
    }

    public void removeFromCart(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống.");
        }
        String key = productId.trim().toUpperCase();
        if (items.remove(key) == null) {
            throw new NoSuchElementException("Sản phẩm không có trong giỏ hàng: " + key);
        }
    }

    public void clearCart() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getTotalQuantity() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public double calculateTotal() {
        return items.values().stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    private CartItem getCartItemRequired(String productId) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống.");
        }
        String key = productId.trim().toUpperCase();
        CartItem item = items.get(key);
        if (item == null) {
            throw new NoSuchElementException("Sản phẩm không có trong giỏ hàng: " + key);
        }
        return item;
    }
}
