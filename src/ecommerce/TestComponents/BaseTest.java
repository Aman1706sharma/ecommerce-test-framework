package ecommerce.automation.TestComponents;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.bonigarcia.wdm.WebDriverManager;
import ecommerce.automation.pageobjects.LandingPage;

/**
 * BaseTest Class - Core Test Infrastructure
 * 
 * This class serves as the foundation for all test classes in the automation framework.
 * It provides essential functionalities including:
 * - WebDriver initialization and configuration
 * - Browser management and lifecycle
 * - Test data management from JSON files
 * - Screenshot capture capabilities
 * - Logging and reporting utilities
 * 
 * @author Test Automation Team
 * @version 1.0
 * @since 2026-01-08
 */
public class BaseTest {
    
    // Class-level constants
    private static final String PROPERTIES_FILE_PATH = "src" + File.separator + "main" + File.separator + 
        "java" + File.separator + "ecommerce" + File.separator + "automation" + File.separator + 
        "resources" + File.separator + "GlobalData.properties";
    private static final String REPORTS_DIRECTORY = "//reports//";
    private static final int IMPLICIT_WAIT_TIMEOUT = 10;
    private static final Logger LOGGER = Logger.getLogger(BaseTest.class.getName());
    
    // Instance variables
    protected WebDriver driver;
    protected LandingPage landingPage;
    
    /**
     * Initializes WebDriver instance based on browser configuration
     * Supports Chrome, Firefox, and Edge browsers with proper configuration
     * 
     * @return WebDriver instance configured for the specified browser
     * @throws IOException if properties file cannot be read or driver initialization fails
     */
    public WebDriver initializeDriver() throws IOException {
        Properties properties = loadGlobalProperties();
        String browserName = getBrowserName(properties);
        
        try {
            switch (browserName.toLowerCase()) {
                case "chrome":
                    driver = initializeChromeDriver();
                    break;
                case "firefox":
                    driver = initializeFirefoxDriver();
                    break;
                case "edge":
                    driver = initializeEdgeDriver();
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported browser: " + browserName);
            }
            
            configureDriverSettings();
            LOGGER.info("WebDriver initialized successfully for browser: " + browserName);
            
        } catch (Exception e) {
            LOGGER.severe("Failed to initialize WebDriver: " + e.getMessage());
            throw new IOException("WebDriver initialization failed", e);
        }
        
        return driver;
    }
    
    /**
     * Loads global properties from configuration file
     * 
     * @return Properties object containing configuration data
     * @throws IOException if properties file cannot be read
     */
    private Properties loadGlobalProperties() throws IOException {
        Properties properties = new Properties();
        String propertiesFilePath = System.getProperty("user.dir") + File.separator + PROPERTIES_FILE_PATH;
        
        try (FileInputStream fileInputStream = new FileInputStream(propertiesFilePath)) {
            properties.load(fileInputStream);
            LOGGER.info("Global properties loaded successfully");
        } catch (IOException e) {
            LOGGER.severe("Failed to load properties file: " + propertiesFilePath);
            throw e;
        }
        
        return properties;
    }
    
    /**
     * Determines browser name from system property or configuration file
     * 
     * @param properties Global properties object
     * @return Browser name to be used for testing
     */
    private String getBrowserName(Properties properties) {
        return System.getProperty("browser") != null ? 
            System.getProperty("browser") : properties.getProperty("browser");
    }
    
    /**
     * Initializes Chrome browser with optimized configuration
     * 
     * @return ChromeDriver instance
     */
    private ChromeDriver initializeChromeDriver() {
        ChromeOptions options = new ChromeOptions();
        
        // Setup ChromeDriver with version management
        String pinnedChromeDriverVersion = System.getProperty("chromedriver.version");
        if (pinnedChromeDriverVersion != null && !pinnedChromeDriverVersion.isEmpty()) {
            WebDriverManager.chromedriver().driverVersion(pinnedChromeDriverVersion).setup();
        } else {
            WebDriverManager.chromedriver().setup();
        }
        
        // Configure Chrome options for optimal performance
        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");
        
        LOGGER.info("Chrome browser initialized in visible mode");
        return new ChromeDriver(options);
    }
    
    /**
     * Initializes Firefox browser
     * 
     * @return FirefoxDriver instance
     */
    private FirefoxDriver initializeFirefoxDriver() {
        System.setProperty("webdriver.gecko.driver", "/Users/rahulshetty//documents//geckodriver");
        LOGGER.info("Firefox browser initialized");
        return new FirefoxDriver();
    }
    
