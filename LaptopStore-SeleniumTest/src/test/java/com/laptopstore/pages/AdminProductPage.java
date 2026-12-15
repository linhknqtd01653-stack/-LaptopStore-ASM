package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object cho Trang quản lý sản phẩm Admin CRUD (admin.html).
 */
public class AdminProductPage extends BasePage {

    @FindBy(id = "admin-access-denied")
    private WebElement accessDeniedPanel;

    @FindBy(id = "access-denied-message")
    private WebElement accessDeniedMessage;

    @FindBy(id = "admin-panel")
    private WebElement adminPanel;

    @FindBy(id = "admin-product-count")
    private WebElement productCountText;

    @FindBy(id = "admin-alert")
    private WebElement alertBox;

    @FindBy(id = "prod-id")
    private WebElement idInput;

    @FindBy(id = "prod-name")
    private WebElement nameInput;

    @FindBy(id = "prod-brand")
    private WebElement brandSelect;

    @FindBy(id = "prod-price")
    private WebElement priceInput;

    @FindBy(id = "prod-stock")
    private WebElement stockInput;

    @FindBy(id = "prod-specs")
    private WebElement specsInput;

    @FindBy(id = "prod-desc")
    private WebElement descInput;

    @FindBy(id = "btn-save-product")
    private WebElement saveButton;

    @FindBy(id = "btn-cancel-edit")
    private WebElement cancelEditButton;

    @FindBy(id = "btn-reset-data")
    private WebElement resetDataButton;

    @FindBy(id = "admin-search-input")
    private WebElement searchInput;

    @FindBy(id = "admin-brand-filter")
    private WebElement adminBrandFilter;

    @FindBy(id = "admin-total-value")
    private WebElement totalValueText;

    @FindBy(id = "delete-modal")
    private WebElement deleteModal;

    @FindBy(id = "btn-confirm-delete")
    private WebElement confirmDeleteButton;

    public AdminProductPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAccessDeniedDisplayed() {
        return waitForVisible(accessDeniedPanel).isDisplayed();
    }

    public String getAccessDeniedText() {
        return getText(accessDeniedMessage);
    }

    public boolean isAdminPanelDisplayed() {
        return waitForVisible(adminPanel).isDisplayed();
    }

    public String getProductCountBadge() {
        return getText(productCountText);
    }

    public void fillProductForm(String id, String name, String brand, String price, String stock,
                                String specs, String desc) {
        if (!Boolean.parseBoolean(String.valueOf(idInput.getDomProperty("readOnly")))) {
            type(idInput, id);
        }
        type(nameInput, name);
        selectByValue(brandSelect, brand);
        type(priceInput, price);
        type(stockInput, stock);
        type(specsInput, specs);
        type(descInput, desc);
    }

    public void addProduct(String id, String name, String brand, String price, String stock) {
        fillProductForm(id, name, brand, price, stock, "Core i7 | 16GB | 512GB", "Laptop chính hãng");
        click(saveButton);
    }

    public void startEditProduct(String productId) {
        click(By.cssSelector("tr[data-product-id='" + productId + "'] .btn-edit"));
        wait.until(ExpectedConditions.visibilityOf(cancelEditButton));
    }

    public void updateProductDetails(String name, String brand, String price, String stock) {
        type(nameInput, name);
        selectByValue(brandSelect, brand);
        type(priceInput, price);
        type(stockInput, stock);
        click(saveButton);
    }

    public void deleteProduct(String productId) {
        click(By.cssSelector("tr[data-product-id='" + productId + "'] .btn-delete"));
        wait.until(ExpectedConditions.visibilityOf(deleteModal));
        click(confirmDeleteButton);
        wait.until(ExpectedConditions.invisibilityOf(deleteModal));
    }

    public void search(String keyword) {
        type(searchInput, keyword);
    }

    public void filterByBrand(String brand) {
        selectByValue(adminBrandFilter, brand);
    }

    public String getTotalValueText() {
        return getText(totalValueText);
    }

    public int getTableRowCount() {
        List<WebElement> rows = driver.findElements(By.cssSelector("#admin-product-tbody tr[data-product-id]"));
        return rows.size();
    }

    public boolean hasProductRow(String productId) {
        return !driver.findElements(By.cssSelector("#admin-product-tbody tr[data-product-id='" + productId + "']")).isEmpty();
    }

    public String getRowText(String productId) {
        return waitForVisible(By.cssSelector("#admin-product-tbody tr[data-product-id='" + productId + "']")).getText();
    }

    public String getAlertMessage() {
        return getText(alertBox);
    }

    public boolean isSuccessAlert() {
        waitForVisible(alertBox);
        String cls = alertBox.getAttribute("class");
        return cls != null && cls.contains("alert-success");
    }

    public boolean isErrorAlert() {
        waitForVisible(alertBox);
        String cls = alertBox.getAttribute("class");
        return cls != null && cls.contains("alert-error");
    }

    public void resetDemoData() {
        click(resetDataButton);
    }

    // ============================
    // Quản lý đơn hàng (Orders Tab)
    // ============================
    public void switchToOrdersTab() {
        click(By.id("tab-btn-orders"));
        waitForVisible(By.id("admin-orders-tab"));
    }

    public void switchToProductsTab() {
        click(By.id("tab-btn-products"));
        waitForVisible(By.id("admin-products-tab"));
    }

    public void searchOrders(String keyword) {
        type(waitForVisible(By.id("admin-order-search")), keyword);
    }

    public int getOrderRowCount() {
        return driver.findElements(By.cssSelector("#admin-orders-tbody tr[data-order-id]")).size();
    }

    public String getOrderRowText(String orderId) {
        return waitForVisible(By.cssSelector("#admin-orders-tbody tr[data-order-id='" + orderId + "']")).getText();
    }

    public String getOrderPaidStatText() {
        return getText(waitForVisible(By.id("order-stat-paid")));
    }

    public String getOrderRevenueStatText() {
        return getText(waitForVisible(By.id("order-stat-revenue")));
    }

    public boolean hasManualPaymentConfirmButtonInModal() {
        return !driver.findElements(By.id("btn-confirm-payment-demo")).isEmpty();
    }

    public void openOrderDetail(String orderId) {
        click(By.cssSelector("#admin-orders-tbody tr[data-order-id='" + orderId + "'] .btn-view-order"));
        waitForVisible(By.id("admin-order-modal"));
        waitForVisible(By.id("admin-order-modal-body"));
    }

    public void updateOrderStatus(String statusValue, String note) {
        selectByValue(waitForVisible(By.id("modal-order-status-select")), statusValue);
        if (note != null) {
            type(waitForVisible(By.id("modal-status-note")), note);
        }
        click(By.id("btn-update-order-status"));
    }

    public void cancelOrder(String reason) {
        type(waitForVisible(By.id("modal-cancel-reason")), reason);
        click(By.id("btn-admin-cancel-order"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("btn-admin-cancel-order")));
    }

    public void closeOrderModal() {
        click(By.id("btn-close-admin-order-modal"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("admin-order-modal")));
    }
}
