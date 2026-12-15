package com.laptopstore.tests;

import com.laptopstore.base.BaseTest;
import com.laptopstore.pages.AdminProductPage;
import com.laptopstore.pages.CartPage;
import com.laptopstore.pages.CheckoutPage;
import com.laptopstore.pages.LoginPage;
import com.laptopstore.pages.OrderSuccessPage;
import com.laptopstore.pages.OrdersPage;
import com.laptopstore.pages.ProductPage;
import com.laptopstore.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Checkout VietQR DEMO, Quản lý Đơn hàng & Toast Notification")
class OrderCheckoutAndToastTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("ORD-01: Toast Notification hiển thị đồng bộ trên Đăng nhập, Giỏ hàng, Quá tồn kho và Đăng xuất")
    void toastNotificationsAppearAcrossKeyUserActions() {
        navigateTo("/login.html");
        LoginPage loginPage = new LoginPage(driver);

        // Đăng nhập sai -> Toast đỏ
        loginPage.login("user01", "Wrong@123");
        assertTrue(loginPage.hasToastContaining("Mật khẩu không chính xác"));
        assertTrue(loginPage.getLatestToastTypeClass().contains("toast-error"));

        // Đăng nhập đúng -> Toast xanh trên trang chuyển hướng
        loginPage.loginExpectingRedirect("user01", "User@1234", "index.html");
        assertTrue(loginPage.hasToastContaining("Đăng nhập thành công"));

        // Thêm sản phẩm vào giỏ -> Toast xanh
        navigateTo("/products.html");
        ProductPage productPage = new ProductPage(driver);
        productPage.addToCart("LP003");
        assertTrue(productPage.hasToastContaining("HP Spectre x360 14"));

        // Tăng vượt tồn kho (LP003 tồn = 3) -> Toast đỏ
        navigateTo("/cart.html");
        CartPage cartPage = new CartPage(driver);
        cartPage.increaseQuantity("LP003");
        cartPage.increaseQuantity("LP003");
        cartPage.increaseQuantity("LP003");
        assertTrue(cartPage.hasToastContaining("Số lượng vượt quá tồn kho"));

        // Đăng xuất -> Toast thông tin ở trang Login
        cartPage.logoutIfPresent();
        assertTrue(new LoginPage(driver).hasToastContaining("Đăng xuất thành công"));
    }

    @Test
    @DisplayName("ORD-02: Thanh toán thiếu thông tin bị chặn và VietQR DEMO không tự đánh dấu Đã thanh toán")
    void checkoutValidationAndHonestVietQrDemoBehavior() {
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");

        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP003");

        navigateTo("/cart.html");
        CartPage cartPage = new CartPage(driver);
        cartPage.proceedToCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        assertTrue(checkoutPage.isFormDisplayed());

        // Bỏ trống SĐT và địa chỉ -> báo lỗi và Toast
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "", "", "");
        checkoutPage.submitOrder();
        assertTrue(checkoutPage.getAlertMessage().contains("số điện thoại"));
        assertTrue(checkoutPage.hasToastContaining("số điện thoại"));

        // Nhập đủ thông tin và đặt đơn qua VietQR DEMO
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "0912345678", "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội", "Giao giờ hành chính");
        checkoutPage.submitOrder();

        assertTrue(checkoutPage.isQrPanelDisplayed());
        String orderId = checkoutPage.getQrOrderId();
        assertTrue(orderId.matches("ORD-\\d{8}-001"), "Mã đơn phải đúng định dạng ORD-YYYYMMDD-001");
        assertEquals("LAPTOPSTORE " + orderId, checkoutPage.getQrTransferContent());
        assertTrue(checkoutPage.getQrBankName().contains("Chưa cấu hình"));
        assertTrue(checkoutPage.isQrUnconfiguredPlaceholderDisplayed());

        // Bấm "Tôi đã chuyển khoản" -> vẫn Chờ thanh toán, chưa xóa giỏ hàng
        checkoutPage.clickReportTransfer();
        assertTrue(checkoutPage.getQrBadgesText().contains("Chờ thanh toán"));
        assertEquals(1, checkoutPage.getCartBadgeCount());
    }

    @Test
    @DisplayName("ORD-03: Khách hủy thanh toán trên giao diện QR giữ nguyên giỏ hàng")
    void customerCancelQrPaymentPreservesCart() {
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");

        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP003");

        navigateTo("/cart.html");
        new CartPage(driver).proceedToCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "0912345678", "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội", "");
        checkoutPage.submitOrder();
        assertTrue(checkoutPage.isQrPanelDisplayed());

        checkoutPage.clickCancelPayment();
        assertAll(
                () -> assertTrue(checkoutPage.getQrBadgesText().contains("Thanh toán thất bại")),
                () -> assertTrue(checkoutPage.getQrBadgesText().contains("Đã hủy")),
                () -> assertEquals(1, checkoutPage.getCartBadgeCount())
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("ORD-04: Luồng E2E hoàn chỉnh - Đặt đơn, Admin xác nhận thanh toán DEMO, trừ kho, xóa giỏ và xem Order Success")
    void fullCheckoutAdminConfirmPaymentDeductsStockAndClearsCart() {
        // 1. User đặt đơn LP003 (stock ban đầu = 3)
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");

        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP003");

        navigateTo("/cart.html");
        new CartPage(driver).proceedToCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "0912345678", "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội", "");
        checkoutPage.submitOrder();
        assertTrue(checkoutPage.isQrPanelDisplayed());
        String orderId = checkoutPage.getQrOrderId();

        // Chưa xác nhận thanh toán -> giỏ hàng vẫn còn 1
        assertEquals(1, checkoutPage.getCartBadgeCount());

        // 2. Đăng xuất -> Admin đăng nhập xác nhận thanh toán DEMO
        checkoutPage.logoutIfPresent();
        new LoginPage(driver).loginExpectingRedirect("admin", "Admin@123", "admin.html");

        AdminProductPage adminPage = new AdminProductPage(driver);
        adminPage.switchToOrdersTab();
        assertTrue(adminPage.getOrderRowText(orderId).contains("Chờ thanh toán"));

        adminPage.openOrderDetail(orderId);
        adminPage.confirmPaymentDemo("VCB FT261215001");
        assertTrue(adminPage.hasToastContaining("Đã xác nhận thanh toán"));

        adminPage.updateOrderStatus("PROCESSING", "Đang đóng gói sản phẩm");
        adminPage.closeOrderModal();
        assertTrue(adminPage.getOrderRowText(orderId).contains("Đã thanh toán"));
        assertTrue(adminPage.getOrderRowText(orderId).contains("Đang xử lý"));

        // Kiểm tra tồn kho LP003 đã giảm từ 3 -> 2 và giỏ hàng về 0
        adminPage.switchToProductsTab();
        assertTrue(adminPage.getRowText("LP003").contains("2"));
        assertEquals(0, adminPage.getCartBadgeCount());

        // 3. Khách đăng nhập lại xem "Đơn hàng của tôi" và trang Xác nhận thành công
        adminPage.logoutIfPresent();
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");

        navigateTo("/orders.html");
        OrdersPage ordersPage = new OrdersPage(driver);
        assertTrue(ordersPage.hasOrder(orderId));
        assertTrue(ordersPage.getOrderRowText(orderId).contains("Đã thanh toán"));

        navigateTo("/order-success.html?id=" + orderId);
        OrderSuccessPage successPage = new OrderSuccessPage(driver);
        assertAll(
                () -> assertTrue(successPage.isSuccessCardDisplayed()),
                () -> assertEquals("Đặt hàng thành công!", successPage.getHeadingText()),
                () -> assertEquals(orderId, successPage.getOrderIdText()),
                () -> assertTrue(successPage.getCustomerText().contains("Nguyễn Văn An")),
                () -> assertTrue(successPage.getBadgesText().contains("Đã thanh toán"))
        );
    }

    @Test
    @DisplayName("ORD-05: Phân quyền cô lập đơn hàng giữa khách hàng khác nhau & Hoàn tồn kho khi Admin hủy đơn đã thanh toán")
    void orderIsolationAndStockRestoreOnAdminCancel() {
        // user01 tạo đơn LP003
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");
        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP003");
        navigateTo("/cart.html");
        new CartPage(driver).proceedToCheckout();
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "0912345678", "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội", "");
        checkoutPage.submitOrder();
        String orderId = checkoutPage.getQrOrderId();
        checkoutPage.logoutIfPresent();

        // Đăng ký tài khoản thứ 2 (user02) -> không được xem đơn của user01
        navigateTo("/register.html");
        RegisterPage regPage = new RegisterPage(driver);
        regPage.register("Trần Thị Bình", "user02@laptopstore.vn", "user02", "User@1234", "User@1234");
        assertTrue(regPage.isSuccessAlert());

        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user02", "User@1234", "index.html");

        navigateTo("/orders.html");
        assertTrue(new OrdersPage(driver).isEmptyDisplayed());

        navigateTo("/order-success.html?id=" + orderId);
        OrderSuccessPage deniedPage = new OrderSuccessPage(driver);
        assertTrue(deniedPage.isDeniedDisplayed());
        assertTrue(deniedPage.getDeniedMessage().contains("không có quyền"));

        // Admin xác nhận thanh toán (3 -> 2) rồi hủy đơn -> hoàn tồn kho (2 -> 3)
        deniedPage.logoutIfPresent();
        new LoginPage(driver).loginExpectingRedirect("admin", "Admin@123", "admin.html");
        AdminProductPage adminPage = new AdminProductPage(driver);
        adminPage.switchToOrdersTab();
        adminPage.openOrderDetail(orderId);
        adminPage.confirmPaymentDemo("VCB FT261215888");
        adminPage.cancelOrder("Khách đổi ý trước khi giao");
        adminPage.closeOrderModal();

        adminPage.switchToProductsTab();
        assertTrue(adminPage.getRowText("LP003").contains("3"));
    }

    @Test
    @DisplayName("ORD-06: Kiểm tra Toast Dark Mode và Responsive trên Checkout / Orders")
    void toastDarkModeAndResponsiveCheckoutOrders() {
        navigateTo("/login.html");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.toggleTheme();
        assertEquals("dark", loginPage.getCurrentTheme());

        loginPage.login("user01", "Wrong@999");
        assertTrue(loginPage.hasToastContaining("Mật khẩu không chính xác"));

        for (Dimension size : List.of(new Dimension(1440, 900), new Dimension(375, 812))) {
            driver.manage().window().setSize(size);
            for (String path : List.of("/checkout.html", "/orders.html", "/cart.html")) {
                navigateTo(path);
                assertEquals("dark", new OrdersPage(driver).getCurrentTheme());
                Boolean fits = (Boolean) ((JavascriptExecutor) driver).executeScript(
                        "return document.documentElement.scrollWidth <= document.documentElement.clientWidth;"
                );
                assertTrue(fits, "Trang " + path + " bị tràn ngang ở " + size);
            }
        }
    }
}
