package com.laptopstore.tests;

import com.laptopstore.base.BaseTest;
import com.laptopstore.pages.AdminProductPage;
import com.laptopstore.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium Test - Quản lý Sản phẩm Admin (CRUD)")
class AdminProductCrudTest extends BaseTest {

    private AdminProductPage adminPage;

    @BeforeEach
    void loginAsAdmin() {
        navigateTo("/login.html");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginExpectingRedirect("admin", "Admin@123", "admin.html");
        adminPage = new AdminProductPage(driver);
        assertTrue(adminPage.isAdminPanelDisplayed());
    }

    @Test
    @Tag("smoke")
    @DisplayName("CRUD-01: Hiển thị danh sách 7 sản phẩm mặc định")
    void displayProductList() {
        assertAll(
                () -> assertEquals(7, adminPage.getTableRowCount()),
                () -> assertEquals("7 / 8", adminPage.getProductCountBadge()),
                () -> assertTrue(adminPage.hasProductRow("LP001")),
                () -> assertTrue(adminPage.hasProductRow("LP007"))
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("CRUD-02: Thêm laptop thứ 8 hợp lệ thành công")
    void addProductSuccess() {
        adminPage.addProduct("LP008", "ASUS Zenbook 14 OLED", "ASUS", "28990000", "6");

        assertAll(
                () -> assertTrue(adminPage.isSuccessAlert()),
                () -> assertEquals("Thêm sản phẩm thành công.", adminPage.getAlertMessage()),
                () -> assertEquals(8, adminPage.getTableRowCount()),
                () -> assertEquals("8 / 8", adminPage.getProductCountBadge()),
                () -> assertTrue(adminPage.hasProductRow("LP008"))
        );
    }

    @Test
    @DisplayName("CRUD-03: Thêm sản phẩm bị trùng mã LP001")
    void addProductDuplicateCode() {
        adminPage.addProduct("LP001", "ASUS Duplicate", "ASUS", "25000000", "3");

        assertAll(
                () -> assertTrue(adminPage.isErrorAlert()),
                () -> assertEquals("Mã sản phẩm đã tồn tại.", adminPage.getAlertMessage()),
                () -> assertEquals(7, adminPage.getTableRowCount())
        );
    }

    @Test
    @DisplayName("CRUD-04: Thêm sản phẩm thiếu tên laptop")
    void addProductEmptyName() {
        adminPage.addProduct("LP008", "", "Dell", "22000000", "4");

        assertAll(
                () -> assertTrue(adminPage.isErrorAlert()),
                () -> assertEquals("Tên sản phẩm không được để trống.", adminPage.getAlertMessage()),
                () -> assertEquals(7, adminPage.getTableRowCount())
        );
    }

    @Test
    @DisplayName("CRUD-05: Thêm sản phẩm có giá bán bằng 0")
    void addProductZeroPrice() {
        adminPage.addProduct("LP008", "Dell Inspiron 15", "Dell", "0", "4");

        assertAll(
                () -> assertTrue(adminPage.isErrorAlert()),
                () -> assertEquals("Giá sản phẩm phải lớn hơn 0.", adminPage.getAlertMessage()),
                () -> assertEquals(7, adminPage.getTableRowCount())
        );
    }

    @Test
    @DisplayName("CRUD-06: Thêm sản phẩm vượt quá giới hạn 8 sản phẩm bị từ chối")
    void addProductExceedingMaxEightLimit() {
        adminPage.addProduct("LP008", "ASUS Vivobook 15", "ASUS", "18990000", "5");
        assertEquals("8 / 8", adminPage.getProductCountBadge());

        adminPage.addProduct("LP009", "HP Pavilion 15", "HP", "19500000", "4");

        assertAll(
                () -> assertTrue(adminPage.isErrorAlert()),
                () -> assertEquals("Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.",
                        adminPage.getAlertMessage()),
                () -> assertEquals(8, adminPage.getTableRowCount()),
                () -> assertFalse(adminPage.hasProductRow("LP009"))
        );
    }

    @Test
    @DisplayName("CRUD-07: Chỉnh sửa thông tin laptop thành công")
    void editProductSuccess() {
        adminPage.startEditProduct("LP002");
        adminPage.updateProductDetails("Dell XPS 13 9340 Pro", "Dell", "40990000", "9");

        assertAll(
                () -> assertTrue(adminPage.isSuccessAlert()),
                () -> assertEquals("Cập nhật sản phẩm thành công.", adminPage.getAlertMessage()),
                () -> assertTrue(adminPage.getRowText("LP002").contains("Dell XPS 13 9340 Pro"))
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("CRUD-08: Xóa laptop thành công")
    void deleteProductSuccess() {
        adminPage.deleteProduct("LP003");

        assertAll(
                () -> assertTrue(adminPage.isSuccessAlert()),
                () -> assertEquals("Xóa sản phẩm thành công.", adminPage.getAlertMessage()),
                () -> assertEquals(6, adminPage.getTableRowCount()),
                () -> assertFalse(adminPage.hasProductRow("LP003"))
        );
    }

    @Test
    @DisplayName("CRUD-09: Tìm kiếm laptop trong bảng quản lý")
    void searchProductInAdmin() {
        adminPage.search("MacBook");

        assertAll(
                () -> assertEquals(1, adminPage.getTableRowCount()),
                () -> assertTrue(adminPage.hasProductRow("LP007"))
        );
    }

    @Test
    @DisplayName("CRUD-10: Kiểm tra dữ liệu vẫn được lưu bền vững sau khi chỉnh sửa và tải lại trang")
    void verifyPersistedDataAfterEditAndReload() {
        adminPage.startEditProduct("LP005");
        adminPage.updateProductDetails("Acer Nitro V 15 Special", "Acer", "23500000", "12");
        assertTrue(adminPage.isSuccessAlert());

        driver.navigate().refresh();
        assertTrue(adminPage.isAdminPanelDisplayed());
        String rowText = adminPage.getRowText("LP005");

        assertAll(
                () -> assertTrue(rowText.contains("Acer Nitro V 15 Special")),
                () -> assertTrue(rowText.contains("23.500.000")),
                () -> assertTrue(rowText.contains("12"))
        );
    }
}
