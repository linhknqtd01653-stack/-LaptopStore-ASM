(function (global) {
  function getAllProducts() {
    return global.LaptopStoreStorage.getProducts();
  }

  function getProductById(productId) {
    if (!productId) return null;
    const normalized = String(productId).trim().toUpperCase();
    return getAllProducts().find((p) => p.id.toUpperCase() === normalized) || null;
  }

  function queryProducts({ search = "", brand = "ALL", sort = "default" } = {}) {
    let list = [...getAllProducts()];
    const keyword = (search || "").trim().toLowerCase();

    if (keyword) {
      list = list.filter(
        (p) =>
          p.name.toLowerCase().includes(keyword) ||
          p.id.toLowerCase().includes(keyword) ||
          p.brand.toLowerCase().includes(keyword)
      );
    }

    if (brand && brand !== "ALL") {
      list = list.filter((p) => p.brand === brand);
    }

    if (sort === "price_asc") {
      list.sort((a, b) => a.price - b.price);
    } else if (sort === "price_desc") {
      list.sort((a, b) => b.price - a.price);
    }

    return list;
  }

  function assertAdmin() {
    if (!global.LaptopStoreAuth.isAdmin()) {
      return {
        allowed: false,
        message: "Bạn không có quyền truy cập trang quản trị."
      };
    }
    return { allowed: true };
  }

  function addProduct(productInput) {
    const authCheck = assertAdmin();
    if (!authCheck.allowed) {
      return { success: false, message: authCheck.message };
    }

    const storage = global.LaptopStoreStorage;
    const validation = global.LaptopStoreValidation;
    const products = storage.getProducts();

    const check = validation.validateProductInput(productInput, products, false);
    if (!check.valid) {
      return { success: false, message: check.message };
    }

    const price = Number(productInput.price);
    const rawImage = (productInput.image || "").trim();
    const resolvedImage = !rawImage || rawImage === "assets/laptop-default.svg"
      ? "assets/laptop-default.jpg"
      : rawImage;

    const newProduct = {
      id: productInput.id.trim().toUpperCase(),
      name: productInput.name.trim(),
      brand: productInput.brand.trim(),
      image: resolvedImage,
      price,
      originalPrice: productInput.originalPrice ? Number(productInput.originalPrice) : Math.round(price * 1.1),
      badge: "Mới về",
      isBestseller: false,
      rating: 4.8,
      description: (productInput.description || "").trim() || "Laptop chính hãng tại Laptop Store, bảo hành toàn quốc.",
      specs: (productInput.specs || "").trim() || "Core i7 | RAM 16GB | SSD 512GB | Full HD",
      stock: Number(productInput.stock)
    };

    products.push(newProduct);
    storage.saveProducts(products);
    return {
      success: true,
      message: "Thêm sản phẩm thành công.",
      product: newProduct
    };
  }

  function updateProduct(productInput) {
    const authCheck = assertAdmin();
    if (!authCheck.allowed) {
      return { success: false, message: authCheck.message };
    }

    const storage = global.LaptopStoreStorage;
    const validation = global.LaptopStoreValidation;
    const products = storage.getProducts();

    const targetId = (productInput.id || "").trim().toUpperCase();
    const index = products.findIndex((p) => p.id.toUpperCase() === targetId);
    if (index === -1) {
      return { success: false, message: "Không tìm thấy sản phẩm cần cập nhật." };
    }

    const check = validation.validateProductInput(productInput, products, true);
    if (!check.valid) {
      return { success: false, message: check.message };
    }

    const nextPrice = Number(productInput.price);
    const updated = {
      ...products[index],
      name: productInput.name.trim(),
      brand: productInput.brand.trim(),
      image: (productInput.image || "").trim() || products[index].image || "assets/laptop-default.jpg",
      price: nextPrice,
      originalPrice: products[index].originalPrice && products[index].originalPrice > nextPrice
        ? products[index].originalPrice
        : Math.round(nextPrice * 1.1),
      description: (productInput.description || "").trim() || products[index].description,
      specs: (productInput.specs || "").trim() || products[index].specs,
      stock: Number(productInput.stock)
    };

    products[index] = updated;
    storage.saveProducts(products);
    return {
      success: true,
      message: "Cập nhật sản phẩm thành công.",
      product: updated
    };
  }

  function deleteProduct(productId) {
    const authCheck = assertAdmin();
    if (!authCheck.allowed) {
      return { success: false, message: authCheck.message };
    }

    const storage = global.LaptopStoreStorage;
    const products = storage.getProducts();
    const targetId = (productId || "").trim().toUpperCase();
    const filtered = products.filter((p) => p.id.toUpperCase() !== targetId);

    if (filtered.length === products.length) {
      return { success: false, message: "Không tìm thấy sản phẩm cần xóa." };
    }

    storage.saveProducts(filtered);

    // Dọn sản phẩm đã xóa khỏi giỏ hàng nếu có
    const cart = storage.getCart().filter((c) => c.productId.toUpperCase() !== targetId);
    storage.saveCart(cart);

    return { success: true, message: "Xóa sản phẩm thành công." };
  }

  global.LaptopStoreProducts = {
    getAllProducts,
    getProductById,
    queryProducts,
    addProduct,
    updateProduct,
    deleteProduct
  };
})(window);
