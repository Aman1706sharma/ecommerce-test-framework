package ecommerce.automation.pageobjects;

import java.util.logging.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import ecommerce.automation.AbstractComponents.AbstractComponents;

/**
 * CheckoutPage - Order Checkout and Payment Processing
 * 
 * This page object class handles the final stages of the purchase process,
 * including country selection, shipping information, and order submission
 * with comprehensive validation and error handling capabilities.
 * 
 * Key Features:
 * - Dynamic country selection with autocomplete support
 * - Robust order submission with fallback mechanisms
 * - Comprehensive validation of checkout form elements
 * - Professional error handling and logging
 * 
 * @author Automation Team
 * @version 2.0
 * @since 1.0
 */
public class CheckoutPage extends AbstractComponents {
    
    // ============= CONSTANTS =============
    private static final Logger LOGGER = Logger.getLogger(CheckoutPage.class.getName());
    private static final int COUNTRY_SEARCH_TIMEOUT = 10; // seconds
    private static final int ORDER_SUBMISSION_TIMEOUT = 15; // seconds
    
    // ============= WEB ELEMENTS =============
    private final WebDriver driver;

    @FindBy(css = ".action__submit")
    private WebElement submitOrderButton;

    @FindBy(css = "[placeholder='Select Country']")
    private WebElement countrySearchField;

    @FindBy(xpath = "(//button[contains(@class,'ta-item')])[2]")
    private WebElement countrySelectionOption;
    
    @FindBy(css = ".ta-results")
    private WebElement countryResultsContainer;

    // Dynamic locators
    private final By countryResultsLocator = By.cssSelector(".ta-results");
    private final By countryOptionsLocator = By.cssSelector(".ta-item");

    // ============= CONSTRUCTOR =============
    
    /**
     * Constructor: Initializes CheckoutPage with WebDriver instance
     * 
     * @param driver WebDriver instance for browser operations
     */
    public CheckoutPage(WebDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(driver, this);
        LOGGER.info("CheckoutPage initialized successfully");
    }

    // ============= PUBLIC METHODS =============
    
    /**
     * Selects shipping country with autocomplete functionality
     * 
     * This method handles dynamic country selection using Actions class
     * for keyboard input and waits for autocomplete results to appear.
     * 
     * @param countryName Name of the country to select
     * @throws IllegalArgumentException if countryName is null or empty
     * @throws RuntimeException if country selection fails
     */
    public void selectCountry(String countryName) {
        validateCountryName(countryName);
        
        LOGGER.info("Selecting country for shipping: " + countryName);
        
        try {
            // Clear and enter country name
            performCountrySearch(countryName);
            
            // Wait for autocomplete results
            waitForCountryResults();
            
            // Select the country from dropdown
            selectCountryFromResults(countryName);
            
            LOGGER.info("Country selection completed successfully: " + countryName);
            
        } catch (Exception e) {
            LOGGER.severe("Failed to select country: " + countryName + ". Error: " + e.getMessage());
            throw new RuntimeException("Country selection failed for: " + countryName, e);
        }
    }
    
    /**
     * Submits the order with comprehensive validation and fallback mechanisms
     * 
     * This method attempts multiple submission strategies to ensure reliable
     * order placement, including regular click and JavaScript execution.
     * 
     * @return ConfirmationPage instance for order validation
     * @throws RuntimeException if order submission fails
     */
    public ConfirmationPage submitOrder() {
        LOGGER.info("Submitting order for processing");
        
        try {
            // Ensure submit button is ready for interaction
            waitForSubmissionReadiness();
            
            // Validate submit button state
            validateSubmitButtonState();
            
            // Attempt order submission with fallback strategy
            performOrderSubmission();
            
            LOGGER.info("Order submission completed successfully");
            return new ConfirmationPage(driver);
            
        } catch (Exception e) {
            LOGGER.severe("Order submission failed: " + e.getMessage());
            throw new RuntimeException("Failed to submit order", e);
        }
    }
    
    /**
     * Validates if checkout page is ready for order submission
     * 
     * @return true if page is ready, false otherwise
     */
    public boolean isCheckoutReady() {
        try {
            boolean isSubmitButtonPresent = submitOrderButton.isDisplayed() && submitOrderButton.isEnabled();
            boolean isCountryFieldPresent = countrySearchField.isDisplayed();
            
            boolean isReady = isSubmitButtonPresent && isCountryFieldPresent;
            
            LOGGER.info("Checkout page readiness status: " + isReady);
            return isReady;
            
        } catch (Exception e) {
            LOGGER.warning("Error checking checkout readiness: " + e.getMessage());
            return false;
        }
    }

    // ============= PRIVATE UTILITY METHODS =============
    
    /**
     * Validates country name parameter
     * 
     * @param countryName Country name to validate
     * @throws IllegalArgumentException if country name is invalid
     */
    private void validateCountryName(String countryName) {
        if (countryName == null || countryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Country name cannot be null or empty");
        }
    }
    
    /**
     * Performs country search using Actions class
     * 
     * @param countryName Country name to search
     */
    private void performCountrySearch(String countryName) {
        Actions actions = new Actions(driver);
        
        // Clear existing text and enter country name
        countrySearchField.clear();
        actions.sendKeys(countrySearchField, countryName).build().perform();
        
        LOGGER.info("Country search performed for: " + countryName);
    }
    
    /**
     * Waits for country autocomplete results to appear
     */
    private void waitForCountryResults() {
        waitForElementToAppear(countryResultsLocator);
        LOGGER.info("Country results appeared");
    }
    
    /**
     * Selects country from autocomplete results
     * 
     * @param countryName Country name for selection validation
     */
    private void selectCountryFromResults(String countryName) {
        // Wait for specific country option to be clickable
        waitForElementToBeClickable(countrySelectionOption);
        
        // Click on the country option
        try {
            countrySelectionOption.click();
            LOGGER.info("Country selected via regular click");
        } catch (Exception e) {
            // Fallback to JavaScript click
            executeJavaScriptClick(countrySelectionOption, "Country selection option");
            LOGGER.info("Country selected via JavaScript click");
        }
    }
    
    /**
     * Waits for submit button to be ready for interaction
     */
    private void waitForSubmissionReadiness() {
        waitForElementToBeClickable(submitOrderButton);
        LOGGER.info("Submit button ready for interaction");
    }
    
    /**
     * Validates submit button state before submission
     */
    private void validateSubmitButtonState() {
        if (!submitOrderButton.isDisplayed()) {
            throw new RuntimeException("Submit button is not visible");
        }
        
        if (!submitOrderButton.isEnabled()) {
            throw new RuntimeException("Submit button is not enabled");
        }
        
        LOGGER.info("Submit button validation passed");
    }
    
    /**
     * Performs order submission with fallback mechanisms
     */
    private void performOrderSubmission() {
        try {
            // Attempt regular click first
            submitOrderButton.click();
            LOGGER.info("Order submitted via regular click");
        } catch (Exception e) {
            LOGGER.info("Regular click failed, attempting JavaScript execution");
            
            // Fallback to JavaScript execution
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            jsExecutor.executeScript("arguments[0].click();", submitOrderButton);
            
            LOGGER.info("Order submitted via JavaScript execution");
        }
    }
}
