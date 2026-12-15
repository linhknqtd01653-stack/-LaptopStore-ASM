(function (global) {
  const KEYS = {
    PRODUCTS: "laptopstore_products",
    USERS: "laptopstore_users",
    CURRENT_USER: "laptopstore_current_user",
    CART: "laptopstore_cart",
    ORDERS: "laptopstore_orders"
  };

  function clone(obj) {
    return JSON.parse(JSON.stringify(obj));
  }

  function migrateProductMeta(products) {
    const defaultsById = new Map(
      global.LaptopStoreData.DEFAULT_PRODUCTS.map((p) => [p.id, p])
    );
    let changed = false;
    const upgraded = products.map((p) => {
      const def = defaultsById.get(p.id);
      const next = { ...p };
      if (!next.image || (next.image.endsWith(".svg") && def)) {
        next.image = def ? def.image : "assets/laptop-default.jpg";
        changed = true;
      }
      if (def && !next.originalPrice) {
        next.originalPrice = def.originalPrice;
        next.badge = next.badge || def.badge;
        next.isBestseller = typeof next.isBestseller === "boolean" ? next.isBestseller : def.isBestseller;
        next.rating = next.rating || def.rating;
        changed = true;
      }
      return next;
    });
    if (changed) {
      localStorage.setItem(
        KEYS.PRODUCTS,
        JSON.stringify(upgraded.slice(0, global.LaptopStoreData.MAX_PRODUCTS))
      );
    }
    return upgraded;
  }

  function initSeedData() {
    const { DEFAULT_PRODUCTS, DEFAULT_USERS, MAX_PRODUCTS } = global.LaptopStoreData;

    const existingProducts = localStorage.getItem(KEYS.PRODUCTS);
    if (!existingProducts) {
      localStorage.setItem(
        KEYS.PRODUCTS,
        JSON.stringify(clone(DEFAULT_PRODUCTS).slice(0, MAX_PRODUCTS))
      );
    }

    const existingUsers = localStorage.getItem(KEYS.USERS);
    if (!existingUsers) {
      localStorage.setItem(KEYS.USERS, JSON.stringify(clone(DEFAULT_USERS)));
    }

    if (!localStorage.getItem(KEYS.CART)) {
      localStorage.setItem(KEYS.CART, JSON.stringify([]));
    }

    if (!localStorage.getItem(KEYS.ORDERS)) {
      localStorage.setItem(KEYS.ORDERS, JSON.stringify([]));
    }
  }

  function safeSetItem(key, value) {
    try {
      localStorage.setItem(key, value);
      return true;
    } catch (e) {
      if (global.LaptopStoreToast) {
        global.LaptopStoreToast.error("Không thể lưu dữ liệu vào LocalStorage. Vui lòng kiểm tra dung lượng hoặc chế độ riêng tư của trình duyệt.");
      }
      return false;
    }
  }

  function resetDemoData() {
    const { DEFAULT_PRODUCTS, DEFAULT_USERS, MAX_PRODUCTS } = global.LaptopStoreData;
    safeSetItem(
      KEYS.PRODUCTS,
      JSON.stringify(clone(DEFAULT_PRODUCTS).slice(0, MAX_PRODUCTS))
    );
    safeSetItem(KEYS.USERS, JSON.stringify(clone(DEFAULT_USERS)));
    safeSetItem(KEYS.CART, JSON.stringify([]));
    // Giữ nguyên lịch sử đơn hàng (laptopstore_orders) theo quy tắc nghiệp vụ
  }

  function getProducts() {
    initSeedData();
    try {
      const list = JSON.parse(localStorage.getItem(KEYS.PRODUCTS)) || [];
      return migrateProductMeta(list).slice(0, global.LaptopStoreData.MAX_PRODUCTS);
    } catch (e) {
      return [];
    }
  }

  function saveProducts(products) {
    const capped = products.slice(0, global.LaptopStoreData.MAX_PRODUCTS);
    localStorage.setItem(KEYS.PRODUCTS, JSON.stringify(capped));
  }

  function getUsers() {
    initSeedData();
    try {
      return JSON.parse(localStorage.getItem(KEYS.USERS)) || [];
    } catch (e) {
      return [];
    }
  }

  function saveUsers(users) {
    localStorage.setItem(KEYS.USERS, JSON.stringify(users));
  }

  function getCurrentUser() {
    try {
      const raw = localStorage.getItem(KEYS.CURRENT_USER);
      return raw ? JSON.parse(raw) : null;
    } catch (e) {
      return null;
    }
  }

  function setCurrentUser(user) {
    if (!user) {
      localStorage.removeItem(KEYS.CURRENT_USER);
    } else {
      localStorage.setItem(KEYS.CURRENT_USER, JSON.stringify(user));
    }
  }

  function getCart() {
    initSeedData();
    try {
      return JSON.parse(localStorage.getItem(KEYS.CART)) || [];
    } catch (e) {
      return [];
    }
  }

  function saveCart(cart) {
    safeSetItem(KEYS.CART, JSON.stringify(cart));
  }

  function getOrders() {
    initSeedData();
    try {
      const parsed = JSON.parse(localStorage.getItem(KEYS.ORDERS));
      return Array.isArray(parsed) ? parsed : [];
    } catch (e) {
      return [];
    }
  }

  function saveOrders(orders) {
    return safeSetItem(KEYS.ORDERS, JSON.stringify(Array.isArray(orders) ? orders : []));
  }

  function formatCurrency(amount) {
    return new Intl.NumberFormat("vi-VN").format(Number(amount || 0)) + " ₫";
  }

  function formatDateTime(isoString) {
    if (!isoString) return "—";
    try {
      return new Intl.DateTimeFormat("vi-VN", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
      }).format(new Date(isoString));
    } catch (e) {
      return String(isoString);
    }
  }

  initSeedData();

  global.LaptopStoreStorage = {
    KEYS,
    initSeedData,
    resetDemoData,
    getProducts,
    saveProducts,
    getUsers,
    saveUsers,
    getCurrentUser,
    setCurrentUser,
    getCart,
    saveCart,
    getOrders,
    saveOrders,
    safeSetItem,
    formatCurrency,
    formatDateTime
  };
})(window);
