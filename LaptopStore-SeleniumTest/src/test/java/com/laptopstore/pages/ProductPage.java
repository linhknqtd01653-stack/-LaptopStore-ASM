package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object cho Trang danh sách sản phẩm (products.html).
 */
public class ProductPage extends BasePage {

    @FindBy(id = "search-input")
    private WebElement searchInput;

    @FindBy(id = "brand-filter")
    private WebElement brandFilterSelect;

    @FindBy(id = "sort-select")
    private WebElement sortSelect;

    @FindBy(id = "btn-reset-filter")
    private WebElement resetFilterButton;

    @FindBy(id = "product-count-info")
    private WebElement countInfoText;

    @FindBy(id = "products-alert")
    private WebElement alertBox;

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void searchByName(String keyword) {
        type(searchInput, keyword);
    }

    public void filterByBrand(String brand) {
        selectByValue(brandFilterSelect, brand);
    }

    public void sortBy(String sortValue) {
        selectByValue(sortSelect, sortValue);
    }

    public void resetFilters() {
        click(resetFilterButton);
    }

    public int getDisplayedProductCount() {
        waitForVisible(By.id("product-grid"));
        return driver.findElements(By.cssSelector("#product-grid .product-card")).size();
    }

    public List<String> getDisplayedProductIds() {
        return driver.findElements(By.cssSelector("#product-grid .product-card"))
                .stream()
                .map(el -> el.getAttribute("data-product-id"))
                .toList();
    }

    public void addToCart(String productId) {
        click(By.cssSelector("#product-grid .btn-add-cart[data-id='" + productId + "']"));
        wait.until(ExpectedConditions.visibilityOf(alertBox));
    }

    public String getCountInfo() {
        return getText(countInfoText);
    }

    public String getAlertMessage() {
        return getText(alertBox);
    }
}
