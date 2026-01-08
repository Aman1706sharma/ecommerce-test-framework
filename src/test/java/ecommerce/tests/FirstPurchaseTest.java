package ecommerce.automation.tests;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Logger;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import ecommerce.automation.TestComponents.BaseTest;
import ecommerce.automation.pageobjects.CartPage;
import ecommerce.automation.pageobjects.CheckoutPage;
import ecommerce.automation.pageobjects.ConfirmationPage;
import ecommerce.automation.pageobjects.ProductCatalogue;

/**
 * FirstPurchaseTest - End-to-End Purchase Flow Test Suite
 * 
 * This test class validates the complete e-commerce purchase workflow including:
 * - User authentication and login functionality
 * - Product catalog browsing and selection
 * - Shopping cart management and validation
 * - Checkout process with address selection
 * - Order placement and confirmation
 * - Data-driven testing with multiple product scenarios
 * 
 * The class implements comprehensive test scenarios using both hardcoded
 * and data-driven approaches for thorough validation coverage.
 * 
 * Test Coverage:
 * - Positive purchase flow scenarios
 * - Data-driven testing with JSON test data
 * - Error handling and validation
 * - Cross-browser compatibility (via inherited BaseTest)
 * 
 * @author Test Automation Team
 * @version 2.0
 * @since 2026-01-08
 */
public class FirstPurchaseTest extends BaseTest {
    
    // Class-level constants
    private static final String SUCCESS_CONFIRMATION_MESSAGE = "THANKYOU FOR THE ORDER.";
    private static final String TEST_COUNTRY = "india";
    private static final Logger LOGGER = Logger.getLogger(FirstPurchaseTest.class.getName());
    
