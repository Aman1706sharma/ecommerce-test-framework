# E-Commerce Test Automation Framework

## Overview

This is a comprehensive, enterprise-grade test automation framework built using **Selenium WebDriver**, **TestNG**, and **Java 21**. The framework follows industry best practices including the **Page Object Model (POM)** design pattern, data-driven testing capabilities, and professional logging for reliable and maintainable test automation.

## 🏗️ Architecture

### Framework Structure
```
├── src/
│   ├── main/java/
│   │   └── ecommerce.automation/
│   │       ├── AbstractComponents/          # Base components and utilities
│   │       │   └── AbstractComponents.java  # Core page object base class
│   │       └── pageobjects/                 # Page Object Model classes
│   │           ├── LandingPage.java         # Authentication and application entry
│   │           ├── ProductCatalogue.java    # Product browsing and selection
│   │           ├── CartPage.java            # Shopping cart management
│   │           ├── CheckoutPage.java        # Checkout and payment processing
│   │           ├── ConfirmationPage.java    # Order confirmation handling
│   │           └── OrderPage.java           # Order history management
│   └── test/java/
│       └── ecommerce.automation/
│           ├── TestComponents/              # Test infrastructure components
│           │   ├── BaseTest.java            # Core test setup and utilities
│           │   ├── Listeners.java           # TestNG event listeners
│           │   └── Retry.java               # Test retry mechanisms
│           └── tests/                       # Test implementation classes
│               └── FirstPurchaseTest.java   # End-to-end purchase workflows
├── src/main/resources/
│   └── purchase order.json                 # Test data for data-driven testing
├── testng.xml                              # TestNG suite configuration
└── pom.xml                                 # Maven dependencies and build configuration
```

### Design Patterns Implemented

1. **Page Object Model (POM)**: Encapsulates web page elements and operations into reusable classes
2. **Abstract Factory Pattern**: AbstractComponents provides common functionality across page objects
3. **Data Provider Pattern**: JSON-based data-driven testing for scalable test scenarios
4. **Singleton Pattern**: WebDriver management for optimal resource utilization

## 🔧 Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| **Language** | Java | 21 LTS |
| **Build Tool** | Maven | 3.9.x |
| **Testing Framework** | TestNG | 7.10.2 |
| **Automation Tool** | Selenium WebDriver | 4.27.0 |
| **Browser Management** | WebDriverManager | 5.9.2 |
| **JSON Processing** | Jackson Databind | 2.18.2 |
| **Logging** | Java Util Logging | Built-in |

## 📋 Key Features

### 🎯 Core Capabilities
- **Cross-browser Testing**: Chrome, Firefox, Edge support with dynamic driver management
- **Data-driven Testing**: JSON-based test data management for scalable test scenarios
- **Comprehensive Logging**: Enterprise-level logging with detailed audit trails
- **Error Handling**: Robust exception handling with fallback mechanisms
- **Screenshot Capture**: Automatic screenshot capture on test failures
- **Retry Mechanisms**: Configurable test retry for improved stability

### 🔧 Advanced Features
- **Dynamic Element Handling**: Advanced wait strategies for reliable element interactions
- **JavaScript Execution**: Fallback JavaScript click mechanisms for problematic elements
- **Popup Management**: Intelligent popup detection and handling
- **Multi-environment Support**: Configurable environment-specific settings
- **Professional Documentation**: Comprehensive JavaDoc documentation throughout

## 🚀 Quick Start

### Prerequisites
- Java 21 LTS installed
- Maven 3.9.x or higher
- IDE (Eclipse, IntelliJ, VS Code) with TestNG plugin

### Installation & Setup

1. **Clone the Repository**
   ```bash
   git clone <repository-url>
   cd Nframework
   ```

2. **Install Dependencies**
   ```bash
   mvn clean install
   ```

3. **Configure Test Data**
   - Edit `src/main/resources/purchase order.json` with your test data
   - Update browser preferences in `BaseTest.java` if needed

4. **Run Tests**
   ```bash
   # Run all tests
   mvn test
   
   # Run specific test suite
   mvn test -DsuiteXmlFile=testng.xml
   
   # Run with specific browser
   mvn test -Dbrowser=chrome
   ```

## 📊 Test Execution

