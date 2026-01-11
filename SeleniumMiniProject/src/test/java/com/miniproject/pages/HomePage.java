package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

    @FindBy(css = "a.skip-link.skip-account")
    private WebElement accountLink;

    @FindBy(linkText = "Register")
    private WebElement registerLink;

    @FindBy(linkText = "Log In")
    private WebElement loginLink;

    @FindBy(linkText = "Log Out")
    private WebElement logoutLink;
    
    // Using the correct, unique CSS selectors we verified together.
    @FindBy(css = "ol.nav-primary a[href*='women.html']")
    private WebElement womenMenuLink;

    @FindBy(css = "ol.nav-primary a[href*='men.html']")
    private WebElement menMenuLink;

    @FindBy(css = "ol.nav-primary a[href*='sale.html']")
    private WebElement saleMenuLink;

    public void clickAccountAndThenRegister() {
        accountLink.click();
        wait.until(ExpectedConditions.visibilityOf(registerLink)).click();
    }

    public void clickAccountAndThenLogin() {
        accountLink.click();
        wait.until(ExpectedConditions.visibilityOf(loginLink)).click();
    }

    public void clickAccountAndThenLogout() {
        accountLink.click();
        wait.until(ExpectedConditions.visibilityOf(logoutLink)).click();
    }
    
    // Using the simple, stable, direct-click navigation method.
    public CategoryPage navigateToAllWomanProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(womenMenuLink)).click();
        return new CategoryPage();
    }

    public CategoryPage navigateToAllSaleProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(saleMenuLink)).click();
        return new CategoryPage();
    }

    public CategoryPage navigateToAllMenProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(menMenuLink)).click();
        return new CategoryPage();
    }

    public WishlistPage navigateToWishlist() {
        accountLink.click();
        WebElement myWishlistLink = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("My Wishlist")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", myWishlistLink);
        return new WishlistPage();
    }
}