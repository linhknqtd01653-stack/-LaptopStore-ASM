package com.laptopstore.service;

import com.laptopstore.model.Role;
import com.laptopstore.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - AuthService (EP, BVA & Exception Testing)")
class AuthServiceTest {

    private UserService userService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        authService = new AuthService(userService);
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-AU-01: Đăng ký tài khoản mới hợp lệ thành công với vai trò USER")
    void register_validInput_shouldCreateUser() {
        User created = authService.register(
                "Trần Minh Khoa",
                "khoatm@example.com",
                "khoatm_99",
                "Pass@1234",
                "Pass@1234"
        );
        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals(Role.USER, created.getRole()),
                () -> assertTrue(userService.existsByEmail("khoatm@example.com"))
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "khongco_acong.com", "user@.com", "user@domain"})
    @DisplayName("UTC-AU-02: Đăng ký với email không hợp lệ phải ném IllegalArgumentException")
    void register_invalidEmail_shouldThrow(String badEmail) {
        assertThrows(IllegalArgumentException.class, () ->
                authService.register("Nguyễn Test", badEmail, "test_user", "Pass@1234", "Pass@1234"));
    }

    @Test
    @DisplayName("UTC-AU-03: Đăng ký với email đã tồn tại phải ném lỗi")
    void register_existingEmail_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("Người Dùng Mới", "user01@laptopstore.vn", "new_user02", "Pass@1234", "Pass@1234"));
        assertEquals("Email đã được sử dụng.", ex.getMessage());
    }

    @Test
    @DisplayName("UTC-AU-04: Đăng ký với tên đăng nhập đã tồn tại phải ném lỗi")
    void register_existingUsername_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("Người Dùng Mới", "unique@example.com", "USER01", "Pass@1234", "Pass@1234"));
        assertEquals("Tên đăng nhập đã tồn tại.", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ab1@567", "abcdefgh1@", "ABCDEFGH1@", "Abcdefgh@", "Abcdefg12", "Abc 123@"})
    @DisplayName("UTC-AU-05: Mật khẩu vi phạm biên độ dài (<8) hoặc thiếu ký tự quy định phải ném lỗi")
    void register_invalidPasswordPolicy_shouldThrow(String weakPassword) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("Nguyễn Test", "valid@example.com", "validuser", weakPassword, weakPassword));
        assertEquals(
                "Mật khẩu phải từ 8 ký tự trở lên, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.",
                ex.getMessage()
        );
    }

    @Test
    @DisplayName("UTC-AU-06: Xác nhận mật khẩu không khớp phải ném lỗi")
    void register_mismatchConfirmPassword_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                authService.register("Nguyễn Test", "valid@example.com", "validuser", "Pass@1234", "Pass@9999"));
        assertEquals("Mật khẩu xác nhận không khớp.", ex.getMessage());
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-AU-07: Đăng nhập thành công bằng username (Admin) và email (User)")
    void login_validCredentials_shouldAuthenticate() {
        User admin = authService.login("admin", "Admin@123");
        assertTrue(authService.isAdminLoggedIn());
        assertEquals(Role.ADMIN, admin.getRole());

        authService.logout();
        assertNull(authService.getCurrentUser());

        User user = authService.login("user01@laptopstore.vn", "User@1234");
        assertFalse(authService.isAdminLoggedIn());
        assertEquals("user01", user.getUsername());
    }

    @Test
    @DisplayName("UTC-AU-08: Đăng nhập sai mật khẩu phải ném IllegalArgumentException")
    void login_wrongPassword_shouldThrow() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> authService.login("user01", "Wrong@123"));
        assertEquals("Mật khẩu không chính xác.", ex.getMessage());
    }

    @Test
    @DisplayName("UTC-AU-09: Đăng nhập tài khoản không tồn tại phải ném NoSuchElementException")
    void login_unknownAccount_shouldThrow() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> authService.login("khong_ton_tai", "Pass@123"));
        assertEquals("Tài khoản không tồn tại.", ex.getMessage());
    }
}
