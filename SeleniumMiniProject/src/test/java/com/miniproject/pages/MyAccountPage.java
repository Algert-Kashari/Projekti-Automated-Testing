package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class MyAccountPage extends BasePage {

    @FindBy(css = "li.success-msg span")
    private WebElement successMessage;

    @FindBy(css = "p.welcome-msg")
    private WebElement welcomeMessage;
    
    @FindBy(css = "div.links a[href*='wishlist']")
    private WebElement myWishlistLink;

    public String getSuccessMessageText() {
        return wait.until(ExpectedConditions.visibilityOf(successMessage)).getText();
    }

    public String getWelcomeMessageText() {
        return wait.until(ExpectedConditions.visibilityOf(welcomeMessage)).getText();
    }
}