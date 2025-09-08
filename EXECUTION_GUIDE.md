# Test Execution Guide

## Enterprise Playwright Test Framework - Execution Instructions

### Quick Start

1. **Setup Environment**
   ```bash
   # Ensure Java 17+ and Maven 3.8+ are installed
   java -version
   mvn -version
   ```

2. **Install Playwright Browsers**
   ```bash
   mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
   ```

3. **Run All Tests**
   ```bash
   mvn clean test
   ```

### Test Execution Options

#### 1. Execute Complete Test Suite
```bash
# Run all tests with default configuration
mvn clean test

# Run tests in headless mode
mvn clean test -Dbrowser.headless=true

# Run tests with video recording
mvn clean test -Drecord.video=true
```

#### 2. Execute Specific Test Classes
```bash
# Run only login tests
mvn clean test -Dtest=LoginTests

# Run only shopping cart tests
mvn clean test -Dtest=ShoppingCartTests

# Run only checkout tests
mvn clean test -Dtest=CheckoutTests

# Run demo showcase tests
mvn clean test -Dtest=SauceLabsDemoTests
```

#### 3. Execute Specific Test Methods
```bash
# Run single test method
mvn clean test -Dtest=LoginTests#testValidLogin

# Run multiple specific tests
mvn clean test -Dtest=LoginTests#testValidLogin,ShoppingCartTests#testAddSingleProductToCart
```

#### 4. Browser-Specific Execution
```bash
# Run with Chrome (default)
mvn clean test -Dbrowser.type=chrome

# Run with Firefox
mvn clean test -Dbrowser.type=firefox

# Run with Safari (macOS only)
mvn clean test -Dbrowser.type=safari
```

#### 5. Environment-Specific Execution
```bash
# Run against different environment
mvn clean test -Dbase.url=https://your-test-environment.com

# Run with custom timeout
mvn clean test -Ddefault.timeout=45000

# Run with fail-fast enabled
mvn clean test -Dfail.fast=true
```

### Advanced Execution Scenarios

#### Parallel Execution
```bash
# Run tests in parallel (configure in testng.xml)
mvn clean test -DparallelMode=classes -DthreadCount=3
```

#### Debug Mode
```bash
# Run with detailed logging
mvn clean test -Dlog.level=DEBUG

# Run with slower execution for debugging
mvn clean test -Dslow.motion=1000
```

#### CI/CD Pipeline Execution
```bash
# Headless execution suitable for CI
mvn clean test -Dbrowser.headless=true -Drecord.video=false -Dfail.fast=true
```

### Test Scenarios Overview

#### 1. Authentication Tests (`LoginTests`)
- **testValidLogin**: Validates successful login with standard user
- **testLockedOutUserLogin**: Validates proper handling of locked user
- **testInvalidCredentialsLogin**: Validates error handling for invalid credentials

```bash
mvn clean test -Dtest=LoginTests
```

#### 2. Product Browsing Tests (`ProductBrowsingTests`)
- **testProductsDisplayed**: Validates product catalog display
- **testProductSorting**: Validates sorting functionality
- **testUserLogout**: Validates logout and session management

```bash
mvn clean test -Dtest=ProductBrowsingTests
```

#### 3. Shopping Cart Tests (`ShoppingCartTests`)
- **testAddSingleProductToCart**: Validates adding single product
- **testAddMultipleProductsToCart**: Validates adding multiple products
- **testRemoveProductFromCart**: Validates product removal

```bash
mvn clean test -Dtest=ShoppingCartTests
```

#### 4. Checkout Tests (`CheckoutTests`)
- **testCompleteCheckoutProcess**: Validates end-to-end checkout
- **testCheckoutValidationEmptyFields**: Validates form validation
- **testCancelCheckout**: Validates checkout cancellation

```bash
mvn clean test -Dtest=CheckoutTests
```

#### 5. Demo Tests (`SauceLabsDemoTests`)
- **testCompleteUserJourney**: Full end-to-end user journey
- **testPerformanceUserJourney**: Performance testing with slow user
- **testProblemUserScenarios**: Error handling with problem user
- **testFrameworkCapabilities**: Framework validation tests
- **testDataDrivenProductScenarios**: Data-driven testing demonstration

```bash
mvn clean test -Dtest=SauceLabsDemoTests
```

### Report Generation

#### Generate Allure Reports
```bash
# Generate and serve Allure report
mvn allure:report allure:serve

# Just generate report (opens manually)
mvn allure:report
```

#### View Reports
- **Allure Report**: `target/site/allure-maven-plugin/index.html`
- **TestNG Report**: `target/surefire-reports/index.html`
- **Logs**: `test-results/logs/test-execution.log`

### Test Data Configuration

Tests use the following data sources:

#### Users (`src/test/resources/users.json`)
- `standard_user`: Normal user account
- `locked_out_user`: Locked user account
- `problem_user`: User with UI issues
- `performance_glitch_user`: Slow performance user

#### Products (`src/test/resources/products.json`)
- Comprehensive product catalog data
- Product IDs, names, prices, descriptions

#### Configuration (`src/test/resources/test.properties`)
- Browser settings
- Timeouts and wait configurations
- Application URLs
- Feature toggles

### Troubleshooting

#### Common Issues and Solutions

1. **Browser Installation Issues**
   ```bash
   # Reinstall browsers
   mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install --force"
   ```

2. **Port Conflicts**
   ```bash
   # Check for port conflicts
   netstat -an | grep :4444
   ```

3. **Timeout Issues**
   ```bash
   # Increase timeouts
   mvn clean test -Ddefault.timeout=60000 -Dnavigation.timeout=90000
   ```

4. **Memory Issues**
   ```bash
   # Increase heap size
   export MAVEN_OPTS="-Xmx2g -XX:MaxMetaspaceSize=512m"
   mvn clean test
   ```

### Performance Testing

#### Load Testing Configuration
```bash
# Run with performance user
mvn clean test -Dtest=SauceLabsDemoTests#testPerformanceUserJourney

# Monitor execution time
mvn clean test -Dtest=SauceLabsDemoTests -Dslow.motion=500
```

#### Stress Testing
```bash
# Run tests multiple times
for i in {1..10}; do mvn clean test -Dtest=LoginTests; done
```

### Best Practices for Test Execution

#### 1. Pre-Execution Checklist
- [ ] Environment connectivity verified
- [ ] Test data prepared and validated
- [ ] Browser dependencies installed
- [ ] Configuration files reviewed

#### 2. During Execution
- Monitor console output for errors
- Check resource utilization
- Verify test artifacts generation

#### 3. Post-Execution
- Review generated reports
- Analyze failure patterns
- Archive test artifacts
- Update documentation

### Integration with CI/CD

#### Jenkins Pipeline Example
```groovy
pipeline {
    agent any
    stages {
        stage('Setup') {
            steps {
                sh 'mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn clean test -Dbrowser.headless=true'
            }
        }
        stage('Report') {
            steps {
                allure includeProperties: false, jdk: '', results: [[path: 'target/allure-results']]
            }
        }
    }
}
```

#### GitHub Actions Example
```yaml
name: Playwright Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
      - run: mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
      - run: mvn clean test -Dbrowser.headless=true
```

### Support and Maintenance

#### Log Analysis
```bash
# View real-time logs
tail -f test-results/logs/test-execution.log

# Search for errors
grep -i error test-results/logs/test-execution.log
```

#### Framework Updates
```bash
# Update dependencies
mvn versions:display-dependency-updates

# Update Playwright
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

---

**Framework Version**: 1.0.0  
**Last Updated**: August 2025  
**Contact**: Enterprise Automation Team
