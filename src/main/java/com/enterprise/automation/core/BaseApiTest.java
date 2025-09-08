package com.enterprise.automation.core;

import com.enterprise.automation.config.ConfigurationManager;
import com.enterprise.automation.utils.TestDataProvider;
import com.enterprise.automation.utils.ReportManager;
import com.enterprise.automation.utils.ApiTestHelper;
import io.qameta.allure.Allure;
import io.qameta.allure.Attachment;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * Base class for all REST API test cases
 * Provides common functionality for API testing including request/response logging,
 * configuration management, and Allure reporting integration
 */
public abstract class BaseApiTest {
    
    protected static final Logger logger = LoggerFactory.getLogger(BaseApiTest.class);
    protected ConfigurationManager config;
    protected TestDataProvider testData;
    protected ReportManager reportManager;
    protected ApiTestHelper apiHelper;
    
    private static final ThreadLocal<RequestSpecification> requestSpec = new ThreadLocal<>();
    private static final ThreadLocal<Response> lastResponse = new ThreadLocal<>();
    
    @BeforeSuite(alwaysRun = true)
    public void globalApiSetup() {
        logger.info("Initializing REST Assured API Test Suite...");
        config = ConfigurationManager.getInstance();
        testData = TestDataProvider.getInstance();
        reportManager = ReportManager.getInstance();
        apiHelper = ApiTestHelper.getInstance();
        
        configureRestAssured();
        logger.info("API Suite initialization completed successfully");
    }
    
    @BeforeClass(alwaysRun = true)
    public void classApiSetup() {
        logger.info("Setting up API test class: {}", this.getClass().getSimpleName());
    }
    
    @BeforeMethod(alwaysRun = true)
    public void apiTestSetup(Method method) {
        logger.info("Starting API test: {}", method.getName());
        requestSpec.set(createBaseRequestSpecification());
        reportManager.startTest(method.getName());
        Allure.step("API test setup completed for: " + method.getName());
    }
    
    @AfterMethod(alwaysRun = true)
    public void apiTestTeardown(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                logger.error("API test failed: {}", testName);
                attachApiDetails(testName);
                
                if (config.isFailFastEnabled()) {
                    logger.warn("Fail-fast enabled. Marking remaining tests for skip.");
                }
            } else if (result.getStatus() == ITestResult.SUCCESS) {
                logger.info("API test passed: {}", testName);
            }
            
