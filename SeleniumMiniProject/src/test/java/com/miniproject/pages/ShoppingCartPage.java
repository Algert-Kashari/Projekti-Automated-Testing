package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ShoppingCartPage extends BasePage {

    @FindBy(css = "table#shopping-cart-table tbody tr")
    private List<WebElement> cartItems;

    @FindBy(css = "td.product-cart-total span.price")
    private List<WebElement> itemSubtotals;
    
    @FindBy(css = "td.a-right strong span.price")
    private WebElement grandTotal;

    @FindBy(css = "h1")
    private WebElement pageTitle;

    @FindBy(css = "p.cart-empty")
    private WebElement emptyCartMessage;

    public void updateFirstItemQuantity(String quantity) {
        if (!cartItems.isEmpty()) {
            WebElement qtyInput = cartItems.get(0).findElement(By.cssSelector("input.input-text.qty"));
            qtyInput.clear();
            qtyInput.sendKeys(quantity);
            WebElement updateButton = cartItems.get(0).findElement(By.cssSelector("button.btn-update"));
            updateButton.click();
        }
    }

    public double getCalculatedTotal() {
        return itemSubtotals.stream()
            .mapToDouble(e -> Double.parseDouble(e.getText().replace("$", "")))
            .sum();
    }

    public double getGrandTotal() {
        return Double.parseDouble(wait.until(ExpectedConditions.visibilityOf(grandTotal)).getText().replace("$", ""));
    }

    public int getNumberOfItemsInCart() {
        return driver.findElements(By.cssSelector("table#shopping-cart-table tbody tr")).size();
    }

    public void deleteFirstItem() {
         if (!cartItems.isEmpty()) {
            WebElement deleteButton = cartItems.get(0).findElement(By.cssSelector("a.btn-remove2"));
            deleteButton.click();
            wait.until(ExpectedConditions.stalenessOf(cartItems.get(0)));
        }
    }

    public String getEmptyCartMessage() {
        return wait.until(ExpectedConditions.visibilityOf(emptyCartMessage)).getText();
    }
}