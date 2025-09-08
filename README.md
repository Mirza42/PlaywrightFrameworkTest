# Enterprise Playwright Test Automation Framework

## Overview

A comprehensive, scenario-based test automation framework built with Playwright and Java, designed for enterprise-grade applications with fail-fast capabilities and extensive reporting.

## Framework Architecture

### Core Components

- **BaseTest**: Abstract base class providing common test lifecycle management
- **Page Object Model**: Structured page objects for maintainable UI interactions
- **Configuration Management**: Centralized configuration handling with property files
- **Test Data Management**: JSON-based test data with provider pattern
- **Reporting**: Allure reporting with screenshots, videos, and detailed logs
- **Utilities**: Common utilities for reporting, data management, and validation

### Directory Structure

```
src/
├── main/java/com/enterprise/automation/
│   ├── core/           # Base test classes and framework core
│   ├── pages/          # Page Object Model classes
│   ├── utils/          # Utility classes
│   └── config/         # Configuration management
└── test/
    ├── java/com/enterprise/automation/tests/  # Test classes
    └── resources/      # Test data, configuration files
```

## Features

### 🚀 Enterprise-Grade Capabilities
- **Thread-safe execution** with ThreadLocal pattern
- **Fail-fast implementation** for rapid feedback
- **Comprehensive reporting** with Allure integration
- **Video recording** for failed tests
- **Screenshot capture** on failures
- **Structured logging** with different log levels

### 🎯 Test Scenarios Implemented

#### 1. Authentication Tests (`LoginTests.java`)
- Valid user login verification
- Locked user authentication handling
- Invalid credentials validation
- Error message verification

#### 2. Product Catalog Tests (`ProductBrowsingTests.java`)
- Product display verification
- Sorting functionality validation
- User logout verification
- Session management testing

#### 3. Shopping Cart Tests (`ShoppingCartTests.java`)
- Single product addition to cart
- Multiple products cart management
- Product removal from cart
- Cart state validation

#### 4. Checkout Process Tests (`CheckoutTests.java`)
- Complete end-to-end checkout flow
- Customer information validation
- Checkout cancellation handling
- Order completion verification

## Getting Started

### Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **Node.js** (for Playwright browser installation)

### Installation

1. **Clone the repository**
2. **Install Playwright browsers**:
   ```bash
   mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
   ```

3. **Run tests**:
   ```bash
   # Run all tests
   mvn clean test
   
   # Run specific test suite
   mvn clean test -Dtest=LoginTests
   
   # Run with specific browser
   mvn clean test -Dbrowser.type=firefox
   ```

### Configuration

#### Test Properties (`test.properties`)
```properties
browser.type=chrome
browser.headless=false
base.url=https://www.saucedemo.com
default.timeout=30000
record.video=true
fail.fast=false
```

#### Test Data (`users.json`, `products.json`, `orders.json`)
Structured JSON files containing test data for different scenarios.

## Test Execution

### Maven Commands

```bash
# Execute full test suite
mvn clean test

# Execute with Allure reporting
mvn clean test allure:report

# Execute specific tests
mvn clean test -Dtest=LoginTests#testValidLogin

# Execute with custom properties
mvn clean test -Dbrowser.headless=true -Drecord.video=false
```

### TestNG XML Configuration

Tests are organized in `testng.xml` with proper grouping and parameterization:
- Authentication Tests
- Product Catalog Tests  
- Shopping Cart Tests
- Checkout Process Tests

## Reporting

### Allure Reports
- **Rich HTML reports** with step-by-step execution details
- **Screenshots and videos** attached to failed tests
- **Test execution timeline** and statistics
- **Test categorization** by Epic, Feature, and Story

### Generate Reports
```bash
mvn allure:report
mvn allure:serve  # Opens report in browser
```

### Logging
- **Console output** with formatted messages
- **File-based logging** with rotation
- **Different log levels** for framework vs. application logs

## Best Practices Implemented

### 🏗️ Architectural Patterns
- **Page Object Model** for UI abstraction
- **Factory Pattern** for browser and page creation
- **Singleton Pattern** for configuration and utilities
- **Builder Pattern** for complex object creation

### 🔧 Code Quality
- **Clean code principles** with meaningful method names
- **Proper exception handling** with detailed error messages
- **Resource management** with automatic cleanup
- **Thread-safety** for parallel execution

### 📊 Enterprise Features
- **Configurable test environments**
- **Data-driven testing** with JSON test data
- **Comprehensive validation** with custom assertions
- **Fail-fast mechanisms** for quick feedback
- **Video recording** for debugging failed tests

## Test Data Management

Test data is externalized in JSON format for easy maintenance:

### Users (`users.json`)
```json
{
  "standard_user": {
    "username": "standard_user",
    "password": "secret_sauce"
  }
}
```

### Products (`products.json`)
Product catalog data with pricing and descriptions.

### Orders (`orders.json`)
Sample order data for checkout scenarios.

## Framework Extension

### Adding New Tests
1. Extend `BaseTest` class
2. Use appropriate `@Epic`, `@Feature`, `@Story` annotations
3. Implement page objects for new UI components
4. Add test data to JSON files as needed

### Adding New Page Objects
1. Extend `BasePage` class
2. Define locators as static final constants
3. Implement page-specific methods with `@Step` annotations
4. Return appropriate page objects for method chaining

### Custom Configuration
1. Add properties to `test.properties`
2. Update `ConfigurationManager` with getter methods
3. Use configuration in test classes via `config` instance

## Continuous Integration

Framework is designed for CI/CD integration:
- **Maven-based execution**
- **XML test results** for CI parsing  
- **Allure reports** for detailed analysis
- **Configurable via system properties**
- **Docker-ready** with headless execution

## Troubleshooting

### Common Issues
- **Browser not found**: Run `mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"`
- **Port conflicts**: Check if ports 4444, 5555 are available
- **Timeout issues**: Increase timeout values in configuration
- **Test data issues**: Verify JSON syntax and data validity

### Debug Mode
Enable debug logging by setting log level to DEBUG in `logback-test.xml`.

## Contributing

1. Follow existing code patterns and naming conventions
2. Add appropriate logging and error handling
3. Include comprehensive test coverage
4. Update documentation for new features
5. Ensure all tests pass before submitting changes

---

**Framework Version**: 1.0.0  
**Last Updated**: August 2025  
**Supported Browsers**: Chrome, Firefox, Safari (WebKit)
