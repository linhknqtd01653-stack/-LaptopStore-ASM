package com.laptopstore.validation;

import com.laptopstore.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test - ProductValidator (BVA & EP)")
class ProductValidatorTest {

    private ProductValidator validator;
    private List<Product> existingProducts;

    @BeforeEach
    void setUp() {
        validator = new ProductValidator();
        existingProducts = new ArrayList<>();
        existingProducts.add(new Product("LP001", "ASUS ROG Strix", "ASUS", 30000000, 5));
    }

    @Test
    @Tag("smoke")
    @DisplayName("UTC-PV-01: Hợp lệ biên dưới (giá = 1, tồn kho = 0, tên 3 ký tự)")
    void validateForCreate_boundaryValid_shouldPass() {
        Product p = new Product("LP9", "Mac", "ASUS", 1.0, 0);
        assertDoesNotThrow(() -> validator.validateForCreate(p, existingProducts));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, -500000.0})
    @DisplayName("UTC-PV-02: Giá <= 0 (biên 0 và âm) phải ném IllegalArgumentException")
    void validateForCreate_nonPositivePrice_shouldThrow(double invalidPrice) {
        Product p = new Product("LP002", "Dell XPS 13", "Dell", invalidPrice, 3);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(p, existingProducts));
        assertEquals("Giá sản phẩm phải lớn hơn 0.", ex.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -10})
    @DisplayName("UTC-PV-03: Tồn kho âm (biên -1) phải ném IllegalArgumentException")
    void validateForCreate_negativeStock_shouldThrow(int invalidStock) {
        Product p = new Product("LP002", "Dell XPS 13", "Dell", 25000000, invalidStock);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(p, existingProducts));
        assertEquals("Số lượng tồn kho không được âm.", ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "AB"})
    @DisplayName("UTC-PV-04: Tên sản phẩm trống hoặc dưới 3 ký tự phải ném lỗi")
    void validateForCreate_invalidName_shouldThrow(String invalidName) {
        Product p = new Product("LP002", invalidName, "Dell", 25000000, 5);
        assertThrows(IllegalArgumentException.class, () -> validator.validateForCreate(p, existingProducts));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Samsung", "LG", ""})
    @DisplayName("UTC-PV-05: Thương hiệu ngoài danh sách hỗ trợ phải ném lỗi")
    void validateForCreate_unsupportedBrand_shouldThrow(String invalidBrand) {
        Product p = new Product("LP002", "Laptop Test", invalidBrand, 20000000, 2);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(p, existingProducts));
        assertEquals("Thương hiệu không hợp lệ. Vui lòng chọn thương hiệu được hỗ trợ.", ex.getMessage());
    }

    @Test
    @DisplayName("UTC-PV-06: Đạt giới hạn 8 sản phẩm khi thêm mới phải ném IllegalStateException")
    void validateForCreate_exceedMaxEightProducts_shouldThrow() {
        List<Product> eightProducts = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            eightProducts.add(new Product("LP00" + i, "Laptop " + i, "ASUS", 15000000, 2));
        }
        Product ninth = new Product("LP009", "Laptop Thứ 9", "Dell", 20000000, 3);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> validator.validateForCreate(ninth, eightProducts));
        assertEquals("Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.", ex.getMessage());
    }
}
