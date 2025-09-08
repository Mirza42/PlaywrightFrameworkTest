package com.enterprise.automation.pages;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/**
 * Login Page Object for SauceDemo application
 */
public class LoginPage extends BasePage {
    
    // Locators
    private static final String USERNAME_INPUT = "[data-test='username']";
    private static final String PASSWORD_INPUT = "[data-test='password']";
    private static final String LOGIN_BUTTON = "[data-test='login-button']";
    private static final String ERROR_MESSAGE = "[data-test='error']";
    private static final String LOGIN_LOGO = ".login_logo";
    
    public LoginPage(Page page) {
        super(page);
    }
    
    @Step("Navigate to login page")
    public LoginPage navigateToLoginPage(String baseUrl) {
        page.navigate(baseUrl);
        waitForPageLoad();
        logger.info("Navigated to login page: {}", baseUrl);
        return this;
    }
    
    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        fill(USERNAME_INPUT, username);
        return this;
    }
    
    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        fill(PASSWORD_INPUT, password);
        return this;
    }
    
    @Step("Click login button")
    public InventoryPage clickLoginButton() {
        click(LOGIN_BUTTON);
        logger.info("Login button clicked");
        return new InventoryPage(page);
    }
    
    @Step("Perform login with credentials: {username}")
    public InventoryPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        return clickLoginButton();
    }
    
    @Step("Verify login page is displayed")
    public LoginPage verifyLoginPageDisplayed() {
        waitForElement(LOGIN_LOGO);
        if (!isVisible(LOGIN_LOGO)) {
            throw new AssertionError("Login page is not displayed - logo not visible");
        }
        logger.info("Login page verified successfully");
        return this;
    }
    
    @Step("Get error message")
    public String getErrorMessage() {
        if (isVisible(ERROR_MESSAGE)) {
            String errorText = getText(ERROR_MESSAGE);
            logger.info("Error message found: {}", errorText);
            return errorText;
        }
        return null;
    }
    
    @Step("Verify error message is displayed")
    public LoginPage verifyErrorMessageDisplayed() {
        if (!isVisible(ERROR_MESSAGE)) {
            throw new AssertionError("Error message is not displayed");
        }
        logger.info("Error message verified successfully");
        return this;
    }
    
    @Step("Verify specific error message: {expectedMessage}")
    public LoginPage verifyErrorMessage(String expectedMessage) {
        String actualMessage = getErrorMessage();
        if (actualMessage == null || !actualMessage.contains(expectedMessage)) {
            throw new AssertionError(String.format(
                "Error message mismatch. Expected to contain: '%s', Actual: '%s'", 
                expectedMessage, actualMessage));
        }
        logger.info("Error message verification successful");
        return this;
    }
}
