(function (global) {
  function showAlert(elementId, message, type = "error") {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.className = `alert show alert-${type}`;
    el.textContent = message;
  }

  function hideAlert(elementId) {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.className = "alert";
    el.textContent = "";
  }

  function updateCartBadge() {
    const badge = document.getElementById("cart-badge");
    if (badge && global.LaptopStoreCart) {
      badge.textContent = String(global.LaptopStoreCart.getCartCount());
    }
  }

  function renderHeader(activePage) {
    const header = document.getElementById("site-header");
    if (!header) return;

    const user = global.LaptopStoreAuth.getCurrentUser();
    const cartCount = global.LaptopStoreCart.getCartCount();

    const authHtml = user
      ? `
        <span id="nav-user-info" class="user-pill" data-role="${user.role}">
          Xin chào, ${escapeHtml(user.fullName)} (${user.role})
        </span>
        ${user.role === "ADMIN" ? `<a id="nav-admin" href="admin.html" class="btn btn-outline btn-sm">Quản trị</a>` : ""}
        <button id="btn-logout" type="button" class="btn btn-secondary btn-sm">Đăng xuất</button>
      `
      : `
        <a id="nav-login" href="login.html" class="btn btn-outline btn-sm">Đăng nhập</a>
        <a id="nav-register" href="register.html" class="btn btn-primary btn-sm">Đăng ký</a>
      `;

    header.innerHTML = `
      <div class="container">
        <nav class="navbar">
          <a id="nav-logo" href="index.html" class="brand-logo" aria-label="Laptop Store Trang chủ">
            <span class="brand-icon-wrap" aria-hidden="true">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 16V7a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v9m16 0H4m16 0 1.28 2.55a1 1 0 0 1-.9 1.45H3.62a1 1 0 0 1-.9-1.45L4 16"/>
              </svg>
            </span>
            <span class="brand-text-group">
              <span class="brand-title">LAPTOP<span class="brand-accent">STORE</span></span>
              <span class="brand-tagline">Chính hãng &amp; Hiệu năng</span>
            </span>
          </a>

          <button id="nav-mobile-toggle" type="button" class="nav-toggle-btn" aria-label="Mở menu điều hướng" aria-expanded="false">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/></svg>
          </button>

          <ul id="nav-links-list" class="nav-links">
            <li><a id="nav-home" href="index.html" class="${activePage === "home" ? "active" : ""}">Trang chủ</a></li>
            <li><a id="nav-products" href="products.html" class="${activePage === "products" ? "active" : ""}">Sản phẩm</a></li>
            ${user ? `<li><a id="nav-orders" href="orders.html" class="${activePage === "orders" ? "active" : ""}">Đơn hàng</a></li>` : ""}
            <li><a id="nav-admin-link" href="admin.html" class="${activePage === "admin" ? "active" : ""}">Quản lý SP</a></li>
          </ul>

          <div class="nav-actions">
            <button id="btn-theme-toggle" type="button" class="theme-toggle-btn" aria-label="Chuyển đổi giao diện Sáng Tối"></button>
            <a id="nav-cart" href="cart.html" class="cart-link">
              Giỏ hàng <span id="cart-badge" class="badge">${cartCount}</span>
            </a>
            ${authHtml}
          </div>
        </nav>
      </div>
    `;

    if (global.LaptopStoreTheme) {
      const currentTheme = global.LaptopStoreTheme.getSavedTheme();
      global.LaptopStoreTheme.updateToggleButtons(currentTheme);
      const themeBtn = document.getElementById("btn-theme-toggle");
      if (themeBtn) {
        themeBtn.addEventListener("click", () => {
          global.LaptopStoreTheme.toggleTheme();
        });
      }
    }

    const mobileBtn = document.getElementById("nav-mobile-toggle");
    const navList = document.getElementById("nav-links-list");
    if (mobileBtn && navList) {
      mobileBtn.addEventListener("click", () => {
        const isOpen = navList.classList.toggle("open");
        mobileBtn.setAttribute("aria-expanded", String(isOpen));
      });
    }

    const logoutBtn = document.getElementById("btn-logout");
    if (logoutBtn) {
      logoutBtn.addEventListener("click", () => {
        const res = global.LaptopStoreAuth.logoutUser();
        if (global.LaptopStoreToast) {
          global.LaptopStoreToast.queueNextPage("Đăng xuất thành công.", "info");
        }
        window.location.href = res.redirectUrl;
      });
    }
  }

  function renderFooter() {
    const footer = document.getElementById("site-footer");
    if (!footer) return;
    footer.innerHTML = `
      <div class="container">
        <div class="footer-grid">
          <div>
            <h3>Laptop Store</h3>
            <p>Hệ thống bán lẻ laptop chính hãng hàng đầu dành cho sinh viên, lập trình viên, doanh nhân và game thủ.</p>
          </div>
          <div>
            <h3>Khám phá nhanh</h3>
            <ul>
              <li><a href="index.html">Trang chủ</a></li>
              <li><a href="products.html">Danh sách sản phẩm</a></li>
              <li><a href="products.html?brand=MacBook">Apple MacBook</a></li>
              <li><a href="cart.html">Giỏ hàng của bạn</a></li>
              <li><a href="orders.html">Đơn hàng của tôi</a></li>
            </ul>
          </div>
          <div>
            <h3>Chính sách &amp; Dịch vụ</h3>
            <ul>
              <li>Bảo hành chính hãng 12–24 tháng</li>
              <li>Hỗ trợ trả góp 0% lãi suất</li>
              <li>Giao hàng hỏa tốc nội thành 2 giờ</li>
              <li>Đổi mới trong 15 ngày đầu</li>
            </ul>
          </div>
          <div>
            <h3>Thông tin liên hệ</h3>
            <p>Showroom: Tòa nhà FPT Polytechnic, Hà Nội</p>
            <p>Email: contact@laptopstore.vn</p>
            <p>Hotline: 1900 6868 (8:00 – 21:30)</p>
          </div>
        </div>
        <div class="footer-bottom">
          © 2026 Laptop Store — Nền tảng thương mại điện tử phục vụ Kiểm thử nâng cao cùng AI (Java)
        </div>
      </div>
    `;
  }

  function createProductCardHtml(product) {
    const formattedPrice = global.LaptopStoreStorage.formatCurrency(product.price);
    const hasDiscount = product.originalPrice && product.originalPrice > product.price;
    const discountPercent = hasDiscount
      ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
      : 0;
    const formattedOldPrice = hasDiscount
      ? global.LaptopStoreStorage.formatCurrency(product.originalPrice)
      : "";
    const stockClass = product.stock > 0 ? "in-stock" : "out-stock";
    const stockText = product.stock > 0 ? `Còn ${product.stock} máy` : "Hết hàng";
    const specParts = String(product.specs || "")
      .split("|")
      .map((s) => s.trim())
      .filter(Boolean)
      .slice(0, 4);

    return `
      <article class="product-card" data-product-id="${escapeHtml(product.id)}">
        <div class="product-media-wrap">
          <img class="product-card-img" src="${escapeHtml(product.image)}" onerror="this.onerror=null;this.src='assets/laptop-default.jpg';" alt="${escapeHtml(product.name)}" />
          ${product.badge ? `<span class="card-tag">${escapeHtml(product.badge)}</span>` : ""}
          ${discountPercent > 0 ? `<span class="discount-tag">-${discountPercent}%</span>` : ""}
        </div>
        <div class="product-card-body">
          <div class="card-top-row">
            <span class="brand-badge">${escapeHtml(product.brand)}</span>
            <span class="stock-pill ${stockClass}">${stockText}</span>
          </div>
          <h3 class="product-title">${escapeHtml(product.name)}</h3>
          <div class="spec-chips">
            ${specParts.map((sp) => `<span class="spec-chip">${escapeHtml(sp)}</span>`).join("")}
          </div>
          <p class="product-specs">${escapeHtml(product.specs)}</p>
          <div class="product-meta">
            <span>Mã: <strong>${escapeHtml(product.id)}</strong></span>
            <span>★ ${product.rating || "4.8"}</span>
          </div>
          <div class="price-row">
            <div class="product-price">${formattedPrice}</div>
            ${hasDiscount ? `<div class="product-old-price">${formattedOldPrice}</div>` : ""}
          </div>
          <div class="product-actions">
            <a href="product-detail.html?id=${encodeURIComponent(product.id)}" class="btn btn-outline btn-sm btn-detail">Xem chi tiết</a>
            <button type="button" class="btn btn-primary btn-sm btn-add-cart" data-id="${escapeHtml(product.id)}" ${product.stock <= 0 ? "disabled" : ""}>
              Thêm vào giỏ
            </button>
          </div>
        </div>
      </article>
    `;
  }

  function escapeHtml(text) {
    return String(text ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  global.LaptopStoreUI = {
    showAlert,
    hideAlert,
    updateCartBadge,
    renderHeader,
    renderFooter,
    createProductCardHtml,
    escapeHtml
  };
})(window);
