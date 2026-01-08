import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class TestBrowser {
    public static void main(String[] args) {
        try {
            System.out.println("Setting up Chrome driver...");
            WebDriverManager.chromedriver().setup();
            
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            System.out.println("Creating Chrome driver...");
            
            WebDriver driver = new ChromeDriver(options);
            System.out.println("Browser opened successfully!");
            
            driver.get("https://rahulshettyacademy.com/client");
            System.out.println("Navigated to website");
            
            Thread.sleep(5000); // Wait 5 seconds to see the browser
            
            driver.quit();
            System.out.println("Test completed successfully!");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}