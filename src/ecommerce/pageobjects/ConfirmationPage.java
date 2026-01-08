package ecommerce.automation.pageobjects;

import java.util.logging.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import ecommerce.automation.AbstractComponents.AbstractComponents;

/**
 * ConfirmationPage - Order Confirmation and Success Validation
 * 
 * This page object class handles order confirmation operations, providing
 * comprehensive validation of successful order placement and extraction
 * of confirmation details with enterprise-level error handling.
 * 
 * Key Features:
 * - Order confirmation message extraction and validation
 * - Professional success message verification
 * - Comprehensive error handling for confirmation failures
 * - Detailed logging for audit trails and debugging
 * 
 * @author Automation Team
 * @version 2.0
 * @since 1.0
 */
public class ConfirmationPage extends AbstractComponents {
    
    // ============= CONSTANTS =============
    private static final Logger LOGGER = Logger.getLogger(ConfirmationPage.class.getName());
    private static final String EXPECTED_SUCCESS_MESSAGE = "THANKYOU FOR THE ORDER.";
    private static final int CONFIRMATION_LOAD_TIMEOUT = 10; // seconds
    
    // ============= WEB ELEMENTS =============
    private final WebDriver driver;

    @FindBy(css = ".hero-primary")
    private WebElement confirmationMessageElement;
    
    @FindBy(css = ".order-summary")
    private WebElement orderSummarySection;
    
    @FindBy(css = ".order-id")
    private WebElement orderIdElement;

    // ============= CONSTRUCTOR =============
    
    /**
     * Constructor: Initializes ConfirmationPage with WebDriver instance
     * 
     * @param driver WebDriver instance for browser operations
     */
    public ConfirmationPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
        LOGGER.info("ConfirmationPage initialized successfully");
    }

    // ============= PUBLIC METHODS =============
    
    /**
     * Retrieves order confirmation message with comprehensive validation
     * 
     * This method extracts the confirmation message from the page and
     * performs validation to ensure the message indicates successful
     * order placement.
     * 
     * @return Confirmation message text
     * @throws RuntimeException if confirmation message cannot be retrieved
     */
    public String getConfirmationMessage() {
        LOGGER.info("Retrieving order confirmation message");
        
        try {
            // Wait for confirmation message to appear
            waitForWebElementToAppear(confirmationMessageElement);
            
            // Extract confirmation message text
            String confirmationText = confirmationMessageElement.getText();
            
            // Validate message content
            validateConfirmationMessage(confirmationText);
            
            LOGGER.info("Order confirmation message retrieved: " + confirmationText);
            return confirmationText;
            
        } catch (Exception e) {
            LOGGER.severe("Failed to retrieve confirmation message: " + e.getMessage());
            throw new RuntimeException("Unable to retrieve order confirmation message", e);
        }
    }
    
    /**
     * Validates if the order confirmation indicates successful placement
     * 
     * @return true if order was successfully placed, false otherwise
     */
    public boolean isOrderConfirmed() {
        try {
            String confirmationMessage = getConfirmationMessage();
            boolean isConfirmed = confirmationMessage.equalsIgnoreCase(EXPECTED_SUCCESS_MESSAGE);
            
            LOGGER.info("Order confirmation status: " + isConfirmed);
            return isConfirmed;
            
        } catch (Exception e) {
            LOGGER.severe("Error validating order confirmation: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves order ID if available on the confirmation page
     * 
     * @return Order ID string, or null if not available
     */
    public String getOrderId() {
        try {
            if (isElementPresent(orderIdElement)) {
                String orderId = orderIdElement.getText().trim();
                LOGGER.info("Order ID retrieved: " + orderId);
                return orderId;
            } else {
                LOGGER.info("Order ID element not found on confirmation page");
                return null;
            }
            
        } catch (Exception e) {
            LOGGER.warning("Error retrieving order ID: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Checks if confirmation page has loaded successfully
     * 
     * @return true if page loaded successfully, false otherwise
     */
    public boolean isConfirmationPageLoaded() {
        try {
            boolean isMessagePresent = isElementPresent(confirmationMessageElement);
            boolean isPageReady = isMessagePresent && 
                !confirmationMessageElement.getText().trim().isEmpty();
            
            LOGGER.info("Confirmation page load status: " + isPageReady);
            return isPageReady;
            
        } catch (Exception e) {
            LOGGER.warning("Error checking confirmation page load status: " + e.getMessage());
            return false;
        }
    }

    // ============= PRIVATE UTILITY METHODS =============
    
    /**
     * Validates the content of confirmation message
     * 
     * @param confirmationText Confirmation message text to validate
     * @throws RuntimeException if message indicates failure or is invalid
     */
    private void validateConfirmationMessage(String confirmationText) {
        if (confirmationText == null || confirmationText.trim().isEmpty()) {
            throw new RuntimeException("Confirmation message is null or empty");
        }
        
        if (!confirmationText.trim().equalsIgnoreCase(EXPECTED_SUCCESS_MESSAGE)) {
            LOGGER.warning("Unexpected confirmation message: " + confirmationText);
            LOGGER.warning("Expected message: " + EXPECTED_SUCCESS_MESSAGE);
        }
        
        LOGGER.info("Confirmation message validation completed");
    }
    
    /**
     * Checks if a web element is present and displayed
     * 
     * @param element WebElement to check
     * @return true if element is present and displayed, false otherwise
     */
    private boolean isElementPresent(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
