(function (global) {
  const EMAIL_REGEX = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
  const USERNAME_REGEX = /^[a-zA-Z0-9_]{4,30}$/;
  const PRODUCT_ID_REGEX = /^[A-Z0-9-]{3,20}$/;
  const PASSWORD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+\-=])[^\s]{8,50}$/;

  function ok() {
    return { valid: true, message: "" };
  }

  function fail(message) {
    return { valid: false, message };
  }

  function validateRegistrationInput(input, existingUsers) {
    const fullName = (input.fullName || "").trim();
    const email = (input.email || "").trim();
    const username = (input.username || "").trim();
    const password = input.password || "";
    const confirmPassword = input.confirmPassword || "";

    if (!fullName) {
      return fail("Họ và tên không được để trống.");
    }
    if (fullName.length < 2 || fullName.length > 80) {
      return fail("Họ và tên phải từ 2 đến 80 ký tự.");
    }

    if (!email) {
      return fail("Email không được để trống.");
    }
    if (!EMAIL_REGEX.test(email)) {
      return fail("Email không đúng định dạng.");
    }

    if (!username) {
      return fail("Tên đăng nhập không được để trống.");
    }
    if (!USERNAME_REGEX.test(username)) {
      return fail("Tên đăng nhập phải từ 4-30 ký tự, chỉ gồm chữ, số và dấu gạch dưới.");
    }

    if (!password) {
      return fail("Mật khẩu không được để trống.");
    }
    if (!PASSWORD_REGEX.test(password)) {
      return fail("Mật khẩu phải từ 8 ký tự trở lên, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.");
    }

    if (password !== confirmPassword) {
      return fail("Mật khẩu xác nhận không khớp.");
    }

    const emailExists = existingUsers.some(
      (u) => u.email.toLowerCase() === email.toLowerCase()
    );
    if (emailExists) {
      return fail("Email đã được sử dụng.");
    }

    const usernameExists = existingUsers.some(
      (u) => u.username.toLowerCase() === username.toLowerCase()
    );
    if (usernameExists) {
      return fail("Tên đăng nhập đã tồn tại.");
    }

    return ok();
  }

  function validateLoginInput(identifier, password) {
    const idTrimmed = (identifier || "").trim();
    const pwd = password || "";

    if (!idTrimmed) {
      return fail("Vui lòng nhập tên đăng nhập hoặc email.");
    }
    if (!pwd) {
      return fail("Vui lòng nhập mật khẩu.");
    }
    return ok();
  }

  function validateProductInput(product, existingProducts, isEditMode) {
    const { MAX_PRODUCTS, SUPPORTED_BRANDS } = global.LaptopStoreData;

    const id = (product.id || "").trim().toUpperCase();
    const name = (product.name || "").trim();
    const brand = (product.brand || "").trim();
    const priceRaw = product.price;
    const stockRaw = product.stock;

    if (!isEditMode && existingProducts.length >= MAX_PRODUCTS) {
      return fail("Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.");
    }

    if (!id) {
      return fail("Mã sản phẩm không được để trống.");
    }
    if (!PRODUCT_ID_REGEX.test(id)) {
      return fail("Mã sản phẩm phải từ 3-20 ký tự, chỉ gồm chữ in hoa, số và dấu gạch ngang.");
    }

    if (!isEditMode) {
      const duplicate = existingProducts.some(
        (p) => p.id.toUpperCase() === id
      );
      if (duplicate) {
        return fail("Mã sản phẩm đã tồn tại.");
      }
    }

    if (!name) {
      return fail("Tên sản phẩm không được để trống.");
    }
    if (name.length < 3 || name.length > 120) {
      return fail("Tên sản phẩm phải từ 3 đến 120 ký tự.");
    }

    if (!SUPPORTED_BRANDS.includes(brand)) {
      return fail("Thương hiệu không hợp lệ. Vui lòng chọn thương hiệu được hỗ trợ.");
    }

    const price = Number(priceRaw);
    if (priceRaw === "" || priceRaw === null || Number.isNaN(price) || price <= 0) {
      return fail("Giá sản phẩm phải lớn hơn 0.");
    }

    const stock = Number(stockRaw);
    if (
      stockRaw === "" ||
      stockRaw === null ||
      Number.isNaN(stock) ||
      !Number.isInteger(stock) ||
      stock < 0
    ) {
      return fail("Số lượng tồn kho không được âm.");
    }

    return ok();
  }

  global.LaptopStoreValidation = {
    EMAIL_REGEX,
    USERNAME_REGEX,
    PRODUCT_ID_REGEX,
    PASSWORD_REGEX,
    validateRegistrationInput,
    validateLoginInput,
    validateProductInput
  };
})(window);
