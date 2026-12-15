package com.laptopstore.tests;

import com.laptopstore.base.BaseTest;
import com.laptopstore.pages.CartPage;
import com.laptopstore.pages.ProductPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Danh sách sản phẩm & Giỏ hàng (Cart Flow)")
class CartFlowTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("CART-01: Lọc thương hiệu, thêm vào giỏ, tăng/giảm và chặn vượt tồn kho")
    void catalogFilterAndCartStockBoundaryFlow() {
        navigateTo("/products.html");
        ProductPage productPage = new ProductPage(driver);

        productPage.filterByBrand("HP");
        assertEquals(1, productPage.getDisplayedProductCount());

        // LP003 (HP Spectre x360 14) có tồn kho = 3
        productPage.addToCart("LP003");
        assertEquals(1, productPage.getCartBadgeCount());

        navigateTo("/cart.html");
        CartPage cartPage = new CartPage(driver);
        assertEquals("1", cartPage.getItemQuantity("LP003"));

        cartPage.increaseQuantity("LP003"); // -> 2
        cartPage.increaseQuantity("LP003"); // -> 3 (chạm trần tồn kho)
        assertEquals("3", cartPage.getItemQuantity("LP003"));

        // Tăng lên 4 vượt tồn kho = 3 -> phải báo lỗi và giữ nguyên 3
        cartPage.increaseQuantity("LP003");
        assertEquals("Số lượng vượt quá tồn kho hiện có.", cartPage.getAlertMessage());
        assertEquals("3", cartPage.getItemQuantity("LP003"));

        cartPage.removeItem("LP003");
        assertTrue(cartPage.isEmptyDisplayed());
    }
}
