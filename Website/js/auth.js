(function (global) {
  function registerUser(input) {
    const storage = global.LaptopStoreStorage;
    const validation = global.LaptopStoreValidation;

    const users = storage.getUsers();
    const check = validation.validateRegistrationInput(input, users);
    if (!check.valid) {
      return { success: false, message: check.message };
    }

    const newUser = {
      id: "USR" + String(users.length + 1).padStart(3, "0"),
      fullName: input.fullName.trim(),
      email: input.email.trim(),
      username: input.username.trim(),
      password: input.password,
      role: "USER"
    };

    users.push(newUser);
    storage.saveUsers(users);
    return {
      success: true,
      message: "Đăng ký tài khoản thành công! Vui lòng đăng nhập.",
      user: newUser
    };
  }

  function loginUser(identifier, password) {
    const storage = global.LaptopStoreStorage;
    const validation = global.LaptopStoreValidation;

    const check = validation.validateLoginInput(identifier, password);
    if (!check.valid) {
      return { success: false, message: check.message };
    }

    const idLower = identifier.trim().toLowerCase();
    const users = storage.getUsers();
    const found = users.find(
      (u) => u.username.toLowerCase() === idLower || u.email.toLowerCase() === idLower
    );

    if (!found) {
      return { success: false, message: "Tài khoản không tồn tại." };
    }

    if (found.password !== password) {
      return { success: false, message: "Mật khẩu không chính xác." };
    }

    const sessionUser = {
      id: found.id,
      fullName: found.fullName,
      email: found.email,
      username: found.username,
      role: found.role
    };
    storage.setCurrentUser(sessionUser);

    return {
      success: true,
      message: "Đăng nhập thành công!",
      user: sessionUser,
      redirectUrl: sessionUser.role === "ADMIN" ? "admin.html" : "index.html"
    };
  }

  function logoutUser() {
    global.LaptopStoreStorage.setCurrentUser(null);
    return { success: true, redirectUrl: "login.html" };
  }

  function getCurrentUser() {
    return global.LaptopStoreStorage.getCurrentUser();
  }

  function isAdmin() {
    const user = getCurrentUser();
    return Boolean(user && user.role === "ADMIN");
  }

  global.LaptopStoreAuth = {
    registerUser,
    loginUser,
    logoutUser,
    getCurrentUser,
    isAdmin
  };
})(window);
