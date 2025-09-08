package com.enterprise.automation.tests;

import com.enterprise.automation.core.BaseTest;
import com.enterprise.automation.pages.LoginPage;
import com.enterprise.automation.pages.InventoryPage;
import com.enterprise.automation.pages.CartPage;
import com.enterprise.automation.pages.CheckoutPage;
import io.qameta.allure.*;
import org.testng.annotations.Test;

/**
 * End-to-End Integration Test demonstrating complete user journey
 * This test showcases the full framework capabilities for Sauce Labs demo
 */
@Epic("E-Commerce Platform")
@Feature("Complete User Journey")
public class SauceLabsDemoTests extends BaseTest {
    
    @Test(priority = 1, description = "Complete E-Commerce User Journey - Login to Purchase")
    @Story("End-to-End Purchase Flow")
    @Severity(SeverityLevel.CRITICAL)
    @Description("This test demonstrates the complete user journey from login through purchase completion, " +
                "showcasing all major features of the SauceDemo application and framework capabilities.")
    public void testCompleteUserJourney() {
        
        // Step 1: Login Process
        LoginPage loginPage = new LoginPage(getPage());
        InventoryPage inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .verifyLoginPageDisplayed()
            .login(testData.getStandardUsername(), testData.getStandardPassword());
        
        // Step 2: Product Browsing
        inventoryPage
            .verifyInventoryPageDisplayed();
            
        // Verify product catalog
        int productCount = inventoryPage.getProductCount();
        String firstProductName = inventoryPage.getFirstProductName();
        String firstProductPrice = inventoryPage.getFirstProductPrice();
        
        logger.info("Product catalog verified: {} products available", productCount);
        logger.info("Featured product: {} at {}", firstProductName, firstProductPrice);
        
        // Step 3: Shopping Cart Operations
        inventoryPage
            .addProductToCart("sauce-labs-backpack")
            .addProductToCart("sauce-labs-bike-light")
            .verifyCartBadgeCount(2);
            
        // Navigate to cart and verify contents
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(2)
            .verifyCartContainsItem("Sauce Labs Backpack")
            .verifyCartContainsItem("Sauce Labs Bike Light");
            
        // Step 4: Checkout Process
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage
            .verifyCheckoutStepOneDisplayed()
            .enterCustomerInformation("John", "Doe", "12345")
            .continueToStepTwo()
            .verifyCheckoutOverviewDisplayed();
            
        // Verify order summary
        String itemTotal = checkoutPage.getItemTotal();
        String taxAmount = checkoutPage.getTaxAmount();
        String totalAmount = checkoutPage.getTotalAmount();
        
        logger.info("Order Summary - Items: {}, Tax: {}, Total: {}", itemTotal, taxAmount, totalAmount);
        
        // Complete purchase
        checkoutPage
            .finishCheckout()
            .verifyOrderComplete();
            
        // Step 5: Return to Products and Logout
        InventoryPage finalInventoryPage = checkoutPage.backToProducts();
        finalInventoryPage
            .verifyInventoryPageDisplayed();
            
        LoginPage finalLoginPage = finalInventoryPage.logout();
        finalLoginPage.verifyLoginPageDisplayed();
        
        // Final validations
        validateUrl("https://www.saucedemo.com/");
        logger.info("Complete user journey test completed successfully!");
    }
    
