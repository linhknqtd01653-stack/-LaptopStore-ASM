package com.laptopstore.model;

import java.util.Objects;

/**
 * Thực thể Laptop trong kho hàng (tối đa 8 sản phẩm theo BR-01).
 */
public class Product {
    private String id;
    private String name;
    private String brand;
    private String image;
    private double price;
    private String description;
    private String specs;
    private int stock;

    public Product() {
    }

    public Product(String id, String name, String brand, double price, int stock) {
        this(id, name, brand, "assets/laptop-default.svg", price, "", "", stock);
    }

    public Product(String id, String name, String brand, String image, double price,
                   String description, String specs, int stock) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.image = image;
        this.price = price;
        this.description = description;
        this.specs = specs;
        this.stock = stock;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSpecs() {
        return specs;
    }

    public void setSpecs(String specs) {
        this.specs = specs;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
