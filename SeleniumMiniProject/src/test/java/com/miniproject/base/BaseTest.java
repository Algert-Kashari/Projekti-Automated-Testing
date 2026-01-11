package com.miniproject.base;

import com.miniproject.utils.ConfigurationReader;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {

    protected DriverFactory driverFactory;

    @BeforeMethod
    public void setUp() {
        driverFactory = new DriverFactory();
        driverFactory.initDriver();
        WebDriver driver = DriverFactory.getDriver();
        driver.get(ConfigurationReader.getProperty("url"));
    }

    @AfterMethod
    public void tearDown() {
        if (driverFactory != null) {
            driverFactory.quitDriver();
        }
    }
}