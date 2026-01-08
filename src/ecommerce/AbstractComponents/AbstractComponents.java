package ecommerce.automation.AbstractComponents;

import java.time.Duration;
import java.util.List;
import java.util.logging.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import ecommerce.automation.pageobjects.CartPage;
import ecommerce.automation.pageobjects.OrderPage;

/**
 * AbstractComponents - Base Page Object Class
 * 
 * This abstract class serves as the foundation for all Page Object classes in the framework.
 * It provides essential functionalities including:
 * - Common wait mechanisms and synchronization utilities
 * - Navigation components (Cart, Orders, etc.)
 * - Popup and overlay handling mechanisms
 * - JavaScript execution utilities
 * - Logging capabilities for debugging and monitoring
 * 
 * All page object classes should extend this class to inherit common functionality
 * and maintain consistency across the automation framework.
 * 
 * @author Test Automation Team
 * @version 2.0
 * @since 2026-01-08
 */
public abstract class AbstractComponents {
    
    // Class-level constants
    private static final int DEFAULT_WAIT_TIMEOUT = 10;
    private static final int POPUP_HANDLING_WAIT = 2;
    private static final Logger LOGGER = Logger.getLogger(AbstractComponents.class.getName());
    
    // Instance variables
    protected WebDriver driver;
    protected WebDriverWait wait;
    
    // Common web elements across all pages
    @FindBy(css = "[routerlink*='cart']")
    protected WebElement cartNavigationLink;
    
    @FindBy(css = "[routerlink*='myorders']")
    protected WebElement ordersNavigationLink;
    
