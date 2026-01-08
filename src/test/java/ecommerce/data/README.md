# Test Data Files Documentation

## Overview
This directory contains JSON test data files for data-driven testing in the E-Commerce Test Automation Framework.

## Files

### 1. **purchase order.json**
**Purpose:** Primary test data for positive purchase flow scenarios  
**Test Cases:** 3  
**Scenario Type:** Positive Testing  
**Usage:** End-to-end purchase workflow validation

**Test Coverage:**
- ZARA COAT 3 purchase flow
- ADIDAS ORIGINAL purchase flow  
- LAPTOP purchase flow

### 2. **error-validation.json**
**Purpose:** Test data for negative testing and error validation  
**Test Cases:** 3  
**Scenario Type:** Negative Testing  
**Usage:** Login error handling and validation

**Test Coverage:**
- Invalid credentials validation
- Wrong password handling
- Empty field validation

### 3. **test-data-schema.json**
**Purpose:** JSON Schema for test data validation  
**Type:** Schema Definition  
**Usage:** Validates structure and format of test data files

## JSON Structure

### Standard Test Data Format
```json
{
  "email": "user@example.com",           // Required: User email
  "password": "password123",             // Required: User password
  "product": "PRODUCT NAME",             // Required: Product to purchase
  "description": "Test case description", // Optional: Test description
  "testType": "positive|negative",       // Optional: Test type
  "priority": "high|medium|low"          // Optional: Test priority
}
```

### Error Validation Format
```json
{
  "email": "user@example.com",
  "password": "password123",
  "product": "PRODUCT NAME",
  "description": "Test case description",
  "testType": "negative",
  "priority": "high",
  "expectedError": "Expected error message"  // For negative tests
}
```

## Adding New Test Data

### Step 1: Create New JSON File
Create a new `.json` file in this directory following the standard format.

### Step 2: Define Test Scenarios
Add test case objects following the JSON structure above.

### Step 3: Update DataProvider
Update the test class DataProvider method to include the new file:
```java
@DataProvider
public Object[][] getNewTestData() throws IOException {
    List<HashMap<String, String>> data = 
        getJsonDataToMap("src/test/java/ecommerce.automation/data/your-new-file.json");
    return data.stream().map(d -> new Object[]{d}).toArray(Object[][]::new);
}
```

## Best Practices

### ✅ DO:
- Use descriptive test data file names
- Include test descriptions for clarity
- Validate JSON format before committing
- Use consistent property naming
- Document expected behaviors

### ❌ DON'T:
- Hardcode production credentials
- Use sensitive data in test files
- Create overly complex test data structures
- Duplicate test scenarios unnecessarily

## Data Validation

All JSON files should conform to the schema defined in `test-data-schema.json`. Validate your JSON using:

```bash
# Online validators
- https://www.jsonschemavalidator.net/
- https://jsonschemalint.com/

# VS Code extensions
- JSON Schema Validator
```

## Version Control

**Current Version:** 2.0  
**Last Updated:** January 2026  
**Maintained by:** Test Automation Team

## Related Documentation
- [README.md](../../../../README.md) - Framework overview
- [REFACTORING_SUMMARY.md](../../../../REFACTORING_SUMMARY.md) - Code changes
- [BaseTest.java](../../../ecommerce.automation/TestComponents/BaseTest.java) - Data provider implementation
