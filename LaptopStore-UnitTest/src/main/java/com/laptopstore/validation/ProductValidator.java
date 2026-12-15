package com.laptopstore.validation;

import com.laptopstore.model.Product;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Kiểm tra hợp lệ dữ liệu sản phẩm theo quy tắc BR-01 đến BR-06.
 */
public class ProductValidator {

    public static final int MAX_PRODUCTS = 8;
    public static final Set<String> SUPPORTED_BRANDS = Set.of(
            "ASUS", "Dell", "HP", "Lenovo", "Acer", "MSI", "MacBook"
    );
    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("^[A-Z0-9-]{3,20}$");

    public void validateForCreate(Product product, List<Product> existingProducts) {
        if (product == null) {
            throw new IllegalArgumentException("Thông tin sản phẩm không được null.");
        }
        if (existingProducts.size() >= MAX_PRODUCTS) {
            throw new IllegalStateException("Không thể thêm sản phẩm: Đã đạt giới hạn tối đa 8 sản phẩm.");
        }
        String normalizedId = normalizeAndValidateId(product.getId());
        boolean duplicate = existingProducts.stream()
                .anyMatch(p -> p.getId().equalsIgnoreCase(normalizedId));
        if (duplicate) {
            throw new IllegalArgumentException("Mã sản phẩm đã tồn tại.");
        }
        validateCommonFields(product);
    }

    public void validateForUpdate(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Thông tin sản phẩm không được null.");
        }
        normalizeAndValidateId(product.getId());
        validateCommonFields(product);
    }

    public String normalizeAndValidateId(String rawId) {
        if (rawId == null || rawId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống.");
        }
        String normalized = rawId.trim().toUpperCase();
        if (!PRODUCT_ID_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "Mã sản phẩm phải từ 3-20 ký tự, chỉ gồm chữ in hoa, số và dấu gạch ngang."
            );
        }
        return normalized;
    }

    private void validateCommonFields(Product product) {
        String name = product.getName() == null ? "" : product.getName().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }
        if (name.length() < 3 || name.length() > 120) {
            throw new IllegalArgumentException("Tên sản phẩm phải từ 3 đến 120 ký tự.");
        }

        String brand = product.getBrand() == null ? "" : product.getBrand().trim();
        if (!SUPPORTED_BRANDS.contains(brand)) {
            throw new IllegalArgumentException(
                    "Thương hiệu không hợp lệ. Vui lòng chọn thương hiệu được hỗ trợ."
            );
        }

        if (Double.isNaN(product.getPrice()) || product.getPrice() <= 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải lớn hơn 0.");
        }

        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm.");
        }
    }
}
