package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object cho Trang giỏ hàng (cart.html).
 */
public class CartPage extends BasePage {

    @FindBy(id = "cart-alert")
    private WebElement alertBox;

    @FindBy(id = "cart-empty")
    private WebElement emptyBox;

    @FindBy(id = "cart-total-amount")
    private WebElement totalAmountText;

    @FindBy(id = "btn-clear-cart")
    private WebElement clearCartButton;

    @FindBy(id = "btn-checkout")
    private WebElement checkoutButton;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isEmptyDisplayed() {
        return waitForVisible(emptyBox).isDisplayed();
    }

    public void increaseQuantity(String productId) {
        click(By.cssSelector("tr[data-product-id='" + productId + "'] .btn-qty-inc"));
    }

    public void decreaseQuantity(String productId) {
        click(By.cssSelector("tr[data-product-id='" + productId + "'] .btn-qty-dec"));
    }

    public void removeItem(String productId) {
        click(By.cssSelector("tr[data-product-id='" + productId + "'] .btn-remove-cart"));
    }

    public String getItemQuantity(String productId) {
        return waitForVisible(By.cssSelector("tr[data-product-id='" + productId + "'] .cart-qty-input"))
                .getAttribute("value");
    }

    public String getTotalAmountText() {
        return getText(totalAmountText);
    }

    public String getAlertMessage() {
        return getText(alertBox);
    }

    public void clearCart() {
        click(clearCartButton);
    }

    public void checkout() {
        click(checkoutButton);
    }

    public void proceedToCheckout() {
        click(checkoutButton);
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("checkout.html"));
    }
}
