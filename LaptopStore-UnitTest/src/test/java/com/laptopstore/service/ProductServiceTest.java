package com.laptopstore.service;

import com.laptopstore.model.Product;
import com.laptopstore.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - ProductService")
class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(); // 7 sản phẩm seed (LP001..LP007)
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-PS-01: Thêm sản phẩm thứ 8 hợp lệ bởi Admin thành công")
    void addProduct_validEighthProductByAdmin_shouldSucceed() {
        Product p8 = new Product("lp008", "ASUS Zenbook 14 OLED", "ASUS", 28990000, 7);
        Product saved = productService.addProduct(p8, Role.ADMIN);

        assertAll(
                () -> assertEquals("LP008", saved.getId()),
                () -> assertEquals(8, productService.getAllProducts().size()),
                () -> assertTrue(productService.findById("LP008").isPresent())
        );
    }

    @Test
    @DisplayName("UTC-PS-02: Thêm sản phẩm trùng mã (LP001) phải ném IllegalArgumentException")
    void addProduct_duplicateId_shouldThrow() {
        Product duplicate = new Product("LP001", "ASUS Duplicate", "ASUS", 25000000, 5);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productService.addProduct(duplicate, Role.ADMIN));
        assertEquals("Mã sản phẩm đã tồn tại.", ex.getMessage());
    }

    @Test
    @DisplayName("UTC-PS-03: Thêm sản phẩm khi đã đủ 8 sản phẩm phải bị chặn")
    void addProduct_whenAlready8Products_shouldThrow() {
        productService.addProduct(new Product("LP008", "Dell Inspiron 15", "Dell", 19000000, 3), Role.ADMIN);
        Product ninth = new Product("LP009", "HP Envy 13", "HP", 24000000, 2);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> productService.addProduct(ninth, Role.ADMIN));
        assertEquals("Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.", ex.getMessage());
    }

    @Test
    @DisplayName("UTC-PS-04: User thường không được phép thêm/sửa/xóa sản phẩm")
    void crudProduct_byNonAdmin_shouldThrowSecurityException() {
        Product p = new Product("LP008", "Dell Latitude", "Dell", 21000000, 3);
        assertAll(
                () -> assertThrows(SecurityException.class, () -> productService.addProduct(p, Role.USER)),
                () -> assertThrows(SecurityException.class, () -> productService.updateProduct(p, Role.USER)),
                () -> assertThrows(SecurityException.class, () -> productService.deleteProduct("LP001", Role.USER))
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-PS-05: Cập nhật thông tin sản phẩm thành công")
    void updateProduct_valid_shouldUpdateFields() {
        Product updated = new Product("LP002", "Dell XPS 13 9340 Updated", "Dell", 39990000, 10);
        Product result = productService.updateProduct(updated, Role.ADMIN);

        assertAll(
                () -> assertEquals("Dell XPS 13 9340 Updated", result.getName()),
                () -> assertEquals(39990000, result.getPrice()),
                () -> assertEquals(10, result.getStock())
        );
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-PS-06: Xóa sản phẩm tồn tại làm giảm danh sách còn 6")
    void deleteProduct_existing_shouldRemoveProduct() {
        productService.deleteProduct("LP003", Role.ADMIN);
        assertAll(
                () -> assertEquals(6, productService.getAllProducts().size()),
                () -> assertTrue(productService.findById("LP003").isEmpty())
        );
    }

    @Test
    @DisplayName("UTC-PS-07: Tìm sản phẩm không tồn tại ném NoSuchElementException")
    void getByIdRequired_notFound_shouldThrow() {
        assertThrows(NoSuchElementException.class, () -> productService.getByIdRequired("LP999"));
    }

    @Test
    @DisplayName("UTC-PS-08: Tìm kiếm, lọc thương hiệu và sắp xếp giá giảm dần")
    void searchAndFilter_brandAndSortDesc_shouldReturnMatchedSorted() {
        productService.addProduct(new Product("LP008", "ASUS TUF Gaming F15", "ASUS", 24000000, 5), Role.ADMIN);
        List<Product> asusList = productService.searchAndFilter("", "ASUS", "price_desc");

        assertAll(
                () -> assertEquals(2, asusList.size()),
                () -> assertEquals("LP001", asusList.get(0).getId()),
                () -> assertEquals("LP008", asusList.get(1).getId())
        );
    }
}
