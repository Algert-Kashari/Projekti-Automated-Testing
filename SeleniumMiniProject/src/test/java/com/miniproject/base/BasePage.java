package com.miniproject.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.miniproject.utils.ConfigurationReader;
import java.time.Duration;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20)); 
        PageFactory.initElements(driver, this);
    }
    
    public void goToHomePage() {
        driver.get(ConfigurationReader.getProperty("url"));
    }
    
}