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
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Thanh toán VietQR DEMO động, Tự động PAID_DEMO, Đơn hàng & Toast")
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
    @DisplayName("ORD-02: Validate Checkout, tạo mã QR DEMO riêng thay đổi theo đơn/phiên và hộp xác nhận trước khi PAID_DEMO")
    void checkoutValidationDynamicDemoQrAndConfirmationDialog() {
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");

        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP003");

        navigateTo("/cart.html");
        new CartPage(driver).proceedToCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        assertTrue(checkoutPage.isFormDisplayed());

        // Bỏ trống SĐT và địa chỉ -> báo lỗi và Toast
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "", "", "");
        checkoutPage.submitOrder();
        assertTrue(checkoutPage.getAlertMessage().contains("số điện thoại"));
        assertTrue(checkoutPage.hasToastContaining("số điện thoại"));

        // Đặt đơn qua VietQR DEMO -> hiển thị mã QR SVG động riêng cho đơn hàng
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "0912345678", "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội", "Giao giờ hành chính");
        checkoutPage.submitOrder();

        assertTrue(checkoutPage.isQrPanelDisplayed());
        assertTrue(checkoutPage.isDemoQrSvgDisplayed());
        String orderId = checkoutPage.getQrOrderId();
        assertTrue(orderId.matches("ORD-\\d{8}-001"));
        assertTrue(checkoutPage.getQrDemoBannerText().contains("THANH TOÁN DEMO"));
        assertTrue(checkoutPage.getQrItemsText().contains("HP Spectre x360 14"));

        // Tạo lại mã QR DEMO -> QR SVG & token phải thay đổi, không dùng 1 ảnh cố định
        String firstToken = checkoutPage.getQrTokenCode();
        String firstSvg = checkoutPage.getDemoQrSvgMarkup();
        checkoutPage.regenerateDemoQr();
        String secondToken = checkoutPage.getQrTokenCode();
        String secondSvg = checkoutPage.getDemoQrSvgMarkup();
        assertNotEquals(firstToken, secondToken);
        assertNotEquals(firstSvg, secondSvg);

        // Bấm "Đã thanh toán" -> mở hộp xác nhận; bấm "Xem lại" thì vẫn Chờ thanh toán & giữ nguyên giỏ
        checkoutPage.openConfirmPaidModal();
        checkoutPage.cancelConfirmPaidModal();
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
    @DisplayName("ORD-04: E2E Tự động PAID_DEMO & PROCESSING khi khách bấm Đã thanh toán, trừ kho, xóa giỏ và Admin thấy ngay")
    void fullBuyerSelfConfirmPaidDemoFlowUpdatesOrderStockCartAndAdmin() {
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

        // 2. Khách bấm "Đã thanh toán" + xác nhận trong modal -> chuyển thẳng sang order-success.html
        checkoutPage.confirmPaidDemoAndRedirect();

        OrderSuccessPage successPage = new OrderSuccessPage(driver);
        assertAll(
                () -> assertTrue(successPage.isSuccessCardDisplayed()),
                () -> assertTrue(successPage.hasToastContaining("Thanh toán DEMO thành công")),
                () -> assertEquals("Đặt hàng thành công!", successPage.getHeadingText()),
                () -> assertEquals(orderId, successPage.getOrderIdText()),
                () -> assertTrue(successPage.getBadgesText().contains("Đã thanh toán DEMO")),
                () -> assertTrue(successPage.getBadgesText().contains("Đang xử lý")),
                () -> assertEquals(0, successPage.getCartBadgeCount()),
                () -> assertTrue(driver.findElement(By.id("so-txn-info")).getText().contains("TXN-DEMO-"))
        );

        // 3. Trang "Đơn hàng của tôi" cập nhật ngay lập tức
        navigateTo("/orders.html");
        OrdersPage ordersPage = new OrdersPage(driver);
        assertTrue(ordersPage.hasOrder(orderId));
        assertTrue(ordersPage.getOrderRowText(orderId).contains("Đã thanh toán DEMO"));
        assertTrue(ordersPage.getOrderRowText(orderId).contains("Đang xử lý"));
        ordersPage.openOrderDetailModal(orderId);
        assertTrue(ordersPage.getDetailModalText().contains("TXN-DEMO-"));
        ordersPage.closeOrderDetailModal();

        // 4. Admin đăng nhập thấy đơn PAID_DEMO + PROCESSING ngay (không cần duyệt thủ công), kho LP003 3 -> 2
        ordersPage.logoutIfPresent();
        new LoginPage(driver).loginExpectingRedirect("admin", "Admin@123", "admin.html");

        AdminProductPage adminPage = new AdminProductPage(driver);
        assertTrue(adminPage.getRowText("LP003").contains("2"));

        adminPage.switchToOrdersTab();
        assertEquals("1", adminPage.getOrderPaidStatText());
        assertFalse(adminPage.getOrderRevenueStatText().equals("0 ₫"));
        assertTrue(adminPage.getOrderRowText(orderId).contains("Đã thanh toán DEMO"));
        assertTrue(adminPage.getOrderRowText(orderId).contains("Đang xử lý"));

        adminPage.openOrderDetail(orderId);
        assertFalse(adminPage.hasManualPaymentConfirmButtonInModal(), "Không còn nút duyệt thanh toán thủ công của Admin");
        adminPage.updateOrderStatus("SHIPPING", "Đã bàn giao đơn vị vận chuyển");
        adminPage.closeOrderModal();
        assertTrue(adminPage.getOrderRowText(orderId).contains("Đang giao hàng"));
    }

    @Test
    @DisplayName("ORD-05: Admin tự mua hàng được, cô lập đơn User khác & Hủy đơn hoàn tồn kho / trừ khỏi doanh thu")
    void adminSelfPurchaseOrderIsolationAndCancelRestoresStock() {
        // 1. User user01 đặt và thanh toán LP003 (3 -> 2)
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user01", "User@1234", "index.html");
        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP003");
        navigateTo("/cart.html");
        new CartPage(driver).proceedToCheckout();
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCustomerInfo("Nguyễn Văn An", "0912345678", "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội", "");
        checkoutPage.submitOrder();
        String userOrderId = checkoutPage.getQrOrderId();
        checkoutPage.confirmPaidDemoAndRedirect();
        new OrderSuccessPage(driver).logoutIfPresent();

        // 2. Đăng ký user02 -> bị chặn xem đơn của user01
        navigateTo("/register.html");
        RegisterPage regPage = new RegisterPage(driver);
        regPage.register("Trần Thị Bình", "user02@laptopstore.vn", "user02", "User@1234", "User@1234");
        assertTrue(regPage.isSuccessAlert());
        navigateTo("/login.html");
        new LoginPage(driver).loginExpectingRedirect("user02", "User@1234", "index.html");
        navigateTo("/orders.html");
        assertTrue(new OrdersPage(driver).isEmptyDisplayed());
        navigateTo("/order-success.html?id=" + userOrderId);
        OrderSuccessPage deniedPage = new OrderSuccessPage(driver);
        assertTrue(deniedPage.isDeniedDisplayed());
        deniedPage.logoutIfPresent();

        // 3. Admin tự mua LP001 (stock 5 -> 4), rồi hủy đơn của user01 để hoàn kho LP003 (2 -> 3)
        new LoginPage(driver).loginExpectingRedirect("admin", "Admin@123", "admin.html");
        navigateTo("/products.html");
        new ProductPage(driver).addToCart("LP001");
        navigateTo("/cart.html");
        new CartPage(driver).proceedToCheckout();
        CheckoutPage adminCheckout = new CheckoutPage(driver);
        adminCheckout.fillCustomerInfo("Quản trị viên Hệ thống", "0988888888", "FPT Polytechnic Hà Nội", "");
        adminCheckout.submitOrder();
        String adminOrderId = adminCheckout.getQrOrderId();
        adminCheckout.confirmPaidDemoAndRedirect();
        assertEquals(0, new OrderSuccessPage(driver).getCartBadgeCount());

        navigateTo("/admin.html?tab=orders");
        AdminProductPage adminPage = new AdminProductPage(driver);
        assertTrue(adminPage.getOrderRowText(adminOrderId).contains("Đã thanh toán DEMO"));
        assertEquals("2", adminPage.getOrderPaidStatText());

        adminPage.openOrderDetail(userOrderId);
        adminPage.cancelOrder("Khách đổi ý trước khi giao");
        adminPage.closeOrderModal();

        // Chỉ còn 1 đơn hợp lệ (adminOrderId) trong thống kê doanh thu; LP003 hoàn về 3, LP001 còn 4
        assertEquals("1", adminPage.getOrderPaidStatText());
        adminPage.switchToProductsTab();
        assertTrue(adminPage.getRowText("LP003").contains("3"));
        assertTrue(adminPage.getRowText("LP001").contains("4"));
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
