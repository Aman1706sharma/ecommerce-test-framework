package ecommerce.automation.pageobjects;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Logger;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import ecommerce.automation.AbstractComponents.AbstractComponents;

/**
 * LandingPage Page Object Class
 * 
 * This class represents the Login/Landing page of the e-commerce application.
 * It provides comprehensive functionality for:
 * - User authentication and login operations
 * - Error message handling and validation
 * - Navigation to application main sections
 * - Login state management
 * - Security and validation features
 * 
 * The class extends AbstractComponents to inherit common page functionalities
 * and implements robust error handling for authentication scenarios.
 * 
 * @author Test Automation Team
 * @version 2.0
 * @since 2026-01-08
 */
public class LandingPage extends AbstractComponents {
    
    // Class-level constants
    private static final String APPLICATION_URL = "https://rahulshettyacademy.com/client";
    private static final Logger LOGGER = Logger.getLogger(LandingPage.class.getName());
    
    // Instance variables
    private final WebDriver driver;
    
    // Login form elements
    @FindBy(id = "userEmail")
    private WebElement emailInputField;
    
    @FindBy(id = "userPassword")
    private WebElement passwordInputField;
    
    @FindBy(id = "login")
    private WebElement loginSubmitButton;
    
    // Dynamic error message locators
    private final By toastErrorLocator = By.cssSelector("[aria-label='Incorrect email or password.']");
    private final By generalErrorLocator = By.cssSelector(".toast-message");
    private final By loginErrorLocator = By.cssSelector("[role='alert']");
    
    /**
     * Constructor - Initializes LandingPage page object
     * 
     * @param driver WebDriver instance for page interaction
     * @throws IllegalArgumentException if driver is null
     */
    public LandingPage(WebDriver driver) {
        super(driver);
        
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver instance cannot be null");
        }
        
        this.driver = driver;
        PageFactory.initElements(driver, this);
        
