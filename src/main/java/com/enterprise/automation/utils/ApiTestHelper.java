package com.enterprise.automation.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Allure;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * API Test Helper utility class providing common operations for API testing
 * Including JSON manipulation, response validation, and data extraction
 */
public class ApiTestHelper {
    
    private static final Logger logger = LoggerFactory.getLogger(ApiTestHelper.class);
    private static ApiTestHelper instance;
    private final ObjectMapper objectMapper;
    
    private ApiTestHelper() {
        objectMapper = new ObjectMapper();
    }
    
    public static ApiTestHelper getInstance() {
        if (instance == null) {
            synchronized (ApiTestHelper.class) {
                if (instance == null) {
                    instance = new ApiTestHelper();
                }
            }
        }
        return instance;
    }
    
    /**
     * Convert object to JSON string
     */
    public String toJsonString(Object object) {
        try {
            String json = objectMapper.writeValueAsString(object);
            logger.debug("Object converted to JSON: {}", json);
            return json;
        } catch (JsonProcessingException e) {
            logger.error("Failed to convert object to JSON", e);
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }
    
    /**
     * Parse JSON string to specified class
     */
    public <T> T fromJsonString(String json, Class<T> clazz) {
        try {
            T object = objectMapper.readValue(json, clazz);
            logger.debug("JSON converted to object of type: {}", clazz.getSimpleName());
            return object;
        } catch (JsonProcessingException e) {
            logger.error("Failed to parse JSON to object", e);
            throw new RuntimeException("Failed to parse JSON to object", e);
        }
    }
    
    /**
     * Extract value from JSON response using JsonPath
     */
    public <T> T extractJsonValue(Response response, String jsonPath) {
        try {
            JsonPath json = response.jsonPath();
            T value = json.get(jsonPath);
            logger.debug("Extracted value from path '{}': {}", jsonPath, value);
            return value;
        } catch (Exception e) {
            logger.error("Failed to extract value from JSON path: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract value from JSON path: " + jsonPath, e);
        }
    }
    
    /**
     * Extract list of values from JSON response using JsonPath
     */
    public <T> List<T> extractJsonList(Response response, String jsonPath) {
        try {
            JsonPath json = response.jsonPath();
            List<T> values = json.getList(jsonPath);
            logger.debug("Extracted list from path '{}': {} items", jsonPath, values.size());
            return values;
        } catch (Exception e) {
            logger.error("Failed to extract list from JSON path: {}", jsonPath, e);
            throw new RuntimeException("Failed to extract list from JSON path: " + jsonPath, e);
        }
    }
    
    /**
     * Validate JSON response contains expected field
     */
    public void validateJsonField(Response response, String fieldPath, Object expectedValue) {
        Allure.step("Validate JSON field: " + fieldPath + " = " + expectedValue, () -> {
            Object actualValue = extractJsonValue(response, fieldPath);
            if (actualValue == null) {
                throw new AssertionError("Field '" + fieldPath + "' not found in JSON response");
            }
            if (!actualValue.equals(expectedValue)) {
                throw new AssertionError(String.format(
                    "JSON field value mismatch for '%s'. Expected: '%s', Actual: '%s'", 
                    fieldPath, expectedValue, actualValue));
            }
        });
        logger.info("JSON field validation passed: {} = {}", fieldPath, expectedValue);
    }
    
    /**
     * Validate JSON response field is not null
     */
    public void validateJsonFieldNotNull(Response response, String fieldPath) {
        Allure.step("Validate JSON field is not null: " + fieldPath, () -> {
            Object value = extractJsonValue(response, fieldPath);
            if (value == null) {
                throw new AssertionError("Field '" + fieldPath + "' is null in JSON response");
            }
        });
        logger.info("JSON field not null validation passed: {}", fieldPath);
    }
    
    /**
     * Validate JSON response field exists
     */
    public void validateJsonFieldExists(Response response, String fieldPath) {
        Allure.step("Validate JSON field exists: " + fieldPath, () -> {
            try {
                JsonPath json = response.jsonPath();
                json.get(fieldPath);
            } catch (Exception e) {
                throw new AssertionError("Field '" + fieldPath + "' does not exist in JSON response");
            }
        });
        logger.info("JSON field existence validation passed: {}", fieldPath);
    }
    
    /**
     * Validate JSON array size
     */
    public void validateJsonArraySize(Response response, String arrayPath, int expectedSize) {
        Allure.step("Validate JSON array size: " + arrayPath + " size = " + expectedSize, () -> {
            List<Object> array = extractJsonList(response, arrayPath);
            int actualSize = array.size();
            if (actualSize != expectedSize) {
                throw new AssertionError(String.format(
                    "JSON array size mismatch for '%s'. Expected: %d, Actual: %d", 
                    arrayPath, expectedSize, actualSize));
            }
        });
        logger.info("JSON array size validation passed: {} size = {}", arrayPath, expectedSize);
    }
    
    /**
     * Validate JSON array is not empty
     */
    public void validateJsonArrayNotEmpty(Response response, String arrayPath) {
        Allure.step("Validate JSON array is not empty: " + arrayPath, () -> {
            List<Object> array = extractJsonList(response, arrayPath);
            if (array.isEmpty()) {
                throw new AssertionError("JSON array '" + arrayPath + "' is empty");
            }
        });
        logger.info("JSON array not empty validation passed: {}", arrayPath);
    }
    
    /**
     * Validate JSON response contains all required fields
     */
    public void validateRequiredFields(Response response, List<String> requiredFields) {
        Allure.step("Validate required JSON fields: " + requiredFields, () -> {
            for (String field : requiredFields) {
                validateJsonFieldExists(response, field);
            }
        });
        logger.info("All required fields validation passed: {}", requiredFields);
    }
    
    /**
     * Validate JSON response schema structure
     */
    public void validateJsonStructure(Response response, Map<String, Class<?>> expectedStructure) {
        Allure.step("Validate JSON structure", () -> {
            JsonPath json = response.jsonPath();
            for (Map.Entry<String, Class<?>> entry : expectedStructure.entrySet()) {
                String fieldPath = entry.getKey();
                Class<?> expectedType = entry.getValue();
                
                Object value = json.get(fieldPath);
                if (value == null) {
                    throw new AssertionError("Required field '" + fieldPath + "' not found in response");
                }
                
                if (!expectedType.isInstance(value)) {
                    throw new AssertionError(String.format(
                        "Field '%s' type mismatch. Expected: %s, Actual: %s",
                        fieldPath, expectedType.getSimpleName(), value.getClass().getSimpleName()));
                }
            }
        });
        logger.info("JSON structure validation passed for {} fields", expectedStructure.size());
    }
    
    /**
     * Create a pretty-formatted JSON string for logging
     */
    public String prettyFormatJson(String json) {
        try {
            JsonNode jsonNode = objectMapper.readTree(json);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
        } catch (JsonProcessingException e) {
            logger.warn("Failed to pretty format JSON, returning original: {}", e.getMessage());
            return json;
        }
    }
    
    /**
     * Validate response time is within performance threshold
     */
    public void validatePerformance(Response response, long maxResponseTimeMs) {
        long responseTime = response.getTime();
        Allure.step("Validate API performance: " + responseTime + "ms (max: " + maxResponseTimeMs + "ms)", () -> {
            if (responseTime > maxResponseTimeMs) {
                throw new AssertionError(String.format(
                    "API performance threshold exceeded. Expected: <%d ms, Actual: %d ms",
                    maxResponseTimeMs, responseTime));
            }
        });
        logger.info("Performance validation passed: {}ms (threshold: {}ms)", responseTime, maxResponseTimeMs);
    }
    
    /**
     * Extract all field names from JSON response
     */
    public List<String> extractFieldNames(Response response) {
        try {
            JsonPath json = response.jsonPath();
            Map<String, Object> responseMap = json.getMap("");
            List<String> fieldNames = List.copyOf(responseMap.keySet());
            logger.debug("Extracted field names: {}", fieldNames);
            return fieldNames;
        } catch (Exception e) {
            logger.error("Failed to extract field names from response", e);
            throw new RuntimeException("Failed to extract field names from response", e);
        }
    }
    
    /**
     * Validate JSON response against multiple criteria
     */
    public void validateJsonResponse(Response response, Map<String, Object> validationCriteria) {
        Allure.step("Validate JSON response against criteria", () -> {
            for (Map.Entry<String, Object> criterion : validationCriteria.entrySet()) {
                String fieldPath = criterion.getKey();
                Object expectedValue = criterion.getValue();
                validateJsonField(response, fieldPath, expectedValue);
            }
        });
        logger.info("JSON response validation passed for {} criteria", validationCriteria.size());
    }
    
    /**
     * Generate test data for API requests
     */
    public Map<String, Object> generateTestData(String dataType) {
        // This would integrate with your TestDataProvider
        // Implementation depends on your specific test data requirements
        logger.info("Generating test data for type: {}", dataType);
        return Map.of();
    }
    
    /**
     * Mask sensitive data in logs
     */
    public String maskSensitiveData(String json, List<String> sensitiveFields) {
        String maskedJson = json;
        for (String field : sensitiveFields) {
            maskedJson = maskedJson.replaceAll(
                "(\"" + field + "\"\\s*:\\s*\")[^\"]*(\"),",
                "$1***$2");
        }
        return maskedJson;
    }
}
