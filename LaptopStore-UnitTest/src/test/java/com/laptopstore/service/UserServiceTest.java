package com.laptopstore.service;

import com.laptopstore.model.Role;
import com.laptopstore.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - UserService")
class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    @DisplayName("UTC-US-01: Tìm tài khoản theo username hoặc email không phân biệt hoa thường")
    void findByUsernameOrEmail_caseInsensitive_shouldFind() {
        assertAll(
                () -> assertTrue(userService.findByUsernameOrEmail("ADMIN").isPresent()),
                () -> assertTrue(userService.findByUsernameOrEmail("User01@LaptopStore.VN").isPresent()),
                () -> assertTrue(userService.findByUsernameOrEmail("khongtontai").isEmpty())
        );
    }

    @Test
    @DisplayName("UTC-US-02: Kiểm tra tồn tại email và username")
    void existsChecks_shouldReturnAccurateBooleans() {
        assertAll(
                () -> assertTrue(userService.existsByEmail("admin@laptopstore.vn")),
                () -> assertFalse(userService.existsByEmail("new@laptopstore.vn")),
                () -> assertTrue(userService.existsByUsername("user01")),
                () -> assertFalse(userService.existsByUsername("user99"))
        );
    }

    @Test
    @DisplayName("UTC-US-03: Lưu user mới thành công và tăng kích thước danh sách")
    void save_validUser_shouldAdd() {
        User u = new User("USR003", "Lê Thị Bình", "binh@example.com", "binhlt", "Pass@123", Role.USER);
        userService.save(u);
        assertEquals(3, userService.getAllUsers().size());
    }
}
