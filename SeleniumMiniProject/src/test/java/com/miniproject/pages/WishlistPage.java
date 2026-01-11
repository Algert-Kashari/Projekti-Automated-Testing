package com.miniproject.pages;

import com.miniproject.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

public class WishlistPage extends BasePage {

    @FindBy(css = "tbody tr.first")
    private WebElement firstItemRow;

    @FindBy(css = "tbody tr")
    private List<WebElement> allItemRows;

    public ShoppingCartPage addAllItemsToCart() {
        // This site requires selecting options before adding to cart
        for (WebElement row : allItemRows) {
            // Select first available color
            List<WebElement> colors = row.findElements(By.cssSelector("ul.configurable-swatch-color li a"));
            if (!colors.isEmpty()) {
                colors.get(0).click();
            }

            // Select first available size
            List<WebElement> sizes = row.findElements(By.cssSelector("select.required-entry"));
             if (!sizes.isEmpty()) {
                new Select(sizes.get(0)).selectByIndex(1);
            }
            
            row.findElement(By.cssSelector("button.btn-cart")).click();
            // Wait for item to be added before moving to next
            wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector("tbody tr"), allItemRows.size() - 1));
        }
        return new ShoppingCartPage();
    }
}