package ecommerce.automation.tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.AssertJUnit;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import ecommerce.automation.TestComponents.BaseTest;
import ecommerce.automation.pageobjects.CartPage;
import ecommerce.automation.pageobjects.CheckoutPage;
import ecommerce.automation.pageobjects.ConfirmationPage;
import ecommerce.automation.pageobjects.LandingPage;
import ecommerce.automation.pageobjects.OrderPage;
import ecommerce.automation.pageobjects.ProductCatalogue;


public class SubmitOrderTest extends BaseTest{
    String productName = "ZARA COAT 3";

    @Test(dataProvider="getData",groups= {"Purchase"})
    public void submitOrder(HashMap<String,String> input) throws IOException, InterruptedException
    {
        // Ensure driver and landingPage are initialized
        if (driver == null || landingPage == null) {
            launchApplication();
        }

        ProductCatalogue productCatalogue = landingPage.loginApplication(input.get("email"), input.get("password"));
        productCatalogue.addProductToCart(input.get("product"));
        CartPage cartPage = productCatalogue.goToCartPage();

        Boolean match = cartPage.VerifyProductDisplay(input.get("product"));
        Assert.assertTrue(match);
        CheckoutPage checkoutPage = cartPage.goToCheckout();
        checkoutPage.selectCountry("india");
        ConfirmationPage confirmationPage = checkoutPage.submitOrder();
        String confirmMessage = confirmationPage.getConfirmationMessage();
        Assert.assertTrue(confirmMessage.equalsIgnoreCase("THANKYOU FOR THE ORDER."));


    }
    
    @Test(dependsOnMethods= {"submitOrder"})
    public void OrderHistoryTest() throws InterruptedException
    {
        ProductCatalogue productCatalogue = landingPage.loginApplication(" ", "Iamking@000");
        OrderPage ordersPage = productCatalogue.goToOrdersPage();
        Assert.assertTrue(ordersPage.VerifyOrderDisplay(productName));
        
}
    
    public String getScreenshot(String testCaseName) throws IOException
    {
        TakesScreenshot ts = (TakesScreenshot)driver;
        File source =ts.getScreenshotAs(OutputType.FILE);
        File file = new File(System.getProperty("user.dir")+"//reports//"+ testCaseName +".png");
        FileUtils.copyFile(source,file);
        return System.getProperty("user.dir")+"//reports//"+ testCaseName +".png";
        
    }

    @DataProvider
    public Object[][] getData() throws IOException
    {

        List<HashMap<String,String>> data = getJsonDataToMap(System.getProperty("user.dir")+"//src//test//java//rahulshettyacademy//data//purchase order.json");
        // Return only the first test case
        Object[][] arr = new Object[1][1];
        arr[0][0] = data.get(0); // Only first data set
        return arr;
        
    }

}
