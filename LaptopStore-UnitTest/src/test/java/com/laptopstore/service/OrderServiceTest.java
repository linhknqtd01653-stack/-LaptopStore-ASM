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

@DisplayName("Unit Test - OrderService (Thanh toán DEMO, Tồn kho & Phân quyền đơn hàng)")
class OrderServiceTest {

    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;
    private User customer;
    private User otherCustomer;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
        cartService = new CartService(productService);
        orderService = new OrderService(productService, cartService);
        customer = new User("USR002", "Nguyễn Văn An", "user01@laptopstore.vn", "user01", "User@1234", Role.USER);
        otherCustomer = new User("USR003", "Trần Thị Bình", "user02@laptopstore.vn", "user02", "User@1234", Role.USER);
    }

    @Test
    @Tag("smoke")
    @DisplayName("Tạo đơn hàng hợp lệ giữ nguyên giỏ hàng và chưa trừ kho khi chờ thanh toán")
    void createOrderShouldPreserveCartAndStockUntilPaymentConfirmed() {
        cartService.addToCart("LP003", 2); // LP003 stock = 3

        Order order = orderService.createOrder(
                customer,
                "Nguyễn Văn An",
                "0912345678",
                "Số 1 Trịnh Văn Bô, Nam Từ Liêm, Hà Nội",
                PaymentMethod.VIETQR,
                "IDEMP-001"
        );

        assertAll(
                () -> assertTrue(order.getId().matches("ORD-\\d{8}-001")),
                () -> assertEquals(PaymentStatus.PENDING, order.getPaymentStatus()),
                () -> assertEquals(OrderStatus.PENDING_CONFIRMATION, order.getOrderStatus()),
                () -> assertFalse(order.isStockDeducted()),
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
    @DisplayName("Khách bấm Tôi đã chuyển khoản không tự đánh dấu PAID và vẫn giữ giỏ hàng")
    void customerReportTransferShouldNotMarkPaid() {
        cartService.addToCart("LP003", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-QR");

        orderService.reportCustomerTransfer(order.getId(), customer);

        assertAll(
                () -> assertTrue(order.isCustomerReportedTransfer()),
                () -> assertEquals(PaymentStatus.PENDING, order.getPaymentStatus()),
                () -> assertEquals(1, cartService.getTotalQuantity()),
                () -> assertEquals(3, productService.getByIdRequired("LP003").getStock())
        );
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
    @DisplayName("Admin xác nhận thanh toán DEMO trừ tồn kho 1 lần và chỉ xóa sản phẩm đã mua khỏi giỏ")
    void adminConfirmPaymentDemoShouldDeductStockAndRemoveOnlyPurchasedItems() {
        cartService.addToCart("LP003", 2); // LP003 stock = 3
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-PAY");
        // Giả lập khách thêm 1 món mới LP005 sau khi tạo đơn LP003
        cartService.addToCart("LP005", 1);

        orderService.confirmPaymentDemo(order.getId(), Role.ADMIN, "VCB FT261215999");

        assertAll(
                () -> assertEquals(PaymentStatus.PAID, order.getPaymentStatus()),
                () -> assertTrue(order.isStockDeducted()),
                () -> assertEquals(1, productService.getByIdRequired("LP003").getStock()),
                () -> assertEquals(1, cartService.getItems().size()),
                () -> assertEquals("LP005", cartService.getItems().get(0).getProduct().getId())
        );

        // Không cho xác nhận lại để trừ kho lần 2
        assertThrows(IllegalStateException.class,
                () -> orderService.confirmPaymentDemo(order.getId(), Role.ADMIN, "VCB REPEAT"));
    }

    @Test
    @DisplayName("Chặn User thường hoặc ghi chú ngắn xác nhận thanh toán")
    void confirmPaymentShouldRejectNonAdminAndShortNote() {
        cartService.addToCart("LP003", 1);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-AUTH");

        assertThrows(SecurityException.class,
                () -> orderService.confirmPaymentDemo(order.getId(), Role.USER, "VCB 12345"));
        assertThrows(IllegalArgumentException.class,
                () -> orderService.confirmPaymentDemo(order.getId(), Role.ADMIN, "OK"));
    }

    @Test
    @DisplayName("Hủy đơn hàng đã thanh toán sẽ hoàn lại tồn kho đúng 1 lần")
    void cancelPaidOrderShouldRestoreStockOnce() {
        cartService.addToCart("LP003", 2);
        Order order = orderService.createOrder(customer, "Nguyễn Văn An", "0912345678",
                "123 Cầu Giấy, Hà Nội", PaymentMethod.VIETQR, "K-RESTORE");
        orderService.confirmPaymentDemo(order.getId(), Role.ADMIN, "VCB FT999");
        assertEquals(1, productService.getByIdRequired("LP003").getStock());

        orderService.cancelOrderByAdmin(order.getId(), Role.ADMIN, true, "Hoàn tiền DEMO qua VCB");

        assertAll(
                () -> assertEquals(OrderStatus.CANCELLED, order.getOrderStatus()),
                () -> assertEquals(PaymentStatus.REFUNDED, order.getPaymentStatus()),
                () -> assertTrue(order.isStockRestored()),
                () -> assertEquals(3, productService.getByIdRequired("LP003").getStock())
        );

        assertThrows(IllegalStateException.class,
                () -> orderService.cancelOrderByAdmin(order.getId(), Role.ADMIN, false, ""));
    }

    @Test
    @DisplayName("Chặn hoàn thành đơn hàng khi chưa xác nhận thanh toán")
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