    @Test(priority = 2, description = "Performance User Journey - Testing with Performance Glitch User")
    @Story("Performance Testing")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates application behavior with performance glitch user to ensure framework " +
                "handles slower response times gracefully.")
    public void testPerformanceUserJourney() {
        
        LoginPage loginPage = new LoginPage(getPage());
        InventoryPage inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .login(testData.getPerformanceUsername(), testData.getStandardPassword());
            
        // Performance user may be slower, so verify with appropriate waits
        inventoryPage.verifyInventoryPageDisplayed();
        
        // Test basic functionality with performance user
        inventoryPage
            .addFirstProductToCart()
            .verifyCartBadgeCount(1);
            
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(1);
            
        // Return to inventory and logout
        InventoryPage returnedInventoryPage = cartPage.continueShopping();
        returnedInventoryPage
            .verifyInventoryPageDisplayed()
            .logout()
            .verifyLoginPageDisplayed();
            
        logger.info("Performance user journey completed successfully!");
    }
    
    @Test(priority = 3, description = "Error Handling Demonstration - Problem User Scenarios")
    @Story("Error Handling")
    @Severity(SeverityLevel.MEDIUM)
    @Description("Demonstrates framework's error handling capabilities using problem user account.")
    public void testProblemUserScenarios() {
        
        LoginPage loginPage = new LoginPage(getPage());
        InventoryPage inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .login(testData.getProblemUsername(), testData.getStandardPassword());
            
        // Problem user may have UI issues, but framework should handle gracefully
        inventoryPage.verifyInventoryPageDisplayed();
        
        // Test sorting (may have issues with problem user)
        try {
            inventoryPage.sortProducts("za");
            logger.info("Sorting functionality worked with problem user");
        } catch (Exception e) {
            logger.warn("Sorting issue detected with problem user: {}", e.getMessage());
        }
        
        // Test adding to cart (may have different behavior)
        try {
            inventoryPage.addFirstProductToCart();
            int cartCount = inventoryPage.getCartItemCount();
            logger.info("Cart functionality test with problem user - count: {}", cartCount);
        } catch (Exception e) {
            logger.warn("Cart functionality issue with problem user: {}", e.getMessage());
        }
        
        // Always attempt logout regardless of previous issues
        try {
            inventoryPage
                .logout()
                .verifyLoginPageDisplayed();
            logger.info("Logout successful with problem user");
        } catch (Exception e) {
            logger.error("Logout failed with problem user: {}", e.getMessage());
            // Navigate directly to ensure clean state
            navigateTo(config.getBaseUrl());
        }
        
        logger.info("Problem user scenarios completed - framework handled errors gracefully!");
    }
    
    @Test(priority = 4, description = "Framework Validation - Multiple Browser Actions")
    @Story("Framework Validation")
    @Severity(SeverityLevel.HIGH)
    @Description("Validates framework capabilities including navigation, validation, and error handling.")
    public void testFrameworkCapabilities() {
        
        LoginPage loginPage = new LoginPage(getPage());
        
        // Test navigation and page validation
        loginPage.navigateToLoginPage(config.getBaseUrl());
        validatePageTitle("Swag Labs");
        loginPage.verifyLoginPageDisplayed();
        
        // Test error handling with invalid login
        loginPage
            .login("invalid", "invalid")
            .verifyErrorMessageDisplayed();
            
        // Test valid login
        InventoryPage inventoryPage = loginPage
            .login(testData.getStandardUsername(), testData.getStandardPassword());
            
        // Test URL validation
        validateUrl("inventory.html");
        
        // Test product interactions
        String productName = inventoryPage.getFirstProductName();
        inventoryPage
            .addFirstProductToCart()
            .verifyCartBadgeCount(1);
            
        // Test cart navigation
        CartPage cartPage = inventoryPage.navigateToCart();
        validateUrl("cart.html");
        
        // Test checkout navigation
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        validateUrl("checkout-step-one.html");
        
        // Test checkout validation
        checkoutPage
            .continueToStepTwo()
            .verifyErrorMessageDisplayed();
            
        // Test cancel checkout
        CartPage returnedCartPage = checkoutPage.cancelCheckout();
        validateUrl("cart.html");
        
        // Test continue shopping
        InventoryPage finalInventoryPage = returnedCartPage.continueShopping();
        validateUrl("inventory.html");
        
        // Complete with logout
        finalInventoryPage
            .logout()
            .verifyLoginPageDisplayed();
            
        logger.info("Framework validation test completed - all capabilities verified!");
    }
    
    @Test(priority = 5, description = "Data-Driven Test - Multiple Product Scenarios")
    @Story("Data-Driven Testing")
    @Severity(SeverityLevel.MEDIUM)
    @Description("Demonstrates data-driven testing capabilities with multiple products and scenarios.")
    public void testDataDrivenProductScenarios() {
        
        LoginPage loginPage = new LoginPage(getPage());
        InventoryPage inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .login(testData.getStandardUsername(), testData.getStandardPassword());
            
        inventoryPage.verifyInventoryPageDisplayed();
        
        // Test multiple products from test data
        String[] products = {
            "sauce-labs-backpack", 
            "sauce-labs-bike-light", 
            "sauce-labs-bolt-t-shirt"
        };
        
        int expectedCartCount = 0;
        for (String product : products) {
            inventoryPage.addProductToCart(product);
            expectedCartCount++;
            inventoryPage.verifyCartBadgeCount(expectedCartCount);
            logger.info("Added product: {}, Cart count: {}", product, expectedCartCount);
        }
        
        // Verify all products in cart
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(expectedCartCount);
            
        // Test checkout with multiple products
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage
            .verifyCheckoutStepOneDisplayed()
            .enterCustomerInformation("Jane", "Smith", "67890")
            .continueToStepTwo()
            .verifyCheckoutOverviewDisplayed();
            
        // Verify checkout item count matches cart
        int checkoutItemCount = checkoutPage.getCheckoutItemCount();
        if (checkoutItemCount != expectedCartCount) {
            throw new AssertionError(String.format(
                "Checkout item count mismatch. Expected: %d, Actual: %d",
                expectedCartCount, checkoutItemCount));
        }
        
        // Complete the order
        checkoutPage
            .finishCheckout()
            .verifyOrderComplete()
            .backToProducts()
            .verifyInventoryPageDisplayed()
            .logout()
            .verifyLoginPageDisplayed();
            
        logger.info("Data-driven test completed successfully with {} products!", products.length);
    }
}
