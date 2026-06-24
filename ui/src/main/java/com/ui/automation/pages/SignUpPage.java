package com.ui.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SignUpPage extends BasePage {

    private static final By USERNAME_FIELD   = By.xpath("//input[@data-test='username']");
    private static final By PASSWORD_FIELD   = By.xpath("//input[@data-test='password']");
    private static final By SIGNUP_BUTTON    = By.xpath("//input[@data-test='login-button']");
    private static final By ERROR_MESSAGE    = By.xpath("//h3[@data-test='error']");

    public SignUpPage(WebDriver driver) {
        super(driver);
    }

    public void enterUsername(String username) {
        type(USERNAME_FIELD, username);
    }

    public void enterPassword(String password) {
        type(PASSWORD_FIELD, password);
    }

    public void clickSignUp() {
        click(SIGNUP_BUTTON);
    }

    public void signUp(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickSignUp();
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public String getCurrentUrl() {
        return super.getCurrentUrl();
    }
}