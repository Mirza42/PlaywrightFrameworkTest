package com.enterprise.automation.pages;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

/**
 * Checkout Page Object for SauceDemo application
 */
public class CheckoutPage extends BasePage {
    
    // Locators - Step One
    private static final String PAGE_TITLE = ".title";
    private static final String FIRST_NAME_INPUT = "[data-test='firstName']";
    private static final String LAST_NAME_INPUT = "[data-test='lastName']";
    private static final String POSTAL_CODE_INPUT = "[data-test='postalCode']";
    private static final String CONTINUE_BUTTON = "[data-test='continue']";
    private static final String CANCEL_BUTTON = "[data-test='cancel']";
    private static final String ERROR_MESSAGE = "[data-test='error']";
    
    // Locators - Step Two (Overview)
    private static final String FINISH_BUTTON = "[data-test='finish']";
    private static final String BACK_HOME_BUTTON = "[data-test='back-to-products']";
    private static final String ITEM_TOTAL = ".summary_subtotal_label";
    private static final String TAX_LABEL = ".summary_tax_label";
    private static final String TOTAL_LABEL = ".summary_total_label";
    private static final String CHECKOUT_ITEMS = ".cart_item";
    
    // Locators - Complete
    private static final String COMPLETE_HEADER = ".complete-header";
    private static final String COMPLETE_TEXT = ".complete-text";
    
    public CheckoutPage(Page page) {
        super(page);
    }
    
    @Step("Verify checkout step one page is displayed")
    public CheckoutPage verifyCheckoutStepOneDisplayed() {
        waitForElement(PAGE_TITLE);
        String title = getText(PAGE_TITLE);
        if (!"Checkout: Your Information".equals(title)) {
            throw new AssertionError("Checkout step one not displayed. Expected title: 'Checkout: Your Information', Actual: " + title);
        }
        logger.info("Checkout step one page verified successfully");
        return this;
    }
    
    @Step("Enter customer information - First Name: {firstName}, Last Name: {lastName}, Postal Code: {postalCode}")
    public CheckoutPage enterCustomerInformation(String firstName, String lastName, String postalCode) {
        fill(FIRST_NAME_INPUT, firstName);
        fill(LAST_NAME_INPUT, lastName);
        fill(POSTAL_CODE_INPUT, postalCode);
        logger.info("Customer information entered");
        return this;
    }
    
    @Step("Continue to checkout step two")
    public CheckoutPage continueToStepTwo() {
        click(CONTINUE_BUTTON);
        logger.info("Continued to checkout step two");
        return this;
    }
    
    @Step("Verify checkout overview page is displayed")
    public CheckoutPage verifyCheckoutOverviewDisplayed() {
        waitForElement(PAGE_TITLE);
        String title = getText(PAGE_TITLE);
        if (!"Checkout: Overview".equals(title)) {
            throw new AssertionError("Checkout overview not displayed. Expected title: 'Checkout: Overview', Actual: " + title);
        }
        logger.info("Checkout overview page verified successfully");
        return this;
    }
    
    @Step("Finish checkout")
    public CheckoutPage finishCheckout() {
        click(FINISH_BUTTON);
        logger.info("Checkout finished");
        return this;
    }
    
    @Step("Verify order completion")
    public CheckoutPage verifyOrderComplete() {
        waitForElement(COMPLETE_HEADER);
        String header = getText(COMPLETE_HEADER);
        if (!"Thank you for your order!".equals(header)) {
            throw new AssertionError("Order completion not verified. Expected header: 'Thank you for your order!', Actual: " + header);
        }
        logger.info("Order completion verified successfully");
        return this;
    }
    
    @Step("Go back to products")
    public InventoryPage backToProducts() {
        click(BACK_HOME_BUTTON);
        logger.info("Returned to products page");
        return new InventoryPage(page);
    }
    
    @Step("Get item total")
    public String getItemTotal() {
        if (isVisible(ITEM_TOTAL)) {
            return getText(ITEM_TOTAL);
        }
        return null;
    }
    
    @Step("Get tax amount")
    public String getTaxAmount() {
        if (isVisible(TAX_LABEL)) {
            return getText(TAX_LABEL);
        }
        return null;
    }
    
    @Step("Get total amount")
    public String getTotalAmount() {
        if (isVisible(TOTAL_LABEL)) {
            return getText(TOTAL_LABEL);
        }
        return null;
    }
    
    @Step("Get number of checkout items")
    public int getCheckoutItemCount() {
        return page.locator(CHECKOUT_ITEMS).count();
    }
    
    @Step("Cancel checkout")
    public CartPage cancelCheckout() {
        click(CANCEL_BUTTON);
        logger.info("Checkout cancelled");
        return new CartPage(page);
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
    public CheckoutPage verifyErrorMessageDisplayed() {
        if (!isVisible(ERROR_MESSAGE)) {
            throw new AssertionError("Error message is not displayed");
        }
        logger.info("Error message verified successfully");
        return this;
    }
    
    @Step("Complete full checkout process with customer info")
    public CheckoutPage completeCheckout(String firstName, String lastName, String postalCode) {
        enterCustomerInformation(firstName, lastName, postalCode);
        continueToStepTwo();
        verifyCheckoutOverviewDisplayed();
        finishCheckout();
        verifyOrderComplete();
        return this;
    }
}
