package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RegisterPage extends BasePage {

    @FindBy(css = "div.page-title h1")
    private WebElement pageTitleHeader;

    @FindBy(id = "firstname")
    private WebElement firstNameField;

    @FindBy(id = "lastname")
    private WebElement lastNameField;

    @FindBy(id = "email_address")
    private WebElement emailField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "confirmation")
    private WebElement confirmPasswordField;

    @FindBy(css = "button[title='Register']")
    private WebElement registerButton;
    
    public RegisterPage() {
        super();
        wait.until(ExpectedConditions.visibilityOf(pageTitleHeader));
    }

    public String getPageTitle() {
        return pageTitleHeader.getText();
    }

    public void fillRegistrationForm(String firstName, String lastName, String email, String password) {
        firstNameField.sendKeys(firstName);
        lastNameField.sendKeys(lastName);
        emailField.sendKeys(email);
        passwordField.sendKeys(password);
        confirmPasswordField.sendKeys(password);
    }

    public MyAccountPage clickRegisterButton() {
        JavascriptExecutor executor = (JavascriptExecutor) driver;
        executor.executeScript("arguments[0].click();", registerButton);
        return new MyAccountPage();
    }
}