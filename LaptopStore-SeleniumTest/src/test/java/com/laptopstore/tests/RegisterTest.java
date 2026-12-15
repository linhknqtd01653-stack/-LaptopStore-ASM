package com.laptopstore.tests;

import com.laptopstore.base.BaseTest;
import com.laptopstore.pages.LoginPage;
import com.laptopstore.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Chức năng Đăng ký (Register)")
class RegisterTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("REG-01: Đăng ký tài khoản mới thành công")
    void registerSuccess() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("Trần Văn Minh", "minhtv@example.com", "minhtv_01", "Pass@1234", "Pass@1234");

        assertTrue(page.isSuccessAlert(), "Phải hiển thị thông báo thành công");
        assertEquals("Đăng ký tài khoản thành công! Vui lòng đăng nhập.", page.getAlertMessage());
    }

    @Test
    @DisplayName("REG-02: Bỏ trống họ và tên")
    void registerEmptyFullName() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("", "minhtv@example.com", "minhtv_02", "Pass@1234", "Pass@1234");

        assertTrue(page.isErrorAlert());
        assertEquals("Họ và tên không được để trống.", page.getAlertMessage());
    }

    @Test
    @DisplayName("REG-03: Bỏ trống email")
    void registerEmptyEmail() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("Trần Văn Minh", "", "minhtv_03", "Pass@1234", "Pass@1234");

        assertTrue(page.isErrorAlert());
        assertEquals("Email không được để trống.", page.getAlertMessage());
    }

    @Test
    @DisplayName("REG-04: Email sai định dạng")
    void registerInvalidEmailFormat() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("Trần Văn Minh", "email_sai_dinh_dang", "minhtv_04", "Pass@1234", "Pass@1234");

        assertTrue(page.isErrorAlert());
        assertEquals("Email không đúng định dạng.", page.getAlertMessage());
    }

    @Test
    @DisplayName("REG-05: Email đã tồn tại trong hệ thống")
    void registerDuplicateEmail() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("Nguyễn Văn B", "user01@laptopstore.vn", "newuser_05", "Pass@1234", "Pass@1234");

        assertTrue(page.isErrorAlert());
        assertEquals("Email đã được sử dụng.", page.getAlertMessage());
    }

    @Test
    @DisplayName("REG-06: Mật khẩu không hợp lệ theo quy tắc bảo mật")
    void registerWeakPassword() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("Trần Văn Minh", "minhtv06@example.com", "minhtv_06", "123456", "123456");

        assertTrue(page.isErrorAlert());
        assertEquals(
                "Mật khẩu phải từ 8 ký tự trở lên, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.",
                page.getAlertMessage()
        );
    }

    @Test
    @DisplayName("REG-07: Xác nhận mật khẩu không trùng khớp")
    void registerMismatchedConfirmPassword() {
        navigateTo("/register.html");
        RegisterPage page = new RegisterPage(driver);

        page.register("Trần Văn Minh", "minhtv07@example.com", "minhtv_07", "Pass@1234", "Pass@9999");

        assertTrue(page.isErrorAlert());
        assertEquals("Mật khẩu xác nhận không khớp.", page.getAlertMessage());
    }

    @Test
    @DisplayName("REG-08: Đăng ký đầy đủ hợp lệ rồi đăng nhập được bằng tài khoản mới")
    void registerAndLoginWithCreatedAccount() {
        navigateTo("/register.html");
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.register("Lê Hoàng Nam", "namlh@example.com", "namlh_08", "Nam@12345", "Nam@12345");
        assertTrue(registerPage.isSuccessAlert());

        navigateTo("/login.html");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginExpectingRedirect("namlh_08", "Nam@12345", "index.html");

        assertTrue(loginPage.isUserLoggedIn());
        assertTrue(loginPage.getLoggedInUserText().contains("Lê Hoàng Nam"));
    }
}
