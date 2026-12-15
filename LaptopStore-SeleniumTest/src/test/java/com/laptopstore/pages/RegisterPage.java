package com.laptopstore.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object cho Trang đăng ký tài khoản (register.html).
 */
public class RegisterPage extends BasePage {

    @FindBy(id = "reg-fullname")
    private WebElement fullNameInput;

    @FindBy(id = "reg-email")
    private WebElement emailInput;

    @FindBy(id = "reg-username")
    private WebElement usernameInput;

    @FindBy(id = "reg-password")
    private WebElement passwordInput;

    @FindBy(id = "reg-confirm-password")
    private WebElement confirmPasswordInput;

    @FindBy(id = "btn-register")
    private WebElement registerButton;

    @FindBy(id = "register-alert")
    private WebElement alertBox;

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void register(String fullName, String email, String username,
                         String password, String confirmPassword) {
        type(fullNameInput, fullName);
        type(emailInput, email);
        type(usernameInput, username);
        type(passwordInput, password);
        type(confirmPasswordInput, confirmPassword);
        click(registerButton);
    }

    public String getAlertMessage() {
        return getText(alertBox);
    }

    public boolean isSuccessAlert() {
        waitForVisible(alertBox);
        String classes = alertBox.getAttribute("class");
        return classes != null && classes.contains("alert-success");
    }

    public boolean isErrorAlert() {
        waitForVisible(alertBox);
        String classes = alertBox.getAttribute("class");
        return classes != null && classes.contains("alert-error");
    }
}
