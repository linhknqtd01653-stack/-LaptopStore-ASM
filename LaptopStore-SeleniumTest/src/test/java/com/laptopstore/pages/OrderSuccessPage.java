package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object cho Trang xác nhận đơn hàng sau thanh toán (order-success.html).
 */
public class OrderSuccessPage extends BasePage {

    public OrderSuccessPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDeniedDisplayed() {
        return waitForVisible(By.id("order-success-denied")).isDisplayed();
    }

    public String getDeniedMessage() {
        return getText(waitForVisible(By.id("order-success-denied-msg")));
    }

    public boolean isSuccessCardDisplayed() {
        return waitForVisible(By.id("order-success-card")).isDisplayed();
    }

    public String getHeadingText() {
        return getText(waitForVisible(By.id("success-heading")));
    }

    public String getOrderIdText() {
        return getText(waitForVisible(By.id("so-order-id")));
    }

    public String getBadgesText() {
        return getText(waitForVisible(By.id("success-badges")));
    }

    public String getCustomerText() {
        return getText(waitForVisible(By.id("so-customer")));
    }

    public String getTotalText() {
        return getText(waitForVisible(By.id("so-total")));
    }
}