        LOGGER.info("LandingPage page object initialized successfully");
    }
    
    /**
     * Navigates to the application URL
     * 
     * @throws RuntimeException if navigation fails
     */
    public void navigateToApplication() {
        try {
            driver.get(APPLICATION_URL);
            LOGGER.info("Successfully navigated to application URL: " + APPLICATION_URL);
        } catch (Exception e) {
            LOGGER.severe("Failed to navigate to application URL: " + e.getMessage());
            throw new RuntimeException("Application navigation failed", e);
        }
    }
    
    /**
     * Performs user login with comprehensive error handling and validation
     * 
     * @param emailAddress User's email address for authentication
     * @param userPassword User's password for authentication
     * @return ProductCatalogue instance if login successful
     * @throws IllegalArgumentException if credentials are invalid
     * @throws RuntimeException if login process fails
     */
    public ProductCatalogue loginApplication(String emailAddress, String userPassword) {
        if (emailAddress == null || emailAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Email address cannot be null or empty");
        }
        
        if (userPassword == null || userPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        try {
            LOGGER.info("Attempting login for user: " + emailAddress);
            
            // Clear and enter credentials
            clearAndEnterText(emailInputField, emailAddress, "Email");
            clearAndEnterText(passwordInputField, userPassword, "Password");
            
            // Submit login form
            performLoginSubmit();
            
            // Handle post-login popups
            handlePostLoginPopups();
            
            LOGGER.info("Login completed successfully for user: " + emailAddress);
            return new ProductCatalogue(driver);
            
        } catch (Exception e) {
            LOGGER.severe("Login failed for user " + emailAddress + ": " + e.getMessage());
            throw new RuntimeException("Login process failed", e);
        }
    }
    
    /**
     * Safely clears field and enters text with error handling
     * 
     * @param element WebElement to interact with
     * @param text Text to enter
     * @param fieldName Name of field for logging purposes
     */
    private void clearAndEnterText(WebElement element, String text, String fieldName) {
        try {
            element.clear();
            element.sendKeys(text);
            LOGGER.info(fieldName + " entered successfully");
        } catch (Exception e) {
            LOGGER.warning("Failed to enter " + fieldName + ": " + e.getMessage());
            throw new RuntimeException("Text input failed for " + fieldName, e);
        }
    }
    
    /**
     * Performs login form submission with fallback mechanisms
     */
    private void performLoginSubmit() {
        try {
            // Primary click attempt
            waitForElementToBeClickable(loginSubmitButton);
            loginSubmitButton.click();
            LOGGER.info("Login button clicked successfully");
        } catch (Exception e) {
            // Fallback to JavaScript click
            try {
                LOGGER.warning("Standard click failed, attempting JavaScript click");
                executeJavaScriptClick(loginSubmitButton, "Login submit button");
            } catch (Exception jsException) {
                LOGGER.severe("Both click methods failed: " + jsException.getMessage());
                throw new RuntimeException("Login submission failed", jsException);
            }
        }
    }
    
    /**
     * Handles post-login popups and overlays
     */
    private void handlePostLoginPopups() {
        try {
            // First popup dismissal attempt
            dismissPasswordChangePopup();
            Thread.sleep(1000);
            
            // Second attempt for reliability
            dismissPasswordChangePopup();
            Thread.sleep(500);
            
            LOGGER.info("Post-login popups handled successfully");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.warning("Popup handling interrupted");
        } catch (Exception e) {
            LOGGER.info("Popup handling completed with minor issues: " + e.getMessage());
        }
    }
    
    /**
     * Retrieves error messages from various possible locations on login failure
     * Implements comprehensive error detection for different error scenarios
     * 
     * @return Error message text if found, empty string otherwise
     */
    public String getErrorMessage() {
        String[] selectors = {
            ".toast", 
            "[class*='toast']", 
            "[role='alert']", 
            "[class*='flyInOut']", 
            ".alert",
            "[aria-label*='Incorrect']"
        };
        
        for (String selector : selectors) {
            try {
                waitForElementToAppear(By.cssSelector(selector));
                WebElement errorElement = driver.findElement(By.cssSelector(selector));
                String errorText = errorElement.getText().trim();
                
                if (!errorText.isEmpty()) {
                    LOGGER.info("Error message found with selector '" + selector + "': " + errorText);
                    return errorText;
                }
            } catch (Exception e) {
                // Selector not found or not visible, try next one
                LOGGER.info("Selector '" + selector + "' not found, trying next...");
            }
        }
        
        // If no error message found, capture page source for debugging
        capturePageSourceForDebugging();
        
        LOGGER.info("No error message found on the page");
        return "";
    }
    
    /**
     * Captures page source for debugging purposes when error detection fails
     */
    private void capturePageSourceForDebugging() {
        try {
            String debugPath = System.getProperty("user.dir") + File.separator + 
                "reports" + File.separator + "error-page-" + System.currentTimeMillis() + ".html";
            
            File debugFile = new File(debugPath);
            debugFile.getParentFile().mkdirs(); // Ensure directory exists
            
            FileUtils.writeStringToFile(debugFile, driver.getPageSource(), StandardCharsets.UTF_8);
            LOGGER.info("Page source captured for debugging: " + debugPath);
            
        } catch (Exception e) {
            LOGGER.warning("Failed to capture page source for debugging: " + e.getMessage());
        }
    }
    
    /**
     * Validates if user is successfully logged in by checking for product elements
     * 
     * @return true if login successful (products visible), false otherwise
     */
    public boolean isLoginSuccessful() {
        try {
            waitForElementToAppear(By.cssSelector(".mb-3"));
            LOGGER.info("Login validation successful - products are visible");
            return true;
        } catch (Exception e) {
            LOGGER.info("Login validation failed - products not visible: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Legacy method for backward compatibility
     * Navigates to application - same as navigateToApplication()
     */
    public void goTo() {
        navigateToApplication();
    }
}
