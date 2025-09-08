package com.enterprise.automation.tests;

import com.enterprise.automation.core.BaseTest;
import com.enterprise.automation.pages.LoginPage;
import com.enterprise.automation.pages.InventoryPage;
import com.enterprise.automation.pages.CartPage;
import com.enterprise.automation.pages.CheckoutPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * End-to-end checkout process test scenarios
 */
@Epic("E-Commerce")
@Feature("Checkout Process")
public class CheckoutTests extends BaseTest {
    
    private InventoryPage inventoryPage;
    
    @BeforeMethod
    public void loginAndAddProductToCart() {
        LoginPage loginPage = new LoginPage(getPage());
        inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .login(testData.getStandardUsername(), testData.getStandardPassword());
        
        inventoryPage
            .verifyInventoryPageDisplayed()
            .addFirstProductToCart()
            .verifyCartBadgeCount(1);
    }
    
    @Test(priority = 1, description = "Complete full checkout process successfully")
    @Story("Complete Purchase")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates the complete end-to-end checkout process from cart to order completion")
    public void testCompleteCheckoutProcess() {
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(1);
            
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage
            .verifyCheckoutStepOneDisplayed()
            .completeCheckout("John", "Doe", "12345");
            
        // Verify order completion and return to inventory
        InventoryPage finalInventoryPage = checkoutPage.backToProducts();
        finalInventoryPage.verifyInventoryPageDisplayed();
        
        logger.info("Successfully completed full checkout process");
    }
    
    @Test(priority = 2, description = "Verify checkout validation with empty customer information")
    @Story("Checkout Validation")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that checkout requires all customer information fields")
    public void testCheckoutValidationEmptyFields() {
        CartPage cartPage = inventoryPage.navigateToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        
        checkoutPage
            .verifyCheckoutStepOneDisplayed()
            .continueToStepTwo()
            .verifyErrorMessageDisplayed();
            
        String errorMessage = checkoutPage.getErrorMessage();
        if (!errorMessage.contains("Error: First Name is required")) {
            throw new AssertionError("Expected validation error for empty first name, got: " + errorMessage);
        }
        
        logger.info("Checkout validation working correctly for empty fields");
    }
    
    @Test(priority = 3, description = "Verify checkout can be cancelled")
    @Story("Cancel Checkout")
    @Severity(SeverityLevel.MEDIUM)
    @Description("Test validates that user can cancel checkout process and return to cart")
    public void testCancelCheckout() {
        CartPage cartPage = inventoryPage.navigateToCart();
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        
        checkoutPage.verifyCheckoutStepOneDisplayed();
        
        // Cancel and return to cart
        CartPage returnedCartPage = checkoutPage.cancelCheckout();
        returnedCartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(1); // Item should still be in cart
            
        logger.info("Successfully cancelled checkout and returned to cart");
    }
}
