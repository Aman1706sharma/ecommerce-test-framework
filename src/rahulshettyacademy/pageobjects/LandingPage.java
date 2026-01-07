package rahulshettyacademy.pageobjects;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import java.io.File;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.support.PageFactory;

import rahulshettyacademy.AbstractComponents.AbstractComponents;
//import rahulshettyacademy.AbstractComponents.AbstractComponents.AbstractComponent;

public class LandingPage extends AbstractComponents{

	WebDriver driver;
	
	public LandingPage(WebDriver driver)
	{
		super(driver);
		//initialization
		this.driver=driver;
		PageFactory.initElements(driver, this);
		
	}
		
	//WebElement userEmails = driver.findElement(By.id("userEmail"));
	//PageFactory
	
	@FindBy(id="userEmail")
	WebElement userEmail;
	
	@FindBy(id="userPassword")
	WebElement passwordEle;
	
	@FindBy(id="login")
	WebElement submit;
	// Removed single brittle @FindBy for error. We'll locate error messages dynamically in getErrorMessage().

	
	public ProductCatalogue loginApplication(String email,String password) throws InterruptedException
	{
		userEmail.sendKeys(email);
		passwordEle.sendKeys(password);
		
		// Try to click the submit button, handling any interception issues
		try {
			submit.click();
		} catch (Exception e) {
			// If normal click fails, try JavaScript click
			JavascriptExecutor js = (JavascriptExecutor) driver;
			js.executeScript("arguments[0].click();", submit);
		}
		
		// Dismiss password change popup - critical for test continuation
		dismissPasswordChangePopup();
		Thread.sleep(1000); // Extra wait after popup dismissal
		dismissPasswordChangePopup(); // Try again to be safe
		
		ProductCatalogue productCatalogue = new ProductCatalogue(driver);
		try {
			productCatalogue.waitForElementToAppear(By.cssSelector(".mb-3"));
		} catch (Exception e) {
			// Products not loaded - might be invalid login or error page
			// Continue anyway, let the caller handle the validation
		}
		return productCatalogue;
		
		
	}
	
	public String getErrorMessage()
	{
		String[] selectors = new String[] {".toast", "[class*='toast']", "[role='alert']", "[class*='flyInOut']", ".alert"};
		for (String sel : selectors) {
			try {
				waitForElementToAppear(By.cssSelector(sel));
				WebElement ele = driver.findElement(By.cssSelector(sel));
				return ele.getText().trim();
			} catch (Exception e) {
				// not found or not visible yet, try next selector
			}
		}
		// If no selector matched, dump page source for debugging and return empty string
		try {
			String path = System.getProperty("user.dir") + File.separator + "reports" + File.separator + "error-page-" + System.currentTimeMillis() + ".html";
			FileUtils.writeStringToFile(new File(path), driver.getPageSource(), StandardCharsets.UTF_8);
		} catch (Exception e) {
			// ignore write failures
		}
		return "";
	}
	
	public void goTo()
	{
		driver.get("https://rahulshettyacademy.com/client");
	}
	
	
		
	

	
	
	
	
	
	
	
}
