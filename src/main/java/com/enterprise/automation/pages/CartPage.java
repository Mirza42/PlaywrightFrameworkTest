package com.enterprise.automation.pages;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/**
 * Cart Page Object for SauceDemo application
 */
public class CartPage extends BasePage {
    
    // Locators
    private static final String PAGE_TITLE = ".title";
    private static final String CART_ITEMS = ".cart_item";
    private static final String CART_ITEM_NAME = ".inventory_item_name";
    private static final String CART_ITEM_PRICE = ".inventory_item_price";
    private static final String REMOVE_BUTTON = "[data-test*='remove']";
    private static final String CONTINUE_SHOPPING_BUTTON = "[data-test='continue-shopping']";
    private static final String CHECKOUT_BUTTON = "[data-test='checkout']";
    private static final String CART_QUANTITY = ".cart_quantity";
    
    public CartPage(Page page) {
        super(page);
    }
    
    @Step("Verify cart page is displayed")
    public CartPage verifyCartPageDisplayed() {
        waitForElement(PAGE_TITLE);
        String title = getText(PAGE_TITLE);
        if (!"Your Cart".equals(title)) {
            throw new AssertionError("Cart page not displayed. Expected title: 'Your Cart', Actual: " + title);
        }
        logger.info("Cart page verified successfully");
        return this;
    }
    
    @Step("Get number of items in cart")
    public int getCartItemCount() {
        return page.locator(CART_ITEMS).count();
    }
    
    @Step("Remove first item from cart")
    public CartPage removeFirstItem() {
        if (getCartItemCount() > 0) {
            click(REMOVE_BUTTON);
            logger.info("First item removed from cart");
        } else {
            logger.warn("No items in cart to remove");
        }
        return this;
    }
    
    @Step("Continue shopping")
    public InventoryPage continueShopping() {
        click(CONTINUE_SHOPPING_BUTTON);
        logger.info("Continued shopping - returned to inventory page");
        return new InventoryPage(page);
    }
    
    @Step("Proceed to checkout")
    public CheckoutPage proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        logger.info("Proceeded to checkout");
        return new CheckoutPage(page);
    }
    
    @Step("Get first item name in cart")
    public String getFirstItemName() {
        if (getCartItemCount() > 0) {
            return page.locator(CART_ITEM_NAME).first().textContent();
        }
        return null;
    }
    
    @Step("Get first item price in cart")
    public String getFirstItemPrice() {
        if (getCartItemCount() > 0) {
            return page.locator(CART_ITEM_PRICE).first().textContent();
        }
        return null;
    }
    
    @Step("Verify cart contains item: {itemName}")
    public CartPage verifyCartContainsItem(String itemName) {
        boolean itemFound = page.locator(CART_ITEM_NAME)
            .all()
            .stream()
            .anyMatch(item -> item.textContent().equals(itemName));
            
        if (!itemFound) {
            throw new AssertionError("Item not found in cart: " + itemName);
        }
        logger.info("Verified cart contains item: {}", itemName);
        return this;
    }
    
    @Step("Verify cart is empty")
    public CartPage verifyCartIsEmpty() {
        int itemCount = getCartItemCount();
        if (itemCount != 0) {
            throw new AssertionError("Cart is not empty. Contains " + itemCount + " items");
        }
        logger.info("Verified cart is empty");
        return this;
    }
    
    @Step("Verify cart has {expectedCount} items")
    public CartPage verifyCartItemCount(int expectedCount) {
        int actualCount = getCartItemCount();
        if (actualCount != expectedCount) {
            throw new AssertionError(String.format(
                "Cart item count mismatch. Expected: %d, Actual: %d", 
                expectedCount, actualCount));
        }
        logger.info("Cart item count verification successful: {}", expectedCount);
        return this;
    }
}