            reportManager.endTest(result);
            
        } finally {
            cleanupRequest();
        }
    }
    
    @AfterClass(alwaysRun = true)
    public void classApiTeardown() {
        logger.info("Tearing down API test class: {}", this.getClass().getSimpleName());
    }
    
    @AfterSuite(alwaysRun = true)
    public void globalApiTeardown() {
        logger.info("Shutting down REST Assured API Test Suite...");
        reportManager.generateReport();
        logger.info("API Suite teardown completed");
    }
    
    /**
     * Configure REST Assured with framework-specific settings
     */
    private void configureRestAssured() {
        RestAssured.baseURI = config.getApiBaseUri();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        
        // Configure timeouts and connection settings
        RestAssured.config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", config.getApiConnectionTimeout())
                        .setParam("http.socket.timeout", config.getApiSocketTimeout()));
        
        // Add global filters for logging if enabled
        if (config.shouldLogRequests()) {
            RestAssured.filters(new RequestLoggingFilter());
        }
        if (config.shouldLogResponses()) {
            RestAssured.filters(new ResponseLoggingFilter());
        }
        
        logger.info("REST Assured configured with base URI: {}", config.getApiBaseUri());
    }
    
    /**
     * Create base request specification with common headers and configuration
     */
    protected RequestSpecification createBaseRequestSpecification() {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("User-Agent", "Enterprise-Test-Framework/1.0.0")
                .timeout(config.getApiTimeout(), TimeUnit.MILLISECONDS);
    }
    
    /**
     * Get the current request specification
     */
    protected RequestSpecification getRequestSpec() {
        return requestSpec.get();
    }
    
    /**
     * Store the response for later use and attachment
     */
    protected Response setResponse(Response response) {
        lastResponse.set(response);
        return response;
    }
    
    /**
     * Get the last response
     */
    protected Response getLastResponse() {
        return lastResponse.get();
    }
    
    /**
     * Attach API request and response details to Allure report
     */
    private void attachApiDetails(String testName) {
        Response response = getLastResponse();
        if (response != null) {
            attachRequestDetails(response);
            attachResponseDetails(response);
        }
    }
    
    @Attachment(value = "API Request Details", type = "application/json")
    private String attachRequestDetails(Response response) {
        StringBuilder requestDetails = new StringBuilder();
        requestDetails.append("Request Method: ").append(response.getStatusLine()).append("\n");
        requestDetails.append("Request URL: ").append(response.getSessionId()).append("\n");
        requestDetails.append("Request Headers: ").append(response.getHeaders()).append("\n");
        
        // Note: REST Assured doesn't provide easy access to request body from response
        // This would need to be captured during request creation if needed
        
        return requestDetails.toString();
    }
    
    @Attachment(value = "API Response Details", type = "application/json")
    private String attachResponseDetails(Response response) {
        StringBuilder responseDetails = new StringBuilder();
        responseDetails.append("Status Code: ").append(response.getStatusCode()).append("\n");
        responseDetails.append("Status Line: ").append(response.getStatusLine()).append("\n");
        responseDetails.append("Response Time: ").append(response.getTime()).append(" ms\n");
        responseDetails.append("Response Headers: ").append(response.getHeaders()).append("\n");
        responseDetails.append("Response Body: ").append(response.getBody().asPrettyString());
        
        return responseDetails.toString();
    }
    
    /**
     * Clean up thread-local variables
     */
    private void cleanupRequest() {
        requestSpec.remove();
        lastResponse.remove();
    }
    
    /**
     * Validate response time is within acceptable limits
     */
    protected void validateResponseTime(Response response, long maxTimeMs) {
        long responseTime = response.getTime();
        Allure.step("Validate response time: " + responseTime + "ms (max: " + maxTimeMs + "ms)", () -> {
            if (responseTime > maxTimeMs) {
                throw new AssertionError(String.format(
                    "Response time exceeded limit. Expected: <%d ms, Actual: %d ms", 
                    maxTimeMs, responseTime));
            }
        });
        logger.info("Response time validation passed: {}ms", responseTime);
    }
    
    /**
     * Validate HTTP status code
     */
    protected void validateStatusCode(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        Allure.step("Validate status code: " + actualStatusCode, () -> {
            if (actualStatusCode != expectedStatusCode) {
                throw new AssertionError(String.format(
                    "Status code mismatch. Expected: %d, Actual: %d, Response: %s", 
                    expectedStatusCode, actualStatusCode, response.getBody().asPrettyString()));
            }
        });
        logger.info("Status code validation passed: {}", actualStatusCode);
    }
    
    /**
     * Validate response contains expected header
     */
    protected void validateHeader(Response response, String headerName, String expectedValue) {
        String actualValue = response.getHeader(headerName);
        Allure.step("Validate header: " + headerName + " = " + expectedValue, () -> {
            if (actualValue == null) {
                throw new AssertionError("Header '" + headerName + "' not found in response");
            }
            if (!actualValue.equals(expectedValue)) {
                throw new AssertionError(String.format(
                    "Header value mismatch for '%s'. Expected: '%s', Actual: '%s'", 
                    headerName, expectedValue, actualValue));
            }
        });
        logger.info("Header validation passed: {} = {}", headerName, actualValue);
    }
    
    /**
     * Log API request details for debugging
     */
    protected void logRequestDetails(String endpoint, String method, Object requestBody) {
        logger.info("API Request - Method: {}, Endpoint: {}", method, endpoint);
        if (requestBody != null) {
            logger.debug("Request Body: {}", requestBody.toString());
        }
    }
    
    /**
     * Log API response details for debugging
     */
    protected void logResponseDetails(Response response) {
        logger.info("API Response - Status: {}, Time: {}ms", 
            response.getStatusCode(), response.getTime());
        logger.debug("Response Body: {}", response.getBody().asPrettyString());
    }
}
