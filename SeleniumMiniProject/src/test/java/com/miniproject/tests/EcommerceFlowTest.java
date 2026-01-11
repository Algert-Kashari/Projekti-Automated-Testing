package com.miniproject.tests;

import com.miniproject.base.BaseTest;
import com.miniproject.base.DriverFactory;
import com.miniproject.pages.*;
import com.miniproject.utils.ConfigurationReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class EcommerceFlowTest extends BaseTest {

    private static String userEmail;
    private static String userPassword = "Password123!";
    private static String userName = "Test";
    private static String userLastName = "User";

    @Test(priority = 1, description = "Test 1: Create an Account")
    public void testCreateAccount() {
        HomePage homePage = new HomePage();
        homePage.clickAccountAndThenRegister();

        RegisterPage registerPage = new RegisterPage();
        Assert.assertEquals(registerPage.getPageTitle(), "CREATE AN ACCOUNT", "Register page title is incorrect.");

        userEmail = "testuser" + System.currentTimeMillis() + "@example.com";
        registerPage.fillRegistrationForm(userName, userLastName, userEmail, userPassword);
        MyAccountPage myAccountPage = registerPage.clickRegisterButton();

        String successMsg = myAccountPage.getSuccessMessageText();
        Assert.assertEquals(successMsg, "Thank you for registering with Tealium Ecommerce.", "Registration success message is not displayed.");

        homePage.clickAccountAndThenLogout();
    }

    @Test(priority = 2, dependsOnMethods = "testCreateAccount", description = "Test 2: Sign In")
    public void testSignIn() {
        HomePage homePage = new HomePage();
        homePage.clickAccountAndThenLogin();

        LoginPage loginPage = new LoginPage();
        MyAccountPage myAccountPage = loginPage.login(userEmail, userPassword);

        String welcomeMsg = myAccountPage.getWelcomeMessageText();
        String expectedWelcome = "WELCOME, " + userName.toUpperCase() + " " + userLastName.toUpperCase() + "!";
        Assert.assertTrue(welcomeMsg.contains(expectedWelcome), "Welcome message does not contain the correct username.");

        homePage.clickAccountAndThenLogout();
    }

    private void loginForPrecondition() {
        HomePage homePage = new HomePage();
        homePage.clickAccountAndThenLogin();
        LoginPage loginPage = new LoginPage();
        loginPage.login(userEmail, userPassword);
    }

     @Test(priority = 3, dependsOnMethods = "testSignIn", description = "Test 3: Check hover style")
    public void testHoverStyle() {
        loginForPrecondition();
        HomePage homePage = new HomePage();
        CategoryPage categoryPage = homePage.navigateToAllWomanProducts();
        
        String styleBeforeHover = categoryPage.getFirstProductBoxShadow(false);
        String styleAfterHover = categoryPage.getFirstProductBoxShadow(true);

        Assert.assertNotEquals(styleAfterHover, styleBeforeHover, "Product style did not change on hover.");
        Assert.assertTrue(styleAfterHover.contains("rgb"), "Hover style does not appear to be a valid box-shadow.");
    }

    @Test(priority = 4, dependsOnMethods = "testSignIn", description = "Test 4: Check sale products style")
    public void testSaleProductsStyle() {
        loginForPrecondition();
        HomePage homePage = new HomePage();
        CategoryPage categoryPage = homePage.navigateToAllSaleProducts();

        List<WebElement> saleProducts = categoryPage.getProductItems().stream()
                .filter(p -> !p.findElements(By.cssSelector(".old-price")).isEmpty())
                .collect(Collectors.toList());
        Assert.assertFalse(saleProducts.isEmpty(), "No sale products with discounted prices found.");

        SoftAssert softAssert = new SoftAssert();
        WebElement firstSaleProduct = saleProducts.get(0);
        WebElement oldPrice = firstSaleProduct.findElement(By.cssSelector(".old-price .price"));
        WebElement specialPrice = firstSaleProduct.findElement(By.cssSelector(".special-price .price"));

        softAssert.assertTrue(oldPrice.isDisplayed() && specialPrice.isDisplayed(), "Multiple prices are not shown.");
        softAssert.assertEquals(oldPrice.getCssValue("color"), "rgba(160, 160, 160, 1)", "Original price is not grey.");
        softAssert.assertTrue(oldPrice.getCssValue("text-decoration").contains("line-through"), "Original price is not strikethrough.");
        softAssert.assertFalse(specialPrice.getCssValue("text-decoration").contains("line-through"), "Final price has a strikethrough.");
        softAssert.assertEquals(specialPrice.getCssValue("color"), "rgba(51, 153, 204, 1)", "Final price is not the expected blue color.");

        softAssert.assertAll();
    }

    @Test(priority = 5, dependsOnMethods = "testSignIn", description = "Test 5: Check page filters")
    public void testPageFilters() {
        loginForPrecondition();
        HomePage homePage = new HomePage();
        CategoryPage categoryPage = homePage.navigateToAllMenProducts();
        categoryPage.filterByBlackColor();

        Assert.assertTrue(categoryPage.areProductsShowingSelectedColorBorder(), "Not all filtered products show the selected color border style.");
        
        categoryPage.filterByPrice0to100();
        List<WebElement> filteredProducts = categoryPage.getProductItems();
        Assert.assertEquals(filteredProducts.size(), 3, "Product count after filtering by price is not correct.");

        for(WebElement product : filteredProducts) {
            String priceText = product.findElement(By.cssSelector(".price")).getText().replace("$", "");
            double price = Double.parseDouble(priceText);
            Assert.assertTrue(price >= 0.00 && price <= 99.99, "Product price " + price + " is out of range.");
        }
    }

    @Test(priority = 6, dependsOnMethods = "testSignIn", description = "Test 6: Check Sorting and Wishlist")
    public void testSortingAndWishlist() {
        loginForPrecondition();
        HomePage homePage = new HomePage();
        CategoryPage categoryPage = homePage.navigateToAllWomanProducts();
        categoryPage.sortByPrice();
        List<Double> prices = categoryPage.getProductPrices();
        List<Double> sortedPrices = new java.util.ArrayList<>(prices);
        Collections.sort(sortedPrices);
        Assert.assertEquals(prices, sortedPrices, "Products are not sorted by price correctly.");
        categoryPage.addFirstTwoProductsToWishlist();
        Assert.assertEquals(categoryPage.getWishlistCountInHeader(), "My Wishlist 2", "Wishlist count in header is not correct.");
    }

    @Test(priority = 7, dependsOnMethods = "testSortingAndWishlist", description = "Test 7: Shopping Cart test")
    public void testShoppingCart() {
        HomePage homePage = new HomePage();
        WishlistPage wishlistPage = homePage.navigateToWishlist();
        ShoppingCartPage cartPage = wishlistPage.addAllItemsToCart();
        cartPage.updateFirstItemQuantity("2");

        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(15));
        wait.until(d -> {
            double calcTotal = cartPage.getCalculatedTotal();
            double grandTotal = cartPage.getGrandTotal();
            return Math.abs(calcTotal - grandTotal) < 0.01;
        });
        Assert.assertEquals(cartPage.getCalculatedTotal(), cartPage.getGrandTotal(), 0.01, "Grand total does not match the sum of item prices.");
    }

    @Test(priority = 8, dependsOnMethods = "testShoppingCart", description = "Test 8: Empty Shopping Cart Test")
    public void testEmptyCart() {
        DriverFactory.getDriver().get(ConfigurationReader.getProperty("url") + "checkout/cart/");
        ShoppingCartPage cartPage = new ShoppingCartPage();
        int initialCount = cartPage.getNumberOfItemsInCart();
        Assert.assertTrue(initialCount > 0, "Cart is already empty before starting the test.");

        for (int i = initialCount; i > 0; i--) {
            int countBefore = cartPage.getNumberOfItemsInCart();
            cartPage.deleteFirstItem();
            int expectedCount = countBefore - 1;
            new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(10))
                .until(driver -> cartPage.getNumberOfItemsInCart() == expectedCount);
            Assert.assertEquals(cartPage.getNumberOfItemsInCart(), expectedCount, "Item count did not decrease.");
        }
        Assert.assertEquals(cartPage.getEmptyCartMessage(), "You have no items in your shopping cart.", "Empty cart message is incorrect.");
    }
}