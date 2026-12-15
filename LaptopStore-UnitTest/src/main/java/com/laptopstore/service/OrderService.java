package com.laptopstore.service;

import com.laptopstore.model.CartItem;
import com.laptopstore.model.Order;
import com.laptopstore.model.OrderItem;
import com.laptopstore.model.OrderStatus;
import com.laptopstore.model.PaymentMethod;
import com.laptopstore.model.PaymentStatus;
import com.laptopstore.model.Product;
import com.laptopstore.model.Role;
import com.laptopstore.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Dịch vụ xử lý đặt hàng, QR DEMO động, tự động xác nhận PAID_DEMO, cập nhật tồn kho và thống kê doanh thu.
 */
public class OrderService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(0|\\+84)\\d{8,10}$");
    private static final DateTimeFormatter ORDER_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ProductService productService;
    private final CartService cartService;
    private final List<Order> orders = new ArrayList<>();

    public OrderService(ProductService productService, CartService cartService) {
        this.productService = productService;
        this.cartService = cartService;
    }

    public Order createOrder(User customer, String customerName, String customerPhone,
                             String shippingAddress, PaymentMethod paymentMethod, String idempotencyKey) {
        if (customer == null) {
            throw new SecurityException("Vui lòng đăng nhập để đặt hàng.");
        }

        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            for (Order existing : orders) {
                if (idempotencyKey.equals(existing.getIdempotencyKey())
                        && customer.getId().equals(existing.getUserId())) {
                    return existing;
                }
            }
        }

        String name = customerName == null ? "" : customerName.trim();
        if (name.length() < 2 || name.length() > 80) {
            throw new IllegalArgumentException("Họ tên người nhận phải từ 2 đến 80 ký tự.");
        }

        String normalizedPhone = customerPhone == null ? "" : customerPhone.replaceAll("[\\s.\\-()]", "");
        if (!PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }

        String address = shippingAddress == null ? "" : shippingAddress.trim();
        if (address.length() < 8 || address.length() > 300) {
            throw new IllegalArgumentException("Địa chỉ nhận hàng phải từ 8 đến 300 ký tự.");
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
        }

        List<CartItem> cartItems = cartService.getItems();
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Giỏ hàng đang trống. Không thể tạo đơn hàng.");
        }

        List<OrderItem> snapshotItems = new ArrayList<>();
        double total = 0;

        for (CartItem cartItem : cartItems) {
            Product live = productService.getByIdRequired(cartItem.getProduct().getId());
            if (live.getStock() <= 0 || cartItem.getQuantity() > live.getStock()) {
                throw new IllegalStateException("Sản phẩm \"" + live.getName() + "\" không đủ tồn kho.");
            }
            snapshotItems.add(new OrderItem(
                    live.getId(),
                    live.getName(),
                    live.getBrand(),
                    live.getPrice(),
                    cartItem.getQuantity()
            ));
            total += live.getPrice() * cartItem.getQuantity();
        }

        Order order = new Order(
                generateOrderId(),
                idempotencyKey,
                customer.getId(),
                name,
                normalizedPhone,
                address,
                snapshotItems,
                total,
                paymentMethod,
                LocalDateTime.now(),
                generateUniqueQrToken()
        );
        orders.add(0, order);
        return order;
    }

    public String generateOrderId() {
        String prefix = "ORD-" + LocalDate.now().format(ORDER_DATE_FMT) + "-";
        int maxSeq = 0;
        for (Order o : orders) {
            if (o.getId().startsWith(prefix)) {
                try {
                    int seq = Integer.parseInt(o.getId().substring(prefix.length()));
                    if (seq > maxSeq) maxSeq = seq;
                } catch (NumberFormatException ignored) {
                    // Ignore malformed external id
                }
            }
        }
        return prefix + String.format("%03d", maxSeq + 1);
    }

    private String generateUniqueQrToken() {
        return "QR-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    private String generateUniqueDemoTransactionId() {
        String prefix = "TXN-DEMO-" + LocalDate.now().format(ORDER_DATE_FMT) + "-";
        String candidate;
        boolean collision;
        do {
            candidate = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
            String check = candidate;
            collision = orders.stream().anyMatch(o -> check.equals(o.getDemoTransactionId()));
        } while (collision);
        return candidate;
    }

    public Order regenerateDemoQr(String orderId, User actor) {
        if (actor == null) {
            throw new SecurityException("Vui lòng đăng nhập.");
        }
        Order order = findOrderRequired(orderId);
        if (!actor.getId().equals(order.getUserId()) && actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Bạn không có quyền thao tác đơn hàng này.");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID_DEMO || order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Đơn hàng không còn ở trạng thái chờ thanh toán.");
        }
        String nextToken = generateUniqueQrToken();
        if (nextToken.equals(order.getDemoQrToken())) {
            nextToken = nextToken + "R";
        }
        order.setDemoQrToken(nextToken);
        return order;
    }

    public Order confirmPaymentByBuyerDemo(String orderId, User buyer) {
        if (buyer == null) {
            throw new SecurityException("Vui lòng đăng nhập.");
        }
        Order order = findOrderRequired(orderId);
        if (!buyer.getId().equals(order.getUserId()) && buyer.getRole() != Role.ADMIN) {
            throw new SecurityException("Bạn không có quyền xác nhận thanh toán cho đơn hàng của người khác.");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID_DEMO) {
            throw new IllegalStateException("Đơn hàng đã thanh toán DEMO trước đó (không trừ kho lần 2).");
        }
        if (order.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Đơn hàng đã hoàn tiền, không thể thanh toán lại.");
        }
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Đơn hàng đã hủy, không thể xác nhận thanh toán.");
        }

        if (!order.isStockDeducted()) {
            for (OrderItem item : order.getItems()) {
                Product live = productService.getByIdRequired(item.getProductId());
                if (live.getStock() < item.getQuantity()) {
                    throw new IllegalStateException("Không đủ tồn kho cho sản phẩm: " + item.getProductId());
                }
            }
            for (OrderItem item : order.getItems()) {
                Product live = productService.getByIdRequired(item.getProductId());
                live.setStock(live.getStock() - item.getQuantity());
            }
            order.setStockDeducted(true);
        }

        if (!order.isCartCleared()) {
            for (OrderItem item : order.getItems()) {
                cartService.getItems().stream()
                        .filter(ci -> ci.getProduct().getId().equalsIgnoreCase(item.getProductId()))
                        .findFirst()
                        .ifPresent(ci -> {
                            int remaining = ci.getQuantity() - item.getQuantity();
                            cartService.updateQuantity(item.getProductId(), Math.max(0, remaining));
                        });
            }
            order.setCartCleared(true);
        }

        String txnId = generateUniqueDemoTransactionId();
        order.setPaymentStatus(PaymentStatus.PAID_DEMO);
        order.setOrderStatus(OrderStatus.PROCESSING);
        order.setDemoTransactionId(txnId);
        order.setPaidAt(LocalDateTime.now());
        order.setPaymentVerificationNote("Người mua xác nhận THANH TOÁN DEMO (" + txnId + ")");
        return order;
    }

    public Order cancelPaymentByCustomer(String orderId, User customer) {
        if (customer == null) {
            throw new SecurityException("Vui lòng đăng nhập.");
        }
        Order order = findOrderRequired(orderId);
        if (!customer.getId().equals(order.getUserId()) && customer.getRole() != Role.ADMIN) {
            throw new SecurityException("Bạn không có quyền hủy đơn hàng của người khác.");
        }
        if (order.isStockDeducted() || order.getPaymentStatus() == PaymentStatus.PAID_DEMO) {
            throw new IllegalStateException("Đơn hàng đã thanh toán DEMO, không thể tự hủy tại bước thanh toán.");
        }
        order.setPaymentStatus(PaymentStatus.FAILED);
        order.setOrderStatus(OrderStatus.CANCELLED);
        return order;
    }

    public Order updateOrderStatus(String orderId, OrderStatus nextStatus, Role actorRole) {
        requireAdmin(actorRole);
        if (nextStatus == null) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ.");
        }
        if (nextStatus == OrderStatus.CANCELLED) {
            return cancelOrderByAdmin(orderId, actorRole, false, "");
        }
        Order order = findOrderRequired(orderId);
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Không thể cập nhật đơn hàng đã hủy.");
        }
        if (nextStatus == OrderStatus.COMPLETED && order.getPaymentStatus() != PaymentStatus.PAID_DEMO) {
            throw new IllegalStateException("Chưa thể hoàn thành đơn khi chưa hoàn tất thanh toán DEMO.");
        }
        order.setOrderStatus(nextStatus);
        return order;
    }

    public Order cancelOrderByAdmin(String orderId, Role actorRole, boolean markRefundedDemo, String refundNote) {
        requireAdmin(actorRole);
        Order order = findOrderRequired(orderId);
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Đơn hàng đã được hủy trước đó.");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID_DEMO && markRefundedDemo
                && (refundNote == null || refundNote.trim().length() < 5)) {
            throw new IllegalArgumentException("Vui lòng nhập ghi chú hoàn tiền DEMO.");
        }

        if (order.isStockDeducted() && !order.isStockRestored()) {
            for (OrderItem item : order.getItems()) {
                productService.findById(item.getProductId())
                        .ifPresent(p -> p.setStock(p.getStock() + item.getQuantity()));
            }
            order.setStockRestored(true);
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        if (order.getPaymentStatus() == PaymentStatus.PENDING) {
            order.setPaymentStatus(PaymentStatus.FAILED);
        } else if (order.getPaymentStatus() == PaymentStatus.PAID_DEMO && markRefundedDemo) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }
        return order;
    }

    public double calculateValidDemoRevenue(Role actorRole) {
        requireAdmin(actorRole);
        return orders.stream()
                .filter(o -> o.getPaymentStatus() == PaymentStatus.PAID_DEMO
                        && o.getOrderStatus() != OrderStatus.CANCELLED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }

    public List<Order> getOrdersForUser(User actor) {
        if (actor == null) {
            throw new SecurityException("Vui lòng đăng nhập.");
        }
        List<Order> mine = new ArrayList<>();
        for (Order o : orders) {
            if (actor.getId().equals(o.getUserId())) {
                mine.add(o);
            }
        }
        return mine;
    }

    public Order getOrderById(String orderId, User actor) {
        if (actor == null) {
            throw new SecurityException("Vui lòng đăng nhập.");
        }
        Order order = findOrderRequired(orderId);
        if (actor.getRole() != Role.ADMIN && !actor.getId().equals(order.getUserId())) {
            throw new SecurityException("Bạn không có quyền xem đơn hàng của tài khoản khác.");
        }
        return order;
    }

    public List<Order> getAllOrders(Role actorRole) {
        requireAdmin(actorRole);
        return new ArrayList<>(orders);
    }

    private Order findOrderRequired(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống.");
        }
        String key = orderId.trim().toUpperCase();
        return orders.stream()
                .filter(o -> o.getId().equalsIgnoreCase(key))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy đơn hàng: " + key));
    }

    private void requireAdmin(Role actorRole) {
        if (actorRole != Role.ADMIN) {
            throw new SecurityException("Chỉ Admin mới có quyền quản lý đơn hàng.");
        }
    }
}
