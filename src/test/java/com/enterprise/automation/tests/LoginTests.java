package com.enterprise.automation.tests;

import com.enterprise.automation.core.BaseTest;
import com.enterprise.automation.pages.LoginPage;
import com.enterprise.automation.pages.InventoryPage;
import io.qameta.allure.*;
import org.testng.annotations.Test;

/**
 * Login functionality test scenarios for SauceDemo application
 */
@Epic("Authentication")
@Feature("User Login")
public class LoginTests extends BaseTest {
    
    @Test(priority = 1, description = "Verify successful login with valid credentials")
    @Story("Valid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates that a user can successfully log into the application using valid credentials")
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage(getPage());
        
        loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .verifyLoginPageDisplayed()
            .login(testData.getStandardUsername(), testData.getStandardPassword());
            
        InventoryPage inventoryPage = new InventoryPage(getPage());
        inventoryPage
            .verifyInventoryPageDisplayed();
            
        validatePageTitle("Swag Labs");
        validateUrl("inventory.html");
        
        // Verify products are loaded
        int productCount = inventoryPage.getProductCount();
        if (productCount == 0) {
            throw new AssertionError("No products found on inventory page");
        }
        
        logger.info("Successfully logged in and verified {} products displayed", productCount);
    }
    
    @Test(priority = 2, description = "Verify login failure with locked out user")
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates that locked out user cannot log into the application")
    public void testLockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(getPage());
        
        loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .verifyLoginPageDisplayed()
            .login(testData.getLockedUsername(), testData.getStandardPassword())
            .verifyErrorMessageDisplayed()
            .verifyErrorMessage("Epic sadface: Sorry, this user has been locked out.");
            
        // Verify user remains on login page
        validateUrl("https://www.saucedemo.com/");
        loginPage.verifyLoginPageDisplayed();
    }
    
    @Test(priority = 3, description = "Verify login failure with invalid credentials")
    @Story("Invalid Login")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that invalid credentials show appropriate error message")
    public void testInvalidCredentialsLogin() {
        LoginPage loginPage = new LoginPage(getPage());
        
        loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .verifyLoginPageDisplayed()
            .login("invalid_user", "invalid_password")
            .verifyErrorMessageDisplayed()
            .verifyErrorMessage("Epic sadface: Username and password do not match any user in this service");
            
        // Verify user remains on login page
        validateUrl("https://www.saucedemo.com/");
    }
}
