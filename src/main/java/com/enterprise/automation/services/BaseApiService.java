package com.enterprise.automation.services;

import com.enterprise.automation.utils.ApiTestHelper;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base service class providing common functionality for all API services
 * Follows the Page Object Model pattern adapted for API testing
 */
public abstract class BaseApiService {
    
    protected static final Logger logger = LoggerFactory.getLogger(BaseApiService.class);
    protected final ApiTestHelper apiHelper;
    
    public BaseApiService() {
        this.apiHelper = ApiTestHelper.getInstance();
    }
    
    /**
     * Execute GET request with Allure step logging
     */
    protected Response executeGet(RequestSpecification requestSpec, String endpoint, String stepDescription) {
        return Allure.step(stepDescription, () -> {
            logger.info("Executing GET request to: {}", endpoint);
            Response response = requestSpec.get(endpoint);
            logResponse(response);
            return response;
        });
    }
    
    /**
     * Execute POST request with Allure step logging
     */
    protected Response executePost(RequestSpecification requestSpec, String endpoint, Object requestBody, String stepDescription) {
        return Allure.step(stepDescription, () -> {
            logger.info("Executing POST request to: {}", endpoint);
            if (requestBody != null) {\n                logger.debug(\"Request body: {}\", apiHelper.toJsonString(requestBody));\n            }\n            Response response = requestSpec.body(requestBody).post(endpoint);\n            logResponse(response);\n            return response;\n        });\n    }\n    \n    /**\n     * Execute PUT request with Allure step logging\n     */\n    protected Response executePut(RequestSpecification requestSpec, String endpoint, Object requestBody, String stepDescription) {\n        return Allure.step(stepDescription, () -> {\n            logger.info(\"Executing PUT request to: {}\", endpoint);\n            if (requestBody != null) {\n                logger.debug(\"Request body: {}\", apiHelper.toJsonString(requestBody));\n            }\n            Response response = requestSpec.body(requestBody).put(endpoint);\n            logResponse(response);\n            return response;\n        });\n    }\n    \n    /**\n     * Execute PATCH request with Allure step logging\n     */\n    protected Response executePatch(RequestSpecification requestSpec, String endpoint, Object requestBody, String stepDescription) {\n        return Allure.step(stepDescription, () -> {\n            logger.info(\"Executing PATCH request to: {}\", endpoint);\n            if (requestBody != null) {\n                logger.debug(\"Request body: {}\", apiHelper.toJsonString(requestBody));\n            }\n            Response response = requestSpec.body(requestBody).patch(endpoint);\n            logResponse(response);\n            return response;\n        });\n    }\n    \n    /**\n     * Execute DELETE request with Allure step logging\n     */\n    protected Response executeDelete(RequestSpecification requestSpec, String endpoint, String stepDescription) {\n        return Allure.step(stepDescription, () -> {\n            logger.info(\"Executing DELETE request to: {}\", endpoint);\n            Response response = requestSpec.delete(endpoint);\n            logResponse(response);\n            return response;\n        });\n    }\n    \n    /**\n     * Log response details for debugging\n     */\n    private void logResponse(Response response) {\n        logger.info(\"Response status: {}, Time: {}ms\", \n            response.getStatusCode(), response.getTime());\n        logger.debug(\"Response body: {}\", response.getBody().asPrettyString());\n    }\n    \n    /**\n     * Validate basic response requirements\n     */\n    protected void validateBasicResponse(Response response, int expectedStatusCode) {\n        Allure.step(\"Validate basic response\", () -> {\n            if (response.getStatusCode() != expectedStatusCode) {\n                throw new AssertionError(String.format(\n                    \"Unexpected status code. Expected: %d, Actual: %d, Response: %s\",\n                    expectedStatusCode, response.getStatusCode(), response.getBody().asPrettyString()));\n            }\n            \n            String contentType = response.getHeader(\"Content-Type\");\n            if (contentType != null && !contentType.contains(\"application/json\")) {\n                logger.warn(\"Response Content-Type is not JSON: {}\", contentType);\n            }\n        });\n    }\n    \n    /**\n     * Build endpoint URL with path parameters\n     */\n    protected String buildEndpoint(String baseEndpoint, Object... pathParams) {\n        String endpoint = baseEndpoint;\n        for (Object param : pathParams) {\n            endpoint = endpoint.replaceFirst(\"\\\\{[^}]+\\\\}\", String.valueOf(param));\n        }\n        logger.debug(\"Built endpoint: {}\", endpoint);\n        return endpoint;\n    }\n}"