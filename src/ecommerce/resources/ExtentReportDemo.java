package ecommerce.automation.resources;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReportDemo {

private ExtentReports extent;

@BeforeTest
	public void config()
	{
		
    // Create reporter and attach it

    String path = System.getProperty("user.dir") + "\\reports\\index.html";
	ExtentSparkReporter reporter  = new ExtentSparkReporter(new String(path));
    reporter.config().setReportName("Web Automation Report");
    reporter.config().setDocumentTitle("Test Results");
    
    // Create main report object and attach reporter
    extent = new ExtentReports();
    extent.attachReporter(reporter);
    extent.setSystemInfo("Tester", "Aman");
	
	
	}

@Test

public void initialDemo()
{
	extent.createTest("initialDemo");
	System.setProperty("webdriver.chrome.driver","C:\\chromedriver.exe");
	WebDriver driver =new ChromeDriver();
	driver.get("https://rahulshettyacademy.com/");
	 System.out.println( driver.getTitle());
	 
	   // Close browser and log
     // Write all logs to the report
     extent.flush();
}
}

//C:\Users\ama-s\eclipse-workspace\TrynCatch\rahulshettyExtendReports