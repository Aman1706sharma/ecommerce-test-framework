package ecommerce.automation.pageobjects;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import ecommerce.automation.AbstractComponents.AbstractComponents;

/**
 * CartPage - Shopping Cart Management
 * 
 * This page object class provides comprehensive functionality for managing
 * shopping cart operations, including product verification, cart validation,
 * and checkout navigation with enterprise-level error handling.
 * 
 * Key Features:
 * - Product presence validation in cart
 * - Comprehensive cart content verification
 * - Professional checkout navigation
 * - Detailed logging for debugging and audit trails
 * 
 * @author Automation Team
 * @version 2.0
 * @since 1.0
 */
public class CartPage extends AbstractComponents {
    
    // ============= CONSTANTS =============
    private static final Logger LOGGER = Logger.getLogger(CartPage.class.getName());
    
    // ============= WEB ELEMENTS =============
    private final WebDriver driver;

    @FindBy(css = ".totalRow button")
    private WebElement checkoutButton;

    @FindBy(css = ".cartSection h3")
    private List<WebElement> cartProductElements;
    
    @FindBy(css = ".cartSection")
    private List<WebElement> cartSections;

    // ============= CONSTRUCTOR =============
    
    /**
     * Constructor: Initializes CartPage with WebDriver instance
     * 
     * @param driver WebDriver instance for browser operations
     */
    public CartPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
        LOGGER.info("CartPage initialized successfully");
    }

    // ============= PUBLIC METHODS =============
    
    /**
     * Verifies if specified product is present in shopping cart
     * 
     * This method performs comprehensive product validation using stream processing
     * with case-insensitive comparison for robust product matching.
     * 
     * @param productName Name of product to verify in cart
     * @return true if product is found in cart, false otherwise
     * @throws IllegalArgumentException if productName is null or empty
     */
    public Boolean VerifyProductDisplay(String productName) {
        validateProductName(productName);
        
        LOGGER.info("Verifying product presence in cart: " + productName);
        
        try {
            // Wait for cart products to load
            waitForWebElementToAppear(cartProductElements.get(0));
            
            Boolean isProductFound = cartProductElements.stream()
                .anyMatch(product -> product.getText().trim().equalsIgnoreCase(productName.trim()));
            
            if (isProductFound) {
                LOGGER.info("Product found in cart: " + productName);
            } else {
                LOGGER.warning("Product not found in cart: " + productName);
                logCurrentCartContents();
            }
            
            return isProductFound;
            
        } catch (Exception e) {
            LOGGER.severe("Error verifying product in cart: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves list of all products currently in the shopping cart
     * 
     * @return List of product names in cart
     */
    public List<String> getCartProductNames() {
        LOGGER.info("Retrieving all cart product names");
        
        try {
            if (!cartProductElements.isEmpty()) {
                waitForWebElementToAppear(cartProductElements.get(0));
            }
            
            List<String> productNames = cartProductElements.stream()
                .map(element -> element.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.toList());
            
            LOGGER.info("Found " + productNames.size() + " products in cart");
            return productNames;
            
        } catch (Exception e) {
            LOGGER.severe("Error retrieving cart product names: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Navigates to checkout page with comprehensive validation
     * 
     * @return CheckoutPage instance for order finalization
     * @throws RuntimeException if checkout navigation fails
     */
    public CheckoutPage goToCheckout() {
        LOGGER.info("Navigating to checkout page");
        
        try {
            // Ensure checkout button is available and clickable
            waitForWebElementToAppear(checkoutButton);
            
            if (!checkoutButton.isEnabled()) {
                throw new RuntimeException("Checkout button is not enabled");
            }
            
            // Attempt regular click first
            try {
                checkoutButton.click();
                LOGGER.info("Checkout navigation completed via regular click");
            } catch (Exception e) {
                // Fallback to JavaScript click
                LOGGER.info("Regular click failed, attempting JavaScript click");
                executeJavaScriptClick(checkoutButton, "Checkout button");
                LOGGER.info("Checkout navigation completed via JavaScript click");
            }
            
            return new CheckoutPage(driver);
            
        } catch (Exception e) {
            LOGGER.severe("Failed to navigate to checkout: " + e.getMessage());
            throw new RuntimeException("Checkout navigation failed", e);
        }
    }
    
    /**
     * Checks if shopping cart is empty
     * 
     * @return true if cart is empty, false otherwise
     */
    public boolean isCartEmpty() {
        try {
            boolean isEmpty = cartProductElements.isEmpty() || 
                cartProductElements.stream().allMatch(element -> element.getText().trim().isEmpty());
            
            LOGGER.info("Cart empty status: " + isEmpty);
            return isEmpty;
            
        } catch (Exception e) {
            LOGGER.severe("Error checking cart empty status: " + e.getMessage());
            return true; // Assume empty on error
        }
    }

    // ============= PRIVATE UTILITY METHODS =============
    
    /**
     * Validates product name parameter
     * 
     * @param productName Product name to validate
     * @throws IllegalArgumentException if product name is invalid
     */
    private void validateProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
    }
    
    /**
     * Logs current cart contents for debugging purposes
     */
    private void logCurrentCartContents() {
        try {
            List<String> cartContents = getCartProductNames();
            LOGGER.info("Current cart contents: " + cartContents);
        } catch (Exception e) {
            LOGGER.warning("Could not retrieve cart contents for logging: " + e.getMessage());
        }
    }
}