### Available Test Suites

1. **Purchase Flow Tests** (`FirstPurchaseTest.java`)
   - End-to-end purchase workflow validation
   - Data-driven testing with multiple product scenarios
   - Comprehensive error validation and reporting

2. **Error Validation Tests** (Optional)
   - Authentication error handling
   - Product availability validation
   - Payment processing error scenarios

### Test Data Management

The framework supports JSON-based test data management:

```json
[
  {
    "email": "user@example.com",
    "password": "password123",
    "product": "ZARA COAT 3"
  },
  {
    "email": "user@example.com",
    "password": "password123",
    "product": "ADIDAS ORIGINAL"
  }
]
```

## 🔧 Configuration

### Browser Configuration
```java
// BaseTest.java - Browser initialization
public WebDriver initializeDriver() throws IOException {
    // Supports: chrome, firefox, edge
    String browserName = System.getProperty("browser", "chrome");
    // Additional configuration...
}
```

### TestNG Configuration
```xml
<!-- testng.xml -->
<suite name="Purchase Test Suite">
    <test name="Purchase Flow">
        <classes>
            <class name="ecommerce.automation.tests.FirstPurchaseTest"/>
        </classes>
    </test>
</suite>
```

## 📈 Reporting

### Built-in Reporting Features
- **TestNG Reports**: Comprehensive HTML reports with test results
- **Screenshot Capture**: Automatic screenshot on failures
- **Detailed Logging**: Enterprise-level logging with timestamps
- **Execution Metrics**: Test execution time and performance data

### Report Locations
- TestNG Reports: `test-output/index.html`
- Screenshots: `reports/` directory
- Console Logs: Real-time execution feedback

## 🔍 Page Object Classes

### Core Page Objects

1. **LandingPage** - Authentication and Application Entry
   - User login with comprehensive error handling
   - Multi-strategy error detection
   - Post-login popup management

2. **ProductCatalogue** - Product Browsing and Selection
   - Product search and filtering
   - Add to cart functionality with validation
   - Product availability verification

3. **CartPage** - Shopping Cart Management
   - Cart content verification
   - Product quantity management
   - Checkout navigation

4. **CheckoutPage** - Payment and Checkout Processing
   - Dynamic country selection
   - Order submission with fallback mechanisms
   - Form validation

5. **ConfirmationPage** - Order Confirmation
   - Success message validation
   - Order ID extraction
   - Confirmation status verification

## 🧪 Best Practices Implemented

### Code Quality
- **Professional Documentation**: Comprehensive JavaDoc for all classes and methods
- **Error Handling**: Try-catch blocks with meaningful error messages
- **Logging Strategy**: Detailed logging for debugging and audit trails
- **Code Reusability**: Abstract components for shared functionality

### Test Reliability
- **Dynamic Waits**: WebDriverWait with expected conditions
- **Element Interaction**: Multiple interaction strategies (click, JavaScript)
- **Data Validation**: Comprehensive input validation
- **Retry Mechanisms**: Configurable retry for flaky tests

### Maintainability
- **Modular Design**: Separated concerns with clear class responsibilities
- **Configuration Management**: Centralized configuration handling
- **Version Control**: Professional code structure for team collaboration
- **Documentation**: README and inline documentation for easy onboarding

## 🐛 Troubleshooting

### Common Issues and Solutions

1. **Browser Driver Issues**
   ```java
   // WebDriverManager automatically handles driver downloads
   // No manual driver management required
   ```

2. **Element Not Found Exceptions**
   ```java
   // Framework includes comprehensive wait strategies
   // Custom waits implemented in AbstractComponents
   ```

3. **Test Data Issues**
   ```java
   // Validate JSON structure in purchase order.json
   // Ensure product names match application catalog
   ```

## 📞 Support

### Getting Help
- Review the comprehensive JavaDoc documentation
- Check the detailed logging output for debugging information
- Refer to the troubleshooting section above
- Contact the automation team for framework-specific questions

## 📄 License

This framework is designed for enterprise use and follows industry best practices for test automation. All code is professionally documented and maintained for scalability and reliability.

---

**Framework Version**: 2.0  
**Last Updated**: January 2026  
**Maintained by**: Automation Team  
**Documentation Level**: Enterprise Grade