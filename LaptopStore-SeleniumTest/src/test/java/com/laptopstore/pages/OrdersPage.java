package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object cho Trang đơn hàng của khách hàng (orders.html).
 */
public class OrdersPage extends BasePage {

    public OrdersPage(WebDriver driver) {
        super(driver);
    }

    public boolean isEmptyDisplayed() {
        return waitForVisible(By.id("orders-empty")).isDisplayed();
    }

    public int getOrderCount() {
        return driver.findElements(By.cssSelector("#my-orders-tbody tr[data-order-id]")).size();
    }

    public boolean hasOrder(String orderId) {
        return !driver.findElements(By.cssSelector("#my-orders-tbody tr[data-order-id='" + orderId + "']")).isEmpty();
    }

    public String getOrderRowText(String orderId) {
        return waitForVisible(By.cssSelector("#my-orders-tbody tr[data-order-id='" + orderId + "']")).getText();
    }

    public void openOrderDetailModal(String orderId) {
        click(By.cssSelector("#my-orders-tbody tr[data-order-id='" + orderId + "'] .btn-view-my-order"));
        waitForVisible(By.id("my-order-modal"));
    }

    public String getDetailModalText() {
        return getText(waitForVisible(By.id("my-order-modal-body")));
    }

    public void closeOrderDetailModal() {
        click(By.id("btn-close-my-order-modal"));
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated(By.id("my-order-modal")));
    }
}
