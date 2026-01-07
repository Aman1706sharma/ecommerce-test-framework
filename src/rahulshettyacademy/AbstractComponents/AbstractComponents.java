package rahulshettyacademy.AbstractComponents;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import rahulshettyacademy.pageobjects.CartPage;
import rahulshettyacademy.pageobjects.OrderPage;

public class AbstractComponents {
	
	WebDriver driver;

	public AbstractComponents(WebDriver driver) {
		
		this.driver = driver;
		PageFactory.initElements(driver, this);
		
	}
	
	@FindBy(css = "[routerlink*='cart']")
	WebElement cartHeader;
	
	@FindBy(css = "[routerlink*='myorders']")
	WebElement orderHeader;


	public void waitForElementToAppear(By findBy) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		wait.until(ExpectedConditions.visibilityOfElementLocated(findBy));

	}
	
	public void waitForWebElementToAppear(WebElement findBy) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		wait.until(ExpectedConditions.visibilityOf(findBy));

	}
	
	public void waitForElementToBeClickable(By findBy) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		wait.until(ExpectedConditions.elementToBeClickable(findBy));

	}
	
	public void waitForElementToBeClickable(WebElement element) {

		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		wait.until(ExpectedConditions.elementToBeClickable(element));

	}
	
	public CartPage goToCartPage()
	{
		try {
			dismissPasswordChangePopup(); // Try dismissing before clicking
		} catch (Exception e) {
			// Continue anyway
		}
		waitForElementToBeClickable(cartHeader);
		JavascriptExecutor js = (JavascriptExecutor) driver;
		js.executeScript("arguments[0].click();", cartHeader);
		CartPage cartPage = new CartPage(driver);
		return cartPage;
	}
	
	public OrderPage goToOrdersPage()
	{
		orderHeader.click();
		OrderPage orderPage = new OrderPage(driver);
		return orderPage;
	}
	public void waitForElementToDisappear(WebElement ele) throws InterruptedException
	{
		Thread.sleep(1000);
//		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(2));
//		wait.until(ExpectedConditions.invisibilityOf(ele));

	}
	
	public void dismissPasswordChangePopup()
	{
		try {
			Thread.sleep(1500); // Wait for popup to fully appear
			
			JavascriptExecutor js = (JavascriptExecutor) driver;
			
			// Method 1: Try to close via alert
			try {
				driver.switchTo().alert().dismiss();
				Thread.sleep(500);
				return;
			} catch (Exception e1) {
				// Alert not present
			}
			
			// Method 2: Find and click OK button with scrolling
			String[] xpaths = {
				"//button[contains(text(), 'OK')]",
				"//button[text()='OK']",
				"//button[contains(normalize-space(), 'OK')]",
				"//div[@class='goog-passwordmanager-container']//button",
				"//button[@aria-label='OK']"
			};
			
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
			for (String xpath : xpaths) {
				try {
					List<WebElement> elements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath(xpath)));
					if (!elements.isEmpty()) {
						WebElement button = elements.get(0);
						js.executeScript("arguments[0].scrollIntoView(true);", button);
						Thread.sleep(300);
						js.executeScript("arguments[0].click();", button);
						Thread.sleep(800);
						return;
					}
				} catch (Exception e) {
					// Continue to next xpath
				}
			}
			
			// Method 3: Click anywhere outside the popup to dismiss
			try {
				js.executeScript("document.body.click();");
				Thread.sleep(500);
			} catch (Exception e) {
				// Continue
			}
			
			// Method 4: Try ESC key via javascript
			try {
				js.executeScript("var evt = new KeyboardEvent('keydown', { key: 'Escape', code: 'Escape', keyCode: 27 }); document.dispatchEvent(evt);");
				Thread.sleep(500);
			} catch (Exception e) {
				// Continue
			}
			
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			// Popup handling failed, continue anyway
		}
	}

}
