package com.laptopstore.service;

import com.laptopstore.model.Order;
import com.laptopstore.model.OrderStatus;
import com.laptopstore.model.PaymentMethod;
import com.laptopstore.model.PaymentStatus;
import com.laptopstore.model.Product;
import com.laptopstore.model.Role;
import com.laptopstore.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - OrderService (Thanh toán DEMO tự động, QR động & Doanh thu)")
class OrderServiceTest {

    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;
    private User customer;
    private User otherCustomer;
    private User adminUser;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        cartService = new CartService(productService);
        orderService = new OrderService(productService, cartService);
        adminUser = new User("USR001", "Quản trị viên", "admin@laptopstore.vn", "admin", "Admin@123", Role.ADMIN);
        customer = new User("USR002", "Nguyễn Văn An", "user01@laptopstore.vn", "user01", "User@1234", Role.USER);
        otherCustomer = new User("USR003", "Trần Thị Bình", "user02@laptopstore.vn", "user02", "User@1234", Role.USER);
    }

    @Test
    @Tag("smoke")
    @DisplayName("Tạo đơn hàng sinh mã QR DEMO riêng, giữ nguyên giỏ và chưa trừ kho khi chưa xác nhận")
    void createOrderShouldGenerateUniqueQrTokenAndPreserveCartBeforePaid() {
        cartService.addToCart("LP003", 2); // LP003 stock = 3

        Order first = orderService.createOrder(
                customer,
                "Nguyễn Văn An",
                "0912345678",
                "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội",
                PaymentMethod.VIETQR,
                "IDEMP-001"
        );
        Order second = orderService.createOrder(
                customer,
                "Nguyễn Văn An",
                "0912345678",
                "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội",
                PaymentMethod.VIETQR,
                "IDEMP-002"
        );

        assertAll(
                () -> assertTrue(first.getId().matches("ORD-\\d{8}-001")),
                () -> assertTrue(second.getId().matches("ORD-\\d{8}-002")),
                () -> assertNotEquals(first.getDemoQrToken(), second.getDemoQrToken()),
                () -> assertEquals(PaymentStatus.PENDING, first.getPaymentStatus()),
                () -> assertEquals(OrderStatus.PENDING_CONFIRMATION, first.getOrderStatus()),
                () -> assertFalse(first.isStockDeducted()),
                () -> assertEquals(2, cartService.getTotalQuantity()),
                () -> assertEquals(3, productService.getByIdRequired("LP003").getStock())
        );
    }

    @Test
    @DisplayName("Tránh tạo trùng đơn hàng khi cùng idempotencyKey được gửi nhiều lần")
    void createOrderWithSameIdempotencyKeyShouldReturnExistingOrder() {
        cartService.addToCart("LP001", 1);

        Order first = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "KEY-REPEAT");
        Order second = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "KEY-REPEAT");

        assertEquals(first.getId(), second.getId());
        assertEquals(1, orderService.getAllOrders(Role.ADMIN).size());
    }

    @Test
    @DisplayName("Không cho tạo đơn hàng khi thiếu thông tin hoặc số điện thoại sai")
    void createOrderInvalidCustomerInfoShouldThrow() {
        cartService.addToCart("LP001", 1);

        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(
                customer, "Nguyễn Văn An", "123", "123 Cầu Giấy, Hà Nội", PaymentMethod.COD, "K1"));
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(
                customer, "Nguyễn Văn An", "0912345678", "HN", PaymentMethod.COD, "K2"));
    }

    @Test
    @DisplayName("Không cho tạo đơn hàng khi giỏ hàng trống")
    void createOrderEmptyCartShouldThrow() {
        assertThrows(IllegalStateException.class, () -> orderService.createOrder(
                customer, "Nguyễn Văn An", "0912345678", "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-EMPTY"));
    }

    @Test
    @DisplayName("Tạo lại mã QR DEMO sinh token mới khác token cũ")
    void regenerateDemoQrShouldProduceNewToken() {
        cartService.addToCart("LP003", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-REGEN");
        String oldToken = order.getDemoQrToken();

        orderService.regenerateDemoQr(order.getId(), customer);

        assertNotNull(order.getDemoQrToken());
        assertNotEquals(oldToken, order.getDemoQrToken());
    }

    @Test
    @DisplayName("Khách hủy thanh toán sẽ đặt FAILED/CANCELLED và giữ nguyên giỏ hàng")
    void customerCancelPaymentShouldKeepCart() {
        cartService.addToCart("LP003", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-CANCEL");

        orderService.cancelPaymentByCustomer(order.getId(), customer);

        assertAll(
                () -> assertEquals(PaymentStatus.FAILED, order.getPaymentStatus()),
                () -> assertEquals(OrderStatus.CANCELLED, order.getOrderStatus()),
                () -> assertEquals(1, cartService.getTotalQuantity()),
                () -> assertEquals(3, productService.getByIdRequired("LP003").getStock())
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("Người mua bấm Đã thanh toán chuyển PAID_DEMO, PROCESSING, trừ kho 1 lần & xóa đúng SP đã mua")
    void buyerConfirmPaymentDemoShouldAutoPayDeductStockAndClearPurchasedItems() {
        cartService.addToCart("LP003", 2); // LP003 stock = 3
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-PAY");
        // Thêm món khác LP005 sau khi tạo đơn LP003
        cartService.addToCart("LP005", 1);

        orderService.confirmPaymentByBuyerDemo(order.getId(), customer);

        assertAll(
                () -> assertEquals(PaymentStatus.PAID_DEMO, order.getPaymentStatus()),
                () -> assertEquals(OrderStatus.PROCESSING, order.getOrderStatus()),
                () -> assertNotNull(order.getPaidAt()),
                () -> assertTrue(order.getDemoTransactionId().startsWith("TXN-DEMO-")),
                () -> assertTrue(order.isStockDeducted()),
                () -> assertEquals(1, productService.getByIdRequired("LP003").getStock()),
                () -> assertEquals(1, cartService.getItems().size()),
                () -> assertEquals("LP005", cartService.getItems().get(0).getProduct().getId())
        );

        // Chặn xác nhận lại để không trừ kho lần 2
        assertThrows(IllegalStateException.class,
                () -> orderService.confirmPaymentByBuyerDemo(order.getId(), customer));
    }

    @Test
    @DisplayName("Admin cũng có thể tự mua hàng và xác nhận Đã thanh toán DEMO")
    void adminCanAlsoPurchaseAndConfirmDemoPayment() {
        cartService.addToCart("LP001", 1); // stock = 5
        Order order = orderService.createOrder(adminUser, "Quản trị viên", "0988888888",
                "FPT Polytechnic Hà Nội", PaymentMethod.VIETQR, "K-ADMIN-BUY");

        orderService.confirmPaymentByBuyerDemo(order.getId(), adminUser);

        assertAll(
                () -> assertEquals(PaymentStatus.PAID_DEMO, order.getPaymentStatus()),
                () -> assertEquals(OrderStatus.PROCESSING, order.getOrderStatus()),
                () -> assertEquals(4, productService.getByIdRequired("LP001").getStock()),
                () -> assertEquals(0, cartService.getTotalQuantity())
        );
    }

    @Test
    @DisplayName("Chặn người dùng khác xác nhận thanh toán hộ đơn không phải của mình")
    void confirmPaymentShouldRejectNonOwnerCustomer() {
        cartService.addToCart("LP003", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-OWNER");

        assertThrows(SecurityException.class,
                () -> orderService.confirmPaymentByBuyerDemo(order.getId(), otherCustomer));
    }

    @Test
    @DisplayName("Hủy đơn hàng PAID_DEMO hoàn tồn kho đúng 1 lần và loại khỏi thống kê doanh thu")
    void cancelPaidDemoOrderShouldRestoreStockOnceAndExcludeFromRevenue() {
        cartService.addToCart("LP003", 2); // 35.490.000 x 2 = 70.980.000
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-RESTORE");
        orderService.confirmPaymentByBuyerDemo(order.getId(), customer);
        assertEquals(1, productService.getByIdRequired("LP003").getStock());
        assertEquals(70980000.0, orderService.calculateValidDemoRevenue(Role.ADMIN));

        orderService.cancelOrderByAdmin(order.getId(), Role.ADMIN, true, "Hoàn tiền DEMO cho khách");

        assertAll(
                () -> assertEquals(OrderStatus.CANCELLED, order.getOrderStatus()),
                () -> assertEquals(PaymentStatus.REFUNDED, order.getPaymentStatus()),
                () -> assertTrue(order.isStockRestored()),
                () -> assertEquals(3, productService.getByIdRequired("LP003").getStock()),
                () -> assertEquals(0.0, orderService.calculateValidDemoRevenue(Role.ADMIN))
        );

        assertThrows(IllegalStateException.class,
                () -> orderService.cancelOrderByAdmin(order.getId(), Role.ADMIN, false, ""));
    }

    @Test
    @DisplayName("Chặn hoàn thành đơn hàng khi chưa hoàn tất thanh toán DEMO")
    void cannotCompleteUnpaidOrder() {
        cartService.addToCart("LP003", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.COD, "K-UNPAID");

        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(order.getId(), OrderStatus.COMPLETED, Role.ADMIN));
    }

    @Test
    @DisplayName("Khách hàng chỉ xem được đơn hàng của chính mình, bị chặn xem đơn người khác")
    void customerOrderOwnershipIsolation() {
        cartService.addToCart("LP001", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-ISOLATE");

        assertEquals(1, orderService.getOrdersForUser(customer).size());
        assertEquals(0, orderService.getOrdersForUser(otherCustomer).size());
        assertThrows(SecurityException.class, () -> orderService.getOrderById(order.getId(), otherCustomer));
    }

    @Test
    @DisplayName("Snapshot đơn hàng giữ nguyên giá lúc mua kể cả khi Admin sửa giá sản phẩm")
    void orderSnapshotPreservesPurchasePriceAfterProductEdit() {
        cartService.addToCart("LP002", 1); // 38.990.000
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-SNAP");

        Product updated = new Product("LP002", "Dell XPS 13 Mới", "Dell", "assets/dell-xps.jpg",
                45000000, "Desc", "Specs", 4);
        productService.updateProduct(updated, Role.ADMIN);

        assertEquals(38990000, order.getItems().get(0).getUnitPrice());
        assertEquals("Dell XPS 13 9340", order.getItems().get(0).getProductName());
    }
}
