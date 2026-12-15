package com.laptopstore.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object cho Trang đăng nhập (login.html).
 */
public class LoginPage extends BasePage {

    @FindBy(id = "login-identifier")
    private WebElement identifierInput;

    @FindBy(id = "login-password")
    private WebElement passwordInput;

    @FindBy(id = "btn-login")
    private WebElement loginButton;

    @FindBy(id = "login-alert")
    private WebElement alertBox;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String identifier, String password) {
        type(identifierInput, identifier);
        type(passwordInput, password);
        click(loginButton);
    }

    public void loginExpectingRedirect(String identifier, String password, String expectedUrlFragment) {
        login(identifier, password);
        wait.until(ExpectedConditions.urlContains(expectedUrlFragment));
    }

    public String getErrorMessage() {
        return getText(alertBox);
    }

    public boolean isErrorDisplayed() {
        waitForVisible(alertBox);
        String cls = alertBox.getAttribute("class");
        return cls != null && cls.contains("alert-error");
    }
}