    /**
     * Constructor - Initializes AbstractComponents with WebDriver instance
     * 
     * @param driver WebDriver instance for page interaction
     * @throws IllegalArgumentException if driver is null
     */
    public AbstractComponents(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver instance cannot be null");
        }
        
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT_TIMEOUT));
        PageFactory.initElements(driver, this);
        
        LOGGER.info("AbstractComponents initialized successfully");
    }
    
    /**
     * Waits for element to be visible using By locator
     * 
     * @param elementLocator By locator for the target element
     * @throws org.openqa.selenium.TimeoutException if element is not visible within timeout
     */
    public void waitForElementToAppear(By elementLocator) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(elementLocator));
            LOGGER.info("Element became visible: " + elementLocator.toString());
        } catch (Exception e) {
            LOGGER.warning("Element did not appear within timeout: " + elementLocator.toString());
            throw e;
        }
    }
    
    /**
     * Waits for WebElement to be visible
     * 
     * @param element WebElement to wait for
     * @throws org.openqa.selenium.TimeoutException if element is not visible within timeout
     */
    public void waitForWebElementToAppear(WebElement element) {
        try {
            wait.until(ExpectedConditions.visibilityOf(element));
            LOGGER.info("WebElement became visible");
        } catch (Exception e) {
            LOGGER.warning("WebElement did not appear within timeout");
            throw e;
        }
    }
    
    /**
     * Waits for element to be clickable using By locator
     * 
     * @param elementLocator By locator for the target element
     * @throws org.openqa.selenium.TimeoutException if element is not clickable within timeout
     */
    public void waitForElementToBeClickable(By elementLocator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(elementLocator));
            LOGGER.info("Element became clickable: " + elementLocator.toString());
        } catch (Exception e) {
            LOGGER.warning("Element did not become clickable within timeout: " + elementLocator.toString());
            throw e;
        }
    }
    
    /**
     * Waits for WebElement to be clickable
     * 
     * @param element WebElement to wait for clickability
     * @throws org.openqa.selenium.TimeoutException if element is not clickable within timeout
     */
    public void waitForElementToBeClickable(WebElement element) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element));
            LOGGER.info("WebElement became clickable");
        } catch (Exception e) {
            LOGGER.warning("WebElement did not become clickable within timeout");
            throw e;
        }
    }
    
    /**
     * Waits for element to disappear from the DOM
     * Includes both Thread.sleep and explicit wait for compatibility
     * 
     * @param element WebElement to wait for disappearance
     * @throws InterruptedException if thread is interrupted during sleep
     */
    public void waitForElementToDisappear(WebElement element) throws InterruptedException {
        try {
            // Short sleep for immediate response
            Thread.sleep(1000);
            
            // Additional explicit wait for element invisibility
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            shortWait.until(ExpectedConditions.invisibilityOf(element));
            
            LOGGER.info("Element disappeared successfully");
        } catch (Exception e) {
            LOGGER.info("Element disappearance wait completed");
        }
    }
    
    /**
     * Navigates to Cart Page
     * Handles popup dismissal and ensures safe navigation to cart
     * 
     * @return CartPage instance for further interactions
     * @throws Exception if navigation fails
     */
    public CartPage navigateToCartPage() {
        try {
            // Attempt to dismiss any popups before navigation
            dismissPasswordChangePopup();
        } catch (Exception e) {
            LOGGER.info("No popup to dismiss, proceeding with cart navigation");
        }
        
        try {
            waitForElementToBeClickable(cartNavigationLink);
            executeJavaScriptClick(cartNavigationLink, "Cart navigation link");
            
            LOGGER.info("Successfully navigated to cart page");
            return new CartPage(driver);
            
        } catch (Exception e) {
            LOGGER.severe("Failed to navigate to cart page: " + e.getMessage());
            throw new RuntimeException("Cart navigation failed", e);
        }
    }
    
    /**
     * Navigates to Orders Page
     * 
     * @return OrderPage instance for further interactions
     * @throws Exception if navigation fails
     */
    public OrderPage navigateToOrdersPage() {
        try {
            waitForElementToBeClickable(ordersNavigationLink);
            ordersNavigationLink.click();
            
            LOGGER.info("Successfully navigated to orders page");
            return new OrderPage(driver);
            
        } catch (Exception e) {
            LOGGER.severe("Failed to navigate to orders page: " + e.getMessage());
            throw new RuntimeException("Orders navigation failed", e);
        }
    }
    
    /**
     * Advanced popup dismissal mechanism for password manager and other overlays
     * Implements multiple strategies for reliable popup handling
     */
    public void dismissPasswordChangePopup() {
        try {
            Thread.sleep(500); // Brief wait for popup to appear
            
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            
            // Strategy 1: Handle browser alerts
            if (handleBrowserAlert()) {
                return;
            }
            
            // Strategy 2: Click OK button if present
            if (handleOkButtonClick(jsExecutor)) {
                return;
            }
            
            // Strategy 3: Click outside popup area
            handleClickOutsidePopup(jsExecutor);
            
            LOGGER.info("Popup dismissal strategies executed successfully");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.warning("Popup dismissal interrupted");
        } catch (Exception e) {
            LOGGER.info("Popup handling completed with minor issues: " + e.getMessage());
        }
    }
    
    /**
     * Handles browser alert dismissal
     * 
     * @return true if alert was handled, false otherwise
     */
    private boolean handleBrowserAlert() {
        try {
            driver.switchTo().alert().dismiss();
            Thread.sleep(200);
            LOGGER.info("Browser alert dismissed successfully");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Handles OK button click in popups
     * 
     * @param jsExecutor JavaScript executor instance
     * @return true if OK button was clicked, false otherwise
     */
    private boolean handleOkButtonClick(JavascriptExecutor jsExecutor) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(POPUP_HANDLING_WAIT));
            WebElement okButton = shortWait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(), 'OK')]"))
            );
            
            jsExecutor.executeScript("arguments[0].click();", okButton);
            Thread.sleep(200);
            LOGGER.info("OK button clicked successfully");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Handles clicking outside popup to dismiss it
     * 
     * @param jsExecutor JavaScript executor instance
     */
    private void handleClickOutsidePopup(JavascriptExecutor jsExecutor) {
        try {
            jsExecutor.executeScript("document.body.click();");
            Thread.sleep(200);
            LOGGER.info("Clicked outside popup area");
        } catch (Exception e) {
            LOGGER.info("Click outside popup completed");
        }
    }
    
    /**
     * Executes JavaScript click on element with error handling and logging
     * 
     * @param element WebElement to click
     * @param elementDescription Description of the element for logging
     */
    protected void executeJavaScriptClick(WebElement element, String elementDescription) {
        try {
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            jsExecutor.executeScript("arguments[0].click();", element);
            LOGGER.info("JavaScript click executed on: " + elementDescription);
        } catch (Exception e) {
            LOGGER.warning("JavaScript click failed on: " + elementDescription + " - " + e.getMessage());
            throw new RuntimeException("JavaScript click failed", e);
        }
    }
    
    /**
     * Scrolls element into view for better interaction
     * 
     * @param element WebElement to scroll into view
     */
    protected void scrollElementIntoView(WebElement element) {
        try {
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", element);
            Thread.sleep(300); // Brief pause after scrolling
            LOGGER.info("Element scrolled into view successfully");
        } catch (Exception e) {
            LOGGER.warning("Failed to scroll element into view: " + e.getMessage());
        }
    }
}
