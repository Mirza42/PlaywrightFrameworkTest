package com.enterprise.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Test Data Provider for managing test data from JSON files
 */
public class TestDataProvider {
    
    private static final Logger logger = LoggerFactory.getLogger(TestDataProvider.class);
    private static TestDataProvider instance;
    private final ObjectMapper objectMapper;
    private final Map<String, JsonNode> testDataCache;
    
    private TestDataProvider() {
        objectMapper = new ObjectMapper();
        testDataCache = new HashMap<>();
        loadTestData();
    }
    
    public static TestDataProvider getInstance() {
        if (instance == null) {
            synchronized (TestDataProvider.class) {
                if (instance == null) {
                    instance = new TestDataProvider();
                }
            }
        }
        return instance;
    }
    
    private void loadTestData() {
        loadTestDataFile("users.json");
        loadTestDataFile("products.json");
        loadTestDataFile("orders.json");
        logger.info("Test data loaded successfully");
    }
    
    private void loadTestDataFile(String fileName) {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream != null) {
                JsonNode jsonNode = objectMapper.readTree(inputStream);
                testDataCache.put(fileName, jsonNode);
                logger.debug("Loaded test data file: {}", fileName);
            } else {
                logger.warn("Test data file not found: {}", fileName);
            }
        } catch (IOException e) {
            logger.error("Error loading test data file: {}", fileName, e);
        }
    }
    
    public JsonNode getTestData(String fileName) {
        return testDataCache.get(fileName);
    }
    
    public String getUserCredential(String userType, String field) {
        JsonNode usersData = getTestData("users.json");
        if (usersData != null && usersData.has(userType)) {
            return usersData.get(userType).get(field).asText();
        }
        throw new RuntimeException("User data not found for type: " + userType + ", field: " + field);
    }
    
    public String getStandardUsername() {
        return getUserCredential("standard_user", "username");
    }
    
    public String getStandardPassword() {
        return getUserCredential("standard_user", "password");
    }
    
    public String getLockedUsername() {
        return getUserCredential("locked_out_user", "username");
    }
    
    public String getProblemUsername() {
        return getUserCredential("problem_user", "username");
    }
    
    public String getPerformanceUsername() {
        return getUserCredential("performance_glitch_user", "username");
    }
}
