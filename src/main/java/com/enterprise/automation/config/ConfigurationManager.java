package com.enterprise.automation.config;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.builder.fluent.Configurations;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuration Manager for handling test environment configurations
 */
public class ConfigurationManager {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigurationManager.class);
    private static ConfigurationManager instance;
    private Configuration config;
    
    private ConfigurationManager() {
        loadConfiguration();
    }
    
    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }
    
    private void loadConfiguration() {
        try {
            Configurations configs = new Configurations();
            config = configs.properties("test.properties");
            logger.info("Configuration loaded successfully");
        } catch (ConfigurationException e) {
            logger.warn("Could not load configuration file, using defaults: {}", e.getMessage());
            setDefaults();
        }
    }
    
    private void setDefaults() {
        // Set default values when configuration file is not available
        System.setProperty("browser.type", "chrome");
        System.setProperty("browser.headless", "false");
        System.setProperty("base.url", "https://www.saucedemo.com");
        System.setProperty("default.timeout", "30000");
        System.setProperty("navigation.timeout", "60000");
        System.setProperty("viewport.width", "1920");
        System.setProperty("viewport.height", "1080");
        System.setProperty("locale", "en-US");
        System.setProperty("slow.motion", "0");
        System.setProperty("record.video", "false");
        System.setProperty("fail.fast", "false");
        
        // API Configuration defaults
        System.setProperty("api.base.uri", "https://jsonplaceholder.typicode.com");
        System.setProperty("api.timeout", "30000");
        System.setProperty("api.connection.timeout", "10000");
        System.setProperty("api.socket.timeout", "30000");
        System.setProperty("api.retry.count", "3");
        System.setProperty("api.log.requests", "true");
        System.setProperty("api.log.responses", "true");
        System.setProperty("api.validate.ssl", "false");
    }
    
    public String getBrowserType() {
        return getProperty("browser.type", "chrome");
    }
    
    public boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("browser.headless", "false"));
    }
    
    public String getBaseUrl() {
        return getProperty("base.url", "https://www.saucedemo.com");
    }
    
    public double getDefaultTimeout() {
        return Double.parseDouble(getProperty("default.timeout", "30000"));
    }
    
    public double getNavigationTimeout() {
        return Double.parseDouble(getProperty("navigation.timeout", "60000"));
    }
    
    public int getViewportWidth() {
        return Integer.parseInt(getProperty("viewport.width", "1920"));
    }
    
    public int getViewportHeight() {
        return Integer.parseInt(getProperty("viewport.height", "1080"));
    }
    
    public String getLocale() {
        return getProperty("locale", "en-US");
    }
    
    public double getSlowMotion() {
        return Double.parseDouble(getProperty("slow.motion", "0"));
    }
    
    public boolean shouldRecordVideo() {
        return Boolean.parseBoolean(getProperty("record.video", "false"));
    }
    
    public boolean isFailFastEnabled() {
        return Boolean.parseBoolean(getProperty("fail.fast", "false"));
    }
    
    // API Configuration Methods
    public String getApiBaseUri() {
        return getProperty("api.base.uri", "https://jsonplaceholder.typicode.com");
    }
    
    public int getApiTimeout() {
        return Integer.parseInt(getProperty("api.timeout", "30000"));
    }
    
    public int getApiConnectionTimeout() {
        return Integer.parseInt(getProperty("api.connection.timeout", "10000"));
    }
    
    public int getApiSocketTimeout() {
        return Integer.parseInt(getProperty("api.socket.timeout", "30000"));
    }
    
    public int getApiRetryCount() {
        return Integer.parseInt(getProperty("api.retry.count", "3"));
    }
    
    public boolean shouldLogRequests() {
        return Boolean.parseBoolean(getProperty("api.log.requests", "true"));
    }
    
    public boolean shouldLogResponses() {
        return Boolean.parseBoolean(getProperty("api.log.responses", "true"));
    }
    
    public boolean shouldValidateSsl() {
        return Boolean.parseBoolean(getProperty("api.validate.ssl", "false"));
    }
    
    private String getProperty(String key, String defaultValue) {
        if (config != null) {
            return config.getString(key, defaultValue);
        }
        return System.getProperty(key, defaultValue);
    }
    
    public String getEnvironment() {
        return getProperty("test.environment", "demo");
    }
}
