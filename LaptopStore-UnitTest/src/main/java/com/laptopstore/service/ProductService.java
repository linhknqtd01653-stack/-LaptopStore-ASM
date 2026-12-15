package com.laptopstore.service;

import com.laptopstore.model.Product;
import com.laptopstore.model.Role;
import com.laptopstore.validation.ProductValidator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Dịch vụ quản lý sản phẩm Laptop Store (CRUD, tìm kiếm, lọc, sắp xếp theo BR-01..BR-07, BR-13).
 */
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final ProductValidator validator;

    public ProductService() {
        this(new ProductValidator(), true);
    }

    public ProductService(ProductValidator validator, boolean seedDefault) {
        this.validator = validator;
        if (seedDefault) {
            seedDefaultProducts();
        }
    }

    public final void seedDefaultProducts() {
        products.clear();
        products.add(new Product("LP001", "ASUS ROG Strix G16", "ASUS", "assets/asus-rog.svg", 32990000,
                "Laptop gaming hiệu năng cao", "i7-13650HX | 16GB | 512GB | RTX 4060", 5));
        products.add(new Product("LP002", "Dell XPS 13 9340", "Dell", "assets/dell-xps.svg", 38990000,
                "Ultrabook cao cấp siêu mỏng nhẹ", "Ultra 7 155H | 16GB | 1TB | 13.4\" 3K", 4));
        products.add(new Product("LP003", "HP Spectre x360 14", "HP", "assets/hp-spectre.svg", 35490000,
                "Xoay gập 360 độ OLED 2.8K", "Ultra 7 155H | 16GB | 1TB | OLED", 3));
        products.add(new Product("LP004", "Lenovo ThinkPad X1 Carbon Gen 11", "Lenovo", "assets/lenovo-thinkpad.svg", 41990000,
                "Doanh nhân bền bỉ chuẩn quân đội", "i7-1365U | 16GB | 512GB", 6));
        products.add(new Product("LP005", "Acer Nitro V 15", "Acer", "assets/acer-nitro.svg", 21990000,
                "Gaming tầm trung quốc dân", "i5-13420H | 16GB | 512GB | RTX 4050", 8));
        products.add(new Product("LP006", "MSI Katana 15 B13V", "MSI", "assets/msi-katana.svg", 26490000,
                "Gaming tản nhiệt Cooler Boost 5", "i7-13620H | 16GB | 1TB | RTX 4060", 4));
        products.add(new Product("LP007", "MacBook Pro 14 M3", "MacBook", "assets/macbook-pro.svg", 44990000,
                "Chip Apple M3 pin 22 giờ", "Apple M3 | 16GB | 512GB | Liquid Retina XDR", 5));
    }

    private void requireAdmin(Role actorRole) {
        if (actorRole != Role.ADMIN) {
            throw new SecurityException("Bạn không có quyền truy cập trang quản trị.");
        }
    }

    public Product addProduct(Product product, Role actorRole) {
        requireAdmin(actorRole);
        validator.validateForCreate(product, products);
        Product normalized = new Product(
                product.getId().trim().toUpperCase(),
                product.getName().trim(),
                product.getBrand().trim(),
                product.getImage() == null || product.getImage().isBlank()
                        ? "assets/laptop-default.svg"
                        : product.getImage().trim(),
                product.getPrice(),
                product.getDescription() == null ? "" : product.getDescription().trim(),
                product.getSpecs() == null ? "" : product.getSpecs().trim(),
                product.getStock()
        );
        products.add(normalized);
        return normalized;
    }

    public Product updateProduct(Product updatedInput, Role actorRole) {
        requireAdmin(actorRole);
        validator.validateForUpdate(updatedInput);
        String targetId = updatedInput.getId().trim().toUpperCase();
        Product existing = findById(targetId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm cần cập nhật: " + targetId));

        existing.setName(updatedInput.getName().trim());
        existing.setBrand(updatedInput.getBrand().trim());
        existing.setPrice(updatedInput.getPrice());
        existing.setStock(updatedInput.getStock());
        if (updatedInput.getImage() != null && !updatedInput.getImage().isBlank()) {
            existing.setImage(updatedInput.getImage().trim());
        }
        if (updatedInput.getDescription() != null) {
            existing.setDescription(updatedInput.getDescription().trim());
        }
        if (updatedInput.getSpecs() != null) {
            existing.setSpecs(updatedInput.getSpecs().trim());
        }
        return existing;
    }

    public void deleteProduct(String productId, Role actorRole) {
        requireAdmin(actorRole);
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống.");
        }
        String targetId = productId.trim().toUpperCase();
        boolean removed = products.removeIf(p -> p.getId().equalsIgnoreCase(targetId));
        if (!removed) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm cần xóa: " + targetId);
        }
    }

    public Optional<Product> findById(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return Optional.empty();
        }
        String target = productId.trim().toUpperCase();
        return products.stream()
                .filter(p -> p.getId().equalsIgnoreCase(target))
                .findFirst();
    }

    public Product getByIdRequired(String productId) {
        return findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Sản phẩm không tồn tại: " + productId));
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public List<Product> searchAndFilter(String keyword, String brand, String sortOrder) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Product> result = products.stream()
                .filter(p -> kw.isEmpty()
                        || p.getName().toLowerCase().contains(kw)
                        || p.getId().toLowerCase().contains(kw)
                        || p.getBrand().toLowerCase().contains(kw))
                .filter(p -> brand == null || brand.isBlank() || "ALL".equalsIgnoreCase(brand)
                        || p.getBrand().equalsIgnoreCase(brand.trim()))
                .collect(Collectors.toCollection(ArrayList::new));

        if ("price_asc".equalsIgnoreCase(sortOrder)) {
            result.sort(Comparator.comparingDouble(Product::getPrice));
        } else if ("price_desc".equalsIgnoreCase(sortOrder)) {
            result.sort(Comparator.comparingDouble(Product::getPrice).reversed());
        }
        return result;
    }
}
