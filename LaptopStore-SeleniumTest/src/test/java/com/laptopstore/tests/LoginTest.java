package com.laptopstore.tests;

import com.laptopstore.base.BaseTest;
import com.laptopstore.pages.AdminProductPage;
import com.laptopstore.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Chức năng Đăng nhập & Phân quyền (Login)")
class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("LOG-01: Đăng nhập thành công bằng tài khoản User")
    void loginSuccessAsUser() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);

        page.loginExpectingRedirect("user01", "User@1234", "index.html");

        assertTrue(page.isUserLoggedIn());
        assertTrue(page.getLoggedInUserText().contains("Nguyễn Văn An"));
    }

    @Test
    @DisplayName("LOG-02: Đăng nhập sai mật khẩu")
    void loginWrongPassword() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);

        page.login("user01", "WrongPass@123");

        assertTrue(page.isErrorDisplayed());
        assertEquals("Mật khẩu không chính xác.", page.getErrorMessage());
    }

    @Test
    @DisplayName("LOG-03: Tài khoản không tồn tại")
    void loginNonExistentAccount() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);

        page.login("tai_khoan_ao", "Pass@1234");

        assertTrue(page.isErrorDisplayed());
        assertEquals("Tài khoản không tồn tại.", page.getErrorMessage());
    }

    @Test
    @DisplayName("LOG-04: Bỏ trống tên đăng nhập hoặc email")
    void loginEmptyIdentifier() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);

        page.login("", "User@1234");

        assertTrue(page.isErrorDisplayed());
        assertEquals("Vui lòng nhập tên đăng nhập hoặc email.", page.getErrorMessage());
    }

    @Test
    @DisplayName("LOG-05: Bỏ trống mật khẩu")
    void loginEmptyPassword() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);

        page.login("user01", "");

        assertTrue(page.isErrorDisplayed());
        assertEquals("Vui lòng nhập mật khẩu.", page.getErrorMessage());
    }

    @Test
    @DisplayName("LOG-06: Kiểm tra thông báo lỗi hiển thị rõ khi đăng nhập bằng email sai mật khẩu")
    void loginWithEmailWrongPasswordShowsErrorBanner() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);

        page.login("admin@laptopstore.vn", "SaiMatKhau");

        assertAll(
                () -> assertTrue(page.isErrorDisplayed()),
                () -> assertEquals("Mật khẩu không chính xác.", page.getErrorMessage()),
                () -> assertTrue(page.getCurrentUrl().contains("login.html"))
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("LOG-07: Kiểm tra chuyển hướng sau đăng nhập Admin vào admin.html và chặn User thường")
    void loginRedirectByRole() {
        // 1. User thường truy cập admin.html bị từ chối
        navigateTo("/login.html");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginExpectingRedirect("user01@laptopstore.vn", "User@1234", "index.html");

        navigateTo("/admin.html");
        AdminProductPage adminPage = new AdminProductPage(driver);
        assertTrue(adminPage.isAccessDeniedDisplayed());
        assertEquals("Bạn không có quyền truy cập trang quản trị.", adminPage.getAccessDeniedText());

        // 2. Đăng xuất và đăng nhập Admin -> chuyển hướng thẳng vào admin.html
        adminPage.logoutIfPresent();
        LoginPage reloginPage = new LoginPage(driver);
        reloginPage.loginExpectingRedirect("admin", "Admin@123", "admin.html");
        assertTrue(new AdminProductPage(driver).isAdminPanelDisplayed());
    }

    @Test
    @Tag("smoke")
    @DisplayName("LOG-08: Đăng xuất tài khoản thành công")
    void logoutSuccess() {
        navigateTo("/login.html");
        LoginPage page = new LoginPage(driver);
        page.loginExpectingRedirect("user01", "User@1234", "index.html");
        assertTrue(page.isUserLoggedIn());

        page.logoutIfPresent();

        assertAll(
                () -> assertTrue(page.getCurrentUrl().contains("login.html")),
                () -> assertFalse(page.isUserLoggedIn())
        );
    }
}
