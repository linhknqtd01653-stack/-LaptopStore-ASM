(function (global) {
  function getCartItemsWithDetails() {
    const storage = global.LaptopStoreStorage;
    const products = storage.getProducts();
    const cart = storage.getCart();

    return cart
      .map((item) => {
        const product = products.find((p) => p.id === item.productId);
        if (!product) return null;
        return {
          productId: product.id,
          name: product.name,
          brand: product.brand,
          image: product.image,
          price: product.price,
          stock: product.stock,
          quantity: item.quantity,
          subtotal: product.price * item.quantity
        };
      })
      .filter(Boolean);
  }

  function getCartCount() {
    return getCartItemsWithDetails().reduce((sum, item) => sum + item.quantity, 0);
  }

  function getCartTotal() {
    return getCartItemsWithDetails().reduce((sum, item) => sum + item.subtotal, 0);
  }

  function addToCart(productId, quantity = 1) {
    const storage = global.LaptopStoreStorage;
    const product = global.LaptopStoreProducts.getProductById(productId);

    if (!product) {
      return { success: false, message: "Sản phẩm không tồn tại." };
    }
    if (product.stock <= 0) {
      return { success: false, message: "Sản phẩm đã hết hàng." };
    }

    const qty = Number(quantity);
    if (!Number.isInteger(qty) || qty <= 0) {
      return { success: false, message: "Số lượng thêm phải lớn hơn 0." };
    }

    const cart = storage.getCart();
    const existing = cart.find((c) => c.productId === product.id);
    const currentQty = existing ? existing.quantity : 0;
    const newQty = currentQty + qty;

    if (newQty > product.stock) {
      return { success: false, message: "Số lượng vượt quá tồn kho hiện có." };
    }

    if (existing) {
      existing.quantity = newQty;
    } else {
      cart.push({ productId: product.id, quantity: qty });
    }

    storage.saveCart(cart);
    return { success: true, message: `Đã thêm "${product.name}" vào giỏ hàng.` };
  }

  function updateQuantity(productId, newQuantity) {
    const storage = global.LaptopStoreStorage;
    const product = global.LaptopStoreProducts.getProductById(productId);
    if (!product) {
      return { success: false, message: "Sản phẩm không tồn tại." };
    }

    const qty = Number(newQuantity);
    if (Number.isNaN(qty) || !Number.isInteger(qty)) {
      return { success: false, message: "Số lượng không hợp lệ." };
    }
    if (qty < 0) {
      return { success: false, message: "Số lượng không được âm." };
    }

    let cart = storage.getCart();
    if (qty === 0) {
      cart = cart.filter((c) => c.productId !== product.id);
      storage.saveCart(cart);
      return { success: true, message: "Đã xóa sản phẩm khỏi giỏ hàng." };
    }

    if (qty > product.stock) {
      return { success: false, message: "Số lượng vượt quá tồn kho hiện có." };
    }

    const item = cart.find((c) => c.productId === product.id);
    if (item) {
      item.quantity = qty;
      storage.saveCart(cart);
    }
    return { success: true, message: "Cập nhật số lượng thành công." };
  }

  function increaseQuantity(productId) {
    const cart = global.LaptopStoreStorage.getCart();
    const item = cart.find((c) => c.productId === productId);
    if (!item) return { success: false, message: "Sản phẩm không có trong giỏ hàng." };
    return updateQuantity(productId, item.quantity + 1);
  }

  function decreaseQuantity(productId) {
    const cart = global.LaptopStoreStorage.getCart();
    const item = cart.find((c) => c.productId === productId);
    if (!item) return { success: false, message: "Sản phẩm không có trong giỏ hàng." };
    return updateQuantity(productId, item.quantity - 1);
  }

  function removeFromCart(productId) {
    const storage = global.LaptopStoreStorage;
    const cart = storage.getCart().filter((c) => c.productId !== productId);
    storage.saveCart(cart);
    return { success: true, message: "Đã xóa sản phẩm khỏi giỏ hàng." };
  }

  function clearCart() {
    global.LaptopStoreStorage.saveCart([]);
    return { success: true, message: "Đã làm trống giỏ hàng." };
  }

  global.LaptopStoreCart = {
    getCartItemsWithDetails,
    getCartCount,
    getCartTotal,
    addToCart,
    updateQuantity,
    increaseQuantity,
    decreaseQuantity,
    removeFromCart,
    clearCart
  };
})(window);