    /**
     * Initializes Edge browser
     * 
     * @return EdgeDriver instance
     */
    private EdgeDriver initializeEdgeDriver() {
        System.setProperty("webdriver.edge.driver", "edge.exe");
        LOGGER.info("Edge browser initialized");
        return new EdgeDriver();
    }
    
    /**
     * Configures common WebDriver settings
     */
    private void configureDriverSettings() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_WAIT_TIMEOUT));
        driver.manage().window().maximize();
        LOGGER.info("WebDriver settings configured successfully");
    }

	    
    /**
     * Reads JSON test data and converts it to HashMap list for data-driven testing
     * 
     * @param filePath Absolute path to the JSON data file
     * @return List of HashMap objects containing test data
     * @throws IOException if JSON file cannot be read or parsed
     */
    public List<HashMap<String, String>> getJsonDataToMap(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }
        
        File jsonFile = new File(filePath);
        if (!jsonFile.exists()) {
            throw new IOException("JSON data file not found: " + filePath);
        }
        
        try {
            String jsonContent = FileUtils.readFileToString(jsonFile, StandardCharsets.UTF_8);
            ObjectMapper objectMapper = new ObjectMapper();
            List<HashMap<String, String>> testData = objectMapper.readValue(
                jsonContent, 
                new TypeReference<List<HashMap<String, String>>>() {}
            );
            
            LOGGER.info("Successfully loaded test data from: " + filePath);
            return testData;
            
        } catch (IOException e) {
            LOGGER.severe("Failed to parse JSON data from file: " + filePath);
            throw new IOException("JSON parsing failed for file: " + filePath, e);
        }
    }
    
    /**
     * Captures screenshot for test reporting and debugging purposes
     * 
     * @param testCaseName Name of the test case for screenshot identification
     * @param webDriver WebDriver instance for screenshot capture
     * @return Absolute path to the captured screenshot file
     * @throws IOException if screenshot capture or file operations fail
     */
    public String captureScreenshot(String testCaseName, WebDriver webDriver) throws IOException {
        if (testCaseName == null || testCaseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Test case name cannot be null or empty");
        }
        
        if (webDriver == null) {
            throw new IllegalArgumentException("WebDriver instance cannot be null");
        }
        
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) webDriver;
            File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);
            String screenshotPath = System.getProperty("user.dir") + REPORTS_DIRECTORY + testCaseName + ".png";
            File targetFile = new File(screenshotPath);
            
            // Ensure reports directory exists
            targetFile.getParentFile().mkdirs();
            
            FileUtils.copyFile(sourceFile, targetFile);
            LOGGER.info("Screenshot captured successfully: " + screenshotPath);
            
            return screenshotPath;
            
        } catch (Exception e) {
            LOGGER.severe("Failed to capture screenshot for test: " + testCaseName);
            throw new IOException("Screenshot capture failed", e);
        }
    }
    
    /**
     * TestNG Before Method - Launches application before each test method
     * Initializes WebDriver and navigates to the application URL
     * 
     * @return LandingPage instance for test execution
     * @throws IOException if application launch fails
     */
    @BeforeMethod
    public LandingPage launchApplication() throws IOException {
        try {
            LOGGER.info("=== Initiating test setup - launching application ===");
            
            driver = initializeDriver();
            landingPage = new LandingPage(driver);
            landingPage.navigateToApplication();
            
            LOGGER.info("=== Application launched successfully ===");
            return landingPage;
            
        } catch (Exception e) {
            LOGGER.severe("Application launch failed: " + e.getMessage());
            throw new IOException("Failed to launch application", e);
        }
    }
    
    /**
     * TestNG After Method - Performs cleanup operations after each test method
     * Closes browser and releases WebDriver resources
     */
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
                LOGGER.info("WebDriver instance closed successfully");
            } catch (Exception e) {
                LOGGER.warning("Error occurred while closing WebDriver: " + e.getMessage());
            }
        }
    }
    
    /**
     * TestNG DataProvider - Provides test data from JSON file for data-driven testing
     * 
     * @return Object array containing test data for parameterized tests
     * @throws IOException if test data file cannot be read
     */
    @DataProvider
    public Object[][] getData() throws IOException {
        String dataFilePath = System.getProperty("user.dir") + 
            "//src//test//java//rahulshettyacademy//data//PurchaseOrder.json";
        
        List<HashMap<String, String>> testDataList = getJsonDataToMap(dataFilePath);
        
        // Convert List to Object[][] format required by TestNG DataProvider
        Object[][] testDataArray = new Object[testDataList.size()][1];
        for (int i = 0; i < testDataList.size(); i++) {
            testDataArray[i][0] = testDataList.get(i);
        }
        
        LOGGER.info("Test data provider prepared with " + testDataList.size() + " data sets");
        return testDataArray;
    }
}
