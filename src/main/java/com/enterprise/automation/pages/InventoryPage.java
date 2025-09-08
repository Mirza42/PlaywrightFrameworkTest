package com.enterprise.automation.pages;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import java.util.List;

/**
 * Inventory Page Object for SauceDemo application
 */
public class InventoryPage extends BasePage {
    
    // Locators
    private static final String PAGE_TITLE = ".title";
    private static final String INVENTORY_ITEMS = ".inventory_item";
    private static final String ITEM_NAME = ".inventory_item_name";
    private static final String ITEM_PRICE = ".inventory_item_price";
    private static final String ADD_TO_CART_BUTTON = "[data-test*='add-to-cart']";
    private static final String SHOPPING_CART_BADGE = ".shopping_cart_badge";
    private static final String SHOPPING_CART_LINK = ".shopping_cart_link";
    private static final String MENU_BUTTON = "#react-burger-menu-btn";
    private static final String LOGOUT_LINK = "#logout_sidebar_link";
    private static final String SORT_DROPDOWN = "[data-test='product-sort-container']";
    
    public InventoryPage(Page page) {
        super(page);
    }
    
    @Step("Verify inventory page is displayed")
    public InventoryPage verifyInventoryPageDisplayed() {
        waitForElement(PAGE_TITLE);
        String title = getText(PAGE_TITLE);
        if (!"Products".equals(title)) {
            throw new AssertionError("Inventory page not displayed. Expected title: 'Products', Actual: " + title);
        }
        logger.info("Inventory page verified successfully");
        return this;
    }
    
    @Step("Get number of products displayed")
    public int getProductCount() {
        List<String> items = page.locator(INVENTORY_ITEMS).all()
                .stream()
                .map(item -> item.textContent())
                .toList();
        logger.info("Found {} products on inventory page", items.size());
        return items.size();
    }
    
    @Step("Add product to cart by name: {productName}")
    public InventoryPage addProductToCart(String productName) {
        String addToCartSelector = String.format("[data-test='add-to-cart-%s']", 
            productName.toLowerCase().replace(" ", "-"));
        click(addToCartSelector);
        logger.info("Added product to cart: {}", productName);
        return this;
    }
    
    @Step("Add first product to cart")
    public InventoryPage addFirstProductToCart() {
        click(ADD_TO_CART_BUTTON);
        logger.info("Added first available product to cart");
        return this;
    }
    
    @Step("Get cart item count")
    public int getCartItemCount() {
        if (isVisible(SHOPPING_CART_BADGE)) {
            String badgeText = getText(SHOPPING_CART_BADGE);
            return Integer.parseInt(badgeText);
        }
        return 0;
    }
    
    @Step("Navigate to shopping cart")
    public CartPage navigateToCart() {
        click(SHOPPING_CART_LINK);
        logger.info("Navigated to shopping cart");
        return new CartPage(page);
    }
    
    @Step("Open menu")
    public InventoryPage openMenu() {
        click(MENU_BUTTON);
        waitForElement(LOGOUT_LINK);
        logger.info("Menu opened");
        return this;
    }
    
    @Step("Logout")
    public LoginPage logout() {
        openMenu();
        click(LOGOUT_LINK);
        logger.info("User logged out");
        return new LoginPage(page);
    }
    
    @Step("Sort products by: {sortOption}")
    public InventoryPage sortProducts(String sortOption) {
        page.selectOption(SORT_DROPDOWN, sortOption);
        logger.info("Products sorted by: {}", sortOption);
        return this;
    }
    
    @Step("Get first product name")
    public String getFirstProductName() {
        waitForElement(ITEM_NAME);
        return page.locator(ITEM_NAME).first().textContent();
    }
    
    @Step("Get first product price")
    public String getFirstProductPrice() {
        waitForElement(ITEM_PRICE);
        return page.locator(ITEM_PRICE).first().textContent();
    }
    
    @Step("Verify cart badge shows count: {expectedCount}")
    public InventoryPage verifyCartBadgeCount(int expectedCount) {
        int actualCount = getCartItemCount();
        if (actualCount != expectedCount) {
            throw new AssertionError(String.format(
                "Cart badge count mismatch. Expected: %d, Actual: %d", 
                expectedCount, actualCount));
        }
        logger.info("Cart badge count verification successful: {}", expectedCount);
        return this;
    }
}
