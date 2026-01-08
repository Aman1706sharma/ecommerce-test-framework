package ecommerce.automation.pageobjects;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import ecommerce.automation.AbstractComponents.AbstractComponents;

/**
 * ProductCatalogue Page Object Class
 * 
 * This class represents the Product Catalogue page of the e-commerce application.
 * It provides methods to interact with products including:
 * - Product listing and discovery
 * - Product search and filtering
 * - Adding products to shopping cart
 * - Product information retrieval
 * - Navigation to other application sections
 * 
 * The class extends AbstractComponents to inherit common page functionalities
 * such as wait mechanisms, popup handling, and navigation utilities.
 * 
 * @author Test Automation Team
 * @version 2.0
 * @since 2026-01-08
 */
public class ProductCatalogue extends AbstractComponents {
    
    // Class-level constants
    private static final Logger LOGGER = Logger.getLogger(ProductCatalogue.class.getName());
    
    // Instance variables
    private final WebDriver driver;
    
    // Page element locators
    @FindBy(css = ".mb-3")
    private List<WebElement> productCards;
    
    @FindBy(css = ".ng-animating")
    private WebElement loadingSpinner;
    
    // By locators for dynamic element finding
    private final By productsContainerLocator = By.cssSelector(".mb-3");
    private final By addToCartButtonLocator = By.cssSelector(".card-body button:last-of-type");
    private final By toastNotificationLocator = By.cssSelector("#toast-container");
    private final By productNameLocator = By.cssSelector("b");
    
    /**
     * Constructor - Initializes ProductCatalogue page object
     * 
     * @param driver WebDriver instance for page interaction
     * @throws IllegalArgumentException if driver is null
     */
    public ProductCatalogue(WebDriver driver) {
        super(driver);
        
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver instance cannot be null");
        }
        
        this.driver = driver;
        PageFactory.initElements(driver, this);
        
        LOGGER.info("ProductCatalogue page object initialized successfully");
    }
    
    /**
     * Retrieves list of all product elements from the catalogue
     * Waits for products to load before returning the list
     * 
     * @return List of WebElements representing product cards
     * @throws RuntimeException if products fail to load
     */
    public List<WebElement> getProductList() {
        try {
            waitForElementToAppear(productsContainerLocator);
            LOGGER.info("Product list loaded successfully. Found " + productCards.size() + " products");
            return productCards;
        } catch (Exception e) {
            LOGGER.severe("Failed to load product list: " + e.getMessage());
            throw new RuntimeException("Product list loading failed", e);
        }
    }
    
    /**
     * Finds a specific product by name from the product catalogue
     * 
     * @param productName Exact name of the product to find
     * @return WebElement of the found product, or null if not found
     * @throws IllegalArgumentException if product name is null or empty
     */
    public WebElement getProductByName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        
        try {
            List<WebElement> products = getProductList();
            
            WebElement foundProduct = products.stream()
                .filter(product -> {
                    try {
                        String displayedProductName = product.findElement(productNameLocator).getText().trim();
                        return displayedProductName.equals(productName.trim());
                    } catch (Exception e) {
                        LOGGER.warning("Could not read product name from element: " + e.getMessage());
                        return false;
                    }
                })
                .findFirst()
                .orElse(null);
            
            if (foundProduct != null) {
                LOGGER.info("Product found successfully: " + productName);
            } else {
                LOGGER.warning("Product not found: " + productName);
            }
            
            return foundProduct;
            
        } catch (Exception e) {
            LOGGER.severe("Error while searching for product '" + productName + "': " + e.getMessage());
            throw new RuntimeException("Product search failed", e);
        }
    }
    
    /**
     * Adds specified product to shopping cart
     * Includes comprehensive error handling and validation
     * 
     * @param productName Exact name of the product to add to cart
     * @throws IllegalArgumentException if product name is invalid
     * @throws RuntimeException if product is not found or cart addition fails
     */
    public void addProductToCart(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        
        try {
            LOGGER.info("Attempting to add product to cart: " + productName);
            
            // Find the product
            WebElement productElement = getProductByName(productName);
            if (productElement == null) {
                String availableProducts = getAvailableProductNames();
                String errorMessage = String.format(
                    "Product '%s' not found in the catalog. Available products: %s", 
                    productName, availableProducts
                );
                LOGGER.severe(errorMessage);
                throw new RuntimeException(errorMessage);
            }
            
            // Find and click the Add to Cart button
            WebElement addToCartButton = productElement.findElement(addToCartButtonLocator);
            waitForElementToBeClickable(addToCartButton);
            
            // Scroll element into view for better interaction
            scrollElementIntoView(addToCartButton);
            
            // Use JavaScript click to avoid interception issues
            executeJavaScriptClick(addToCartButton, "Add to Cart button for " + productName);
            
            // Wait for confirmation toast and loading spinner
            waitForElementToAppear(toastNotificationLocator);
            waitForElementToDisappear(loadingSpinner);
            
            LOGGER.info("Product successfully added to cart: " + productName);
            
        } catch (InterruptedException e) {
            LOGGER.severe("Thread interrupted while adding product to cart: " + productName);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Add to cart operation interrupted", e);
        } catch (Exception e) {
            LOGGER.severe("Failed to add product to cart '" + productName + "': " + e.getMessage());
            throw new RuntimeException("Add to cart operation failed for product: " + productName, e);
        }
    }
    
    /**
     * Retrieves list of all available product names for error reporting
     * 
     * @return Comma-separated string of available product names
     */
    public String getAvailableProductNames() {
        try {
            List<WebElement> products = getProductList();
            
            List<String> productNames = products.stream()
                .map(product -> {
                    try {
                        return product.findElement(productNameLocator).getText().trim();
                    } catch (Exception e) {
                        LOGGER.warning("Could not read product name: " + e.getMessage());
                        return "Unknown Product";
                    }
                })
                .collect(Collectors.toList());
            
            String result = String.join(", ", productNames);
            LOGGER.info("Retrieved available product names: " + result);
            return result;
            
        } catch (Exception e) {
            LOGGER.warning("Failed to retrieve available product names: " + e.getMessage());
            return "Could not retrieve product list";
        }
    }
    
    /**
     * Gets the total count of products available in the catalogue
     * 
     * @return Integer count of available products
     */
    public int getProductCount() {
        try {
            int count = getProductList().size();
            LOGGER.info("Total products available: " + count);
            return count;
        } catch (Exception e) {
            LOGGER.warning("Failed to get product count: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Checks if a specific product exists in the catalogue
     * 
     * @param productName Name of the product to check
     * @return true if product exists, false otherwise
     */
    public boolean isProductAvailable(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            return false;
        }
        
        WebElement product = getProductByName(productName);
        boolean available = product != null;
        
        LOGGER.info("Product availability check for '" + productName + "': " + available);
        return available;
    }
    
    /**
     * Navigates to cart page using inherited navigation method
     * 
     * @return CartPage instance for further cart operations
     */
    public CartPage goToCartPage() {
        LOGGER.info("Navigating to cart page from product catalogue");
        return navigateToCartPage();
    }
    
    /**
     * Navigates to orders page using inherited navigation method
     * 
     * @return OrderPage instance for order management operations
     */
    public OrderPage goToOrdersPage() {
        LOGGER.info("Navigating to orders page from product catalogue");
        return navigateToOrdersPage();
    }
}
