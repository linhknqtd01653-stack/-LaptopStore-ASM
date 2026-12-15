(function (global) {
  const KEYS = {
    PRODUCTS: "laptopstore_products",
    USERS: "laptopstore_users",
    CURRENT_USER: "laptopstore_current_user",
    CART: "laptopstore_cart"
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
  }

  function resetDemoData() {
    const { DEFAULT_PRODUCTS, DEFAULT_USERS, MAX_PRODUCTS } = global.LaptopStoreData;
    localStorage.setItem(
      KEYS.PRODUCTS,
      JSON.stringify(clone(DEFAULT_PRODUCTS).slice(0, MAX_PRODUCTS))
    );
    localStorage.setItem(KEYS.USERS, JSON.stringify(clone(DEFAULT_USERS)));
    localStorage.setItem(KEYS.CART, JSON.stringify([]));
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
    localStorage.setItem(KEYS.CART, JSON.stringify(cart));
  }

  function formatCurrency(amount) {
    return new Intl.NumberFormat("vi-VN").format(Number(amount || 0)) + " ₫";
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
    formatCurrency
  };
})(window);
