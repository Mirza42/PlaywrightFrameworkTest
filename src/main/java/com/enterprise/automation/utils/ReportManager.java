package com.enterprise.automation.utils;

import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Report Manager for handling test reporting and metrics
 */
public class ReportManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportManager.class);
    private static ReportManager instance;
    private final Map<String, LocalDateTime> testStartTimes;
    private int totalTests = 0;
    private int passedTests = 0;
    private int failedTests = 0;
    private int skippedTests = 0;
    
    private ReportManager() {
        testStartTimes = new HashMap<>();
    }
    
    public static ReportManager getInstance() {
        if (instance == null) {
            synchronized (ReportManager.class) {
                if (instance == null) {
                    instance = new ReportManager();
                }
            }
        }
        return instance;
    }
    
    public void startTest(String testName) {
        testStartTimes.put(testName, LocalDateTime.now());
        totalTests++;
        logger.info("Started test: {} at {}", testName, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
    
    public void endTest(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        LocalDateTime startTime = testStartTimes.get(testName);
        LocalDateTime endTime = LocalDateTime.now();
        
        if (startTime != null) {
            long duration = java.time.Duration.between(startTime, endTime).toMillis();
            Allure.addAttachment("Test Duration", duration + " ms");
        }
        
        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                passedTests++;
                logger.info("Test PASSED: {}", testName);
                break;
            case ITestResult.FAILURE:
                failedTests++;
                logger.error("Test FAILED: {}", testName);
                if (result.getThrowable() != null) {
                    Allure.addAttachment("Error Details", result.getThrowable().getMessage());
                }
                break;
            case ITestResult.SKIP:
                skippedTests++;
                logger.warn("Test SKIPPED: {}", testName);
                break;
        }
        
        testStartTimes.remove(testName);
    }
    
    public void generateReport() {
        logger.info("=== TEST EXECUTION SUMMARY ===");
        logger.info("Total Tests: {}", totalTests);
        logger.info("Passed: {}", passedTests);
        logger.info("Failed: {}", failedTests);
        logger.info("Skipped: {}", skippedTests);
        
        if (totalTests > 0) {
            double passRate = (double) passedTests / totalTests * 100;
            logger.info("Pass Rate: {:.2f}%", passRate);
        }
        
        logger.info("Report generated at: {}", 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }
    
    public int getTotalTests() { return totalTests; }
    public int getPassedTests() { return passedTests; }
    public int getFailedTests() { return failedTests; }
    public int getSkippedTests() { return skippedTests; }
}
