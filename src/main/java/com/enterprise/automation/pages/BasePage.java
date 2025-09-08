package com.enterprise.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base Page Object class providing common functionality for all page objects
 */
public abstract class BasePage {
    
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    protected final Page page;
    
    protected BasePage(Page page) {
        this.page = page;
    }
    
    @Step("Wait for element to be visible: {selector}")
    protected void waitForElement(String selector) {
        page.waitForSelector(selector);
        logger.debug("Element found and visible: {}", selector);
    }
    
    @Step("Click element: {selector}")
    protected void click(String selector) {
        waitForElement(selector);
        page.click(selector);
        logger.info("Clicked element: {}", selector);
    }
    
    @Step("Fill text field: {selector} with value: {value}")
    protected void fill(String selector, String value) {
        waitForElement(selector);
        page.fill(selector, value);
        logger.info("Filled element: {} with value: {}", selector, value);
    }
    
    @Step("Get text from element: {selector}")
    protected String getText(String selector) {
        waitForElement(selector);
        String text = page.locator(selector).textContent();
        logger.debug("Got text from element: {} - {}", selector, text);
        return text;
    }
    
    @Step("Check if element is visible: {selector}")
    protected boolean isVisible(String selector) {
        try {
            return page.locator(selector).isVisible();
        } catch (Exception e) {
            logger.debug("Element not visible: {}", selector);
            return false;
        }
    }
    
    @Step("Wait for page to load")
    protected void waitForPageLoad() {
        page.waitForLoadState();
        logger.debug("Page load completed");
    }
    
    protected Locator getLocator(String selector) {
        return page.locator(selector);
    }
    
    protected String getPageTitle() {
        return page.title();
    }
    
    protected String getCurrentUrl() {
        return page.url();
    }
}
