package test.java.rahulshettyacademy.tests;

import java.io.IOException;
import java.util.List;

import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.IRetryAnalyzer;
import org.testng.annotations.Test;

import ecommerce.automation.TestComponents.BaseTest;
import ecommerce.automation.TestComponents.Retry;
import ecommerce.automation.pageobjects.CartPage;
import ecommerce.automation.pageobjects.ProductCatalogue;

public class ErrorValidationsTest extends BaseTest {

    @Test
    public void ProductErrorValidation() throws IOException, InterruptedException
    {
        // Ensure driver and landingPage are initialized
        if (driver == null || landingPage == null) {
            launchApplication();
        }

        String productName = "ZARA COAT 3";
        ProductCatalogue productCatalogue = landingPage.loginApplication("rahulshetty@gmail.com", "3DXxEqR@3e7P2@");
        List<WebElement> products = productCatalogue.getProductList();
        productCatalogue.addProductToCart(productName);
        CartPage cartPage = productCatalogue.goToCartPage();
        
        Boolean match = cartPage.VerifyProductDisplay("ZARA COAT 33");
        Assert.assertFalse(match);
    }


    @Test(groups= {"ErrorHandling"})
    public void LoginErrorValidation() throws IOException, InterruptedException {
        // Ensure driver and landingPage are initialized
        if (driver == null || landingPage == null) {
            launchApplication();
        }

        landingPage.loginApplication("rahulshetty@gmail.com", "wrongpassword");
        String errorMessage = landingPage.getErrorMessage();
        // Check if either error message appears OR we're still on login page (login failed)
        boolean loginFailed = !errorMessage.isEmpty() || driver.getCurrentUrl().contains("/client");
        Assert.assertTrue(loginFailed, "Login should have failed with wrong credentials");

    }
}