    /**
     * Test Case: End-to-End Purchase Flow with Hardcoded Data
     * 
     * This test validates the complete purchase workflow using predefined test data.
     * It serves as a smoke test for the core purchase functionality and provides
     * a reliable baseline for system validation.
     * 
     * Test Steps:
     * 1. Login with valid credentials
     * 2. Add specific product to cart
     * 3. Verify product appears in cart
     * 4. Proceed through checkout process
     * 5. Select shipping country
     * 6. Submit order and verify confirmation
     * 
     * @throws IOException if application launch fails
     * @throws InterruptedException if thread operations are interrupted
     */
    @Test(groups = {"Purchase", "Smoke"}, 
          description = "Validates complete purchase flow with hardcoded test data")
    public void submitOrderWithHardcodedData() throws IOException, InterruptedException {
        
        // Test data constants
        final String testEmail = "rahulshetty@gmail.com";
        final String testPassword = "3DXxEqR@3e7P2@";
        final String testProduct = "ZARA COAT 3";
        
        LOGGER.info("=== Starting Purchase Test with Hardcoded Data ===");
        LOGGER.info("Test Product: " + testProduct);
        
        try {
            // Step 1: Authenticate user
            ProductCatalogue productCatalogue = performUserLogin(testEmail, testPassword);
            
            // Step 2: Add product to cart
            addProductToShoppingCart(productCatalogue, testProduct);
            
            // Step 3: Validate cart contents
            CartPage cartPage = navigateToCartAndValidate(productCatalogue, testProduct);
            
            // Step 4: Complete checkout process
            CheckoutPage checkoutPage = proceedToCheckout(cartPage);
            
            // Step 5: Finalize order
            ConfirmationPage confirmationPage = finalizeOrderPlacement(checkoutPage);
            
            // Step 6: Verify order confirmation
            validateOrderConfirmation(confirmationPage);
            
            LOGGER.info("=== Purchase Test Completed Successfully ===");
            
        } catch (Exception e) {
            LOGGER.severe("Purchase test failed: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Test Case: Data-Driven Purchase Flow
     * 
     * This test validates the purchase workflow using data from JSON files,
     * enabling comprehensive testing across multiple product scenarios.
     * 
     * @param testData HashMap containing test data (email, password, product)
     * @throws IOException if application operations fail
     */
    @Test(dataProvider = "getPurchaseData", 
          groups = {"Purchase", "DataDriven"}, 
          description = "Validates purchase flow using data-driven test scenarios")
    public void submitOrder(HashMap<String, String> testData) throws IOException {
        
        LOGGER.info("=== Starting Data-Driven Purchase Test ===");
        LOGGER.info("Test Data: " + testData.toString());
        
        try {
            // Extract test data
            String email = testData.get("email");
            String password = testData.get("password");
            String product = testData.get("product");
            
            // Validate test data
            validateTestData(email, password, product);
            
            // Execute purchase flow
            ProductCatalogue productCatalogue = performUserLogin(email, password);
            addProductToShoppingCart(productCatalogue, product);
            CartPage cartPage = navigateToCartAndValidate(productCatalogue, product);
            CheckoutPage checkoutPage = proceedToCheckout(cartPage);
            ConfirmationPage confirmationPage = finalizeOrderPlacement(checkoutPage);
            validateOrderConfirmation(confirmationPage);
            
            LOGGER.info("=== Data-Driven Purchase Test Completed Successfully ===");
            
        } catch (Exception e) {
            LOGGER.severe("Data-driven purchase test failed: " + e.getMessage());
            throw e;
        }
    }
    
    // ============= HELPER METHODS =============
    
    /**
     * Performs user authentication with comprehensive error handling
     * 
     * @param email User email address
     * @param password User password
     * @return ProductCatalogue instance for further operations
     */
    private ProductCatalogue performUserLogin(String email, String password) {
        LOGGER.info("Performing user login for: " + email);
        
        ProductCatalogue productCatalogue = landingPage.loginApplication(email, password);
        
        // Validate login success
        Assert.assertNotNull(productCatalogue, "Login failed - ProductCatalogue is null");
        LOGGER.info("User login completed successfully");
        
        return productCatalogue;
    }
    
    /**
     * Adds specified product to shopping cart with validation
     * 
     * @param productCatalogue ProductCatalogue page instance
     * @param productName Name of product to add
     */
    private void addProductToShoppingCart(ProductCatalogue productCatalogue, String productName) {
        LOGGER.info("Adding product to cart: " + productName);
        
        // Verify product exists before attempting to add
        Assert.assertTrue(productCatalogue.isProductAvailable(productName), 
            "Product not available in catalog: " + productName);
        
        productCatalogue.addProductToCart(productName);
        LOGGER.info("Product added to cart successfully: " + productName);
    }
    
    /**
     * Navigates to cart and validates product presence
     * 
     * @param productCatalogue ProductCatalogue page instance
     * @param expectedProduct Expected product name in cart
     * @return CartPage instance for further operations
     */
    private CartPage navigateToCartAndValidate(ProductCatalogue productCatalogue, String expectedProduct) {
        LOGGER.info("Navigating to cart and validating product: " + expectedProduct);
        
        CartPage cartPage = productCatalogue.goToCartPage();
        Assert.assertNotNull(cartPage, "Cart page navigation failed");
        
        Boolean productFound = cartPage.VerifyProductDisplay(expectedProduct);
        Assert.assertTrue(productFound, 
            "Product not found in cart: " + expectedProduct);
        
        LOGGER.info("Cart validation completed successfully");
        return cartPage;
    }
    
    /**
     * Proceeds to checkout page
     * 
     * @param cartPage CartPage instance
     * @return CheckoutPage instance for further operations
     */
    private CheckoutPage proceedToCheckout(CartPage cartPage) {
        LOGGER.info("Proceeding to checkout");
        
        CheckoutPage checkoutPage = cartPage.goToCheckout();
        Assert.assertNotNull(checkoutPage, "Checkout page navigation failed");
        
        LOGGER.info("Checkout page loaded successfully");
        return checkoutPage;
    }
    
    /**
     * Finalizes order placement with country selection
     * 
     * @param checkoutPage CheckoutPage instance
     * @return ConfirmationPage instance for order validation
     */
    private ConfirmationPage finalizeOrderPlacement(CheckoutPage checkoutPage) {
        LOGGER.info("Finalizing order placement with country: " + TEST_COUNTRY);
        
        checkoutPage.selectCountry(TEST_COUNTRY);
        ConfirmationPage confirmationPage = checkoutPage.submitOrder();
        
        Assert.assertNotNull(confirmationPage, "Order submission failed");
        LOGGER.info("Order placement completed successfully");
        
        return confirmationPage;
    }
    
    /**
     * Validates order confirmation message
     * 
     * @param confirmationPage ConfirmationPage instance
     */
    private void validateOrderConfirmation(ConfirmationPage confirmationPage) {
        LOGGER.info("Validating order confirmation message");
        
        String confirmationMessage = confirmationPage.getConfirmationMessage();
        Assert.assertNotNull(confirmationMessage, "Confirmation message is null");
        Assert.assertFalse(confirmationMessage.trim().isEmpty(), "Confirmation message is empty");
        
        Assert.assertTrue(confirmationMessage.equalsIgnoreCase(SUCCESS_CONFIRMATION_MESSAGE),
            String.format("Unexpected confirmation message. Expected: '%s', Actual: '%s'", 
                SUCCESS_CONFIRMATION_MESSAGE, confirmationMessage));
        
        LOGGER.info("Order confirmation validated successfully: " + confirmationMessage);
    }
    
    /**
     * Validates test data integrity before test execution
     * 
     * @param email User email
     * @param password User password
     * @param product Product name
     */
    private void validateTestData(String email, String password, String product) {
        Assert.assertNotNull(email, "Email cannot be null");
        Assert.assertFalse(email.trim().isEmpty(), "Email cannot be empty");
        
        Assert.assertNotNull(password, "Password cannot be null");
        Assert.assertFalse(password.trim().isEmpty(), "Password cannot be empty");
        
        Assert.assertNotNull(product, "Product name cannot be null");
        Assert.assertFalse(product.trim().isEmpty(), "Product name cannot be empty");
        
        LOGGER.info("Test data validation completed successfully");
    }

    @DataProvider
    public Object[][] getData() throws IOException
    {
        List<HashMap<String,String>> data = getJsonDataToMap(System.getProperty("user.dir")+"//src//test//java//rahulshettyacademy//data//purchase order.json");
        // Return all test cases from JSON
        Object[][] arr = new Object[data.size()][1];
        for (int i = 0; i < data.size(); i++) {
            arr[i][0] = data.get(i);
        }
        return arr;
    }
}