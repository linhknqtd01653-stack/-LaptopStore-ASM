package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object cho Trang chủ (index.html).
 */
public class HomePage extends BasePage {

    @FindBy(id = "home-search-input")
    private WebElement searchInput;

    @FindBy(id = "btn-home-search")
    private WebElement searchButton;

    @FindBy(id = "featured-products")
    private WebElement featuredContainer;

    @FindBy(id = "home-alert")
    private WebElement alertBox;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void searchProduct(String keyword) {
        type(searchInput, keyword);
        click(searchButton);
    }

    public int getFeaturedProductCount() {
        waitForVisible(featuredContainer);
        List<WebElement> cards = driver.findElements(By.cssSelector("#featured-products .product-card"));
        return cards.size();
    }

    public void addProductToCart(String productId) {
        By addBtn = By.cssSelector("#featured-products .btn-add-cart[data-id='" + productId + "']");
        click(addBtn);
        wait.until(ExpectedConditions.visibilityOf(alertBox));
    }

    public String getAlertMessage() {
        return getText(alertBox);
    }
}
