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
    PAID_DEMO: "PAID_DEMO",
    PAID: "PAID_DEMO",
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
    PAID_DEMO: "Đã thanh toán DEMO",
    PAID: "Đã thanh toán DEMO",
    FAILED: "Thanh toán thất bại",
    REFUNDED: "Đã hoàn tiền (DEMO)"
  };

  const PAYMENT_METHOD_LABELS = {
    VIETQR: "VietQR DEMO (Mô phỏng)",
    COD: "Thanh toán khi nhận hàng - COD (DEMO)"
  };

  const PHONE_REGEX = /^(0|\+84)[0-9]{8,10}$/;

  function isPaidStatus(status) {
    return status === PAYMENT_STATUS.PAID_DEMO || status === "PAID";
  }

  function generateIdempotencyKey() {
    return "IDEMP-" + Date.now() + "-" + Math.random().toString(36).slice(2, 10).toUpperCase();
  }

  function generateDemoQrToken() {
    return "QR-" + Date.now().toString(36).toUpperCase() + "-" + Math.random().toString(36).slice(2, 8).toUpperCase();
  }

  function generateDemoTransactionId(existingOrders) {
    const datePart = formatDatePart(new Date());
    let candidate = "";
    const existingSet = new Set((existingOrders || []).map((o) => o && o.demoTransactionId).filter(Boolean));
    do {
      const rand = Math.random().toString(36).slice(2, 8).toUpperCase();
      candidate = `TXN-DEMO-${datePart}-${rand}`;
    } while (existingSet.has(candidate));
    return candidate;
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

  function hashString32(str) {
    let h = 2166136261 >>> 0;
    for (let i = 0; i < str.length; i++) {
      h ^= str.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return h >>> 0;
  }

  function inFinderPattern(r, c, size) {
    const inTopLeft = r < 7 && c < 7;
    const inTopRight = r < 7 && c >= size - 7;
    const inBottomLeft = r >= size - 7 && c < 7;
    if (!inTopLeft && !inTopRight && !inBottomLeft) return null;

    const lr = r >= size - 7 ? r - (size - 7) : r;
    const lc = c >= size - 7 ? c - (size - 7) : c;
    if (lr === 0 || lr === 6 || lc === 0 || lc === 6) return true;
    if (lr >= 2 && lr <= 4 && lc >= 2 && lc <= 4) return true;
    return false;
  }

  function generateDemoQrSvg(order) {
    const size = 21;
    const token = order.demoQrToken || generateDemoQrToken();
    const seedText = `${order.id}|${token}|${order.totalAmount}|${order.userId}`;
    let state = hashString32(seedText) || 123456789;
    const rects = [];

    for (let r = 0; r < size; r++) {
      for (let c = 0; c < size; c++) {
        const finder = inFinderPattern(r, c, size);
        let dark = false;
        if (finder !== null) {
          dark = finder;
        } else if ((r === 7 && (c < 8 || c >= size - 8)) || (c === 7 && (r < 8 || r >= size - 8)) || (r === size - 8 && c < 8) || (c === size - 8 && r < 8)) {
          dark = false;
        } else {
          state = (Math.imul(1664525, state) + 1013904223) >>> 0;
          dark = (state & 1) === 1;
        }
        if (dark) {
          rects.push(`<rect x="${c + 2}" y="${r + 2}" width="1" height="1" />`);
        }
      }
    }

    const vb = size + 4;
    return `<svg id="demo-qr-svg" class="demo-qr-svg" data-order-id="${global.LaptopStoreUI.escapeHtml(order.id)}" data-qr-token="${global.LaptopStoreUI.escapeHtml(token)}" viewBox="0 0 ${vb} ${vb}" xmlns="http://www.w3.org/2000/svg" role="img" aria-label="Mã QR DEMO cho đơn hàng ${global.LaptopStoreUI.escapeHtml(order.id)}">
      <rect width="${vb}" height="${vb}" fill="#ffffff" rx="1.2" />
      <g fill="#0f172a">${rects.join("")}</g>
    </svg>`;
  }

  function buildDemoPaymentInfo(order) {
    const token = order.demoQrToken || generateDemoQrToken();
    const transferContent = `DEMO ${order.id} ${token}`;
    const amount = Math.max(0, Math.round(Number(order.totalAmount || 0)));
    return {
      mode: "DEMO",
      orderId: order.id,
      qrToken: token,
      amount,
      transferContent,
      qrSvg: generateDemoQrSvg({ ...order, demoQrToken: token })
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
    const demoQrToken = generateDemoQrToken();
    const order = {
      id: orderId,
      idempotencyKey: idempotencyKey || generateIdempotencyKey(),
      userId: currentUser.id,
      username: currentUser.username,
      userRole: currentUser.role,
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
      demoQrToken,
      demoTransactionId: null,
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
      "Tạo đơn hàng (THANH TOÁN DEMO)",
      `Tạo đơn ${order.id} qua ${PAYMENT_METHOD_LABELS[paymentMethod]} với mã phiên QR ${demoQrToken}. Đang chờ người mua xác nhận thanh toán DEMO.`
    );

    orders.unshift(order);
    if (!storage.saveOrders(orders)) {
      return { success: false, message: "Không thể lưu đơn hàng vào LocalStorage." };
    }

    return {
      success: true,
      duplicate: false,
      order,
      message: `Tạo đơn hàng ${order.id} thành công. Vui lòng hoàn tất thanh toán DEMO.`
    };
  }

  function regenerateDemoQr(orderId) {
    const auth = global.LaptopStoreAuth;
    const storage = global.LaptopStoreStorage;
    const currentUser = auth.getCurrentUser();
    if (!currentUser) {
      return { success: false, message: "Vui lòng đăng nhập." };
    }

    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) return { success: false, message: "Không tìm thấy đơn hàng." };

    const order = orders[idx];
    if (order.userId !== currentUser.id && currentUser.role !== "ADMIN") {
      return { success: false, message: "Bạn không có quyền thao tác trên đơn hàng này." };
    }
    if (isPaidStatus(order.paymentStatus) || order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: false, message: "Đơn hàng không còn ở trạng thái chờ thanh toán." };
    }

    let nextToken = generateDemoQrToken();
    if (nextToken === order.demoQrToken) {
      nextToken = generateDemoQrToken() + "R";
    }
    order.demoQrToken = nextToken;
    order.updatedAt = new Date().toISOString();
    storage.saveOrders(orders);

    return {
      success: true,
      order,
      message: `Đã tạo mã QR DEMO mới (${nextToken}) cho đơn ${order.id}.`
    };
  }

  function getMyOrders() {
    const currentUser = global.LaptopStoreAuth.getCurrentUser();
    if (!currentUser) return [];
    return global.LaptopStoreStorage.getOrders().filter((o) => o.userId === currentUser.id);
  }

  function getOrderByIdForCurrentUser(orderId) {
    const currentUser = global.LaptopStoreAuth.getCurrentUser();
    if (!currentUser || !orderId) {
      return { allowed: false, order: null, message: "Vui lòng đăng nhập để xem đơn hàng." };
    }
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

  function confirmPaymentByBuyerDemo(orderId) {
    const auth = global.LaptopStoreAuth;
    const storage = global.LaptopStoreStorage;
    const currentUser = auth.getCurrentUser();
    if (!currentUser) {
      return { success: false, message: "Vui lòng đăng nhập để xác nhận thanh toán DEMO." };
    }

    const orders = storage.getOrders();
    const idx = orders.findIndex((o) => o.id === orderId);
    if (idx === -1) {
      return { success: false, message: "Không tìm thấy đơn hàng." };
    }

    const order = orders[idx];
    if (order.userId !== currentUser.id && currentUser.role !== "ADMIN") {
      return { success: false, message: "Bạn không có quyền xác nhận thanh toán cho đơn hàng của người khác." };
    }
    if (isPaidStatus(order.paymentStatus)) {
      return { success: false, message: "Đơn hàng đã được thanh toán DEMO trước đó (không trừ kho lần 2)." };
    }
    if (order.paymentStatus === PAYMENT_STATUS.REFUNDED) {
      return { success: false, message: "Đơn hàng đã hoàn tiền, không thể thanh toán lại." };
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
            message: `Không thể hoàn tất: Sản phẩm "${item.name}" (${item.productId}) đã bị xóa khỏi kho.`
          };
        }
        if (Number(prod.stock) < Number(item.quantity)) {
          return {
            success: false,
            message: `Không đủ tồn kho cho "${item.name}" (còn ${prod.stock}, cần ${item.quantity}).`
          };
        }
      }

      for (const item of order.items) {
        const prod = products.find((p) => p.id === item.productId);
        prod.stock = Math.max(0, Number(prod.stock) - Number(item.quantity));
      }
      storage.saveProducts(products);
      order.stockDeducted = true;
      order.stockDeductedAt = new Date().toISOString();
    }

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
    const txnId = order.demoTransactionId || generateDemoTransactionId(orders);
    order.paymentStatus = PAYMENT_STATUS.PAID_DEMO;
    order.orderStatus = ORDER_STATUS.PROCESSING;
    order.demoTransactionId = txnId;
    order.paymentVerificationMode = "BUYER_SELF_CONFIRM_DEMO";
    order.paymentVerifiedBy = currentUser.username;
    order.paymentVerificationNote = `Người mua xác nhận THANH TOÁN DEMO (Mã GD mô phỏng: ${txnId})`;
    order.paidAt = now;
    order.updatedAt = now;

    appendHistory(
      order,
      currentUser.username,
      "Đã thanh toán DEMO (Tự động cập nhật)",
      `Mã giao dịch DEMO: ${txnId}. Đơn chuyển sang Đang xử lý, đã trừ tồn kho 1 lần và xóa đúng sản phẩm đã mua khỏi giỏ hàng.`
    );

    if (!storage.saveOrders(orders)) {
      return { success: false, message: "Không thể lưu trạng thái thanh toán DEMO." };
    }
    return {
      success: true,
      order,
      message: `Thanh toán DEMO thành công! Mã GD: ${txnId}.`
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
    if (order.userId !== currentUser.id && currentUser.role !== "ADMIN") {
      return { success: false, message: "Bạn không có quyền hủy thanh toán đơn hàng của người khác." };
    }
    if (order.stockDeducted || isPaidStatus(order.paymentStatus)) {
      return { success: false, message: "Đơn hàng đã thanh toán DEMO, không thể hủy tại bước thanh toán." };
    }
    if (order.orderStatus === ORDER_STATUS.CANCELLED) {
      return { success: true, order, message: "Đơn hàng đã được hủy trước đó. Giỏ hàng vẫn được giữ nguyên." };
    }

    const now = new Date().toISOString();
    order.paymentStatus = PAYMENT_STATUS.FAILED;
    order.orderStatus = ORDER_STATUS.CANCELLED;
    order.cancelledAt = now;
    order.cancelReason = "Người mua hủy thanh toán";
    order.updatedAt = now;
    appendHistory(order, currentUser.username, "Hủy thanh toán", "Giữ nguyên giỏ hàng và chưa trừ tồn kho.");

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
          String(o.customerPhone || "").toLowerCase().includes(kw) ||
          String(o.demoTransactionId || "").toLowerCase().includes(kw)
      );
    }
    if (orderStatus && orderStatus !== "ALL") {
      list = list.filter((o) => o.orderStatus === orderStatus);
    }
    if (paymentStatus && paymentStatus !== "ALL") {
      if (paymentStatus === PAYMENT_STATUS.PAID_DEMO) {
        list = list.filter((o) => isPaidStatus(o.paymentStatus));
      } else {
        list = list.filter((o) => o.paymentStatus === paymentStatus);
      }
    }
    return list;
  }

  function getValidPaidOrdersSummary(ordersList) {
    const validPaid = (ordersList || []).filter(
      (o) => isPaidStatus(o.paymentStatus) && o.orderStatus !== ORDER_STATUS.CANCELLED
    );
    const revenue = validPaid.reduce((sum, o) => sum + Number(o.totalAmount || 0), 0);
    return { count: validPaid.length, revenue };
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
    if (nextStatus === ORDER_STATUS.COMPLETED && !isPaidStatus(order.paymentStatus)) {
      return {
        success: false,
        message: "Chưa thể chuyển sang Đã hoàn thành khi đơn hàng chưa hoàn tất thanh toán DEMO."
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
      note || "Admin cập nhật tiến độ giao hàng."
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

    if (isPaidStatus(order.paymentStatus) && markRefundedDemo && String(refundNote || "").trim().length < 5) {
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
    } else if (isPaidStatus(order.paymentStatus) && markRefundedDemo) {
      order.paymentStatus = PAYMENT_STATUS.REFUNDED;
      order.refundedAt = now;
      order.refundNote = String(refundNote).trim();
    }

    appendHistory(
      order,
      admin.username,
      "Admin hủy đơn hàng",
      `${order.cancelReason}.${restoredNote}${markRefundedDemo ? " Ghi nhận hoàn tiền DEMO: " + order.refundNote : ""}`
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
      PAID_DEMO: "status-success",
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
    isPaidStatus,
    generateIdempotencyKey,
    generateDemoQrToken,
    generateDemoTransactionId,
    generateOrderId,
    validateCustomerInfo,
    generateDemoQrSvg,
    buildDemoPaymentInfo,
    createOrder,
    regenerateDemoQr,
    getMyOrders,
    getOrderByIdForCurrentUser,
    confirmPaymentByBuyerDemo,
    cancelPaymentByCustomer,
    getAllOrders,
    queryOrders,
    getValidPaidOrdersSummary,
    updateOrderStatus,
    cancelOrder,
    getOrderStatusBadgeHtml,
    getPaymentStatusBadgeHtml
  };
})(window);
