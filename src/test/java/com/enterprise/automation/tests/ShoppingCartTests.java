package com.enterprise.automation.tests;

import com.enterprise.automation.core.BaseTest;
import com.enterprise.automation.pages.LoginPage;
import com.enterprise.automation.pages.InventoryPage;
import com.enterprise.automation.pages.CartPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Shopping cart functionality test scenarios
 */
@Epic("E-Commerce")
@Feature("Shopping Cart")
public class ShoppingCartTests extends BaseTest {
    
    private InventoryPage inventoryPage;
    
    @BeforeMethod
    public void loginToApplication() {
        LoginPage loginPage = new LoginPage(getPage());
        inventoryPage = loginPage
            .navigateToLoginPage(config.getBaseUrl())
            .login(testData.getStandardUsername(), testData.getStandardPassword());
        
        inventoryPage.verifyInventoryPageDisplayed();
    }
    
    @Test(priority = 1, description = "Add single product to cart and verify")
    @Story("Add to Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test validates that user can add a product to shopping cart successfully")
    public void testAddSingleProductToCart() {
        String productName = inventoryPage.getFirstProductName();
        
        inventoryPage
            .addFirstProductToCart()
            .verifyCartBadgeCount(1);
            
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(1)
            .verifyCartContainsItem(productName);
            
        logger.info("Successfully added product '{}' to cart", productName);
    }
    
    @Test(priority = 2, description = "Add multiple products to cart")
    @Story("Add to Cart")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that user can add multiple products to shopping cart")
    public void testAddMultipleProductsToCart() {
        inventoryPage
            .addProductToCart("sauce-labs-backpack")
            .addProductToCart("sauce-labs-bike-light")
            .verifyCartBadgeCount(2);
            
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(2);
            
        logger.info("Successfully added multiple products to cart");
    }
    
    @Test(priority = 3, description = "Remove product from cart")
    @Story("Remove from Cart")
    @Severity(SeverityLevel.HIGH)
    @Description("Test validates that user can remove products from shopping cart")
    public void testRemoveProductFromCart() {
        // First add a product
        inventoryPage
            .addFirstProductToCart()
            .verifyCartBadgeCount(1);
            
        CartPage cartPage = inventoryPage.navigateToCart();
        cartPage
            .verifyCartPageDisplayed()
            .verifyCartItemCount(1)
            .removeFirstItem()
            .verifyCartIsEmpty();
            
        // Navigate back and verify cart badge is gone
        InventoryPage returnedInventoryPage = cartPage.continueShopping();
        returnedInventoryPage.verifyCartBadgeCount(0);
        
        logger.info("Successfully removed product from cart");
    }
}
