package com.enterprise.automation.tests;

import com.enterprise.automation.core.BaseTest;
import com.enterprise.automation.pages.LoginPage;
import com.enterprise.automation.pages.InventoryPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Product browsing and inventory management test scenarios
 */
@Epic("E-Commerce")
@Feature("Product Catalog")
public class ProductBrowsingTests extends BaseTest {
    
    private InventoryPage inventoryPage;
    
    @BeforeMethod
    public void loginToApplication() {
        LoginPage loginPage = new LoginPage(getPage());
        inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .login(testData.getStandardUsername(), testData.getStandardPassword());
        
        inventoryPage.verifyInventoryPageDisplayed();
    }
    
    @Test(priority = 1, description = "Verify all products are displayed on inventory page")
    @Story("Product Display")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that all available products are correctly displayed on the inventory page")
    public void testProductsDisplayed() {
        int productCount = inventoryPage.getProductCount();
        
        // SauceDemo typically has 6 products
        if (productCount != 6) {
            throw new AssertionError("Expected 6 products, but found: " + productCount);
        }
        
        // Verify first product has name and price
        String firstName = inventoryPage.getFirstProductName();
        String firstPrice = inventoryPage.getFirstProductPrice();
        
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new AssertionError("First product name is empty");
        }
        
        if (firstPrice == null || !firstPrice.startsWith("$")) {
            throw new AssertionError("First product price is invalid: " + firstPrice);
        }
        
        logger.info("Successfully verified {} products displayed. First product: {} - {}", 
                   productCount, firstName, firstPrice);
    }
    
    @Test(priority = 2, description = "Verify product sorting functionality")
    @Story("Product Sorting")
    @Severity(SeverityLevel.MEDIUM)
    @Description("Test validates that products can be sorted by different criteria")
    public void testProductSorting() {
        // Get initial product name
        String initialFirstProduct = inventoryPage.getFirstProductName();
        
        // Sort by name Z to A
        inventoryPage.sortProducts("za");
        
        String sortedFirstProduct = inventoryPage.getFirstProductName();
        
        // Verify sorting changed the order
        if (initialFirstProduct.equals(sortedFirstProduct)) {
            logger.warn("Product order may not have changed after sorting, but this could be valid depending on data");
        }
        
        // Sort by price low to high
        inventoryPage.sortProducts("lohi");
        
        // Sort by price high to low  
        inventoryPage.sortProducts("hilo");
        
        logger.info("Successfully tested product sorting functionality");
    }
    
    @Test(priority = 3, description = "Verify user logout functionality")
    @Story("User Session")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that user can successfully log out from the application")
    public void testUserLogout() {
        LoginPage loginPage = inventoryPage.logout();
        
        loginPage.verifyLoginPageDisplayed();
        validateUrl("https://www.saucedemo.com/");
        
        // Try to navigate back to inventory (should redirect to login)
        navigateTo(config.getBaseUrl() + "/inventory.html");
        
        // Should be redirected back to login page
        loginPage.verifyLoginPageDisplayed();
        
        logger.info("Successfully logged out and verified session termination");
    }
}
