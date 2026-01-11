package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.JavascriptExecutor; 
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    @FindBy(id = "email")
    private WebElement emailField;

    @FindBy(id = "pass")
    private WebElement passwordField;

    @FindBy(id = "send2")
    private WebElement loginButton;

    public MyAccountPage login(String email, String password) {
    emailField.sendKeys(email);
    passwordField.sendKeys(password);
    JavascriptExecutor executor = (JavascriptExecutor) driver;
    executor.executeScript("arguments[0].click();", loginButton);
    return new MyAccountPage();
}
}