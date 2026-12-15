(function (global) {
  const ORDER_STATUS = {
    PENDING_CONFIRMATION: "PENDING_CONFIRMATION",
    PROCESSING: "PROCESSING",
    SHIPPING: "SHIPPING",
    COMPLETED: "COMPLETED",
    CANCELLED: "CANCELLED"
  };

  const PAYMENT_STATUS = {
    PENDING: "PENDING",
    PAID: "PAID",
    FAILED: "FAILED",
    REFUNDED: "REFUNDED"
  };

  const PAYMENT_METHOD = {
    VIETQR: "VIETQR",
    COD: "COD"
  };

  const ORDER_STATUS_LABELS = {
    PENDING_CONFIRMATION: "Chờ xác nhận",
    PROCESSING: "Đang xử lý",
    SHIPPING: "Đang giao hàng",
    COMPLETED: "Đã hoàn thành",
    CANCELLED: "Đã hủy"
  };

  const PAYMENT_STATUS_LABELS = {
    PENDING: "Chờ thanh toán",
    PAID: "Đã thanh toán",
    FAILED: "Thanh toán thất bại",
    REFUNDED: "Đã hoàn tiền (DEMO)"
  };

  const PAYMENT_METHOD_LABELS = {
    VIETQR: "Chuyển khoản VietQR (DEMO)",
    COD: "Thanh toán khi nhận hàng - COD (DEMO)"
  };

  const PHONE_REGEX = /^(0|\+84)[0-9]{8,10}$/;

  function generateIdempotencyKey() {
    return "IDEMP-" + Date.now() + "-" + Math.random().toString(36).slice(2, 10).toUpperCase();
  }

  function formatDatePart(date) {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, "0");
    const d = String(date.getDate()).padStart(2, "0");
    return `${y}${m}${d}`;
  }

  function generateOrderId(existingOrders) {
    const datePart = formatDatePart(new Date());
    const prefix = `ORD-${datePart}-`;
    let maxSeq = 0;
    existingOrders.forEach((o) => {
      if (o && typeof o.id === "string" && o.id.startsWith(prefix)) {
        const suffix = Number(o.id.slice(prefix.length));
        if (Number.isInteger(suffix) && suffix > maxSeq) {
          maxSeq = suffix;
        }
      }
    });
    return prefix + String(maxSeq + 1).padStart(3, "0");
  }

  function normalizePhone(phone) {
    return String(phone || "").replace(/[\s.\-()]/g, "");
  }

  function validateCustomerInfo({ customerName, customerPhone, shippingAddress }) {
    const name = String(customerName || "").trim();
    const phone = normalizePhone(customerPhone);
    const address = String(shippingAddress || "").trim();

    if (!name) {
      return { valid: false, message: "Vui lòng nhập họ tên người nhận." };
    }
    if (name.length < 2 || name.length > 80) {
      return { valid: false, message: "Họ tên người nhận phải từ 2 đến 80 ký tự." };
    }
    if (!phone) {
      return { valid: false, message: "Vui lòng nhập số điện thoại nhận hàng." };
    }
    if (!PHONE_REGEX.test(phone)) {
      return { valid: false, message: "Số điện thoại không hợp lệ (ví dụ: 0912345678 hoặc +84912345678)." };
    }
    if (!address) {
      return { valid: false, message: "Vui lòng nhập địa chỉ nhận hàng." };
    }
    if (address.length < 8 || address.length > 300) {
      return { valid: false, message: "Địa chỉ nhận hàng phải từ 8 đến 300 ký tự." };
    }

    return { valid: true, name, phone, address };
  }

  function buildVietQrInfo(order) {
    const cfg = (global.LaptopStoreData && global.LaptopStoreData.PAYMENT_CONFIG) || {};
    const bankId = String(cfg.bankId || "").trim();
    const bankName = String(cfg.bankName || "").trim();
    const accountNumber = String(cfg.accountNumber || "").trim();
    const accountName = String(cfg.accountName || "").trim();
    const template = String(cfg.template || "compact2").trim() || "compact2";
    const configured = Boolean(cfg.vietQrEnabled && bankId && accountNumber && accountName);
    const transferContent = `LAPTOPSTORE ${order.id}`;
    const amount = Math.max(0, Math.round(Number(order.totalAmount || 0)));

    let qrUrl = "";
    if (configured) {
      const base = `https://img.vietqr.io/image/${encodeURIComponent(bankId)}-${encodeURIComponent(accountNumber)}-${encodeURIComponent(template)}.png`;
      qrUrl = `${base}?amount=${encodeURIComponent(String(amount))}&addInfo=${encodeURIComponent(transferContent)}&accountName=${encodeURIComponent(accountName)}`;
    }

    return {
      mode: cfg.mode || "DEMO",
      configured,
      bankId,
      bankName,
      accountNumber,
      accountName,
      amount,
      transferContent,
      qrUrl
    };
  }

  function appendHistory(order, actor, action, note) {
    if (!Array.isArray(order.statusHistory)) {
      order.statusHistory = [];
    }
    order.statusHistory.push({
      at: new Date().toISOString(),
      actor: actor || "SYSTEM",
      action,
      note: String(note || "").trim()
    });
  }

  function createOrder(payload) {
    const storage = global.LaptopStoreStorage;
    const auth = global.LaptopStoreAuth;
    const cartApi = global.LaptopStoreCart;
    const productsApi = global.LaptopStoreProducts;

    const currentUser = auth.getCurrentUser();
    if (!currentUser) {
      return { success: false, message: "Vui lòng đăng nhập để đặt hàng.", requireLogin: true };
    }

    const orders = storage.getOrders();
    const idempotencyKey = String(payload.idempotencyKey || "").trim();
    if (idempotencyKey) {
      const existing = orders.find(
        (o) => o.idempotencyKey === idempotencyKey && o.userId === currentUser.id
      );
      if (existing) {
        return {
          success: true,
          duplicate: true,
          order: existing,
          message: `Đơn hàng ${existing.id} đã được tạo trước đó.`
        };
      }
    }

    const infoCheck = validateCustomerInfo(payload);
    if (!infoCheck.valid) {
      return { success: false, message: infoCheck.message };
    }

    const paymentMethod = String(payload.paymentMethod || PAYMENT_METHOD.VIETQR).toUpperCase();
    if (paymentMethod !== PAYMENT_METHOD.VIETQR && paymentMethod !== PAYMENT_METHOD.COD) {
      return { success: false, message: "Phương thức thanh toán không hợp lệ." };
    }

    const cartItems = cartApi.getCartItemsWithDetails();
    if (cartItems.length === 0) {
      return { success: false, message: "Giỏ hàng đang trống. Không thể tạo đơn hàng." };
    }

    const liveProducts = productsApi.getAllProducts();
    const snapshotItems = [];
    let totalAmount = 0;

    for (const item of cartItems) {
      const liveProduct = liveProducts.find((p) => p.id === item.productId);
      if (!liveProduct) {
        return {
          success: false,
          message: `Sản phẩm "${item.name}" không còn tồn tại trong cửa hàng.`
        };
      }
      if (liveProduct.stock <= 0) {
        return {
          success: false,
          message: `Sản phẩm "${liveProduct.name}" đã hết hàng.`
        };
      }
      if (item.quantity <= 0 || item.quantity > liveProduct.stock) {
        return {
          success: false,
          message: `Sản phẩm "${liveProduct.name}" không đủ tồn kho (còn ${liveProduct.stock} máy).`
        };
      }
      const subtotal = Number(liveProduct.price) * Number(item.quantity);
      totalAmount += subtotal;
      snapshotItems.push({
        productId: liveProduct.id,
        name: liveProduct.name,
        brand: liveProduct.brand,
        image: liveProduct.image,
        unitPrice: Number(liveProduct.price),
        quantity: Number(item.quantity),
        subtotal
      });
    }

    const now = new Date().toISOString();
    const orderId = generateOrderId(orders);
    const order = {
      id: orderId,
      idempotencyKey: idempotencyKey || generateIdempotencyKey(),
      userId: currentUser.id,
      username: currentUser.username,
      customerName: infoCheck.name,
      customerPhone: infoCheck.phone,
      shippingAddress: infoCheck.address,
      customerNote: String(payload.customerNote || "").trim().slice(0, 300),
      items: snapshotItems,
      totalAmount,
      paymentMethod,
      paymentStatus: PAYMENT_STATUS.PENDING,
      orderStatus: ORDER_STATUS.PENDING_CONFIRMATION,
      isDemoMode: true,
      customerReportedTransfer: false,
      customerReportedAt: null,
      paymentVerificationMode: null,
      paymentVerifiedBy: null,
      paymentVerificationNote: "",
      paidAt: null,
      stockDeducted: false,
      stockDeductedAt: null,
      stockRestored: false,
      stockRestoredAt: null,
      cartCleared: false,
      cancelledAt: null,
      cancelReason: "",
      refundedAt: null,
      refundNote: "",
      createdAt: now,
      updatedAt: now,
      statusHistory: []
    };

    appendHistory(
      order,
      currentUser.username,
      "Tạo đơn hàng",
      `Đặt đơn qua ${PAYMENT_METHOD_LABELS[paymentMethod]}. Chờ xác nhận thanh toán; chưa trừ kho và giữ nguyên giỏ hàng.`
    );

    orders.unshift(order);
    if (!storage.saveOrders(orders)) {
      return { success: false, message: "Không thể lưu đơn hàng vào LocalStorage." };
    }

    return {
      success: true,
      duplicate: false,
      order,
      message: `Tạo đơn hàng ${order.id} thành công (Chờ thanh toán).`
    };
  }

  function getMyOrders() {
    const currentUser = global.LaptopStoreAuth.getCurrentUser();
    if (!currentUser) return [];
    return global.LaptopStoreStorage.getOrders().filter((o) => o.userId === currentUser.id);
  }

  function getOrderByIdForCurrentUser(orderId) {
    const currentUser = global.LaptopStoreAuth.getCurrentUser();
    if (!currentUser || !orderId) return { allowed: false, order: null, message: "Vui lòng đăng nhập để xem đơn hàng." };
    const normalized = String(orderId).trim().toUpperCase();
    const order = global.LaptopStoreStorage.getOrders().find((o) => String(o.id).toUpperCase() === normalized);
    if (!order) {
      return { allowed: true, order: null, message: "Không tìm thấy đơn hàng." };
    }
    if (currentUser.role !== "ADMIN" && order.userId !== currentUser.id) {
      return { allowed: false, order: null, message: "Bạn không có quyền xem đơn hàng của tài khoản khác." };
    }
    return { allowed: true, order };
  }

  function reportCustomerTransfer(orderId) {
    const auth = global.LaptopStoreAuth;
    const storage = global.LaptopStoreStorage;
    const currentUser = auth.getCurrentUser();
    if (!currentUser) {
      return { success: false, message: "Vui lòng đăng nhập để thao tác." };
    }

    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) {
      return { success: false, message: "Không tìm thấy đơn hàng." };
    }
    const order = orders[idx];
    if (order.userId !== currentUser.id && currentUser.role !== "ADMIN") {
      return { success: false, message: "Bạn không có quyền cập nhật đơn hàng này." };
    }
    if (order.paymentMethod !== PAYMENT_METHOD.VIETQR) {
      return { success: false, message: "Đơn hàng này không sử dụng chuyển khoản VietQR." };
    }
    if (order.paymentStatus !== PAYMENT_STATUS.PENDING || order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: false, message: "Đơn hàng không ở trạng thái chờ thanh toán." };
    }
    if (order.customerReportedTransfer) {
      return {
        success: true,
        alreadyReported: true,
        order,
        message: "Yêu cầu đối soát đã được ghi nhận trước đó. Vui lòng chờ Admin xác nhận."
      };
    }

    order.customerReportedTransfer = true;
    order.customerReportedAt = new Date().toISOString();
    order.updatedAt = order.customerReportedAt;
    appendHistory(
      order,
      currentUser.username,
      "Khách báo đã chuyển khoản",
      "Chưa tự động đánh dấu Đã thanh toán. Đang chờ Admin đối soát thủ công (DEMO)."
    );

    if (!storage.saveOrders(orders)) {
      return { success: false, message: "Không thể cập nhật trạng thái đơn hàng." };
    }
    return {
      success: true,
      order,
      message: "Đã gửi yêu cầu đối soát. Vui lòng chờ Admin xác nhận thanh toán (DEMO)."
    };
  }

  function cancelPaymentByCustomer(orderId) {
    const auth = global.LaptopStoreAuth;
    const storage = global.LaptopStoreStorage;
    const currentUser = auth.getCurrentUser();
    if (!currentUser) {
      return { success: false, message: "Vui lòng đăng nhập để thao tác." };
    }

    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) {
      return { success: false, message: "Không tìm thấy đơn hàng." };
    }
    const order = orders[idx];
    if (order.userId !== currentUser.id) {
      return { success: false, message: "Bạn không có quyền hủy thanh toán đơn hàng của người khác." };
    }
    if (order.stockDeducted || order.paymentStatus === PAYMENT_STATUS.PAID) {
      return { success: false, message: "Đơn hàng đã được xác nhận thanh toán, vui lòng liên hệ Admin để hỗ trợ hủy." };
    }
    if (order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: true, order, message: "Đơn hàng đã được hủy trước đó. Giỏ hàng vẫn được giữ nguyên." };
    }

    const now = new Date().toISOString();
    order.paymentStatus = PAYMENT_STATUS.FAILED;
    order.orderStatus = ORDER_STATUS.CANCELLED;
    order.cancelledAt = now;
    order.cancelReason = "Khách hàng hủy thanh toán";
    order.updatedAt = now;
    appendHistory(order, currentUser.username, "Khách hủy thanh toán", "Giữ nguyên giỏ hàng, không trừ tồn kho.");

    if (!storage.saveOrders(orders)) {
      return { success: false, message: "Không thể cập nhật đơn hàng." };
    }
    return {
      success: true,
      order,
      message: "Đã hủy thanh toán. Giỏ hàng của bạn vẫn được giữ nguyên."
    };
  }

  function assertAdmin() {
    if (!global.LaptopStoreAuth.isAdmin()) {
      return { allowed: false, message: "Chỉ Admin mới có quyền quản lý đơn hàng." };
    }
    return { allowed: true };
  }

  function getAllOrders() {
    if (!assertAdmin().allowed) return [];
    return global.LaptopStoreStorage.getOrders();
  }

  function queryOrders({ search = "", orderStatus = "ALL", paymentStatus = "ALL" } = {}) {
    if (!assertAdmin().allowed) return [];
    let list = [...global.LaptopStoreStorage.getOrders()];
    const kw = String(search || "").trim().toLowerCase();

    if (kw) {
      list = list.filter(
        (o) =>
          String(o.id || "").toLowerCase().includes(kw) ||
          String(o.customerName || "").toLowerCase().includes(kw) ||
          String(o.customerPhone || "").toLowerCase().includes(kw)
      );
    }
    if (orderStatus && orderStatus !== "ALL") {
      list = list.filter((o) => o.orderStatus === orderStatus);
    }
    if (paymentStatus && paymentStatus !== "ALL") {
      list = list.filter((o) => o.paymentStatus === paymentStatus);
    }
    return list;
  }

  function confirmPaymentDemo(orderId, verificationNote) {
    const check = assertAdmin();
    if (!check.allowed) return { success: false, message: check.message };

    const note = String(verificationNote || "").trim();
    if (note.length < 5) {
      return {
        success: false,
        message: "Vui lòng nhập ghi chú đối soát hoặc mã giao dịch (tối thiểu 5 ký tự) trước khi xác nhận thanh toán."
      };
    }

    const storage = global.LaptopStoreStorage;
    const admin = global.LaptopStoreAuth.getCurrentUser();
    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) {
      return { success: false, message: "Không tìm thấy đơn hàng." };
    }
    const order = orders[idx];

    if (order.paymentStatus === PAYMENT_STATUS.PAID) {
      return { success: false, message: "Đơn hàng đã được xác nhận thanh toán trước đó (không trừ kho lần 2)." };
    }
    if (order.paymentStatus === PAYMENT_STATUS.REFUNDED) {
      return { success: false, message: "Đơn hàng đã hoàn tiền, không thể xác nhận thanh toán lại." };
    }
    if (order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: false, message: "Đơn hàng đã bị hủy, không thể xác nhận thanh toán." };
    }

    const products = storage.getProducts();
    if (!order.stockDeducted) {
      for (const item of order.items) {
        const prod = products.find((p) => p.id === item.productId);
        if (!prod) {
          return {
            success: false,
            message: `Không thể xác nhận: Sản phẩm "${item.name}" (${item.productId}) đã bị xóa khỏi kho.`
          };
        }
        if (Number(prod.stock) < Number(item.quantity)) {
          return {
            success: false,
            message: `Không đủ tồn kho cho "${item.name}" (còn ${prod.stock}, cần ${item.quantity}).`
          };
        }
      }

      // Trừ tồn kho đúng 1 lần
      for (const item of order.items) {
        const prod = products.find((p) => p.id === item.productId);
        prod.stock = Math.max(0, Number(prod.stock) - Number(item.quantity));
      }
      storage.saveProducts(products);
      order.stockDeducted = true;
      order.stockDeductedAt = new Date().toISOString();
    }

    // Chỉ xóa đúng các sản phẩm và số lượng đã thanh toán khỏi giỏ hàng (1 lần duy nhất)
    if (!order.cartCleared) {
      const currentCart = storage.getCart();
      const updatedCart = [];
      const deductMap = new Map();
      order.items.forEach((it) => {
        deductMap.set(it.productId, (deductMap.get(it.productId) || 0) + Number(it.quantity));
      });
      currentCart.forEach((c) => {
        const toDeduct = deductMap.get(c.productId) || 0;
        const remaining = Number(c.quantity) - toDeduct;
        if (remaining > 0) {
          updatedCart.push({ ...c, quantity: remaining });
        }
        if (toDeduct > 0) {
          deductMap.set(c.productId, Math.max(0, toDeduct - Number(c.quantity)));
        }
      });
      storage.saveCart(updatedCart);
      order.cartCleared = true;
    }

    const now = new Date().toISOString();
    order.paymentStatus = PAYMENT_STATUS.PAID;
    order.paymentVerificationMode = "ADMIN_MANUAL_DEMO";
    order.paymentVerifiedBy = admin.username;
    order.paymentVerificationNote = note;
    order.paidAt = now;
    order.updatedAt = now;
    appendHistory(
      order,
      admin.username,
      "Admin xác nhận thanh toán (DEMO thủ công)",
      `Ghi chú đối soát: ${note}. Đã trừ tồn kho và dọn sản phẩm tương ứng khỏi giỏ hàng.`
    );

    if (!storage.saveOrders(orders)) {
      return { success: false, message: "Không thể lưu trạng thái thanh toán." };
    }
    return {
      success: true,
      order,
      message: `Đã xác nhận thanh toán (DEMO) cho đơn ${order.id} và cập nhật tồn kho.`
    };
  }

  function markPaymentFailedDemo(orderId, reason) {
    const check = assertAdmin();
    if (!check.allowed) return { success: false, message: check.message };

    const storage = global.LaptopStoreStorage;
    const admin = global.LaptopStoreAuth.getCurrentUser();
    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) return { success: false, message: "Không tìm thấy đơn hàng." };

    const order = orders[idx];
    if (order.paymentStatus !== PAYMENT_STATUS.PENDING) {
      return { success: false, message: "Chỉ có thể đánh dấu thất bại cho đơn đang Chờ thanh toán." };
    }

    const cleanReason = String(reason || "Không xác minh được giao dịch (DEMO)").trim();
    order.paymentStatus = PAYMENT_STATUS.FAILED;
    order.updatedAt = new Date().toISOString();
    appendHistory(order, admin.username, "Đánh dấu thanh toán thất bại (DEMO)", `${cleanReason}. Giữ nguyên giỏ hàng và tồn kho.`);

    storage.saveOrders(orders);
    return { success: true, order, message: `Đã cập nhật đơn ${order.id} sang Thanh toán thất bại.` };
  }

  function updateOrderStatus(orderId, nextStatus, note = "") {
    const check = assertAdmin();
    if (!check.allowed) return { success: false, message: check.message };

    if (!ORDER_STATUS_LABELS[nextStatus]) {
      return { success: false, message: "Trạng thái đơn hàng không hợp lệ." };
    }
    if (nextStatus === ORDER_STATUS.CANCELLED) {
      return cancelOrder(orderId, note || "Admin hủy đơn hàng", false, "");
    }

    const storage = global.LaptopStoreStorage;
    const admin = global.LaptopStoreAuth.getCurrentUser();
    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) return { success: false, message: "Không tìm thấy đơn hàng." };

    const order = orders[idx];
    if (order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: false, message: "Không thể cập nhật trạng thái cho đơn hàng đã hủy." };
    }
    if (nextStatus === ORDER_STATUS.COMPLETED && order.paymentStatus !== PAYMENT_STATUS.PAID) {
      return {
        success: false,
        message: "Chưa thể chuyển sang Đã hoàn thành khi đơn hàng chưa được xác nhận thanh toán."
      };
    }

    const prevLabel = ORDER_STATUS_LABELS[order.orderStatus] || order.orderStatus;
    const nextLabel = ORDER_STATUS_LABELS[nextStatus];
    order.orderStatus = nextStatus;
    order.updatedAt = new Date().toISOString();
    appendHistory(
      order,
      admin.username,
      `Cập nhật trạng thái: ${prevLabel} → ${nextLabel}`,
      note || "Admin cập nhật tiến độ xử lý đơn hàng."
    );

    storage.saveOrders(orders);
    return {
      success: true,
      order,
      message: `Đã cập nhật trạng thái đơn ${order.id} thành "${nextLabel}".`
    };
  }

  function cancelOrder(orderId, reason = "", markRefundedDemo = false, refundNote = "") {
    const check = assertAdmin();
    if (!check.allowed) return { success: false, message: check.message };

    const storage = global.LaptopStoreStorage;
    const admin = global.LaptopStoreAuth.getCurrentUser();
    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) return { success: false, message: "Không tìm thấy đơn hàng." };

    const order = orders[idx];
    if (order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: false, message: "Đơn hàng đã ở trạng thái Đã hủy." };
    }

    if (order.paymentStatus === PAYMENT_STATUS.PAID && markRefundedDemo && String(refundNote || "").trim().length < 5) {
      return { success: false, message: "Vui lòng nhập ghi chú hoàn tiền DEMO (tối thiểu 5 ký tự)." };
    }

    let restoredNote = "";
    if (order.stockDeducted && !order.stockRestored) {
      const products = storage.getProducts();
      const skipped = [];
      for (const item of order.items) {
        const prod = products.find((p) => p.id === item.productId);
        if (prod) {
          prod.stock = Math.max(0, Number(prod.stock) + Number(item.quantity));
        } else {
          skipped.push(item.productId);
        }
      }
      storage.saveProducts(products);
      order.stockRestored = true;
      order.stockRestoredAt = new Date().toISOString();
      restoredNote = skipped.length > 0
        ? ` Đã hoàn lại tồn kho (bỏ qua SP đã bị xóa: ${skipped.join(", ")}).`
        : " Đã hoàn lại đầy đủ số lượng tồn kho.";
    }

    const now = new Date().toISOString();
    order.orderStatus = ORDER_STATUS.CANCELLED;
    order.cancelledAt = now;
    order.cancelReason = String(reason || "Admin hủy đơn hàng").trim();
    order.updatedAt = now;

    if (order.paymentStatus === PAYMENT_STATUS.PENDING) {
      order.paymentStatus = PAYMENT_STATUS.FAILED;
    } else if (order.paymentStatus === PAYMENT_STATUS.PAID && markRefundedDemo) {
      order.paymentStatus = PAYMENT_STATUS.REFUNDED;
      order.refundedAt = now;
      order.refundNote = String(refundNote).trim();
    }

    appendHistory(
      order,
      admin.username,
      "Admin hủy đơn hàng",
      `${order.cancelReason}.${restoredNote}${markRefundedDemo ? " Ghi nhận hoàn tiền thủ công (DEMO): " + order.refundNote : ""}`
    );

    storage.saveOrders(orders);
    return {
      success: true,
      order,
      message: `Đã hủy đơn hàng ${order.id}.${restoredNote}`
    };
  }

  function getOrderStatusBadgeHtml(status) {
    const label = ORDER_STATUS_LABELS[status] || status;
    const clsMap = {
      PENDING_CONFIRMATION: "status-warning",
      PROCESSING: "status-info",
      SHIPPING: "status-primary",
      COMPLETED: "status-success",
      CANCELLED: "status-error"
    };
    return `<span class="status-badge ${clsMap[status] || "status-info"}">${global.LaptopStoreUI.escapeHtml(label)}</span>`;
  }

  function getPaymentStatusBadgeHtml(status) {
    const label = PAYMENT_STATUS_LABELS[status] || status;
    const clsMap = {
      PENDING: "status-warning",
      PAID: "status-success",
      FAILED: "status-error",
      REFUNDED: "status-info"
    };
    return `<span class="status-badge ${clsMap[status] || "status-info"}">${global.LaptopStoreUI.escapeHtml(label)}</span>`;
  }

  global.LaptopStoreOrders = {
    ORDER_STATUS,
    PAYMENT_STATUS,
    PAYMENT_METHOD,
    ORDER_STATUS_LABELS,
    PAYMENT_STATUS_LABELS,
    PAYMENT_METHOD_LABELS,
    generateIdempotencyKey,
    generateOrderId,
    validateCustomerInfo,
    buildVietQrInfo,
    createOrder,
    getMyOrders,
    getOrderByIdForCurrentUser,
    reportCustomerTransfer,
    cancelPaymentByCustomer,
    getAllOrders,
    queryOrders,
    confirmPaymentDemo,
    markPaymentFailedDemo,
    updateOrderStatus,
    cancelOrder,
    getOrderStatusBadgeHtml,
    getPaymentStatusBadgeHtml
  };
})(window);
