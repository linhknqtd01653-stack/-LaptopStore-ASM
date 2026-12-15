package com.laptopstore.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Lớp cơ sở Page Object Model chứa WebDriver, WebDriverWait và các thao tác tương tác an toàn.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    protected WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void scrollToCenter(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'nearest', behavior: 'instant'});",
                element
        );
    }

    protected void click(WebElement element) {
        WebElement clickable = wait.until(ExpectedConditions.elementToBeClickable(element));
        scrollToCenter(clickable);
        clickable.click();
    }

    protected void click(By locator) {
        WebElement clickable = wait.until(ExpectedConditions.elementToBeClickable(locator));
        scrollToCenter(clickable);
        clickable.click();
    }

    protected void type(WebElement element, String text) {
        WebElement visible = waitForVisible(element);
        visible.clear();
        if (text != null && !text.isEmpty()) {
            visible.sendKeys(text);
        }
    }

    protected void selectByValue(WebElement selectElement, String value) {
        WebElement visible = waitForVisible(selectElement);
        new Select(visible).selectByValue(value);
    }

    protected String getText(WebElement element) {
        return waitForVisible(element).getText().trim();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean isAlertVisible(By alertLocator) {
        try {
            WebElement el = waitForVisible(alertLocator);
            return el.isDisplayed() && !el.getText().trim().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public void logoutIfPresent() {
        By logoutBtn = By.id("btn-logout");
        wait.until(ExpectedConditions.elementToBeClickable(logoutBtn)).click();
        wait.until(ExpectedConditions.urlContains("login.html"));
        wait.until(d -> "complete".equals(
                ((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")));
        waitForVisible(By.id("login-form"));
    }

    public boolean isUserLoggedIn() {
        return !driver.findElements(By.id("nav-user-info")).isEmpty();
    }

    public String getLoggedInUserText() {
        return waitForVisible(By.id("nav-user-info")).getText().trim();
    }

    public int getCartBadgeCount() {
        String text = waitForVisible(By.id("cart-badge")).getText().trim();
        return Integer.parseInt(text);
    }

    public String getCurrentTheme() {
        Object attr = ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("return document.documentElement.getAttribute('data-theme');");
        return attr == null ? "light" : attr.toString();
    }

    public void toggleTheme() {
        click(By.id("btn-theme-toggle"));
    }

    public String waitForToastMessage() {
        wait.until(d -> d.findElements(By.cssSelector("#toast-container .toast.show .toast-message")).stream()
                .anyMatch(el -> !String.valueOf(el.getAttribute("textContent")).trim().isEmpty()));
        java.util.List<String> msgs = getVisibleToastMessages();
        return msgs.isEmpty() ? "" : msgs.get(msgs.size() - 1);
    }

    public java.util.List<String> getVisibleToastMessages() {
        return driver.findElements(By.cssSelector("#toast-container .toast .toast-message"))
                .stream()
                .map(el -> String.valueOf(el.getAttribute("textContent")).trim())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public boolean hasToastContaining(String expectedSubstring) {
        try {
            return wait.until(d -> d.findElements(By.cssSelector("#toast-container .toast .toast-message"))
                    .stream()
                    .map(el -> String.valueOf(el.getAttribute("textContent")).trim())
                    .anyMatch(m -> m.contains(expectedSubstring)));
        } catch (Exception e) {
            return false;
        }
    }

    public String getLatestToastTypeClass() {
        java.util.List<WebElement> toasts = driver.findElements(By.cssSelector("#toast-container .toast"));
        if (toasts.isEmpty()) return "";
        return String.valueOf(toasts.get(toasts.size() - 1).getAttribute("class"));
    }

    public void closeAllToasts() {
        for (WebElement btn : driver.findElements(By.cssSelector("#toast-container .toast-close"))) {
            if (btn.isDisplayed()) {
                btn.click();
            }
        }
    }
}
