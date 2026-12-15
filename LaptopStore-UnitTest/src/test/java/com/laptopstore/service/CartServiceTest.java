package com.laptopstore.service;

import com.laptopstore.model.Product;
import com.laptopstore.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - CartService (EP, BVA & Stock Boundary)")
class CartServiceTest {

    private ProductService productService;
    private CartService cartService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        cartService = new CartService(productService);
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-CT-01: Thêm sản phẩm hợp lệ và cộng dồn số lượng")
    void addToCart_validProduct_shouldAddAndAccumulate() {
        cartService.addToCart("LP001", 2); // stock = 5, price = 32_990_000
        cartService.addToCart("LP001", 1);

        assertAll(
                () -> assertEquals(1, cartService.getItems().size()),
                () -> assertEquals(3, cartService.getTotalQuantity()),
                () -> assertEquals(3 * 32990000.0, cartService.calculateTotal())
        );
    }

    @Test
    @DisplayName("UTC-CT-02: Tăng và giảm số lượng trong giỏ hàng; giảm về 0 tự xóa")
    void increaseAndDecreaseQuantity_shouldUpdateAndRemoveAtZero() {
        cartService.addToCart("LP003", 1); // stock = 3
        cartService.increaseQuantity("LP003");
        assertEquals(2, cartService.getTotalQuantity());

        cartService.decreaseQuantity("LP003");
        assertEquals(1, cartService.getTotalQuantity());

        cartService.decreaseQuantity("LP003");
        assertTrue(cartService.getItems().isEmpty());
    }

    @Test
    @DisplayName("UTC-CT-03: Xóa sản phẩm khỏi giỏ và tính lại tổng tiền nhiều sản phẩm")
    void removeFromCart_andCalculateTotal_shouldBeAccurate() {
        cartService.addToCart("LP001", 1); // 32_990_000
        cartService.addToCart("LP005", 2); // 2 * 21_990_000 = 43_980_000
        assertEquals(76970000.0, cartService.calculateTotal());

        cartService.removeFromCart("LP001");
        assertAll(
                () -> assertEquals(1, cartService.getItems().size()),
                () -> assertEquals(43980000.0, cartService.calculateTotal())
        );
    }

    @Test
    @DisplayName("UTC-CT-04: Số lượng vượt quá tồn kho khi thêm hoặc tăng phải bị chặn")
    void addOrIncrease_exceedStock_shouldThrowIllegalState() {
        // LP003 có tồn kho = 3
        cartService.addToCart("LP003", 3);

        IllegalStateException exInc = assertThrows(IllegalStateException.class,
                () -> cartService.increaseQuantity("LP003"));
        assertEquals("Số lượng vượt quá tồn kho hiện có.", exInc.getMessage());

        IllegalStateException exAdd = assertThrows(IllegalStateException.class,
                () -> cartService.addToCart("LP003", 1));
        assertEquals("Số lượng vượt quá tồn kho hiện có.", exAdd.getMessage());
    }

    @Test
    @DisplayName("UTC-CT-05: Thêm sản phẩm hết hàng (stock = 0) hoặc số lượng âm phải báo lỗi")
    void addToCart_outOfStockOrInvalidQty_shouldThrow() {
        Product zeroStock = new Product("LP008", "Laptop Hết Hàng", "ASUS", 15000000, 0);
        productService.addProduct(zeroStock, Role.ADMIN);

        assertThrows(IllegalStateException.class, () -> cartService.addToCart("LP008", 1));
        assertThrows(IllegalArgumentException.class, () -> cartService.addToCart("LP001", 0));

        cartService.addToCart("LP001", 1);
        assertThrows(IllegalArgumentException.class, () -> cartService.updateQuantity("LP001", -1));
    }
}
