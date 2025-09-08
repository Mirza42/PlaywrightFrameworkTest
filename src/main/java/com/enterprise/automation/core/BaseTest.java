package com.enterprise.automation.core;

import com.enterprise.automation.config.ConfigurationManager;
import com.enterprise.automation.utils.TestDataProvider;
import com.enterprise.automation.utils.ReportManager;
import com.microsoft.playwright.*;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class BaseTest {
    
    private static final Logger logger = LoggerFactory.getLogger(BaseTest.class);
    private static final ThreadLocal<Browser> browser = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> context = new ThreadLocal<>();
    private static final ThreadLocal<Page> page = new ThreadLocal<>();
    private static Playwright playwright;
    
    protected ConfigurationManager config;
    protected TestDataProvider testData;
    protected ReportManager reportManager;
    
    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        logger.info("Initializing Playwright Test Suite...");
        playwright = Playwright.create();
        config = ConfigurationManager.getInstance();
        testData = TestDataProvider.getInstance();
        reportManager = ReportManager.getInstance();
        logger.info("Suite initialization completed successfully");
    }
    
    @BeforeClass(alwaysRun = true)
    public void classSetup() {
        logger.info("Setting up test class: {}", this.getClass().getSimpleName());
        setupBrowser();
    }
    
    @BeforeMethod(alwaysRun = true)
    public void testSetup(Method method) {
        logger.info("Starting test: {}", method.getName());
        createBrowserContext();
        createPage();
        getPage().setDefaultTimeout(config.getDefaultTimeout());
        getPage().setDefaultNavigationTimeout(config.getNavigationTimeout());
        reportManager.startTest(method.getName());
        Allure.step("Test setup completed for: " + method.getName());
    }
    
    @AfterMethod(alwaysRun = true)
    public void testTeardown(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                logger.error("Test failed: {}", testName);
                captureScreenshot(testName);
                capturePageSource(testName);
                
                if (config.shouldRecordVideo()) {
                    captureVideo(testName);
                }
                
                if (config.isFailFastEnabled()) {
                    logger.warn("Fail-fast enabled. Marking remaining tests for skip.");
                }
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                logger.info("Test passed: {}", testName);
            }
            
            reportManager.endTest(result);
            
        } finally {
            closePage();
            closeBrowserContext();
        }
    }
    
    @AfterClass(alwaysRun = true)
    public void classTeardown() {
        logger.info("Tearing down test class: {}", this.getClass().getSimpleName());
        closeBrowser();
    }
    
    @AfterSuite(alwaysRun = true)
    public void globalTeardown() {
        logger.info("Shutting down Playwright Test Suite...");
        if (playwright != null) {
            playwright.close();
        }
        reportManager.generateReport();
        logger.info("Suite teardown completed");
    }
    
    private void setupBrowser() {
        String browserType = config.getBrowserType().toLowerCase();
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions()
                .setHeadless(config.isHeadless())
                .setSlowMo(config.getSlowMotion());
        
        switch (browserType) {
            case "chrome":
            case "chromium":
                browser.set(playwright.chromium().launch(launchOptions));
                break;
            case "firefox":
                browser.set(playwright.firefox().launch(launchOptions));
                break;
            case "safari":
                browser.set(playwright.webkit().launch(launchOptions));
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser type: " + browserType);
        }
        
        logger.info("Browser launched: {}", browserType);
    }
    
    private void createBrowserContext() {
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
                .setViewportSize(config.getViewportWidth(), config.getViewportHeight())
                .setLocale(config.getLocale());
        
        if (config.shouldRecordVideo()) {
            contextOptions.setRecordVideoDir(Paths.get("test-results/videos"));
        }
        
        context.set(getBrowser().newContext(contextOptions));
        logger.debug("Browser context created");
    }
    
    private void createPage() {
        page.set(getContext().newPage());
        logger.debug("New page created");
    }
    
    protected Browser getBrowser() { return browser.get(); }
    protected BrowserContext getContext() { return context.get(); }
    protected Page getPage() { return page.get(); }
    
    private void closePage() {
        if (page.get() != null) {
            page.get().close();
            page.remove();
        }
    }
    
    private void closeBrowserContext() {
        if (context.get() != null) {
            context.get().close();
            context.remove();
        }
    }
    
    private void closeBrowser() {
        if (browser.get() != null) {
            browser.get().close();
            browser.remove();
        }
    }
    
    @Attachment(value = "Screenshot", type = "image/png")
    private byte[] captureScreenshot(String testName) {
        byte[] screenshot = getPage().screenshot();
        logger.info("Screenshot captured for test: {}", testName);
        return screenshot;
    }
    
    @Attachment(value = "Page Source", type = "text/html")
    private String capturePageSource(String testName) {
        String pageSource = getPage().content();
        logger.info("Page source captured for test: {}", testName);
        return pageSource;
    }
    
    private void captureVideo(String testName) {
        try {
            getPage().video().saveAs(Paths.get("test-results/videos", testName + "_" + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".webm"));
            logger.info("Video captured for test: {}", testName);
        } catch (Exception e) {
            logger.warn("Failed to capture video for test: {}", testName, e);
        }
    }
    
    protected void navigateTo(String url) {
        logger.info("Navigating to URL: {}", url);
        Allure.step("Navigate to: " + url, () -> {
            getPage().navigate(url);
            getPage().waitForLoadState();
        });
    }
    
    protected void validatePageTitle(String expectedTitle) {
        logger.info("Validating page title: {}", expectedTitle);
        Allure.step("Validate page title: " + expectedTitle, () -> {
            String actualTitle = getPage().title();
            if (!actualTitle.equals(expectedTitle)) {
                throw new AssertionError(String.format(
                    "Page title mismatch. Expected: '%s', Actual: '%s'", 
                    expectedTitle, actualTitle));
            }
        });
    }
    
    protected void validateUrl(String expectedUrl) {
        logger.info("Validating URL: {}", expectedUrl);
        Allure.step("Validate URL: " + expectedUrl, () -> {
            String actualUrl = getPage().url();
            if (!actualUrl.contains(expectedUrl)) {
                throw new AssertionError(String.format(
                    "URL validation failed. Expected to contain: '%s', Actual: '%s'", 
                    expectedUrl, actualUrl));
            }
        });
    }
}
