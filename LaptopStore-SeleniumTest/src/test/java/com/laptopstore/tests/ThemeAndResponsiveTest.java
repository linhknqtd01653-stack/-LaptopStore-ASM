package com.laptopstore.tests;

import com.laptopstore.base.BaseTest;
import com.laptopstore.pages.AdminProductPage;
import com.laptopstore.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Light/Dark Mode, Ảnh thực tế, Responsive & Admin Dashboard")
class ThemeAndResponsiveTest extends BaseTest {

    private static final List<String> ALL_PAGES = List.of(
            "/index.html",
            "/products.html",
            "/product-detail.html?id=LP001",
            "/login.html",
            "/register.html",
            "/cart.html",
            "/checkout.html",
            "/orders.html",
            "/admin.html"
    );

    @Test
    @Tag("smoke")
    @DisplayName("UI-01: Chuyển đổi Light/Dark Mode và giữ nguyên qua tải lại & chuyển trang")
    void themeToggleShouldPersistAcrossPagesAndReload() {
        navigateTo("/index.html");
        LoginPage page = new LoginPage(driver);

        assertEquals("light", page.getCurrentTheme(), "Mặc định phải là Light Mode");

        page.toggleTheme();
        assertEquals("dark", page.getCurrentTheme(), "Sau khi bấm toggle phải chuyển sang Dark Mode");

        driver.navigate().refresh();
        assertEquals("dark", page.getCurrentTheme(), "Tải lại trang vẫn phải giữ Dark Mode");

        for (String path : ALL_PAGES) {
            navigateTo(path);
            assertEquals("dark", page.getCurrentTheme(), "Trang " + path + " phải giữ Dark Mode");
        }

        page.toggleTheme();
        assertEquals("light", page.getCurrentTheme(), "Bấm lần nữa phải quay lại Light Mode");

        driver.navigate().refresh();
        assertEquals("light", page.getCurrentTheme(), "Tải lại trang vẫn phải giữ Light Mode");
    }

    @Test
    @DisplayName("UI-02: Toàn bộ hình ảnh sản phẩm và banner tải thành công không lỗi")
    void allImagesShouldLoadWithoutBrokenLinks() {
        for (String path : List.of("/index.html", "/products.html", "/product-detail.html?id=LP001")) {
            navigateTo(path);
            Long brokenCount = (Long) ((JavascriptExecutor) driver).executeScript(
                    "return Array.from(document.querySelectorAll('img')).filter(img => !img.complete || img.naturalWidth === 0).length;"
            );
            assertEquals(0L, brokenCount, "Phát hiện ảnh bị lỗi trên trang " + path);
        }
    }

    @Test
    @DisplayName("UI-03: Kiểm tra giao diện responsive không tràn ngang trên Desktop, Tablet và Mobile")
    void responsiveLayoutsShouldHaveNoHorizontalOverflow() {
        List<Dimension> viewports = List.of(
                new Dimension(1440, 900),
                new Dimension(768, 1024),
                new Dimension(375, 812)
        );
        for (Dimension size : viewports) {
            driver.manage().window().setSize(size);
            for (String path : List.of("/index.html", "/products.html", "/product-detail.html?id=LP001", "/login.html", "/cart.html", "/checkout.html", "/orders.html")) {
                navigateTo(path);
                Boolean fits = (Boolean) ((JavascriptExecutor) driver).executeScript(
                        "return document.documentElement.scrollWidth <= document.documentElement.clientWidth;"
                );
                assertTrue(fits, "Trang " + path + " bị tràn ngang ở kích thước " + size);
            }
        }
    }

    @Test
    @DisplayName("UI-04: Trang Admin hiển thị tổng giá trị tồn kho và lọc theo thương hiệu")
    void adminDashboardAndBrandFilterShouldWork() {
        navigateTo("/login.html");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginExpectingRedirect("admin", "Admin@123", "admin.html");

        AdminProductPage adminPage = new AdminProductPage(driver);
        assertTrue(adminPage.isAdminPanelDisplayed());
        assertFalse(adminPage.getTotalValueText().equals("0 ₫"));

        adminPage.filterByBrand("Dell");
        assertEquals(1, adminPage.getTableRowCount());
        assertTrue(adminPage.hasProductRow("LP002"));
    }
}
