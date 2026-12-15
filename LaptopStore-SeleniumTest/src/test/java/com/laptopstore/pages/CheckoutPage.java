package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object cho Trang xác nhận đơn hàng & Thanh toán DEMO (checkout.html).
 */
public class CheckoutPage extends BasePage {

    @FindBy(id = "checkout-name")
    private WebElement nameInput;

    @FindBy(id = "checkout-phone")
    private WebElement phoneInput;

    @FindBy(id = "checkout-address")
    private WebElement addressInput;

    @FindBy(id = "checkout-note")
    private WebElement noteInput;

    @FindBy(id = "btn-place-order")
    private WebElement placeOrderButton;

    @FindBy(id = "checkout-alert")
    private WebElement alertBox;

    @FindBy(id = "qr-payment-panel")
    private WebElement qrPaymentPanel;

    @FindBy(id = "qr-order-id")
    private WebElement qrOrderIdText;

    @FindBy(id = "qr-amount")
    private WebElement qrAmountText;

    @FindBy(id = "qr-token-code")
    private WebElement qrTokenCodeText;

    @FindBy(id = "btn-confirm-paid-demo")
    private WebElement confirmPaidDemoButton;

    @FindBy(id = "btn-regenerate-qr")
    private WebElement regenerateQrButton;

    @FindBy(id = "btn-cancel-payment")
    private WebElement cancelPaymentButton;

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public boolean isFormDisplayed() {
        return waitForVisible(By.id("checkout-form-section")).isDisplayed();
    }

    public void fillCustomerInfo(String name, String phone, String address, String note) {
        type(nameInput, name);
        type(phoneInput, phone);
        type(addressInput, address);
        if (note != null) {
            type(noteInput, note);
        }
    }

    public void selectPaymentMethod(String methodValue) {
        String id = "COD".equalsIgnoreCase(methodValue) ? "pm-cod" : "pm-vietqr";
        click(By.cssSelector("label[for='" + id + "']"));
    }

    public void submitOrder() {
        click(placeOrderButton);
    }

    public String getAlertMessage() {
        return getText(alertBox);
    }

    public boolean isQrPanelDisplayed() {
        return waitForVisible(qrPaymentPanel).isDisplayed();
    }

    public String getQrOrderId() {
        return getText(qrOrderIdText);
    }

    public String getQrAmount() {
        return getText(qrAmountText);
    }

    public String getQrTokenCode() {
        return getText(qrTokenCodeText);
    }

    public boolean isDemoQrSvgDisplayed() {
        return waitForVisible(By.id("demo-qr-svg")).isDisplayed();
    }

    public String getDemoQrSvgMarkup() {
        WebElement svg = waitForVisible(By.id("demo-qr-svg"));
        return String.valueOf(svg.getAttribute("outerHTML"));
    }

    public String getQrItemsText() {
        return getText(waitForVisible(By.id("qr-items-tbody")));
    }

    public String getQrDemoBannerText() {
        return getText(waitForVisible(By.id("qr-demo-banner")));
    }

    public void regenerateDemoQr() {
        String prevToken = getQrTokenCode();
        click(regenerateQrButton);
        wait.until(d -> !prevToken.equals(getQrTokenCode()));
    }

    public void openConfirmPaidModal() {
        click(confirmPaidDemoButton);
        waitForVisible(By.id("confirm-paid-modal"));
    }

    public void cancelConfirmPaidModal() {
        click(By.id("btn-modal-cancel-paid"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("confirm-paid-modal")));
    }

    public void confirmPaidDemoAndRedirect() {
        openConfirmPaidModal();
        click(By.id("btn-modal-confirm-paid"));
        wait.until(ExpectedConditions.urlContains("order-success.html"));
    }

    public void clickCancelPayment() {
        click(cancelPaymentButton);
        wait.until(ExpectedConditions.attributeToBe(cancelPaymentButton, "disabled", "true"));
    }

    public String getQrBadgesText() {
        return getText(waitForVisible(By.id("qr-order-badges")));
    }
}
