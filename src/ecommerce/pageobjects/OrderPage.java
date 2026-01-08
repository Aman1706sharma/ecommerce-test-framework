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
 * OrderPage - Order History and Management
 * 
 * This page object class provides comprehensive functionality for managing
 * order history operations, including order verification, order listing,
 * and order status tracking with enterprise-level error handling.
 * 
 * Key Features:
 * - Order presence verification in order history
 * - Comprehensive order listing and filtering
 * - Professional order status tracking
 * - Detailed logging for audit trails and debugging
 * 
 * @author Automation Team
 * @version 2.0
 * @since 1.0
 */
public class OrderPage extends AbstractComponents {
    
    // ============= CONSTANTS =============
    private static final Logger LOGGER = Logger.getLogger(OrderPage.class.getName());
    private static final int ORDER_LOAD_TIMEOUT = 10; // seconds
    
    // ============= WEB ELEMENTS =============
    private final WebDriver driver;

    @FindBy(css = ".totalRow button")
    private WebElement checkoutButton;

    @FindBy(css = "tr td:nth-child(3)")
    private List<WebElement> productNameElements;
    
    @FindBy(css = ".order-summary-container")
    private List<WebElement> orderContainers;
    
    @FindBy(css = ".order-status")
    private List<WebElement> orderStatusElements;

    // ============= CONSTRUCTOR =============
    
    /**
     * Constructor: Initializes OrderPage with WebDriver instance
     * 
     * @param driver WebDriver instance for browser operations
     */
    public OrderPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
        LOGGER.info("OrderPage initialized successfully");
    }

    // ============= PUBLIC METHODS =============
    
    /**
     * Verifies if specified product appears in order history
     * 
     * This method performs comprehensive order validation using stream processing
     * with case-insensitive comparison for robust product matching in order history.
     * 
     * @param productName Name of product to verify in order history
     * @return true if product is found in orders, false otherwise
     * @throws IllegalArgumentException if productName is null or empty
     */
    public Boolean VerifyOrderDisplay(String productName) {
        validateProductName(productName);
        
        LOGGER.info("Verifying product in order history: " + productName);
        
        try {
            // Wait for order elements to load
            if (!productNameElements.isEmpty()) {
                waitForWebElementToAppear(productNameElements.get(0));
            }
            
            Boolean isProductFound = productNameElements.stream()
                .anyMatch(product -> product.getText().trim().equalsIgnoreCase(productName.trim()));
            
            if (isProductFound) {
                LOGGER.info("Product found in order history: " + productName);
            } else {
                LOGGER.warning("Product not found in order history: " + productName);
                logCurrentOrderHistory();
            }
            
            return isProductFound;
            
        } catch (Exception e) {
            LOGGER.severe("Error verifying product in order history: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves list of all products from order history
     * 
     * @return List of product names from order history
     */
    public List<String> getOrderedProductNames() {
        LOGGER.info("Retrieving all ordered product names");
        
        try {
            if (!productNameElements.isEmpty()) {
                waitForWebElementToAppear(productNameElements.get(0));
            }
            
            List<String> productNames = productNameElements.stream()
                .map(element -> element.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.toList());
            
            LOGGER.info("Found " + productNames.size() + " products in order history");
            return productNames;
            
        } catch (Exception e) {
            LOGGER.severe("Error retrieving ordered product names: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Checks if order history is empty
     * 
     * @return true if no orders exist, false otherwise
     */
    public boolean isOrderHistoryEmpty() {
        try {
            boolean isEmpty = productNameElements.isEmpty() || 
                productNameElements.stream().allMatch(element -> element.getText().trim().isEmpty());
            
            LOGGER.info("Order history empty status: " + isEmpty);
            return isEmpty;
            
        } catch (Exception e) {
            LOGGER.severe("Error checking order history empty status: " + e.getMessage());
            return true; // Assume empty on error
        }
    }
    
    /**
     * Gets the total count of orders in the order history
     * 
     * @return Number of orders in history
     */
    public int getOrderCount() {
        try {
            int orderCount = productNameElements.size();
            LOGGER.info("Total orders in history: " + orderCount);
            return orderCount;
            
        } catch (Exception e) {
            LOGGER.severe("Error getting order count: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Validates if order history page has loaded successfully
     * 
     * @return true if page loaded successfully, false otherwise
     */
    public boolean isOrderPageLoaded() {
        try {
            // Check if page elements are present (even if empty)
            boolean isPageStructurePresent = driver.findElements(
                org.openqa.selenium.By.cssSelector("table, .order-container, .order-list"))
                .size() > 0;
            
            LOGGER.info("Order page load status: " + isPageStructurePresent);
            return isPageStructurePresent;
            
        } catch (Exception e) {
            LOGGER.warning("Error checking order page load status: " + e.getMessage());
            return false;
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
     * Logs current order history for debugging purposes
     */
    private void logCurrentOrderHistory() {
        try {
            List<String> orderHistory = getOrderedProductNames();
            LOGGER.info("Current order history: " + orderHistory);
        } catch (Exception e) {
            LOGGER.warning("Could not retrieve order history for logging: " + e.getMessage());
        }
    }
}
